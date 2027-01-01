# Passing in advance: when the game asks a player

Bill, 24 December 2026: "autopassing defaults and options to make this a little faster and cleaner for practice. Several effects and defensive shields and interrupts are ALWAYS available to be used, but players probably want to not be pinged during each other player's action most of the time." Tickets #1732 (settings), #1734 (teammates), #1733 (asking everybody at once, later).

## Principle
The rules stay: every action may be answered by everybody. **A setting is a pass given in advance.** The server passes for the player at once, before any question goes out, so nobody waits for it.

## What the engine can tell apart
| Kind of option | Example | Usual meaning |
|---|---|---|
| **Standing**: could be used at this kind of moment all game long | Defensive Shield, an Effect on table with "may", an Interrupt playable in any phase | Rarely wanted right now |
| **An answer to what just happened, about you** | your card is targeted, you are attacked, drained, made to lose Force; a battle you are in | Nearly always wanted |
| **An answer to what just happened, not about you** | Sense against an Interrupt between two other players | Seldom wanted |
| **Required** | "must" choices, paying, losing Force | Always asked, no setting touches it |

## Settings of a player
**Three presets** and what they ask on other players' turns. On the player's own turn everything is asked as today; "Quick" also skips own-turn questions whose only options are Defensive Shields.

| Preset | Asks on other players' turns |
|---|---|
| **Ask every time** | everything (today) |
| **When it concerns me** | answers about you, everything in a battle you are in, marked cards. Standing options and matters between others: passed |
| **Quick** | only being attacked, drained or targeted, your battles, marked cards; one question for a whole phase at most for the rest |

Defaults: more than two players: **When it concerns me**, and a teammate's actions are passed (#1734). Two players: **Ask every time**, as today; the presets can be chosen there too, for practice.

**On top of a preset**
- A card can be marked "Always ask me about this" or "Never ask me about this", from the card itself, at any time.
- "Pass until my next turn", "Pass for this phase": one press, can be taken back at any time.
- **"Ask me next"**: one press; the server asks at the very next chance, whatever the preset. So a player who sees something coming never loses the chance.
- Attacked, drained or targeted always breaks a "pass until".

