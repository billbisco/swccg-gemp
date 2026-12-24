# Battles with more than two players

Tickets: [#18](https://github.com/swccg-guild/work/issues/18), [#25](https://github.com/swccg-guild/work/issues/25). Part of [multiplayer.md](multiplayer.md). Games for two players must stay exactly as they are.

## Decided by Bill (24 December 2026, 06:30)
**Force drains**
- One location, one player drained: at most once a round, counted for the whole draining team. A partner may drain the other opponent there. A game option turns this limit off.
- Control as always: an opponent with presence there, or an Undercover spy of any opponent, stops the drain.

**Who is in a battle**
- Free-for-all: the attacker chooses one, some or all opponents who could be battled there. Every other player with cards there that could be in a battle then chooses: stay out, join the attacker's side, or join the defenders' side.
- Teams: the attacker's partners are not in it. Every player of the defending team with cards there is in it. (A game option or new cards may let partners join later.)

**Taking turns in the weapons segment**
- The attacker's side begins. The order inside a side is random.
- A side's go: its players are asked one after another. Each may do at most one action in the go. Whoever passed is asked again when somebody of the side acts after that pass. Whoever acted is not asked again in this go.
- The go ends when everybody of the side has acted, or passed since the side's last action.
- The segment ends when both sides, one after the other, had a go without any action.
- The same for more attackers and for more than two defenders.

Examples (A attacks; D1, D2 defend): `D1 pass, D2 pass` → A. `D1 pass, D2 acts` → D1 again; `D1 acts` → A. `D1 pass, D2 acts, D1 pass` → A. `D1 acts, D2 pass` → A.

## Defaults until Bill decides
| Question | Default |
|---|---|
| Order inside a side | Drawn at random once when the battle starts, kept for the whole battle |
| "Takes the first weapons segment action" | That player's side begins, and they are asked first in it for the whole segment |
| "Takes the first two weapons segment actions" | They are asked twice before anybody else; then the segment goes on with their side's go, them included. A pass there does not count towards the end of the segment, because partners and the other side had no say yet |
| Who may respond first to something done in a battle | The other side, in its order; then the acting player's own side, beginning after that player; the acting player last; then others at the table. Where a card gives its own player the first response, that player's side comes first |
| Joining | Asked in turn order from the attacker, openly, final. Costs nothing. Cards that join have been in a battle this turn |
| Initiation cost, "initiates a battle" | The attacker alone, once |
| Total power | The sum of everybody on the side |
| Battle destiny | One for the side: its ability is added up for "enough ability to draw". Drawn from the deck of the player of the side with the most ability there (equal: the attacker or the first chosen defender, then turn order). Cards that add destiny add it for the side. "May not draw more than X" counts for the side |
| Attrition | One total against the side, split as damage is |
| Battle damage | The difference, split evenly over the losing side's players still in the battle; what does not divide goes to the players with the most power there. Everybody settles their own share with their own cards and Life Force; nothing is passed on |
| Weapons and other targeting | "Opponent's" card is a card of anybody on the other side. Cards of your own side are no opponent's cards during the battle, also in free-for-all |
| A card says "opponent" and means a value of the battle (power, destiny, attrition, damage) | The other side |
| A card says "opponent" and means a person (loses Force, hand, Reserve Deck) | The player chooses one player of the other side |
| Winning and losing | Everybody on the side. "If you win a battle" works for each; Force retrieved for winning: each by their own card |
| Somebody leaves the battle (moved away, excluded, all lost) or the game | The battle goes on while both sides have somebody. Their share of damage already due stays theirs |
| Players who stay out | Their cards there are left out as today and cannot be targeted |
| Duels, lightsaber combat, Epic Duels | Two players, as today |

## Where it lives
- `BattleSides` (logic, `game/seats`): attackers and defenders in their order, who joined how, `sideOf(player)`, `alliesOf(player)`, `enemiesOf(player)`, `areEnemies(a, b)`; part of `BattleState` and its snapshots; null for two players.
- `SideTurns` (logic, `game/seats`): the order of asking above, without any game objects, tested by itself: `next()`, `acted()`, `passed()`, `isFinished()`, "same player again", "first two actions".
- `BattleState` keeps its Dark and Light values for two players. In a bigger game the values belong to the side; what a player asks about (`getTotalPower(game, player)` and so on) answers for the player's side, damage and attrition for the player's own share.
- Questions the page and the bots get: "Battle at X: whom?" (one or more opponents), "Y attacks Z at X: join?" (stay out, help Y, help Z).

## What bots do
- **Whom to battle**: everybody they have one and a half times the power of, the most players at once; else the choice with the best odds, if their power plus 3 is at least the enemy's; else nobody, and they do not look at that location again in the turn. A team counts as a whole.
- **Join**: the side that wins with them (their power added, 3 ahead), when the strongest rival by Life Force is on the other side. They stay out with less than a third of the stronger side's power, or with 6 Life Force or less.
- The rules are in `WeakestFirst` (`chooseBattle`, `chooseSide`); `MultiSeatAi` reads the questions by their parameters `choose`, `players`, `side`, `attackers`, `defenders`, `locationIndex`, not by their text.
