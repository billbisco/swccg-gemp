# Large games: what they cost and how to measure it

Anything Goes allows decks of up to 1000 cards (`DeckSize.HARD_MAX`), and a table has up to 8 seats.

## Measure
```
SELFPLAY_OPTIONS="-Dgemp.selfplay.measure=true -Dgemp.selfplay.deck=1000 -Dgemp.selfplay.mode=ffa8 -Dgemp.selfplay.answers=1200" \
  tools/selfplay.sh 1 1 out 60
```
Random players and random cards of every set. `out/measured.tsv` has one row for each game:
- `median`, `p99`, `worst ms`: the engine's work for one answer, with what the pages and replays are told.
- `card infos s`: the part of it for the card infos in replays (games for two only).
- `to a page KB`: what one player is sent after one answer, before compression. `biggest`: mostly a look through a whole deck.
- `save`, `load`: a snapshot of the game as the server keeps it.
- `game MB`: memory of the game with its steps for undo; `replays MB`: the replays that wait in memory for the end of a game for two.

All times are processor time, so other work on the computer hardly counts. `<seed>.turns` has a line for each turn, to see what
grows. `LargeDeckBenchmark` does the same with the good bots and merged tournament decks, which fill the table more.

## A faster engine must play the same game
`<seed>.trace` has a line for each answer: a hash of where every card is, and what is asked and offered; then every card info of
the replays. Play a seed before and after a change: the two files have to be identical.

## What made big games slow
- **Card infos for replays.** What the inspector says about every card on table was worked out after every answer, each card on its
  own. Now it is only worked out when something happened since the last question, and all cards share one query cache.
- **Questions about modifiers nobody has.** A card info asks for every keyword. `ModifiersLogic.hasNoModifierToCheck` answers when no
  modifier of that type and keyword is in the game, without the cache.
- **The key of the query cache** had the same hash for many different questions.
- **Undo steps.** Each one has a copy of every card of the game, and each copy had 15 empty lists and maps. They share empty ones now
  (`PhysicalCardImpl.forSnapshot`).
- **"Has everybody Life Force left?"** is asked after every step and counted each Reserve Deck. `GameState.hasLifeForce` stops at the
  first card.
- **Naming a card title or type** went through every card of the format when the action was offered, and the first time loaded them all.
  Now the list is made when the question is asked.

## What makes a game long
Not the engine: the time for an answer grows with the cards on table and then stays the same, and each turn has about as many answers
at the end as at the start. A game takes as many turns as it takes to lose the Life Force, so a deck of 500 cards takes far longer to
finish than one of 60.
