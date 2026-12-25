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

## The wiki's decklists

The file is `decks.jsonl.gz`, made by `authoring/decks/refresh.sh` in the wiki's repository; its format is in `SCHEMA.md` there.
GEMP makes nothing of its own and asks the wiki nothing when somebody searches. It reads these fields: `id`, `page`, `players`,
`event`, `stage`, `date`, `year`, `format`, `side`, `finish`, `starting`, `strategy`, `title`, `cards`, `outside`, `complete`, `gemp`.

Put it at `<application.root>/replays/wiki-decks/decks.jsonl.gz`, a folder that a deploy leaves alone. Copy it beside the old one
first and rename it, so that GEMP never meets half a file:

    mkdir -p "$ROOT/replays/wiki-decks"
    cp "$DECKS_DIR/decks.jsonl.gz" "$ROOT/replays/wiki-decks/new" && mv "$ROOT/replays/wiki-decks/new" "$ROOT/replays/wiki-decks/decks.jsonl.gz"

- A new file is noticed with the first search after ten minutes. No restart.
- Without the file the finder has the other sources. A file that can't be read is logged, and the decks from before stay.
- 18,000 decks take about 15 MB of memory and are read in about two seconds, beside the searches.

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

Checks: `DeckFinderTests`, `DeckFinderRequestTests`, `tools/deck-finder-check.py`.
