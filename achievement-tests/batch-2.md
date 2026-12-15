# Batch 2 — the rest of the Battle group

Standard: [README](README.md), especially section 5 (write the game out step by step). Team skill:
`shared/gemp-achievement-tests` in billbisco/ai-team-skills. A batch is done when every row has a test file that
meets the standard and every question below has Bill's answer written next to it.

23 achievements, **all 23 are done** (15 Dec 2026). Bill answered the four wording questions on 14 Dec 2026; his answers
are at the bottom, and rows 15–23 below say what each one means for the tests and the code. achaudit: every Battle
row meets the standard, no shortcuts. The achievement suite is 286 tests, 0 failures. The Battle package is 113 of those.

Code fixes the tests required:

- **Operate.** A just-hit or just-Disarmed character is remembered by card identity, not card id. Leaving the table
  assigns a new id before the loss result, so an id set never matched. The award goes to the owner of the card that
  makes that character lost (Dr. Evazan, Dark Strike, or Blaster Proficiency), and only while that response window
  is still open. A later forfeit does not earn it.
- **Expendable / Eject.** The same id change hid a forfeit that had paid attrition. The battle records those cards by
  identity too.
- **Three Battles / Four Battles.** Each battle started in a turn is reported once. Starting the fourth still earns
  Three Battles once, not again.

## Ready now (14)

