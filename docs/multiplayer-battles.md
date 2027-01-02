# Battles with more than two players

Tickets: ticket 18, ticket 25. Part of [multiplayer.md](multiplayer.md). Games for two players must stay exactly as they are.

## Decided by Bill (24 December 2026, 06:30)
**Force drains**
- One location, one player drained: at most once a round, counted for the whole draining team. A partner may drain the other opponent there. A game option turns this limit off.
- Control as always: an opponent with presence there, or an Undercover spy of any opponent, stops the drain.

**Who is in a battle**
- Free-for-all: the attacker chooses one, some or all opponents who could be battled there. Every other player with cards there that could be in a battle then chooses: stay out, join the attacker's side, or join the defenders' side. The answer is final for that battle.
- Three teams (2v2v2): the attacker chooses one or both other teams; a chosen team is in as a whole. The players of the other team with cards there are asked one by one, and one may join while the partner stays out.
- Teams: the attacker's partners are not in it. Every player of the defending team with cards there is in it. (A game option or new cards may let partners join later.)

**Taking turns in the weapons segment**
- The attacker's side begins. The order inside a side is random.
- A side's go: its players are asked one after another. Each may do at most one action in the go. Whoever passed is asked again when somebody of the side acts after that pass. Whoever acted is not asked again in this go.
- The go ends when everybody of the side has acted, or passed since the side's last action.
- The segment ends when both sides, one after the other, had a go without any action.
- The same for more attackers and for more than two defenders.

Examples (A attacks; D1, D2 defend): `D1 pass, D2 pass` → A. `D1 pass, D2 acts` → D1 again; `D1 acts` → A. `D1 pass, D2 acts, D1 pass` → A. `D1 acts, D2 pass` → A.

**Attrition and battle damage** (Bill, 24 December 2026, 07:14; this replaces the even split)
- One total of attrition and one of battle damage for the side. Whatever anybody of the side forfeits or loses for it counts for the whole side.
- The sides alternate as in a game for two; the attacker's side has the first choice as today.
- Within the side the players are asked in the side's order. A player may pass to the next one. The last one who is able to must do it. After one card is forfeited (or Force lost to battle damage) the other side is next.
- Nobody may pass when no teammate after them can satisfy anything: no card left that may be forfeited (all forfeited, Captive Fury and every other card that prevents forfeiting), and for battle damage no Force to lose either.
- Who has the first choice each time a side is asked (a table option, `SidePayments.Order`). The first time it is always the drawn order.
  - `FIXED`: the drawn order for the whole battle.
  - `LAST_PAYER_FIRST`: whoever paid last. They can pass, so the others pay in turn.
  - `MOST_PAID_FIRST`, the default (Bill, 08:06): whoever paid most in this battle, forfeit value and Force lost together; of equals who paid last. Whoever paid least has to pay in the end.

**Battle destiny** (Bill, 07:14; this replaces "the player with the most ability")
- The side adds up its ability to see whether it may draw for ability.
- The question "Do you want to draw 1 battle destiny?" goes to the first player of the side's order. Yes: that player draws from their own deck, for the side. No: the next player is asked the same.
- Cards that add battle destiny add it for the player who has the card: that player draws those, in addition, from their own deck. All draws count for the side's total.
- As in a game for two, the attacker's side draws all of its battle destiny first, and a player draws all of theirs or none.
- "Draws X battle destiny if unable to otherwise" (The Mandalorian & Grogu): the larger number, as with two players. If the side would draw fewer than X without it (for ability and added), the player of the card is asked to draw X in place of all of that; otherwise the card adds nothing.
- No limit on the number of draws for a side (keep the constant, set to "none").

