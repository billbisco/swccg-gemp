# Special cards with more than two players: Bill's rulings

Decided by Bill, 24 December 2026, 10:27. For games with more than two players unless a line says otherwise. Part of [multiplayer.md](multiplayer.md); plain words for players: [multiplayer-rules-for-players.md](multiplayer-rules-for-players.md).

**Boonta Eve Podrace** (11_24 Light, 11_79 Dark)
- "Opponent's control phase" (Light version) means the next opponent in turn order after the owner of the card, not every opponent. If that player is out, the next opponent after them. "Your control phase" (Dark version) stays the owner's.
- Any player may start the Podrace. One Podrace in the whole game.
- One winner and one loser. The loser is the player with the lowest total; if several are lowest, the winner chooses among them. A teammate of the winner is never the loser.
- Table options: (1) "Multiple Podrace losers": everybody who is not on the winner's team loses. (2) "One Podrace per player": another player with their own copy may start one too. (3) "Unlimited Podracing": no once-per-game limit. In all cases only one Podrace at a time.
- Neck And Neck (11_38), "opponent draws no race destiny next control phase": the next control phase in which people race.
- In the code: `Podracing.getPlayersLastInPodrace`, `FinishPodraceEffect`, `GameConditions.isOnceDuringPodraceControlPhase` and `getGameLimitTitle`; tests in `SeatsPodraceTests`.

**"Force from each player's Force Pile"** (Jawa 1_12, 1_182, 12_9, 12_108; Jawa Siesta and Jawa Pack 1_51, 1_169, 1_219, 2_9 and the like; Kalit 6_22, Wittin 6_135: "for 6 Force from each player")
- The player pays, and chooses ONE other player whose Force is used too. Allies may be chosen. Only players who have that much Force are offered; if nobody has, the card cannot be deployed. All cards with this wording: Jawa 1_12, 1_182, 12_9, 12_108; Jawa Siesta 1_51 and Jawa Pack 1_219 (3 Force); Dathcha 1_169 and Het Nkik 2_9, 2_9o (2 Force); Kalit 6_22 and Wittin 6_135 (6 Force).

**Brainiac** (2_2, 1115_8, 1210_90)
- Two players on the same side of the Force: "Dark Side / Light Side" is read as "yours / your opponent's" (hand cards, icons). Which of the two letters is "yours" follows the side of the card.
- More players: nobody is asked; the opponent who is best for Brainiac's owner counts. All three are Light Side cards.
  - 2_2: X is the opponent's hand, Y the owner's. The opponent with the most cards in hand gives the most power, and the most forfeit (Bill, 10:36).
  - 1115_8, 1210_90 (virtual): X is the owner's hand, Y the opponent's. Power X - Y: the opponent with the fewest cards. The three benefits (X < Y: Force generation +1; X = Y: a battle destiny; X > Y: the destiny of π once per turn) are looked at one by one, and one opponent who makes it true is enough. So several can be on at once. The alternative, one opponent for the whole text, is not built; Bill to confirm.
- Icons (2_2): "yours" are the icons of the sides your team plays; the icons of a side nobody of your team plays are the others'. A teammate's hand never counts.

**Beggar** (1_44): you choose one opponent, never a teammate, whose Force you use; only that player's Force may be used with this card. Built: chosen the first time Beggar is used, and kept while Beggar is on table; a new choice only when that player is out of the game. The same holds for the combo card 15_24. One payment takes Force from one opponent only, also with other cards of this kind (11_80, 200_89, 1281_6).

**U-3PO** (2_107): same side against same side and more players: adds his power to the side opposing his owner. After "cover broken" the opponent in the battle may steal him. With several they are asked in turn; without a battle it is the opponent who broke his cover. When neither his owner nor a teammate is in the battle, his power goes to the Light Side as printed, and to nobody when both sides of the battle are the same side of the Force (default, Bill to confirm).

