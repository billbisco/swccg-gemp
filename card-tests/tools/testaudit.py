#!/usr/bin/env python3
"""testaudit.py — score GEMP card test files against the lintable test-quality rules (swccg-guild/work#1438, #1439).

Usage:
  testaudit.py                       audit every *_Tests.java under the card test tree; write
                                     card-tests/audit/baseline.tsv and card-tests/audit/summary.md
  testaudit.py --files A.java B.java audit only these files and print warnings (used by CI on changed files)
  testaudit.py --changed <git-ref>   audit test files changed against <git-ref> and print warnings
  --github                           print warnings as GitHub Actions annotations (::warning file=..,line=..::)

The tool never fails a build: it always exits 0 (warn-only mode, #1439 AC2). Rules that need judgement
(fixture swaps, "does the test reach the state it claims", neighbours of a fix) are review-only and are
listed in REVIEW_ONLY, not guessed.
"""
import argparse, collections, os, re, subprocess, sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
TESTS = os.path.join(ROOT, "src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/cards")
OUT = os.path.join(ROOT, "card-tests/audit")

# rule id -> (short description, #1438 rule / VHD source)
RULES = collections.OrderedDict([
    ("cond-decision", ("Branches on whether a decision or card choice appears (if (scn.XDecisionAvailable/HasCardChoiceAvailable/...)); "
                       "the test can pass whether or not the card works. Use XChooseCard (asserts) or XExpectDecision.", "#1438 rule 12")),
    ("assert-message", ("Assertion with a message string (assertTrue(\"...\", ...)) in a card test.", "style rule 13")),
    ("icon-one-by-one", ("Icon/keyword checked one at a time (getIconCount/hasIcon/hasKeyword) instead of BlueprintIconCheck/BlueprintKeywordCheck.", "VHD stats style")),
    ("no-stats-check", ("File has no exclusive BlueprintIconCheck/BlueprintKeywordCheck stats test.", "VHD stats style")),
    ("try-catch", ("try/catch in a test.", "style")),
    ("sleep", ("Thread.sleep in a test.", "style")),
    ("issue-ref", ("Issue number or URL in a test comment.", "style rule 15")),
    ("pass-ladder", ("Six or more hand-written DSPass/LSPass calls in a row instead of PassAllResponses or a skip helper.", "style")),
    ("diagnostic-throw", ("throw new RuntimeException / diagnostic dump left in a test.", "style")),
    ("rig-modifier", ("Test adds a modifier directly instead of using the real card (VHD on PC 1139/1141).", "#1438 rule 1")),
    ("set-owner", ("Test forces card ownership with setOwner.", "#1438 rule 1/2")),
    ("single-test", ("File has only one @Test.", "coverage")),
])
REVIEW_ONLY = [
    "#1438 rule 2 unused fixture cards", "#1438 rule 3 neighbours of a fix", "#1438 rule 4 same-pattern port",
    "#1438 rule 5 you vs opponent as separate tests", "#1438 rule 6 optional actions both ways / who chooses",
    "#1438 rule 7 order-dependent logic", "#1438 rule 8 copy-pasted engine logic", "#1438 rule 9 engine fix already cured it",
    "#1438 rule 10 multi-draw totals", "#1438 rule 11 nested stacks",
]