## Must hold
1. No setting ever passes on a required choice, or on a choice about the player's own cards being lost, captured, stolen or canceled.
2. The player can see what was passed: "Passed for you: 12", which opens a list (what happened, what could have been used) with "Always ask me about this" beside each. Only that player sees it.
3. Others never see that somebody has a setting, or passed by a setting instead of having nothing.
4. The preset is kept with the account and can be changed in the hall and in the game; marks last for the game, with "remember for this card" for later games.
5. A change counts from the next question on. Saved games, going back and replays give the same game again: a pass by a setting is stored as the answer it is. Who had a question on their page and did not answer it gets it again, whatever is set: after "Revert" without going back, after an action that was broken off, and when the game went back to their choice (#1992).
6. Two players with "Ask every time": exactly as before.
7. Bots are not touched.

## How the engine decides
`AskingRule` decides, in one place: every question with optional actions says why it comes (`CardActionSelectionDecision.about(Happening)`), and `DefaultUserFeedback` asks the rule before the question goes out. `AskingSettings` holds the settings of one player and what was passed (`SwccgGameMediator.getPassing(player)`). The server gives the pass as an ordinary answer, so the move log needs no settings to repeat a game.

| What happens | Counts as |
|---|---|
| The player loses Force or is drained; is attacked; a card of theirs is targeted, lost, captured, stolen, canceled, hit, excluded, moved off the table; a card is played on their card or their side; they are the chosen opponent of a card | **Done to you**: always asked, also against "never" and "pass until", which ends |
| Anything else in a battle, attack, duel, lightsaber combat or sabacc game the player is in | **Your fight**: asked, unless every card that could be used is marked "never" |
| The player's own actions and destiny draws; an Interrupt without a target whose text speaks of the opponent or of every player; an Effect that lies on nobody's card; a result the engine cannot place | **About you**: asked, with Quick once a phase |
| An opponent deploys or moves to a place where the player has characters, starships, vehicles or creatures | **Near you**: asked, not with Quick |
| Start and end of a turn or phase, the phases themselves | **Standing** |
| Everything else | **Between others** |

Some options are asked although the table above passes them (`AskHint` on the action):

| Hint | Set by | Asked |
|---|---|---|
| `ONCE_A_ROUND` | `ForceInOpponentsTurnEffect` | Force activated in opponents' turns: at the first chance, then not before the player's next turn; with Quick too |
| `MOMENT` | The conditions "during opponent's ... phase", "end of opponent's turn" and the like (`OpponentsMoment`) | Once in each such turn; with Quick too |
| `EACH_TURN` | The conditions "once per turn" and "during either player's ... phase", for cards on table | A pass would give a use away: at the first chance in other players' turns, teammates too, one question for all such cards usable then; after a pass not before the player's next turn; not with Quick |
| `EACH_TURN_ANEW` | The card: [This Place Can Be A Little Rough](https://wiki.swccg.com/This_Place_Can_Be_A_Little_Rough), [Prophetess](https://wiki.swccg.com/Prophetess) | As `EACH_TURN`, but a pass counts only for that turn, because what the card is good for changes; not with Quick |
| `GAIN` | The card | Whenever offered; not with Quick |
| `EVERYBODY` | The card, on the action that plays it | Answers to it are about everybody |
| none: a new "Cancel ..." option of a card the player had already | `AskingRule` | Once, when it first appears; not with Quick |

- In the player's own turn only Quick passes, and only if Defensive Shields are all there is.
- A teammate's action is passed unless it is done to the player or belongs to their fight. In a teammate's turn the hints that ask once (`EACH_TURN`, `EACH_TURN_ANEW`, `MOMENT`, for example a race destiny) count all the same.
- With two players, a player with any setting that can pass is also passed for at once when they have nothing to choose. So the opponent cannot tell the two apart. They can notice that answers come faster than the page's usual pause.
- While the starting cards are played everything is asked.
- "Pass until" and "ask me next" pressed while a question is open count from the next question.

## Measure
Questions for each player and round, waiting time in a round, and how often a player would have acted on something the preset passed, for each preset: with scripted people, and by replaying the finished games on Play from the ticket.

## What server and page say to each other
Agreed between the page and the hall, 24 December 2026. Only the player of a seat gets any of this, never the others and never who watches; nothing of it is in saved games' events or recordings.

**The page asks** `GET /game/<game id>/passing?participantId=` when it opens and when the player opens "Passed for you". The answer to this and to every change is JSON:

`{"preset":"CONCERNS_ME","until":"NONE","next":false,"kept":true,"cards":[{"card":"1_44","title":"Beggar","value":"ALWAYS","kept":false}],"passedCount":12,"passed":[{"what":"p3 plays Sense","could":[{"card":"1_44","title":"Beggar"}]}]}`

- `passed`: newest first, 50 at most; plain texts. `kept` at the top: the account can store settings; if not, the browser keeps preset and marks and sends them again.
- 401, 403 (not a player of this game), 404 (no such game, or an old server): the page shows nothing about passing.

**The page changes** something with `POST /game/<game id>/passing`:

| `do` | More |
|---|---|
| `preset` | `value` = `EVERY_TIME`, `CONCERNS_ME`, `QUICK`; `keep` = `true`: also with the account, for games of this kind (two players, or more) |
| `card` | `card` = blueprint id, `value` = `ALWAYS`, `NEVER`, `NONE` (takes the mark away); `keep` = `true`: also in later games, otherwise a mark kept before for this card is forgotten |
| `until` | `value` = `TURN`, `PHASE`, `NONE` |
| `next` | `value` = `true`, `false`: "Ask me next" |

**The server tells** the page what changes while it waits, with one event, only when something of it is another:

`<ge type="PS" preset="CONCERNS_ME" until="TURN" next="true" passed="12"/>`

It comes when a setting was changed (also from another window), when a pass in advance is over or was used up, and with the next events after a setting passed. `passed` is the count of the game; the page fetches the list when it is opened.

**In a question** (`CARD_ACTION_CHOICE`): the parameter `standing`, one for each action, `true` or `false`. If all are standing, the page shows "Don't ask me about this again" (`card` with `NEVER`).

- A change counts from the next question on. The question on the screen stays: the page answers it with a pass itself when the player presses "Pass until my next turn" there and may pass.
- "Ask me next" wins over a pass in advance once; the pass in advance goes on afterwards. Being attacked, drained or targeted asks in spite of it; whether it goes on after that is for the server to say in `PS`.
- The old countdown of the page ("Enable auto-pass during ...") only runs with `EVERY_TIME`: with another preset a question that still comes is one to think about, and must not run out by itself.
- `standing` comes with optional questions only (phase actions, optional responses, weapons segments); without it every action counts as `false`. On the player's own turn only Defensive Shields are standing.
- "Never ask" does not hide a card when something is done to the player; those questions still come. Being attacked, drained or targeted ends the pass in advance: the next `PS` says `until="NONE"`.

## On the page
`js/gemp-016/passing.js` keeps what the server says and sends the changes, for both tables; the new table draws it (`askingControl`, `askingPanel`, `askingHint`, `askAbout` in `tableView.js`). On a phone the control is one line above the question; a game for two that asks every time has none there, only the entry under Display. The original table has the preset and the two buttons in its settings.

In the list of what was passed, repeats are one entry: the engine asks once for each Force of a loss, so a loss of 10 is "Just lost 10 Force, 10 times". Which question gets the quiet "Don't ask me about this again" is only up to `standing`, also on the player's own turn.

## With the account and in saves
- **Kept with the account** (`KeptAsking`): two rows of `player_game_settings`, the table of the Play form's saved options (#135), under the form `passing`: `presets` (`{"two":"EVERY_TIME","more":"QUICK"}`) and `cards` (`{"1_44":"ALWAYS"}`, at most 500). No new table; `src/db-scripts/update_add_passing_settings.sql` makes this one where it is missing, as the server itself also does. If the database can't be used, games start with the usual presets, changes count for the game, and the answers say `kept: false`. Closing an account deletes the rows.
- **At the start** `HallServer` gives every person at the table their preset and marks, or the usual preset (`KeptAsking.usual`). Bots get nothing.
- **My Account**, "When games ask you" (`GET` and `POST /playerStats/passing`): both presets and the marked cards, for later games. A guest has no account: the browser keeps their choices.
- **In a saved game** they are in the header (`GameSaveHeader.passing`), as of the last save, not in the snapshot or the move log. After a restart everybody has what they had in the game. The list of what was passed starts anew.
- **Private**: the requests answer for the signed-in player's own seat only, also for administrators; `PS` goes to that player's page and is never recorded.
