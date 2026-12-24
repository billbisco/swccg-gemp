# Multiplayer: how it fits together

Tickets: [#18](https://github.com/swccg-guild/work/issues/18) (2 against 2), [#25](https://github.com/swccg-guild/work/issues/25) (free-for-all), [#36](https://github.com/swccg-guild/work/issues/36) (who can join), [#1458](https://github.com/swccg-guild/work/issues/1458) (game page).
Goal: 3 to 8 seats, any mix of people and bots, added in steps. A game for two players must stay exactly as it is.

## The one shared idea: a seat plan
`SeatPlan` (logic module) lists the seats in turn order: player, team, deck side. The hall fills it, the engine plays it, the game page draws it. Its mode id (`1v1`, `2v2`, `ffa3` to `ffa8`) is the value of the setup option `players` (kind MODE).

## Hall
- A table for two is untouched: `AwaitingTable.getSeats()` is null and it takes the old path. A bigger table keeps its people and bots in `TableSeats`.
- 2 against 2: seats 1 and 3 take Dark decks, 2 and 4 Light, unless "Deck: same side allowed" is on; then the side is only the usual one.
- The first person is the host: adds, changes and removes bots, takes a person out (who is told, and can't sit down there again), and starts a table with a bot at it. A table with only people starts when it is full. A leaving host hands the table to the next person; with only bots left it closes.
- A second bot of one skill gets a number: `~OzzelBot 2`. Every bot name starts with `~`.
- "No duplicates in a team" is checked as soon as a second deck joins a team: unique cards by title (each half of a combo card) and by persona (two different Darth Vader cards clash), and Objectives. Locations and Defensive Shields may be the same.
- Invite-only: the names, comma separated, in the table description; the host counts as invited.
- The start: `HallServer.startMultiSeatGame` asks `SwccgoServer.createGameForSeats` for a game with the seat plan, then adds bots, chat and game options. If anything fails, nothing of the game stays and the table waits on.
- During the game: a person who concedes or runs out of time is out and may keep watching; the others play on. Clocks run while more than one person is in. A game that is left to bots is called off when nobody is looking.
- At the end the hall lists everyone and the whole winning team. Nothing is recorded: no replay, history, statistics, achievements or saves.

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
| Duplicates in a team | Allowed or not, a setup choice; "not" covers unique cards (also two cards of one persona) and Objectives, but not locations and Defensive Shields |
| Sides | 2 against 2: Dark against Light by default. Free-for-all: any mix |

## Switched on where
`Multiplayer.enabled()`: on where test accounts are on (the Test server), or with `multiplayer.enabled=true`. Off on Play: the hall shows no new options and refuses a multiplayer setup.

## What a first version leaves out
Leagues, tournaments, ranked results, bonus abilities, achievements and saved games for more than two seats. Each says so instead of guessing.
