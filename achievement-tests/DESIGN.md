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

## 6. Sections (catalog `group`)

Approved by Bill 19 Dec 2026 (swccg-guild/work#1707; proposal: [proposals/grouping.md](proposals/grouping.md)).
Every catalog row, retired rows included, has a `group` that is exactly one of these 17 sections. The list lives in
`AchievementCatalog.SECTIONS` (board order; the wiki page uses the same order), and `AchievementSectionsTests` fails
on any other name. Do not invent a new group: if nothing fits, use the rules below; a new section needs Bill's OK.

| # | Section | What goes there |
|---|---|---|
| 1 | Game | How a game is won or lost, how many games you play, and deck setup (starting credits). |
| 2 | Battle | Starting, winning and cancelling battles, battle destiny, battle damage, attrition and reacts. |
| 3 | Weapons & Devices | A weapon hits, misses or explodes, or a device is used: blasters, artillery, mines, grenades, armor, backpacks. |
| 4 | Force | Force drains, Force retrieval and activation, and cards that make a player lose Force. |
| 5 | Jedi & Sith | Duels, Epic Duels, lightsaber combat, Force Lightning, Vader's choke, crossing to the other side, and the Jedi Council. |
| 6 | Objectives | An objective flips, or a Jedi Test is completed or failed. |
| 7 | Characters | One named character (or a named pair or team) does something, plus a character's power, landspeed or politics. |
| 8 | Species | Several characters of one species (Ewoks, Gungans, Jawas, Wookiees, Rodians…), or a mix of species. |
| 9 | Jabba's Palace | Jabba's court: the Audience Chamber leaders, Jabba himself, the Rancor and the Sarlacc. |
| 10 | Professions & Droids | Troopers, scouts, smugglers, bounty hunters, spies, admirals and generals, musicians, other trades, and droids. |
| 11 | Captives & Creatures | Characters captured, rescued, frozen, eaten, made missing, Disarmed or placed out of play; creatures and storms. |
| 12 | Starfighters | Starfighters and squadrons, matching pilots, Attack Runs, Tallon Roll, and starfighter interrupts. |
| 13 | Capital Ships & Space | Capital starships and fleets, starship weapons, asteroids, the Kessel and Rycar's runs, tractor beams. |
| 14 | Vehicles | Walkers, speeders, skiffs, creature vehicles and other ground vehicles, including Trample. |
| 15 | Locations | Systems and sites: controlling, converting, collapsing and rotating them, named-site feats, and blowing planets away. |
| 16 | Podracing & Sabacc | Podraces, sabacc hands and wagers. |
| 17 | Interrupts & Effects | Generic card play: many Interrupts or Effects, Sense and Alter, grabbing, retargeting, peeking, stealing cards, Defensive Shields, Utinni Effects. |

### Placement rules (apply in this order; the first rule that matches wins)

1. **Objectives**: the moment is an objective flipping, a Jedi Test (completed, failed or suspended), or something
   driven by an objective's own game text (probing a Hidden Base, Or Be Destroyed's retrieval, the Take Your Father's
   Place duel, I Shall Enjoy Watching You Die).
2. **Game**: the end of the game, a season count, or deck setup (starting credits).
3. **Podracing & Sabacc**: a Podrace, a sabacc hand or a wager.
4. **Jedi & Sith**: a duel (any kind), lightsaber combat, Darth Maul's Demise, Force Lightning, the choke of Darth
   Vader, Dark Lord Of The Sith, crossing to the other side, I Am Your Father, or the Jedi Council count.
5. **Jabba's Palace**: needs Jabba, a Jabba's Palace site (Audience Chamber, Dungeon, Rancor Pit…), the Rancor or the
   Sarlacc (unless rule 1 already took it).
6. **Weapons & Devices**: a character, artillery or ground-vehicle weapon (hits, misses, explodes, fires, captures), a
   weapon-cancel, or a device being used or carried (armor, backpack, Hypo, Restraining Bolt, Bacta Tank, Bionic
   Hand…). Not weapons that fire at starships, nor devices on starships (rules 8–9).
7. **Vehicles**: a vehicle (walker, speeder, skiff, sandcrawler, T-16, creature vehicles such as banthas, Fambaa and
   Eopie) or Trample, including vehicle battles, vehicle counts, buying or selling a vehicle, and "starship or
   vehicle" rows on the ground.
8. **Starfighters**: a starfighter class, squadron, starfighter pilot or pilot power bonus, Attack Run, Tallon Roll, or
   a starfighter-specific interrupt.
9. **Capital Ships & Space**: any other starship, space or fleet row: capital ships, starship weapons, asteroids,
   Kessel and Rycar's runs, tractor beams, Death Star II sector, devices on starships.
10. **Locations**: a system or site as such (control, occupy, convert, collapse, rotate, deploy locations, blow away),
    or needs a specific named system or site (including Force drains or generation at a named location).
11. **Force**: Force drain, retrieval, activation, Force Pile, or a card whose effect is Force loss.
12. **Captives & Creatures**: a character is captured, escorted, released or rescued, frozen, eaten (by any creature),
    made missing, Disarmed, placed out of play, or has a bounty resolve; or a creature is defeated.
13. **Characters**: needs one specific **unique** character, or a named set of them (one may be an alternative), or a
    character stat (power, landspeed, politics, Senate majority). Non-unique character cards follow their species or
    profession (rules 14–15).
14. **Species**: counts or needs characters of a species (or several species), with no specific named card required.
15. **Professions & Droids**: counts or needs a profession or keyword (trooper, scout, smuggler, bounty hunter, spy,
    admiral, musician…) or droids, including Undercover spies.
16. **Battle**: battle outcome, battle destiny, battle damage, attrition, reacts, number of battles, excluding or
    cancelling a battle.
17. **Interrupts & Effects**: anything left about how cards are played (counts of Interrupts or Effects, cancel by Sense
    or Alter, grab, retarget, peek, steal, hand size, Defensive Shields, Utinni Effects, combo-card counts).

Tie-breaks:
- A row that names both a character and a species goes to **Characters** only if no species alone can satisfy it
  ("Your Myo or Abyssins" → Species).
- A row about a card that *does* X goes where X belongs ("Your Collision! makes an opponent lose a starship" →
  Capital Ships & Space, not Interrupts & Effects).
- A mirror/inverse row goes in the same section as the row it mirrors.
