# Links that other sites show

A link to GEMP that is posted on Discord or in a forum shows a title, a line about it and, for a card and most decks, a picture. The ordinary page carries this in its head (`og:` and `twitter:` tags), so every link that anybody copies works.

| Address | What it shows |
| --- | --- |
| `decks.html?deck=<id>` | the deck's name; player, event, date, format, place; the picture of its Objective or first location |
| `event.html?event=<id>`, also with `&player=` or `&game=` | the event and its first places, a player's place, or who won a game |
| `includes/league.html?event=<n>`, `includes/league-game.html?pairing=<n>` | the same for the Players Championship and the Challenger League |
| `formats.html?format=<code>` | the format and what it is |
| `card.html?card=<id>` | the card's title, side, type and text, with its picture |

"Copy link" (`copyLinkButton` in common.js) is the button on all of them.

## How it works

`WebRequestHandler` sends these pages, and `LinkPreviews` puts the tags before `</head>`. Which pages those are is the list `Page` in that class.

- There are no second addresses such as `/share/deck/12`: nobody would copy them from the address bar. Below `/play/gemp-swccg-server/` robots.txt would also keep them from many sites.
- A browser never sends the part of an address after `#`. That is why a format has `?format=`; `formats.html#format-open` still opens the format, and the page then shows the new address.
- There is no `og:url`: the server does not know the address that the visitor sees (nginx turns `/play/` into `/gemp-swccg/`), and a site without it takes the address that was posted.
- The page has the `ETag` of what was sent, with the tags, and `no-cache` as before (web-files.md).
- A preview is kept for one minute, at most 500 of them. It takes one deck, one event, one format or one card; the decks to look in are the finder's list in memory. Discord and others keep what they have read for longer.

## What it says

Only what the page says to somebody without a sign-in. A preview of an event is made from the same answer as its page (event-page.md).

For everything else (no such id, a private event, a deck that is not public yet, a playtesting card or format, an error) it only says what kind of page this is, and repeats nothing from the address. Every value is escaped, on one line and shortened.

So that a posted link also opens, two answers need no sign-in any more: `GET /deck/cardDetails` and `GET /hall/formats/json`. A visitor gets no playtesting format, and no card whose current text no public format allows.

## Pictures

The addresses are those of the browser's own list, `js/gemp-016/cards/CardImages.js` (`CardPictures`). They are on swccg.com and need no sign-in; the server has no copy of them.

## Checks

`tools/link-preview.py` prints what a robot reads for some links, and tries their pictures: `tools/link-preview.py --site https://test.swccg.com/gemp-swccg/ "card.html?card=1_168"`. Tests: `LinkPreviewsRequestTests`, `tools/share-links-check.py`.
