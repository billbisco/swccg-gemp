# Replays

- **What a replay is:** the events that one player's page was sent during the game (`GameCommunicationChannel`), one file per
  player (`GameRecorder`). So it can show nothing that this player did not see. The page plays them through the same code
  as a live game (`GempSwccgGameUI.processGameEvent`), on both tables. `replayControls.js` has the controls and the way to a
  moment.
- **Address:** `game.html?replayId=<folder>$<recording>`. The folder is the account's number (or a name: bots, guests, and
  links with a player's name, which are found after a rename too). Use the number in links that must last. `&at=<n>` opens at the moment when n
  events have been played ("Link" copies it); `&achievement=<id>` opens before that achievement. No sign-in is needed.
- **A guest's game:** its replays grow in `replays/~unfinished` and are deleted when the game leaves the server, unless
  somebody reports a problem in it (`GameRecorder.recordForReports`). Then their names start with `reported-`, only the
  report names them, and they are deleted with the last report that does. A game that was put away and went on later has a
  replay of each part in which it was reported: each starts where that part started.
- **Card infos:** in games of two players, each time the game waits for an answer, what the inspector says about the
  cards on table is written into the replays if it changed (event type `CI`, `CardInfoRecording`). It is what somebody
  watching may know, so the same in every replay of the game. Replays from before, and of games for more players, have none: there the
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
