# Achievement design standard

Bill's rulings of 15 Dec 2026. Every new achievement, and the second pass over the existing ones, follows this file.
The test standard (how an achievement is proven) stays in [README.md](./README.md).

## 1. Card pool: the Decipher era first

New achievements are designed around the Decipher-era pool: the **Premiere - Reflections Gold** format
(`premiere_reflections_gold`), sets 1-15 and 101-112 (about 2,870 cards). Each proposal names the Decipher cards
that make it possible. Achievements are still earned in any format (Bill, 14 Dec): if a Virtual card does the
same thing (another Ewok, another AT-ST), it counts. Achievements that only Virtual cards can earn wait for a later pass.

## 2. Points

Points measure how hard the moment is to reach on purpose, not how often it shows up by accident.

| Points | Meaning | Examples |
|---|---|---|
| 1 | Happens in most games with ordinary play, or is an "it happened to you" row (§3). | Eject, Laser Cannon |
| 3 | Needs a deliberate deck choice (a theme, a specific card or pair of cards) and some luck in the game. | Blast Him!, Three Captives, Celebration |
| 5 | Needs a deck built for it and a game that goes its way, or is an iconic moment of the game. | an objective flips, You May Fire When Ready, Most Impressive |
| 10 | Legendary: rare even for a deck built for it, and a story people tell afterwards. | You Were Right, It Is Your Destiny |

Things that raise the points: several conditions at once; the opponent can easily stop it; it needs many turns of
setup; its cards are rarely played. Things that lower them: one common card does it; it happens without trying.
A ladder (3/5/6 drains, 10/20/30 damage) steps up 1, 3, 5.

## 2a. Practical first (Bill, 16 Dec 2026)

An achievement should be something a player can set out to earn with their own deck. Avoid rows that depend heavily
on what the opponent plays or does (a specific opposing card, the opponent walking into a trap). Prefer simple
"your card does its thing" rows (the cannon hits, the card is played, the sale is completed) that several cards can
earn, including both sides' mirror cards in one Generic row. Keep numbers modest: 2-4 of a kind, not 5-8.

## 3. "It happened to you" rows (inverse rows)

**Why they exist.** A player can often see their opponent's big moment coming: the starfighter lining up on the
Death Star, the Epic Duel, Monnok in hand. Conceding then denies the opponent their glory. An inverse row gives the
player on the receiving end a small reward for staying and letting it happen, so playing the game out pays off for
both players. It cannot stop early concessions, but it makes them cost something.

**When an achievement gets an inverse row.** All three must hold:
1. It is done *to* the other player: their characters, starships, locations, objective, hand or Life Force.
2. That player can usually see it coming before it happens (it is announced, set up or drawn into in plain sight),
   so conceding first is a real temptation.
3. The achiever's row is worth 3 or more.

**When it does not.** Achievements about your own deck or board (deploy 5 locations, have 6 Jedi, an Admiral's
Order active, a faction theme), where nothing is taken from the opponent; and cases already covered by a family
row (one "Your character is captured" covers every way of capturing; no inverse row per capturing card).

**Points.** An inverse row is worth 1. It is worth 3 only when the achiever's row is worth 10.

**Wording.** The inverse row names what happened to you, in the same family words: "Your X is ...",
"An opponent ... against you".

**Concessions (Bill, 15 Dec 2026).** No penalty for conceding: a player keeps every achievement and inverse row
earned before conceding, and a win counts the same however it came (Life Force, concession or time). "No game
mechanic is completely immune to being gamed. ... We're targeting the margins to try to tighten up and reward
good behavior." Design rows that reward playing on; don't add rules that punish leaving.

## 4. Wording

- The player who earns it is "you"; their cards are "your X". The other player is "an opponent" / "an opponent's",
  lower case, never "Opponent's".
- Card titles exactly as printed, with the same capitals (Death Star II, Princess Leia Organa).
- Game terms as the rules write them: Force drain, Life Force, battle destiny, Lost Pile, Used Pile, Reserve Deck.
- Present tense, one sentence, ends with a full stop. Numbers as digits ("3 or more").
- Say what counts, not how GEMP detects it. If one card is excluded on purpose, say so in the row.

## 5. Proposal format (for new achievements)

One table row per achievement, grouped by theme:

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|

- **Name**: a Star Wars line or card title that fits, not already used in `catalog.json`.
- **Side**: Generic unless only one side's cards can do it.
- **Inverse row**: its name and description, or "none" with the §3 reason.
- **Cards**: every Decipher card that makes it possible, as `[Title](https://wiki.swccg.com/wiki/Title)` with
  spaces as underscores, plus the set.
- **How GEMP sees it**: the existing listener, result or fact it would use, or "new hook in <class>" if none.
