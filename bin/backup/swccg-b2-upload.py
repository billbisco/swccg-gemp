#!/usr/bin/env python3
"""Upload this run's age-encrypted backup files to B2 via the native API.

Uses only b2_authorize_account, b2_get_upload_url, b2_upload_file (the key has
writeFiles+listBuckets, no readFiles). Bucket default retention applies
server-side.

Retries 5xx, 408, 429, upload-token 401, and connection errors with exponential
backoff (5 attempts, 5s..80s), fetching a new upload URL after each such error.
If a file still fails, it is logged and the rest of the batch continues; the
process exits nonzero if any file failed. One failure alert is POSTed to the
flood-alert webhook (/root/flood-alert/webhook.env). Success does not alert.

Usage: swccg-b2-upload.py ENV_FILE BACKUP_ROOT STAMP
       -> prints one JSON line per file (success or failure). Never prints credentials.
"""
from __future__ import annotations

import base64
import hashlib
import json
import os
import socket
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

MAX_ATTEMPTS = 5
BACKOFF_SECS = (5, 10, 20, 40, 80)
RETRY_STATUS = frozenset({408, 429, 401} | set(range(500, 600)))
API_TIMEOUT = 60
UPLOAD_TIMEOUT = 3600
WEBHOOK_ENV_DEFAULT = "/root/flood-alert/webhook.env"
WEBHOOK_TIMEOUT = 15

# Overridable in tests. Never log their return values if they carry secrets.
urlopen = urllib.request.urlopen
sleep = time.sleep


class B2Error(Exception):
    def __init__(self, message: str, retryable: bool = False, status: int | None = None):
        super().__init__(message)
        self.retryable = retryable
        self.status = status


def log(msg: str) -> None:
    """Operational messages on stderr so stdout stays JSON (and tee-safe)."""
    sys.stderr.write(msg.rstrip() + "\n")
    sys.stderr.flush()


def load_env(path: str) -> dict[str, str]:
    env: dict[str, str] = {}
    with open(path) as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            env[k.strip().removeprefix("export ").strip()] = v.strip().strip('"').strip("'")
    return env


def unquote(v: str) -> str:
    v = v.strip()
    while len(v) >= 2 and v[0] == v[-1] and v[0] in ("'", '"'):
        v = v[1:-1].strip()
    return v.replace("\r", "").replace("\n", "").strip()


def sha1_file(path: str) -> str:
    h = hashlib.sha1()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def list_stamp_files(root: str, stamp: str) -> list[tuple[str, str]]:
    files: list[tuple[str, str]] = []
    for prefix in ("gemp", "wiki", "config", "forum"):
        d = os.path.join(root, prefix)
        if not os.path.isdir(d):
            continue
        for n in sorted(os.listdir(d)):
            if stamp in n and n.endswith(".age"):
                files.append((prefix, os.path.join(d, n)))
    return files


def call(url: str, headers: dict, data=None, timeout: int = API_TIMEOUT):
    req = urllib.request.Request(url, data=data, headers=headers, method="POST" if data is not None else "GET")
    try:
        with urlopen(req, timeout=timeout) as r:
            return json.load(r)
    except urllib.error.HTTPError as e:
        body = e.read().decode(errors="replace")[:300]
        retryable = e.code in RETRY_STATUS
        raise B2Error(f"B2 error {e.code} on {url.split('?')[0].rsplit('/', 1)[-1]}: {body}", retryable=retryable, status=e.code) from None
    except (urllib.error.URLError, TimeoutError, OSError) as e:
        raise B2Error(f"B2 network error {type(e).__name__} on {url.split('?')[0].rsplit('/', 1)[-1]}", retryable=True) from None


def get_upload_url(api_url: str, tok: str, bucket_id: str) -> dict:
    return call(
        f"{api_url}/b2api/v3/b2_get_upload_url",
        {"Authorization": tok, "Content-Type": "application/json"},
        json.dumps({"bucketId": bucket_id}).encode(),
        timeout=API_TIMEOUT,
    )