**Cards that name characters, not owners** (Bill, 07:14; for ALL games, also same side against same side with two players)
- "If Luke and Leia are in a battle together" (Skywalkers) needs no owner and no side: one may be a teammate's and one an opponent's. Only words such as "your" or "opponent's" restrict it.
- Exception (#1908): with more than two players Jedi Presence and Dark Jedi Presence double only their player's own characters; with the table option `presenceAllies` also those of allies in the battle; never the other side's.

**Order and joining** (Bill, 07:14)
- The order inside a side is drawn once when the battle starts and kept.
  - Teams: people always come before their bot teammates.
  - Free-for-all (Bill, 07:47): the attacker and the chosen defenders come before those who joined, also a bot before a person who joined it. Within each of the two groups people come before bots.
- Players who were not chosen decide in turn order, openly, and it is final. Joining costs nothing; only the first attacker pays. A card that joined has used its battle for the turn.
- Allies may target each other's cards exactly where the ordinary rules let a player target their own cards. What the rulebooks say ([study with links](multiplayer-study/battle-rules-for-allies.md)): **weapons only at an opponent's cards**, so allies cannot shoot each other; a card that names no owner (Force Lightning, Overload) can be used on an ally's card; "all cards" hits allies too; a Dark ally can never be captured. An ally's card does not count as "your" card (default, Bill to confirm).

## Defaults until Bill decides
| Question | Default |
|---|---|
| "Takes the first weapons segment action" | That player's side begins, and they are asked first in it for the whole segment |
| "Takes the first two weapons segment actions" | They are asked twice before anybody else; then the segment goes on with their side's go, them included. A pass there does not count towards the end of the segment, because partners and the other side had no say yet |
| Who may respond first to something done in a battle | The other side, in its order; then the acting player's own side, beginning after that player; the acting player last; then others at the table. Where a card gives its own player the first response, that player's side comes first |
| Total power | The sum of everybody on the side |
| Weapons and other targeting | "Opponent's" card is a card of anybody on the other side. Cards of your own side are not "opponent's" during the battle, also in free-for-all |
| A card says "opponent" and means a value of the battle (power, destiny, attrition, damage) | The other side |
| A card says "opponent" and means a person (loses Force, hand, Reserve Deck) | The player chooses one player of the other side |
| Added draws less than none ("opponent draws one battle destiny less") | Taken from what the side draws, once for the side |
| Added destiny | Asked for apart: first the one draw for ability goes around the side, then each player is asked for all or none of what their own cards add. A player alone on their side gets one question for everything |
| A card of a player outside the battle speaks of the attacker, the defender or "opponent" of one of them | Those who fight. Its own player's "opponent" is who they choose, as outside a battle |
| Attrition that one teammate may ignore and another may not | Only who cannot ignore it is asked |
| "You take no battle damage", half damage, "no more than X" | There is one total, so what protects one player of the side protects the side |
| Winning and losing | Everybody on the side. "If you win a battle" works for each; Force retrieved for winning: each by their own card |
| Somebody leaves the battle (moved away, excluded, all lost) or the game | The battle goes on while both sides have somebody. What is due stays due for the others of the side |
| Players who stay out | Their cards there are left out as today and cannot be targeted |
| Duels, lightsaber combat, Epic Duels | Two players, as today |

## Where it lives
- `BattleSides` (logic, `game/seats`): attackers and defenders in their order, who joined how, `sideOf(player)`, `alliesOf(player)`, `enemiesOf(player)`, `areEnemies(a, b)`; part of `BattleState` and its snapshots; null for two players.
- `SideTurns` (logic, `game/seats`): the order of asking above, without any game objects, tested by itself: `next()`, `acted()`, `passed()`, `isFinished()`, "same player again", "first two actions".
- `SidePayments` (logic, `game/seats`): who pays attrition and battle damage next, also without game objects: `next(debt)`, `mayPass(debt)`, `getPassTo(debt)`, `paid(amount)`, `passed()`. `debt.of(player)` says for each player `NOTHING` (nothing due, or nothing to pay it with), `MAY` (only attrition that may be ignored) or `MUST`. `Order` is the third argument of its constructor.
- People before bots: `BattleSides.drawOrder` goes by the name (`Player.isBot`: bots' names start with `~`, which no person can register). Its second parameter puts those who joined last; on in free-for-all.
- `BattleState` keeps its Dark and Light values for two players. In a bigger game the values belong to the side; what a player asks about (`getTotalPower(game, player)` and so on) answers for the player's side, damage and attrition too.
- `BattleSideQuery` (logic, `modifiers/querying`): the lasting effects that count for a side, each once: copies made for several opponents, and two cards of one title from allies, are one effect. In a free-for-all a player's effect on "opponent" does not hit an ally of the battle.
- `action.setAboutSideOfBattle()` marks a card action that changes a value of the battle (74 of them, found by a script): with several enemies nobody is asked which one is meant. A player outside the battle still says which side.
- `BattleThisTurnRecord` keeps everybody of the winning and the losing side.
- `BattleStart` (logic, `game/seats`): the two questions at the start. A battle that a card starts by itself (Local Trouble, Besieged) is between the owners of the cards that take part; nobody is asked to join.
- `BattleState.getCardsParticipating(player)` are the player's own cards, `getCardsParticipatingOnSide(player)` those of the side. `Filters.opponents` leaves out an ally's card that is in the battle; `GameState.areOpponents` does not know about battles.
- Questions the page and the bots get: "Battle at X: whom?" (one or more opponents), "Y attacks Z at X: join?" (stay out, help Y, help Z). Forfeiting and battle destiny with several players on the side carry the parameters `choose` (`pay` or `destiny`) and `passTo` (the teammates after this player who can do it, with commas; empty when nobody): choosing no card passes, "No" passes.

## What bots do
- **Whom to battle**: everybody they have one and a half times the power of, the most players at once; else the choice with the best odds, if their power plus 3 is at least the enemy's; else nobody, and they do not look at that location again in the turn. A team counts as a whole.
- **Join**: the side that wins with them (their power added, 3 ahead), when the strongest rival by Life Force is on the other side. They stay out with less than a third of the stronger side's power, or with 6 Life Force or less.
- The rules are in `WeakestFirst` (`chooseBattle`, `chooseSide`); `MultiSeatAi` reads the questions by their parameters `choose`, `players`, `side`, `attackers`, `defenders`, `locationIndex`, not by their text.
