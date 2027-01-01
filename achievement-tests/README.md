# Achievement tests — the standard

Achievements get tested the same way cards do: **one test file per achievement, real cards, a real game.**
Rule-level tests (calling `XAwards.from(...)` with typed-in names) are fine for speed, but they do not count as
proof that an achievement is granted. Only a real-game test does.

Worked examples to copy:

- [`achievements/battle/Achievement_got_him_Tests.java`](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/battle/Achievement_got_him_Tests.java): a battle threshold (Got Him!, 10+ battle damage)
- [`achievements/force/Achievement_your_powers_are_weak_old_man_Tests.java`](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/force/Achievement_your_powers_are_weak_old_man_Tests.java): a non-battle moment with a mirror award (Force drain of 3+)
- Helper: [`framework/AchievementRecorder.java`](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/framework/AchievementRecorder.java)

## 1. Where the rule comes from

The catalog description in
[`catalog.json`](../src/gemp-swccg-server/src/main/resources/achievements/catalog.json) is the rule, like a card's game
text. A test checks exactly what the description says: no more, no less.

If the description is unclear, or the code does something the description doesn't say (a format gate, a card
that does or doesn't count), **stop and raise it**. Don't pick an answer yourself. Write the question in the
batch file (for example [`batch-1.md`](batch-1.md)) with links to the cards involved. Bill decides, and then
either the wording, the code, or both get fixed. After that the test follows the new wording.

### When an achievement changes, change it everywhere (Bill, 14 Dec 2026)

Any change to what an achievement does, or to its name or wording, updates in the same piece of work:

