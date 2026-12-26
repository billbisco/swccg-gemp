# Find a deck

`decks.html` ("Find decks" in the Game Hall) and the window "Find a deck" in the deck builder search the public decks by year,
event, player, card and more. The server does the searching (`DeckFinder`), from memory.

| Source | From |
|---|---|
| Tournaments, leagues | the lists that finished events have made public (`PublicDeckDAO`) |
| Sample decks | the Librarian's saved decks |
| My decks | in the deck builder only |
| Decklists of the wiki | the wiki's own index of them, one file |

Where the server has the deck catalogue (`deck-catalogue.md`), all of these but a player's own decks come from its table and are opened from it, also for a
visitor and also from the links on wiki pages. The rest of this page is about a server without it.

## By card

"Has this card" takes a whole title ("Darth Vader": every version of that card), words of titles ("luke sky"), or the name of a version as the wiki and the decks
write it ("Prophetess (V)", "Sense (Light) (Premiere)", "Hidden Base / Systems Will Slip Through Your Fingers"). Such a name finds every version too, like the title.
Spellings of one title are one card, except that three dots count: "Han Solo" and "Han... Solo" are two cards.

28 titles belong to two different cards of one side, such as Alter of Premiere and of Coruscant. The finder calls them "Alter (Premiere)" and "Alter (Coruscant)"
(`SameTitles`). "Alter" finds the decks of both, and the list of cards offers each; the card pages of the wiki link to the one. GEMP doesn't know which
printings are one card, so the list (`same-title-cards.json`) comes from the wiki's version table: `authoring/decks/src/same_title.py` in the wiki's repository
writes it. When GEMP gets a new card with such a title, `SameTitlesTests` fails and says so: add the card to the wiki, then run that program again. After a change of the list
the next import of the deck catalogue brings the decks up to date.

## By kind of event

"Kind of event" is `event_type` of the wiki's index: `world`, `continental`, `national`, `regional`, `state`, `major`, `online`, `local`, `retro`, `other`, and `strategy`
for a list that was published without an event. GEMP's own tournaments and leagues are `online`. The rules are the wiki's (`SCHEMA.md` there); `DeckFinder.NAMES` in
`deckFinder.js` has the names for players, `DeckFinder.EVENT_TYPES` the order. A new kind is shown under its own name until it gets one.

With the deck catalogue it takes `db-scripts/update_deck_catalog_event_type.sql` and the next import. Until both are done the list is not offered, because it would have GEMP's own events only.

## In my own decks

The deck builder says at each search where it looks: "Search all cards" (or "my cards") over the filters, "Find in this deck", "Search my decks", "Search public decks".

- **Find in this deck** puts a frame on the cards that match, and says how many copies are in the deck and outside it. The deck, its order and its undo are not touched. On a touch screen the
  button "Find" opens it. The join screen's editor goes without.
- **My decks, "With this card"**: any version, or exactly one. A foil, another picture or a reprint with the same text is the same version. "My decks with this card" in a card's details starts it.
- Both use the words of the card search (`SortAndFilterCards`: `name:`, `gametext:`, `lore:`, a phrase with `_`), and nothing else of its language.
- `POST /deck/findInThis` and `/deck/findInMine` (`OwnDeckSearch`) need a sign-in. Words and cards are in the body of the request, so they are in no log of addresses. The saved decks are read for the
  answer and forgotten; the finder's memory and the catalogue never get them.

## The wiki's decklists

The file is `decks.jsonl.gz`, made by `authoring/decks/refresh.sh` in the wiki's repository; its format is in `SCHEMA.md` there.
GEMP makes nothing of its own and asks the wiki nothing when somebody searches. It reads these fields: `id`, `page`, `players`,
`event`, `event_type`, `stage`, `date`, `year`, `format`, `side`, `finish`, `starting`, `strategy`, `title`, `cards`, `outside`, `complete`, `gemp`.

Put it at `<application.root>/replays/wiki-decks/decks.jsonl.gz`, a folder that a deploy leaves alone. Copy it beside the old one
first and rename it, so that GEMP never meets half a file:

    mkdir -p "$ROOT/replays/wiki-decks"
    cp "$DECKS_DIR/decks.jsonl.gz" "$ROOT/replays/wiki-decks/new" && mv "$ROOT/replays/wiki-decks/new" "$ROOT/replays/wiki-decks/decks.jsonl.gz"

- A new file is noticed with the first search after ten minutes. No restart.
- Without the file the finder has the other sources. A file that can't be read is logged, and the decks from before stay.
- 18,000 decks take about 15 MB of memory and are read in about two seconds, beside the searches.

## The address of a deck

`decks.html?deck=<id>` shows one deck at once, also to a visitor (`GET /deck/about?id=`). Opening a deck in the page gives it this address, as a step in the
browser's history; "Copy link" copies it. `&play=1` opens "Play this deck" too; signing in to play comes back this way.