COND = re.compile(r"\bif\s*\(\s*!?\s*scn\s*\.\s*(?:DS|LS)?(?:DecisionAvailable|HasCardChoiceAvailable|HasCardChoicesAvailable|AnyDecisionsAvailable|CardPlayAvailable)\s*\(")
ASSERT_MSG = re.compile(r"\bassert(?:True|False|NotNull|Null)\s*\(\s*\"(?:[^\"\\\\]|\\\\.)*\"\s*,")
ASSERT_EQ = re.compile(r"\bassert(?:Equals|NotEquals|Same|NotSame|ArrayEquals)\s*\(")
INCIDENTAL = re.compile(r"activated Force|^\s*\)?\s*\{?\s*(?:scn\.(?:DS|LS)?Pass\w*\(\)\s*;\s*)+\}?\s*$")
ICON1 = re.compile(r"\.(?:getIconCount|hasIcon|hasKeyword)\s*\(")
STATS = re.compile(r"\bBlueprint(?:Icon|Keyword)Check\s*\(")
TRY = re.compile(r"\btry\s*\{")
SLEEP = re.compile(r"\bThread\s*\.\s*sleep\s*\(")
ISSUE = re.compile(r"//.*(?:#\d{2,}|https?://)|/\*.*(?:#\d{2,}|https?://)|^\s*\*.*(?:#\d{2,}|https?://)")
PASS = re.compile(r"\bscn\s*\.\s*(?:DS|LS)Pass\s*\(\s*\)")
THROW = re.compile(r"\bthrow\s+new\s+(?:RuntimeException|IllegalStateException|AssertionError)\s*\(")
RIGMOD = re.compile(r"\.addModifier\s*\(|getModifiersEnvironment\s*\(\s*\)\s*\.\s*add")
OWNER = re.compile(r"\.setOwner\s*\(")
TEST = re.compile(r"@Test\b")


def group(path):
    m = re.search(r"/set(\d+)/", path.replace("\\", "/"))
    if not m: return "no set folder"
    s = int(m.group(1))
    if 1100 <= s < 1200: return "our Virtual Original (11xx)"
    if 1200 <= s < 1300 or 2200 <= s < 2300: return "our Virtual Legacy (12xx/22xx)"
    if 200 <= s < 300: return "PC Virtual (2xx)"
    if s < 200: return "Decipher (1-1xx)"
    return "PC other (3xx-7xx)"


def eq_has_message(code, start):
    """True when an assertEquals-style call starting at code[start] has three top-level arguments and the first is a
    string literal (JUnit 4 message form). Two-argument assertEquals("Title", ...) is an expected value, not a message."""
    depth, args, i, first = 1, 1, start, None
    while i < len(code) and depth:
        c = code[i]
        if c == '"':
            j = i + 1
            while j < len(code) and code[j] != '"':
                j += 2 if code[j] == "\\" else 1
            if first is None and args == 1 and code[start:i].strip() == "": first = True
            i = j
        elif c in "([{": depth += 1
        elif c in ")]}": depth -= 1
        elif c == "," and depth == 1: args += 1
        i += 1
    return bool(first) and args >= 3


def audit_file(path):
    hits = collections.defaultdict(list)
    try:
        lines = open(path, encoding="utf-8", errors="replace").read().split("\n")
    except OSError:
        return hits
    run, run_start = 0, 0
    tests = 0
    has_stats = False
    for i, line in enumerate(lines, 1):
        code = line.split("//")[0] if "http" not in line else line
        cm = COND.search(code)
        if cm and not INCIDENTAL.search(code[cm.end():].split(")", 1)[-1]) and "activated Force" not in code:
            hits["cond-decision"].append(i)
        if ASSERT_MSG.search(code) or any(eq_has_message(code, m.end()) for m in ASSERT_EQ.finditer(code)):
            hits["assert-message"].append(i)
        if ICON1.search(code) and len(ICON1.findall(code)) < 2:  # two calls on one line compare states, not count icons
            hits["icon-one-by-one"].append(i)
        if STATS.search(code): has_stats = True
        if TRY.search(code): hits["try-catch"].append(i)
        if SLEEP.search(code): hits["sleep"].append(i)
        if ISSUE.search(line): hits["issue-ref"].append(i)
        if THROW.search(code): hits["diagnostic-throw"].append(i)
        if RIGMOD.search(code): hits["rig-modifier"].append(i)
        if OWNER.search(code): hits["set-owner"].append(i)
        if TEST.search(line): tests += 1
        n = len(PASS.findall(code))
        if n and code.strip().replace(" ", "").replace(";", "").replace("scn.DSPass()", "").replace("scn.LSPass()", "") == "":
            if run == 0: run_start = i
            run += n
        elif code.strip() == "":
            pass
        else:
            if run >= 6: hits["pass-ladder"].append(run_start)
            run = 0
        if n and code.strip().replace(" ", "").replace(";", "").replace("scn.DSPass()", "").replace("scn.LSPass()", "") != "" and n >= 6:
            hits["pass-ladder"].append(i)
    if run >= 6: hits["pass-ladder"].append(run_start)
    if os.path.basename(path).startswith("Card_") and not has_stats and tests:
        hits["no-stats-check"].append(1)
    if tests == 1: hits["single-test"].append(1)
    return hits


