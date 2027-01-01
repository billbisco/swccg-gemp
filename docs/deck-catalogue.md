# The deck catalogue

One table with every deck that everybody may read: the decklists of the wiki, the decks that finished events have made public, and the
sample decks. "Find a deck" (`find-a-deck.md`) finds what is in it and opens decks from it. The wiki stays the place where people write and
correct historic decklists; everything here is a copy that can be emptied and filled again.

Without the tables, or while they have no decks of the wiki, the server works as it did without them.

## Tables (`src/db-scripts/update_add_deck_catalog.sql`)

| Table | A row |
|---|---|
| `deck_catalog` | a deck: what is known about it, its exact cards (`1_168:2,7_297\|13_54`, those outside the deck last) and what GEMP lacks or shows a stand-in for (`notes`) |
| `deck_catalog_title` | a card title with a number |
| `deck_catalog_card` | "this deck has a card with this title", by title and by deck |

- **`id`** names the deck in GEMP (`c123`, as in `deckBuild.html?finddeck=c123`). It stays when the deck is corrected. The unique pair `source`, `source_key` says where
  the deck is from: the number of the wiki page, the entry in the tournament, the league with the list, the name of the sample deck.
- **The key of `deck_catalog_card` is the title, not the version.** Someone who looks for Darth Vader means every version of the card, and cards that GEMP
  lacks have a title but no id. The exact version is in `deck_catalog.cards`; to find one version, take the decks with the title and look there.
- **`revision`** is a hash of everything about the deck. The same hash means that nothing has to be written.

## Decks of the wiki

They come from one file, JSON lines in gzip, one deck on each line: the line of the wiki's own index (`decks.jsonl.gz`, format in `SCHEMA.md` of the wiki's
repository) with one more field:

| Field | |
|---|---|
| `deck_file` | the GEMP deck file of the page, word for word: the uploaded one, else the one made each night from the page (`deck-<page id>.txt`), or `null` |

Nothing is worked out twice: the index knows the player, event, date and lines, the deck file the exact cards, stand-ins and missing cards.
`tools/deck-catalog-join.py` puts the two together. Pages on the lists given with `--hold` are left out.

    tools/deck-catalog-join.py --index decks.jsonl.gz --page-decks <folder of deck-*.txt> --uploads <the wiki's images folder> --hold <list> deck-catalogue.jsonl.gz
    java -Xmx512m -cp web.jar com.gempukku.swccgo.decks.DeckCatalogImport [--dry-run] [--many-lost] deck-catalogue.jsonl.gz

The import takes the database from the same settings as the server. It reads and checks the whole file first, then writes only decks that are new, changed or gone, 200 to a
transaction. Run again, it writes nothing; stopped halfway, the next run does the rest. It refuses (exit 3, nothing written) a file without decks,
with a page twice, or with which more than 3% of the decks (and more than 20) would go or could no longer be opened. `--many-lost` is for when that is
right. A file that is cut off or broken ends it with exit 1, also before anything is written.

Only card ids that this GEMP knows are taken from a deck file. After an update of GEMP with new cards, make the deck files and import again.

### The kind of event

`deck_catalog.event_type` is `event_type` of the index (`update_deck_catalog_event_type.sql`). Script, server and import can come in any order: without the column the server and the import
leave the kind of event out and everything else is as before. The first import with the column writes every deck of the wiki that has a kind once more, about as long as the first import took;
ids and links stay. Events on GEMP keep `NULL`: they are online.

### The text of the day

A deck has the texts that were in force on the day of its event. Many files have an older one, mostly because the wiki page links the card by its title, which is the page of
the first version, and the file is made from the page. Such a card is not allowed in Open ("older text of a card").

The import reads it as the text of that day (`TextInForce`), by the dates of `TextState`: an older text that was replaced by then becomes the one that came after it, which can be
another older text or the current one.

- **Only from older to newer.** The end that GEMP has for a text can be the last day possible. So a text that ended before the event has surely ended; that a text came too early is never sure.
- **Not in formats of a certain time** ("Premiere - Original VS7" and the like), which have texts of their own, and not in Anything Goes, where a player may choose. When only the year or the month is known
  and the text changed in it, the file is right.
- **The dated pools of Virtual Modern** ("Premiere - Virtual Set 7": Open as it was, `premiere_vs0` to `premiere_vs27`) are read this way too. They also accept an older text that was in force on a
  day between their `textsFrom` and `textsUntil`; `occupancyDate` decides which of the replaced and withdrawn cards (701, 702) are legal, and `valid` has the preview cards that could be played before
  their set came out. So the decks of those events can be played with the cards they had.
