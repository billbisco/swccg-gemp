# Batch 2 — the rest of the Battle group

Standard: [README](README.md), especially section 5 (write the game out step by step). Team skill:
`shared/gemp-achievement-tests` in billbisco/ai-team-skills. A batch is done when every row has a test file that
meets the standard and every question below has Bill's answer written next to it.

23 achievements. **14 can be built now.** 9 wait on the four wording questions at the bottom.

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

## Waiting on Bill (9)

| Rows | Achievement ids | Question |
|---|---|---|
| 15–17 | `dont-get-cocky` (3 battle destiny), `the-force-is-strong-with-this-one` (4), `most-impressive` (5) | Q1 |
| 18–19 | `three-battles`, `four-battles` | Q1 |
| 20–21 | `seven`, `their-seven` | Q2 |
| 22 | `there-is-no-luck` | Q3 |
| 23 | `operate` | Q4 |

## Questions for Bill (wording)

1. **"Draw 3 / 4 / 5 battle destiny" and "start 3 / 4 battles": exactly, or at least?** Today the code counts
   *at least* ([`BattleDestinyAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleDestinyAwards.java),
   [`BattlesStartedAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattlesStartedAwards.java)).
   Drawing 5 battle destiny earns Don't Get Cocky, The Force Is Strong With This One *and* Most Impressive in the
   same battle, and starting 4 battles earns Three Battles too. It also counts a battle destiny the opponent
   later cancels. Keep both?
2. **Seven: printed 7, or a 7 after modifiers?** "You draw a battle destiny of 7." Does it mean the card drawn has
   destiny 7 printed on it, or that the draw's value comes out 7 (a 6 raised to 7 by another card also counts, and
   a printed 7 lowered to 6 doesn't)?
3. **There Is No Luck: battle destiny only, or any destiny?** "You use a card or an ability number instead of
   drawing a destiny." The code counts *any* destiny (battle, weapon, Force drain, epic events), whenever a card or
   an ability number is used instead of a draw. It sits in the Battle group, which suggests battle destiny only.
4. **Operate: who earns it, and how soon is "just"?** "A character that was just hit is lost." The wording doesn't
   say who earns it. The code gives it to the player whose weapon hit the character, whenever that character later
   leaves the table: the same battle, a later turn, any reason. Suggested wording: *"A character your weapon hit is
   lost in the same battle."* Is that right, or should a later loss count too?
