#!/usr/bin/env python3
"""actionids.py: find cards that would stop a game because of how they use a GameTextActionId (swccg-guild/work#1737).

GameConditions throws when a card asks "once per game?" with an id not registered as per game, or searches a pile with
an id not registered as a pile search. Tests miss it when they never bring the card into play.

Reports, one per line: card class, line, id, what is missing. Exit code 1 when anything is found.
"""
import os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
IDS = os.path.join(ROOT, "src/gemp-swccg-common/src/main/java/com/gempukku/swccgo/common/GameTextActionId.java")
CARDS = os.path.join(ROOT, "src/gemp-swccg-cards/src/main/java/com/gempukku/swccgo/cards")
PER_GAME = re.compile(r"\b(?:is(?:Once|Twice|ThreeTimes|FourTimes)PerGame|canUseCardCountTimesPerGame)\s*\(")
SEARCH = re.compile(r"\bcan(?:Deploy|Take|Play|Search|Retrieve|Stack|Place)\w*From(?:Reserve|Lost|Force|Used)\w*\s*\(|\bcanSearch\w+\s*\(")


def registered():
    src = open(IDS, encoding="utf-8").read()
    ids = {}
    for name, args in re.findall(r"^    ([A-Z][A-Z0-9_]+)\s*(?:\(([^)]*)\))?\s*[,;]", src, re.M):
        a = [x.strip() for x in args.split(",")] if args else []
        ids[name] = (len(a) > 0 and a[0] == "true", len(a) > 1 and a[1] == "true")
    return ids


def call_args(src, start):
    depth, i = 1, start
    while depth and i < len(src):
        depth += (src[i] == "(") - (src[i] == ")")
        i += 1
    return src[start:i - 1]


def main():
    ids, found = registered(), 0
    for d, _, files in os.walk(CARDS):
        for f in sorted(files):
            if not f.endswith(".java") or f == "GameConditions.java":
                continue
            src = open(os.path.join(d, f), encoding="utf-8").read()
            for kind, pattern, flag in (("not per game", PER_GAME, 1), ("not a pile search", SEARCH, 0)):
                for m in pattern.finditer(src):
                    args = call_args(src, m.end())
                    names = re.findall(r"GameTextActionId\.([A-Z][A-Z0-9_]+)", args)
                    if not names:
                        for var in re.findall(r"\b([a-z]\w*(?:ActionId|Id)\w*)\b", args):
                            set_to = re.findall(r"\b%s\s*=\s*(?:[\w.]*GameTextActionId\.)([A-Z][A-Z0-9_]+)" % var, src[:m.start()])
                            names += set_to[-1:]
                    for name in names:
                        if name in ids and not ids[name][flag]:
                            found += 1
                            print("%s:%d %s %s" % (f[:-5], src.count("\n", 0, m.start()) + 1, name, kind))
    print("%d found" % found)
    sys.exit(1 if found else 0)


if __name__ == "__main__":
    main()
