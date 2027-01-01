# "Opponent" with more than two players: which cards work, which don't

A study of the card code in `/home/claude/gemp` (branch `mp/seat-plan`, read only) against the design in `docs/multiplayer.md`, where `getOpponent` answers "the opponent this player is facing now". Nothing was changed and no game was run: what a card "would do" below is read from the code. The central changes are proposals and have not been built or tested.

## The five things that matter most

1. **The opponent is chosen too late.** The design lets a player pick an opponent when the card is played. But the cards look up the opponent earlier, when the game works out which actions to *offer*. 335 of the 365 classes with a "you act on the opponent" action have the name fixed by then. Radar Scanner is not even offered if the player you happen to be facing has no hand, whatever the others hold.
2. **Lasting effects stick to one opponent.** A card's lasting effects are built when it comes into play, with one player's name in them, and they keep that name (`PhysicalCardImpl.startAffectingGame`). "Opponent's Force drains here are -1" would hit whoever you faced at that moment, for as long as the card stays. This includes battle effects, which looked safe: 672 classes.
3. **"When the opponent does something" misses the other opponents.** On your own turn you face one player. If another one plays an Interrupt or draws destiny, your card stays silent. 580 classes.
4. **In 2 against 2, your partner counts as an opponent.** `Filters.opponents` means "not mine". 1,178 classes use it, so cards could target or hurt a teammate. This is the cheapest fix of all: one rule in one file.
5. **Most of it can be fixed in the engine.** Of 1,910 classes that need something, 1,747 need no edit of their own if the four central changes below work as intended. 163 classes (135 once versions that share code are counted once) need a look one by one.

### Recommended order of work

| Step | What | Why now |
|---|---|---|
| 1 | One test "are these two players opponents?" that knows teams, used by `Filters.opponents` and the "opponent's turn" tests | Small, and it stops teammates being hurt |
| 2 | The engine places that mean *all* opponents (table in part 3): control of a location, recirculating, next turn, first response | Without these a third player's game is wrong even with no special cards |
| 3 | **Ask the card once for each opponent** (change 1) | Should repair most of 1,637 classes |
| 4 | **Who pays** (change 2) | 360 classes with "opponent loses Force" |
| 5 | The two sides of a duel or battle (change 4) | 29 duel classes; the other 39 that name the Dark or Light player are in part 4 |
| 6 | The 135 single cards in part 4 | Until then, keep them out of multiplayer games |

A sensible first test game uses only cards marked `needs_work = no` in `cards.csv`, then adds one group at a time.

## 1. The patterns, counted

One row per card class, by its main pattern: the one that needs most care. A card often has several, so the last column counts every class where the pattern appears at all. Sets: Decipher = 1-14 and 101-112; virtual = 200 and up; legacy = 301, 601 and 1000 and up; other = Reflections Gold (15) and replaced or blanked virtual cards (701, 702).

| Pattern | Code | Classes | Decipher | Virtual | Legacy | Other | Appears in |
|---|---|---:|---:|---:|---:|---:|---:|
| Lasting effect on the opponent in battles | `MOD_BATTLE` | 243 | 84 | 56 | 99 | 4 | 243 |
| Lasting effect on the opponent, elsewhere | `MOD_PLAYER` | 315 | 117 | 67 | 124 | 7 | 344 |
| Lasting effect that depends on what the opponent has or holds | `MOD_COND` | 102 | 20 | 26 | 55 | 1 | 155 |
| "When the opponent does something" | `TRIG_EVENT` | 527 | 186 | 72 | 242 | 27 | 580 |
| Something else happens and the opponent pays | `TRIG_EFFECT` | 268 | 102 | 32 | 126 | 8 | 360 |
| Opponent's turn or phase | `TURN` | 154 | 49 | 29 | 74 | 2 | 187 |
| Action during a battle, duel or attack | `BATTLE_NOW` | 173 | 56 | 37 | 65 | 15 | 192 |
| Tests or counts the opponent's sites, hand, power | `STATE` | 103 | 42 | 13 | 45 | 3 | 186 |
| You act, opponent is the target | `TOP_CHOOSE` | 227 | 112 | 25 | 71 | 19 | 365 |
| Grabbers | `GRABBER` | 59 | 17 | 9 | 32 | 1 | 59 |
| Names the Dark or Light player, not "opponent" | `SIDES` | 68 | 26 | 6 | 33 | 3 | 68 |
| Only a message or menu text | `MESSAGE` | 8 | 0 | 1 | 7 | 0 | 563 |
| Only a rule for deploying | `DEPLOY` | 1 | 0 | 1 | 0 | 0 | 7 |
| **All** | | **2248** | 811 | 374 | 973 | 90 | |

