# Batch b22: objectives' second rows and Jedi Tests #1 to #4

swccg-guild/work#1699 (part of #1673). Source: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md)
sections 9 (Objectives: second, harder rows) and 13 (Jedi Tests #1 to #4). Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b22.json` (15 rows: 13 achiever rows and 2 inverse
rows), all in the Objectives group (where the existing objective-flip and Jedi Test #5 / #6 rows are). Detection:
`com.gempukku.swccgo.achievements.modules.Batch22Module`. Tests: `achievements/b22/` (51 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

The existing objective-flip rows and the Jedi Test #5 / #6 rows are not touched or duplicated.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| where-is-the-rebel-base | Where Is The Rebel Base? | 5 | Dark Side | `ProbedHiddenBasedResult` (emitted by Systems Will Slip Through Your Fingers when its 'Hidden Base' system is probed); the performing player is the prober | Hidden Base flipped by Light's six systems, Stalker at Alderaan, Dark probes it (Dark); Dark probes Kessel instead (near miss) |
| im-sure-skywalker-is-with-them | I'm Sure Skywalker Is With Them | 1 | Light Side | inverse of the above: the prober's opponent | same two games, Light's side |
| we-have-thousands-of-probe-droids | We Have Thousands Of Probe Droids | 3 | Dark Side | on `PlayCardResult` of a probe droid (`ModelType.PROBE`), count the owner's probe droids on table, ≥ 3 | 2 on Hoth + deploy a third; 1 + deploy a second (2) |
| we-have-a-visual | We Have A Visual | 3 | Dark Side | new card facts: `probe-droid-peek` (Probe Droid's peek; Probe Antennae's peek on another droid) and `rebels-are-there-moved` (That's It, The Rebels Are There! after the starship has reached the system) | Probe Droid peek at Defensive Perimeter (X = 1), R4-M9 with Probe Antennae peek, That's It moves Stalker Kessel → Hoth, Probe Droid at Ice Plains (no Light icon: no peek) |
| free-us-or-die | Free Us Or Die | 5 | Light Side | `RetrieveForceResult` with source Or Be Destroyed whose running amount reaches 10 (one result per card) | Han released, objective flips, 10 cards retrieved (Han Solo is power 3); same with 9 cards in the Lost Pile |
| twelve-parsecs | Twelve Parsecs | 5 | Light Side | `UtinniEffectCompletedResult` for Kessel Run, counted per owner; earned at 2 | Han and Luminous complete two Kessel Runs (Count 1); one completed and the second only at Kessel |
| into-the-pit | Into The Pit | 5 | Dark Side | `DoubleSidedCardFlippedResult` tracks Court Of The Vile Gangster showing I Shall Enjoy Watching You Die; an `EatenResult` by the owner's Rancor or Sarlacc of an opponent's character while it shows marks it; earned when it flips back to Court Of The Vile Gangster | captive Luke flips it, Trap Door drops him in the Rancor Pit, the Rancor eats him, it flips back (Dark); no Rancor: it flips back with nothing eaten; a second captive is still held after Luke is eaten (no flip back) |
| your-feeble-skills-are-no-match-for-the-power-of-the-dark-side | Your Feeble Skills Are No Match For The Power Of The Dark Side | 5 | Dark Side | `DuelResultDeterminedResult` while the duel state's initiating card is Take Your Father's Place; the winning character is the winner's Vader | Vader 19 vs Luke 5 (Dark); Luke 18 vs Vader 7 |
| ill-never-turn-to-the-dark-side | I'll Never Turn To The Dark Side | 1 | Light Side | same result; the losing character is the loser's Luke | same two duels, Light's side |
| one-of-our-own | One Of Our Own | 3 | Generic | existing `drain-canceled-with` card fact whose card is No Love For The Empire / Fearless And Inventive, plus a new `rep-canceled-battle-destiny` card fact; the first cancel earns it | Light cancels a drain; Light cancels a battle destiny; Dark cancels a drain; a drain not canceled |
| wars-not-make-one-great | Wars Not Make One Great | 3 | Light Side | `JediTestCompletedResult` with test title Great Warrior | Luke 3 + 5 sites + 1 Yoda + 4 = 13 > 12; 12 fails |
| flows-from-the-force | Flows From The Force | 3 | Light Side | same, A Jedi's Strength | 14 > 13; 13 fails |
| only-what-you-take-with-you | Only What You Take With You | 5 | Light Side | same, Domain Of Evil | at the end of Light's turn, 15 > 14; 14 fails |
| judge-me-by-my-size-do-you | Judge Me By My Size, Do You? | 5 | Light Side | same, Size Matters Not | 16 > 15; 15 fails |
| there-is-another | There Is Another | 5 | Light Side | same result; the apprentice (`getCompletedBy()`) is the test owner's character and is neither Luke nor Leia (persona filters) | Han completes Great Warrior; Luke completes it (near miss); Han fails it |

## Engine hooks (report only)

Each is an extra `PassthruEffect` at the end of the card's own action that calls the achievement listener when it is
set; nothing in the game changes (same pattern as Shasa Tiel's `reorder-force-pile`).

| File | Fact | Why |
|---|---|---|
| `gemp-swccg-cards/.../set3/dark/Card3_090.java` (Probe Droid) | `probe-droid-peek` | The peek (`PeekAtRandomCardsInOpponentsHandEffect`) emits no result. |
| `gemp-swccg-cards/.../set3/dark/Card3_097.java` (Probe Antennae; `Card3_097o` inherits it) | `probe-droid-peek` | Same, for the Antennae's peek on another droid. |
| `gemp-swccg-cards/.../set3/dark/Card3_137.java` (That's It, The Rebels Are There!) | `rebels-are-there-moved` | Movement results do not say which card caused the move; reported only if the starship is at the chosen system. |
| `gemp-swccg-cards/.../set112/light/Card112_001_BACK.java`, `.../set112/dark/Card112_015_BACK.java` | `rep-canceled-battle-destiny` | `CancelDestinyEffect` reports nothing. (Their Force drain cancel already reports `drain-canceled-with`.) |

## Notes

- We Have Thousands Of Probe Droids is checked when a probe droid is deployed (as the proposal says), not on other
  ways of arriving on table.
- We Have A Visual counts the Probe Antennae peek on any of your droids (the proposal's card list says "or gives any
  droid a peek"), though the row's wording says "your probe droid".
- Your Feeble Skills Are No Match For The Power Of The Dark Side counts any Take Your Father's Place duel that Vader
  wins, including the Leia / Kanan versions some Virtual cards make it target; I'll Never Turn To The Dark Side
  needs Luke as the loser.
- Twelve Parsecs counts runs completed (the game's "Kessel Run is 'completed'"), whether or not any Force was there
  to retrieve.
- Jedi Test tests put each test on its site already targeting Yoda and the apprentice (as the Objectives group's
  Jedi Test #5 harness does); the attempt, the training destiny and the completion are played through the cards.

## Not built

None.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: One Of Our Own reads "Your objective cancels a Force drain or battle destiny with a copy of your Rep.": once is enough (was 2 in one game).
