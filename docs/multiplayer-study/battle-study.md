# Battles with several players on a side: what the cards need

For the rules in [multiplayer-battles.md](../multiplayer-battles.md). Every row is in [battle-cards.csv](battle-cards.csv) (one per class and pattern), made by `battle_cards.py <src> <out>`. Read from texts and code; nothing was built or run.

The rules are Bill's, in [multiplayer-battles.md](../multiplayer-battles.md). Where this study first proposed something else (a limit on battle destinies, splitting attrition and battle damage), the proposal is taken out.

**In short:** 3,511 of 7,390 card classes have to do with battles. Almost all ask the engine through a few shared methods, which now answer for the side. Only **34 classes (20 titles)** needed a look by hand (part 3).

## 1. Patterns
A class can be in several rows.

| Pattern in the CSV | Classes | Means | Rule |
|---|---:|---|---|
| IMMUNE | 1,101 | owner | The card's own, compared with the one total of attrition against the side |
| DESTINY_ADD, DESTINY_IF_UNABLE | 387, 291 | side | Added draws add up (see 3). "If unable to otherwise": only if nobody of the side can draw |
| DESTINY_VALUE, DESTINY_LIMIT, DESTINY_ABILITY, BOTH_DRAW | 284, 99, 62, 7 | side | One total, one sum of ability; a card that limits draws limits the side. "Both players" are the two sides |
| DESTINY_DRAWN | 218 | side | Any ally may answer "you just drew"; only the owner of the card can take it into hand |
| POWER, ATTRITION | 331, 197 | side | One total. An effect on "opponent" counts once for the side |
| DAMAGE | 185 | side | "Cancel all battle damage against you" (Houjix) covers the one total of the side |
| INITIATED | 397 | 65 owner, 186 side, 146 none | "You initiate": the attacker alone, not a player who joined. "Opponent initiates": true for all defenders |
| DEFENDING | 111 | side | Everybody on the defending side, also who joined it |
| ALONE | 127 | side | In a battle, not alone when an ally's character fights beside it. |
| WITH | 480 | 269 owner, 211 none | "Your X" is the player's own card; "with X" is any card in the battle |
| RESULT | 160 | 112 each, 48 none | Everybody on the side won or lost |
| PERSON | 80 | chosen | Opponent loses Force or cards. If one player caused it (drew, initiated, excluded), that player |
| REACT | 339 | side | Only the defending side reacts to a battle |
| WHO_FIGHTS, WEAPONS, LIMIT_PER_BATTLE, INIT_RULE | 124, 79, 297, 95 | owner | As today, for the card or its player |
| CANCELS | 54 | none | The battle ends for everybody |
| STARTS | 19 | chosen | Makes a battle by itself: part 3 |
| ONLY_WHEN, ENGINE | 161, 49 | none | Nothing to do |

## 2. What had to change in the engine
The rules document says where each thing lives.

| What | Where |
|---|---|
| Values of a side are read once for the side; the Cumulative Rule counts one title once for allies | `BattleSideQuery`, `BattleState` |
| "Opponent may not cancel or modify your destiny" protected against one opponent only | Fixed: `Modifier.getPlayersNamed`, `ModifiersLogic.foundCumulativeConflict`; test `SeatsBattleCardTests` |
| Reacts only for who has to defend, and their partners | `TriggerConditions.mayReactToBattle`; 40 cards that let you react through their own text use it too |
| "May not be excluded from battle" does not bring in a player who stayed out | `Battle.isExcludedFromBattle` |
| "Alone" looks at the whole side | `Locations.isCharacterAlone` |

Seen in balance: the same card from several allies counts once; "defending alone" means the side; one location can be battled once in each turn, so one defender can be attacked there up to seven times a round.

## 3. Cards done by hand (20 titles, 34 classes)
| Cards | What they do with more than two players |
|---|---|
| Local Trouble (8), Besieged 2_117 | Against the owners of the characters that take part; nobody else joins. (V) versions: that owner takes no battle damage |
| Captive Fury 5_36 | Against the player who holds the captives |
| E Chu Ta (2) | Against a player with a droid there |
| Counterattack 8_138, Here We Go Again 8_54 | Only for a defender of the battle that just ended, against everybody who attacked in it. Only cards of its players may battle again. **The same players fight again, the defenders' side attacking; nobody new is asked** |
| First Strike 7_229, Draw Their Fire 7_60 | One of the defenders loses the Force; the attacker chooses |
| No Disintegrations! 4_28 | The opponent whose bounty hunter is in the battle loses the Force; with several the card's player chooses |
| Outflank (5) | Compares the power of the two sides |
| Desperate Times 13_13, Meditation 213_47, Boba 217_31 | Count the characters of your whole side |
| Brief Loss Of Control 5_133, with Imperial Supply 15_225 | Every player with a character in the battle targets one |
| CB-23 223_33 | Works for an ally of the battle too |
| Intensify The Forward Batteries 9_95, Taking Them With Us (3), CB-23 | "Each player may": offered to the owner's teammates too: the card calls `setForEveryPlayer()`. So do M-HYD 2_12, Caldera Righim 11_1, the two Boonta Eve Podraces and the other cards that say "each" or "any player" for what an opponent does |
| U-3PO 2_107 | See [special cards](../multiplayer-special-cards.md) |
| Credits Will Do Fine 15_32 | Right as it is: "your cards" are the owner's own |

"Initiate a battle for free" (Don't Underestimate Our Chances, You Overestimate Their Chances, 5 classes) is an ordinary battle: the player chooses whom to battle, without a "Cancel" because the card is played already, and the others there are asked to join. A card that is about one opponent already (Captive Fury, E Chu Ta) battles that player and their team; others may join.

## 4. Details
| Case | Default |
|---|---|
| Second battle at the location in the same turn | No, as today: one a turn. Whoever stayed out cannot be attacked there this turn |
| A player who stayed out, or has no card there | No reacts, no Interrupts or actions into the battle. Lasting effects on table go on |
| A defending partner without cards there | May react into the battle and is then in it. A free-for-all bystander may not |
| Cards left out are inactive for the battle, so a partner's lasting text on them stops too | As today. "May not be excluded" (10 classes, such as Obi-Wan's Cape) does not change that |
| Captives, stolen cards | A card fights for its present owner. A captive's owner is not in the battle because of the captive |
| Undercover spies | Never bring their player into a battle |
| Presence | The attacker needs it, and the defenders as a side. Who joins only needs a card that could be in the battle |
| Ships with several players' cards aboard | Each card for its owner; Besieged: the owners of the characters aboard defend |
| Attack Run, other Epic Events, creature attacks | Not battles: two players, nobody joins |
| "A battle did not take place there" (Order To Engage, Much Anger In Him) | Any battle there counts |

## How sure
Random rows were checked against the card's text and the code line behind the label, not the whole class. First 45: 1 wrong. Next 40, without the two easiest patterns: 6 wrong in *meaning*; the script was corrected. A fresh 40: **1 wrong (2.5%; the true rate may be up to 13%)**. PERSON is the weakest pattern: a text search found about ten missing cards, six were added (I Am Your Father 1106_36 is still missing), and a few listed ones (Defel) are not about battles.
