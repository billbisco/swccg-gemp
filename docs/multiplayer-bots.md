# Bots in games with more than two seats

Ticket: [#25](https://github.com/swccg-guild/work/issues/25). The whole design is in [multiplayer.md](multiplayer.md).
A game for two plays exactly as before: none of the choosing code below runs in it.

## How it works
| Part | What it does |
|---|---|
| `game/BotIds` (logic) | Names bots (`~OzzelBot`, `~OzzelBot 2`) and says which bot and skill a name belongs to. Ask it; never compare names |
| `SwccgGameMediator` | Asks the bots in turn. Two seats: right away, inside the answer or start that led to it. More seats: one answer at a time on `BotThreads`, with the game's lock free in between |
| `ai/seats/BotThreads` | Threads all big games share, at lower priority. `-Dgemp.botThreads=N`, default one less than the cores, at most 2 |
| `ai/seats/BotLoopGuard` | Counts bot answers in one phase. Over 500 (plus 250 for each seat above two): the bots pass. Twice that: the bot that is asked loses by "Decision timeout". A person's answer or a new phase starts the count again |
| `ai/seats/SafeAnswers` | What a bot answers when its own answer is refused or its code fails: pass, else the first choice that is accepted |
| `ai/seats/MultiSeatAi` | Wraps any bot in a game with more than two seats. The mediator does this itself; the hall registers plain bots |
| `ai/seats/OpponentPicker`, `WeakestFirst` | The rules for choosing an opponent, behind one small interface |

### Rules for several opponents
- **Battle**: the weakest opponent there that we can beat (our power plus 3 is at least theirs). A battle nobody there would let us win is not offered to the bot. Between several battles, the surest.
- **Force drain, and a card's "opponent"**: the opponent with the least Life Force.
- **Equal**: the one chosen least often so far, then the next in turn order.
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
| `ai/models/rando/evaluators/*`: `BattleEvaluator:111,148,259`, `MoveEvaluator:234,378,462`, `DeployEvaluator:351`, `ActionTextEvaluator:671,892`, `CardSelectionEvaluator:475,573,1235`, `DecisionContext:119` | One opponent's power decides about a battle, a move or a deployment | Works with the opponent faced now. A place held by another opponent looks empty to the bot, so it walks into it now and then. Better later: the sum or the strongest of all opponents |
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
