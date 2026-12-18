#!/usr/bin/env python3
"""Achievement test checker. See achievement-tests/README.md.

For every catalog id: does Achievement_<id>_Tests.java exist, does it have the required parts, and does it use a
banned shortcut? Writes achievement-tests/audit/coverage.md. Always exits 0.

A retired row ("retired": true in the catalog) is no longer earned. It is listed apart: its file only has to check
the row is retired and that the old moment no longer earns it (recorder + a not-earned assert, no earned assert).

  python3 achievement-tests/tools/achaudit.py            # rewrite audit/coverage.md
  python3 achievement-tests/tools/achaudit.py --print    # also print the summary
"""
import json
import os
import re
import sys
from collections import Counter, OrderedDict

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
CATALOG = os.path.join(ROOT, 'src/gemp-swccg-server/src/main/resources/achievements/catalog.json')
TESTS = os.path.join(ROOT, 'src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements')
OUT = os.path.join(ROOT, 'achievement-tests/audit/coverage.md')

# Banned shortcuts: (rule, regex, meaning)
BANNED = [
    ('award-call', re.compile(r'\b\w+Awards\.\w+\('), 'calls an award class directly'),
    ('fake-state', re.compile(r'setBaseBattleDamage|beginBattle\(|emitEffectResult|new \w+Result\(|\.onFact\(|\.onCardFact\('),
     'fakes engine state'),
    ('rig-modifier', re.compile(r'addModifier|getModifiersEnvironment\(\)\.add'), 'adds a modifier by hand'),
    ('cond-decision', re.compile(r'if\s*\(\s*!?\s*scn\.\w*(DecisionAvailable|HasCardChoiceAvailable|HasCardChoicesAvailable)\('),
     'branches on whether a decision appears'),
    ('game-branch', re.compile(r'^\s*(?:\}\s*else\s+)?(?:if|while)\s*\(.*(?:scn\.|GetCurrentDecision|getText\(\)|Awaiting|GetDecidingPlayer)'
                               r'|^\s*for\s*\([^:]*;[^;]*(?:scn\.|Awaiting|GetCurrentDecision)'),
     'branches or loops on what the game happens to ask (write the steps out; use PassAllResponsesUntil)'),
    ('try-catch', re.compile(r'\btry\s*\{'), 'try/catch'),
    ('sleep', re.compile(r'Thread\.sleep'), 'Thread.sleep'),
    ('issue-ref', re.compile(r'(swccg-guild/work)?#\d{3,}|github\.com/'), 'issue number in a comment'),
]
LADDER = re.compile(r'FormatLadder\.(CLOUD_CITY|ENHANCED_JABBAS_PALACE|DEATH_STAR_II|JPSD|CLASSIC_NO_VIRTUAL|REFLECTIONS_GOLD)')


def file_name(achievement_id):
    return 'Achievement_' + achievement_id.replace('-', '_') + '_Tests.java'


def find_files():
    found = {}
    for dirpath, _, names in os.walk(TESTS):
        for name in names:
            if name.startswith('Achievement_') and name.endswith('_Tests.java'):
                found[name] = os.path.join(dirpath, name)
    return found


def find_helpers():
    """Shared setup files next to the per-achievement tests (e.g. AttackRunHarness.java)."""
    found = []
    for dirpath, _, names in os.walk(TESTS):
        if os.path.normpath(dirpath) == os.path.normpath(TESTS):
            continue  # top-level files are the older rule-level tests
        for name in names:
            if name.endswith('.java') and not name.startswith('Achievement_'):
                found.append(os.path.join(dirpath, name))
    return sorted(found)


def helper_smells(path):
    lines = open(path, encoding='utf-8').read().splitlines()
    smells = {}
    for rule, rx, _ in BANNED:
        if rule == 'issue-ref':
            continue
        hits = [i + 1 for i, line in enumerate(lines) if rx.search(line)]
        if hits:
            smells[rule] = hits
    return smells


def check(path, achievement_id):
    text = open(path, encoding='utf-8').read()
    lines = text.splitlines()
    has = OrderedDict()
    has['catalog row'] = 'AchievementCatalog' in text and achievement_id in text
    has['recorder'] = 'AchievementRecorder.attach' in text
    has['earned'] = 'AssertEarned(' in text or '.Count(' in text
    has['not earned'] = 'AssertNotEarned(' in text or 'AssertNobodyEarned(' in text
    # Ten Games is a season count, not a moment in one game. The file proves it through SeasonGames.
    if achievement_id == 'ten-games' and 'SeasonGames.played' in text and 'PairingState.FORFEIT' in text and 'PairingState.PLAYED' in text:
        has['recorder'] = True
    tests = len(re.findall(r'@Test', text))
    smells = {}
    for rule, rx, _ in BANNED:
        hits = [i + 1 for i, line in enumerate(lines) if rx.search(line)]
        if rule == 'issue-ref':
            hits = [i + 1 for i, line in enumerate(lines) if rx.search(line) and ('//' in line or line.strip().startswith('*'))]
        if hits:
            smells[rule] = hits
    return has, tests, smells


