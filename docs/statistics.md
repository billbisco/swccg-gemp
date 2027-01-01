# Visitor statistics

GEMP counts visits and games, so that we can see whether people find the game and stay with it. Admins see the totals
under Admin, Statistics (`#admin/statistics`).

## What is never stored

No names, e-mail addresses, IP addresses, browser names, places, chat or decks. `MetricsEventType` refuses any other field
than the ones below, and every value is a number or one of a fixed list. A guest has an anonymous id, made from their guest
cookie; a browser that sends Do Not Track or Global Privacy Control has none, nor has a member. The number of a game in the
rows is made up for them and is not its game id. Times are cut to the minute.

Detailed rows (`metrics_event`) are deleted after 90 days. Daily totals (`metrics_daily`) stay; they have no ids.

## What is counted

| Event | When |
|---|---|
| `visit` | Once for each browser, page and UTC day: `hall`, or `start` (sign-in page and Play now page). The browser keeps the day in its local storage; one that keeps nothing is not counted |
| `play_click` | A Play now game was started: `frontpage` by the buttons on swccg.com, `direct` on the Play now page |
| `minigame_start` | A minigame was opened, by an account or a visitor: `sabacc` (each table, also in the story), `podrace`, `lightsaber`, `senate` or `womphunt`. Shows which to put first on the minigames page |
| `game_start` | A game of the hall with at least one person: the side of the only person or `both`, and the bot, `none`, or `several` (more than two seats) |
| `turn_reached` | The game got to turn 3, 5 or 10 |
| `game_end` | `person_won` or `bot_won` with one person in it, `finished` with more, `cancelled` |
| `game_abandoned` | Nobody was there for 30 minutes, or the game was saved and put away. Once, and once more if it is taken up and left again |
| `game_feedback` | One tap after a game, once from each player: it ran `fine` or something was `off`, with the bot and the format. Without the game and without an id. The daily totals also have the bot and the format |
| `game_resume` | A person took up a saved Play now game again, and after how many days |
| `signup_after_guest` | A guest got an account, and the turn they had got to |
| `outbound_click` | A link to the wiki or swccg.com, by kind of page (`/card`, `/article`, `/forum` ...), never its address |

Not counted: games of bots alone, sabacc, Podraces, lightsaber matches, Senate Politics, look checks, Try a card, and replays.

## Limits of the numbers

- A visit is a browser, not a person. Two browsers are two visits; a week adds up its days. A member who opens the start page while signed in goes on
  to the hall and is counted for both.
- `active_minutes` are minutes with a person connected (a connection counts for up to 5 minutes after it is lost). After a
  game is taken up again, the minutes start from zero.
- A game that is running when the server stops has no end; one that goes on after a restart has an end without a new start.
- A guest who clears their cookies is a new guest. The ids can follow a guest for 90 days at most.

## Do new players come back?

A table from the game history, for as long as GEMP keeps it: accounts by the month of their first finished game, and how many finished another
game 1 to 7, 8 to 30 and 31 to 90 days later. Only totals leave the server. An account counts in a period only when the period is over, so a
young month shows few. All kinds of games are in it, also sabacc and Podraces; guests have no account and are not.
One person with two accounts is two players, and an account that is deleted leaves the table. Test accounts of a server are in its own numbers.

## How it works

`GameMetrics` is told by `HallServer` about starts, returns and sign-ups, and looks at the running games once a minute on a
thread of its own. `MetricsRecorder` puts events in a queue of 500, and one thread writes them. A full queue, a database that
is away or missing tables lose events and are logged at most once an hour; no game waits for it. `POST /metrics/visit` and
`/metrics/click` take at most 100 events an hour from one address, which is kept in memory only.