- 1,712 classes in the set folders call `getOpponent` themselves (the 1,737 in the brief includes shared base classes). The total is higher because a newer version of a card often inherits its code from an older one.
- Beyond the table, 699 classes only use the "opponent's cards" filter. They already see every opponent and need only the team fix. 165 more mention the opponent in their text and leave the work to the engine.
- **338 of the 2,248 classes in the table look right as designed**; 1,910 need something.

**How far to trust the labels.** I compared the main label with the card's code for random samples of 60. The first two samples had 4 and 5 wrong; I corrected the script after each. A fresh third sample had **3 wrong of 60 (5%; the true rate is likely between 2% and 14%)**. For those three the yes/no "needs work" is still right. In the same sample two other cards (We're The Bait, No Disintegrations!) were marked as needing work when they do not; I corrected that rule afterwards, for 35 classes in all, and did not draw a fourth sample. The three wrong labels were Under Jabba's Protection, Transmission Terminated and Vote Now! The 699 + 165 classes outside the table were only spot-checked by reading 40 card texts.

## 2. Pattern by pattern

"Today's design" means `getOpponent` with the focus rules and no other change.

| Pattern | Example cards | What today's design would do | Verdict | Change |
|---|---|---|---|---|
| Lasting, battle | Yavin Sentry (1_68), Trandoshan (6_126), Chewie (200_5), Lobot (5_6), Master Luke (218_25) | Fixed to one opponent when deployed. In a battle against someone else it does nothing | Wrong | 1 |
| Lasting, elsewhere | Let Them Make The First Move (13_73), Kessel Surveillance System (2273_10), Weather Vane (1220_135), Battle Order (13_54), Your Insight Serves You Well (200_32) | Same. Two opponents of three are simply not affected | Wrong | 1 |
| Lasting, depends on opponent | Resistance (13_84), Fanfare (13_68), Dagobah: Cave (4_158), Death Star: Central Core (215_6), No Questions Asked (10_14) | Checks one fixed opponent and ignores the rest | Wrong | 1, some by card |
| "When the opponent does..." | Noble Sacrifice (1_99), Surreptitious Glance (5_71), Gran (6_17), Secret Plans (1100_16), Jedi Mind Trick (210_18) | Works if the player whose turn it is did it. Often silent for anyone else | Sometimes never triggers | 1 |
| Something happens, opponent pays | Stone Pile (4_39), Capital Support (9_1), The Client (214_10), Too Close For Comfort (11_40), Fulminatrix (225_20) | Someone pays, but not always the player who caused it, and you are not asked | Can hit the wrong player | 2 |
| Opponent's turn or phase | Order To Engage (4_30), Rite Of Passage (5_151), We're The Bait (5_128), Boonta Eve Podrace (11_24), Power Of The Hutt (221_27) | Right: the turn player is the one you face. But it happens on *each* opponent's turn, so it is about three times as strong with four players | Right in free-for-all; partner's turn wrong in teams | 3 |
| Action during a battle | Imperial Command (9_137), Heroes Of Yavin (7_91), Kal'Falnl C'ndros (1_15), Sergeant Barich (8_111), Balanced Attack (7_84) | Right: the other side of the battle. A third player who is not in the battle needs the choice of change 1 | Right for the players in the battle | none |
| Tests or counts | Establish Secret Base (8_124), Echo Base Operations (3_34), Imperial Domination (1104_39), A Bright Center To The Universe (7_218), Altering The Deal (1262_3) | Looks at one opponent. An Effect is not cancelled though another opponent controls the system; an Objective may flip depending on whom you face | Wrong | 1, some by card |
| You act on the opponent | Radar Scanner (1_104), Defensive Fire (4_140), Free Ride (8_52), Eventually You'll Lose (11_35), Leesub Sirln (601_226) | Offered, and carried out, against whoever you faced when the list was made | Playable, but no real choice | 1 |
| Grabbers | Allegations Of Corruption (13_52), Tentacle (1210_52), Strikeforce (200_46), Something Special Planned For Them (200_112), Do They Have A Code Clearance? (1100_12) | The ones that say "an Interrupt just played" already take from everyone. The ones that ask for "opponent's" Interrupt miss some players | Half right | 1 |
| Dark or Light player by name | Epic Duel (5_129), Darth Maul (11_54), You Must Confront Vader (9_55), Hoth: Main Power Generators (3_61), Brainiac (2_2) | Duels work if "Dark player" means that side of the duel. The rest names a player who may be neither you nor your opponent | Mixed | 4 or by card |