The address says where the deck is from, not its number in the catalogue: `wiki:12345` (the number of the wiki page), `t12` (the entry in the tournament), `g34d` (the game
and side) and `sample:First steps`. `DeckFinder.byId` finds these with and without the catalogue.

| What happens | Its link |
|---|---|
| The nightly import, also with a corrected deck | stays; so does `c123` |
| The server gets the catalogue, or can't use it for a while | stays; `c123` works only with the catalogue |
| The tables are emptied and filled anew | stays; `c123` can then be nobody's, or another deck |
| A league list is played again | the deck is found by its latest game, and the link with an earlier game leads there |
| A sample deck gets another name; the wiki page is deleted and made again | is gone: the page says so and offers the search |

Every id that was used before still opens its deck, `c123` too. The page then shows the lasting address.

## Similar decks

From a deck that is shown (`GET /deck/similar?id=c12`, also for visitors) and from the deck that is being built (`POST`, signed in): the ten closest public decks
of the same side, how many cards of each are in the deck, copy by copy, and what it has more.

- `SimilarDecks` compares the numbers of the titles that the finder has in memory anyway. No cards are read for it, and nothing is added to memory.
- A title counts `log(decks of the side / decks that have it)`, so a card that everybody plays counts next to nothing. What a deck starts with counts four times.
  The result is what both have, divided by what either has.
- Only the ten in the answer are opened, for the exact cards. The same cards by the same player are there once.
- A player's own deck is sent in the body of the request, not in the address, so it is in no log of addresses. It is looked at for the answer and forgotten.
- Without an Objective GEMP can't tell what a player's own deck starts with. Then the starting location of the other deck counts four times, if the deck has it.

Measured with the 18,048 decklists of the wiki on a busy computer with two cores: 8 ms to find them (at most 28), 20 ms with opening the ten, 37 ms with the way to the page.
Memory after 400 answers: the same as before (within 0.4 MB of 11.5).

## Play this deck

`GET /deck/play?id=c12` says whether the deck can be played, and offers decks for the other side: of the same event first, then of the same year, then by the years
between them; `words` searches in them. `POST /deck/play` starts the game against the computer, or opens a table. It needs a sign-in (`DeckMatch`).

- **Not started**, with the reason in words: a deck of which only a part is known, with cards that GEMP lacks or nobody could identify, with cards of the other side, or
  that no format allows. Cards in another version than the one that was played are said, and don't stop it.
- **The format** is the first in which both decks are valid: that of the deck, that of the other one, Open, Anything Goes.
- **The hall usually takes the name of a saved deck.** `HallServer.createTableWithDecks` takes the two decks themselves. From there on they go the same way as a saved
  deck: the same checks, table, bot and game. They are at the table and in its game only; no saved deck is read or written.
- **At a table for a friend** the second deck waits for whoever joins (`offeredDeck` in the hall's list). "Join with this deck" sends `offeredDeck=true` instead of a
  name; any deck of their own works as at every other table. With a friend's name the table is for that player only.
- A Game Hall that is open in another tab leaves a game against the computer to the page that started it, as with a rematch.

## Opening one

The index names cards by their wiki pages, not by GEMP's card ids. So the finder searches by title, and the deck itself comes from
its deck file, the same way as from a wiki page (`/deck/wiki`, `deckBuild.html?wikideck=`): the uploaded file (`gemp`), else
`deck-<page number>.txt`, which is made each night. When there is no such file, when only a part of the cards is known, and for a visitor
who isn't signed in, the finder shows the names of the page, each with a link to its wiki page.

"Often played with" counts the wiki's decks too, by title; the picture is the version that most of the decks have, as far as the title tells.

## Decklist pages from an event

The wiki has a program that writes drafts of its decklist pages from the decks of a finished event, so nobody has to type them. It is kept with
the wiki, because it writes the wiki's layout and reads its card and player pages. It asks these addresses, as any visitor can:

| Address | What it takes from it |
|---|---|
| `deck/find?kind=tournament&list=event`, the same with `kind=league` | the events: `value` is the id, `label` the name |
| `deck/find?event=<id>&from=<n>` | the decks: `id`, `kind`, `name`, `player`, `format`, `time`, `side` |
| `deck/found?id=<deck>` | the cards: `card` and `cardOutsideDeck` with `blueprintId` and `title` |
| `tournament/<id>` | the standings of a tournament |
| `lr-event/<number>?player=all` | `status` and the records of a league; its event id is `lr<number>` |

Decks of a league game are public as soon as the game is over. The program refuses a league that is not `FINISHED`.
A change of these names has to be made there too; `DeckFinderRequestTests` holds those of the first three.

Checks: `DeckFinderTests`, `DeckFinderRequestTests`, `FoundDeckHallTests`, `tools/deck-finder-check.py`; for one's own decks `OwnDeckSearchTests`, `DeckSearchWebClientTests`, `tools/deck-search-check.py`.
