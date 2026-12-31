# Tables that nobody is playing

A game with a bot and only one person has no clock (`SwccgGameMediator.isUntimed`): it waits for its player. What happens when the player is
gone depends on the table (swccg-guild/work#1844):

| Table | Play | Test |
|---|---|---|
| Play now, against a bot | saved each turn; after 15 minutes without a request saved and taken off the server; its player finds it under Resume for 15 days (`PlayNowSaves`) | the same after 10 minutes |
| Mini-games: sabacc, Podrace, lightsaber, Senate Politics | lost after 15 minutes without its player; a bet on the game is lost, as when leaving by the menu | the same after 10 minutes |
| For two against a bot, from Create Table | stays until its player comes back. It is saved nowhere, so a restart of the server ends it | called off and gone after 10 minutes |
| For more than two, with bots and one person | stays until its player comes back, also over a restart (`SeatSaves`); never taken off a running server | called off and gone after 10 minutes, its save too |
| With several people | their clocks run, whoever doesn't answer drops out; when one is left, as above | the same |

- **The setting** is `botGames.closeIdleMinutes` (`BOT_GAMES_CLOSE_IDLE_MINUTES`), read at the start by `IdleBotGames`: 0 is never, `auto` (as
  shipped) is 10 on a server with test accounts and never elsewhere. Do not set it on Play as long as games against bots are not saved for their
  players: closing one loses it.
- **Mini-games** have their own setting, `miniGames.closeIdleMinutes` (`MINI_GAMES_CLOSE_IDLE_MINUTES`), 15 as shipped, 0 is never. They are short, and one
  that stood in the hall for 17 hours helped nobody. The player loses (`SwccgGameMediator.loseIfLeft`): a game called off would give the bet back to
  whoever walks away from a game that goes badly. Sabacc settles each hand when it ends, so an unfinished hand costs nothing.
- **Gone** means that the page of none of its people asked for news (`getLastSeen`). An open page asks every few seconds, whether its player
  answers or not. People who only watch don't count.
- **Closing** (`SwccgoServer.closeIdleBotGames`, with the cleaner, every second) is a cancel: no winner, no result. The table leaves the hall at
  once instead of after 5 minutes under the finished games.
- **The hall** says who is away: "Bill away for 6 min", from 2 minutes on, under the players of a game that is played (`playersAway.js`).

Scripts that open a table on a server end it in every case, also after an error: concede in `finally` or `atexit`, as `tools/sabacc-test-client.py`
does. The 10 minutes are only the net under that.
