# Multiplayer: how it fits together

Tickets: [#18](https://github.com/swccg-guild/work/issues/18) (2 against 2), [#25](https://github.com/swccg-guild/work/issues/25) (free-for-all), [#36](https://github.com/swccg-guild/work/issues/36) (who can join), [#1458](https://github.com/swccg-guild/work/issues/1458) (game page).
Goal: 3 to 8 seats, any mix of people and bots, added in steps. A game for two players must stay exactly as it is.

## The one shared idea: a seat plan
`SeatPlan` (logic module) lists the seats in turn order: player, team, deck side. The hall fills it, the engine plays it, the game page draws it. Its mode id (`1v1`, `2v2`, `ffa3` to `ffa8`) is the value of the setup option `players` (kind MODE).

## Engine
- A two-player game never enters new code paths: `getOpponent`, turn order, loss and winning behave as before.
- `DefaultSwccgGame(format, seatPlan, decks, ...)` makes the game. The state of its seats is `TableSeats` (`GameState.getTableSeats()`, null for two players): who is in, the round, who faces whom. It is part of every snapshot, so a revert restores it; whoever conceded or ran out of time stays out.
- About 1,800 files ask `getOpponent(player)`. In a bigger game that method answers **the opponent this player is facing now**, so existing cards work without being rewritten:
  1. while a card is asked about one opponent (see below): that opponent;
  2. in a battle, attack, duel, lightsaber combat, sabacc game or Force drain: the player on the other side of it;
  3. while an action is being played: the opponent chosen for it; for everyone else, the player playing it;
  4. otherwise the player whose turn it is, if that is an opponent; else (own turn, a partner's turn, a player who is out) the living opponent last faced, else the next one in turn order.

  The answer is never null and never a partner. In 1 to 3 the opponent of a player's opponent is that player.
- **A card is asked once for each opponent** (`OpponentChoice`). When a card asks for its player's opponent while the game gathers its lasting effects, triggers or actions, it is asked again for every other opponent, and the answers are joined: a lasting effect reaches every opponent, but what does not depend on the opponent counts once; the same action against several opponents is offered once and its player picks one. A response is against the player who caused it; if no opponent did, the card's owner picks.
- `Filters.opponents`, "opponent's turn" and `GameState.areOpponents` know teams. `getOpponents(player)` lists every opponent still in the game, `getOtherPlayers(player)` everyone else, partners too. Card code for "unless opponent..." uses `NoOpponentCondition` or `GameConditions.isTrueForNoOpponent`, for "each player" `getOtherPlayers`.
- `getDarkPlayer()` / `getLightPlayer()` mean the two sides of the current focus. `getSide(player)` is the side of the player's own deck. New code uses seats, not colors.
- A player who is out leaves once the action in progress is finished; the engine answers for them until then. Their cards on table are lost by the usual rules (captives are released), their other cards go to their Lost Pile, their locations stay, and their turn ends.

## Rules used until Bill decides (the suggested defaults on #18 and #25)
| Question | Used now |
|---|---|
| Turn order | Seat order; teams alternate. A round is one turn for every player still in the game. The first seat begins, whatever cards say about "Light Side goes first" |
| Life Force | Each player has their own |
| Starting cards | Effects, Objectives and locations, Interrupts, each in turn order. A unique starting location is used once: the earlier seat has it, the other player chooses again. The setup options for more or other starting cards are not used |
| Locations | Shared by all. Every player uses the Force icons and game text of their own deck's side, also when several players have the same side |
| Force drain amount | The icons of the side opposite the draining player's deck, whoever loses the Force |
| Control | You have presence and no opponent has. Partners do not block each other |
| Unique cards | One for each player |
| Out of the game | A player with no Life Force is out and their cards leave the table |
| Winning | Last team with a player left |
| Battle | The initiating player picks one opponent present; the battle is between those two. Cards of others there are left out of it and cannot be used or targeted until it ends |
| Force drain | The player picks which opponent loses the Force; a location can be drained once each round |
| A card says "opponent" | The player picks one opponent when the card is played. A lasting effect applies to every opponent |
| "Unless opponent...", "if opponent does not..." | Unless any opponent does, if no opponent does |
| "Opponent's turn" | The turn of any opponent, so of each one in a round |
| Response to something nobody or a partner did | The owner of the card picks the opponent |
| Cancel, revert, more time | All players still in the game have to agree |
| Grabbers | Take from every opponent |
| Duplicates in a team | Allowed or not, a setup choice; "not" covers unique cards and Objectives |
| Sides | 2 against 2: Dark against Light by default. Free-for-all: any mix |

## Switched on where
`Multiplayer.enabled()`: on where test accounts are on (the Test server), or with `multiplayer.enabled=true`. Off on Play: the hall shows no new options and refuses a multiplayer setup.

## What a first version leaves out
Leagues, tournaments, ranked results, bonus abilities, achievements and saved games for more than two seats. Each says so instead of guessing.
