#!/usr/bin/env python3
"""Rebuild the known wiki achievement pictures used by Play.

Play builds direct /wiki/images/ addresses from the achievement name. A few wiki
files drop "?" or write ": " as " - ", and some catalog names have no picture.
This script writes those facts from a saved wiki file list so the first request
hits the file that exists.

  python3 tools/achievement-wiki-files.py [wiki-file-list.tsv]

The list is tab-separated: wiki file name, then the direct URL. Obtain a fresh
list from the wiki (every file named Achievement_*), save it, and run this
script. Do not probe missing names over HTTP.

Pictures uploaded after the list was saved still show: Play tries the usual
file names when a catalog name is not in the snapshot. Refresh this list so
those names are known and missing pictures stay blank without a request.
"""
from __future__ import annotations

import hashlib
import json
import sys
import urllib.parse
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_LIST = ROOT / "src/gemp-swccg-async/src/test/resources/achievement-files.txt"
OUT = ROOT / "src/gemp-swccg-async/src/main/web/js/gemp-016/achievementWikiFiles.js"
BUILDER = ROOT / "src/gemp-swccg-async/src/main/web/js/gemp-016/achievementImages.js"
GAME_UI = ROOT / "src/gemp-swccg-async/src/main/web/js/gemp-016/gameUi.js"
CATALOG_DIR = ROOT / "src/gemp-swccg-server/src/main/resources/achievements"
METALS = ("black", "silver", "gold")
BEGIN = "/* achievement-images:begin */\n"
END = "/* achievement-images:end */\n"


def wiki_url(filename: str) -> str:
    digest = hashlib.md5(filename.encode("utf-8")).hexdigest()
    encoded = urllib.parse.quote(filename, safe="-_.~")
    return f"https://swccg.com/wiki/images/{digest[0]}/{digest[:2]}/{encoded}"


def file_name(achievement: str, metal: str) -> str:
    return ("Achievement " + achievement + " " + metal + ".png").replace(" ", "_")


def variants(name: str) -> list[str]:
    names = [name]
    plain = name.replace("?", "").replace(": ", " - ").replace(":", " - ")
    if plain != name:
        names.append(plain)
    return names


def load_wiki(path: Path) -> dict[str, str]:
    files = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        name, url = line.split("\t", 1)
        files[name] = url
        expected = wiki_url(name)
        if expected != url:
            raise SystemExit(f"URL does not match the wiki path for {name}: {url} != {expected}")
    return files


def load_catalog() -> list[dict]:
    rows = []
    seen = set()

    def read(path: Path) -> None:
        if not path.exists():
            return
        for row in json.loads(path.read_text(encoding="utf-8")):
            if row and row.get("id") and row["id"] not in seen:
                seen.add(row["id"])
                rows.append(row)

    read(CATALOG_DIR / "catalog.json")
    for i in range(1, 100):
        read(CATALOG_DIR / f"catalog-b{i:02d}.json")
    return rows


def js_string(value: str) -> str:
    return json.dumps(value, ensure_ascii=False)


def main() -> None:
    listing = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_LIST
    wiki = load_wiki(listing)
    pictures = sorted(
        name for name in wiki
        if name.startswith("Achievement_") and name.endswith(("_black.png", "_silver.png", "_gold.png"))
    )

    missing = []
    for row in load_catalog():
        if str(row.get("id", "")).startswith("test-"):
            continue
        name = row.get("name") or row["id"]
        found = False
        for metal in METALS:
            for variant in variants(name):
                if file_name(variant, metal) in wiki:
                    found = True
                    break
            if found:
                break
        if not found:
            missing.append(name)
    missing = sorted(set(missing), key=str.lower)

    lines = [
        "/**",
        " * Wiki files named Achievement_*_black/silver/gold.png, and catalog names with no such file.",
        " * Refresh from a saved wiki file list (do not probe missing names over HTTP):",
        " *   python3 tools/achievement-wiki-files.py path/to/achievement-files.txt",
        " * Pictures uploaded after this snapshot still show: a name that is not listed here is tried",
        " * under the usual file names. Refresh so a newly pictured achievement is known, and so a",
        " * name that still has no picture stays blank without a request.",
        " */",
        "var AchievementWikiFiles = {",
    ]
    for i, name in enumerate(pictures):
        comma = "," if i + 1 < len(pictures) else ""
        lines.append(f"    {js_string(name)}: 1{comma}")
    lines.append("};")
    lines.append("var AchievementWikiMissing = {")
    for i, name in enumerate(missing):
        comma = "," if i + 1 < len(missing) else ""
        lines.append(f"    {js_string(name)}: 1{comma}")
    lines.append("};")
    lines.append("")
    snapshot = "\n".join(lines)
    OUT.write_text(snapshot, encoding="utf-8")
    splice_game_ui(snapshot, BUILDER.read_text(encoding="utf-8"))
    print(f"wrote {OUT} ({len(pictures)} files, {len(missing)} names with no picture)")


def splice_game_ui(snapshot: str, builder: str) -> None:
    """game.html already loads gameUi.js. Keep the picture builder there so the first visit stays inside the file budget."""
    block = BEGIN + snapshot + "\n" + builder.rstrip() + "\n" + END
    text = GAME_UI.read_text(encoding="utf-8")
    if BEGIN in text and END in text:
        pre, rest = text.split(BEGIN, 1)
        _, post = rest.split(END, 1)
        text = pre + block + post.lstrip("\n")
    else:
        text = block + text
    GAME_UI.write_text(text, encoding="utf-8")


if __name__ == "__main__":
    main()
