# Batch b18: game results and play styles

swccg-guild/work#1695 (part of #1673). Source: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md)
section 2. Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b18.json` (21 rows: 17 achiever
rows and 4 inverse rows). Detection: `com.gempukku.swccgo.achievements.modules.Batch18Module`. Tests: `achievements/b18/`
(105 tests, all real-card games; `achaudit.py`: every row meets standard). No engine hooks: every row reads results
and facts GEMP already emits. Every row is earned at most once per player per game.

Game-result rows are checked once, in `onGameFinished`. **Any win counts** (a Life Force win, a concession or a
timeout), following Bill's ruling in [DESIGN.md](DESIGN.md) § Concessions and the row texts, none of which asks for a
Life Force win. See "Notes for Bill" for the clash with the proposal's older ground rule.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| a-jedi-craves-not-these-things | A Jedi Craves Not These Things | 5 | Generic | `BattleInitiatedResult` count per player; at game end the winner's count is 0 | Dark wins, Light wins, Dark starts one battle then wins, only the loser battled, a concession win |
| aggressive-negotiations | Aggressive Negotiations | 10 | Generic | same counter; earned at the 15th battle started, win or lose | 5 + 5 + 4 + 1 tie battles over four Dark turns, 5 + 5 + 5 for Light, 14, 10 by Dark + 5 by Light |
| feint | Feint | 3 | Generic | cancel: `CancelBattleResult` whose performing player is the battle state's initiator (read before the state is cleared). End early: `BattleEndedResult` that is neither canceled nor reached the damage segment, and the initiator's own card excluded or hid cards (`ExcludedFromBattleResult`) or moved cards away from the battle location (completed `MovedResult`) during that battle | It's A Trap! on Light's own battle (Light), Chief Retwin hiding alone (Dark), Hyper Escape from Light's own space battle (Light), It's A Trap! on Dark's battle (near miss), Chief Retwin hiding while a Stormtrooper stays (near miss) |
| unbeaten | Unbeaten | 5 | Generic | loser of each `BattleResultDeterminedResult` noted; at game end the winner never lost one | Dark wins a battle then the game, Light wins with no battles, Dark loses a battle then wins, Light loses one then wins, Light wins its battle then the game |
| not-a-scratch | Not A Scratch | 5 | Generic | per-owner flag from `LostCardFromTableResult`, both forfeit-from-table results, `CaptureCharacterResult`, `CaptureStarshipResult`, `PlacedCardOutOfPlayFromTableResult`, for characters, vehicles and starships | Light forfeits then Dark wins (Dark), Dark forfeits then Light wins (Light), own forfeit then win (both, near miss), battle damage paid from Reserve Deck keeps it |
| i-have-the-high-ground | I Have The High Ground | 3 | Generic | winner's Life Force (Reserve Deck + Force Pile + Used Pile) ≥ 20 at game end | 20 (both sides), 19, concession win with 20 |
| you-underestimate-my-power | You Underestimate My Power | 1 | Generic | inverse of the above, the loser, same moment | losing to 20 (both sides), 19, conceding to 20 |
| according-to-my-design | According To My Design | 5 | Generic | same, ≥ 30 | 30 (both sides), 29, concession win with 30 |
| your-lack-of-vision | Your Lack Of Vision | 1 | Generic | inverse of the above | losing to 30 (both sides), 29, conceding to 30 |
| the-empire-strikes-back | The Empire Strikes Back | 3 | Generic | at each `EndOfTurnResult`, both players' Life Force from pile sizes; the largest deficit per player is kept; checked once at game end against 10 | behind by 10 at the end of Dark's turn then wins (both sides), 9, behind by 10 but loses, 10 behind only during a turn that the game ends in |
| return-of-the-jedi | Return Of The Jedi | 5 | Generic | same number, against 20 | same tests at 20 / 19 |
| your-overconfidence-is-your-weakness | Your Overconfidence Is Your Weakness | 5 | Generic | existing `objective-flipped` card fact (objectives only) notes the owner; at game end the loser's objective has flipped | Let Them Make The First Move flips then Light wins (Light), Watch Your Step flips then Dark wins (Dark), unflipped objective, own objective flipped |
| everything-is-proceeding-as-i-have-foreseen | Everything Is Proceeding As I Have Foreseen | 3 | Generic | at game end, the winner's objective is on the table on its back side (the starting objective, else one look over the cards in play) | Dark wins with At Last We Will Have Revenge showing, Light wins with This Place Can Be A Little Rough showing, front side, flipped but losing |
| point-five-past-lightspeed | Point Five Past Lightspeed | 3 | Generic | completed `MovedUsingHyperspeedResult` of the owner's starship; distance = abs(to.getParsec() - from.getParsec()) (GEMP's own hyperspeed distance, current parsecs so mobile systems count where they are) ≥ 6; a 'react' counts | Falcon Alderaan to Kessel (6, Light), Maul's Sith Infiltrator Alderaan to Kessel (6, Dark), Falcon Alderaan to Tatooine (5) |
| were-doomed | We're Doomed | 1 | Generic | **retired** 21 Dec 2026, no longer awarded | losing in Dark's turn 5 / Light's turn 10 earns nothing (There's Always A Bigger Fish still earned) |
| quicker-easier-more-seductive | Quicker, Easier, More Seductive | 5 | Generic | same, ≤ 5 | turn 5 (both sides), turn 6 |
| theres-always-a-bigger-fish | There's Always A Bigger Fish | 1 | Generic | inverse of the above | turn 5 (both sides), turn 6 |
| a-long-time-ago | A Long Time Ago | 3 | Generic | same, ≥ 15 | turn 15 (both sides), turn 14 |
| running-on-empty | Running On Empty | 3 | Generic | winner's Reserve Deck size is 0 at game end | empty (both sides), 1 card left |
| bled-dry | Bled Dry | 3 | Generic | `LostForceResult` with `isFromForceDrain()` (one per Force lost) summed for the drained player's opponent; earned at 25, win or lose | five drains of 6 at Alderaan (both sides), four (24) |
| no-match-for-a-good-blaster | No Match For A Good Blaster | 3 | Generic | existing `interrupt-played` card fact flags the player; at game end the winner is not flagged | Dark wins / Light wins with no Interrupt, Ommni Box then Dark wins, The Bith Shuffle then Light wins, only the loser played one |

Groups: Feint and Aggressive Negotiations in Battle, Bled Dry in Force, the rest in Game.

## Engine hooks

None.

## Not built

None: every row of section 2 is built.

## Notes for Bill

- **Concessions vs the proposal's ground rule.** Section 2 of the proposal still says "All rows here: Life Force
  depleted wins only", written before your 15 Dec ruling ([DESIGN.md](DESIGN.md) § Concessions: "a win counts the same
  however it came"). The rows' own wording doesn't ask for a Life Force win, so the build follows your ruling: a
  concession or timeout win counts. This matters most for A Jedi Craves Not These Things, Quicker, Easier, More
  Seductive and Point Five Past Lightspeed, which an opponent who concedes early hands over (and the loser gets We're
  Doomed / There's Always A Bigger Fish). If you want those rows to need a Life Force win, it is a one-line check on
  the win reason (`WIN__OPPONENT_FORCE_DEPLETED`) per row. (Since 21 Dec 2026 Point Five Past Lightspeed is a hyperspeed
  row and We're Doomed is retired, so neither is a game-result row any more.)
- **Turn rows** use the winner's own turn number when the game ends. A game won during the opponent's turn counts as
  the winner's latest turn (Light winning in Dark's 6th turn has had 5 turns, so it is "your 5th turn or earlier").
- **The Empire Strikes Back / Return Of The Jedi** look at Life Force only at the end of each turn (the cheap design in
  the row). A deficit that comes and goes inside one turn, or exists only in the turn the game ends, doesn't count.
- **Feint, end early**: counted only when the initiator's own card emptied a side (hide, exclude, move away). A battle
  emptied by the opponent's card (their Stunning Leader, a weapon hit) doesn't count. The catalog's Not This Fight is
  earned at the same moment for cancels and hides, as the proposal says.
- **Not A Scratch**: cards lost from hand or piles don't count; only characters, vehicles and starships leaving the
  table (lost, forfeited, placed out of play) or being captured.
- **No Match For A Good Blaster** counts any Interrupt GEMP reports as played, including one that is then canceled.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: Point Five Past Lightspeed was too easy as "win by your 10th turn". It now reads "Your starship moves to a system 6 or more parsecs away in one move." (Generic, 3 points, section Capital Ships & Space). Detection: a completed hyperspeed move of the player's starship whose from and to systems' parsec numbers differ by 6 or more.
- Changed by Bill 21 Dec: We're Doomed is retired (`"retired": true`); its test now proves a quick loss no longer earns it.
