# Special cards with more than two players: Bill's rulings

Decided by Bill, 24 December 2026, 10:27. For games with more than two players unless a line says otherwise. Part of [multiplayer.md](multiplayer.md); plain words for players: [multiplayer-rules-for-players.md](multiplayer-rules-for-players.md).

**Boonta Eve Podrace** (11_24 Light, 11_79 Dark)
- "Opponent's control phase" (Light version) means the next opponent in turn order after the owner of the card, not every opponent. If that player is out, the next opponent after them. "Your control phase" (Dark version) stays the owner's.
- Any player may start the Podrace. One Podrace in the whole game.
- One winner and one loser. The loser is the player with the lowest total; if several are lowest, the winner chooses among them. A teammate of the winner is never the loser.
- Table options: (1) "Multiple Podrace losers": everybody who is not on the winner's team loses. (2) "One Podrace per player": another player with their own copy may start one too. (3) "Unlimited Podracing": no once-per-game limit. In all cases only one Podrace at a time.
- In the code: `Podracing.getPlayersLastInPodrace`, `FinishPodraceEffect`, `GameConditions.isOnceDuringPodraceControlPhase` and `getGameLimitTitle`; tests in `SeatsPodraceTests`.

**"Force from each player's Force Pile"** (Jawa 1_12, 1_182, 12_9, 12_108; Jawa Siesta and Jawa Pack 1_51, 1_169, 1_219, 2_9 and the like; Kalit 6_22, Wittin 6_135: "for 6 Force from each player")
- The player pays, and chooses ONE other player whose Force is used too. Allies may be chosen.

**Brainiac** (2_2, 1115_8, 1210_90)
- Two players on the same side of the Force: "Dark Side / Light Side" is read as "yours / your opponent's" (hand cards, icons). Which of the two letters is "yours" follows the side of the card.
- More players: the hand of the opponent with the most favorable count for Brainiac's owner is taken automatically, nobody is asked. (Bill: the opponent "who would have the most cards in their hand". Where fewer cards would be better for the owner, see the note in the code and ask.) Icons: your team's icons against all others.

**Beggar** (1_44): you choose one opponent, never a teammate, whose Force you use; only that player's Force may be used with this card.

**U-3PO** (2_107): same side against same side and more players: adds his power to the side opposing his owner. After "cover broken" the opponent in the battle may steal him.

**Tatooine: Bluffs**
- Free-for-all: one orientation only: the Dark player who played it. Everybody else, other Dark players too, uses the other ("Light") side. One set of bluff cards.
- Teams: every teammate of the player who played it may place their own bluff cards there, as if they were Dark; each player's bluff cards are a stack of their own. Every player of the other team may reveal them in their deploy phase as the Light Side does.
- Built (`GameState.getSideOfLocation`, SeatsBluffsTests): the side a player uses is asked for this one location; it decides who places, who reveals, and whose Force icons count for Force generation and Force drains there. One card a turn, as before. "In their deploy phase" is read as in the game for two: in the deploy phase of the player whose 'bluff cards' are revealed, and only that player's. **To ask Bill**: did he mean the deploy phase of the one who reveals?

**"Insert" cards**
- A Reserve Deck holds at most one insert card of the same name that opponents put there, whoever played it.
- Table option "Multiplayer inserts": different players may each have one of that name in the same deck; the same player still only one.