def check_retired(path, achievement_id):
    text = open(path, encoding='utf-8').read()
    has = OrderedDict()
    has['retired row'] = 'AchievementCatalog' in text and achievement_id in text and '.retired()' in text
    has['recorder'] = 'AchievementRecorder.attach' in text
    has['not earned'] = 'AssertNobodyEarned(ID)' in text
    has['no earn of it'] = not re.search(r'AssertEarned\(scn\.\w+, ID\)|Count\(scn\.\w+, ID\)', text)
    return has, len(re.findall(r'@Test', text))


def main():
    catalog = json.load(open(CATALOG, encoding='utf-8'))
    for i in range(1, 100):  # batch files catalog-bNN.json (swccg-guild/work#1673), same order as AchievementCatalog
        part = os.path.join(os.path.dirname(CATALOG), 'catalog-b%02d.json' % i)
        if os.path.exists(part):
            catalog += json.load(open(part, encoding='utf-8'))
    files = find_files()
    rows = []
    status = Counter()
    by_group = {}
    retired = []
    for row in catalog:
        aid = row.get('id')
        if not aid or aid.startswith('test-'):
            continue
        group = row.get('group') or '(none)'
        path = files.get(file_name(aid))
        if row.get('retired'):
            if path is None:
                retired.append((group, aid, row.get('name', ''), 'no test file', '', ''))
            else:
                has, tests = check_retired(path, aid)
                missing = [k for k, v in has.items() if not v]
                rel = os.path.relpath(path, os.path.dirname(OUT))
                retired.append((group, aid, row.get('name', ''), 'incomplete' if missing else 'retired, not earned',
                                '[%d tests](%s)' % (tests, rel), ', '.join(missing)))
            continue
        if path is None:
            st = 'no test file'
            rows.append((group, aid, row.get('name', ''), st, '', '', ''))
        else:
            has, tests, smells = check(path, aid)
            missing = [k for k, v in has.items() if not v]
            if smells:
                st = 'shortcut'
            elif missing:
                st = 'incomplete'
            else:
                st = 'meets standard'
            rel = os.path.relpath(path, os.path.dirname(OUT))
            rows.append((group, aid, row.get('name', ''), st, '[%d tests](%s)' % (tests, rel),
                         ', '.join(missing), '; '.join('%s L%s' % (k, ','.join(map(str, v))) for k, v in smells.items())))
        status[st] += 1
        by_group.setdefault(group, Counter())[st] += 1

    order = ['meets standard', 'incomplete', 'shortcut', 'no test file']
    out = ['# Achievement test coverage', '',
           'Generated by `achievement-tests/tools/achaudit.py`. Standard: [README](../README.md).', '',
           '| Status | Achievements |', '|---|---|']
    out += ['| %s | %d |' % (s, status[s]) for s in order]
    out += ['', '| Group | ' + ' | '.join(order) + ' |', '|---' * (len(order) + 1) + '|']
    for g in sorted(by_group):
        out.append('| %s | ' % g + ' | '.join(str(by_group[g][s]) for s in order) + ' |')
    out += ['', '## Achievements with a test file', '',
            '| Group | Id | Name | Status | File | Missing | Shortcuts |', '|---|---|---|---|---|---|---|']
    out += ['| ' + ' | '.join(r) + ' |' for r in rows if r[3] != 'no test file']
    out += ['', '## No test file yet', '', '| Group | Id | Name |', '|---|---|---|']
    out += ['| %s | %s | %s |' % (r[0], r[1], r[2]) for r in rows if r[3] == 'no test file']
    out += ['', '## Retired (no longer earned)', '',
            'Kept in the catalog so awards stored before retirement still show. Not counted above.', '',
            '| Group | Id | Name | Status | File | Missing |', '|---|---|---|---|---|---|']
    out += ['| ' + ' | '.join(r) + ' |' for r in retired]
    helpers = find_helpers()
    out += ['', '## Shared helpers', '',
            'Setup files the tests call. A shortcut here is a shortcut in every test that uses it.', '',
            '| File | Shortcuts |', '|---|---|']
    for path in helpers:
        smells = helper_smells(path)
        rel = os.path.relpath(path, os.path.dirname(OUT))
        out.append('| [%s](%s) | %s |' % (os.path.basename(path), rel,
                   '; '.join('%s L%s' % (k, ','.join(map(str, v))) for k, v in smells.items()) or 'none'))
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    open(OUT, 'w', encoding='utf-8').write('\n'.join(out) + '\n')
    if '--print' in sys.argv:
        print('\n'.join(out[:6 + len(order) + 3 + len(by_group)]))
    return 0


if __name__ == '__main__':
    sys.exit(main())
