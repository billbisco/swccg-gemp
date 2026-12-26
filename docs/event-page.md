# The page of one event

`event.html` shows one tournament or league to anybody, without a sign-in.

| Address | What it shows |
| --- | --- |
| `event.html?event=<id>` | the standings and every game |
| `event.html?event=<id>&player=<name>` | one player's place, record, games and deck |
| `event.html?event=<id>&game=<id>` | one game |

The id is that of the tournament, or `league-` and the code of a league. The Players Championship and the Challenger League (`lr3`) have pages of their own, `includes/league.html?event=3&player=<name>` and `includes/league-game.html?pairing=<id>`, and `event.html?event=lr3` leads there. `eventPageUrl` (common.js) makes all of these addresses.

Links to it: the hall's lists of running and finished events, the names in their standings, the message at the end of a player-made tournament, and an open deck in the deck finder.

## What is public

`GET /eventHistory/event?id=` (`EventPageService`) says the same to everybody:

- Decks are named only when the tournament is over. Decks of leagues are never named.
- A private player-made tournament has the same answer as one that does not exist: 404.
- Replays of tournaments and leagues are not linked: only the player has those. The pages of the Players Championship and the Challenger League link theirs, which are public.
- The answer has no number of an account, no address and no id of a recording.

A game that has no result is listed as such. For the Players Championship and the Challenger League the page also has the games that are still to be played, forfeits, and cancelled games, with the reason that the director gave.

## Player-made tournaments

Their result stays when they are over: one row in `player_tournament` with the id `done:<id>` (`MadeEventResult`). It has the numbers of the accounts and not the names, and no decks. Nothing is kept of a private one.

## Database

Run `src/db-scripts/update_event_page_indexes.sql` once. The page works without it, but then each first look at an event reads the whole of `game_history`. An answer is kept for 10 seconds, or 5 minutes when the event is over.

## Checks

`EventPageServiceTests`, `EventPageRequestTests`, `DbEventPageDAOTests` (a real database, with `-Dgemp.test.dbUrl`) and `tools/event-page-check.py`.
