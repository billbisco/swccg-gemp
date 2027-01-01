#!/usr/bin/env python3
"""secondpass_queue.py: rank our own cards for the second pass.

Writes card-tests/queue-second-pass.tsv, highest risk first, for the Virtual Original (11xx) and Virtual
Legacy (12xx) sets. Superseded Legacy versions (22xx) are left out: they follow their 12xx card.

score = 3 * audit + complexity
  audit       weighted hits of testaudit.py's rules in the card's test file; SHARED when only another card's or a
              batch test file names the card, NO_TEST when nothing does
  complexity  lines / 40 + actions + triggers + modifiers + filters / 2, from the card class (and its _BACK class)
Play deck usage and open bug reports are not scored yet (no agreed source); the columns say so with '-'.

Cards in card-tests/second-pass-done.tsv (read against their picture, front and back) carry the date of that pass in the
column second_pass and stand after all others; add a line there for each card that is done.

--group decipher ranks the Decipher sets (1-14, 101-112) instead, into card-tests/queue-decipher.tsv; --group pc
ranks the Players Committee virtual sets (200-229, 601), into card-tests/queue-pc.tsv.

Usage: secondpass_queue.py [--group ours|decipher|pc] [--print N]
"""
import argparse, csv, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
CARDS = os.path.join(ROOT, "src/gemp-swccg-cards/src/main/java/com/gempukku/swccgo/cards")
TESTS = os.path.join(ROOT, "src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/cards")
sys.path.insert(0, HERE)
import testaudit

# A test that can pass on a broken card counts more than a style fault. Hits per rule are capped at CAP.
WEIGHT = {"cond-decision": 3, "rig-modifier": 3, "set-owner": 2, "try-catch": 2, "no-stats-check": 2,
          "single-test": 2, "diagnostic-throw": 1, "icon-one-by-one": 1, "pass-ladder": 1,
          "assert-message": 0.5, "issue-ref": 0.5, "sleep": 1}
CAP = 5
NO_TEST = 20
SHARED = 10
ID = re.compile(r'"(\d+_\d+)\w*"')
GROUPS = {"ours": (r"^set1[12]\d\d$", "queue-second-pass.tsv"),
          "decipher": (r"^set(\d|1[0-4]|10[1-9]|11[0-2])$", "queue-decipher.tsv"),
          "pc": (r"^set(2[01]\d|22\d|601)$", "queue-pc.tsv")}
CLASS = re.compile(r"^Card(\d+)_(\d+)(\w*)\.java$")
TITLE = re.compile(r"super\((?:.|\n)*?(?:Title\.(\w+)|\"((?:[^\"\\]|\\.)+)\")")


DONE = os.path.join(ROOT, "card-tests", "second-pass-done.tsv")


def second_pass_dates():
    if not os.path.exists(DONE):
        return {}
    with open(DONE, encoding="utf-8", newline="") as fh:
        return {r["id"]: r["date"] for r in csv.DictReader(fh, delimiter="\t")}


def complexity(src):
    n = lambda p: len(re.findall(p, src))
    return round(src.count("\n") / 40 + n(r"new \w*Action\(") + n(r"TriggerConditions\.")
                 + n(r"modifiers\.add\(|new \w+Modifier\(") + n(r"Filters\.") / 2, 1)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--print", type=int, default=0, metavar="N")
    ap.add_argument("--group", choices=sorted(GROUPS), default="ours")
    args = ap.parse_args()
    sets, out = re.compile(GROUPS[args.group][0]), os.path.join(ROOT, "card-tests", GROUPS[args.group][1])
    rows, named, done = [], {}, second_pass_dates()
    for path in testaudit.all_test_files():
        for i in set(ID.findall(open(path, encoding="utf-8", errors="replace").read())):
            st, num = i.split("_")
            named.setdefault("%s_%d" % (st, int(num)), []).append(os.path.basename(path)[:-5])
    for s in sorted(d for d in os.listdir(CARDS) if sets.match(d)):
        for side in ("light", "dark"):
            folder = os.path.join(CARDS, s, side)
            for f in sorted(os.listdir(folder)) if os.path.isdir(folder) else []:
                m = CLASS.match(f)
                if not m or m.group(3) == "_BACK":
                    continue
                src = open(os.path.join(folder, f), encoding="utf-8").read()
                back = os.path.join(folder, f[:-5] + "_BACK.java")
                t = TITLE.search(src)
                title = (t.group(2) or t.group(1).replace("_", " ")) if t else "?"
                if m.group(3):  # an older text of a card: its class has no title of its own
                    t = re.search(r"\* Title: (.+)", src)
                    title = t.group(1).strip() if t else title
                test = os.path.join(TESTS, s, side, "Card_%s_%s%s_Tests.java" % m.groups())
                if os.path.exists(test):
                    hits = {k: v for k, v in testaudit.audit_file(test).items() if v}
                    audit = sum(WEIGHT.get(k, 1) * min(CAP, len(v)) for k, v in hits.items())
                    note = " ".join("%s:%d" % (k, len(v)) for k, v in sorted(hits.items()))
                    tests = len(re.findall(r"@Test\b", open(test, encoding="utf-8").read()))
                elif named.get("%s_%d" % (m.group(1), int(m.group(2)))):
                    where = sorted(named["%s_%d" % (m.group(1), int(m.group(2)))])
                    audit, note, tests = SHARED, "named only in " + " ".join(where[:3]), 0
                else:
                    audit, note, tests = NO_TEST, "no test names it", 0
                cx = complexity(src)
                if os.path.exists(back):
                    cx = round(cx + complexity(open(back, encoding="utf-8").read()), 1)
                rows.append(["%s_%d%s" % (m.group(1), int(m.group(2)), m.group(3)), title, side,
                             round(3 * audit + cx, 1), audit, cx, tests, "-", "-", note])
                rows[-1].append(done.get(rows[-1][0], "-"))
    rows.sort(key=lambda r: (r[-1] != "-", -r[3], r[0]))
    with open(out, "w", newline="", encoding="utf-8") as fh:
        w = csv.writer(fh, delimiter="\t", lineterminator="\n")
        w.writerow("rank id title side score audit complexity tests play_usage bug_reports violations second_pass".split())
        w.writerows([i] + r for i, r in enumerate(rows, 1))
    print("%d cards -> %s" % (len(rows), os.path.relpath(out, ROOT)))
    for i, r in enumerate(rows[:args.print], 1):
        print(i, *r, sep=" | ")


if __name__ == "__main__":
    main()
