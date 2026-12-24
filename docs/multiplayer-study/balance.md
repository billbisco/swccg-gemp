# Balance of big games, measured with bots

24 December 2026. Part of [multiplayer.md](../multiplayer.md), tickets [#18](https://github.com/swccg-guild/work/issues/18) and [#25](https://github.com/swccg-guild/work/issues/25). A measurement only; no rule was changed.

163 games, 156 of them finished, with the decks of the hall's library dealt at random. Every seat was an Advanced bot that no longer draws itself out of the game. The 7 others were stopped because the bots went round in circles.

## The table
Rounds are medians. "Force lost to" counts every Force lost by anybody, cards from the hand too.

| Mode | Games finished | First player out in round | Game over in round | First one out misses | Force lost to drains / battles / cards | Players who once lost 15 or more in a round | Games in which somebody lost 20 or more in a round |
|---|---|---|---|---|---|---|---|
| 3 players | 24 | 6.5 | 12 | 45 % of the rounds | 34 / 43 / 23 % | 18 % | 21 % |
| 4 players | 20 | 6 | 11.5 | 52 % | 31 / 44 / 25 % | 16 % | 25 % |
| 5 players | 15 | 4 | 11 | 67 % | 28 / 42 / 30 % | 31 % | 40 % |
| 6 players | 12 | 4 | 12 | 65 % | 20 / 51 / 29 % | 33 % | 50 % |
| 7 players | 11 | 4 | 13 | 70 % | 18 / 40 / 42 % | 38 % | 82 % |
| 8 players | 12 | 3 | 15 | 81 % | 19 / 54 / 27 % | 39 % | 92 % |
| 2 against 2 | 24 | 7 | 10.5 | 27 % | 44 / 21 / 35 % | 11 % | 25 % |
| 3 against 3 | 14 | 5 | 11.5 | 63 % | 45 / 19 / 36 % | 17 % | 43 % |
| 2 against 2 against 2 | 13 | 4 | 12 | 67 % | 27 / 32 / 40 % | 29 % | 77 % |
| 4 against 4 | 11 | 4 | 11 | 60 % | 35 / 10 / 55 % | 20 % | 64 % |

For comparison: 28 games for two with the same bots and library decks were over in round 9 (median).

## What it says
1. **Big games are not shorter in rounds.** They take 10 to 15 rounds, a game for two about 9. The games on Test were over in 4 minutes because bots answer at once. A player has about 235 to 320 real choices in a game. At 5 seconds each (my guess) that is 20 to 27 minutes for one person among bots, and about 3 hours for eight people. *Rounds: fairly certain. Minutes: a guess.*
2. **The trouble is the first player out, not the length.** With 3 or 4 players the first one goes in round 6 and misses about half the game. With eight it is round 3, and they watch four fifths of it. *Certain for these bots.*
3. **With many players, one round can ruin somebody.** Life Force at the start is about 45. In 11 of 12 games for eight somebody lost 20 or more Force in one round; with 3 players in 5 of 24. *Certain for these bots.*
4. **In free-for-all most of it comes from battles, not from Force drains.** With six to eight players drains are only about a fifth. A limit on drains alone would change little there. In team games drains cost more than battles. *Fairly certain; bots battle differently from people.*
5. **Some cards count once for each player at the table.** [Visage Of The Emperor](https://wiki.swccg.com/Visage_Of_The_Emperor) (4_135) costs everybody 1 Force at the end of each player's turn: 2 a round in a game for two, 8 in a game for eight. It alone caused about a fifth of all Force lost to cards. *Certain.*
6. **Just under half of a player's Life Force is not lost to anybody.** It is drawn into the hand and played (35 to 49 %), as in a game for two. *Certain for these bots.*
7. **Turn order: maybe a small advantage for sitting late.** In free-for-all the last seat won 25 of 94 games (21 expected), the first seat 19 (21 expected). The first half of the table was first to go out in 61 of 94 games (53 expected). Each of these can be chance. *Not certain.*
8. **Light and Dark are even in free-for-all:** Light 51 wins (49.7 expected), Dark 43 (44.3). In 2, 3 and 4 against 4 the team that begins is always the Dark one here; it won 19 of 49. That can be chance too, and turn order and side cannot be told apart. *Free-for-all: fairly certain. Teams: not certain.*

## Does a table of eight need a limit on what one player can lose in a round?
The numbers speak for trying one from five players on, and for 2 against 2 against 2. With 3 or 4 players and 2 against 2 it is hardly needed.

**Suggestion, for Bill to decide:** a table option, off by default, "at most 15 Force a round from drains and battle damage together". It would have touched about 4 in 10 players at a table of eight and 1 in 6 at a table of four at least once. It should count drains and battle damage together (point 4). What a player pays as a cost, and their own cards, should not count. Whether games get better with it is not measured; that needs the option first.

A second thing to rule on: whether "at the end of each player's turn" on cards such as Visage Of The Emperor should mean once a round in big games.

## How far to trust it
- Bots are not people. They do not make deals or gang up on purpose, but they all drain the player with the least Life Force, which puts weak players out sooner than people might.
- 11 to 24 games for each mode show large differences, not small ones. The numbers for 7 and 8 players and for 4 against 4 can easily move by a round or two.
- 19 of the 163 games went past round 30, among them the 7 that were stopped. Since then the bots' reserve of Life Force ends in a player's 30th turn, so such games end sooner. Without them the medians change by at most 1.5 rounds.
- Random decks differ a lot in strength, and that decides more than the seat.
- Starter decks: only 8 games for four and 2 games of 2 against 2 were played; they ended in round 11.5 as well.
- Before the bots were fixed, 46 of 144 players who went out (32 %) had drawn their own last card. Numbers from earlier games are not comparable.

## To measure again
`SeatsBalanceTests` with `-Dbalance.modes=ffa3,2v2 -Dbalance.games=1-10 -Dbalance.csv=/tmp/balance.csv` writes one line for each player of each game. `-Dbalance.decks=<pattern>` takes a part of the deck library.

[comparison-games.csv](comparison-games.csv) holds the 50 games for two that must stay the same when only big games are changed (`MultiSeatBotBatchTests`, `-Dseats.modes=1v1:BEGINNER:open40:20,1v1:ADVANCED:open40:20,1v1:BEGINNER+ADVANCED:wc96:10`). It was made after the fix for drawing; 22 of the 50 differ from the list before.
