# Battles with several players on a side: what the cards need

For the rules in [multiplayer-battles.md](../multiplayer-battles.md). Every row is in [battle-cards.csv](battle-cards.csv) (one per class and pattern), made by `battle_cards.py <src> <out>`. Read from texts and code; nothing was built or run.

**In short:** 3,513 of 7,390 card classes have to do with battles. Almost all ask the engine through a few shared methods. If the engine answers "for the side" there, only **34 classes (20 titles)** need hand work.

## 1. Patterns
A class can be in several rows.

| Pattern in the CSV | Classes | Means | Rule |
|---|---:|---|---|
| IMMUNE | 1,101 | owner | The card's own. **Compare with the whole attrition against the side, not with a share**: 8 split into 4 and 4 would make "immune to < 5" safe from everything |
| DESTINY_ADD, DESTINY_IF_UNABLE | 387, 291 | side | Added draws add up (see 3). "If unable to otherwise": the best one of the side, only if the side has no draw |
| DESTINY_VALUE, DESTINY_LIMIT, DESTINY_ABILITY, BOTH_DRAW | 287, 99, 62, 7 | side | One total, one limit (the strictest), one sum of ability. "Both players" are the two sides |
| DESTINY_DRAWN | 218 | side | Any ally may answer "you just drew"; only the owner of the card can take it into hand |
| POWER, ATTRITION | 331, 197 | side | One total. An effect on "opponent" counts once for the side |
| DAMAGE | 187 | owner | "Cancel all battle damage against you" (Houjix) covers the player's own share |
| INITIATED | 398 | 65 owner, 183 side, 150 none | "You initiate": the attacker alone, not a player who joined. "Opponent initiates": true for all defenders |
| DEFENDING | 107 | side | Everybody on the defending side, also who joined it |
| ALONE | 127 | side | In a battle, not alone when an ally's character fights beside it. |
| WITH | 482 | 278 owner, 204 none | "Your X" is the player's own card; "with X" is any card in the battle |
| RESULT | 160 | 112 each, 48 none | Everybody on the side won or lost |
| PERSON | 84 | chosen | Opponent loses Force or cards. If one player caused it (drew, initiated, excluded), that player |
| REACT | 339 | side | Only the defending side reacts to a battle |
| WHO_FIGHTS, WEAPONS, LIMIT_PER_BATTLE, INIT_RULE | 126, 79, 295, 95 | owner | As today, for the card or its player |
| CANCELS | 54 | none | The battle ends for everybody |
| STARTS | 14 | chosen | Makes a battle by itself: hand work |
| ONLY_WHEN, ENGINE | 161, 49 | none | Nothing to do |

## 2. Central changes, in order
| # | What | Where |
|---|---|---|
| 1 | One place for a side's values. Total power is worked out in **three copies**; all must use the side | `BattleState.getTotalPower`, `GuiUtils.getBattleTotalPower`, `GameConditions.getBattlePower` |
| 2 | Ask lasting effects "is this for the **side**?" once, instead of asking for each player and adding up. Otherwise "opponent's total power -3" is -9 against three players | `BattleDestiny.getNumBattleDestinyDraws`, `getTotalBattleDestiny`, `getBattleDestiny`; `Destiny.getNumDestinyDrawsToTotalPowerOnly`, `...ToAttritionOnly`, `getMaxDestinyAdded`; `Power.getTotalPowerAtLocation` (in battle), `getTotalPowerDuringBattle`; `Forfeit.getTotalAttrition`; `LocationControl.getTotalAbilityAtLocation` (for battle destiny) |
| 3 | The Cumulative Rule for a side: in a battle, two effects of one title and clause for players of the same side are the same effect | `ModifiersLogic.foundCumulativeConflict` |
| 4 | **Fault today, in every bigger game:** "opponent may not cancel or modify your destiny" protects against one opponent only: the copies for the others are dropped as doubles. 31 classes name an opponent there. Found by reading; needs a test | the 16 modifiers with their own player fields (`MayNotCancelBattleDestinyModifier` and its family, 4 for Force drains); `foundCumulativeConflict` |
| 5 | Damage: what the other side adds or doubles works on the total before the split; what protects a player works on that player's share. Pay in turn, not "the other one" | `Forfeit.getTotalBattleDamage`, `DetermineBattleWinnerEffect`, `BattleDamageSegmentAction` (seven `getOpponent` calls) |
| 6 | Attrition: keep the side's total for immunity, the share for paying | `BattleState.getAttritionTotal`, `getAttritionRemaining`, `isAttritionIgnorable` |
| 7 | Power segment for two sides instead of two players | `BattlePowerSegmentAction`, `increaseAttritionFromDestinyToAttritionDrawn`, `AddToAttritionEffect` |
| 8 | Enemies in a battle: `Filters.opponents` for two cards in the battle. **Not** `GameState.areOpponents` itself: control, deploying and Force drains use it too, and an ally of one battle would suddenly not block control | `Filters.opponents` (4 places), `Filters.canParticipateInBattleAt`, `defendingBattle`, `BattleState.canContinueImpl`, `GameConditions.canInitiateBattleAtLocation` |
| 9 | Decide what "cards of a player in the battle" returns. Keep it the player's **own** cards and add a second method for the side, used by `wonBattle(filter)` and the "if unable" draws | `BattleState.getCardsParticipating` (and `...WhenResultDetermined`), `TriggerConditions.wonBattle`, `wonBattleAgainst` |
| 10 | Several winners and losers | `BattleState.isWinner`, `isLoser`, `BattleResultDeterminedResult`, `BattleThisTurnRecord`, `RecordBattleThisTurnEffect` |
| 11 | In a battle ask only for enemies in it, and ask "which opponent?" only when the action touches a person (PERSON). For values the question is pointless | `OpponentChoice.topLevelActions`, `actions` |
| 12 | Reacts: only for the defending side. Today a player outside whose "opponent" is the attacker is offered one | `AbstractDeployable`, `AbstractLocation`, `AbstractNonLocationPlaysToTable`: `getOptionalAfterActions` |
| 13 | "Alone" in a battle; "take the first action" puts that player and side first, against the random order | `Locations.isCharacterAlone`, `isStarshipOrVehicleAlone`, `Filters.alone`; `Battle.getPlayerToTakeFirstBattleWeaponsSegmentAction` |