### Could a card break the game?

- **Loops or a wrong third player: possible.** Several parts pass the action back and forth with "the opponent of the opponent", which must come back to the first player. Battle damage is safe because both are in the battle. Sabacc is not: if you play sabacc against B during C's turn, B's opponent would be C. Fix: the focus must be a *pair* for the whole action, not one player's view.
- **No answer (null): possible.** The design does not say what `getOpponent` gives when a player has no opponents left or is out. It should give a defined answer, or the game should end first.
- **A gap in the rules for focus.** Your partner's turn in 2 against 2: neither "the turn player" nor "last chosen" is defined there for you.
- **A location bug waiting to happen.** `AbstractLocation` (lines 386, 398, 416 and on, 761, 773) offers the "opponent's" action of a location to every other player, but in the name of the one player `getOpponent` gives. It should use the player it is asking.

## 3. The central changes

**Change 1: ask the card once for each opponent.** When the engine asks a card for its lasting effects, its triggers or its possible actions, and the card calls `getOpponent` for its own player along the way, ask again with the focus set to each other opponent. Then join the answers:

- *Lasting effects (672 classes):* keep one copy per opponent. Copies made from the same line of the same card form a group. For any one player and card, only one of the group counts. So "opponent's Force drains -1" reaches every opponent, while "your Luke is power +2 while opponent occupies" is not added three times.
- *Triggers (580 classes):* "opponent just drew destiny" is true for only one opponent, so exactly one action comes back, with the right name in it. If all of them come back, it was not about one opponent: show it once and use change 2.
- *Offers and checks (488 classes):* show the action once if it is possible against anyone, and let the player pick from those it is possible against. The picked opponent stays the focus until the action ends.

A card that never asks for its opponent is built once, as now. A two-player game never takes this path. Points to test first: "once per turn" limits must be shared by the copies, and the extra asking must not slow down an 8-player game.

**Change 2: who pays (360 classes).** Set the focus for a trigger from the event: the player who caused it, or who owns the card it happened to, if that player is your opponent. If the event is yours or nobody's, the owner of the card picks one opponent. The `HitCard...LosesForce` effects in the engine should charge the owner of the card that was hit. This also covers the weapons and other cards among the 165 text-only classes that use them.

**Change 3: teams.** `Filters.opponents` (`Filters.java`, lines 435 and 458), `isStartOfOpponentsTurn` and its neighbours in `TriggerConditions`, and `isOpponentsTurn` in `GameConditions` should all ask one question: are these two players on different teams? 1,346 classes benefit. 67 classes that let an opponent act on your card need it too, so your partner is not offered those actions.

**Change 4: two sides, not two colours.** `getDarkPlayer` and `getLightPlayer` inside a duel, lightsaber combat, battle or podrace should mean the two players in it. 29 classes are duels that this repairs.

**Engine places that mean "all", not "the one I face"**

