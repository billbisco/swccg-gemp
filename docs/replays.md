# Replays

- **Decision record:** every game also keeps a header and its answers (`records/<game id>.header.json` and `.log.gz` under the replay folder), including a position hash every 10 answers. It stays after the game is won or called off, with no time limit. A resume that no longer matches does not change or delete it. It holds decks and the seed, so it is not sent to a player and it is not a replay link.
  Each answer is added to the file as it is given (`KeptDecisions`), so after a crash the record is whole up to there.
- **Mini-games:** the header of a Hall sabacc table, a Podrace, a lightsaber match, a game of Senate Politics, an Asteroid Dogfight or Never Tell Me The Odds, against the computer or between two people, also has its `table`: the pieces chosen, the target, the credits a bet was chosen from, and at a sabacc table the seeds of Lando's sleight of hand and of payout rounding, plus every answer the house gave the table in order. Made again from the header, the game plays to the same last position, without paying, awarding or the dealer's lines. A sitting of the Sabacc campaign has the opponent's limits and odds too. Two kinds say what they are and can't be made again from their header: the scripted tables of the campaign's prologue, and a campaign table with the lucky shoe of the test server. These games have a row in the history and the same replays as a card game; the page shows them as cards on the table, without the minigame's own pictures.
- **Sabacc for up to eight** (`FullTableRecords`) is no game of the card engine and keeps the same things in its own way. The record in `records/sabacc-<code>-<time>` is the seed and every step with its time, with a hash of the table every 10 steps. After a restart the tables are made again from it and everybody sits where they sat; whoever is up has all their time again. When everybody has left, the steps are played once more and what the table looked like after each is written to `~sabacc/<id>.json.gz`, for everybody and for each seat. That file is never made again, so later rules do not change it. `sabacc-full.html?replay=<id>&view=<name>` plays it: a hand back or on, and the view of each player, of the house's gamblers, or a spectator's. The server takes the other hands out before it sends a view. Who played a hand finds the table under My Game History, with the other games for more than two (`big_game`, mode `sabacc-full`), placed by points won. If a table can't go on after an update, who comes back reads why, the record stays as it was, and the replay goes up to there.
- **Podracing for up to eight** (`RaceRecords`) keeps the same things in the same way (`CrowdRecords`, shared with sabacc): `records/podrace-<code>-<time>`, and the replay in `~podrace/<id>.json.gz`, for `podrace-eight.html?replay=<id>&view=<name>`. Here each race is a game of its own, with places from 1 to 8 (mode `podrace-eight`); whoever left is placed last, with "Left the race". A race that everybody left is called off. See [podrace-eight.md](podrace-eight.md).
- **Closed and merged accounts:** the name is replaced in the public view, the view of all hands, the list of views, the decision records and the sabacc and Podrace replays too (`KeptGameNames`). A decision record that was changed so has no position hashes any more.
- **What a replay is:** the events that one player's page was sent during the game (`GameCommunicationChannel`), one file per
  player (`GameRecorder`). So it can show nothing that this player did not see. The page plays them through the same code
  as a live game (`GempSwccgGameUI.processGameEvent`), on both tables. `replayControls.js` has the controls and the way to a
  moment.
- **One link per game:** `game.html?replayId=~game$<game id>` opens the public view of the game. `&view=<seat>` opens it
  from that seat. A "View" list on the page switches between them. Which recording holds each view is kept in
  `replays/~games/<game id>.json`, written when the game ends, for games of two and for more. A recording is named by its
  game (`<folder>/<game id>.xml.gz`), so the recording id kept in the history is the game id, and the history, league and
  achievement pages, and the notice after a game, link to `~game$<recording id>`. A seat's own recording can still be
  opened as `<folder>$<game id>`.
- **All hands:** every game also records an all-hands view in `replays/~all/<game id>.xml.gz`, where every card is face up
  as its owner sees it (face-down piles stay face down). `&view=~all` opens it, and the View list offers "All hands". For a
  casual game (not a league or a tournament) anyone with the link may open it. For a league or tournament game the game link
  does not offer or serve it, until the event's publication is known to the link. In a game for two, one hand is at the
  bottom and the other along the top; in a game for more, the other hands share the top.
- **Address:** `game.html?replayId=<folder>$<recording>`. The folder is the account's number (or a name: bots, guests, and
  links with a player's name, which are found after a rename too). Use the number in links that must last. `&at=<n>` opens at the moment when n
  events have been played ("Link" copies it); `&achievement=<id>` opens before that achievement. No sign-in is needed.
- **A guest's game:** its replays grow in `replays/~unfinished` and are deleted when the game leaves the server, unless
  somebody reports a problem in it (`GameRecorder.recordForReports`). Then their names start with `reported-`, only the
  report names them, and they are deleted with the last report that does. A game that was put away and went on later has a
  replay of each part in which it was reported: each starts where that part started.
- **Card infos:** each time the game waits for an answer, what the inspector says about the cards on table is written
  into the replays if it changed (event type `CI`, `CardInfoRecording`), for two players and for more. It is what
  somebody watching may know, so the same in every replay of the game. Replays from before this have none: there the
  inspector shows the owner, the place and the cards with it, as the table does.
- **Going back:** the events are put on the table again, without animations, from the last event of type `P`, which sends the
  whole table.
- **Size on disk**, measured on 2 January 2027. Nothing is deleted after a time.

  | Game | Decision record | All replays of the game |
  |---|---|---|
  | Two people, 12 turns (855 answers) | 2.7 KB | 88 KB (two seats, public, all hands) |
  | 4 players alone, 21 turns (3,584 answers) | 8 KB | 433 KB (six views) |
  | 4 against 4, 59 turns (15,541 answers) | 23 KB | 1.9 MB (ten views) |
  | A minigame (18 to 103 answers) | 1.3 to 2.4 KB | 13 to 43 KB |
  | Sabacc for up to eight: 1 person and 3 gamblers, 20 hands | 1 KB | 14 KB |
  | Sabacc for up to eight: 8 people, 30 hands (100 hands) | 3 KB (8 KB) | 54 KB (178 KB) |

  So 1,000 games for two take about 90 MB, nearly all of it replays; the records alone take under 3 MB.
- **Checks:** `WatcherFeedLeakTests` (nobody is sent a card they may not see), `ReplayCardInfoTests`, and in a browser
  `tools/replay-check.py` with games from `ReplayBoardDump`, or with any replays a server kept. `MiniGameRecordTests`, `BigGameHistoryTests` and
  `FullTableRecordsTests` and `RaceRecordsTests` play each kind of game, make it again from its record and look for hidden cards in every view.
- **Undo:** what a player's page is sent after an undo is the whole table again. `UndoInBattleTests` and `ReplayWithUndoTests`
  compare a game after an undo with one that never took the step: its memory (`WholeGame`), what the inspector says, what
  the pages have on the table (`ClientTable`). `ReplayBoardDump` with undos writes such games for `tools/undo-check.py`,
  which compares the page of a live game in a browser.
  An undo puts the snapshot into the cards there are (`SnapshotData.keeping`), because conditions, filters and lasting
  effects hold the cards they were made for. `-Dcourses=3-20` lets `ReplayWithUndoTests` play more games, by seed.
