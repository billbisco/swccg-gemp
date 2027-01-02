# Phones, tablets and computers

GEMP is played on everything from an old phone to a very wide screen. `tools/device-sweep.py` opens every page, in every
state that we know of, on a list of devices, and says what a person would call a fault. It needs no server.

## The devices

`tools/devices.json` has them, with the reason for each. All browser checks that need a device take it from there.

- **Tier 1** is for every change: 320 px wide (where the accessibility rules, WCAG 2.2, want a page to work without moving
  sideways), a small iPhone, the usual iPhone, the usual Android width (360), an open folding phone, the smallest iPad, a
  small laptop, a usual desktop, and Firefox.
- **Tier 2** is for a look at everything, started by hand: large phones, folded ones, other tablets, half a screen, 200%, very wide screens, and Play as
  an icon on the home screen.

The sizes are those of the page, not of the screen: the browser's own bars take a part of it. `sideways` is the page after
turning the device, `screen` the whole screen, and `tall` the page when the bars have folded away, which is what `100vh` means
on a phone. `insets` are what the notch and the home bar take from a page that says `viewport-fit=cover`.
Some of Playwright's own sizes are not those of the real device, so our list does not use them. The open Fold 7 is Playwright's
size; we could not check it.

Each device has its engine: WebKit for Apple, Chromium, or Firefox. WebKit is Safari's engine, but not Safari itself. A real
iPhone may still differ in its fonts, its keyboard and its bars.

## When is a screen finished?

1. Nothing sticks out, and the page never moves sideways, from 320 px on.
2. Every control can be reached and pressed, upright and sideways. With a finger it is 40 px high and wide, with a mouse 24.
3. The way on (Play, Pass, Done, Sign in) is in sight without scrolling, and what the page
   is there for has a quarter of the window or more.
4. A window fits, or scrolls inside, and its closing button is always in reach.
5. Text to be read has 12 px or more. A field has 16 px on a touch screen, or an iPhone enlarges the page.
6. Turning the device loses nothing: the window stays open, and what was typed is still there.
7. Nothing is told only to a mouse that hovers.
8. Heights use `dvh`, not `vh`, wherever something ends at the lower edge.
9. A page with `viewport-fit=cover` keeps its controls away from the notch and the home bar.
10. The sweep is quiet for the page, and somebody has looked at its pictures.

## Running it

    tools/device-sweep.py --tier 1 --out folder             the devices that matter most, with pictures
    tools/device-sweep.py --page guest --device phone       one page on the phones (an id or a group)
    tools/device-sweep.py --page game --state new           only the flows with "new" in their name
    tools/device-sweep.py --widths --page guest             every width from 320 to 2560
    tools/device-sweep.py --self-test                       does each rule still see its fault?
    tools/device-sweep.py --list                            all pages and states

Open `index.html` in the folder: all pictures side by side, with a red frame around each fault, and a choice of page, device
and fault. `faults.txt` has the list, the heaviest first. A machine with two processors needs about 45 minutes for all pages on
the devices of tier 1 with two parts at once, and 3 to 5 minutes for one page; so look at the page you have changed, and run
everything before a release. A large run is split: `--shard 1/6 --json part1.json --out folder`, and then `--merge part*.json --out folder` for all of it together.
The exit code is 0 when there is nothing new.

Without WebKit and Firefox installed (`playwright install webkit firefox`), `--engine chromium` looks at all devices with
Chromium.

GitHub runs tier 1 for every change of the web files ([browser-checks.md](browser-checks.md)) with `--engine both`: each
device in its own engine, and in Chromium too, so that a run with `--engine chromium` at home finds the same. Firefox only
plays computers: Playwright's has no phone screen.

## The rules

| Rule | What it finds |
|---|---|
| `not-fitted` | a page that is drawn for a computer and made small |
| `sideways`, `sticks-out` | the page moves sideways; words end outside the window |
| `out-of-reach`, `covered` | a control that nothing scrolls to; one with something else over it |
| `small-target` | under 40 px for a finger, or under 15 px for a mouse, with something else beside it |
| `zooms-in` | a field under 16 px on an iPhone |
| `small-text`, `overlap` | a sentence under 11.5 px; two texts in one place |
| `window`, `window-close` | a window that does not fit; one that cannot be closed |
| `vh` | something ends under the bars of the browser |
| `main-action` | the way on is not in sight |
| `main-area` | what the page is there for (the table, the list, the cards) has less than a quarter of the window |
| `safe-area` | a control under the notch or the home bar |
| `keyboard` | a field that is covered while the keyboard takes nearly half of the screen (Android; Safari moves the page by itself) |
| `turn` | something is lost when the device is turned |
| `hover-only` | something is seen or told only while a mouse is over it |
| `script-error`, `not-reached` | a script failed; a state could not be opened |

Few false alarms matter more than many rules. What lies over something else on purpose does not count: an open list, a
window, cards on the table. A control that may be small on purpose gets `data-any-size`.
The rules are in `tools/device_rules.js`. A new rule needs a planted fault in `PLANTED` (`device-sweep.py`).

## Known faults

`tools/device-known.json` lists the faults that are still there, each with its page, states, devices, rule, element and
reason. A new fault fails the run. So does a known one that is gone, in a run over whole pages: take it out of the list. The
list only ever gets shorter. A state, a device or an element may be `*`; a device may be an id, an id with `upright` or
`sideways`, a group, `touch` or `mouse`. With `"engine": ["webkit"]` an entry is only about that engine. `--write-known "reason"` adds what a run has found.

## A new page, or a new state

A new page needs nothing: the sweep finds it, and opens it plain and signed out. Its states come into `STATES` in
`tools/device_pages.py`:

    "guest.html": [Flow("guest", "guest.html", lambda: Server(signed_in=False), [
        ("play as a guest", None, {"main": "#playNowButton"}),
        ("feedback", click("#feedbackButton"))])]

A flow is a page opened once, the server it talks to, and its states one after the other: a name, what to do (a script, a
function of the page, or None), and what more is known. `main` is the way on, `area` what the page is there for
(a selector, or a name and a script that gives left, top, width and height), `wait` the milliseconds until it is drawn.
The server is a stand-in: `Server({"/path": answer})` has tables, decks, events and a merchant, and answers more if told to.
A page part in `includes/` that the hall shows is named in `covers` of the flow that opens it. Pages that the server writes
itself are found when a Java method `static String ...Page(...)` returns their HTML.
