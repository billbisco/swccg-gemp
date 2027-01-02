# Multiplayer: how it fits together

Tickets: ticket 18 (2 against 2), ticket 25 (free-for-all), ticket 36 (who can join), ticket 1458 (game page).
Goal: 3 to 8 seats, any mix of people and bots, added in steps. A game for two players must stay exactly as it is.

## The one shared idea: a seat plan
`SeatPlan` (logic module) lists the seats in turn order: player, team, deck side. The hall fills it, the engine plays it, the game page draws it. Its mode id (`1v1`, `2v2`, `3v3`, `4v4`, `2v2v2`, `ffa3` to `ffa8`) is the value of the setup option `players` (kind MODE).

## Hall
- A table for two is untouched: `AwaitingTable.getSeats()` is null and it takes the old path. A bigger table keeps its people and bots in `TableSeats`.
- Two teams: odd seats take Dark decks, even seats Light, unless "Deck: same side allowed" is on; then the side is only the usual one. With three teams (`2v2v2`) every seat takes any deck.
- The first person is the host: adds, changes and removes bots, takes a person out (who is told, and can't sit down there again), and starts a table with a bot at it. A table with only people starts when it is full. A leaving host hands the table to the next person; with only bots left it closes.
- A second bot of one skill gets a number: `~OzzelBot 2`. Every bot name starts with `~`.
- Table options for more than two players (`GameOptions`, set on `SeatsInPlay` by `HallServer.applySetup`, also after a restart). With teams only: `teamNoDuplicates`, `teamForceDrains` (once / noLimit), `partnersJoinAttack`. For every big table: `battlePayments` (mostPaid / lastPayer / fixed), `trueOutOfPlay` (owner / everyone), `uniqueCards` (perPlayer / perTeam, with teams only / oneForAll / unlimited), `sideCards` (onePlayer / eachOpponent), `everyTurnLosses` (usual / everyTurn), `opponentsTurnForce` (oncePerRound / eachTurn), `insertCards` (one / eachPlayer), `podraces` (perGame / perPlayer / unlimited), `podraceLosers` (one / everybody), `presenceAllies` (Jedi Presence and Dark Jedi Presence: false / true, also allies in the battle; never the other side; `Filters.countedByPresence`). A new one needs: the option and its list in `GameOptions`, a line in `applySetup` and in `SeatsInPlay.getTableRules`, and in `bigGames.js` its group on the form (`OPTIONS`) and a sentence for each choice (`RULES`, the usual choice first). Lobby and game page show what is not the usual rule, and all of them under "Show all rules".
- "No duplicates in a team" is checked as soon as a second deck joins a team: unique cards by title (each half of a combo card) and by persona (two different Darth Vader cards clash), and Objectives. Locations and Defensive Shields may be the same.
- Who can join and who can watch: as at a table for two (`TableAccess`): anyone, or up to 20 named players; watching also nobody. The host may invite more until the start (`POST /hall/<table>/invite`). More may be invited than there are seats: the first to sit down play.
- The start: `HallServer.startMultiSeatGame` asks `SwccgoServer.createGameForSeats` for a game with the seat plan, then adds bots, chat and game options. If anything fails, nothing of the game stays and the table waits on.
- During the game: a person who concedes or runs out of time is out and may keep watching; the others play on. Clocks run while more than one person is in. A game that is left to bots is called off when nobody is looking.
- All such games together have at most `multiplayer.maxSeats` (24) seats: three games for 8, or six for 4. A finished game counts until it is removed from memory (5 minutes). Games with nobody but bots left take turns: one is played, the others wait. The next table stays open and its host is told.
- At the end the hall lists everyone and the whole winning team. The log ends with the order of finish (`FinishOrder`, `SeatsInPlay.getFinishOrder`): "Order of finish: 1. Leia; 2. Han (out in round 9: Conceded)"; the page reads that line (`TableModel.order`).
- **Play again** (`HallServer.playAgain`, `POST /hall/<game id>/again`): the first of its people who asks opens an invite-only table for the same people, bots, seats and options; the others sit down on their old seats. Someone who is out may ask before the game is over. It works while the finished game is on the server.
- **Decision record:** the same header and answer log as a save (`records/<game id>.header.json` and `.log.gz` in the replay folder) is written as the game goes on and kept after it ends. It is not deleted when a restart cannot continue the game.
- **History** (`GameRecorder.recordSeats`): a game that is won or called off goes to the tables `big_game` and `big_game_player` (`BigGameDAO`), with everybody's place, deck and reason. Each seat, including a bot, has a replay, and so does the public view (`~public`, recording id = the game id). They are written to disk while the game goes on (`ReplayOnDisk`), with card inspect details (`CI`). A called-off game is kept with event ending in `(cancelled)`. On a clean restart the unfinished files are flushed first and the same files are continued, so the replay still starts at the beginning. `game_history` never hears of it, so statistics, ratings, leagues, deck lists and achievements can't count it. The page is `GET /gameHistory/big`, shown under My Game History; it still gives a player only their own replay. The server does not make the tables: run `db-scripts/update_add_big_games.sql`. Until then nothing is kept and nothing is shown.
- **Onlookers** may come at any moment unless the host lets only named players or nobody watch (`SwccgGameMediator.canWatch`; administrators always may), and may chat. They get only cards of zones that are open to all (`GameCommunicationChannel`).
- **A restart does not end a game** (`SeatSaves`). It is saved as Play now games are, in the table `game_save` under the owner `~seats`: at the first quiet point of each turn, and when the server stops. After the start `HallServer.resumeSeatGames` (every minute, for games that found no room) puts each game back: same table, people, bots, chat room, clocks. Everyone has 5 minutes to come back before time runs. A game with only bots left is not resumed. If the game can't go on after an update, the hall says so. A game that is not resumed is kept in the history as called off, with the replays up to where it stopped (`GameRecorder.keepStoppedSeats`).
  - The save is the start (`GameSaveHeader`: seat plan, decks, skills, options, seed) and a log of everything that changed the game: every answer, the bots' too, so their dice don't matter; and as marked entries (`DecisionLog.Mark`) the server's passes, players who went out, auto-pass settings, and each load from a snapshot. Anything new that changes a game without being an answer needs a mark, or the replay goes another way.
  - The same build reads the snapshot (under a second); another build replays the log (about 5 seconds for 9 turns of a game for 8). Bots keep their memory only through a snapshot.

## Engine
- A two-player game never enters new code paths: `getOpponent`, turn order, loss and winning behave as before.
- `DefaultSwccgGame(format, seatPlan, decks, ...)` makes the game. The state of its seats is `SeatsInPlay` (`GameState.getSeatsInPlay()`, null for two players): who is in, the round, who faces whom. It is part of every snapshot, so a revert restores it; whoever conceded or ran out of time stays out.
- About 1,800 files ask `getOpponent(player)`. In a bigger game that method answers **the opponent this player is facing now**, so existing cards work without being rewritten:
  1. while a card is asked about one opponent (see below): that opponent;
  2. in a battle, attack, duel, lightsaber combat, sabacc game or Force drain: the player on the other side of it;
  3. while an action is being played: the opponent chosen for it; for everyone else, the player playing it;
  4. otherwise the player whose turn it is, if that is an opponent; else (own turn, a partner's turn, a player who is out) the living opponent last faced, else the next one in turn order.

  The answer is never null and never a partner. In 1 to 3 the opponent of a player's opponent is that player.
- **A card is asked once for each opponent** (`OpponentChoice`). When a card asks for its player's opponent while the game gathers its lasting effects, triggers or actions, it is asked again for every other opponent, and the answers are joined: a lasting effect reaches every opponent, but what does not depend on the opponent counts once; the same action against several opponents is offered once and its player picks one. A response is against the player who caused it; if no opponent did, the card's owner picks.
- Asking once per opponent is kept cheap by `ModifierQueryCache`: an answer that was found without asking who faces whom (`SeatsInPlay.getFacingReads`) is reused for the next opponent. Code that depends on the opponent has to ask `getOpponent` or `getPlayer(side)` for it, so that this is noticed.
- **The target decides who the opponent is** (`OpponentByTarget`). The action made for each opponent takes the same targeting steps before it starts; the owner of the opponent's card chosen says which one goes on. It works for targeting steps that implement `ChoosesOnTable` and choose one card; for all others the player is asked.
- **Only an action that is about an opponent asks for one** (`OpponentInAction`): "deploy a card from Reserve Deck" does not, also when the card names an opponent elsewhere. The name of the opponent, or its card text, has to be in the action when it is offered. Card code that asks `getOpponent` only while the action is carried out has to call `action.setOpponentMeant(game.getOpponent(playerId))`.
- `SeatsSweepTests` (by hand, `-Dseats.sweep=/tmp/sweep.csv`) plays every card whose `opponent_from` has `player` at a table for three; the column `sweep` of `cards.csv` has the last results. "open: not set up by the sweep" are mostly cards that wait for something to happen.
- `Filters.opponents`, "opponent's turn" and `GameState.areOpponents` know teams. `getOpponents(player)` lists every opponent still in the game, `getOtherPlayers(player)` everyone else, partners too. Card code for "unless opponent..." uses `NoOpponentCondition` or `GameConditions.isTrueForNoOpponent`, for "each player" `getOtherPlayers`.
- `docs/multiplayer-study/cards.csv` lists every card that names an opponent. `opponent_from` says how a card finds its opponent, worked out from the code by a script (not checked card by card): `target` (the card chosen), `host` (the card it is on), `zone` (whose deck or side), `cause` (who did it), `player` (its player is asked), `lasting` (every opponent). The columns `status` and `status_note` say for the cards of part 4 of the study whether they are done, fine as they are or open.
- `getDarkPlayer()` / `getLightPlayer()` mean the two sides of the current focus. `getSide(player)` is the side of the player's own deck. New code uses seats, not colors.
- A player who is out leaves once the action in progress is finished; the engine answers for them until then. Their cards on table are lost by the usual rules (captives are released), their other cards go to their Lost Pile, their locations stay, and their turn ends.

## Rules used until Bill decides (the suggested defaults on #18 and #25)
**Decided by Bill (24 December 2026):** with several opponents, a player first chooses whom a Force drain is against, and the same for cards that affect "opponent" (Fear, for example: the player chosen then picks 2 Force from hand or 1 from Reserve Deck). Everything else in the table is still a suggested default.

| Question | Used now |
|---|---|
| Turn order | Seat order; teams alternate. A round is one turn for every player still in the game. The first seat begins, whatever cards say about "Light Side goes first" |
| Life Force | Each player has their own |
| Starting cards | Effects, Objectives and locations, Interrupts, each in turn order. A unique starting location is used once: the earlier seat has it, the other player chooses again. The setup options for more or other starting cards are not used |
| Locations | Shared by all. Every player uses the Force icons and game text of their own deck's side, also when several players have the same side |
| "Both players" when a card compares the two (Neck And Neck: "if both players have < 10 Life Force ... both players retrieve 4 Force"; both draw destiny) | You and the one opponent you choose; nobody else takes part |
| Force drain amount | The icons of the side opposite the draining player's deck, whoever loses the Force. At Tatooine: Bluffs who played it and their teammates use the Dark side, everybody else the Light side, whatever their decks |
| Control | You have presence and no opponent has. Partners do not block each other: both control the location, and either may Force drain there. With an opponent there nobody controls |
| Unique cards | One for each player, on table and played in a turn (personas too). Partners may each have the same unique character at the same site, and both count. Only while one partner is in a battle there is the other's copy left out, like all cards of players who are not in the battle |
| Table option for unique cards (`SeatsInPlay.getUniqueCards()`) | `PER_PLAYER` (as above), `PER_TEAM`, `ONE_FOR_ALL` or `UNLIMITED`. See [Unique cards: the table option](#unique-cards-the-table-option) |
| Out of play (decided by Bill, 24 December 2026) | A unique character, starship or vehicle out of play, by title or persona, stops only its owner from playing it again. With the table option "True out of play" (`trueOutOfPlay`, off) anybody's stops everybody. Cards of that name on table stay in both cases. A card text such as "if Luke is out of play" looks at everybody's cards (a default). `getCardsOutOfPlayFor(player)` is the rule, `getAllOutOfPlayCards()` what a text sees |
| "Once per game", "once per turn" limits on a title | Counted for each owner of such a card, so everyone has their own Defensive Shields |
| Dark Side, Light Side, "each Dark..." on a card | Every player of that side |
| Podrace ([Bill's rulings](multiplayer-special-cards.md)) | One in the whole game, started by anybody, partners of the card's owner too. Everybody may draw one race destiny in one control phase a round: the owner's (Dark card) or that of the next opponent after them who is still in (Light card). Each player races alone. The winner has more than 24 and more than every opponent. The loser is the winner's opponent with the lowest total, also one who did not race; the winner chooses among equals. All race destinies and Podracers leave. Options: `podraces`, `podraceLosers` |
| Somebody goes out during a Podrace (a default) | Their race destinies go to their Lost Pile and they are neither winner nor loser. If Boonta Eve Podrace was theirs, the Podrace ends without a winner and the others' race destinies go to their owners' Used Piles; it still counts as the one Podrace |
| "If you have won / lost a Podrace" | Each player's own record of the game: whoever only took part has not lost |
| 'Insert' cards | A Reserve Deck holds one of a name from opponents, whoever put it there. Option `insertCards`: one from each opponent |
| Kalit, Wittin: "6 Force from each player" | Every player pays, so all must have the Force |
| "To deploy, requires Force from each player's Force Pile" (Jawa and others) | Every player pays, so all must have the Force |
| Brainiac: Dark Side and Light Side hand cards | The cards in the hands of all players of that side |
| U-3PO | Adds his power for the Light player in the battle. When his cover is broken, the Light player of the battle may steal him; outside a battle, the Light player the engine has in focus |
| "More than opponent" (you) / "opponent has more" | More than each opponent / any one opponent has more. "Unless opponent occupies more..." fails as soon as one does. An Objective flips back when any one opponent controls more |
| "At the start or end of opponent's turn, opponent..." | The player whose turn it is |
| Blown away Death Star or Rebel base | Its owner loses the Force |
| Out of the game | A player with no Life Force is out and their cards leave the table |
| Cards of a player who is out that come back later | Race destinies after the race, or a card stacked on a location: to that player's Lost Pile instead of their Used Pile, hand or decks |
| Cards on the side of a player who is out | A card somebody deployed on that player's side of the table (Goo Nee Tay, Bad Feeling Have I, Order To Engage, the Seekers) goes to its owner's Lost Pile, as when the card it is on leaves the table. The same for a partner's card. The owner is not asked for another side |
| Winning | Last team with a player left |
| Battle | The initiating player picks one opponent present, never a partner; the battle is between those two. Cards of others there are left out of it and cannot be used or targeted until it ends |
| Force drain | The player picks which opponent loses the Force, never a partner. From one location a team drains the same player at most once a round (a drain that is canceled counts: in a game for two a canceled Force drain is not made again either, and otherwise each partner could try again until one is not canceled); a partner may drain another opponent there. The table option "Force drains by a team: no limit" lifts this. An Undercover spy of any opponent stops every partner. `SeatsInPlay.canBeForceDrained` |
| A card says "opponent" | The card targeted decides: its owner is the opponent, and further targets are that player's cards. The player is asked to pick an opponent only when no card decides it (a hand, a Reserve Deck, Force loss). A lasting effect applies to every opponent |
| A card on an opponent's card | "Opponent" is the owner of that card, also for its lasting effects |
| "Insert" cards, cards played to opponent's side | The player picks whose Reserve Deck or side; "opponent" is that player when the card is revealed |
| "Unless opponent...", "if opponent does not..." | Unless any opponent does, if no opponent does |
| "Opponent's turn" | The turn of any opponent, so of each one in a round |
| Response to something nobody or a partner did | The owner of the card picks the opponent |
| Cancel, revert, more time | All players still in the game have to agree |
| Grabbers | Take from every opponent and stack all copies, also when the card says "opponent just played". A partner's card is never stacked and costs no extra Force. "All Interrupts of that title are unique" and "other copies are destiny -3" still count for everyone |
| Duplicates in a team | Allowed or not, a setup choice; "not" covers unique cards (also two cards of one persona) and Objectives, but not locations and Defensive Shields |
| Sides | 2 against 2: Dark against Light by default. Free-for-all: any mix |

## Unique cards: the table option
Only with more than two players. `CardTraits.getCardsCountedForUniqueness(player)` is the one place that says whose cards on table count; deploying from hand, "deploy ... from Reserve Deck", replacing a character and permanent weapons all ask it. Bill named the options; the details are defaults.

| Question | Per player (default) | Per team | One for all | No limit |
|---|---|---|---|---|
| Which cards on table stop a unique card | The player's own, and those an opponent has stolen | The same, and those of partners | Everybody's, both sides of the Force: a Dark Lando stops a Light Lando | None, not even the player's own |
| Same title, same persona, a permanent weapon, a card aboard | All count | the same | the same | None |
| Two or three dots | Two or three for each player | for each team | on the whole table | None |
| Combo cards | Each title is counted by its own dots | the same | the same | None |
| Uniqueness changed by game text | The uniqueness the card has now is the one that counts | the same | the same | None |
| Played this turn (cards that deploy) | Counted for the player | for the team | for everybody | Not counted |

The same in every mode:
- **Locations**: unchanged, one of a unique location for the whole table, and converting works as always. Diamonds ("one per system") are unchanged too.
- **Interrupts**: a unique Interrupt is played once a turn by each player. "Once per game" and "once per turn" texts are counted for each player and title, so two copies of one player share them.
- **Objectives and Defensive Shields**: one of a title for each player.
- **Starting cards**: until the first turn begins, unique cards count per player, also with one for each team or one for all. So everybody can start with the same Objective, Effects and characters. All of these stay; after that nobody (nobody in the team) may deploy another while one is on table.
- **Crossing over and stealing**: a card that comes to another player without being deployed stays, and so does the copy that is there. Only the old rule remains that one player with two cards of one persona loses one of them; with no limit that rule is off.
- **Replacing a character with another version** works only on the player's own character, never on somebody else's copy. With no limit and two copies on table the choice is not offered; the new card can simply be deployed.
- **Effects and side cards** (Visage Of The Emperor) are unique cards like any other: one for all means one on the table after the start.
- **Out of play** has its own option (`trueOutOfPlay`), also with no limit: Luke out of play stops his owner from playing another.
- **Two copies do not add up**: the rule that modifiers of cards with the same title count once unless they say "cumulatively" stays, so with no limit two Lukes add 1 to Force generation, not 2. What each copy does to itself (its power, its immunity) counts for each.

## What the game page reads with more than two seats
Everything is added to what is sent today; with two seats nothing changes. `table/tableModel.js` is the one reader for the new table.

**Classic or new.** Both tables show games of every size, and every player can change between them during the game, a watcher and in a replay too: Settings, "Table", or the button beside the chat's tabs; in the new table under Display. With nothing chosen a game for two opens in the classic table (the original page) and a bigger one in the new; on a phone every game opens in the new one, which has a layout for phones (`table/phoneScreen.js`; tablets count as computers). The choice is kept in the browser, apart for the two sizes (`BigGames.savedTable`), and the hall offers it where a big table is made or joined; `?view=classic` or `?view=new` in the address sets it for one page. The classic page gets its places for more than two players from `ui.classicSeats`; where that is missing or reports `gameViews.classicFailed(error)`, the new table is shown, and the other way round when the new one fails (`table/gameViews.js`).

| Event | Added | Meaning |
|---|---|---|
| `P` | `teams="0,1,0,1"` | A team for each name in `allParticipantIds`, same order. Without it everybody plays alone |
| `P` | `sides="DARK,LIGHT,DARK,LIGHT"` | The side of each player's deck, same order |
| `GS`, each `<playerZones name>` (one for every seat) | `forceGeneration`, `raceTotal`, `politicsTotal`, `sabaccTotal` | That player's number; -1 does not apply, sabacc -2 is hidden |
| the same | `battlePower`, `battleNumBattleDestiny`, `battleNumDestinyToPower`, `battleNumDestinyToAttrition`, `battleDamageRemaining`, `battleAttritionRemaining`, `immuneToRemainingAttrition` | Only for the players in the battle |
| the same | `duelOrLightsaberCombatTotal`, `duelOrLightsaberCombatNumDestiny` | Only for the players in it |
| the same | `outOfGame="true"` | The player has no Life Force left |
| `GS` | `<powerAtLocations name="..." locationIndex0="5" .../>`, one for every seat | Power at each location, -1 is none |
| `GS` | `cardStates="12:Hit,Undercover 34:Missing"`, also with two players | One or two words for what happened to a card in play (`CardStates`) |

The dark and light attributes and the two PowerAtLocations elements must still be there. Card events need nothing new: `zoneOwnerId` is the player.

The numbers are computed once per refresh in `SeatStats`, tests are `SeatsPageEventsTests`, and `SeatsReplayDump` (test scope) plays a game with bots and writes what a player or a watcher receives as a replay file for the page. `FightsReplayDump` does the same for an attack, a duel, a lightsaber combat and a hand of sabacc.

A question whose every answer is a player's name ("Force drain at Hoth: whom?") can also be answered by tapping that player's strip or cards; it needs nothing beyond the names as `results`.

### How far the page may lag behind
With more than two players the page plays only the last 2 seconds of what just came (1.5 seconds before a question for this player); everything before is put on the table at once, and the log has every line (`GameAnimations.hurry`). The title says "Waiting for your decision" only when the question can be answered. Games for two play every move as before.

### The rules of the table
The `P` event has `tableRules="battlePayments:mostPaid,teamForceDrains:once,partnersJoinAttack:false,trueOutOfPlay:owner"`: ids and values of the table options (`SeatsInPlay.getTableRules`), those about teams only with teams. The page says them in sentences (`bigGames.js`) in the Options tab and under Display, "?", "How big games work"; an id it does not know is left out.

### Whom the table waits for
`<ge type="WF" allParticipantIds="p4,p5" seconds="3,0"/>`, only with more than two players, to everybody at the table and to who only watches: who has had an open question for more than half a second, and for how many seconds. Empty: nobody. New ones are told once a second, an answered one is taken back at once. It never says what is asked, and it is not in saved games or recordings. The new table shows "Choosing" with the question clock at the player and "Waiting for p4" where one's own question would stand; with two players it works that out by itself.

### A Podrace with more than two players
`playerZones` has everybody's `raceTotal` as before. During the race `GS` has one more child (`PodraceStats`); without it the page shows the totals only:
`<podrace racers="p1,p2,p4" controlOf="p3" winner="p2" losers="p4"/>`

| Attribute | Meaning |
|---|---|
| `racers` | Who has a Podracer or race destiny |
| `controlOf` | Whose control phase brings the next race destiny ("opponent's control phase": the next opponent after the owner of the card who is still in) |
| `winner`, `losers` | Only while the race is being finished, `losers` once they are known; several with the table option "Multiple Podrace losers". |

### Bluff cards
Nothing new: each bluff card is a stacked face-down card with its own owner. With cards of several players on one location the page shows a stack for each, with the player's number and how many.

### Battles with several players
Rules: [multiplayer-battles.md](multiplayer-battles.md). Everything is sent only in a game with more than two seats, and only while such a battle or question is open. Sent by `BattleSideStats`; `BattleSidesReplayDump` writes real battles for the page.

| Event | Added | Meaning |
|---|---|---|
| `GS` | two children `<battleSide side="attackers" players="p1,p4" .../>` and `side="defenders"` | The sides, players in the order they are asked. Missing: the page shows two players as before |
| the same | `joined="p4"` | Who of `players` came in by choosing to help |
| the same | `power`, `numBattleDestiny`, `numDestinyToPower`, `numDestinyToAttrition` | Totals of the side; `numBattleDestiny` with what single players add |
| the same | `battleDamageRemaining`, `battleAttritionRemaining`, `immuneToRemainingAttrition="true"` | What the whole side still has to satisfy, one number each; missing: nothing |
| the same | `go="true"` | This side is asked now: weapons segment, battle destiny, or forfeiting; missing on both otherwise |
| the same | `turn="p4"`, `acted="p1"`, `passed=""` | Who is asked now, and who of the side has acted or passed in this go, the same when the side is asked for battle destiny or to forfeit (somebody asked again is taken out of `passed`) |
| `GS`, `<playerZones name>` of everybody in the battle | `battleRole` = `attacker` or `defender`; `battlePower`; `addedBattleDestiny` | The player's own part of the power; battle destinies the player's own cards add, which the player draws (`2` is shown as "+2"; missing: none). No damage or attrition here: that belongs to the side |
| `SB`, `ATB`, `RFB` | nothing | The cards that take part, for all players; somebody who joins comes with `ATB` |

Both questions are ordinary `MULTIPLE_CHOICE` decisions, so the ordinary dialog, bots and saved games need nothing new. The added parameters let the page show them better:

| Question | `results` | Added parameters |
|---|---|---|
| "Battle at X: whom?" | One for every allowed choice: `p2`, `p3`, `p2 and p3`; last `Cancel` | `choose` = `battle`; `locationIndex`; `players`, one for each result: `p2`, `p3`, `p2,p3`, and empty for Cancel. Players who only come together (a team) are together in every result |
| "Y attacks Z at X: join?" | `Stay out`, `Help Y`, `Help Z` (only what is allowed) | `choose` = `join`; `asButtons` = `true`; `locationIndex`; `attackers` and `defenders`, the sides so far (`p1`, `p2,p3`); `side`, one for each result: empty, `attackers`, `defenders` |

Forfeiting stays the `CARD_SELECTION` "Choose Force to lose or a card from battle to forfeit", and battle destiny the yes-or-no question. With more than one player on the side both carry (the first two as in [multiplayer-battles.md](multiplayer-battles.md)):

| Parameter | Meaning on the page |
|---|---|
| `choose` = `pay` or `destiny` | Which of the two it is |
| `passTo` = `p3,p5` | Who can do it after this player; the first one is named. Forfeiting: send `min` = `0`, the button says "Pass to p3", and choosing no card is the pass. Destiny: "If not, p3 is asked." |
| `passTo` empty | Forfeiting: `min` = `1`, no button, and the line "You cannot pass: nobody after you can pay." |
| `passNote` = `p3 has nothing left to forfeit` | May be left out. A line of the engine's own instead of the one above |

The expected sums of power on the page come from `powerAtLocations`, so they are what everybody has there now, before battle destiny and effects that count in battle only.

## Switched on where
`Multiplayer.enabled()`: on where test accounts are on (the Test server), or with `multiplayer.enabled=true`. Off on Play until it is opened there (next section): the hall shows no new options and refuses a multiplayer setup.

## Opening big games on Play
Do this in this order. Nothing here changes games for two players.

1. **The tables first.** Run `src/db-scripts/update_add_big_games.sql` on Play's database. It makes `big_game` and `big_game_player`, touches nothing else and may run twice. Without them big games work, but none is kept in the history, and games played before the script has run are not added later. The table `game_save` (`update_add_game_save.sql`) must be there too: it lets a game go on after a restart, and Play now already uses it. On Play the database `gemp-swccg` is in the container `swccg_wiki_db`, not in the stopped `gemp_swccg_db_1`; on Test it is `gemp_swccg_db_2`, where the tables exist since 24 December 2026.
2. **Switch on.** Done on 24 December 2026: `MULTIPLAYER_ENABLED=true` and `MULTIPLAYER_MAX_SEATS=24` stand in the `.env` of Play's `src` folder. The server reads them once, at its start, and a plain restart keeps the old values: the container has to be made anew. **Always with all of Play's compose files**; with `docker-compose.yml` alone Play would lose its database, its heap size and the sign-in:
   ```
   cd /opt/gemp-swccg/src && docker compose -p gemp_swccg_1 -f docker-compose.yml -f /root/playnow-play/override.yml -f /root/playnow-play/db-override.yml -f /root/playnow-play/ports-override.yml -f /root/playnow-play/swccg-login-override.yml up -d --no-deps --no-build --force-recreate build
   ```
   Do it when nobody plays, hold `/root/.vps-deploy.lock`, and copy `/root/.m2` out of the old container and into the new one, or the next deploy loads all of Maven's files again. Never use `TEST_ACCOUNTS_ENABLED` for this on Play; it also opens accounts with a name and a password.
3. **Look.** The Play form offers "Players". Open a table for 3 with two bots, play a turn, concede. The end shows the order of finish, and My Game History lists the game with a replay that opens.

| Setting | Test | Play |
|---|---|---|
| `TEST_ACCOUNTS_ENABLED` | `true`; this alone switches big games on | never set |
| `MULTIPLAYER_ENABLED` | not needed | `true` since 24 December 2026 (Bill) |
| `MULTIPLAYER_MAX_SEATS` | 24 when not set | 24 |

**How many at once: three games for 8, that is `MULTIPLAYER_MAX_SEATS=24`, the default.** Neither memory nor processor stands in the way. Look at the "Pace of game" lines of the first evenings; if they are calm, raise it in small steps (32, then 48) and look at the heap each time: more than three games at once were never measured, and Play's heap is 2 GB. The setting counts the seats of all big games in memory, finished ones too for 5 minutes. When it is full, the next table stays open and its host is told.

**Load and memory**, measured on 24 December 2026 with `BigGamesLoadTests` (`-Dseats.load=3`), on a test machine with 2 cores, not on Play. Three games for 8 at once, 24 scripted people with an open page, a replay and saves each, 60-card decks, 5 to 8 rounds, beside one game for two against a bot.

| Memory (heap after a full clean-up) | |
|---|---|
| The server with a game for two, before | 85 MB |
| Three games at rounds 5 to 8 | about 65 MB more: 42 MB for the 20 states each game keeps to go back to, 24 MB for all the rest |
| The replays, if they were held in memory as before | 108 MB more, and about 20 MB more with every round. They were the biggest part, so they are now written to disk as they grow (`ReplayOnDisk`) and take at most 64 KB of text each |
| The games over, still on the server | about 20 MB more |
| After they left the server | nothing stays behind |

| On disk | |
|---|---|
| A saved game | 0.1 MB for the snapshot and 0.02 MB for the move log, one row each in `game_save` |
| All 24 replays, finished | 3.5 MB |
| All 24 replays, while they grow | up to 4 MB each, uncompressed, in the folder `replays/~unfinished`. At startup the files of saved games are kept and continued; every other file there is deleted |

| Processor | |
|---|---|
| One answer in a big game | half need less than 2 ms, 95 of 100 less than 12 ms, 99 less than 23 ms |
| Showing it to all 8 pages | 0.3 ms on average, 99 of 100 less than 3 ms |
| All three tables with one answer a second each, as fast people play | 5 to 10% of one core, with the game for two and the scripts themselves |
| All three as fast as the machine can (nobody plays like that) | one to two cores |
| The end of a game: finishing 8 replays | about half a second, for this game only |

| What the game for two notices: time until its answer is done | Half under | 95 of 100 under | Longest |
|---|---|---|---|
| Alone | 5 ms | 23 ms | 78 ms |
| Beside three big games at a human pace | 2 ms | 10 ms | 124 ms |
| Beside three big games at full speed | 8 ms | 41 ms | 400 ms |

At a human pace it notices nothing (the first line is slower only because the engine was still warming up). The processor and answer times are the worst of runs 2 to 4. In the first run, before the replays went to disk, one answer in each big game took about 3 seconds of processor time; it did not happen again and the cause is not known. Play really runs with a heap of 2 GB (Test: 1.5 GB), on a server with 4 cores and 7.7 GB of memory that other programs share (looked up on 24 December 2026; the 15 GB in `docker-compose-prod.yml` is not what runs). Three games for 8 take about 65 MB more, some 3% of it.

**What to watch** in the server's log, the first days:
- `Pace of game`: where the time of a game went.
- `is missing in the history`: a finished game could not be stored. `can't be written; it is given up`: a replay is missing, the game itself went on.
- `can't go on after the restart` and `is not being saved`: saved games that failed.
- The server's memory and answer times on an evening with three big games, and the folder `replays`: every person in a big game adds a file.

**Switching off again.** Set `MULTIPLAYER_ENABLED=false` and make the container anew, as above. That takes the big games off the server: let them finish first, or tell the players.
- The "Players" option is gone and nobody can open such a table. Games for two go on as always.
- A big game that was running is saved but does not come back while the switch is off. If it is switched on again within 15 days, the game goes on; after that the usual clean-up deletes the save.
- My Game History keeps showing the big games already played, with their replays. Leave the two tables where they are.
- To allow fewer games instead, lower `MULTIPLAYER_MAX_SEATS` the same way. At `2` no big game can start, but the option stays visible and the hosts are told that there is no room.

## What a first version leaves out
Leagues, tournaments, ranked results, bonus abilities and achievements for more than two seats. Each says so instead of guessing.
