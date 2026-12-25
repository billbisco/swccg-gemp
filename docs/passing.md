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
5. A change counts from the next question on. Saved games, going back and replays give the same game again: a pass by a setting is stored as the answer it is.
6. Two players with "Ask every time": exactly as before.
7. Bots are not touched.

## Measure
Questions for each player and round, waiting time in a round, and how often a player would have acted on something the preset passed, for each preset: with scripted people, and by replaying the finished games on Play from the ticket.

## What server and page say to each other
Proposed by the page, 24 December 2026; the page is built against it. Only this player gets these events, never the others and never who watches; they are not in saved games or recordings.

**The state**, once when the page connects and after every change. A page that never got it shows nothing about passing (old server, watchers, replays).

`<ge type="PS" preset="concerns" until="turn" askNext="true" passed="12"><mark blueprintId="1_82" title="Gift Of The Mentor" ask="never" remember="true"/></ge>`

| Attribute | Meaning |
|---|---|
| `preset` | `every`, `concerns` or `quick` |
| `until` | `turn` ("until my next turn"), `phase` ("this phase"), or missing: no pass in advance. The server takes it away when it is over |
| `askNext` | `true` until the next question has come; missing: off |
| `passed` | How often it passed for this player in this game |
| `<mark>` | A marked card, by blueprint, for all copies of it: `ask` = `always` or `never`; `remember="true"`: also in later games |

**What was passed**, one event for each pass that a setting made (not where there was nothing to choose). When the page connects: the last 50 at most, before `PS`.

`<ge type="PP" index="12" text="p3 plays Sense"><option blueprintId="1_82" title="Gift Of The Mentor" text="Add two battle destiny"/></ge>`

**In a question** (`CARD_ACTION_CHOICE`): the parameter `standing`, one for each action, `true` or `false`. If all are standing, the page shows "Don't ask me about this again".

**From the page**: `POST /game/<game id>/passing` with `participantId` and any of these; the answer is empty, the new `PS` comes with the next events.

| Parameter | Values |
|---|---|
| `preset` | `every`, `concerns`, `quick` |
| `until` | `turn`, `phase`, `none` |
| `askNext` | `true`, `false` |
| `blueprintId` with `ask` | `always`, `never`, `none` (takes the mark away) |
| `blueprintId` with `remember` | `true`, `false` |

- It counts from the next question on. The question on the screen stays: the page answers it with a pass itself when the player presses "Pass until my next turn" there and may pass.
- `askNext` wins over `until` once; `until` goes on afterwards. Being attacked, drained or targeted asks in spite of `until`; whether `until` goes on after that is for the server to say in `PS`.
- The old countdown of the page ("Enable auto-pass during ...") only runs with `every`: with another preset, a question that still comes is one to think about, and must not run out by itself.
