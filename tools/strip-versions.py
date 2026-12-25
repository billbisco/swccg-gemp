#!/usr/bin/env python3
"""Removes version strings (js/x.js?v=20261225-a) from the pages; docs/web-files.md says why there are none.

    tools/strip-versions.py            all pages, scripts and styles of this checkout
    tools/strip-versions.py --merge    first settles files that are in conflict in a merge: merges them again with the
                                       strings removed from both sides, which leaves only the real conflicts

Kept: /js/swccg-auth.js, which nginx serves from outside this repository, and pictures and sound, which browsers keep.
"""
import os
import re
import subprocess
import sys
import tempfile

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
WEB = "src/gemp-swccg-async/src/main/web"
OTHERS = ("js/jquery/", "epic-duel/")
VERSION = re.compile(rb"((?<![\w./:-])(?!/js/swccg-auth\.js)/?[\w.-][\w./-]*\.(?:js|css|html))\?v=[^\"' )>]*")   # as in WebFilesTests


def strip(text):
    return VERSION.sub(rb"\1", text)


def git(*args):
    return subprocess.run(["git", "-C", ROOT, *args], capture_output=True)


def settle():
    """A conflict that was only about version strings is gone afterwards."""
    for path in git("diff", "--name-only", "--diff-filter=U", "--", WEB).stdout.decode().splitlines():
        sides = [git("show", ":%d:%s" % (stage, path)) for stage in (2, 1, 3)]   # ours, base, theirs
        if any(side.returncode for side in sides):
            print("left alone, added or deleted on one side:", path)
            continue
        with tempfile.TemporaryDirectory() as folder:
            names = [os.path.join(folder, name) for name in ("ours", "base", "theirs")]
            for name, side in zip(names, sides):
                with open(name, "wb") as file:
                    file.write(strip(side.stdout))
            merged = subprocess.run(["git", "merge-file", "-p", "-L", "ours", "-L", "base", "-L", "theirs", *names], capture_output=True)
        if merged.returncode < 0 or merged.returncode > 127:
            sys.exit("git merge-file failed for %s: %s" % (path, merged.stderr.decode()))
        with open(os.path.join(ROOT, path), "wb") as file:
            file.write(merged.stdout)
        if merged.returncode == 0:
            git("add", "--", path)
        print("%s: %s" % (path, "settled" if merged.returncode == 0 else "%d real conflicts left" % merged.returncode))


def main():
    if sys.argv[1:] == ["--merge"]:
        settle()
    elif sys.argv[1:]:
        sys.exit(__doc__)
    web = os.path.join(ROOT, WEB)
    for folder, _, files in os.walk(web):
        for name in files:
            path = os.path.join(folder, name)
            inside = os.path.relpath(path, web).replace(os.sep, "/")
            if not name.endswith((".html", ".js", ".css", ".inc")) or inside.startswith(OTHERS):
                continue
            with open(path, "rb") as file:
                old = file.read()
            new = strip(old)
            if new != old:
                with open(path, "wb") as file:
                    file.write(new)
                print("%s: %d removed" % (inside, len(VERSION.findall(old))))


if __name__ == "__main__":
    main()
