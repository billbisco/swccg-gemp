# Bots in games with more than two seats

Ticket: [#25](https://github.com/swccg-guild/work/issues/25). The whole design is in [multiplayer.md](multiplayer.md).
A game for two plays exactly as before: none of the choosing code below runs in it.

## How it works
| Part | What it does |
|---|---|
| `game/BotIds` (logic) | Names bots (`~OzzelBot`, `~OzzelBot 2`) and says which bot and skill a name belongs to. Ask it; never compare names |
| `SwccgGameMediator` | Asks the bots in turn. Two seats: right away, inside the answer or start that led to it. More seats: on `BotThreads`, for at most 15 ms at a time, with the game's lock free in between; it also passes for people who have nothing to choose |
| `ai/seats/BotThreads` | Threads all big games share, at lower priority. `-Dgemp.botThreads=N`, default one less than the cores, at most 2 |
| `ai/seats/BotLoopGuard` | Counts bot answers in one phase. Over 500 (plus 250 for each seat above two): the bots pass. Twice that: the bot that is asked loses by "Decision timeout". A person's answer or a new phase starts the count again |
| `ai/seats/SafeAnswers` | What a bot answers when its own answer is refused or its code fails: pass, else the first choice that is accepted |
| `ai/seats/MultiSeatAi` | Wraps any bot in a game with more than two seats. The mediator does this itself; the hall registers plain bots |
| `ai/seats/OpponentPicker`, `WeakestFirst` | The rules for choosing an opponent, behind one small interface |

### Rules for several opponents
- **Battle**: the weakest opponent there that we can beat (our power plus 3 is at least theirs). A battle nobody there would let us win is not offered to the bot. Between several battles, the surest.
- **Force drain, and a card's "opponent"**: the opponent with the least Life Force.
- **Equal**: the one chosen least often so far, then the next in turn order.
- **Where to deploy or move**: every opponent there counts, not only the one faced now. A place is left out when the strongest has more than our power there plus the card's plus 3, or all together have more than twice that plus 3, as long as another place is left.
- **Whom to battle, join or stay out**: see "What bots do" in [multiplayer-battles.md](multiplayer-battles.md).
- **Attrition and battle damage of the side**: in a team the bot passes only when it costs a teammate after it less: power plus ability of the cheapest card in the battle for each point of forfeit, or a Force (dearer the less Life Force is left). Equal: pays itself. In a free-for-all it always passes when it may: the helper is a rival again after the battle, and whoever paid most is asked first, so the cost evens out.
- **Battle destiny for the side**: draws, unless a bot asked later has a higher average destiny in its Reserve Deck.
- **Teammates**: never chosen as an opponent; their cards are taken out of a choice of targets when enough other cards are left. When being chosen is good for the player (retrieve, draw), it is the bot itself, then a teammate.

`MultiSeatAi` knows an opponent question by its choices: a multiple-choice decision whose choices all start with a player's name. The words "drain" and "battle", "attack" or "duel" in its text say what it is about; otherwise the bot's last action does.

## Audit: what assumed one opponent, one bot, or a fixed name
Paths are under `src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/`.

| Where | Assumes | What was done, or what to do |
|---|---|---|
| `game/SwccgGameMediator` `maybeLetAiPlay` | At most 50 bot answers in a row, each inside the one before; then the game stood still for good. A refused answer also stopped it for good | Done: a loop, the guard, safe answers |
| `game/SwccgGameMediator` `isBotGame` | With one bot there is no clock, no timeout and no automatic cancel | Done on the hall's branch (`isUntimed`): without a clock only while there is no more than one person |
| `game/SwccgGameMediator` `cancel`, `extendGameTimer`, `disableActionTimer` | One person's request cancels a game with a bot; a bot never agrees to a longer timer | Done on the hall's branch: bots always agree, so every person has to |
| `hall/HallServer` `getAiPlayerIdForSkill` | One id for each skill | Done: `BotIds` |
| `hall/HallServer` `createGame`, `putResumedGameInPlay`; `hall/PlayNowSaves` | One bot | Fine: these make only games for two. Big tables have their own way in |
| `logic Player.isDefaultHallBot` | Three exact names | Done: numbered bots count too |
| `bot/BotStatsGameResultListener:77`, `:128`, `:204` | "The human" is the first player who is not the bot; sides are Dark and Light; damage is the one bot's | Not attached to big games. Keep it so: no bot records, leaderboard or achievements there |
| `bot/BotStatsGameStateListener:86`, `:177` | The battle winner is "dark" or "light" | Same |
| `bot/AchievementChecker:167` | A card is the human's or the bot's | Same |
| `ai/models/rando/RandoCalAi:1190` | Another opponent means another game: it forgot everything and sent its welcome again | Done: a new game only when the old opponent is not in it |
| `ai/models/rando/RandoCalAi:1448`, `:1523`, `:1626` | Battle talk, the closing message and the board view compare with one opponent | Works with the opponent faced now. Several Rando bots each send their own messages: see below |
| `ai/models/AdvancedAi:211` | Life Force and units of one opponent | Works with the opponent faced now. Better later: the strongest opponent |
| `ai/models/rando/evaluators/*`: `BattleEvaluator:111,148,259`, `MoveEvaluator:234,378,462`, `DeployEvaluator:351`, `ActionTextEvaluator:671,892`, `CardSelectionEvaluator:475,573,1235`, `DecisionContext:119` | One opponent's power decides about a battle, a move or a deployment | Works with the opponent faced now. Where a card goes, `MultiSeatAi` looks at every opponent first |
| `ai/models/rando/strategy/DeployPhasePlanner:100` | Same | Same |
| `ai/models/rando/strategy/ShieldStrategy` | One opponent's deck type decides the Defensive Shields | Same |
| `ai/common/AiBoardAnalyzer:309` | Their Force icons are those of the other side | Wrong when an opponent plays our side; only a score, never a crash |
| `ai/models/LinearActionFeatures:576`, `:663`; `ai/features/InformationSetEncoder:97-99` | Two players, one Dark and one Light. `LinearPolicyAi` is trained on that | Not offered in the hall. Do not seat LINEAR in a big game |
| `ai/sabacc/SabaccAi:271` | Two hands | Sabacc is for two. Not touched |
| `ai/models/HeuristicAiBase` `pickCardSelection` | Takes the first card offered, whoever owns it | Done by `MultiSeatAi`: teammates' cards are left out |
| `ai/AiRegistry` | Nothing: it always held one controller for each player of a game | Fine |
| `guest/PlayNowBot` | One bot of each kind, plain name | Fine: Play now is for two |

## Playing whole games to test
`MultiSeatBotBatchTests` plays games with a bot in every seat and writes one line per game: winner, turns, decisions, milliseconds, processor time, the slowest single decision and what it was, the most decisions in one phase, memory, refused answers, Life Force at the end, the exception with the first line of our code, and a fingerprint of all decisions. From `src/`:

```
mvn -pl gemp-swccg-server -am test -Dtest=MultiSeatBotBatchTests -Dsurefire.failIfNoSpecifiedTests=false \
    -Dseats.modes='1v1,ffa3,ffa4,2v2,ffa6,ffa8' -Dseats.games=5 -Dseats.csv=/tmp/seats.csv
```

| Setting | Default | Meaning |
|---|---|---|
| `seats.modes` | `1v1` | List of `mode[:skills[:decks[:games]]]`, for example `2v2:ADVANCED,ffa4:BEGINNER+RANDO:wc96:10` |
| `seats.games`, `seats.seed` | 1, 1 | Games for each mode, and the first seed. The next game takes the next seed |
| `seats.skills` | `BEGINNER` | `BEGINNER`, `ADVANCED`, `RANDO`; one for each seat with `+` in between, repeated |
| `seats.decks` | `open40` | `open40` (40-card beginner decks) or `wc96` (60-card 1996 decks). Dark and Light alternate |
| `seats.maxDecisions`, `seats.maxMillis` | 60000, 300000 | Stop a game after this |
| `seats.memory` | false | Measure the memory the game holds at its end (slow) |
| `seats.fail` | true | Whether a game that does not finish fails the test |

A mode the engine can't start is skipped, and the output says so. The same seed plays the same game with BEGINNER and ADVANCED; RANDO rolls its own dice. Two runs with equal fingerprints made the same decisions: that is how to check that a change leaves games for two alone.

## Where the time of a round goes
The server writes one line to the log when a game with more than two seats is taken off it ("Pace of game ..."): how long it took, how many answers bots and people gave, how long bots waited, thought and kept the engine busy, and how long people took. `SeatsPaceTests` measures it with two people and bots.

Bots have no delay built in; they answer in well under a millisecond and take turns without waiting. The time went to **questions without a choice**: "Optional responses" to a person who has none, one after the other, for every effect of every player. The page passes them by itself after a quarter of a second, plus the way to the server and back. In a game for eight that was 9 out of 10 questions a person got, more than 300 a round for each of the two. The server now passes for them, and the page never hears of the question.

| Two people and bots, 40-card decks; a person answers in 1 s, the page passes in 0.4 s | Before | After |
|---|---|---|
| ffa4: setup and first round, measured in real time | 209 s | 63 s |
| ffa8: setup and first round, measured in real time | 473 s | 83 s |
| ffa4: average of three rounds, played ten times as fast and scaled up | about 225 s | about 85 s |
| ffa8: average of three rounds, played ten times as fast and scaled up | about 385 s | about 105 s |

- The numbers of the status bar (`GameStats`, for every seat) took more than half of the engine's time. While bots answer in a row nobody can look at the game, so they are now worked out once at the end of the run, before the lock is given back (`SwccgGame.holdGameStats`). `HeldGameStatsTests` plays the same games both ways and compares the numbers at every question to a player: they are equal. Three rounds of ffa8 with people ten times as fast went from 54 to 37 s; nearly all of the rest is people.
- A pause now tells the others that a player had something to choose. With two seats nothing changed: the page still hides that by waiting.
- `stopAtEveryPhase()` switches the passing off for the look checks.
- A bot no longer uses a card's search again in the same game when it found nothing. **This also changes what bots do in games for two**: 39 of 50 test games went differently. Without this one rule all 50 were the same as before.

## What a game costs
Three games for 8 at once on a real hall with people, pages, saves and replays are measured in [multiplayer.md](multiplayer.md), "Opening big games on Play". Below: one game after the other, memory at its end only, when most players are out.

With at most 20 kept states for a revert (24 December 2026), one core of the test machine, only bots, 60-card decks unless it says otherwise. 99 whole games, all played to the end without an exception or a refused answer. Memory was measured in 41 games of the same kinds, not in every one of these.

| Game | Games | Decisions | Processor time for a round | Memory at the end |
|---|---|---|---|---|
| ffa3 | 25 | 1,700 to 4,900 | 0.3 s, at most 0.8 | 8 to 9 MB |
| 2v2 | 26 | 4,100 to 10,300 | 0.5 s, at most 0.8 | 9 to 10 MB |
| ffa4 | 21 | 4,400 to 11,800 | 0.4 s, at most 0.8 | 10 to 11 MB |
| ffa6 | 11 | 10,600 to 19,000 | 2 s, one game 27 | 10 to 15 MB |
| ffa8, 40 cards | 6 | 10,400 to 18,100 | 2.8 s, at most 3.5 | 12 to 13 MB |
| ffa8 | 10 | 20,300 to 31,600 | 4.1 s, at most 6.2 | 16 to 18 MB |

- `multiplayer.maxSeats` is 24: three games for eight or six for four, about 55 to 65 MB. A finished game counts until it is removed (5 minutes). Up to 64 would fit in memory; look at the "Pace of game" lines of the real server before going higher.
- A game with nobody but bots left never waits for anyone. Only one is played at a time, the others wait and say so (`BotThreads.mayPlayAlone`).
- One ffa6 game (seed 101) took 242 s of processor time. Kiffex doubles the Tonnika Sisters while its player occupies it; that asks for abilities, which ask what is doubled, which asked every other player's Kiffex text again. The filter "is this a Tonnika Sister" is now asked first (`ModifiersLogic`, IS_DOUBLED): 34 s for the same game, and 50 games for two are decided as before.
- Looking at every opponent, 20 games before and after: all finished, no exception, no refused answer; games are somewhat longer (ffa6 from 9.5 to 15.8 turns on average, ffa4 the same). In 60 games of four YodaBots, half with and half without it, the half with it won 37 of the 58 that ended.
- YodaBots now and then get into an endgame nobody wins (1 to 2 of 30 games for four, before this change too). Where no person is left, the weakest bot gives up after 80 rounds (`-Dgemp.botsOnlyRounds`).
