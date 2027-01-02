# The free table

A table without rules, for one to eight (`freetable.html`). Everybody lays down a deck and moves the cards themselves, as on a
real table; everybody sees every move at once. The server knows no rule of the game. It knows where every card is, and who may see it.
The ways to it: "Free Table" under Play in the Game Hall, the minigames page, and the link that "Invite" gives. Nothing counts there: no credits, results or
achievements. `freetable.enabled=false` in gemp-swccg.properties closes it.

## Who does what

| File | What it does |
|---|---|
| `freetable/FreeTable.java` | One table: seats, things on the table, hands, every step (`act`), what each person may see (`view`), taking back |
| `freetable/FreeThing.java` | A card, a pile or a counter on the table |
| `freetable/FreeTables.java` | All tables, and a file for each: `replays/~freetable/<code>.json.gz` |
| `freetable/CardKinds.java` | The little it knows of a card: name, back, which way it is read, destiny |
| `FreeTableRequestHandler.java` | The addresses, and answers that wait for news |
| `js/gemp-016/freetable/freeTableModel.js` | What the page knows, and where everything lies on this screen (Node tests it) |
| `freeTableScene.js` | The picture: the 3D table's scene ([table-3d.md](table-3d.md)) with a long table and cards that go with the mouse |
| `freeTableHands.js` | Mouse, fingers, keys, the ring |
| `freeTable.js` | The door, the questions to the server, hand, piles, windows |

## Rules for the code

- **Every card is in one place:** in a thing on the table or in a hand. A step copies what it will change first (`edit`, `hand`), so it is done
  whole or not at all, and the same copies take it back. Call `edit(thing)` before you change a thing.
- **What is hidden is not sent.** A face-down card has a back and nothing else, a pile its top card and a number, a hand a number.
- **Ids belong to places, not to cards.** A card gets a new id when it comes out of a pile or a hand, and whoever looks through a pile gets
  keys that end with the next shuffle. So nobody can follow a hidden card. A shuffle can't be taken back.
- **Own piles are one's own.** Loose cards may be moved by everybody, unless the host says no. A face-down card is turned over only by its owner.
- **A new step** is one more `case` in `FreeTable.act`; the tests play at random, so add it to `FreeTableTests.anyMove` too.

`FreeTableTests` plays thousands of random steps with two and with eight. After each one all cards are there once, and no answer
to anybody has a card in it that they may not see.

## How a page stays up to date

It asks `GET /freeTable/{code}?since=<at>`. The answer waits until there is news (25 seconds at most) and has only what is new. Then the page waits a
tenth of a second, so it gets at most nine pictures a second of what somebody drags. Steps go one after the other to `/act`, each with a number of its own: one
that got no answer is sent again and is done once. Where a card is while it is dragged is sent 8 times a second and is not kept.

Every step is written to the table's file right after it, beside the game. After a restart the server has all tables again; the pages get everything anew and go on.
A table that nobody looks at for half an hour is only in its file, and after 30 days it is gone.

Measured with one card dragged all the time (8 places a second): two players 16 requests and 10 KB a second, both ways
together; eight players 62 requests and 37 KB, 14% of one processor. When nobody moves: one small request per player in 25 seconds.

## Long table

The first two sit across from each other, the next two beside them, and so on to both sides, so nobody's cards move when somebody comes. The locations
lie in one row through the whole table. Players far apart: a click on a name goes to their place, a card dragged to the edge of the screen takes the
table along, the ring has "Move to ...'s place", and cards of the hand can be played wherever the camera is.

## Card backs and table mats

What a player bought at the Merchant ([credits.md](credits.md), "Looks") is in their seat as `look`: a back for each side, and a mat. A card has the back
of whoever has it on the table. The room (docs/table-3d.md) is each player's own, under "Table"; a keepsake is in `look` too. "Table", "Other players' looks" switches those of the others off.

## Trying it without a server

    cd src && FREE_TABLE_PORT=8877 mvn -pl gemp-swccg-async -am test -Dtest=FreeTablePreview -Dsurefire.failIfNoSpecifiedTests=false

Then open `http://localhost:8877/as/Bill`, and in another browser `/as/Lisa`. It is the real server part with the sample decks.
`tools/free-table-check.py` checks the page with recorded tables (`tools/free-table-views.json`).
