# Passing in advance: measured

What players are asked in whole games, before and after the presets of [passing.md](passing.md) (#1732, #1734). Measured with `SeatsQuestionsTests`: Advanced bots in all seats, 14 tournament decks (nearly all with Defensive Shields; from the hall's library), 8 games for two, 6 each of ffa3, ffa4 and 2v2, 3 of ffa8.

**The players keep what they have.** A bot uses an Effect or a search the first time it can and is then not asked again; people mostly keep it, and are asked every time. So the players here play as the bots do, but pass in other players' phases (`PatientPlayer`). With bots that use everything at once there are a little more than half as many questions on others' turns.

## Before the presets: today

Questions for each player still in the game, each round:

| | Two players | ffa3 | ffa4 | 2v2 | ffa8 |
|---|---|---|---|---|---|
| **On others' turns: may use something** | 5.2 | 12.0 | 15.8 | 17.3 | 30.0 |
| of these standing: could be used at any such moment | 5.1 | 11.7 | 15.3 | 17.1 | 29.5 |
| of these an answer about the player | 0.04 | 0.2 | 0.4 | 0.2 | 0.3 |
| of these an answer about others | 0.04 | 0.1 | 0.1 | 0.1 | 0.1 |
| On others' turns: has to choose (lose Force, how much an opponent may activate, look at a pile) | 2.7 | 4.1 | 4.4 | 3.5 | 4.0 |
| On the player's own turn, everything | 14.6 | 16.6 | 18.2 | 16.7 | 15.7 |
| **A round at 3 seconds a question, everybody a person** | 2.3 min | 4.2 min | 6.0 min | 6.4 min | 11.3 min |

- **Nearly every question on others' turns (97 to 99 of 100) is a standing one.** Real answers are rare: less than one a round, even with eight players.
- **Nearly nine in ten of the standing questions repeat one that was already passed in the same turn**: the same cards offered again in the next phase, or after the next action in the same phase.
- **What they offer** (one question can offer several kinds): Effects and Objectives in 61 to 84 %, Interrupts in 32 to 48 %, Defensive Shields in 12 to 22 %, other cards in 16 to 34 %. Shields are hardly ever the only thing offered; searches of the Reserve Deck are what asks most.
- **Eight players:** while seven or eight are still in, a round is 29 minutes at 3 seconds a question, with 46 questions for each player on others' turns.
- **Questions with nothing to choose are not counted.** With more than two players the server passes them at once. In a game for two the page answers them after 0.25 seconds, so that nobody sees who had nothing: about 108 a round, half a minute.

### The 40 cards that ask most often on others' turns
"Questions a round" counts the rounds in which the card could be used, over all modes. "Bots used it" is from games where bots use things at once: in how many of the player's rounds with the card on offer.

| # | Card | Kind | What it offers | Questions a round, when it can be used | Only this card | Bots used it at once |
|---|---|---|---|---|---|---|
| 1 | Crush The Rebellion | Effect | Take card into hand from Reserve Deck | 28 | 45 % | 6 of 41 |
| 2 | Hunt Down And Destroy The Jedi | Objective | Take Rogue Shadow into hand from Reserve Deck | 31 | 21 % | 1 of 31 |
| 3 | We Must Accelerate Our Plans | Interrupt | Take Interrupt into hand from Reserve Deck | 22 | 20 % | 26 of 28 |
| 4 | Emperor Palpatine | Character | Take card into hand from Reserve Deck | 25 | 9 % | 1 of 28 |
| 5 | Wipe Them Out, All Of Them | Effect | Activate 1 Force | 22 | 46 % | 42 of 42 |
| 6 | We Have A Plan | Objective | Activate 1 Force | 36 | 66 % | 24 of 24 |
| 7 | An Unusual Amount Of Fear | Effect | Play a Defensive Shield | 43 | 14 % | 13 of 13 |
| 8 | All Wings Report In & Darklighter Spin | Interrupt | USED: Take card into hand from Reserve Deck | 20 | 15 % | 12 of 13 |
| 9 | Tarkin's Bounty | Effect | Take [V] Astromech Shortage into hand | 26 | 51 % | 2 of 36 |
| 10 | Fear Is My Ally | Effect | Play a Defensive Shield | 48 | 7 % | 5 of 5 |
| 11 | Endor Shield | Effect | Take admiral or general into hand from Reserve Deck | 34 | 1 % | 1 of 3 |
| 12 | Threepio With His Parts Showing | Character | Place card from hand on Used Pile | 15 | 28 % | 37 of 37 |
| 13 | We Wish To Board At Once | Interrupt | Take Radiant VII or Interrupt into hand from Reserve Deck | 22 | 34 % | 9 of 9 |
| 14 | Wesa Gotta Grand Army | Interrupt | USED: Take card into hand from Reserve Deck | 18 | 17 % | 4 of 4 |
| 15 | Let The Wookiee Win | Interrupt | USED: Reveal top 3 cards of Reserve Deck | 20 | 3 % | 10 of 10 |
| 16 | This Place Can Be A Little Rough | Objective | Play an Interrupt from Lost Pile | 18 | 47 % | 13 of 13 |
| 17 | Imperial Command | Interrupt | Take card into hand from Reserve Deck | 20 | 22 % | 7 of 7 |
| 18 | Life Debt | Interrupt | Take Falcon into hand from Reserve Deck | 25 | 1 % | 3 of 3 |
| 19 | Knowledge And Defense | Effect | Play a Defensive Shield | 46 | 13 % | 3 of 3 |
| 20 | Sanity And Compassion | Objective | Take Political Effect into hand from Reserve Deck | 15 | 59 % | 3 of 23 |
| 21 | Janus Greejatus | Character | Place card from hand on bottom of Used Pile | 16 | 0 % | 14 of 14 |
| 22 | Masterful Move | Interrupt | Take card into hand from Reserve Deck | 26 | 9 % | 5 of 8 |
| 23 | Might Of The Republic | Interrupt | Take card into hand from Reserve Deck | 18 | 4 % | 8 of 8 |
| 24 | Colo Claw Fish | Effect | Stack card from hand | 17 | 4 % | 9 of 10 |
| 25 | Anger, Fear, Aggression | Effect | Play a Defensive Shield | 39 | 0 % | 5 of 5 |
| 26 | Wedge Antilles | Character | Take card into hand from Reserve Deck | 17 | 80 % | 0 of 0 |
| 27 | Stop Motion | Interrupt | Take a card into hand | 23 | 0 % | 4 of 4 |
| 28 | Don't Do That Again | Effect | Take Immediate Effect into hand from Reserve Deck | 30 | 0 % | 7 of 7 |
| 29 | You Cannot Hide Forever & Mobilization Points | Effect | Take system or Executor into hand from Reserve Deck | 42 | 27 % | 1 of 1 |
| 30 | Squabbling Delegates | Interrupt | Take card into hand from Reserve Deck | 28 | 37 % | 4 of 4 |
| 31 | Prophetess | Character | Peek at top card of a pile | 25 | 73 % | 6 of 6 |
| 32 | Sonic Bombardment | Interrupt | Take a prison into hand | 33 | 18 % | 3 of 3 |
| 33 | Yotts Orren | Character | Take cards into hand from Reserve Deck | 52 | 100 % | 1 of 1 |
| 34 | Masterful Move & Endor Occupation | Interrupt | Take card into hand from Reserve Deck | 13 | 7 % | 1 of 4 |
| 35 | Path Of Least Resistance | Interrupt | Relocate characters to related site | 19 | 100 % | 3 of 3 |
| 36 | Kashyyyk: Skyhook Platform | Location | Draw two cards from Reserve Deck | 30 | 19 % | 0 of 0 |
| 37 | Escape Pod | Interrupt | Take card into hand from Reserve Deck | 18 | 18 % | 4 of 4 |
| 38 | Scomp Link Access | Interrupt | USED: Take droid into hand from Reserve Deck | 46 | 0 % | 2 of 2 |
| 39 | Boonta Eve Podrace | Epic Event | Draw race destiny | 2 | 25 % | 13 of 14 |
| 40 | You May Start Your Landing | Effect | Take cards into hand from Reserve Deck | 25 | 0 % | 0 of 0 |

## After: the same games with each preset

At every question of the same games the engine's rule (`AskingRule`, mp/engine at 221c49c26) was asked what each preset would do. So all presets are compared on identical games. Optional questions on others' turns, for each player and round:

| | Two players | ffa3 | ffa4 | 2v2 | ffa8 |
|---|---|---|---|---|---|
| **Ask every time** | 5.2 | 12.0 | 15.8 | 17.3 | 30.0 |
| **When it concerns me** | 0.21 | 0.31 | 0.50 | 0.24 | 0.53 |
| **Quick** | 0.21 | 0.31 | 0.50 | 0.24 | 0.53 |
| A round at 3 seconds a question: every time | 2.3 min | 4.2 min | 6.0 min | 6.4 min | 11.3 min |
| A round: when it concerns me, or Quick | 1.8 min | 2.7 min | 3.6 min | 3.5 min | 4.6 min |

The target was at most a quarter of the questions; 1 to 4 % are left. What still takes time on others' turns are 3 to 4 choices a round that nobody can make for the player (mostly which Force to lose). The rest of the round is everybody's own turn, which the presets hardly touch.

### What the presets pass although a player would use it
The judge here: Advanced bots that use at once whatever they think is good (847 rounds of single players in games for two, ffa3, ffa4 and 2v2; none of ffa8). On others' turns they used 1182 options.

| What was used | Used | Passed by "When it concerns me" | What a pass costs |
|---|---|---|---|
| An answer about the player: own cards, own battles, drained, made to lose Force | 109 | **0** | |
| An answer about others | 65 | 56 | The chance; mostly canceling a Force drain on somebody else (Plea To The Court) and Barriers |
| A card on table that works **once per turn**, anybody's turn | 437 | **361** | **The use of that turn is gone** |
| Anything else: a Defensive Shield, a search from the hand and the like | 571 | 571 | Little: it can be done in the player's own turn |

- "Quick" passes 58 instead of 56 answers about others, and otherwise the same.
- A scripted player who tries everything at random (12 games) gives the same picture, but had only one answer about themselves to use, so this proves little.
- A second, separately written check of "about the player" found no passed question that concerned the player's own cards or battles, in any of the games.

### Conclusions
1. **"When it concerns me" is a good default for big tables.** It removes nearly all the asking and passed nothing about the player's own cards.
2. **One gap: cards that work once per turn.** We Have A Plan (activate 1 Force), Threepio With His Parts Showing, This Place Can Be A Little Rough, Janus Greejatus, Boonta Eve Podrace (race destiny), Deep Hatred, Inner Strength. Asking for these once a round, at the first chance, adds 0.3 to 0.6 questions a round. The total then stays at about 1 a round or less. Suggested to the engine, not built when this was measured. Until then: mark such a card "Always ask me about this".
3. **"Quick" is not quicker than "When it concerns me".** On others' turns both ask the same, and in the player's own turn a question with Defensive Shields only hardly ever comes up. Either it leaves out the once-per-turn cards of point 2, or two presets are enough.
4. With a preset, asking everybody at once (#1733) saves little more: hardly anybody is still waited for on others' turns, except when several players have to choose what to lose.

Limits: bots, not people, judge what is worth using; 3 to 8 games a mode; 3 seconds is an assumption; games on Play were not replayed.