| Where | Today | Should be |
|---|---|---|
| `LocationControl.controlsLocation`, `Filters.controlsForForceDrain` | You control if *the* opponent does not occupy | If *no* opponent occupies |
| `EndOfTurnGameProcess` | Turn player and one opponent recirculate | Everyone still in |
| `StartOfTurnGameProcess` | Works out Force generation for two players | Everyone still in |
| `BetweenTurnsProcess`, `ModifiersLogic` (lines 809, 1175, 1192), `DefaultActionsEnvironment` (174), `AddUntilEndOfNextTurnModifierEffect` | Next player = opponent | Next seat |
| `PlayOutEffectResults`, `TurnProcedure` | First response = opponent of whoever acted | Next player in order who is an opponent |
| `LeavesTableCardRule`, `LostFromLifeForceRule`, `justVerifiedOpponentsReserveDeck` | Card belongs to *the* opponent | To *an* opponent |
| `ForceDrains` (lines 209, 226) | "Opponent's drain modifiers are cancelled" looks at one opponent | Any opponent of the draining player |
| `ConvertCharacterEffect`, `CrossOverCharacterEffect` | New owner = opponent of the old owner | The player who converts it |
| `BlownAwayDeathStarOrDeathStarIIRule`, `BlownAwayRebelBaseRule` | The Dark (or Light) player loses | The owner; see part 5 |

## 4. Cards that need a look one by one

Versions that share code are listed once; every class is marked in the `card_check` column of `cards.csv`.

**"Unless / if no opponent..." (66).** Asking once for each opponent gives the wrong answer here: "opponent does not occupy" would be true as soon as *one* opponent does not. Each needs the word "no opponent". A helper such as `noOpponentControls(...)` makes each a one-line edit.

A Dark Time For The Rebellion & Tarkin's Orders (218_7); Assault On Muunilinst (1291_65); At Last We Are Getting Results (14_95); Balanced Attack & Darklighter Spin (224_9); City In The Clouds (301_2); Come Here You Big Coward (1100_11, 13_61, 225_3, 7_224); Dantooine Base Operations (7_135); Dark Deal (223_9); Deactivated Hyperdrive (221_18); Defense Of Muunilinst (1291_27); Don't Do That Again (11_17, 1100_5, 1200_8, 13_16, 200_26); Dooku's Solar Sailer (1291_30); Failure At The Cave (213_13); Fanfare (11_69, 1100_13, 13_68, 200_95, 2200_5, 601_35); Hidden Base (1115_12, 1240_107); Honor Of The Jedi (9_33); I Hope She's All Right (8_38); Imperial Control (1104_40_BACK, 1220_72_BACK, 2220_72_BACK); Imperial Entanglements (1115_50, 1210_68, 201_39); It's On Automatic Pilot! (14_33); Massassi Base Operations (111_4); Muunilinst: City Of Harnaidan (1291_61); Not Within Sight Or Reach (223_1); Ominous Rumors (8_127); Prepare For Ground Assault (222_27_BACK); Qi'ra, Top Lieutenant (217_19); Quiet Mining Colony (109_4); Ralltiir Operations (7_300, 702_210042); Resistance (13_84, 6_147); Roche (1272_28, 2272_28); Search And Destroy (8_131); Security Precautions (207_26); Simple Tricks And Nonsense (1116_37, 200_28, 601_67); Strike Planning (221_6); This Deal Is Getting Worse All The Time (226_12); Twin Suns Of Tatooine (301_4); Ultimatum (13_44, 6_58); We're Leaving (204_15); Wipe Them Out, All Of Them (1109_50); Wookiee Slaving Operation (601_29); You've Never Won A Race? (13_100, 223_29); Zero Hour (219_48).

**Text says "each player" (24).** The code does it for you and one opponent, by name. It needs a loop over everyone still in the game.