| # | Achievement id | Who earns it | Mirror | How to make the moment, with real cards |
|---|---|---|---|---|
| 1 | `i-have-you-now` (3): 20+ battle damage you do | player dealing it | `i-cant-shake-him` | Copy [Got Him!](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/battle/Achievement_got_him_Tests.java) and [Intensify Forward Firepower](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/battle/Achievement_intensify_forward_firepower_Tests.java): power for exactly 20, and 19 for the near miss |
| 2 | `im-hit` (1): 10+ battle damage you take | player owing it | `got-him` | Same table as Got Him!, asserted from the other seat. Near miss: 9 |
| 3 | `i-cant-shake-him` (1): 20+ battle damage you take | player owing it | `i-have-you-now` | Same table as row 1, from the other seat. Near miss: 19 |
| 4 | `expendable` (3): opponent's character lost to attrition in a battle with you | the opponent of the forfeiting player | `eject` | A battle where one side owes attrition (battle destiny > 0, from a real destiny on top of the Reserve Deck) and forfeits a character to pay it. Near miss: the same character forfeited for battle damage only, with no attrition owed |
| 5 | `eject` (1): your character is lost to attrition | the character's owner | `expendable` | Same game as row 4, from the other seat |
| 6 | `no-ability` (5): you win a battle where your total ability is 0 | battle winner | `they-had-none` | Win a battle where every participating card of yours has ability 0 (for example droids). Near miss: the same win with one ability-1 character added |
| 7 | `they-had-none` (1): an opponent wins with total ability 0 | battle loser | `no-ability` | Same game as row 6, from the other seat |
| 8 | `in-force` (3): 3 copies of the same non-unique card in one battle | that player | none | Three copies of one non-unique trooper participating at one site. Near miss: two copies plus a different trooper |
| 9 | `blast-him` (3): your weapon hits a character | weapon's owner | `blasted` | A character weapon or permanent weapon fired in battle at a character, with the weapon destiny prepared to hit. Near miss: the same shot missing. The code counts weapon cards and permanent weapons only; Sniper / Sorry About The Mess have their own rows |
| 10 | `blasted` (1): your character is hit by a weapon | character's owner | `blast-him` | Same game as row 9, from the other seat |
| 11 | `theyre-lost` (3): your Sniper or Sorry About The Mess hits an opponent's character | the card's player | `missed-me` on a miss | [Sniper](https://swccg.com/wiki/Sniper) and [Sorry About The Mess](https://swccg.com/wiki/Sorry_About_The_Mess): one test per card |
| 12 | `bad-aim` (1): your Sniper or Sorry About The Mess misses | the card's player | `missed-me` | Same two cards with destiny prepared to miss: one test per card |
| 13 | `missed-me` (1): an opponent's Sniper or Sorry About The Mess misses your character | the target's owner | `bad-aim` | Same games as row 12, from the other seat |
| 14 | `hidden-weapons` (3): you resolve Hidden Weapons | the card's player | none | [Hidden Weapons](https://swccg.com/wiki/Hidden_Weapons) played and resolved. Near miss: played and canceled (if a real cancel card is easy to set up) or not played |

## Unblocked by Bill's answers (9)

| # | Achievement id | Rule (Bill, 14 Dec 2026) | Code today | How to make the moment, with real cards |
|---|---|---|---|---|
| 15 | `dont-get-cocky` (1): draw 3 battle destiny in one battle | **at least** 3; a draw later canceled still counts | matches | A battle where one side draws exactly 3 battle destiny from real cards (characters/cards that add battle destiny). Near miss: 2 |
| 16 | `the-force-is-strong-with-this-one` (3): 4 | at least 4 | matches | Same, 4 draws. Assert Don't Get Cocky is also earned in that battle. Near miss: 3 |
| 17 | `most-impressive` (5): 5 | at least 5 | matches | Same, 5 draws. Assert all three are earned. Near miss: 4 |
| 18 | `three-battles` (3): start 3 battles in one turn | at least 3 | matches | Three real battles at three sites in one battle phase. Near miss: 2 |
| 19 | `four-battles` (5): 4 | at least 4 (also earns Three Battles) | matches | Four battles. Near miss: 3 |
| 20 | `seven` (5): a battle destiny **totaling 7, modifiers included** | the draw's value after modifiers: [Darth Vader](https://swccg.com/wiki/Darth_Vader) (1_168, "adds 1 to each of your battle destiny draws") drawing a 6 counts | **matches**: checked on 14 Dec, Vader's drawn 6 is recorded as 7 | Two earned tests: a plain destiny-7 card, and Vader in battle drawing a 6. Near miss: Vader drawing a 5 (total 6) |
| 21 | `their-seven` (1) | mirror of `seven` | matches | Same games, from the other seat |
| 22 | `there-is-no-luck` (3): use a card or ability number instead of drawing a destiny | any destiny that a card or an ability number replaces. Usually battle destiny: [Watch Your Back!](https://swccg.com/wiki/Watch_Your_Back!) (7_268), [Smoke Screen](https://swccg.com/wiki/Smoke_Screen) (5_069), more rarely [Artoo, I Have A Bad Feeling About This](https://swccg.com/wiki/Artoo,_I_Have_A_Bad_Feeling_About_This) (6_060). Some Virtual cards give a fixed weapon destiny instead of a draw; those count too. A Force drain isn't a destiny | matches (counts any substituted destiny) | One test each for Watch Your Back! and Smoke Screen. Near miss: the same battle with the destiny drawn normally |
| 23 | `operate` (3): **you make a character that was just hit or just Disarmed be lost** | named after [Dr. Evazan](https://swccg.com/wiki/Dr._Evazan) (1_172: "may 'operate' on any other character present that was just 'hit' or just Disarmed; 'patient' is lost"). Also [Dark Strike](https://swccg.com/wiki/Dark_Strike) (5_135) and [Blaster Proficiency](https://swccg.com/wiki/Blaster_Proficiency) (5_035) on a just-hit character | **done.** The just-hit or just-Disarmed character is matched by card identity. The owner of the card that makes that character lost earns it, only while that window is open | Tests: Evazan on a just-hit character, Evazan on a just-Disarmed character, Dark Strike, Blaster Proficiency. Near misses: a hit character that is not lost; a hit character lost later in another way |

## Bill's answers (14 Dec 2026)

1. **At least.** Drawing 5 battle destiny earns all three destiny rows; starting 4 battles earns Three Battles too.
2. **Seven is a battle destiny draw whose total is 7.** If something adds 1 to the draw (Darth Vader), a drawn 6
   counts. "We are trying to be inclusive of multiple ways to get a 7 on the draw." Catalog wording is now "totaling
   7, modifiers included".
3. **There Is No Luck:** cards like Watch Your Back! and Smoke Screen (more rarely Artoo, I Have A Bad Feeling
   About This) substitute battle destiny; some Virtual cards give a fixed number for weapon destiny instead of a
   draw. A Force drain is not a kind of destiny.
4. **Operate supports Dr. Evazan**: his original card lets a just-hit character be lost, and also a just-Disarmed
   one. Dark Strike and Blaster Proficiency also make just-hit characters lost. The achievement must work through
   Evazan's Disarmed route too. Catalog wording is now "You make a character that was just hit or just Disarmed be
   lost."