1. `catalog.json` (name, description) and the award code;
2. its row on the wiki's [Achievements](https://wiki.swccg.com/wiki/Achievements) page, plus one bullet on
   [Talk:Achievements](https://wiki.swccg.com/wiki/Talk:Achievements) saying what changed;
3. on a rename, its pictures: `File:Achievement <Name> <black|silver|gold>.png` (the board loads them by name);
4. the plan file row and the achievement's tests.

A ruling that only changed the wiki (or only GEMP) is not done until the other side matches.

### Dropping an achievement (Bill, 18 Dec 2026)

Don't delete a dropped row: players may already have earned it. Set `"retired": true` on its catalog row and remove
the award call. A retired row is left out of `AchievementCatalog.ids()` (nothing new is stored) and `entries()` (new
players never see it); `allEntries()` keeps it, so a player who earned it still sees the tile (marked retired) and
event pages keep listing it. Its test file stays: the catalog test checks `row.retired()`, and the old moment's tests
assert `AssertNobodyEarned(ID)`. `achaudit.py` lists retired rows apart.

## 2. File and name

- One file per achievement: `Achievement_<id with - as _>_Tests.java`, for example `Achievement_got_him_Tests`.
- Package: new tests go in their batch folder (`achievements/bNN`). The older packages (`battle`, `force`, `people`,
  `ships`, `plays`, `objectives`, `duels`, `reach`, `game`) are the pre-December groups and are kept only as code
  organisation; a row's board section is its catalog `group`, one of the 17 sections in [DESIGN.md](DESIGN.md) §6.
- A mirror award (the opponent's side of the same moment, e.g. Curse My Metal Body) may be asserted in the main
  achievement's file, but it still gets its own file with its own near-miss test.
- Test names say what happens, the card-test way: `TenBattleDamageByDarkSideEarnsGotHimForDarkSideOnly`.

## 3. The tests every file has

| # | Test | Required | What it proves |
|---|------|----------|----------------|
| 1 | **Catalog row** | always | id, name, description, points, group and side match the catalog. Catches silent edits. |
| 2 | **Earned, real cards** | always | The moment happens through normal game actions, and the right player earns it. |
| 3 | **Near miss** | always | The closest case that must *not* earn it: one under a threshold, the wrong card, a similar title, the wrong player. |
| 4 | **Who gets it** | always | `AssertEarned` for the right seat **and** `AssertNotEarned` for the other seat. Test both Dark and Light earning it when the achievement is Generic. |
| 5 | **Counts and repeats** | when the wording says "in one battle", "in a turn", "in a game" or "N times" | Repeat the moment and check how many times it's reported (`Count`). Show where the window resets. |
| 6 | **Modifiers** | when card text can change the number | A total raised or lowered by game text (e.g. Obi-Wan's Hut "Force drain +1 here") counts as the total after modifiers. |

## 4. What "real cards" means

Set up with `VirtualTableScenario` and the same `scn.*` helpers card tests use: `MoveCardsToLocation`,
`SkipToPhase`, `DSInitiateBattle`, `DSForceDrainAt`, the payment helpers, `PassAllResponses`.

**Any format works.** Achievements are earned in every game of every format (Bill, 14 Dec 2026). A format
only matters through the cards it makes legal, so `VirtualTableScenario.Open` (the default) is fine.

Attach the recorder after `scn.StartGame()`:

```java
scn.StartGame();
var awards = AchievementRecorder.attach(scn);
// ... play the moment with real cards ...
awards.AssertEarned(scn.DS, ID);
awards.AssertNotEarned(scn.LS, ID);
```

Comment the arithmetic that makes the moment happen (`// 8 + 3 = 11 against 1: Light owes exactly 10.`), and
assert it during the test (`assertEquals(10, scn.GetUnpaidLSBattleDamage())`). If the setup is wrong, the test
should fail on the setup line, not on the award.

### Not allowed in an achievement test

The checker flags all of these:

- calling an award class directly (`BattleDamageAwards.from(...)`, `IconicAwards.blownAwayIconic(...)`, …)
- faking engine state: `setBaseBattleDamage`, `beginBattle`, `emitEffectResult`, `new XxxResult(...)`, calling `onFact`/`onCardFact` yourself
- adding modifiers by hand instead of using the real card
- `if (scn.XDecisionAvailable(...))` / `if (scn.XHasCardChoiceAvailable(...))`: a test that can pass whether or
  not the step happened. Use `XChooseCard` (it asserts) or `XExpectDecision`. Same as card-test rule 12.
- `try`/`catch`, `Thread.sleep`, issue numbers in comments
- any `if` / `while` / counted `for` that reacts to what the game happens to ask (`GetCurrentDecision`,
  `Awaiting…`, `GetDecidingPlayer`, decision text). See section 5.

## 5. Style: write the game out, step by step

A test is a script of one game. Every step is written out, and the test says what the game must ask next. If the
game asks something else, the test fails at that line, so a broken setup can't slip through and still pass.

| Instead of | Write |
|---|---|
| a loop that passes "optional" decisions until something else comes up | `scn.PassAllResponses()`, or for long chains (an Epic Duel asks 44) `scn.PassAllResponsesUntil("Choose result")`, which then asserts that decision is there |
| `while (scn.AwaitingLSForceLossPayment()) { pay one }` | `scn.LSPayRemainingForceLossFromReserveDeck(); scn.PassAllResponses();` plus a comment with the amount ("Light loses 8") |
| `if (scn.AwaitingDSForceLossPayment()) …` / `if (decision text contains …)` | the step the game always asks here, unconditionally. If you don't know the order, trace it once, then write it down |
| a loop that pays whichever side is asked | the side that pays, by name. Two sides pay? Two lines |
| `if (reserve > 0) activate …` / refilling piles "just in case" | the exact setup the game needs. If the step isn't needed, leave it out |
| one helper with `boolean hit` that runs different game steps | two helpers, `runAndBlowAway` / `runAndMiss`, each ending with assertions. A `boolean` that only picks setup (which destiny is on top) is fine |

Allowed: loops that only arrange the table (`for (String name : List.of(...)) MoveLocationToTable(...)`), and
repeating a whole moment a fixed number of times (`for (int i = 0; i < stacks; i++)`).

Assert the numbers the moment depends on: the damage owed, the Force lost, the cards stacked. For example,
`assertEquals(cross ? 4 : 12, scn.GetLSLostPileCount() - lostBefore)`. Use exact values, not `>=`.

Worked examples of this style: the batch 1 harnesses in `achievements/people` and `achievements/ships`.

## 6. Batches

Work goes in batches, and a batch is done only when every achievement in it has all its required tests passing
and its open questions are answered. Each plan file lists the achievements, the cards to use, and any wording
questions for Bill.

| Batch | Plan files | Achievements |
|---|---|---|
| 1 | [batch-1.md](batch-1.md) | 14 (done) |
| 2 | [batch-2.md](batch-2.md) | 23 Battle |
| 3 | [batch-3-force.md](batch-3-force.md), [batch-3-duels.md](batch-3-duels.md), [batch-3-reach-game.md](batch-3-reach-game.md) | 27 + 10 + 10 |
| 4 | [batch-4-ships.md](batch-4-ships.md), [batch-4-people.md](batch-4-people.md), [batch-4-plays.md](batch-4-plays.md) | 37 + 54 + 49 |
| 5 | [batch-5-objectives.md](batch-5-objectives.md) | 36 |

### Working in parallel

Several Grok Build sessions can work at once, **one plan file per session**:

- **One session = one plan file = one ticket = one branch** (`feat/<ticket>-<group>`). Don't touch another session's
  plan file or test package.
- **Your own package.** Test files and new harnesses go only in the package your plan file names
  (`achievements/force`, `achievements/people`, …).
- **Shared files: smallest possible change.** `BattleAchievementWatcher.java`, the `*Awards.java` classes,
  `catalog.json` and `framework/*` are shared. Change them only to fix a bug a test exposed, keep the change small,
  and say in the PR what you changed and why. Before opening the PR, rebase on the latest `master`. If there's a
  conflict, keep both sides' changes.
- **Don't commit `audit/coverage.md`.** Run the checker locally. Claude regenerates the report after each merge.
- **Rows waiting on Bill:** skip them. Open the PR for the rest, and say which rows are left.

## 7. Checker

```bash
python3 achievement-tests/tools/achaudit.py
```

It writes [`audit/coverage.md`](audit/coverage.md): for every catalog id, whether its test file exists, which of
the required tests it has (catalog row, recorder attached, an earned and a not-earned assertion), and any
shortcut from the list above, with line numbers. It also scans the shared harness files next to the tests
(`AttackRunHarness`, `EpicDuelHarness`, …), because a shortcut in a harness is a shortcut in every test that uses
it. It always exits 0.

Harnesses may put the table in place (`MoveCardsToLocation`, `setSystemOrbited`, stacking the Reserve Deck for a
known destiny). The moment itself (the battle, the drain, the duel, the blow-away) must still be played through
the cards' own actions.

## 8. Speed and the on/off switch

The watcher runs once per engine *result* (a battle ending, a card lost, a drain completing). It does **not** run
on every decision, and it does not loop over the 263 achievements: it dispatches on the result type. Measured
on 7 full bot-vs-bot games each way (10,437 decisions, identical games): **640.9 µs per decision with achievements
off, 641.4 µs with them on**. That is under 0.1%, within noise.

- `achievements.enabled` in `gemp-swccg.properties` (environment variable `GEMP_ACHIEVEMENTS`, default `true`) turns
  the watcher off server-wide. New games get no watcher, so no checks, no popups and nothing is stored.
- Headless bot-vs-bot games (AI training) never attach a watcher, whatever the switch says.
- New detectors must keep this shape. Hook an existing engine result, or add a result or fact where the engine
  already does the work. Never add a check that runs on every decision or scans the table on every result.