3,720 To 1 (4_114); Arena Pillars (1291_8); Beru Stew (1_72); Boonta Eve Podrace (11_79, 11_24); Brief Loss Of Control (5_133); Dark Maneuvers & Tallon Roll (10_35); Echo Base Trooper (222_20); Either Way, You Win (221_57); I'm Ready For Anything (222_23); Jawa (12_108, 12_9); Kalit (6_22); Location, Location, Location (4_126); Never Tell Me The Odds (4_27); Recoil In Fear (4_58); Sense & Recoil In Fear (10_21); Sense & Uncertain Is The Future (10_46); Tallon Roll (1_270); The Client's Bounty (225_31); Uncertain Is The Future (4_151); Visage Of The Emperor (213_16, 4_135); Wittin (6_135).

**Compares your number with the opponent's (12).** Needs a rule: more than *each* opponent, or more than *any*? My proposal is in part 5.

Imperial Domination (1104_39, 1220_39); Liberation of Lothal (219_48_BACK); Merc Sunlet (1103_15, 1210_175); No One To Stop Us This Time (1210_68_BACK, 201_39_BACK); Pray I Don't Alter It Any Further (226_12_BACK); Reactor Terminal (1103_42, 1200_4); Well Trained In The Jedi Arts (301_4_BACK); You Truly Belong Here With Us (301_2_BACK).

**Names the Dark or Light player (33)**

| Card | Why |
|---|---|
| Hoth: Main Power Generators (3_61, 210_15, 222_9, 1261_112, 1282_8) | "Light Side loses 8 Force": which Light Side player? |
| Death Star (7_117), That Thing's Operational (9_135) | "Dark Side loses": same question |
| Brainiac (2_2, 1115_8, 1210_90) | Compares the hands of *the* Dark and *the* Light player |
| J'Quille (1108_40, 1230_9) | Counts "Light Side" characters: one player's, or all? |
| Weather Vane (5_30, 5_127), Lost In Space (4_127) | Capture for Dark, rescue for Light: must follow each player's own side |
| U-3PO (2_107), IT-O (2_93), Hypo (2_112), Tractor Beam (2_115), Death Star Tractor Beam (2_111) | Work only for the one Dark player, though a second Dark player may own the card |
| Underworld Contacts (1261_89), Thrawn's Ysalamir (1240_17) | Name both players; need everyone |
| Obi-Wan Kenobi, Padawan Learner (200_23, 200_145, 601_230), Rebel Tech (1103_17, 2210_110) | Cancel one side's text of a location; must mean the player on that side |
| Death Star: Level 6 Core Shaft Corridor (101_1), Scarif: Data Vault (209_25) | "Light Side controls" / "opponent occupies" is tied to one named player |
| Ahsoka Tano (211_59), Insignificant Rebellion (601_269, 1110_10), Leia Of Alderaan (1106_14) | Meant "opponent" or "Dark Side" cards; named one player |

## 5. The core rules, question by question

