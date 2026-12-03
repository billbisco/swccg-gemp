# card-tests

Tooling for the quality of GEMP card tests (swccg-guild/work#1427).

- `tools/testaudit.py` scores every card test file against the lintable rules of the test-quality checklist
  (swccg-guild/work#1438) and reports each violation with its line number (#1439).
  - `python3 card-tests/tools/testaudit.py` rewrites `audit/baseline.tsv` (one row per file, line numbers per rule) and
    `audit/summary.md` (counts by set group).
  - `--changed origin/master` audits only the test files changed against a ref; `--files A.java B.java` audits given files;
    `--github` prints GitHub Actions warning annotations. It always exits 0.
- CI: `ci/testaudit.yml` is the warn-only workflow for pull requests that touch card tests. Copy it to
  `.github/workflows/` to switch it on (the bot token cannot write workflow files).

Rig helpers for rule 12 ("no test that branches on whether a decision appears"):
`scn.DSChooseCard(card)` / `scn.LSChooseCard(card)` already fail when the card is not offered, so
`if (scn.DSHasCardChoiceAvailable(c)) scn.DSChooseCard(c);` becomes `scn.DSChooseCard(c);`, and
`scn.DSExpectDecision("text")` / `scn.LSExpectDecision("text")` assert that the prompt is pending, failing with the
prompt that is actually pending. Passing through incidental prompts (e.g. "Battle just initiated", optional responses)
inside a loop or helper is not this smell.
