# Browser checks

`tools/*-check.py` open the pages of this checkout in a real browser (Python Playwright) with a stand-in server that has made-up
tables, decks and games. They press, type, drag and look, print `ok` or what is wrong, and end with an error when something is.
No GEMP server is needed, and nothing leaves the computer.

## Run them

    python3 -m pip install --requirement tools/check-requirements.txt
    python3 -m playwright install --with-deps chromium        # also firefox and webkit, when wanted

    tools/run-checks.py                          all of them (about 40 minutes, one after the other)
    tools/run-checks.py undo hall-browser        some of them
    tools/run-checks.py hall-browser:decks       one part of a long one
    tools/run-checks.py undo --engine webkit     in Safari's engine (or firefox)
    tools/run-checks.py --list                   what there is

The folder `check-results` gets the log of each, and under `pictures/` a picture of the page at every check that failed and where
a script broke off. A script can also be started by itself: `tools/undo-check.py tools/check-games/undos`, with
`ENGINE=firefox` for another browser and `CHECK_PICTURES=folder` for pictures of what fails.

## On GitHub

`.github/workflows/browser-checks.yml` uses the same `run-checks.py`, for a pull request or a push to master that changes the web
client, a check or the workflow. It takes about 12 minutes:

| Job | What |
| --- | --- |
| Checks 1 to 6, or as many as are needed | all checks in Chromium |
| Devices 1/5 to 5/5 | every page on the devices of tier 1, each in its own engine (WebKit, Firefox, Chromium) and in Chromium too ([devices.md](devices.md)) |
| The device rules see planted faults | the self-test of the sweep, in the three engines |
| What broke, and where | puts all of it together: one short summary, and the pictures and logs as `browser-checks` to download (kept 14 days) |

By hand (Actions, browser-checks, Run workflow) it also runs some of the checks, the checks in Firefox or WebKit, or the devices of
tier 2. The other engines are not kept clean for the checks, only for the devices.

The checks are shared over the machines by how long each took before (`tools/check-seconds.json`; one that is not in the file
counts as a minute). When something is wrong the summary says what, with the line that starts the same check on a computer and the
name of each picture. The first failures also stand as notes in the pull request.

Chromium is always started with `--font-render-hinting=none`. Without it letters are wider on GitHub's machines than on a phone.

A check that fails there and passes here usually looked too early: GitHub's machines are slower at one moment and faster at the
next. Wait for what must have happened (`page.wait_for_function`), not for a longer time, and don't run it again until it is green.

## What is known

`tools/check-known.json` has the failures that stay for now: the check (as `run-checks.py --list` names it), how its line starts, and
the reason. They don't fail a run. One that is good again does, until its entry is taken out. The devices have a list of their own, `tools/device-known.json`.

## What each one looks at

| Check | Looks at |
| --- | --- |
| `access` | keyboard only, screen readers and little sight: names, contrast, focus, every journey with keys alone, large pages |
| `announcement` | the announcement in the Game Hall and its form in General Admin |
| `deck-art` | the deck builder's layout Art, on a computer, a tablet and a phone |
| `deck-extras` | Maybe pile, notes, earlier versions and compare in the deck builder |
| `deck-finder` | "Find a deck", as a page and in the deck builder |
| `deck-search` | the searches in one's own decks |
| `deck-shields` | the Defensive Shields of a day |
| `deck-start-format` | the format that the deck builder opens on |
| `deck-undo` | undo and redo in the deck builder, in every layout |
| `event-page` | the page of an event and the ways to it |
| `feedback` | Feedback in the hall and in a game, the end of a game, thanks |
| `free-table` | the free table: dragging, the ring, keys, fingers, a lost connection, eight players ([free-table.md](free-table.md)) |
| `hall-browser` | the hall's lists, pickers and forms, help with decks, game options, format definitions |
| `hall-phone` | the hall and the deck builder on phones and tablets: nothing sticks out, everything can be pressed with a finger |
| `hotkeys` | the keyboard shortcuts and their settings |
| `league-replays` | replay links in the games of a league |
| `replay` | replays: every moment shows the cards that the game had, forwards, backwards and by jumping |
| `report-player` | "Report a Player" and the reports in Admin |
| `set-picker` | the Set filter in the deck builder and the merchant |
| `share-links` | the page of a card, addresses of formats, "Copy link" |
| `table-access` | who can join and who can watch a table |
| `table-browser` | the game table: whole games, every question, the hand, fingers, several players, simple graphics |
| `table-crowd` | crowded tables: every card once, readable, nothing cut off |
| `view-switch` | the Mobile / Desktop switch on every page that has it |
| `undo` | an undo in a live game: the page looks as if the step was never taken |
| `table-perf`, `table-3d` | not among these: [table-performance.md](table-performance.md) and [table-3d.md](table-3d.md), in `table-performance.yml` |
| `campaign-host`, `campaign-skip`, `minigames-phone` | not among these: they have `campaign-scenes.yml`, which also runs when a scene on the server changes |

`tools/check-games` holds recorded games of bots for `replay`, `undo`, `table-browser` and `table-crowd`. They are written by the
test tools `ReplayBoardDump` (`boards`, `undos`), `SeatsReplayDump` and `FightsReplayDump` (`tables`); write them anew when the
server sends something new to the page.

## Other browsers

| Browser | What differs, and why |
| --- | --- |
| Firefox | No phones: Playwright's Firefox is the one for computers and has no phone screen or coarse pointer, so the deck builder's phone layouts are left out there. |
| Firefox, WebKit | `access` leaves out names and focus, `table-browser` holding and dragging a finger, `hotkeys` other keyboards: only Chromium can be asked for that. |
| WebKit | `access` does not judge the colours of select boxes: Playwright's WebKit draws them in the colours of Linux, Safari in its own. |
| WebKit | Requests for which a page stands still (saving a deck) go through a small proxy in `check_browser.py`, because Playwright does not see them. |

WebKit is Safari's engine, not Safari: fonts, native fields and the bars of an iPhone are different.

## Add one

1. Make `tools/something-check.py`. It is found by its name; the workflow need not be changed.
2. Get the browser from `check_browser.py`: `from check_browser import launch, sync_playwright`, then `browser = launch(playwright)`.
   Most checks take the stand-in server, `open_page` and `check` from `hall-browser-check.py`; `event-page-check.py` is a short example.
3. Print `ok    what` or `WRONG what   what was seen` for each check and end with 1 when one failed. With a `check` of your own, call
   `check_browser.failed(what)` right after a failure, while the page is open: that takes the picture.
4. If it needs more than a folder for pictures, say so in a comment `# run-checks: arguments ...`. If it takes longer than three
   minutes, let it be run in parts, `# run-checks: parts ...`. `# run-checks: not in webkit: the reason` leaves a browser out.
   `# run-checks: not here: the reason, in other.yml` leaves it to another workflow, which must name it. See `run-checks.py`.
5. Add it to the table above, and its seconds to `tools/check-seconds.json`.