## 3. Balance
| Danger | Example | Simple limit |
|---|---|---|
| Destiny adds up between allies | Skywalkers and Dark Collaboration add two each; 387 classes add some | **A side draws at most 3 battle destinies**, or as many as its best player would alone. The same for destiny to power and to attrition |
| The same card from several allies | Three copies of one Effect or Defensive Shield | Change 3: one title counts once for a side. Shields that limit (Wipe Them Out, All Of Them) do not add up anyway |
| Immunity as a wall | 169 classes have full immunity. Half the attrition goes to a player who ignores it and is gone | Split attrition only among players with a card that is not immune |
| "Defending alone" in a crowd | Moment Of Triumph: Tarkin alone, two destiny | ALONE means the side |
| One defender attacked by everybody | A location can be battled once in each turn, so up to seven times a round | Question 4 |

## 4. Cards for hand work (20 titles, 34 classes)
| Why | Cards |
|---|---|
| Starts its own battle: nobody else joins | Local Trouble (8 versions), Besieged, Captive Fury, E Chu Ta (2), Here We Go Again, Counterattack. The last two clear "has battled" for **all** cards there, also of players who stayed out (`InitiateUnusualBattleEffect`) |
| "Defender loses 1 Force" | Draw Their Fire 7_60, First Strike 7_229 |
| Compares or counts own cards with the whole other side | Outflank (5), Desperate Times 13_13, Meditation 213_47, Boba 217_31 |
| "Each player" leaves out allies | Brief Loss Of Control 5_133, Imperial Supply 15_225, CB-23 223_33, Intensify The Forward Batteries 9_95, Taking Them With Us (3) |
| Other | No Disintegrations! 4_28 (owner of the bounty hunter pays), U-3PO 2_107 (power for the side), Credits Will Do Fine 15_32 ("all your cards") |

## 5. What the rules document does not say yet
| Case | Default |
|---|---|
| Second battle at the location in the same turn | No, as today: one a turn. Whoever stayed out cannot be attacked there this turn |
| A player who stayed out, or has no card there | No reacts, no Interrupts or actions into the battle. Lasting effects on table go on |
| A defending partner without cards there | May react into the battle and is then in it. A free-for-all bystander may not |
| Cards left out are inactive for the battle, so a partner's lasting text on them stops too | As today. **But 10 classes "may not be excluded"** (Obi-Wan's Cape, Crait: Outpost Entrance Cavern): cards they protect stay active though their player is not in it; leaving out must be stronger |
| Captives, stolen cards | A card fights for its present owner. A captive's owner is not in the battle because of the captive |
| Undercover spies | Never bring their player into a battle |
| Presence | The attacker needs it, and the defenders as a side. Who joins only needs a card that could be in the battle |
| Ships with several players' cards aboard | Each card for its owner; Besieged: the owners of the characters aboard defend |
| Attack Run, other Epic Events, creature attacks | Not battles: two players, nobody joins |
| "A battle did not take place there" (Order To Engage, Much Anger In Him) | Any battle there counts |

## 6. Questions for Bill
1. Limit added destiny to **3 draws a side** (or the best single player's number)? *Default: yes.*
2. Attrition: immunity looks at the **whole** total, and fully immune players get no share? *Default: yes.*
3. May a player outside play cards into a battle, for example cancel it with It's A Trap! (5_55)? *Default: no.*
4. May every player attack the same location once in a round, unlike Force drains? *Default: yes; each attack costs Force and risks cards.*

## How sure
Random rows were checked against the card's text and the code line behind the label, not the whole class. First 45: 1 wrong. Next 40, without the two easiest patterns: 6 wrong in *meaning*; the script was corrected. A fresh 40: **1 wrong (2.5%; the true rate may be up to 13%)**. PERSON is the weakest pattern: a text search found about ten missing cards, six were added (I Am Your Father 1106_36 is still missing), and a few listed ones (Defel) are not about battles.