"Now" is the two-player rule in the [2023 Advanced Rulebook](https://res.starwarsccg.org/rules/SWCCG_2023_AdvancedRulebook.pdf) of the Players Committee. I read it through a text extract, so page numbers are approximate. Rows marked † are not from the rulebook pages I could read; they describe how GEMP or the card texts work. Everything in the last column is a **PROPOSAL**. Where `docs/multiplayer.md` already has a default, I kept it.

| Question | Now | PROPOSAL for 3 to 8 players |
|---|---|---|
| Presence, occupy (p. 43) | Presence comes from ability 1 or more, or a Presence icon. You occupy with presence, whoever else is there | No change; each player is checked alone |
| Control (p. 43) | You have presence and the opponent does not | You have presence and *no opponent* does. Partners do not block each other |
| Three players at one site | Cannot happen | All three occupy, nobody controls, nobody drains. A battle there is between two of them |
| Force drains (pp. 41-42) | Once for each location you control, each control phase. The amount is the opponent's Force icons there | Pick which opponent loses the Force. Each location once a round, even if control changes hands. In teams, partners share that limit |
| Battle (pp. 53-54) | You start it with 1 Force where both have presence. The opponent answers first | Pick one opponent present. Only those two players' cards take part; other cards there cannot be targeted |
| React (pp. 48, 170-171) | Only the other side may react to a battle or drain | Only the player attacked or drained. In teams, possibly the partner too: decide later |
| Force generation (p. 40) | Icons on your side of each location, plus 1 | A location has two sides. Every player uses the icons of their own side, so two Dark players both use the Dark icons |
| "Opponent's Force icons" | The other side's icons | The icons the chosen opponent uses. In a same-side pairing, the icons pointing at that opponent |
| "Opponent's side of the location" (pp. 83-84) | Text with "you" or "opponent" belongs to the player on that side | "You" is any player on that side; "opponent" is any opponent of that player. Actions are offered to each of them |
| Captives (pp. 160-162) | The captor's side escorts or imprisons; the Light Side frees | The capturing player holds the captive. Any opponent of that player may free it; it returns to its owner |
| Objectives that watch the opponent | One opponent | "If opponent controls X" = any one opponent. "If opponent does not" = no opponent. "More than opponent" = more than each opponent |
| Attack Run, blowing away (pp. 90, 157-159) | "Dark Side loses X" or "opponent loses X" | The owner of the destroyed location takes the loss. If it is the attacker's own copy, the attacker picks an opponent. Others lose only what cards say |
| Defensive Shields (p. 80) | Played at almost any time, aimed at one opponent's deck | A Shield works against every opponent. Same number of Shields as now; look again after test games |
| Sabacc (pp. 171-173) | Two hands, closest to 11 wins | Still two players: pick the opponent when you play the card |
| Senate majority (pp. 172-173) | Your politics is higher than the opponent's; a tie gives no majority | Higher than *each* opponent's. In teams, add the partners' politics |
| Force loss from a destiny draw † | You draw, "opponent" loses that much | The opponent chosen for that action; for a trigger, whoever caused it |
| "Opponent loses 1 Force" with no choice † | The one opponent | You pick one. Not each: that would make such cards two to seven times stronger |
| Lasting text: "opponent's drains are -1" † | The one opponent | All opponents, because the card does not leave when you turn to someone else |
| Once in each opponent's turn † | Once a round | At most once a round, on a turn the owner picks. This changes the printed effect, so it is a choice for the setup screen |

## 6. Existing multiplayer rules

**I found no official Decipher multiplayer rules for this game.**

- [Decipher's Empire Strikes Back two-player rules](https://res.starwarsccg.org/rules/esb2prules.pdf), "Future Rules", around page 16: rules for more players might be published some day. I found no sign that they were.
- [Decipher's Premiere FAQ, November 1996](https://res.starwarsccg.org/rules/premierefaq.pdf), the [2023 Advanced Rulebook](https://res.starwarsccg.org/rules/SWCCG_2023_AdvancedRulebook.pdf) and the [Tournament Guide 2.2](https://res.starwarsccg.org/wp/wp-content/uploads/Star-Wars-CCG-Tournament-Guide-2.2.pdf) are written for two players. I found nothing in them on larger games, but did not read every page of the rulebook.
- **One fan variant:** ["Unofficial" Multiplayer Rule Variants](https://www.oocities.org/collegepark/plaza/9433/sw3plr.html) by Dan Weil-Brenner ([second copy](https://www.geocities.ws/plarathas/sw3plr.html)). The author says two earlier attempts were posted on Decipher's own site; I could not find those.
  - Each player brings a Dark and a Light deck and plays two ordinary two-player games at once, one against each neighbour. Three games run side by side, and turns go round the table.
  - A win is 2 points and a tie 1. With four players there is a team version, partners sitting opposite.
  - The core rules do not change, so it answers none of the questions above. But it is **worth offering as its own mode**: every card works as it is, because each game has exactly one opponent.
- Not reachable: TheForce.Net's list of Star Wars CCG scenarios, the Players Committee's page of game formats, and BoardGameGeek threads. My searches of the starwarsccg.org forums turned up no multiplayer thread, which does not prove there is none.

## Files

- `cards.csv`: one row per class. `needs_work` is for free-for-all; `central_change` names the change above; `card_check` marks part 4; `teams_filter` = also needs the team fix.
- `classify_opponent_cards.py`: run it with the `src` folder and an output folder to refresh the list.
