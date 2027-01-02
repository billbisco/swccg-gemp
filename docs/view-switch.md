# Mobile view and Desktop view

On a phone or a tablet a player can look at a page in its Mobile view or as it is on a computer. Every game remembers its own
choice on that device (`localStorage`, `gempViewMode.<game>`: `auto`, `mobile` or `desktop`); nothing is sent to the account.
The choice has nothing to do with Classic or Art on the game table, or with the layouts of the deck builder.

| Page | Key | Three choices |
|---|---|---|
| Sabacc | `sabacc` | Menu, Options |
| Podrace, Lightsaber, Asteroid Dogfight, Never Tell Me The Odds, Senate (battle and debate) | `podrace`, `lightsaber`, `asteroids`, `odds`, `senatebattle`, `senate` | Menu |
| Sabacc for up to eight | `sabaccfull` | under the rules |
| Podracing for up to eight | `podraceeight` | Menu |
| The Sabacc campaign's map | `sabacccampaign` | at the foot |
| Womp Hunt | `womphunt` | Options |
| Game Hall | `hall` | "Account, sign out, more"; on a tablet beside the buttons |

## What the player sees

- **Mobile view**: a button with a screen on it among the page's tools. On the smallest phones (Sabacc for eight and the Senate
  battle up to 350 px wide, Lightsaber under 600 px high) there is no room for it, and the choice is in the menu only.
- **Desktop view**: a button "Mobile view" in the lower right corner, always at its real size, also when the page is enlarged.
  Below the page a strip stays free for it, so it covers nothing. The top corner is where most games have their own buttons.
- **Automatic** is the Mobile view. If the browser itself asks for the desktop site, it is the Desktop view. Some browsers keep
  their wide window then whatever a page asks for; if Mobile does not work for that reason, the page says so.
- **A computer** has no switch on these pages. Their layout goes by the size of the window, so a narrow window already shows the
  phone's layout, and "Desktop" would change nothing. This is also true for a laptop with a touch screen. Only Sabacc, which
  places everything itself, offers all three there.
- On a large tablet held sideways both views are the same, and the buttons are not there.

`?viewMode=mobile` or `?viewMode=desktop` in the address opens a page that way, until the player presses a button.

## How it works

The narrow-screen rules of our pages ask how wide the window is. Desktop view changes the viewport line in the head to
`width=1180` (more when a phone lies on its side, so that the page has 620 px of height). The browser then lays the page out for
that width and draws it small. Nothing is loaded again, so the game, the chat and the music go on. No page may say
`user-scalable=no` or `maximum-scale`: two fingers must always be able to enlarge it. `js/gemp-016/viewMode.js` does all of it.

## A new page

    <meta name="viewport" content="width=device-width, initial-scale=1">
    <link rel="stylesheet" type="text/css" href="css/gemp-001/viewMode.css">      after the page's own
    <script type="text/javascript" src="js/gemp-016/viewMode.js"></script>
    <script type="text/javascript">ViewMode.adopt("mygame");</script>

    <button type="button" class="my-tool gv-to-desktop" hidden></button>            among its tools
    <div class="gv-menu" hidden>View on this device<div class="gv-choice"></div></div>     in its menu

A page that fills the window and never scrolls gets `class="gv-fill"` on `<html>`, and its outer element `height: 100%` in
`viewMode.css`. The page has to draw itself again on `resize`, as for a phone that is turned. In a frame (a campaign's game, the
game played while waiting for a friend) the switch is not there: the page around it has the window. The campaign's map goes back
to the phone's window while a game is open, because Sabacc has its own switch.

`html.gv-desktop` and `html.gv-hand` (Mobile view on a phone or tablet) are there for style rules.

## Pages without the switch

**The game table and replays.** They have it already, under another name. On a phone the Art table is the layout for phones, and
Classic is the computer's page made small, which two fingers enlarge (`table/phoneScreen.js`). Changing between them loads
nothing again. A second switch would offer "Classic in Mobile", which does not exist, and "Art in Desktop", which is the Art table with
everything too small to touch. Tablets show the computer's table.

**The deck builder.** On a phone "Classic+" in the layout menu is the computer's page, and the other three layouts are
built for a phone: one thing at a time instead of two halves. Which of the two is built is decided while the page loads,
so changing between them loads the page again; the deck is put back, but a search or a test hand is not. A
Desktop button could only do the same, and the rule for this switch is that nothing is lost. It can come when the deck
builder can change its halves in place.

## Checks

`node src/gemp-swccg-async/src/test/js/viewModeTests.js` has the rules. `tools/view-switch-check.py [--only podrace] [--shots folder]`
presses the buttons on every page, as a phone, a phone on its side, a tablet and a computer.
