#!/usr/bin/env python3
"""Runs the browser checks (tools/*-check.py), one after the other, with one summary. GitHub does the same (docs/browser-checks.md).

    tools/run-checks.py                             all of them, in Chromium
    tools/run-checks.py undo hall-browser           these scripts; "hall-browser:decks" is one part of a script
    tools/run-checks.py --engine firefox            in Firefox (or webkit)
    tools/run-checks.py --shard 2/5                 the second of five shares of about the same length
    tools/run-checks.py --list                      what there is, how long it takes, and what does not run where

A script is found by its name, and says what is special about it in comments:
    # run-checks: arguments {games}/boards {pictures}     default: {pictures} and the part, or --shots {pictures} for a script with argparse; {games} is tools/check-games
    # run-checks: parts formats finding ...               it can be run in these parts, each a run of its own
    # run-checks: not here: the reason, in other.yml      another workflow runs it; that the file names it is checked
    # run-checks: not in webkit: the reason               it is left out in this browser

Failures that are known, each with its reason, are in check-known.json. They don't fail a run; one that is gone does: take it out.
"""
import argparse, collections, glob, json, os, re, signal, subprocess, sys, time

HERE = os.path.dirname(os.path.abspath(__file__))
SECONDS = os.path.join(HERE, "check-seconds.json")    # how long each took on GitHub; one that is not in it counts as a minute
KNOWN = os.path.join(HERE, "check-known.json")
ENGINES = {"chromium": "Chromium", "firefox": "Firefox", "webkit": "WebKit"}
GOOD = re.compile(r"^ok\s+(.*)")
BAD = re.compile(r"^(?:WRONG|FAILED|FAIL)\s+(.*)")


def everything():
    """[(name, script, part or None, {"arguments": ..., "not in webkit": reason, ...})]"""
    found = []
    for path in sorted(glob.glob(os.path.join(HERE, "*-check.py"))):
        with open(path, encoding="utf-8") as file:
            text = file.read()
        said = re.findall(r"^# run-checks: (arguments|parts|not here:|not in \w+:) *(.*)", text, re.M)
        more = {what.rstrip(":"): value.strip() for what, value in said}
        if "argparse" in text:    # one with named options gets its folder by name, or nothing
            more.setdefault("arguments", "--shots {pictures}" if re.search(r"""add_argument\(['"]--shots""", text) else "")
        name = os.path.basename(path)[:-len("-check.py")]
        found += [(name + ":" + part if part else name, path, part, more) for part in more.get("parts", "").split() or [None]]
    return found


def astray():
    """Scripts that say another workflow runs them, and it does not."""
    wrong = []
    for name, path, part, more in everything():
        if "not here" in more:
            other = re.search(r"[\w-]+\.yml", more["not here"])
            flow = other and os.path.join(HERE, "..", ".github", "workflows", other[0])
            if not other or not os.path.exists(flow) or os.path.basename(path) not in open(flow, encoding="utf-8").read():
                wrong.append("%s says it runs in another workflow, and it does not" % os.path.basename(path))
    return wrong


def settle(result, lines):
    """Takes the known failures out of a result; one that is good again is a failure: its entry must go."""
    with open(KNOWN, encoding="utf-8") as file:
        mine = [e for e in json.load(file)["failures"] if e["check"] == result["name"] and result["engine"] in e.get("engine", ENGINES)]
    for e in mine:
        same = [f for f in result["failures"] if f["what"].startswith(e["what"])]
        result["failures"] = [f for f in result["failures"] if f not in same]
        result["known"] += len(same)
        if not same and any(GOOD.match(line) and GOOD.match(line)[1].startswith(e["what"]) for line in lines):
            result["failures"].append({"what": "a known failure is gone, take it out of tools/check-known.json: " + e["what"], "pictures": []})


def chosen(names, engine):
    checks = everything()
    if names:
        unknown = [n for n in names if not any(n in (c[0], c[0].split(":")[0]) for c in checks)]
        if unknown:
            sys.exit("no such check: %s (see --list)" % ", ".join(unknown))
        return [c for c in checks if c[0] in names or c[0].split(":")[0] in names]
    return [c for c in checks if "not here" not in c[3] and "not in " + engine not in c[3]]


def seconds():
    with open(SECONDS, encoding="utf-8") as file:
        return collections.defaultdict(lambda: 60, json.load(file))


def share(checks, i, n):
    """The longest first, each to the share that has least so far."""
    known, shares = seconds(), [[0, []] for _ in range(n)]
    for check in sorted(checks, key=lambda c: (-known[c[0]], c[0])):
        least = min(shares, key=lambda s: s[0])
        least[0] += known[check[0]]
        least[1].append(check)
    return shares[i - 1][1]


