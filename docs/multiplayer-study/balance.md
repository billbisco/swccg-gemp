# Balance of big games, measured with bots

24 December 2026. Part of [multiplayer.md](../multiplayer.md), tickets [#18](https://github.com/swccg-guild/work/issues/18) and [#25](https://github.com/swccg-guild/work/issues/25). A measurement only; no rule was changed.

The first part was measured before Bill's second round of rulings ([multiplayer-special-cards.md](../multiplayer-special-cards.md)). The part [Measured again](#measured-again-after-bills-second-round-of-rulings) shows what they changed, and is the one to go by for cards and for a limit.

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
5. **Some cards count once for each player at the table.** [Visage Of The Emperor](https://wiki.swccg.com/Visage_Of_The_Emperor) (4_135) costs everybody 1 Force at the end of each player's turn: 2 a round in a game for two, 8 in a game for eight. It alone caused about a fifth of all Force lost to cards. *Certain. Bill has ruled on it since.*
6. **Just under half of a player's Life Force is not lost to anybody.** It is drawn into the hand and played (35 to 49 %), as in a game for two. *Certain for these bots.*
7. **Turn order: maybe a small advantage for sitting late.** In free-for-all the last seat won 25 of 94 games (21 expected), the first seat 19 (21 expected). The first half of the table was first to go out in 61 of 94 games (53 expected). Each of these can be chance. *Not certain.*
8. **Light and Dark are even in free-for-all:** Light 51 wins (49.7 expected), Dark 43 (44.3). In 2, 3 and 4 against 4 the team that begins is always the Dark one here; it won 19 of 49. That can be chance too, and turn order and side cannot be told apart. *Free-for-all: fairly certain. Teams: not certain.*

## Does a table of eight need a limit on what one player can lose in a round?
Measured again after Bill's second round of rulings: see [below](#measured-again-after-bills-second-round-of-rulings). Short answer: no. The suggestion that stood here, at most 15 Force a round, is withdrawn.

## How far to trust it
- Bots are not people. They do not make deals or gang up on purpose, but they all drain the player with the least Life Force, which puts weak players out sooner than people might.
- 11 to 24 games for each mode show large differences, not small ones. The numbers for 7 and 8 players and for 4 against 4 can easily move by a round or two.
- 19 of the 163 games went past round 30, among them the 7 that were stopped. Since then the bots' reserve of Life Force ends in a player's 30th turn, so such games end sooner. Without them the medians change by at most 1.5 rounds.
- Random decks differ a lot in strength, and that decides more than the seat.
- Starter decks: only 8 games for four and 2 games of 2 against 2 were played; they ended in round 11.5 as well.
- Before the bots were fixed, 46 of 144 players who went out (32 %) had drawn their own last card. Numbers from earlier games are not comparable.

## Measured again after Bill's second round of rulings
The same decks, deals and bots, now with Visage Of The Emperor, Order To Engage, Legendary Starfighter and the others as Bill ruled. "Before" and "after" here are the same deals.

| Mode | Deals | First player out in round | Game over in round | Share of the lost Force that cards cost | Players who once lost 15 or more in a round | Games in which somebody lost 20 or more in a round |
|---|---|---|---|---|---|---|
| 3 players | 8 | 8 → 7.5 | 11.5 → 11 | 32 → 31 % | 8 → 12 % | 1 → 1 |
| 5 players | 4 | 6 → 6 | 12 → 12 | 40 → 25 % | 30 → 20 % | 0 → 1 |
| 8 players | 12 | 3 → 4 | 15 → 15.5 | 27 → 18 % | 39 → 41 % | 11 → 10 |
| 2 against 2 | 8 | 8.5 → 9 | 12 → 14 | 36 → 27 % | 3 → 6 % | 0 → 0 |
| 2 against 2 against 2 | 4 | 4 → 4 | 14 → 15.5 | 51 → 19 % | 33 → 33 % | 2 → 2 |
| 4 against 4 | 4 | 3.5 → 5.5 | 12.5 → 18 | 67 → 29 % | 34 → 12 % | 2 → 3 |

All 38 games for eight after the rulings (37 finished): first player out in round 4, game over in round 15, 41 % of the players once lost 15 or more in a round, and in 30 of 37 games somebody lost 20 or more.

### What the rulings changed
- **The cards are repaired.** Visage Of The Emperor alone was 41 % of all Force lost in 2 against 2 against 2 and 49 % in 4 against 4; now it is 9 % and 14 %. At a table of eight it went from 10 % to 3 %. In 4 against 4 the first player goes out later and the game lasts longer. *The direction is certain, the exact numbers are not: 4 deals for each of these modes.*
- **The big rounds at a table of eight are still there.** They hardly came from those cards.

### What a big round is made of (8 players, 37 games)
| | Rounds in which a player lost 15 or more | 20 or more |
|---|---|---|
| How many | 145, about 4 a game | 67, about 2 a game |
| Battle damage | 85 % | 87 % |
| Cards | 11 % | 11 % |
| Force drains | 3 % | 2 % |
| One battle alone was that much | 71 of 145 | 24 of 67 |
| Drained by two or more opponents in that round | 16 of 145 | 4 of 67 |

Before the rulings it was the same: 86 % battle damage, 1 % drains, 13 % cards (15 or more). Attrition costs cards on the table, not Force, and is not in these numbers.

**A single battle is not worse than in a game for two.** The loser of a battle with damage loses 4 Force (median) at a table of eight and 8 in a game for two; the worst were 32 and 34. **But there are more of them:** a player loses 3 such battles in ten rounds, against 0.9 in a game for two. In 86 of the 145 big rounds the damage came from two or more battles.

**The first player out** at a table of eight lost 40 Force: 79 % to battles, 14 % to cards, 7 % to drains. That was in 4.4 lost battles; the others began 3.2 of them, the rest the player began.

### What each remedy would have spared the first player out
Of the 40 Force they lost, worked out from the same games. What the players would have done differently is not in it.

| Remedy | Spares | Comment |
|---|---|---|
| At most 15 a round from drains and battle damage together | 5.8 | Touches 31 % of all players. At about 10 Force a round it is worth roughly half a round |
| The same, at most 10 | 11.4 | Worth about a round, but touches 45 % of all players and takes the point out of a big battle |
| A limit on Force drains, also from several opponents | almost 0 | Nobody lost more than 10 to drains in a round |
| Battle damage of one battle at most 15 | not worked out for the first player; 3 % of all Force lost | Single battles are not the trouble |
| Nobody is attacked more than once a round | 6.6 | As much as the limit of 15, and it goes at the cause |

### Judgement
1. **No limit on losses is needed.** The cards that cost too much are repaired. What is left is battle damage, which is the game itself, and 15 a round would keep the first player in for about half a round more. *Fairly certain for these bots.*
2. **If games with people show the same, the better remedy is a table option "attacked at most once a round",** off by default: a player who was chosen as defender may refuse further battles until their next turn. It answers what is really different at a big table, several opponents battling the same player in one round. *A suggestion, not measured in play.*
3. **What hurts more is waiting.** The first one out sits through about three quarters of a game for eight. No limit changes that. Ideas for Bill: a table option that ends the game when half the players are out, or play for places. *Ideas only.*
4. **Bots make it look worse than it is.** They battle whenever the odds look good, and the first player out lost 7 of the 40 Force in battles they began themselves. People may hold back, or gang up. I would look at 10 to 20 games with people on Play before building anything.

## To measure again
`SeatsBalanceTests` with `-Dbalance.modes=ffa3,2v2 -Dbalance.games=1-10 -Dbalance.csv=/tmp/balance.csv` writes one line for each player of each game, and `/tmp/balance.csv.losses` one line for each Force lost: round, player, cause, by whom. `-Dbalance.decks=<pattern>` takes a part of the deck library.

[comparison-games.csv](comparison-games.csv) holds the 50 games for two that must stay the same when only big games are changed (`MultiSeatBotBatchTests`, `-Dseats.modes=1v1:BEGINNER:open40:20,1v1:ADVANCED:open40:20,1v1:BEGINNER+ADVANCED:wc96:10`). It was made after the fix for drawing; 22 of the 50 differ from the list before.
