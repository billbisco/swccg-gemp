# From an error to a test

Every real error should end as a test that fails until the fault is fixed. There are three sources: a problem report from a player,
a game that failed by itself, and an exception in a server's log.

## What the server keeps

- While a game runs, the server remembers its seed, decks and answers in memory (`GameTape`). Nothing is written unless something
  goes wrong; then the game is **captured**: one JSON file in `replays/captures` under `application.root` (`GameCaptures`).
- Captures are made when the engine fails (`error-...`), when a bot's code fails and the bot passes (`bot-...`), when a player reports a
  problem (`report-<number of the report>`), and when a saved game can't go on after a restart (`resume-...`).
- A capture has **no player names**: people are "PlayerA...", "PlayerB...". The new names stand in the same order in Java's maps as the old
  ones, because the engine goes by that order in places. It does hold the decks and the seed, so it is secret while the game runs.
- Five games are kept for each cause, 300 in all, for 90 days.
- Not captured: sabacc tables, look checks and "Try this card" (their boards are set up by hand).

Admins find the files under Admin > Feedback: a link in each report, and "Games that failed" with the causes and their files.

## Play it again

Build the server first (`web.jar`), or put a classpath into `CP`.

    tools/game-to-test.sh report-12.json                  # what was on the table, what was asked, what happens now
    tools/game-to-test.sh error-1798.json CantinaNpe      # also writes captured/CantinaNpeTests.java with its file

When the player named a moment of the game, or flagged one, it also prints the table as it was then. In a test,
`game.playToTheMoment()` stops there instead of at the last answer.

| It says | Meaning |
|---|---|
| `SAME` | the same fault in the same place: the test fails until it is fixed |
| `NONE` | nothing goes wrong: fixed already, or a player's report, where the test needs a line that says what should be true |
| `OTHER` | another fault |
| `HANGS` | the last answer never comes to an end; the stack shows where |
| `DIVERGED` | the game takes another course: the code has changed since. Check out the build it names and try again |

Then fix the fault, and commit the test with the fix. For a short, readable test, rebuild the table it prints with
`VirtualTableScenario`, as the other card tests do.

## Exceptions in the logs

    tools/server-errors.py nohup.out nohup.out.*          # groups by cause: how often, first and last time, which games
    tools/server-errors.py --json nohup.out > before.json
    tools/server-errors.py --since before.json nohup.out  # only what is new

It reads only, and prints no names or addresses. Run it once a day on each server. A group that names a game may have a capture.

## Going through the reports (once a day)

1. Admin > Feedback > Broken, and "Games that failed".
2. For each: get the file, run `tools/game-to-test.sh`, read the table and the player's words, and compare with the card's text.
3. A fault: file a bug ticket with the cause and the test's name. No decks, names or replay links in a public ticket.
4. Not clear: ask the reporter. The card works as it should: say why.
5. Mark the report as done. When it is fixed and live, press **Fixed, tell the sender** instead: the player reads in the hall that it is fixed.