def upload_once(up: dict, name: str, path: str, size: int, sha1: str) -> dict:
    with open(path, "rb") as fh:
        return call(
            up["uploadUrl"],
            {
                "Authorization": up["authorizationToken"],
                "X-Bz-File-Name": urllib.parse.quote(name, safe="/"),
                "Content-Type": "application/octet-stream",
                "Content-Length": str(size),
                "X-Bz-Content-Sha1": sha1,
            },
            fh,
            timeout=UPLOAD_TIMEOUT,
        )


def upload_with_retries(name: str, path: str, size: int, sha1: str, api_url: str, tok: str, bucket_id: str, upload_slot: dict) -> dict:
    last: B2Error | None = None
    for attempt in range(1, MAX_ATTEMPTS + 1):
        try:
            if not upload_slot.get("up"):
                upload_slot["up"] = get_upload_url(api_url, tok, bucket_id)
            r = upload_once(upload_slot["up"], name, path, size, sha1)
            ok = r.get("contentLength") == size and r.get("contentSha1") == sha1
            if not ok:
                raise B2Error(
                    f"B2 response mismatch (remote size {r.get('contentLength')} sha {('set' if r.get('contentSha1') else 'missing')} vs local {size})",
                    retryable=True,
                )
            return r
        except B2Error as e:
            last = e
            upload_slot["up"] = None
            if e.retryable and attempt < MAX_ATTEMPTS:
                delay = BACKOFF_SECS[min(attempt - 1, len(BACKOFF_SECS) - 1)]
                log(f"{name}: attempt {attempt}/{MAX_ATTEMPTS} failed ({e}); retrying in {delay}s with a new upload URL")
                sleep(delay)
                continue
            raise
    assert last is not None
    raise last


def result_line(name: str, local_size: int, remote: dict | None = None, error: str | None = None) -> dict:
    if remote is not None:
        fr = remote.get("fileRetention") or {}
        return {
            "name": remote.get("fileName") or name,
            "fileId": remote.get("fileId"),
            "size": remote.get("contentLength"),
            "localSize": local_size,
            "sha1": remote.get("contentSha1"),
            "match": True,
            "retention": (fr.get("value") if fr.get("isClientAuthorizedToRead") else "not-readable-by-key"),
        }
    return {"name": name, "localSize": local_size, "match": False, "error": error}


def webhook_cfg(path: str) -> dict[str, str] | None:
    if not os.path.exists(path):
        return None
    cfg: dict[str, str] = {}
    with open(path) as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            k, v = line.split("=", 1)
            cfg[k.strip()] = unquote(v)
    if not cfg.get("WEBHOOK_URL", "").startswith("https://"):
        return None
    return cfg


def build_headers(cfg: dict[str, str]) -> tuple[dict[str, str], str]:
    h = {"Content-Type": "application/json", "User-Agent": "swccg-b2-upload/2"}
    auth = cfg.get("WEBHOOK_AUTH", "")
    if auth:
        h["Authorization"] = auth
        return h, "WEBHOOK_AUTH"
    key = cfg.get("WEBHOOK_KEY", "")
    if key:
        hdr = cfg.get("WEBHOOK_KEY_HEADER", "") or "Authorization"
        val = key if hdr.lower() != "authorization" or key.lower().startswith(("bearer ", "basic ")) else "Bearer " + key
        h[hdr] = val
        return h, "WEBHOOK_KEY"
    return h, "none"


def build_alert_payload(stamp: str, failed: list[dict], ok_count: int) -> dict:
    names = [f["name"] for f in failed]
    listed = ", ".join(names)
    total = ok_count + len(failed)
    summary = (
        f"B2 backup upload failed for stamp {stamp} on {socket.gethostname()}: "
        f"{listed} ({len(failed)} of {total} file(s)). Local copies were kept. "
        f"See swccg-guild/work#567."
    )
    return {
        "source": "gemp-vps swccg-b2-upload",
        "host": socket.gethostname(),
        "event": "b2_upload_failed",
        "time": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
        "stamp": stamp,
        "failed": [{"name": f["name"], "error": f.get("error")} for f in failed],
        "ok_count": ok_count,
        "fail_count": len(failed),
        "summary": summary,
    }


