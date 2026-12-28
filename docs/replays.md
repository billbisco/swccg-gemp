# Replays

- **Decision record:** every game also keeps a header and its answers (`records/<game id>.header.json` and `.log.gz` under the replay folder), including a position hash every 10 answers. It stays after the game is won or called off, with no time limit. A resume that no longer matches does not change or delete it. It holds decks and the seed, so it is not sent to a player and it is not a replay link.
- **Mini-games:** the header of a Hall sabacc table, a Podrace, a lightsaber match or a game of Senate Politics also has its `table`: the pieces chosen, the target, the credits a bet was chosen from, and at a sabacc table the seeds of Lando's sleight of hand and of payout rounding, plus every answer the house gave the table in order. Made again from the header, the game plays to the same last position, without paying, awarding or the dealer's lines. A sabacc table of the campaign says what it is and can't be made again from its header yet.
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
- **Checks:** `WatcherFeedLeakTests` (nobody is sent a card they may not see), `ReplayCardInfoTests`, and in a browser
  `tools/replay-check.py` with games from `ReplayBoardDump`.
- **Undo:** what a player's page is sent after an undo is the whole table again. `UndoInBattleTests` and `ReplayWithUndoTests`
  compare a game after an undo with one that never took the step: its memory (`WholeGame`), what the inspector says, what
  the pages have on the table (`ClientTable`). `ReplayBoardDump` with undos writes such games for `tools/undo-check.py`,
  which compares the page of a live game in a browser.
  An undo puts the snapshot into the cards there are (`SnapshotData.keeping`), because conditions, filters and lasting
  effects hold the cards they were made for. `-Dcourses=3-20` lets `ReplayWithUndoTests` play more games, by seed.