**Tatooine: Bluffs**
- Free-for-all: one orientation only: the Dark player who played it. Everybody else, other Dark players too, uses the other ("Light") side. One set of bluff cards.
- Teams: every teammate of the player who played it may place their own bluff cards there, as if they were Dark; each player's bluff cards are a stack of their own. Every player of the other team may reveal them in their deploy phase as the Light Side does.
- Built (`GameState.getSideOfLocation`, SeatsBluffsTests): the side a player uses is asked for this one location; it decides who places, who reveals, and whose Force icons count for Force generation and Force drains there. One card a turn, as before. They are revealed in the deploy phase of the player whose 'bluff cards' they are, and only that player's (Bill: "during Team 1 Light's deploy phase choose to reveal Light's bluff cards"). Game text that Expand The Empire adds to this site goes by the same sides.

- When an opponent converts Bluffs with their own, the bluff cards of those who may not bluff there any more go to their Used Piles (default, Bill to confirm). When a player is out, their bluff cards at a teammate's Bluffs go to their Lost Pile.

**"Insert" cards**
- A Reserve Deck holds at most one insert card of the same name that opponents put there, whoever played it.
- Table option "Multiplayer inserts": different players may each have one of that name in the same deck; the same player still only one.

## Second round: Bill's rulings of 24 December 2026, 18:03
On the list in [next-rulings.md](multiplayer-study/next-rulings.md). The guiding idea: "opponent" on these cards is one particular opponent, and the pace of a card stays what it is in a game for two.

| # | Cards | Rule for more than two players |
|---|---|---|
| 1 | Much Anger In Him 4_128, We're The Bait 5_128, Uncontrollable Fury | One particular opponent, in that player's own phase or turn only (as built). We're The Bait: it does not matter whose Han, Leia or Chewie is captured or frozen, and the Luke it targets may be another player's |
| 2 | Visage Of The Emperor 4_135 | At the end of the owner's turn the owner and one opponent of the owner's choice lose 1 Force each. At the end of the next player's turn the owner loses 1 again, and so does an opponent chosen anew. Nothing at the end of the other turns. Each player may have one, unless the table's rule for unique cards says otherwise |
| 3 | Mournful Roar 3_108 | The targeted opponent loses 1 at the end of their own turn and 1 at the end of the turn of the owner of Mournful Roar |
| 2, 3 | Table option | "Every turn counts": both cards literally, at the end of every player's turn |
| 4 | Legendary Starfighter 7_68, Pride Of The Empire 7_236, Advantage 5_16 | One particular opponent, the one who lost the starship or character, in that player's own move phase only |
| 5 | Civil Disorder 5_20, Ability, Ability, Ability 5_110 | Compares you with the one opponent on whose side of the table it lies. Never the cards of several opponents added up |
| 6 | Imperial Reinforcements, Rebel Reinforcements (all versions) | One opponent who has more than you is enough. Never added up |
| 7 | Another Pathetic Lifeform 12_39, 217_28, Wipe Them Out, All Of Them 12_143, Power Of The Hutt 221_27 | The Force activated "during opponent's turn": at most once between two turns of your own, in an opponent's turn you like. The limit of two battle destinies holds for every opponent. Table option: once in each opponent's turn, as written |
| 8 | Frozen Assets | One particular opponent (as built) |
| 9 | Order To Engage 4_30 | Only you and the opponent on whose side it lies: locations where both of you have presence, that player's battle phase, that player loses. Several players may each have one against the same player; that is legal |
| 10 | Hunt Down And Destroy The Jedi | Only opponents' Luke and Jedi count, not a teammate's; one opponent is enough to keep it from flipping or to flip it back. What it adds to destiny draws for Sense and Alter is added for every player |
| 11, 12 | Beru Stew, Recoil In Fear, Uncertain Is The Future | Literally: every player |
| 13 | Goo Nee Tay, Logistical Delay, Astromech Shortage, Restricted Deployment, Wrong Turn, Scramble, Bad Feeling Have I (second sentence), Macroscan | The one opponent on whose side it lies (as built). Table option: each opponent |