def send_alert(payload: dict, webhook_env: str, dry_run: bool = False) -> int | None:
    """POST one JSON alert. Returns HTTP status, 0 on non-HTTP failure, None if not sent.
    Never logs the URL or any header value."""
    body = json.dumps(payload, sort_keys=True)
    if dry_run:
        log("ALERT dry-run (not sent): " + payload["summary"])
        return None
    cfg = webhook_cfg(webhook_env)
    if cfg is None:
        log(
            f"ALERT not sent: no usable webhook at {webhook_env} "
            f"(missing file or WEBHOOK_URL is not https). {payload['summary']}"
        )
        return None
    headers, _src = build_headers(cfg)
    try:
        req = urllib.request.Request(cfg["WEBHOOK_URL"], data=body.encode(), headers=headers, method="POST")
        with urlopen(req, timeout=WEBHOOK_TIMEOUT) as r:
            log(f"ALERT delivered http {r.status}")
            return r.status
    except urllib.error.HTTPError as e:
        log(f"ALERT delivery failed http {e.code}")
        return e.code
    except Exception as e:
        log(f"ALERT delivery failed {type(e).__name__}")
        return 0


def main(argv: list[str] | None = None) -> int:
    argv = list(sys.argv[1:] if argv is None else argv)
    webhook_env = os.environ.get("SWCCG_B2_WEBHOOK_ENV") or WEBHOOK_ENV_DEFAULT
    dry_run = os.environ.get("SWCCG_B2_ALERT_DRY_RUN", "") in ("1", "true", "yes")
    # Optional flags may appear anywhere; positional ENV_FILE BACKUP_ROOT STAMP stay first-three after stripping flags.
    cleaned: list[str] = []
    i = 0
    while i < len(argv):
        if argv[i] == "--webhook-env" and i + 1 < len(argv):
            webhook_env = argv[i + 1]
            i += 2
            continue
        if argv[i] == "--alert-dry-run":
            dry_run = True
            i += 1
            continue
        cleaned.append(argv[i])
        i += 1
    if len(cleaned) < 3:
        log("Usage: swccg-b2-upload.py ENV_FILE BACKUP_ROOT STAMP")
        return 2
    envf, root, stamp = cleaned[0], cleaned[1], cleaned[2]
    env = load_env(envf)
    missing = [k for k in ("B2_KEY_ID", "B2_APP_KEY") if k not in env or not env[k]]
    if missing:
        log("Missing env keys: " + ", ".join(missing))
        return 2
    basic = base64.b64encode(f"{env['B2_KEY_ID']}:{env['B2_APP_KEY']}".encode()).decode()
    try:
        auth = call(
            "https://api.backblazeb2.com/b2api/v3/b2_authorize_account",
            {"Authorization": "Basic " + basic},
            timeout=API_TIMEOUT,
        )
    except B2Error as e:
        log(str(e))
        return 1
    api = auth["apiInfo"]["storageApi"]
    api_url = api["apiUrl"]
    tok = auth["authorizationToken"]
    bucket_id = env.get("B2_BUCKET_ID") or api.get("bucketId")
    files = list_stamp_files(root, stamp)
    if not files:
        log("nothing to upload for stamp " + stamp)
        return 1
    upload_slot: dict = {"up": None}
    bad: list[dict] = []
    ok_count = 0
    for prefix, path in files:
        size = os.path.getsize(path)
        sha1 = sha1_file(path)
        name = f"{prefix}/{os.path.basename(path)}"
        try:
            remote = upload_with_retries(name, path, size, sha1, api_url, tok, bucket_id, upload_slot)
            row = result_line(name, size, remote=remote)
            ok_count += 1
        except B2Error as e:
            log(f"{name}: FAILED after retries: {e}")
            row = result_line(name, size, error=str(e))
            bad.append(row)
        print(json.dumps(row), flush=True)
    if bad:
        payload = build_alert_payload(stamp, bad, ok_count)
        send_alert(payload, webhook_env, dry_run=dry_run)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