def run(check, engine, out, limit):
    name, path, part, more = check
    label = name.replace(":", "-")
    pictures = os.path.join(out, "all-pictures", engine, label)
    words = more.get("arguments", "{pictures}" + (" {part}" if part else "")).split()
    arguments = [w.format(games=os.path.join(HERE, "check-games"), pictures=pictures, part=part) for w in words]
    environment = {**os.environ, "ENGINE": engine, "CHECK_PICTURES": os.path.join(out, "pictures", engine, label), "PYTHONUNBUFFERED": "1", "PYTHONIOENCODING": "utf-8"}
    began, lines = time.time(), []
    log = os.path.join(out, "logs", engine, label + ".txt")
    os.makedirs(os.path.dirname(log), exist_ok=True)
    process = subprocess.Popen([sys.executable, path] + arguments, env=environment, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True, encoding="utf-8", errors="replace", start_new_session=True)

    def stop(*_):
        lines.append("stopped after %d minutes" % (limit // 60))
        os.killpg(process.pid, signal.SIGKILL)    # with its browser
    signal.signal(signal.SIGALRM, stop)
    signal.alarm(limit)
    with open(log, "w", encoding="utf-8") as file:
        for line in process.stdout:
            lines.append(line.rstrip("\n"))
            file.write(line)
            print(line, end="", flush=True)
    code = process.wait()
    signal.alarm(0)

    result = {"name": name, "engine": engine, "script": "tools/" + os.path.basename(path), "seconds": round(time.time() - began), "code": code,
              "checks": sum(line.startswith("ok ") or bool(re.search(r"\sok$", line)) or bool(BAD.match(line)) for line in lines), "failures": [], "known": 0}
    after = False    # right after a failure: its details follow
    for line in lines:
        bad, picture = BAD.match(line), re.match(r"\s+picture: (.*)", line)
        if bad:
            result["failures"].append({"what": bad[1], "pictures": []})
        elif picture and "broke-off" in picture[1]:
            result.setdefault("broken", []).append(picture[1])
        elif picture and result["failures"]:
            result["failures"][-1]["pictures"].append(picture[1])
        elif after and re.match(r"\s{8}", line) and len(result["failures"][-1]["what"]) < 600:    # what was seen, in lines of its own
            result["failures"][-1]["what"] += "   " + line.strip()
        after = bool(bad) or after and line.startswith(" ")
    broken = [line for line in lines if re.match(r"[\w.]*(Error|Exception)(:|$)|stopped after", line) and "CancelledError" not in line]    # cancelled: a page closed while it was still asking for something
    if code and (broken or not result["failures"]):
        why = broken or [line for line in lines if line.strip()] or ["it said nothing"]
        where = [line.strip() for line in lines if re.match(r'\s+File ".*-check.py", line', line)]
        result["failures"].append({"what": "the script broke off: " + why[-1] + (" (%s)" % re.sub(r'File ".*/', "", where[-1]).replace('"', "") if where else ""), "pictures": result.pop("broken", [])})
    elif not result["checks"] and not code:
        result["failures"].append({"what": "it checked nothing", "pictures": []})
    settle(result, lines)
    return result


def summary(results, link=None):
    """Markdown for the summary of a run on GitHub."""
    text = lambda s: re.sub(r"([\\`*_{}\[\]<>|#])", r"\\\1", re.sub(r"(\s|\\n)+", " ", s))
    wrong = [r for r in results if r["failures"]]
    out = ["## Browser checks: " + ("%d of %d scripts found something wrong" % (len(wrong), len(results)) if wrong else "all %d checks are good" % sum(r["checks"] for r in results)), ""]
    if wrong:
        out += [("Pictures and logs: [download them](%s); the names below are files in it." % link) if link else "Pictures and logs are in the artifacts of this run.", ""]
        for r in wrong:
            again = "tools/run-checks.py %s%s" % (r["name"], "" if r["engine"] == "chromium" else " --engine " + r["engine"])
            out += ["### %s in %s" % (r["name"], ENGINES[r["engine"]]), "", "Again on a computer: `%s`" % again, ""]
            for failure in r["failures"][:20]:
                what, saw = (re.split(r"\s{3,}", failure["what"], maxsplit=1) + [""])[:2]
                out.append("- **%s** %s" % (text(what), text(saw[:400])) + "".join("<br>picture: `pictures/%s/%s/%s`" % (r["engine"], r["name"].replace(":", "-"), p) for p in failure["pictures"]))
            out += ["- and %d more, see the log" % (len(r["failures"]) - 20)] * (len(r["failures"]) > 20) + [""]
    out += ["<details><summary>All scripts</summary>", "", "| Script | Browser | Checks | Failures | Known | Seconds |", "| --- | --- | ---: | ---: | ---: | ---: |"]
    out += ["| %s%s | %s | %d | %s | %s | %d |" % ("❌ " if r["failures"] else "", r["name"], ENGINES[r["engine"]], r["checks"], len(r["failures"]) or "", r["known"] or "", r["seconds"]) for r in sorted(results, key=lambda r: (not r["failures"], r["name"], r["engine"]))] + ["", "</details>"]
    return "\n".join(out) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("names", nargs="*", help="scripts or parts, without -check.py")
    parser.add_argument("--engine", choices=ENGINES, default=os.environ.get("ENGINE") or "chromium")
    parser.add_argument("--shard", default="1/1", metavar="i/n")
    parser.add_argument("--out", default="check-results", help="folder for logs, pictures and results.json")
    parser.add_argument("--limit", type=int, default=600, help="seconds after which a script is stopped")
    parser.add_argument("--list", action="store_true")
    parser.add_argument("--shares", type=int, metavar="SECONDS", help='prints ["1/n", ...], enough shares that none takes longer')
    parser.add_argument("--report", metavar="FOLDER", help="runs nothing: prints the summary of all results*.json under a folder")
    parser.add_argument("--link", help="where the pictures can be downloaded, for --report")
    parser.add_argument("--expect", type=int, help="for --report: so many results must be there")
    args = parser.parse_args()

    if args.report:
        files = sorted(glob.glob(os.path.join(args.report, "**", "results*.json"), recursive=True))
        results = []
        for path in files:
            with open(path, encoding="utf-8") as file:
                results += json.load(file)
        print(summary(results, args.link))
        if args.expect and len(files) != args.expect:
            print("**%d of %d machines did not finish**, see their logs." % (args.expect - len(files), args.expect))
        return 1 if any(r["failures"] for r in results) or not files or args.expect and len(files) != args.expect else 0
    if args.list:
        known = seconds()
        for name, path, part, more in everything():
            left_out = ["%s: %s" % (k, v) for k, v in more.items() if k.startswith("not ")]
            print("%-28s %4s s  %s" % (name, known[name] if name in known else "?", "; ".join(left_out)))
        return 0
    checks = chosen(args.names, args.engine)
    if args.shares:
        if astray():
            sys.exit("\n".join(astray()))
        n = max(1, -(-sum(seconds()[c[0]] for c in checks) // args.shares))
        print(json.dumps(["%d/%d" % (i + 1, n) for i in range(n)]))
        return 0

    i, n = map(int, args.shard.split("/"))
    results, out = [], os.path.abspath(args.out)
    os.makedirs(out, exist_ok=True)
    github = bool(os.environ.get("GITHUB_ACTIONS"))
    for check in share(checks, i, n):
        print("%s%s in %s" % ("::group::" if github else "\n== ", check[0], args.engine), flush=True)
        result = run(check, args.engine, out, args.limit)
        if any("Target crashed" in f["what"] for f in result["failures"]):    # the browser itself fell over, for want of memory: that says nothing about the page
            print("the browser crashed, once more", flush=True)
            result = run(check, args.engine, out, args.limit)
        results.append(result)
        if github:
            print("::endgroup::")
            for failure in result["failures"][:5]:
                print("::error file=%s,title=%s in %s::%s" % (result["script"], result["name"].replace(":", " "), args.engine, failure["what"][:300].replace("%", "%25")))
        print("%s %s: %d checks, %d failures, %d s" % ("ok    " if not result["failures"] else "FAILED", result["name"], result["checks"], len(result["failures"]), result["seconds"]), flush=True)
        with open(os.path.join(out, "results-%s-%d.json" % (args.engine, i)), "w", encoding="utf-8") as file:    # after each: a machine that is stopped still tells what it had
            json.dump(results, file, indent=1)
    wrong = [r for r in results if r["failures"]]
    print("\n%d scripts, %d checks, %d s" % (len(results), sum(r["checks"] for r in results), sum(r["seconds"] for r in results)))
    for r in wrong:
        for failure in r["failures"]:
            print("FAILED %s: %s" % (r["name"], failure["what"][:300]) + "".join("\n       picture: " + os.path.join(out, "pictures", r["engine"], r["name"].replace(":", "-"), p) for p in failure["pictures"]))
    print("all good" if not wrong else "%d scripts found something wrong; logs are in %s" % (len(wrong), out))
    return 1 if wrong else 0


if __name__ == "__main__":
    sys.exit(main())
