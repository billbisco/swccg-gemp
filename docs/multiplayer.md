# Multiplayer: how it fits together

Tickets: [#18](https://github.com/swccg-guild/work/issues/18) (2 against 2), [#25](https://github.com/swccg-guild/work/issues/25) (free-for-all), [#36](https://github.com/swccg-guild/work/issues/36) (who can join), [#1458](https://github.com/swccg-guild/work/issues/1458) (game page).
Goal: 3 to 8 seats, any mix of people and bots, added in steps. A game for two players must stay exactly as it is.

## The one shared idea: a seat plan
`SeatPlan` (logic module) lists the seats in turn order: player, team, deck side. The hall fills it, the engine plays it, the game page draws it. Its mode id (`1v1`, `2v2`, `ffa3` to `ffa8`) is the value of the setup option `players` (kind MODE).

## Hall
- A table for two is untouched: `AwaitingTable.getSeats()` is null and it takes the old path. A bigger table keeps its people and bots in `TableSeats`.
- 2 against 2: seats 1 and 3 take Dark decks, 2 and 4 Light, unless "Deck: same side allowed" is on; then the side is only the usual one.
- The first person is the host: adds, changes and removes bots, and starts a table with a bot at it. A table with only people starts when it is full. A leaving host hands the table to the next person; with only bots left it closes.
- A second bot of one skill gets a number: `~OzzelBot 2`. Every bot name starts with `~`.
- "No duplicates in a team" is checked as soon as a second deck joins a team: unique cards (locations and Defensive Shields too, and each half of a combo card) and Objectives.
- Invite-only: the names, comma separated, in the table description; the host counts as invited.
- The start stops at one method, `HallServer.createMultiSeatMediator`: the engine is connected there. Bots, chat, game options, start and the tables list around it are done.

## Engine
- A two-player game never enters new code paths: `getOpponent`, turn order, loss and winning behave as before.
- About 1,800 files ask `getOpponent(player)`. In a bigger game that method answers **the opponent this player is facing now** (the focus), so existing cards work without being rewritten:
  1. in a battle, attack, duel or lightsaber combat: the player on the other side of it;
  2. while an action is being played: the opponent chosen for that action, when the player had a choice;
  3. otherwise: for anyone but the player whose turn it is, the player whose turn it is if that is an opponent; for the player whose turn it is, the opponent they last chose, else the next opponent in turn order.
- `getOpponents(player)` lists every opponent still in the game. Code that must mean *all* opponents uses it.
- `getDarkPlayer()` / `getLightPlayer()` mean the two sides of the current focus. New code uses seats, not colors.

## Rules used until Bill decides (the suggested defaults on #18 and #25)
| Question | Used now |
|---|---|
| Turn order | Seat order; teams alternate. A round is one turn for every player still in the game |
| Life Force | Each player has their own |
| Out of the game | A player with no Life Force is out and their cards leave the table |
| Winning | Last team with a player left |
| Battle | The initiating player picks one opponent present; the battle is between those two |
| Force drain | The player picks which opponent loses the Force; a location can be drained once each round |
| A card says "opponent" | The player picks one opponent when the card is played |
| Grabbers | Take from every opponent |
| Duplicates in a team | Allowed or not, a setup choice; "not" covers unique cards and Objectives |
| Sides | 2 against 2: Dark against Light by default. Free-for-all: any mix |

## What the game page reads with more than two seats
Everything is added to what is sent today; with two seats nothing changes. The original page has places for two players, so a bigger game opens in the new table (`table/tableModel.js` is the one reader).

| Event | Added | Meaning |
|---|---|---|
| `P` | `teams="0,1,0,1"` | A team for each name in `allParticipantIds`, same order. Without it everybody plays alone |
| `P` | `sides="DARK,LIGHT,DARK,LIGHT"` | The side of each player's deck, same order |
| `GS`, each `<playerZones name>` (one for every seat) | `forceGeneration`, `raceTotal`, `politicsTotal`, `sabaccTotal` | That player's number; -1 does not apply, sabacc -2 is hidden |
| the same | `battlePower`, `battleNumBattleDestiny`, `battleNumDestinyToPower`, `battleNumDestinyToAttrition`, `battleDamageRemaining`, `battleAttritionRemaining`, `immuneToRemainingAttrition` | Only for the players in the battle |
| the same | `duelOrLightsaberCombatTotal`, `duelOrLightsaberCombatNumDestiny` | Only for the players in it |
| the same | `outOfGame="true"` | The player has no Life Force left |
| `GS` | `<powerAtLocations name="..." locationIndex0="5" .../>`, one for every seat | Power at each location, -1 is none |

The dark and light attributes and the two PowerAtLocations elements must still be there. Card events need nothing new: `zoneOwnerId` is the player.

The numbers are computed once per refresh in `SeatStats`, tests are `SeatsPageEventsTests`, and `SeatsReplayDump` (test scope) plays a game with bots and writes what a player or a watcher receives as a replay file for the page.

## Switched on where
`Multiplayer.enabled()`: on where test accounts are on (the Test server), or with `multiplayer.enabled=true`. Off on Play: the hall shows no new options and refuses a multiplayer setup.

## What a first version leaves out
Leagues, tournaments, ranked results, bonus abilities, achievements and saved games for more than two seats. Each says so instead of guessing.
