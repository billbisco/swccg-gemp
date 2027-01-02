#!/usr/bin/env python3
"""Fails when a test class of the source tree has no report, so a test can't be skipped without a word.

  python3 tools/check_tests_ran.py            after `mvn verify` in src/

The build is green when a test class is never started: its name does not match Surefire's patterns, or its module has no
engine for the kind of test it is (JUnit 4 needs junit-vintage-engine). This compares every class that holds or inherits
tests with target/surefire-reports. A class that is left out on purpose is in NOT_IN_THE_BUILD, with the reason.
"""
import re
import sys
from pathlib import Path

SRC = Path(__file__).resolve().parents[1] / "src"
NOT_IN_THE_BUILD = {
    "com.gempukku.swccgo.ai.LargeDeckBenchmark": "a measurement, run by hand with -Dgemp.bench=true",
    "com.gempukku.swccgo.ai.BoardScalingBenchmark": "a measurement, run by hand with -Dgemp.bench=true",
    "com.gempukku.swccgo.hall.MinigameViewsDump": "writes tools/minigame-views for the phone check, run by hand with -Dminigame.views=FOLDER",
    "com.gempukku.swccgo.async.handler.FreeTablePreview": "a local server for the free table, run by hand (docs/free-table.md)",
    "com.gempukku.swccgo.odds.OddsPreview": "a local preview of the page, run by hand with ODDS_PREVIEW_PORT set",
}
COMMENT = re.compile(r'"(?:\\.|[^"\\\n])*"|/\*.*?\*/|//[^\n]*', re.S)
TEST = re.compile(r"@(?:org\.junit\.(?:jupiter\.api\.)?)?(?:Test|ParameterizedTest|RepeatedTest|TestFactory|TestTemplate)\b")
CLASS = re.compile(r"^((?:(?:public|final|abstract|sealed|non-sealed|strictfp)\s+)*)class\s+(\w+)(?:<[^{]*?>)?(?:\s+extends\s+([\w.]+))?", re.M)


def classes(module):
    """{full name: (is abstract, has tests of its own, name of the class it extends)}, top-level classes only"""
    out = {}
    for f in sorted((module / "src/test/java").rglob("*.java")):
        text = COMMENT.sub(lambda m: '""' if m[0][0] == '"' else " ", f.read_text("utf-8"))
        package = re.search(r"^\s*package\s+([\w.]+)", text, re.M)
        found = list(CLASS.finditer(text))
        for n, m in enumerate(found):
            body = text[m.end():found[n + 1].start() if n + 1 < len(found) else len(text)]
            parent = m[3]
            if parent and "." not in parent:
                imported = re.search(r"^\s*import\s+([\w.]+\.%s)\s*;" % parent, text, re.M)
                parent = imported[1] if imported else (package[1] + "." if package else "") + parent
            out[(package[1] + "." if package else "") + m[2]] = ("abstract" in m[1], bool(TEST.search(body)), parent)
    return out


def main():
    missing, total = [], 0
    for module in sorted(p.parent for p in SRC.glob("*/pom.xml")):
        known = classes(module)

        def has_tests(name, seen=()):
            c = known.get(name)
            return bool(c) and name not in seen and (c[1] or has_tests(c[2], seen + (name,)))

        want = {n for n, c in known.items() if not c[0] and has_tests(n)}
        ran = {f.name[5:-4] for f in (module / "target/surefire-reports").glob("TEST-*.xml")}
        lost = sorted(n for n in want - ran if n not in NOT_IN_THE_BUILD)
        print("%-20s %5d test classes, %5d without a report" % (module.name, len(want), len(lost)))
        missing += ["%s: %s" % (module.name, n) for n in lost]
        total += len(want)
    if not total:
        sys.exit("no test classes found under %s" % SRC)
    if missing:
        sys.exit("These test classes never ran. Give the class a name that ends in Tests, or its module the right JUnit engine:\n  "
                 + "\n  ".join(missing))


if __name__ == "__main__":
    main()
