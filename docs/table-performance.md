# How fast the game table has to be

The game page has a budget: how much it may download, how much work a move may be, how much memory a long game may take.
`tools/table-perf-check.py` measures all of it and fails when something is over. The numbers are in
`tools/table-perf-budget.json`; they were set from measurements (December 2026), with room for small additions.

    tools/table-perf-check.py                        # all four, about five minutes
    tools/table-perf-check.py --only phone-new       # one of them
    tools/table-perf-check.py --profile              # also which functions take the time
    tools/table-perf-check.py --slow                 # only the two visits, over a slow connection
    tools/table-perf-check.py --simple               # with simple graphics
    tools/table-perf-check.py --no-times --json perf.json   # as on GitHub

It needs Python with Playwright and Chromium, and no server. On GitHub it runs for every change to the web files
(`.github/workflows/table-performance.yml`), and keeps `perf.json`.

## What is measured

The Classic and the New table, each on a desktop (1440 x 900) and on a phone (390 x 844, a processor four times slower,
4G). The board is a full one late in a long game: 9 locations, 60 cards there, 20 beside the table, 9 in hand, the piles,
300 lines in the log. It is made up and always the same. The card pictures are stand-ins with the usual weight of the real
ones (December 2026): 158 KB for a scan, 460 KB for a card back, 15 KB for the small picture beside each.

| | What | Budget |
|---|---|---|
| Loading | pages, scripts and styles of a first visit (compressed) | 580 KB in 68 files |
| | the same on a second visit | 30 KB |
| | until the cards are there: desktop, phone | 4 s, 10 s |
| | pictures of a full board | 2,000 KB |
| | until these pictures are there: desktop, phone | 6 s, 14 s |
| | how much of the page jumps meanwhile | 2 % |
| A second in which only a clock runs | script functions that run: Classic, New | 200, 14,000 |
| A move | script functions that run: Classic, New | 37,000, 120,000 |
| | layouts the browser makes: Classic, New | 7, 12 |
| | milliseconds on a phone: Classic, New | 250, 400 |
| The opponent's animations | 95 of 100 frames come within, on a phone: Classic, New | 67 ms, 84 ms |
| Memory | what 500 more events add | 0.4 MB, 150 elements, 20 listeners |

Bytes, elements and the number of functions and layouts are nearly the same on every computer, so they tell a change
from noise. Seconds and milliseconds depend on the computer and on what else it does: run them on a quiet one, and
twice before you believe a bad number. GitHub does not judge them (`--no-times`).

## When the check fails

1. Look at the line that says OVER, and run it again with `--profile` for that table.
2. The usual causes: a script on `game.html` that the game does not need; a search through all cards inside a loop over
   all cards; reading a size (`offsetWidth`, `.width()`, `.css("left")`) between two changes, which makes the browser lay
   out the page each time; writing styles that are already so, which also makes the New table draw again.
3. Raise the budget only for something players get in return, and say in the commit what it is.

## What keeps it fast

- `CardGroup.inOnePass`: `layoutUI` places some forty groups. The cards are looked up once for all of them, and a group is
  placed once.
- `layoutCardElem` compares with the card's own style and writes only what is different.
- `TablePatch` leaves out every part of the New table that is the same as before (`isEqualNode`).
- `TableModel.logLines` reads the log from its end: it grows all game long.
- Card pictures: both tables show the small ones (200 pixels, `/thumb/`), and load them when they are on the screen. Where a
  card is shown so large that this looks blurred, the scan takes over once it has loaded; not on a slow connection or when
  the browser saves data (`Card.isTooSmall`, `Card.fitPicture`, `TableView.sharpen`). The scan of a card you look at closely
  is loaded then; until it is there the small picture stands in its place. The server keeps pictures cached for a year.
- `game.html` loads only the scripts of a game, not those of the hall and the deckbuilder.

## Simple graphics

A choice under Display (New table) and under Settings (Classic table), kept with the other display settings, and one for
both tables. It is on by itself only when the browser asks for less movement ("reduce motion"). Cards jump to their place
instead of moving there, foil does not shimmer, soft shadows go. It changes looks only: every card, number and sign stays, for
as long as before, and nothing a player can do is different. `simpleGraphics.js` has all of it.