- **Never silently.** Each card is noted (`text` in `notes`), and the deck says so in the finder and in the deck builder.
- **Why here:** the finder, the button on the wiki page and "Play this deck" all open the deck from the catalogue, the day is known here, and players' own files are read the same way. A server without the
  catalogue opens the files as they are.
- Older texts without dates in `TextState` (the Players Committee's withdrawn cards in set 601) stay as the file has them. Those have to be linked right on the wiki.

After a change of a date in `TextState`, import again. The import says how many decks were read this way (`newerTexts`).

## The Defensive Shields of a day

Many lists don't have the cards outside the deck. "Add the shields legal on ..." in the deck builder (`POST /deck/shields`), and a box to tick in "Play this deck", add the Defensive Shields that the deck
lacks and that were legal then, by side, format and day (`DatedShields`), each with the text of that day. For any other deck the button "Defensive Shields of a day" asks for the day.

- **The recorded list stays apart.** The row in the catalogue and what the finder shows are never changed. In the deck builder the added cards are one step for Undo, and a line in the deck's notes
  names them, also after a save. In a game they are at that table only.
- **`defensive-shield-dates.json`** has the first and last day of every text of the 67 shields of Reflections III and the current Virtual Sets, withdrawn ones (702) too, and of The Mythrol. The first day counts, the
  day a text was replaced doesn't. `unsure`: days for which there is no proof; these cards are named and not added. A new shield, or a changed date in `TextState` or the table of withdrawn cards,
  makes `DatedShieldsTests` fail until the list follows.
- **One card once:** all texts and printings of a title are one, and its Virtual card is another one. A deck that has one keeps its own version.
- **When only the month is known,** only cards that were legal in all of it, with one text. When the day (or only its year), the format or the side is not known, nothing is offered and the page says why.
- **Not known yet:** formats with older Virtual cards (sets 601 and 1100 to 1292), and Open before 24 September 2014.
- The bans are those that the format has today. A deck with an older text or a withdrawn shield can be played in Anything Goes only.
- Not among them: cards that come from outside the deck by another card, such as the systems of Hidden Base.

## Decks of events and sample decks

The server puts them in itself, when it starts and with the first search after ten minutes. It takes exactly what `PublicDeckDAO` and the Librarian's decks have at that
moment, and takes out what is not among them any more. A source that can't be read is not shown until it can, whatever is in the table. Saved decks of
players never get here. A player's new name, or a closed account, is written to the event decks at once.

## Why the searching is done in memory

Measured with the 18,048 decklists of the wiki with cards, deck files made up for them, and 500 more decks: 914,888 rows of cards. MariaDB 10.11 with a buffer pool of 128 MB, on a
busy computer with two cores, so compare the numbers with each other only.

| | From the wiki's index, in memory | Table, searched in memory (this) | Table, searched with SQL |
|---|---|---|---|
| Java heap | 17 MB | 9 MB | under 1 MB |
| A search with all its lists of choices | 10 to 52 ms | 10 to 43 ms | 37 to 330 ms; one over 5 s |
| The same with one tuned query, and the counting in Java | | | 80 to 240 ms, for the query alone |
| Opening a deck | a file from the wiki | about 1 ms | about 1 ms |

Every search also says what each choice of six lists would leave. For a database that is six more counts over up to all decks, each time. So the server
reads names, dates and title numbers of all decks from the table (0.7 to 0.9 s), and again only when something in it has changed. Cards are not kept in memory.

On disk the tables take about 88 MB (`deck_catalog` 24, `deck_catalog_card` 64), 103 MB with free space. The first import took about 65 s, one without changes 12 to 25 s.

Checks: `TextInForceTests`, `DatedShieldsTests`, `DeckShieldsWebClientTests`, `tools/deck-shields-check.py`, `DeckCatalogTests` (needs `-Dgemp.test.dbUrl`; it drops the catalogue of that database), `DeckFinderTests`, `DeckFinderRequestTests`, `tools/deck-finder-check.py`.

## Bots play these decks

`tools/selfplay-decks.py deck-catalogue.jsonl.gz > decks.txt` picks about 1,100 decks that together have every card of all decks, and
`tools/selfplay.sh 0 560 out 240 decks.txt` lets random players play them, Light against Dark, with all checks of the self-play. As many seeds in a row
as the side with more decks has play every deck once; later seeds put them together differently. `out/groups.txt` has the faults, `out/cards.tsv` in how
many games each card was in a deck, drawn and used. Allow about 10 seconds for a game. A second run shows the cards that were never used early in the game:

    tools/selfplay-decks.py --times 3 --unused out/cards.tsv deck-catalogue.jsonl.gz > unused.txt
    SELFPLAY_OPTIONS=-Dgemp.selfplay.wanted=$PWD/out/cards.tsv tools/selfplay.sh 0 200 out2 240 unused.txt