def all_test_files():
    for d, _, fs in os.walk(TESTS):
        for f in fs:
            if f.endswith("_Tests.java") or f.endswith("Test.java") or f.endswith("Tests.java"):
                yield os.path.join(d, f)


def rel(p): return os.path.relpath(p, ROOT).replace("\\", "/")


def write_baseline(files):
    os.makedirs(OUT, exist_ok=True)
    per_group = collections.defaultdict(lambda: collections.Counter())
    files_in_group = collections.Counter()
    rows = []
    for p in sorted(files):
        h = audit_file(p)
        g = group(p); files_in_group[g] += 1
        for r in h: per_group[g][r] += 1
        rows.append((rel(p), g, h))
    with open(os.path.join(OUT, "baseline.tsv"), "w", encoding="utf-8", newline="\n") as f:
        f.write("file\tgroup\t" + "\t".join(RULES) + "\n")
        for r, g, h in rows:
            f.write(r + "\t" + g + "\t" + "\t".join(",".join(map(str, h[k])) if k in h else "" for k in RULES) + "\n")
    tot = collections.Counter(); [tot.update(c) for c in per_group.values()]
    groups = sorted(files_in_group)
    md = ["# Card test audit — summary", "",
          "Generated by `card-tests/tools/testaudit.py` (swccg-guild/work#1439). Numbers are **files** that break each rule at least once.",
          "Per-file detail with line numbers: [baseline.tsv](baseline.tsv). Rules are lintable approximations of the #1438 checklist; "
          "review-only rules are listed at the end.", "",
          "| Rule | All files (%d) | %s | Meaning |" % (len(rows), " | ".join("%s (%d)" % (g, files_in_group[g]) for g in groups)),
          "|---|---|" + "---|" * len(groups) + "---|"]
    for k, (desc, src) in RULES.items():
        md.append("| `%s` | %d | %s | %s (%s) |" % (k, tot[k], " | ".join(str(per_group[g][k]) for g in groups), desc, src))
    md += ["", "Review-only rules (not linted): " + "; ".join(REVIEW_ONLY) + "."]
    open(os.path.join(OUT, "summary.md"), "w", encoding="utf-8", newline="\n").write("\n".join(md) + "\n")
    print("\n".join(md))


def warn(files, github):
    n = 0
    for p in files:
        if not os.path.exists(p): continue
        for k, ls in audit_file(p).items():
            for ln in ls:
                n += 1
                msg = "[testaudit %s] %s" % (k, RULES[k][0])
                if github: print("::warning file=%s,line=%d::%s" % (rel(p), ln, msg))
                else: print("%s:%d: %s" % (rel(p), ln, msg))
    print("testaudit: %d warning(s) in %d file(s) (warn-only; see card-tests/audit/summary.md)" % (n, len(files)))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--files", nargs="*")
    ap.add_argument("--changed")
    ap.add_argument("--github", action="store_true")
    a = ap.parse_args()
    if a.changed:
        out = subprocess.run(["git", "diff", "--name-only", "--diff-filter=AM", a.changed, "--"], cwd=ROOT, capture_output=True, text=True).stdout.split()
        files = [os.path.join(ROOT, f) for f in out if f.endswith(".java") and "/src/test/" in f and "/cards/" in f]
        warn(files, a.github)
    elif a.files is not None:
        warn([os.path.abspath(f) for f in a.files], a.github)
    else:
        write_baseline(list(all_test_files()))
    return 0


if __name__ == "__main__":
    sys.exit(main())
