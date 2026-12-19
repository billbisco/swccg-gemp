# Achievement grouping proposal (GEMP catalog + wiki Achievements page)

**Approved by Bill 19 Dec 2026; implemented in branch `ach/regroup-17` (swccg-guild/work#1707).** The rules now live in [DESIGN.md](../DESIGN.md) §6 and `AchievementCatalog.SECTIONS`.

Proposal written 19 Dec 2026 against `origin/master` `fe5c227f` of billbisco/swccg-gemp.
Data: every row in `src/gemp-swccg-server/src/main/resources/achievements/catalog.json` + `catalog-b01..b32.json`, leaving out `test-` ids and `"retired": true` rows = **849 live rows** (413 Generic, 219 Light, 217 Dark, 2501 points).
The live wiki page [Achievements](https://wiki.swccg.com/wiki/Achievements) matches that exactly: 849 rows, each under its catalog group, with no extra rows and none missing (checked against the raw page on 19 Dec).
One count differs from the brief: Battle has 91 rows, not 90.

---

## 1. How groups are used today, and what a regroup touches

**Catalog → server**
- `AchievementCatalog.java` reads `catalog.json`, then `catalog-b01.json` … `catalog-b99.json` **in file order**. `group` is a plain string copied into `Entry.group()`. Nothing validates it: the only check is in `AchievementBoardTests`, which says a group must not contain "—", "Premiere" or "[[".
- `AchievementBoard.tiles()` copies `entry.group()` into each `Tile`. Tiles keep catalog-file order, and retired rows are kept for players who earned them.
- `AchievementsRequestHandler.groups()` (gemp-swccg-async) builds the `groups` array of `/achievements` responses. It **starts a new section every time the group name changes from one tile to the next**, and never merges sections that share a name.

**Client board** (`web/js/gemp-016/achievementsUi.js`)
- The client draws one `<section class='ach-group'><h2>name</h2>` for each entry in `board.groups`, in the order it receives them.
- It fills the "Category" `<select>` with one `<option>` per entry, so duplicate names appear as duplicate options.
- Filtering compares names (`one.name !== groupFilter`), so picking a name still shows every run with that name.
- `groupHasSide()` also looks names up.

> **Existing bug (needs fixing whatever grouping we choose).** Each batch file appends rows from several groups, so the board currently gets **113 sections** for 9 group names. Repeats per name: Battle 27, Ships and places 25, People 19, Plays 19, Force 13, Game 4, Duels 2, Objectives 2, Reach 2. The Category dropdown therefore lists "Battle" 27 times. The wiki doesn't have this problem: its sync groups rows properly into 9 sections. Editing only the catalog `group` field **will not fix the board**. `groups()` (or the catalog order) has to bucket rows by name, in a fixed section order. See §5.

**Storage**
- Earned awards are stored in `achievement_award (player_id, achievement_id, game_id, event_key, metal, detail, earned_at)`. They are keyed **by id only**, and no group or name is stored. A regroup therefore needs **no DB migration**, and every earned plaque keeps its metal, its count and its replay link.
- `bot_player_stats.achievements` (an 18-byte bitfield) belongs to the separate bot-stats feature and has no link to this catalog.
- Java class names such as `ShipsGroupAwards`, `PlaysGroupAwards` and `ForceGroupAwards`, and the test package folders (`ships/`, `people/`, `b01/`…), are code organisation only. Nothing reads them as the group, so they can stay as they are.

**Wiki**
- The page has one `== Group ==` section per group. Each section has a one-line intro and a 7-column table.
- A `Totals` table sits between `<!-- achievement-totals -->` markers, with a row per section, side and point counts, and anchor links `[[#Battle|Battle]]`.
- The marker comment says Holocron Claude updates it after every change. **No script that writes this block is in the repo or in this cloud workspace** (I searched `/home/claude` and `swccg-gemp`). It is probably kept on Bill's PC under `~/.grok/claude-agent/`. Whoever carries out the plan has to find it, or write one.
- Several current section intros are wrong:
  - People: "A character is frozen, eaten, lost, released, or crosses to the other side." This covers only a slice of its 286 rows.
  - Ships and places: "A system, site, or starship is blown away."
  - Battle: "Battles."
  - Reach: describes a mix of unrelated things.

**What changing one row's group affects:** the board section the tile appears in and its Category filter, the wiki section and totals, that row's `assertEquals("<group>", row.group())` line in its test file, and achaudit's `audit/coverage.md` table (achaudit groups its output by `group`). Nothing else changes: ids, earns, points and replays stay the same.

---

## 2. Proposed sections (17)

Design goals:
1. A player looking for "what can my Ewok/TIE/AT-AT deck earn" finds it under one obvious heading.
2. Every section is a real theme with roughly 20–90 rows, so the totals per section mean something.
3. Names are short and use the game's own words.
4. The rules in §3 put every new row in exactly one place.

The brief aimed for 10–16 sections. I landed on 17 because Game (21) and Podracing & Sabacc (22) are small but very distinct themes. To get 16, merge Jabba's Palace into Species ("Species & Jabba's Court", 90). I don't recommend it.

Suggested section order (board, wiki and totals table): broad game-flow sections first, then cards by type, then the special mini-games and generic card play.

| # | Section | Rows | Generic | Light | Dark | Points | + planned b29/b33 | Projected |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| 1 | Game | 21 | 21 | 0 | 0 | 69 | 3 | 24 |
| 2 | Battle | 38 | 34 | 1 | 3 | 111 | 2 | 40 |
| 3 | Weapons & Devices | 63 | 32 | 18 | 13 | 175 | 10 | 73 |
| 4 | Force | 59 | 42 | 9 | 8 | 159 | 0 | 59 |
| 5 | Jedi & Sith | 27 | 15 | 6 | 6 | 91 | 1 | 28 |
| 6 | Objectives | 52 | 1 | 27 | 24 | 235 | 0 | 52 |
| 7 | Characters | 83 | 19 | 31 | 33 | 239 | 2 | 85 |
| 8 | Species | 54 | 17 | 24 | 13 | 160 | 0 | 54 |
| 9 | Jabba's Palace | 38 | 2 | 15 | 21 | 120 | 0 | 38 |
| 10 | Professions & Droids | 55 | 36 | 7 | 12 | 151 | 0 | 55 |
| 11 | Captives & Creatures | 57 | 36 | 6 | 15 | 145 | 0 | 57 |
| 12 | Starfighters | 57 | 25 | 18 | 14 | 163 | 5 | 62 |
| 13 | Capital Ships & Space | 72 | 29 | 21 | 22 | 204 | 6 | 78 |
| 14 | Vehicles | 46 | 23 | 10 | 13 | 132 | 1 | 47 |
| 15 | Locations | 59 | 23 | 20 | 16 | 174 | 0 | 59 |
| 16 | Podracing & Sabacc | 22 | 17 | 3 | 2 | 56 | 0 | 22 |
| 17 | Interrupts & Effects | 46 | 41 | 3 | 2 | 117 | 1 | 47 |
| | **Total** | **849** | 413 | 219 | 217 | 2501 | 31 | 880 |

"+ planned" is my placement of the 31 rows in the open b29/b33 worktrees (`/home/claude/wt-b29`, `/home/claude/wt-b33`), listed in §3d. Projected sizes stay within 22–85.

| Section | Proposed wiki intro (one line) | Why it is its own section |
|---|---|---|
| **Game** | How a game is won or lost, and how many games you play. Starting-credit rows join it. | Unchanged. Whole-game results are a natural top section. b29's three starting-credits rows (deck setup, not an in-game moment) fit here. |
| **Battle** | Starting, winning and cancelling battles, battle destiny, battle damage, attrition and reacts. | Today's Battle (91) is more than half weapon and vehicle rows. Cut back to core battle mechanics, the section becomes "how battles go". Reacts and Houjix/Ghhhk (Plays), cancelling a battle (Force), and Watto's Chance Cube / Bantha Herd battle destiny (People, Battle) are here. |
| **Weapons & Devices** | A weapon hits, misses or explodes, or a device is used: blasters, artillery, mines, grenades, armor, backpacks. | Weapons are the biggest hidden theme (41 rows from Battle, 19 device rows from Plays, 2 from People, Power Harpoon from Ships and places). b33 adds 10 more. Starship weapons are left out and stay with starships. |
| **Force** | Force drains, Force retrieval and activation, and cards that make a player lose Force. | Unchanged in spirit. It loses 5 rows: `not-this-fight` → Battle, `sacrifice` → Captives, `im-a-person-and-my-name-is-anakin` → Podracing, and `tosche-station` and `no-star-system-will-dare-oppose-the-emperor-now` → Locations (named-site rows). It gains `only-one-more-season` (Harvest). |
| **Jedi & Sith** | Duels, Epic Duels, lightsaber combat, Force Lightning, Vader's choke, crossing to the other side, and the Jedi Council. | Replaces "Duels and Lightsaber Combat" (12, too small). It collects the Jedi/Sith moments that are spread over People, Reach, Plays and Ships and places. |
| **Objectives** | An objective flips, or a Jedi Test is completed or failed. | Unchanged in spirit. It gains `failure-at-the-cave` and `whats-in-there` (Jedi Test rows that were in Plays) and loses `twelve-parsecs` (2 Kessel Runs) to Capital Ships & Space, where the other Kessel Run rows are. |
| **Characters** | One named character (or a named pair or team) does something, plus a character's power, landspeed or politics. | Splits People. Rows that need a specific unique character. Senate and politics rows join here (the other choice was a separate 8-row Senate section). |
| **Species** | Several characters of one species (Ewoks, Gungans, Jawas, Wookiees, Rodians…), or a mix of species. | Splits People. Rows that count or require a species, not one named card. |
| **Jabba's Palace** | Jabba's court: the Audience Chamber leaders, Jabba himself, the Rancor and the Sarlacc. | Splits People. 25+ rows read "X at the Audience Chamber and 2 or more other <species>". This is the strongest set theme in the catalog and has a clear test: the row needs Jabba, a Jabba's Palace site, the Rancor or the Sarlacc. |
| **Professions & Droids** | Troopers, scouts, smugglers, bounty hunters, spies, admirals and generals, musicians, other trades, and droids. | Splits People. Rows that count or need a profession or keyword rather than a species or a name. Droid rows join here because droids work the same way (by model or function). |
| **Captives & Creatures** | Characters captured, rescued, frozen, eaten, made missing, Disarmed or placed out of play; creatures and storms. | Splits People. The "something happens *to* a character" rows: capture and escort, missing (Gravel Storm, Ice Storm, Sandwhirl), creatures eating, Disarm, out of play. |
| **Starfighters** | Starfighters and squadrons, matching pilots, Attack Runs, Tallon Roll, and starfighter interrupts. | Splits Ships and places (199 rows is too many). Rows about starfighter classes and pilots. |
| **Capital Ships & Space** | Capital starships and fleets (Star Destroyers, Star Cruisers, Executor), starship weapons, asteroids, the Kessel and Rycar's runs, tractor beams. | Splits Ships and places. Every other space row. The capital-ship 2-in-1 cards from Plays (Capital Support / We're In Attack Position Now, Taking Them With Us / Intensify The Forward Batteries, Combined Fleet Action) move here too. Admiral's Orders stay in Interrupts & Effects as a card type. |
| **Vehicles** | Walkers, speeders, skiffs, creature vehicles and other ground vehicles, including Trample. | Splits Ships and places. It gathers 14 vehicle-battle rows from Battle, 19 from Ships and places, 6 Trample, speeder and walker rows from Plays, 4 from People (T-16, Fambaa, bantha rider, Wioslea's purchase), and Reach's landspeed and Trample rows. |
| **Locations** | Systems and sites: controlling, converting, collapsing and rotating them, named-site feats, and blowing planets away. | Splits Ships and places. The Death Star / planet blow-away rows (22) stay here rather than making a separate small section. Named-site Force drain and generation rows (Tosche Station, Alderaan, Trash Compactor, Bluffs) are here too. |
| **Podracing & Sabacc** | Podraces, sabacc hands and wagers. | They are mini-games inside the game, currently split across Ships and places, Plays and Force. Small (22), but a player looking for them expects one place. |
| **Interrupts & Effects** | Generic card play: playing many Interrupts or Effects, Sense and Alter, grabbing, retargeting, peeking, stealing cards, Defensive Shields, Utinni Effects. | What is left of Plays: rows about how cards are played rather than about a starship, weapon, character and so on. |

**Retired groups:** People, Ships and places, Plays, Reach and "Duels and Lightsaber Combat". The names Battle, Force, Objectives and Game stay.
**Reach** (9 rows) goes away. Its rows were a stat grab-bag, and each one fits a theme:
- landspeed 6 and both Trample rows → Vehicles;
- power 20 and landspeed 3 → Characters;
- Tourist → Locations;
- both Tallon Roll rows → Starfighters;
- Obi-Wan wins a duel → Jedi & Sith.

### Sizes after the split, by current group (rows moved)

| Current \ Proposed | Game | Battle | Weapons & Devices | Force | Jedi & Sith | Objectives | Characters | Species | Jabba's Palace | Professions & Droids | Captives & Creatures | Starfighters | Capital Ships & Space | Vehicles | Locations | Podracing & Sabacc | Interrupts & Effects |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| Battle |  | 31 | 41 |  |  |  | 1 |  |  | 2 |  |  | 2 | 14 |  |  |  |
| Duels and Lightsaber Combat |  |  |  |  | 12 |  |  |  |  |  |  |  |  |  |  |  |  |
| Force |  | 1 |  | 58 |  |  |  |  |  |  | 1 |  |  |  | 2 | 1 |  |
| People |  | 1 | 2 | 1 | 11 |  | 73 | 54 | 36 | 48 | 54 |  | 1 | 4 | 1 |  |  |
| Ships and places |  |  | 1 |  | 1 |  |  |  | 2 | 2 |  | 47 | 62 | 19 | 51 | 13 | 1 |
| Plays |  | 5 | 19 |  | 2 | 2 | 7 |  |  | 3 | 2 | 8 | 6 | 6 | 4 | 8 | 45 |
| Objectives |  |  |  |  |  | 50 |  |  |  |  |  |  | 1 |  |  |  |  |
| Reach |  |  |  |  | 1 |  | 2 |  |  |  |  | 2 |  | 3 | 1 |  |  |
| Game | 21 |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |  |

689 of the 849 live rows change their `group` string (Duels → Jedi & Sith counts as a change). 160 keep it.

---

## 3. Placement rules (apply in this order; the first rule that matches wins)

The rules for future rows are also how this table was built:

1. **Objectives**: the moment is an objective flipping, a Jedi Test (completed, failed or suspended), or something driven by an objective's own game text (probing a Hidden Base, Or Be Destroyed's retrieval, the Take Your Father's Place duel, I Shall Enjoy Watching You Die).
2. **Game**: the moment is the end of the game, a season count, or deck setup (starting credits).
3. **Podracing & Sabacc**: a Podrace, a sabacc hand or a wager.
4. **Jedi & Sith**: a duel (any kind), lightsaber combat, Darth Maul's Demise, Force Lightning, the choke of Darth Vader, Dark Lord Of The Sith, crossing to the other side, I Am Your Father, or the Jedi Council count.
5. **Jabba's Palace**: needs Jabba, a Jabba's Palace site (Audience Chamber, Dungeon, Rancor Pit…), the Rancor or the Sarlacc. Exception: rows that rule 1 already took (Court Of The Vile Gangster / I Shall Enjoy Watching You Die stay in Objectives).
6. **Weapons & Devices**: a character, artillery or ground-vehicle weapon (hits, misses, explodes, fires, captures), a weapon-cancel (Obi-Wan's Journal), or a device being used or carried (armor, backpack, Hypo, Restraining Bolt, Program Trap, Bacta Tank, Bionic Hand…). **These don't count:** weapons that fire at starships, and devices on starships (rules 8–9).
7. **Vehicles**: about a vehicle (walker, speeder, skiff, sandcrawler, T-16, creature vehicles such as banthas, Fambaa and Eopie) or Trample, including vehicle battles, vehicle counts, buying or selling a vehicle, and "starship or vehicle" rows on the ground.
8. **Starfighters**: about a starfighter class, squadron, starfighter pilot or pilot power bonus, Attack Run, Tallon Roll, or a starfighter-specific interrupt.
9. **Capital Ships & Space**: any other starship, space or fleet row: capital ships, starship weapons, asteroids, Kessel and Rycar's runs, tractor beams, Death Star II sector, devices on starships.
10. **Locations**: about a system or site as such (control, occupy, convert, collapse, rotate, deploy locations, blow away), or needs a specific named system or site (including Force drains or generation at a named location).
11. **Force**: Force drain, retrieval, activation, Force Pile, or a card whose effect is Force loss (Imbalance, insert cards, It Could Be Worse…).
12. **Captives & Creatures**: a character is captured, escorted, released or rescued, frozen, eaten (by any creature), made missing, Disarmed, placed out of play, or has a bounty resolve; or a creature is defeated.
13. **Characters**: needs one specific **unique** character, or a named set of them (one may be an alternative: "Your Weequay Marksman or your IG-88"), or a character stat (power, landspeed, politics, Senate majority). Non-unique character cards (Weequay Hunter, Bothan Spy, Tusken Scavengers, Coruscant Guard) follow their species or profession (rules 14–15).
14. **Species**: counts or needs characters of a species (or several species), with no specific named card required.
15. **Professions & Droids**: counts or needs a profession or keyword (trooper, scout, smuggler, bounty hunter, spy, admiral, musician, gas miner…) or droids, including Undercover spies.
16. **Battle**: battle outcome, battle destiny, battle damage, attrition, reacts, number of battles, excluding or cancelling battle.
17. **Interrupts & Effects**: anything left about how cards are played (counts of Interrupts or Effects, cancel by Sense or Alter, grab, retarget, peek, steal across sides, hand size, Defensive Shields, Utinni Effects, combo-card counts).

Tie-breaks:
- A row that names both a character and a species goes to **Characters** only if no species alone can satisfy it. Example: "Your Myo or Abyssins" → Species.
- A row about a card that *does* X goes where X belongs. Example: "Your Collision! makes an opponent lose a starship" → Capital Ships & Space, not Interrupts & Effects.

### 3a. Counts by side (live rows)

See the table in §2 (Generic / Light / Dark / Points columns).

### 3b. Full assignment of every live row (849), sorted by proposed section, then name

"(same)" means the group string does not change.

| Proposed | id | Name | Side | Current group |
|---|---|---|---|---|
| Game | `a-jedi-craves-not-these-things` | A Jedi Craves Not These Things | G | Game (same) |
| Game | `a-long-time-ago` | A Long Time Ago | G | Game (same) |
| Game | `according-to-my-design` | According To My Design | G | Game (same) |
| Game | `everything-is-proceeding-as-i-have-foreseen` | Everything Is Proceeding As I Have Foreseen | G | Game (same) |
| Game | `i-have-the-high-ground` | I Have The High Ground | G | Game (same) |
| Game | `no-match-for-a-good-blaster` | No Match For A Good Blaster | G | Game (same) |
| Game | `not-a-scratch` | Not A Scratch | G | Game (same) |
| Game | `point-five-past-lightspeed` | Point Five Past Lightspeed | G | Game (same) |
| Game | `quicker-easier-more-seductive` | Quicker, Easier, More Seductive | G | Game (same) |
| Game | `return-of-the-jedi` | Return Of The Jedi | G | Game (same) |
| Game | `running-on-empty` | Running On Empty | G | Game (same) |
| Game | `shell-hold-together` | She'll Hold Together | G | Game (same) |
| Game | `ten-games` | Ten Games | G | Game (same) |
| Game | `that-is-why-you-fail` | That Is Why You Fail | G | Game (same) |
| Game | `the-empire-strikes-back` | The Empire Strikes Back | G | Game (same) |
| Game | `theres-always-a-bigger-fish` | There's Always A Bigger Fish | G | Game (same) |
| Game | `unbeaten` | Unbeaten | G | Game (same) |
| Game | `were-doomed` | We're Doomed | G | Game (same) |
| Game | `you-underestimate-my-power` | You Underestimate My Power | G | Game (same) |
| Game | `your-lack-of-vision` | Your Lack Of Vision | G | Game (same) |
| Game | `your-overconfidence-is-your-weakness` | Your Overconfidence Is Your Weakness | G | Game (same) |
| Battle | `admirals-command` | Admiral's Command | G | Battle (same) |
| Battle | `aggressive-negotiations` | Aggressive Negotiations | G | Battle (same) |
| Battle | `combined-operations` | Combined Operations | G | Battle (same) |
| Battle | `dont-get-cocky` | Don't Get Cocky | G | Battle (same) |
| Battle | `eject` | Eject | G | Battle (same) |
| Battle | `expendable` | Expendable | G | Battle (same) |
| Battle | `feint` | Feint | G | Battle (same) |
| Battle | `fire-everything` | Fire Everything | L | Battle (same) |
| Battle | `four-battles` | Four Battles | G | Battle (same) |
| Battle | `full-response` | Full Response | G | Plays |
| Battle | `got-him` | Got Him! | G | Battle (same) |
| Battle | `he-can-go-about-his-business` | He Can Go About His Business | G | Battle (same) |
| Battle | `i-cant-shake-him` | I Can't Shake Him | G | Battle (same) |
| Battle | `i-have-you-now` | I Have You Now | G | Battle (same) |
| Battle | `im-hit` | I'm Hit! | G | Battle (same) |
| Battle | `ive-got-a-problem-here` | I've Got A Problem Here | G | Battle (same) |
| Battle | `in-force` | In Force | G | Battle (same) |
| Battle | `incoming` | Incoming | G | Plays |
| Battle | `intensify-forward-firepower` | Intensify Forward Firepower | G | Battle (same) |
| Battle | `loaded-cube` | Loaded Cube | D | People |
| Battle | `loyal-beast` | Loyal Beast | G | Plays |
| Battle | `most-impressive` | Most Impressive | G | Battle (same) |
| Battle | `no-ability` | No Ability | G | Battle (same) |
| Battle | `not-this-fight` | Not This Fight | G | Force |
| Battle | `pinned-down` | Pinned Down | G | Battle (same) |
| Battle | `powerless` | Powerless | G | Battle (same) |
| Battle | `prepare-your-troops` | Prepare Your Troops | G | Battle (same) |
| Battle | `seven` | Seven | G | Battle (same) |
| Battle | `single-file-to-hide-their-numbers` | Single File, To Hide Their Numbers | D | Battle (same) |
| Battle | `spared` | Spared | G | Plays |
| Battle | `the-force-is-strong-with-this-one` | The Force Is Strong With This One | G | Battle (same) |
| Battle | `their-seven` | Their Seven | G | Battle (same) |
| Battle | `there-is-no-luck` | There Is No Luck | G | Battle (same) |
| Battle | `they-had-none` | They Had None | G | Battle (same) |
| Battle | `they-reacted` | They Reacted | G | Plays |
| Battle | `three-battles` | Three Battles | G | Battle (same) |
| Battle | `well-earned-command` | Well-earned Command | D | Battle (same) |
| Battle | `you-can-go-about-your-business` | You Can Go About Your Business | G | Battle (same) |
| Weapons & Devices | `all-troops-will-debark-for-ground-assault` | All Troops Will Debark For Ground Assault | G | Plays |
| Weapons & Devices | `always-in-motion-is-the-future` | Always In Motion Is The Future | G | Plays |
| Weapons & Devices | `ambulatory-power-generator` | Ambulatory Power Generator | G | Battle |
| Weapons & Devices | `an-accident-occurs` | An Accident Occurs | G | Battle |
| Weapons & Devices | `and-now-your-highness` | And Now, Your Highness | D | Plays |
| Weapons & Devices | `as-you-wish` | As You Wish | D | Battle |
| Weapons & Devices | `backseat-driver` | Backseat Driver | L | Plays |
| Weapons & Devices | `bad-aim` | Bad Aim | G | Battle |
| Weapons & Devices | `bens-journal` | Ben's Journal | L | Battle |
| Weapons & Devices | `big-game-hunter` | Big Game Hunter | G | Battle |
| Weapons & Devices | `blast-him` | Blast Him! | G | Battle |
| Weapons & Devices | `blast-it` | Blast It! | G | Battle |
| Weapons & Devices | `blasted` | Blasted | G | Battle |
| Weapons & Devices | `booby-trapped` | Booby-Trapped | L | Plays |
| Weapons & Devices | `booma` | Booma | L | Battle |
| Weapons & Devices | `boushhs-disguise` | Boushh's Disguise | L | Battle |
| Weapons & Devices | `bowcaster` | Bowcaster | L | People |
| Weapons & Devices | `concentrate-all-fire` | Concentrate All Fire | G | Battle |
| Weapons & Devices | `defending-the-power-generators` | Defending The Power Generators | L | Battle |
| Weapons & Devices | `energy-shell` | Energy Shell | D | Battle |
| Weapons & Devices | `fire-at-will` | Fire At Will | G | Plays |
| Weapons & Devices | `fire-in-the-hold` | Fire In The Hold | L | Plays |
| Weapons & Devices | `fire-in-the-hole` | Fire In The Hole | G | Battle |
| Weapons & Devices | `firing-from-the-trenches` | Firing From The Trenches | L | Battle |
| Weapons & Devices | `fully-charged` | Fully Charged | G | Battle |
| Weapons & Devices | `gall-garrison` | Gall Garrison | D | Battle |
| Weapons & Devices | `glider-attack` | Glider Attack | L | Battle |
| Weapons & Devices | `good-as-new` | Good As New | L | Plays |
| Weapons & Devices | `good-shot-janson` | Good Shot, Janson! | L | Ships and places |
| Weapons & Devices | `he-will-be-a-jedi-i-promise` | He Will Be A Jedi, I Promise | G | Plays |
| Weapons & Devices | `hero-of-a-thousand-devices` | Hero Of A Thousand Devices | G | Plays |
| Weapons & Devices | `hidden-weapons` | Hidden Weapons | G | Battle |
| Weapons & Devices | `hokey-religions-and-ancient-weapons` | Hokey Religions And Ancient Weapons | G | Battle |
| Weapons & Devices | `ill-take-that-one` | I'll Take That One | G | Plays |
| Weapons & Devices | `interrogated` | Interrogated | L | Plays |
| Weapons & Devices | `into-the-sandcrawler` | Into The Sandcrawler | G | Plays |
| Weapons & Devices | `knocked-away` | Knocked Away | D | People |
| Weapons & Devices | `let-go-your-conscious-self` | Let Go Your Conscious Self | G | Battle |
| Weapons & Devices | `lobots-implant` | Lobot's Implant | L | Plays |
| Weapons & Devices | `lost-in-the-blast` | Lost In The Blast | L | Battle |
| Weapons & Devices | `minefield` | Minefield | G | Battle |
| Weapons & Devices | `missed-me` | Missed Me | G | Battle |
| Weapons & Devices | `new-hand` | New Hand | L | Plays |
| Weapons & Devices | `no-disintegrations` | No Disintegrations | G | Battle |
| Weapons & Devices | `operate` | Operate | G | Battle |
| Weapons & Devices | `out-of-the-sky` | Out Of The Sky | D | Battle |
| Weapons & Devices | `repeating-fire` | Repeating Fire | L | Battle |
| Weapons & Devices | `rigged-to-blow` | Rigged To Blow | D | Plays |
| Weapons & Devices | `sharpshooter` | Sharpshooter | G | Battle |
| Weapons & Devices | `somebody-has-to-save-our-skins` | Somebody Has To Save Our Skins | L | Battle |
| Weapons & Devices | `spoils-of-yavin` | Spoils Of Yavin | D | Plays |
| Weapons & Devices | `stun-setting` | Stun Setting | G | Battle |
| Weapons & Devices | `sucked-up` | Sucked Up | G | Plays |
| Weapons & Devices | `tail-gunner` | Tail Gunner | G | Battle |
| Weapons & Devices | `target-that-gun` | Target That Gun | G | Battle |
| Weapons & Devices | `the-eyes-of-the-empire` | The Eyes Of The Empire | D | Battle |
| Weapons & Devices | `theyre-lost` | They're Lost | G | Battle |
| Weapons & Devices | `this-is-the-way` | This Is The Way | D | Plays |
| Weapons & Devices | `too-accurate-for-sand-people` | Too Accurate For Sand People | D | Battle |
| Weapons & Devices | `two-sites-away` | Two Sites Away | D | Battle |
| Weapons & Devices | `watch-yourself` | Watch Yourself | G | Battle |
| Weapons & Devices | `we-must-be-cautious` | We Must Be Cautious | G | Battle |
| Weapons & Devices | `yoto-yoto` | Yoto Yoto | D | Battle |
| Force | `atrocity` | Atrocity | G | Force (same) |
| Force | `begin-the-evacuation` | Begin The Evacuation | L | Force (same) |
| Force | `bled-dry` | Bled Dry | G | Force (same) |
| Force | `can-you-spare-a-credit` | Can You Spare A Credit? | G | Force (same) |
| Force | `consume-you-it-will` | Consume You It Will | G | Force (same) |
| Force | `curse-my-metal-body` | Curse My Metal Body | G | Force (same) |
| Force | `detention-block-aa-23` | Detention Block AA-23 | D | Force (same) |
| Force | `dont-underestimate-the-force` | Don't Underestimate The Force | G | Force (same) |
| Force | `drained-at-five` | Drained At Five | G | Force (same) |
| Force | `drained-at-six` | Drained At Six | G | Force (same) |
| Force | `drained-at-three` | Drained At Three | G | Force (same) |
| Force | `eight-drains` | Eight Drains | G | Force (same) |
| Force | `feel-the-force` | Feel The Force | G | Force (same) |
| Force | `five-locations` | Five Locations | G | Force (same) |
| Force | `fresh-supplies` | Fresh Supplies | L | Force (same) |
| Force | `help-me-obi-wan-kenobi` | Help Me, Obi-Wan Kenobi | L | Force (same) |
| Force | `i-felt-a-great-disturbance` | I Felt A Great Disturbance | G | Force (same) |
| Force | `imbalance` | Imbalance | D | Force (same) |
| Force | `imperial-purity` | Imperial Purity | D | Force (same) |
| Force | `it-could-be-worse` | It Could Be Worse | G | Force (same) |
| Force | `it-never-fired` | It Never Fired | G | Force (same) |
| Force | `it-soon-was` | It Soon Was | G | Force (same) |
| Force | `its-a-trap` | It's A Trap! | L | Force (same) |
| Force | `its-going-to-cost-you-something-extra` | It's Going To Cost You Something Extra | G | Force (same) |
| Force | `its-not-my-fault` | It's Not My Fault! | G | Force (same) |
| Force | `its-operational` | It's Operational! | D | Force (same) |
| Force | `its-worse` | It's Worse | G | Force (same) |
| Force | `its-energy-surrounds-us` | Its Energy Surrounds Us | G | Force (same) |
| Force | `lost-in-the-shuffle` | Lost In The Shuffle | G | Force (same) |
| Force | `luminous-beings-are-we` | Luminous Beings Are We | G | Force (same) |
| Force | `millions-of-voices` | Millions Of Voices | G | Force (same) |
| Force | `never-for-attack` | Never For Attack | G | Force (same) |
| Force | `numbers` | Numbers | G | Force (same) |
| Force | `only-one-more-season` | Only One More Season | L | People |
| Force | `reinforcements` | Reinforcements | G | Force (same) |
| Force | `credits-will-do-fine` | Saving Up | G | Force (same) |
| Force | `sent-to-the-spice-mines` | Sent To The Spice Mines | D | Force (same) |
| Force | `six-locations` | Six Locations | G | Force (same) |
| Force | `smashed-into-who-knows-what` | Smashed Into Who-Knows-What | L | Force (same) |
| Force | `strong-am-i-with-the-force` | Strong Am I With The Force | G | Force (same) |
| Force | `suddenly-silenced` | Suddenly Silenced | G | Force (same) |
| Force | `tatooine-is-sparsely-populated` | Tatooine Is Sparsely Populated | G | Force (same) |
| Force | `the-broadcast` | The Broadcast | G | Force (same) |
| Force | `the-dark-side-are-they` | The Dark Side Are They | G | Force (same) |
| Force | `the-first-transport-is-away` | The First Transport Is Away! | L | Force (same) |
| Force | `the-force-will-be-with-you-always` | The Force Will Be With You, Always | G | Force (same) |
| Force | `the-possibility` | The Possibility | G | Force (same) |
| Force | `the-power-of-the-force` | The Power Of The Force | G | Force (same) |
| Force | `the-stolen-data-tapes` | The Stolen Data Tapes | G | Force (same) |
| Force | `three-locations` | Three Locations | G | Force (same) |
| Force | `tibanna-gas-mining` | Tibanna Gas Mining | D | Force (same) |
| Force | `too-many-of-them` | Too Many Of Them | G | Force (same) |
| Force | `top-of-the-class` | Top Of The Class | D | Force (same) |
| Force | `weve-been-ambushed` | We've Been Ambushed | G | Force (same) |
| Force | `weve-spotted-imperial-walkers` | We've Spotted Imperial Walkers | L | Force (same) |
| Force | `you-may-start-your-landing` | You May Start Your Landing | D | Force (same) |
| Force | `youre-my-only-hope` | You're My Only Hope | L | Force (same) |
| Force | `your-powers-are-weak-old-man` | Your Powers Are Weak, Old Man | G | Force (same) |
| Force | `your-sad-devotion` | Your Sad Devotion | G | Force (same) |
| Jedi & Sith | `behind-the-laser-gates` | Behind The Laser Gates | G | Ships and places |
| Jedi & Sith | `father-please` | Father, Please! | G | People |
| Jedi & Sith | `fear-is-my-ally` | Fear Is My Ally | D | Duels and Lightsaber Combat |
| Jedi & Sith | `full-of-surprises` | Full of Surprises | L | Duels and Lightsaber Combat |
| Jedi & Sith | `higher-total` | Higher Total | G | Duels and Lightsaber Combat |
| Jedi & Sith | `i-find-your-lack-of-faith-disturbing` | I Find Your Lack Of Faith Disturbing | G | People |
| Jedi & Sith | `it-is-your-destiny` | It Is Your Destiny | D | People |
| Jedi & Sith | `lowest-total` | Lowest Total | G | Duels and Lightsaber Combat |
| Jedi & Sith | `maul-strikes` | Maul Strikes | G | Duels and Lightsaber Combat |
| Jedi & Sith | `more-powerful-than-you-can-imagine` | More Powerful Than You Can Imagine | L | Duels and Lightsaber Combat |
| Jedi & Sith | `no-match-for-a-sith` | No Match For A Sith | G | Duels and Lightsaber Combat |
| Jedi & Sith | `noooooooooooo` | NOOOOOOOOOOOO! | L | People |
| Jedi & Sith | `now-i-am-the-master` | Now I Am the Master | D | Duels and Lightsaber Combat |
| Jedi & Sith | `obi-wan-has-taught-you-well` | Obi-Wan Has Taught You Well | D | Duels and Lightsaber Combat |
| Jedi & Sith | `only-a-master-of-evil` | Only A Master Of Evil | G | Reach |
| Jedi & Sith | `search-your-feelings` | Search Your Feelings | D | People |
| Jedi & Sith | `tell-your-sister` | Tell Your Sister | D | People |
| Jedi & Sith | `thats-not-true-thats-impossible` | That's Not True! That's Impossible! | L | People |
| Jedi & Sith | `the-chosen-one` | The Chosen One | G | Duels and Lightsaber Combat |
| Jedi & Sith | `the-council` | The Council | G | Plays |
| Jedi & Sith | `the-difference-is-5` | The Difference Is 5 | G | Duels and Lightsaber Combat |
| Jedi & Sith | `their-council` | Their Council | G | Plays |
| Jedi & Sith | `full-power-of-the-dark-side` | Unlimited Power! | G | People |
| Jedi & Sith | `you-were-right` | You Were Right | L | People |
| Jedi & Sith | `you-will-be-destroyed` | You Will Be Destroyed | G | People |
| Jedi & Sith | `your-focus-determines-your-reality` | Your Focus Determines Your Reality | L | Duels and Lightsaber Combat |
| Jedi & Sith | `hkk` | —Hkk! | G | People |
| Objectives | `at-last-we-will-have-revenge` | At Last We Will Have Revenge | D | Objectives (same) |
| Objectives | `carbon-chamber-testing` | Carbon Chamber Testing | D | Objectives (same) |
| Objectives | `court-of-the-vile-gangster` | Court Of The Vile Gangster | D | Objectives (same) |
| Objectives | `duel-of-the-fates` | Duel Of The Fates | L | Objectives (same) |
| Objectives | `endor-operations` | Endor Operations | D | Objectives (same) |
| Objectives | `failure-at-the-cave` | Failure At The Cave | D | Plays |
| Objectives | `fearless-and-inventive` | Fearless And Inventive | D | Objectives (same) |
| Objectives | `flows-from-the-force` | Flows From The Force | L | Objectives (same) |
| Objectives | `free-us-or-die` | Free Us Or Die | L | Objectives (same) |
| Objectives | `garrison-destroyed` | Garrison Destroyed | L | Objectives (same) |
| Objectives | `hunt-down-and-destroy-the-jedi` | Hunt Down And Destroy The Jedi | D | Objectives (same) |
| Objectives | `i-am-a-jedi` | I Am A Jedi | L | Objectives (same) |
| Objectives | `i-can-save-him` | I Can Save Him | L | Objectives (same) |
| Objectives | `i-will-make-it-legal` | I Will Make It Legal | D | Objectives (same) |
| Objectives | `ill-never-turn-to-the-dark-side` | I'll Never Turn To The Dark Side | L | Objectives (same) |
| Objectives | `im-sure-skywalker-is-with-them` | I'm Sure Skywalker Is With Them | L | Objectives (same) |
| Objectives | `imperial-occupation` | Imperial Occupation | D | Objectives (same) |
| Objectives | `in-complete-control` | In Complete Control | D | Objectives (same) |
| Objectives | `independent-operation` | Independent Operation | L | Objectives (same) |
| Objectives | `into-the-pit` | Into The Pit | D | Objectives (same) |
| Objectives | `isb-operations` | ISB Operations | D | Objectives (same) |
| Objectives | `size-matters-not` | It Is The Future You See | L | Objectives (same) |
| Objectives | `judge-me-by-my-size-do-you` | Judge Me By My Size, Do You? | L | Objectives (same) |
| Objectives | `liberation` | Liberation | L | Objectives (same) |
| Objectives | `more-dangerous-than-you-realize` | More Dangerous Than You Realize | L | Objectives (same) |
| Objectives | `must-not-become-a-jedi` | Must Not Become a Jedi | D | Objectives (same) |
| Objectives | `no-love-for-the-empire` | No Love For The Empire | L | Objectives (same) |
| Objectives | `one-in-a-million` | One In A Million | L | Objectives (same) |
| Objectives | `one-of-our-own` | One Of Our Own | G | Objectives (same) |
| Objectives | `only-what-you-take-with-you` | Only What You Take With You | L | Objectives (same) |
| Objectives | `or-be-destroyed` | Or Be Destroyed | L | Objectives (same) |
| Objectives | `ralltiir-operations` | Ralltiir Operations | D | Objectives (same) |
| Objectives | `sanity-and-compassion` | Sanity And Compassion | L | Objectives (same) |
| Objectives | `save-you-it-can` | Save You It Can | L | Objectives (same) |
| Objectives | `sometimes-i-amaze-even-myself` | Sometimes I Amaze Even Myself | L | Objectives (same) |
| Objectives | `systems-will-slip-through-your-fingers` | Systems Will Slip Through Your Fingers | L | Objectives (same) |
| Objectives | `take-your-fathers-place` | Take Your Father's Place | D | Objectives (same) |
| Objectives | `the-ultimate-power-in-the-universe` | The Ultimate Power In The Universe | D | Objectives (same) |
| Objectives | `there-is-another` | There Is Another | L | Objectives (same) |
| Objectives | `they-will-be-lost-and-confused` | They Will Be Lost And Confused | L | Objectives (same) |
| Objectives | `this-deal-is-getting-worse-all-the-time-ds` | This Deal Is Getting Worse All The Time | D | Objectives (same) |
| Objectives | `this-place-can-be-a-little-rough` | This Place Can Be A Little Rough | L | Objectives (same) |
| Objectives | `vengeance-of-the-dark-prince` | Vengeance Of The Dark Prince | D | Objectives (same) |
| Objectives | `wars-not-make-one-great` | Wars Not Make One Great | L | Objectives (same) |
| Objectives | `we-have-a-visual` | We Have A Visual | D | Objectives (same) |
| Objectives | `we-have-thousands-of-probe-droids` | We Have Thousands Of Probe Droids | D | Objectives (same) |
| Objectives | `well-need-a-new-one` | We'll Need A New One | L | Objectives (same) |
| Objectives | `whats-in-there` | What's In There? | L | Plays |
| Objectives | `where-is-the-rebel-base` | Where Is The Rebel Base? | D | Objectives (same) |
| Objectives | `youre-a-slave` | You're A Slave? | D | Objectives (same) |
| Objectives | `young-fool` | Young Fool | D | Objectives (same) |
| Objectives | `your-feeble-skills-are-no-match-for-the-power-of-the-dark-side` | Your Feeble Skills Are No Match For The Power Of The Dark Side | D | Objectives (same) |
| Characters | `a-bet-against-watto` | A Bet Against Watto | L | People |
| Characters | `a-prize-for-the-emperor` | A Prize For The Emperor | L | People |
| Characters | `a-sharp-legal-mind` | A Sharp Legal Mind | D | People |
| Characters | `a-vote-of-no-confidence` | A Vote Of No Confidence | G | Plays |
| Characters | `a-warrior-after-all` | A Warrior After All | D | People |
| Characters | `ah-hahahahaha` | Ah-hahahahaha! | D | People |
| Characters | `always-two-there-are` | Always Two There Are | D | People |
| Characters | `answering-the-call` | Answering The Call | L | People |
| Characters | `apology-accepted-captain-needa` | Apology Accepted, Captain Needa | G | People |
| Characters | `attention-this-is-lando-calrissian` | Attention! This Is Lando Calrissian | G | People |
| Characters | `avoided-by-pilots` | Avoided By Pilots | G | People |
| Characters | `bad-tempered` | Bad Tempered | D | People |
| Characters | `bodyguard` | Bodyguard | D | People |
| Characters | `cantina-regular` | Cantina Regular | D | People |
| Characters | `charming-to-the-last` | Charming To The Last | G | People |
| Characters | `combat-the-subjugation` | Combat The Subjugation | L | People |
| Characters | `coming-aunt-beru` | Coming, Aunt Beru | D | People |
| Characters | `curiosity-in-other-aliens` | Curiosity In Other Aliens | L | People |
| Characters | `death-star-council` | Death Star Council | D | People |
| Characters | `desperate-to-escape` | Desperate To Escape | L | People |
| Characters | `droid-bounty-hunters` | Droid Bounty Hunters | D | People |
| Characters | `duros-navigator` | Duros Navigator | L | People |
| Characters | `efficient-organizers` | Efficient Organizers | L | People |
| Characters | `emperors-royal-guard` | Emperor's Royal Guard | D | People |
| Characters | `exceptional-sensory-skills` | Exceptional Sensory Skills | L | People |
| Characters | `fond-of-making-things-explode` | Fond Of Making Things Explode | D | People |
| Characters | `fortune-teller` | Fortune Teller | L | People |
| Characters | `galactic-dance` | Galactic Dance | G | People |
| Characters | `going-somewhere-solo` | Going Somewhere, Solo? | G | People |
| Characters | `hes-the-brains-sweetheart` | He's The Brains, Sweetheart | L | People |
| Characters | `head-hunter` | Head Hunter | D | People |
| Characters | `i-have-felt-him` | I Have Felt Him | D | Battle |
| Characters | `i-have-the-death-sentence-on-twelve-systems` | I Have The Death Sentence On Twelve Systems | D | People |
| Characters | `i-take-full-responsibility` | I Take Full Responsibility | D | People |
| Characters | `jam-session` | Jam Session | L | People |
| Characters | `kickback` | Kickback | D | People |
| Characters | `klaatu-barada-nikto` | Klaatu Barada Nikto | D | People |
| Characters | `known-for-his-patience` | Known For His Patience | L | People |
| Characters | `landspeed-3` | Landspeed 3 | G | Reach |
| Characters | `last-call` | Last Call | L | People |
| Characters | `lucky-guess` | Lucky Guess | L | People |
| Characters | `majority` | Majority | G | Plays |
| Characters | `marksman` | Marksman | D | People |
| Characters | `mindscan` | Mindscan | G | People |
| Characters | `mos-eisley-alien-community` | Mos Eisley Alien Community | G | People |
| Characters | `new-acquisitions` | New Acquisitions | D | People |
| Characters | `nightlilly` | Nightlilly | D | People |
| Characters | `not-on-the-guest-list` | Not On The Guest List | G | People |
| Characters | `often-tries-to-lick-passersby` | Often Tries To Lick Passersby | L | People |
| Characters | `order-in-the-senate` | Order In The Senate | L | People |
| Characters | `outdrawn` | Outdrawn | L | People |
| Characters | `poison-stinger` | Poison Stinger | L | People |
| Characters | `rennek` | Rennek | G | Plays |
| Characters | `salt-consumption` | Salt Consumption | D | People |
| Characters | `sentry-duty` | Sentry Duty | G | Plays |
| Characters | `shady-past` | Shady Past | D | People |
| Characters | `street-corner-market` | Street-Corner Market | D | People |
| Characters | `strike-logistics` | Strike Logistics | L | People |
| Characters | `terrifying-scream` | Terrifying Scream | D | People |
| Characters | `the-emperors-council` | The Emperor's Council | D | People |
| Characters | `the-emperors-prize` | The Emperor's Prize | D | People |
| Characters | `the-heroes-of-yavin` | The Heroes Of Yavin | L | People |
| Characters | `the-imperial-ruling-council` | The Imperial Ruling Council | D | People |
| Characters | `the-negotiations-were-short` | The Negotiations Were Short | L | People |
| Characters | `the-next-write-off` | The Next Write-Off | D | People |
| Characters | `the-queens-decoy` | The Queen's Decoy | L | People |
| Characters | `the-true-rulers-of-the-republic` | The True Rulers Of The Republic | G | Plays |
| Characters | `this-bickering-is-pointless` | This Bickering Is Pointless | D | People |
| Characters | `this-is-my-decoy` | This Is My Decoy | L | People |
| Characters | `tortured-artist` | Tortured Artist | L | People |
| Characters | `true-motivations` | True Motivations | L | People |
| Characters | `twenty-power` | Twenty Power | G | Reach |
| Characters | `two-is-enough` | Two Is Enough | L | People |
| Characters | `vul-tazaene` | Vul Tazaene | G | Plays |
| Characters | `vul-tazaene-superstar` | Vul Tazaene: Superstar | G | Plays |
| Characters | `waiting-for-you` | Waiting For You | G | People |
| Characters | `we-dont-serve-their-kind-here` | We Don't Serve Their Kind Here | D | People |
| Characters | `we-seem-to-be-made-to-suffer` | We Seem To Be Made To Suffer | L | People |
| Characters | `weapon-training` | Weapon Training | L | People |
| Characters | `willing-to-steal-anything` | Willing To Steal Anything | D | People |
| Characters | `wings-of-jandoon` | Wings Of Jandoon | L | People |
| Characters | `wipe-them-out-all-of-them` | Wipe Them Out, All Of Them | D | People |
| Characters | `yeah-i-said-closer` | Yeah, I Said Closer! | L | People |
| Species | `alliance-of-many-worlds` | Alliance Of Many Worlds | G | People |
| Species | `an-offering-to-quay` | An Offering To Quay | D | People |
| Species | `avenge-the-invasion` | Avenge The Invasion | L | People |
| Species | `bothan-spynet` | Bothan SpyNet | L | People |
| Species | `bothawui` | Bothawui | L | People |
| Species | `cheap-manual-labor` | Cheap Manual Labor | D | People |
| Species | `corellian-brotherhood` | Corellian Brotherhood | G | People |
| Species | `exsqueeze-me` | Exsqueeze Me | L | People |
| Species | `friend-and-protector` | Friend And Protector | L | People |
| Species | `gamorrean-guards` | Gamorrean Guards | D | People |
| Species | `good-at-finding-missing-items` | Good At Finding Missing Items | G | People |
| Species | `guarded-by-his-cousin` | Guarded By His Cousin | L | People |
| Species | `gungans-no-dien-without-a-fight` | Gungans No Die'n Without A Fight | L | People |
| Species | `hammerhead` | Hammerhead | L | People |
| Species | `hero-of-the-dune-sea` | Hero Of The Dune Sea | G | People |
| Species | `jawa-siesta` | Jawa Siesta | G | People |
| Species | `kajainsanikto` | Kajain'sa'Nikto | D | People |
| Species | `kinyen` | Kinyen | G | People |
| Species | `kitonak-chorus` | Kitonak Chorus | L | People |
| Species | `klatooine` | Klatooine | G | People |
| Species | `laugh-it-up-fuzzball` | Laugh It Up, Fuzzball | L | People |
| Species | `let-the-wookiee-win` | Let The Wookiee Win | G | People |
| Species | `mad-about-me` | Mad About Me | G | People |
| Species | `many-bothans-died` | Many Bothans Died | L | People |
| Species | `mon-calamari-refugees` | Mon Calamari Refugees | L | People |
| Species | `monoc` | Monoc | D | People |
| Species | `muftak-and-kabe` | Muftak And Kabe | L | People |
| Species | `not-bad-for-a-little-furball` | Not Bad For A Little Furball | L | People |
| Species | `oota-goota-solo` | Oota Goota, Solo? | D | People |
| Species | `over-six-million-forms-of-communication` | Over Six Million Forms Of Communication | G | People |
| Species | `part-of-the-tribe` | Part Of The Tribe | L | People |
| Species | `resistance-fighters` | Resistance Fighters | L | People |
| Species | `salt-free` | Salt-Free | L | People |
| Species | `sand-people` | Sand People | D | People |
| Species | `scavenged` | Scavenged | D | People |
| Species | `scavengers` | Scavengers | G | People |
| Species | `scum-and-villainy` | Scum And Villainy | G | People |
| Species | `short-help-is-better-than-no-help` | Short Help Is Better Than No Help | L | People |
| Species | `single-file` | Single File | D | People |
| Species | `skiff-crew` | Skiff Crew | D | People |
| Species | `snaggletooth` | Snaggletooth | L | People |
| Species | `squid-heads` | Squid Heads | D | People |
| Species | `starfaring-explorers` | Starfaring Explorers | G | People |
| Species | `sticky-fingers` | Sticky Fingers | L | People |
| Species | `tbac-farmers` | T'bac Farmers | L | People |
| Species | `tdoshok` | T'doshok | D | People |
| Species | `trade-federation` | Trade Federation | D | People |
| Species | `utinni` | Utinni! | G | People |
| Species | `utinni-utinni` | Utinni! Utinni! | G | People |
| Species | `wesa-gotta-grand-army` | Wesa Gotta Grand Army | L | People |
| Species | `wolf-pack` | Wolf Pack | L | People |
| Species | `wookiee-strangle` | Wookiee Strangle | G | People |
| Species | `wretched-hive` | Wretched Hive | G | People |
| Species | `yub-nub` | Yub Nub | L | People |
| Jabba's Palace | `all-powerful-sarlacc` | All-Powerful Sarlacc | D | People |
| Jabba's Palace | `boscka` | Boscka! | D | People |
| Jabba's Palace | `combat-expert` | Combat Expert | L | People |
| Jabba's Palace | `dangerous-predator` | Dangerous Predator | L | People |
| Jabba's Palace | `die-wanna-wanga` | Die Wanna Wanga | D | People |
| Jabba's Palace | `embezzlement` | Embezzlement | L | People |
| Jabba's Palace | `favor-of-the-court` | Favor Of The Court | G | People |
| Jabba's Palace | `feeding-time` | Feeding Time | D | Ships and places |
| Jabba's Palace | `from-byss` | From Byss | D | People |
| Jabba's Palace | `gun-runners` | Gun Runners | D | People |
| Jabba's Palace | `hates-her-job` | Hates Her Job | L | People |
| Jabba's Palace | `he-doesnt-like-you` | He Doesn't Like You | D | People |
| Jabba's Palace | `herd-ship` | Herd Ship | L | People |
| Jabba's Palace | `bo-shuda` | His High Exaltedness | D | People |
| Jabba's Palace | `in-league-with-lady-valarian` | In League With Lady Valarian | D | People |
| Jabba's Palace | `jabbas-majordomo` | Jabba's Majordomo | D | People |
| Jabba's Palace | `jedi-rocks` | Jedi Rocks | G | People |
| Jabba's Palace | `juri-juice` | Juri Juice | L | People |
| Jabba's Palace | `lead-jizz-wailer` | Lead Jizz Wailer | L | People |
| Jabba's Palace | `malakili-weeps` | Malakili Weeps | D | People |
| Jabba's Palace | `moseps-assistant` | Mosep's Assistant | D | People |
| Jabba's Palace | `mysterious-and-secretive` | Mysterious And Secretive | L | People |
| Jabba's Palace | `notorious-sycophant` | Notorious Sycophant | D | People |
| Jabba's Palace | `oona-ah` | Oona, ah! Oooh la toova! | L | People |
| Jabba's Palace | `paid-very-well-by-jabba` | Paid Very Well By Jabba | L | People |
| Jabba's Palace | `palace-guards` | Palace Guards | D | People |
| Jabba's Palace | `raid-instigator` | Raid Instigator | D | People |
| Jabba's Palace | `rebel-courier` | Rebel Courier | L | People |
| Jabba's Palace | `regarded-as-whiners` | Regarded As Whiners | D | People |
| Jabba's Palace | `soon-you-will-learn-to-appreciate-me` | Soon You Will Learn To Appreciate Me | D | People |
| Jabba's Palace | `spice-trader` | Spice Trader | L | People |
| Jabba's Palace | `stand-guard-at-the-entrance` | Stand Guard At The Entrance | D | People |
| Jabba's Palace | `the-success-of-bossk` | The Success Of Bossk | D | People |
| Jabba's Palace | `there-will-be-no-bargain` | There Will Be No Bargain | L | People |
| Jabba's Palace | `this-bounty-hunter-is-my-kind-of-scum` | This Bounty Hunter Is My Kind Of Scum | D | Ships and places |
| Jabba's Palace | `thousand-year-lunch` | Thousand-Year Lunch | L | People |
| Jabba's Palace | `truly-loyal` | Truly Loyal | D | People |
| Jabba's Palace | `vapor` | Vapor | L | People |
| Professions & Droids | `a-substantial-reward` | A Substantial Reward | D | People |
| Professions & Droids | `aboard` | Aboard | G | Ships and places |
| Professions & Droids | `agents-in-the-field` | Agents In The Field | G | People |
| Professions & Droids | `an-entire-legion` | An Entire Legion | G | People |
| Professions & Droids | `as-clumsy-as-he-is-stupid` | As Clumsy As He Is Stupid | G | People |
| Professions & Droids | `blizzard-force` | Blizzard Force | D | People |
| Professions & Droids | `blown-cover` | Blown Cover | G | People |
| Professions & Droids | `break-cover` | Break Cover | G | People |
| Professions & Droids | `cantina-band` | Cantina Band | G | People |
| Professions & Droids | `commando-training` | Commando Training | L | People |
| Professions & Droids | `con-artists` | Con Artists | G | People |
| Professions & Droids | `contract-killers` | Contract Killers | D | People |
| Professions & Droids | `cooking-the-books` | Cooking The Books | G | People |
| Professions & Droids | `counter-espionage` | Counter-Espionage | L | People |
| Professions & Droids | `destroyers` | Destroyers! | D | People |
| Professions & Droids | `dont-act-so-surprised` | Don't Act So Surprised | G | People |
| Professions & Droids | `double-agents` | Double Agents | G | People |
| Professions & Droids | `fixit` | Fixit | G | People |
| Professions & Droids | `gonk` | Gonk! | G | People |
| Professions & Droids | `guard-duty` | Guard Duty | G | People |
| Professions & Droids | `guards-of-the-senate` | Guards Of The Senate | G | People |
| Professions & Droids | `hired-guns` | Hired Guns | G | People |
| Professions & Droids | `hold-the-line` | Hold The Line | G | People |
| Professions & Droids | `human-cyborg-relations` | Human-Cyborg Relations | G | People |
| Professions & Droids | `imperial-admiralty` | Imperial Admiralty | D | People |
| Professions & Droids | `intelligence-network` | Intelligence Network | G | People |
| Professions & Droids | `into-the-trenches` | Into The Trenches | L | People |
| Professions & Droids | `lapti-nek` | Lapti Nek | G | People |
| Professions & Droids | `move-along` | Move Along | D | People |
| Professions & Droids | `on-the-double` | On The Double | G | People |
| Professions & Droids | `paired-with-a-veteran` | Paired With A Veteran | G | People |
| Professions & Droids | `power-converters` | Power Converters | L | People |
| Professions & Droids | `roger-roger` | Roger, Roger | D | People |
| Professions & Droids | `scoundrels` | Scoundrels | G | People |
| Professions & Droids | `scout-patrol` | Scout Patrol | G | People |
| Professions & Droids | `see-if-you-cant-lock-it-down` | See If You Can't Lock It Down | G | People |
| Professions & Droids | `senate-guard` | Senate Guard | G | People |
| Professions & Droids | `send-a-detachment-down` | Send A Detachment Down | G | Battle |
| Professions & Droids | `shoot-first` | Shoot First | L | Plays |
| Professions & Droids | `smugglers-shortcut` | Smuggler's Shortcut | L | Plays |
| Professions & Droids | `spare-parts` | Spare Parts | G | People |
| Professions & Droids | `sworn-protectors` | Sworn Protectors | D | People |
| Professions & Droids | `table-stakes` | Table Stakes | G | People |
| Professions & Droids | `taxation` | Taxation | D | People |
| Professions & Droids | `the-bounty-hunter-we-ran-into-on-ord-mantell` | The Bounty Hunter We Ran Into On Ord Mantell | D | Ships and places |
| Professions & Droids | `the-chain-of-command` | The Chain Of Command | G | People |
| Professions & Droids | `tibanna-gas` | Tibanna Gas | G | People |
| Professions & Droids | `trooper-charge` | Trooper Charge | D | Battle |
| Professions & Droids | `undercover` | Undercover | G | People |
| Professions & Droids | `we-are-brave-your-highness` | We Are Brave, Your Highness | L | People |
| Professions & Droids | `why-arent-you-at-your-post` | Why Aren't You At Your Post? | D | People |
| Professions & Droids | `willrow-hood` | Willrow Hood | G | People |
| Professions & Droids | `wing-guard` | Wing Guard | G | People |
| Professions & Droids | `you-have-failed-me-for-the-last-time` | You Have Failed Me For The Last Time | G | People |
| Professions & Droids | `your-droids-theyll-have-to-wait-outside` | Your Droids, They'll Have To Wait Outside | G | Plays |
| Captives & Creatures | `a-traitor` | A Traitor | G | People |
| Captives & Creatures | `aacccck` | Aacccck! | D | People |
| Captives & Creatures | `amidala-captured` | Amidala Captured | G | People |
| Captives & Creatures | `bring-me-solo-and-the-wookiee` | Bring Me Solo And The Wookiee | D | People |
| Captives & Creatures | `captive-fury` | Captive Fury | G | People |
| Captives & Creatures | `caught-in-the-rocks` | Caught In The Rocks | G | People |
| Captives & Creatures | `cut-them-loose` | Cut Them Loose | L | People |
| Captives & Creatures | `disarmed` | Disarmed | G | People |
| Captives & Creatures | `dragon-bones` | Dragon Bones | G | People |
| Captives & Creatures | `eaten` | Eaten | G | People |
| Captives & Creatures | `eaten-by-the-snake` | Eaten By The Snake | G | People |
| Captives & Creatures | `first-chance-to-escape` | First Chance to Escape | L | People |
| Captives & Creatures | `five-captives` | Five Captives | G | People |
| Captives & Creatures | `five-of-yours` | Five Of Yours | G | People |
| Captives & Creatures | `gone` | Gone | G | People |
| Captives & Creatures | `hanging-in-the-wampa-cave` | Hanging In The Wampa Cave | D | People |
| Captives & Creatures | `hes-all-yours-bounty-hunter` | He's All Yours, Bounty Hunter | G | People |
| Captives & Creatures | `hes-no-good-to-me-dead` | He's No Good to Me Dead | D | People |
| Captives & Creatures | `human-shield` | Human Shield | G | People |
| Captives & Creatures | `hunt-in-packs` | Hunt In Packs | D | People |
| Captives & Creatures | `i-feel-terrible` | I Feel Terrible | L | Plays |
| Captives & Creatures | `i-know` | I Know | L | People |
| Captives & Creatures | `i-want-them-alive` | I Want Them Alive | D | People |
| Captives & Creatures | `ill-see-you-in-hell` | I'll See You In Hell | G | People |
| Captives & Creatures | `im-here-to-rescue-you` | I'm Here To Rescue You | L | People |
| Captives & Creatures | `in-front` | In Front | G | People |
| Captives & Creatures | `into-the-dungeon` | Into The Dungeon | D | People |
| Captives & Creatures | `left-out-in-the-cold` | Left Out In The Cold | G | People |
| Captives & Creatures | `leia-hear-me` | Leia, Hear Me | G | People |
| Captives & Creatures | `lost-in-the-jundland` | Lost In The Jundland | G | People |
| Captives & Creatures | `negola-dewaghi-wooldugger` | Negola Dewaghi Wooldugger | G | People |
| Captives & Creatures | `no-longer-on-the-table` | No Longer On The Table | G | People |
| Captives & Creatures | `no-warning` | No Warning | G | People |
| Captives & Creatures | `nobody-knows-where-he-is` | Nobody Knows Where He Is | G | People |
| Captives & Creatures | `now-young-skywalker-you-will-die` | Now, Young Skywalker, You Will Die | D | People |
| Captives & Creatures | `off-the-chain` | Off the Chain | D | People |
| Captives & Creatures | `prepare-the-chamber` | Prepare The Chamber | D | People |
| Captives & Creatures | `primitive-hunters` | Primitive Hunters | D | People |
| Captives & Creatures | `prisoner-transfer-from-cell-block-1138` | Prisoner Transfer From Cell Block 1138 | D | People |
| Captives & Creatures | `sacrifice` | Sacrifice | G | Force |
| Captives & Creatures | `something-spat-him-out` | Something Spat Him Out | D | People |
| Captives & Creatures | `strangle` | Strangle | L | People |
| Captives & Creatures | `survival-training` | Survival Training | G | People |
| Captives & Creatures | `swallowed` | Swallowed | G | People |
| Captives & Creatures | `take-her-away` | Take Her Away | G | People |
| Captives & Creatures | `taken-by-maul` | Taken By Maul | G | People |
| Captives & Creatures | `teeth-of-the-wind` | Teeth Of The Wind | G | People |
| Captives & Creatures | `the-dragon` | The Dragon | G | People |
| Captives & Creatures | `the-host` | The Host | G | People |
| Captives & Creatures | `the-price-on-your-head` | The Price On Your Head | G | People |
| Captives & Creatures | `theres-something-alive-in-here` | There's Something Alive In Here | D | People |
| Captives & Creatures | `they-never-even-asked-me-any-questions` | They Never Even Asked Me Any Questions | D | Plays |
| Captives & Creatures | `they-rose` | They Rose | G | People |
| Captives & Creatures | `three-captives` | Three Captives | G | People |
| Captives & Creatures | `three-of-yours` | Three Of Yours | G | People |
| Captives & Creatures | `weve-found-them` | We've Found Them | G | People |
| Captives & Creatures | `your-friend-is-quite-a-mercenary` | Your Friend Is Quite A Mercenary | G | People |
| Starfighters | `a-few-maneuvers` | A Few Maneuvers | G | Ships and places |
| Starfighters | `ace-pilot` | Ace Pilot | G | Ships and places |
| Starfighters | `all-fighters-follow-me` | All Fighters Follow Me | L | Ships and places |
| Starfighters | `b-wing-barrage` | B-wing Barrage | L | Ships and places |
| Starfighters | `back-to-the-hangar` | Back To The Hangar | G | Plays |
| Starfighters | `balanced-attack` | Balanced Attack | L | Ships and places |
| Starfighters | `blue-five` | Blue Five | L | Ships and places |
| Starfighters | `blue-squadron` | Blue Squadron | L | Ships and places |
| Starfighters | `bomber-destiny` | Bomber Destiny | D | Ships and places |
| Starfighters | `bravo-squadron` | Bravo Squadron | L | Ships and places |
| Starfighters | `chewing-on-the-power-cables` | Chewing On The Power Cables | G | Ships and places |
| Starfighters | `concentrate-fire` | Concentrate Fire | G | Plays |
| Starfighters | `corellian-slip` | Corellian Slip | L | Ships and places |
| Starfighters | `docking-bay-drain` | Docking Bay Drain | G | Plays |
| Starfighters | `escort-formation` | Escort Formation | D | Ships and places |
| Starfighters | `gold-squadron` | Gold Squadron | L | Ships and places |
| Starfighters | `green-leaders-shot` | Green Leader's Shot | L | Ships and places |
| Starfighters | `green-squadron` | Green Squadron | L | Ships and places |
| Starfighters | `hes-no-longer-on-our-scopes` | He's No Longer On Our Scopes | L | Ships and places |
| Starfighters | `headhunter-cover` | Headhunter Cover | L | Ships and places |
| Starfighters | `headhunters` | Headhunters | L | Ships and places |
| Starfighters | `ill-take-it-from-here` | I'll Take It From Here | G | Ships and places |
| Starfighters | `im-a-pilot-you-know` | I'm A Pilot, You Know | G | Ships and places |
| Starfighters | `interceptor-strike` | Interceptor Strike | D | Ships and places |
| Starfighters | `just-like-beggars-canyon-back-home` | Just Like Beggar's Canyon Back Home | G | Ships and places |
| Starfighters | `koensayr-line` | Koensayr Line | L | Ships and places |
| Starfighters | `lock-s-foils-in-attack-position` | Lock S-foils In Attack Position | L | Ships and places |
| Starfighters | `long-range-scout` | Long-Range Scout | D | Ships and places |
| Starfighters | `man-your-ships` | Man Your Ships | G | Ships and places |
| Starfighters | `obsidian-squadron` | Obsidian Squadron | D | Ships and places |
| Starfighters | `off-the-assembly-line` | Off The Assembly Line | G | Ships and places |
| Starfighters | `onyx-leader` | Onyx Leader | D | Ships and places |
| Starfighters | `onyx-squadron` | Onyx Squadron | D | Ships and places |
| Starfighters | `oops` | Oops! | G | Plays |
| Starfighters | `out-of-control` | Out Of Control | D | Ships and places |
| Starfighters | `pull-up` | Pull Up | G | Ships and places |
| Starfighters | `red-five-standing-by` | Red Five Standing By | L | Ships and places |
| Starfighters | `right-behind-you` | Right Behind You | G | Reach |
| Starfighters | `saber-squadron` | Saber Squadron | D | Ships and places |
| Starfighters | `scimitar-squadron` | Scimitar Squadron | D | Ships and places |
| Starfighters | `scythe-squadron` | Scythe Squadron | D | Ships and places |
| Starfighters | `second-shot` | Second Shot | G | Plays |
| Starfighters | `shes-got-it-where-it-counts` | She's Got It Where It Counts | L | Ships and places |
| Starfighters | `spun-out` | Spun Out | G | Plays |
| Starfighters | `squadron` | Squadron | G | Ships and places |
| Starfighters | `standing-by` | Standing By | G | Ships and places |
| Starfighters | `stay-in-attack-formation` | Stay In Attack Formation | D | Ships and places |
| Starfighters | `stay-on-target` | Stay On Target | G | Ships and places |
| Starfighters | `tallon-roll` | Tallon Roll | G | Reach |
| Starfighters | `thats-a-good-trick` | That's A Good Trick | G | Plays |
| Starfighters | `the-181st` | The 181st | D | Ships and places |
| Starfighters | `the-best-star-pilot-in-the-galaxy` | The Best Star-Pilot In The Galaxy | G | Ships and places |
| Starfighters | `the-cave-is-collapsing` | The Cave Is Collapsing | G | Ships and places |
| Starfighters | `there-will-be-a-substantial-reward` | There Will Be A Substantial Reward | D | Ships and places |
| Starfighters | `this-is-no-cave` | This Is No Cave | G | Ships and places |
| Starfighters | `torpedoes-away` | Torpedoes Away | G | Plays |
| Starfighters | `wingmen` | Wingmen | L | Ships and places |
| Capital Ships & Space | `abandon-ship` | Abandon Ship | D | Ships and places |
| Capital Ships & Space | `ackbars-command` | Ackbar's Command | L | Ships and places |
| Capital Ships & Space | `admiral-on-the-bridge` | Admiral On The Bridge | G | Plays |
| Capital Ships & Space | `black-sun-rising` | Black Sun Rising | D | Plays |
| Capital Ships & Space | `blockade-runner` | Blockade Runner | L | Ships and places |
| Capital Ships & Space | `caught-in-the-beam` | Caught In The Beam | G | Ships and places |
| Capital Ships & Space | `close-up-formation` | Close Up Formation | G | Ships and places |
| Capital Ships & Space | `collision-course` | Collision Course | L | Ships and places |
| Capital Ships & Space | `combined-attack` | Combined Attack | L | Ships and places |
| Capital Ships & Space | `concentrate-all-fire-on-that-super-star-destroyer` | Concentrate All Fire On That Super Star Destroyer | L | Battle |
| Capital Ships & Space | `crossfire` | Crossfire | D | Ships and places |
| Capital Ships & Space | `direct-hit` | Direct Hit | G | Ships and places |
| Capital Ships & Space | `disabled` | Disabled | G | Ships and places |
| Capital Ships & Space | `engage-those-star-destroyers` | Engage Those Star Destroyers | L | Ships and places |
| Capital Ships & Space | `fast-enough-for-you` | Fast Enough For You | G | Ships and places |
| Capital Ships & Space | `fire-at-will-commander` | Fire At Will, Commander | D | Ships and places |
| Capital Ships & Space | `fleet-and-fighters` | Fleet And Fighters | G | Plays |
| Capital Ships & Space | `flying-hangar` | Flying Hangar | G | Ships and places |
| Capital Ships & Space | `forfeit-zero` | Forfeit Zero | G | Ships and places |
| Capital Ships & Space | `fresh-from-the-fondor-yards` | Fresh From The Fondor Yards | D | Ships and places |
| Capital Ships & Space | `hiding-in-the-asteroids` | Hiding In The Asteroids | D | Ships and places |
| Capital Ships & Space | `hold-your-fire-theres-no-life-forms` | Hold Your Fire, There's No Life Forms | G | Ships and places |
| Capital Ships & Space | `im-taking-an-awful-risk-vader` | I'm Taking An Awful Risk, Vader | D | Ships and places |
| Capital Ships & Space | `ive-made-a-lot-of-special-modifications-myself` | I've Made A Lot Of Special Modifications Myself | G | Ships and places |
| Capital Ships & Space | `imperial-fleet-in-orbit` | Imperial Fleet In Orbit | D | Ships and places |
| Capital Ships & Space | `into-the-asteroid-field` | Into The Asteroid Field | L | Ships and places |
| Capital Ships & Space | `into-the-superstructure` | Into The Superstructure | D | Ships and places |
| Capital Ships & Space | `intruder` | Intruder | G | Ships and places |
| Capital Ships & Space | `ion-control` | Ion Control | G | Ships and places |
| Capital Ships & Space | `it-checks-out` | It Checks Out | L | Ships and places |
| Capital Ships & Space | `katana-fleet` | Katana Fleet | D | Ships and places |
| Capital Ships & Space | `laser-cannon` | Laser Cannon | G | Ships and places |
| Capital Ships & Space | `lord-vaders-flagship` | Lord Vader's Flagship | D | Ships and places |
| Capital Ships & Space | `lord-vaders-shuttle` | Lord Vader's Shuttle | D | Ships and places |
| Capital Ships & Space | `lost-in-the-field` | Lost In The Field | G | Ships and places |
| Capital Ships & Space | `lost-in-the-superstructure` | Lost In The Superstructure | L | Ships and places |
| Capital Ships & Space | `massing-near-sullust` | Massing Near Sullust | L | Ships and places |
| Capital Ships & Space | `modified-for-battle` | Modified For Battle | G | Ships and places |
| Capital Ships & Space | `nothing-gets-off-the-system` | Nothing Gets Off The System | G | Plays |
| Capital Ships & Space | `nothing-im-all-right` | Nothing, I'm All Right | L | Battle |
| Capital Ships & Space | `our-cruisers-cant-repel-firepower-of-that-magnitude` | Our Cruisers Can't Repel Firepower Of That Magnitude | L | Ships and places |
| Capital Ships & Space | `patch-her-up` | Patch Her Up | G | Ships and places |
| Capital Ships & Space | `point-blank-range` | Point Blank Range | G | Plays |
| Capital Ships & Space | `prepare-for-my-arrival` | Prepare For My Arrival | D | Plays |
| Capital Ships & Space | `prepare-to-open-shield` | Prepare To Open Shield | L | Ships and places |
| Capital Ships & Space | `recovered-from-space` | Recovered From Space | D | Ships and places |
| Capital Ships & Space | `rycars-run` | Rycar's Run | G | Ships and places |
| Capital Ships & Space | `stay-sharp` | Stay Sharp! | L | Ships and places |
| Capital Ships & Space | `strike-and-fade` | Strike And Fade | L | Ships and places |
| Capital Ships & Space | `that-blast-came-from-the-death-star` | That Blast Came From The Death Star! | L | Ships and places |
| Capital Ships & Space | `the-chimaera` | The Chimaera | D | Ships and places |
| Capital Ships & Space | `the-emperors-arrival` | The Emperor's Arrival | D | Ships and places |
| Capital Ships & Space | `the-imperial-starfleet` | The Imperial Starfleet | D | Ships and places |
| Capital Ships & Space | `the-medical-frigate` | The Medical Frigate | L | Ships and places |
| Capital Ships & Space | `the-spice-mines` | The Spice Mines | G | Ships and places |
| Capital Ships & Space | `they-do-not-concern-me` | They Do Not Concern Me | G | Ships and places |
| Capital Ships & Space | `they-made-the-run` | They Made The Run | G | Ships and places |
| Capital Ships & Space | `three-from-above` | Three From Above | G | Ships and places |
| Capital Ships & Space | `too-close-to-the-system` | Too Close To The System | G | Ships and places |
| Capital Ships & Space | `too-late` | Too Late! | L | Ships and places |
| Capital Ships & Space | `tractor-beam` | Tractor Beam | G | Ships and places |
| Capital Ships & Space | `trade-federation-blockade` | Trade Federation Blockade | D | Ships and places |
| Capital Ships & Space | `turbolaser-batteries` | Turbolaser Batteries | G | Ships and places |
| Capital Ships & Space | `twelve-parsecs` | Twelve Parsecs | L | Objectives |
| Capital Ships & Space | `two-of-them-coming-right-at-us` | Two Of Them, Coming Right At Us | G | Ships and places |
| Capital Ships & Space | `victory-fleet` | Victory Fleet | D | Ships and places |
| Capital Ships & Space | `weve-got-to-give-them-more-time` | We've Got To Give Them More Time | L | People |
| Capital Ships & Space | `weve-lost-our-bridge-deflector-shields` | We've Lost Our Bridge Deflector Shields | D | Ships and places |
| Capital Ships & Space | `witness-the-firepower` | Witness The Firepower | G | Ships and places |
| Capital Ships & Space | `you-hear-me-baby-hold-together` | You Hear Me, Baby? Hold Together! | L | Ships and places |
| Capital Ships & Space | `youre-in-command-now-admiral-piett` | You're In Command Now, Admiral Piett | D | Ships and places |
| Capital Ships & Space | `your-fleet-is-lost` | Your Fleet Is Lost | D | Ships and places |
| Vehicles | `all-terrain-armored-transport` | All Terrain Armored Transport | D | Battle |
| Vehicles | `armored-column` | Armored Column | G | Ships and places |
| Vehicles | `bantha-rider` | Bantha Rider | D | People |
| Vehicles | `beggars-canyon-run` | Beggar's Canyon Run | L | Ships and places |
| Vehicles | `begin-landing-your-troops` | Begin Landing Your Troops | D | Battle |
| Vehicles | `biker-scout-patrol` | Biker Scout Patrol | D | Ships and places |
| Vehicles | `bought-lukes-landspeeder` | Bought Luke's Landspeeder | L | People |
| Vehicles | `cavalry` | Cavalry | G | Battle |
| Vehicles | `cloud-car-escort` | Cloud Car Escort | G | Battle |
| Vehicles | `combined-arms` | Combined Arms | G | Ships and places |
| Vehicles | `crash-site-memorial` | Crash Site Memorial | L | Ships and places |
| Vehicles | `crashed` | Crashed | G | Ships and places |
| Vehicles | `downed` | Downed | G | Ships and places |
| Vehicles | `energy-shield` | Energy Shield | L | People |
| Vehicles | `eopie-ride` | Eopie Ride | L | Battle |
| Vehicles | `ground-assault` | Ground Assault | G | Ships and places |
| Vehicles | `gungan-grand-army` | Gungan Grand Army | L | Battle |
| Vehicles | `hired-driver` | Hired Driver | G | Battle |
| Vehicles | `i-used-to-bullseye-womp-rats` | I Used To Bullseye Womp Rats | L | People |
| Vehicles | `imperial-walkers-are-coming-in` | Imperial Walkers Are Coming In | D | Ships and places |
| Vehicles | `imperial-walkers-on-the-north-ridge` | Imperial Walkers On The North Ridge | G | Reach |
| Vehicles | `jabbas-sail-barge` | Jabba's Sail Barge | D | Ships and places |
| Vehicles | `jawa-trading-party` | Jawa Trading Party | G | Battle |
| Vehicles | `keep-tight-now` | Keep Tight Now | L | Ships and places |
| Vehicles | `klaatus-gambit` | Klaatu's Gambit | D | Battle |
| Vehicles | `landing-craft` | Landing Craft | D | Ships and places |
| Vehicles | `landspeed-6` | Landspeed 6 | G | Reach |
| Vehicles | `matched-up` | Matched Up | G | Battle |
| Vehicles | `mechanized-division` | Mechanized Division | G | Ships and places |
| Vehicles | `mounted-patrol` | Mounted Patrol | G | Battle |
| Vehicles | `prepare-for-a-surface-attack` | Prepare For A Surface Attack | D | Plays |
| Vehicles | `prepare-for-ground-assault` | Prepare For Ground Assault | G | Ships and places |
| Vehicles | `quick-jam-their-comlink` | Quick, Jam Their Comlink | G | Battle |
| Vehicles | `rogue-squadron` | Rogue Squadron | L | Ships and places |
| Vehicles | `rolling-out` | Rolling Out | G | Plays |
| Vehicles | `scout-walkers` | Scout Walkers | G | Plays |
| Vehicles | `since-the-xp-38-came-out` | Since The XP-38 Came Out | L | Plays |
| Vehicles | `skiff-fight` | Skiff Fight | G | Battle |
| Vehicles | `speeder-chase` | Speeder Chase | G | Plays |
| Vehicles | `stay-in-formation` | Stay In Formation | G | Ships and places |
| Vehicles | `super-trample` | Super Trample | G | Reach |
| Vehicles | `swoop-gang` | Swoop Gang | D | Battle |
| Vehicles | `the-invasion-is-on-schedule` | The Invasion Is On Schedule | D | Ships and places |
| Vehicles | `trample` | Trample | D | Plays |
| Vehicles | `walker-garrison` | Walker Garrison | D | Ships and places |
| Vehicles | `well-never-get-it-out-now` | We'll Never Get It Out Now | G | Ships and places |
| Locations | `an-effective-demonstration` | An Effective Demonstration | L | Ships and places |
| Locations | `base-one-is-gone` | Base One Is Gone | L | Ships and places |
| Locations | `behind-enemy-lines` | Behind Enemy Lines | G | Ships and places |
| Locations | `bombing-run` | Bombing Run | G | Ships and places |
| Locations | `bring-my-shuttle` | Bring My Shuttle | D | Plays |
| Locations | `calling-your-bluff` | Calling Your Bluff | L | Ships and places |
| Locations | `canyon-ambush` | Canyon Ambush | G | Ships and places |
| Locations | `cave-in` | Cave-In | G | Ships and places |
| Locations | `collapsed` | Collapsed | G | Ships and places |
| Locations | `coruscant-command` | Coruscant Command | D | Ships and places |
| Locations | `crazy-old-wizard` | Crazy Old Wizard | L | Ships and places |
| Locations | `cried-out-in-terror` | Cried Out In Terror | L | Ships and places |
| Locations | `crude-but-adequate` | Crude, But Adequate | G | Ships and places |
| Locations | `dantooine-is-not-too-remote` | Dantooine Is Not Too Remote | D | Ships and places |
| Locations | `direct-control` | Direct Control | G | Ships and places |
| Locations | `docking-bay` | Docking Bay | G | Ships and places |
| Locations | `echo-command` | Echo Command | L | Ships and places |
| Locations | `fear-will-keep-the-local-systems-in-line` | Fear Will Keep the Local Systems in Line | G | Ships and places |
| Locations | `fully-armed-and-operational` | Fully Armed and Operational | D | Ships and places |
| Locations | `great-shot-kid` | Great Shot, Kid | L | Ships and places |
| Locations | `he-has-too-much-of-his-father-in-him` | He Has Too Much Of His Father In Him | L | Ships and places |
| Locations | `help-you-i-can-yes` | Help You I Can, Yes | L | Ships and places |
| Locations | `here-goes-nothing` | Here Goes Nothing | L | Plays |
| Locations | `here-they-come` | Here They Come! | G | Ships and places |
| Locations | `hold-the-planet` | Hold The Planet | G | Ships and places |
| Locations | `imperial-troops-have-entered-the-base` | Imperial Troops Have Entered the Base | L | Ships and places |
| Locations | `in-greater-numbers` | In Greater Numbers | D | Ships and places |
| Locations | `local-suppliers` | Local Suppliers | G | Ships and places |
| Locations | `location-location-location` | Location, Location, Location | G | Ships and places |
| Locations | `move-move-move` | Move! Move! Move! | L | Ships and places |
| Locations | `new-order` | New Order | G | Ships and places |
| Locations | `no-escape-this-time` | No Escape This Time | L | Ships and places |
| Locations | `no-star-system-will-dare-oppose-the-emperor-now` | No Star System Will Dare Oppose The Emperor Now | D | Force |
| Locations | `now-this-is-podracing` | Now This Is Podracing! | L | Ships and places |
| Locations | `now-witness-the-firepower` | Now Witness The Firepower | D | Ships and places |
| Locations | `our-moment-of-triumph` | Our Moment of Triumph | D | Ships and places |
| Locations | `pieces-of-threepio` | Pieces Of Threepio | G | Ships and places |
| Locations | `pray-i-dont-alter-it-any-further` | Pray I Don't Alter It Any Further | D | Plays |
| Locations | `republic-credits-are-no-good-out-here` | Republic Credits Are No Good Out Here | G | Ships and places |
| Locations | `revolution` | Revolution | G | Ships and places |
| Locations | `senate-floor-fight` | Senate Floor Fight | G | Ships and places |
| Locations | `system-after-system` | System After System | G | Ships and places |
| Locations | `the-jundland-wastes-are-not-to-be-traveled-lightly` | The Jundland Wastes Are Not To Be Traveled Lightly | G | Ships and places |
| Locations | `the-rebels-are-there` | The Rebels Are There | D | Ships and places |
| Locations | `the-shield-is-down` | The Shield Is Down | D | Ships and places |
| Locations | `the-shield-will-be-down-in-moments` | The Shield Will Be Down in Moments | D | Ships and places |
| Locations | `they-all-broke-ed` | They All Broke-ed | D | Ships and places |
| Locations | `those-units-on-the-south-ridge` | Those Units On The South Ridge | L | People |
| Locations | `tibrin-trade` | Tibrin Trade | L | Ships and places |
| Locations | `tosche-station` | Tosche Station | L | Force |
| Locations | `tourist` | Tourist | G | Reach |
| Locations | `turned-around` | Turned Around | G | Ships and places |
| Locations | `this-deal-is-getting-worse-all-the-time` | We Had No Choice | L | Plays |
| Locations | `we-have-no-weapons` | We Have No Weapons | G | Ships and places |
| Locations | `what-an-incredible-smell-youve-discovered` | What An Incredible Smell You've Discovered | L | Ships and places |
| Locations | `why-are-they-doing-this` | Why Are They Doing This? | D | Ships and places |
| Locations | `yee-haaa` | Yee-haaa! | L | Ships and places |
| Locations | `you-may-fire-when-ready` | You May Fire When Ready | D | Ships and places |
| Locations | `youre-far-too-trusting` | You're Far Too Trusting | D | Ships and places |
| Podracing & Sabacc | `a-close-race` | A Close Race | L | Ships and places |
| Podracing & Sabacc | `bad-luck` | Bad Luck | G | Plays |
| Podracing & Sabacc | `bad-track` | Bad Track | G | Ships and places |
| Podracing & Sabacc | `cheater` | Cheater | G | Plays |
| Podracing & Sabacc | `gamblers-folly` | Gambler's Folly | G | Plays |
| Podracing & Sabacc | `gamblers-luck` | Gambler's Luck | G | Plays |
| Podracing & Sabacc | `house-rules` | House Rules | G | Ships and places |
| Podracing & Sabacc | `i-did-it` | I Did It! | G | Ships and places |
| Podracing & Sabacc | `im-a-person-and-my-name-is-anakin` | I'm A Person, And My Name Is Anakin | L | Force |
| Podracing & Sabacc | `its-skywalker` | It's Skywalker | G | Ships and places |
| Podracing & Sabacc | `last-minute-adjustments` | Last-Minute Adjustments | G | Ships and places |
| Podracing & Sabacc | `lucky` | Lucky | G | Plays |
| Podracing & Sabacc | `mind-tricks-dont-work-on-me-only-money` | Mind Tricks Don't Work On Me. Only Money. | D | Ships and places |
| Podracing & Sabacc | `the-house` | The House | G | Plays |
| Podracing & Sabacc | `the-wager` | The Wager | G | Plays |
| Podracing & Sabacc | `tuskens-on-the-dune-turn` | Tuskens On The Dune Turn | G | Ships and places |
| Podracing & Sabacc | `who-needs-a-podracer` | Who Needs A Podracer? | G | Ships and places |
| Podracing & Sabacc | `wild-card` | Wild Card | G | Plays |
| Podracing & Sabacc | `you-swindled-me` | You Swindled Me! | D | Ships and places |
| Podracing & Sabacc | `you-wont-walk-away-from-this-one-slave-scum` | You Won't Walk Away From This One, Slave Scum | G | Ships and places |
| Podracing & Sabacc | `youre-bantha-fodder` | You're Bantha Fodder | G | Ships and places |
| Podracing & Sabacc | `youve-never-won-a-race` | You've Never Won A Race? | L | Ships and places |
| Interrupts & Effects | `a-presence-ive-not-felt-since` | A Presence I've Not Felt Since | G | Plays |
| Interrupts & Effects | `angle-the-deflector-shield` | Angle The Deflector Shield | G | Plays |
| Interrupts & Effects | `beware-of-the-dark-side` | Beware Of The Dark Side | G | Plays |
| Interrupts & Effects | `celebration` | Celebration | G | Plays |
| Interrupts & Effects | `close-the-blast-doors` | Close The Blast Doors! | D | Plays |
| Interrupts & Effects | `counterattack` | Counterattack | G | Plays |
| Interrupts & Effects | `countermanded` | Countermanded | G | Plays |
| Interrupts & Effects | `deflected` | Deflected | G | Plays |
| Interrupts & Effects | `do-or-do-not-there-is-no-try` | Do. Or Do Not. There Is No Try. | G | Plays |
| Interrupts & Effects | `exactly-as-planned` | Exactly As Planned | G | Plays |
| Interrupts & Effects | `express-delivery` | Express Delivery | G | Plays |
| Interrupts & Effects | `fleet-orders` | Fleet Orders | G | Plays |
| Interrupts & Effects | `full-deflector-shields` | Full Deflector Shields | G | Plays |
| Interrupts & Effects | `grabbed` | Grabbed | G | Plays |
| Interrupts & Effects | `grabbed-from-you` | Grabbed From You | G | Plays |
| Interrupts & Effects | `three-grabs` | Grabber | G | Plays |
| Interrupts & Effects | `he-made-a-fair-move` | He Made A Fair Move | G | Plays |
| Interrupts & Effects | `heres-where-the-fun-begins` | Here's Where The Fun Begins | L | Plays |
| Interrupts & Effects | `hhhhrrrrr-ghh` | Hhhhrrrrr-ghh! | G | Plays |
| Interrupts & Effects | `i-am-altering-the-deal` | I Am Altering The Deal | G | Plays |
| Interrupts & Effects | `i-can-see-them` | I Can See Them | G | Plays |
| Interrupts & Effects | `i-have-a-bad-feeling-about-this` | I Have A Bad Feeling About This | G | Plays |
| Interrupts & Effects | `i-sense-something` | I Sense Something | G | Plays |
| Interrupts & Effects | `im-getting-good-at-this` | I'm Getting Good At This | G | Plays |
| Interrupts & Effects | `im-with-you-too` | I'm With You Too | G | Plays |
| Interrupts & Effects | `its-not-wise-to-upset-a-wookiee` | It's Not Wise To Upset A Wookiee | L | Plays |
| Interrupts & Effects | `keep-firing` | Keep Firing | G | Plays |
| Interrupts & Effects | `no-one-on-board` | No One On Board | G | Plays |
| Interrupts & Effects | `occupation` | Occupation | G | Plays |
| Interrupts & Effects | `outflanked` | Outflanked | G | Plays |
| Interrupts & Effects | `patience-you-must-have` | Patience You Must Have | G | Plays |
| Interrupts & Effects | `picked-up` | Picked Up | G | Ships and places |
| Interrupts & Effects | `shields-up` | Shields Up | G | Plays |
| Interrupts & Effects | `stolen` | Stolen | G | Plays |
| Interrupts & Effects | `strong-influence` | Strong Influence | G | Plays |
| Interrupts & Effects | `such-quick-reflexes` | Such Quick Reflexes | G | Plays |
| Interrupts & Effects | `taken` | Taken | G | Plays |
| Interrupts & Effects | `the-phantom-menace` | The Phantom Menace | G | Plays |
| Interrupts & Effects | `the-weak-minded` | The Weak-Minded | G | Plays |
| Interrupts & Effects | `their-chain` | Their Chain | G | Plays |
| Interrupts & Effects | `these-arent-the-droids-youre-looking-for` | These Aren't The Droids You're Looking For | G | Plays |
| Interrupts & Effects | `this-may-smell-bad-kid` | This May Smell Bad, Kid | L | Plays |
| Interrupts & Effects | `three-down` | Three Down | G | Plays |
| Interrupts & Effects | `three-utinnis` | Three Utinnis | G | Plays |
| Interrupts & Effects | `wall-of-fire` | Wall Of Fire | D | Plays |
| Interrupts & Effects | `what-a-piece-of-junk` | What A Piece Of Junk! | G | Plays |

### 3c. Retired rows (8): regroup them too, so earners see them in a sensible section

| id | Name | Current group | Proposed |
|---|---|---|---|
| `occupied` | Occupied | Plays | Interrupts & Effects |
| `supply-lines` | Supply Lines | Ships and places | Locations |
| `that-power` | That Power | Plays | Characters |
| `the-modal-nodes` | The Modal Nodes | People | Characters |
| `their-majority` | Their Majority | Plays | Characters |
| `their-party` | Their Party | Plays | Interrupts & Effects |
| `they-built-it` | They Built It | Ships and places | Locations |
| `they-slipped-away` | They Slipped Away | Force | Battle |

### 3d. Rows still being built (b29 in `/home/claude/wt-b29`, b33 in `/home/claude/wt-b33`), as of 19 Dec

| Batch | id | Group in branch | Proposed |
|---|---|---|---|
| b33 | `disintegrated` | Battle | Weapons & Devices |
| b33 | `saber-throw` | Duels and Lightsaber Combat | Jedi & Sith |
| b33 | `bounty-hunters-we-dont-need-their-scum` | Battle | Weapons & Devices |
| b33 | `covering-fire` | Battle | Weapons & Devices |
| b33 | `ewok-archers` | Battle | Weapons & Devices |
| b33 | `ground-buzzer` | Battle | Weapons & Devices |
| b33 | `got-him-i-got-him` | Ships and places | Starfighters |
| b33 | `lateral-thrusters` | Ships and places | Capital Ships & Space |
| b33 | `cover-me` | Ships and places | Starfighters |
| b33 | `blow-the-bunker` | Battle | Weapons & Devices |
| b33 | `caught-in-the-blast` | Battle | Weapons & Devices |
| b33 | `precise-attack` | Battle | Weapons & Devices |
| b33 | `go-for-the-legs` | Battle | Weapons & Devices |
| b29 | `black-squadron` | Ships and places | Starfighters |
| b29 | `forward-scouts` | Ships and places | Starfighters |
| b29 | `planetary-assault` | Ships and places | Capital Ships & Space |
| b29 | `escort-frigate` | Ships and places | Capital Ships & Space |
| b29 | `on-a-diplomatic-mission` | Ships and places | Capital Ships & Space |
| b29 | `dark-force` | Ships and places | Capital Ships & Space |
| b29 | `restricted-jamming-technology` | Ships and places | Starfighters |
| b29 | `underworld-channels` | Ships and places | Capital Ships & Space |
| b29 | `across-the-dune-sea` | Ships and places | Vehicles |
| b29 | `two-halves` | Plays | Interrupts & Effects |
| b29 | `better-together` | Plays | Battle |
| b29 | `fast-on-the-draw` | Plays | Weapons & Devices |
| b29 | `no-time-to-discuss-this-as-a-committee` | Plays | Battle |
| b29 | `theres-nothing-for-me-here-now` | Plays | Characters |
| b29 | `dont-get-technical-with-me` | Plays | Characters |
| b29 | `paid-in-full` | Plays | Game |
| b29 | `money-well-spent` | Plays | Game |
| b29 | `big-spender` | Plays | Game |

---

## 4. Rows misgrouped even under today's 9 groups

These are wrong whether or not the regroup happens. If the full regroup is postponed, these are the minimum fixes.

- **Reach** is a grab-bag. Its wiki intro ("…a duel, or a starship maneuver") describes rows that live elsewhere.
  - `only-a-master-of-evil` (Obi-Wan wins a duel) belongs with **Duels and Lightsaber Combat**.
  - `tallon-roll` and `right-behind-you` belong with `corellian-slip` (an opponent's Tallon Roll fails) in **Ships and places**.
  - `super-trample` and `imperial-walkers-on-the-north-ridge` belong with `trample`, which is in **Plays**. The three Trample rows are split across two groups.
- **Trample / AT-ST**: `trample` and `scout-walkers` (Plays) are vehicle rows, next to Ships and places' walker rows.
- **Duels outside Duels**:
  - `behind-the-laser-gates` (Ships and places: "wins a duel or lightsaber combat at Theed Palace Generator").
  - `noooooooooooo` and `it-is-your-destiny` (People: Luke crossed in an Epic Duel).
  - `you-were-right` and `tell-your-sister` (People: Vader crosses over), next to the Epic Duel rows.
- **Jedi Tests outside Objectives**: `failure-at-the-cave` and `whats-in-there` (Plays) are about Jedi Tests 1–5, which are all in Objectives.
- **Kessel Run split**: `twelve-parsecs` (2 Kessel Runs, Objectives) sits apart from `fast-enough-for-you` and `the-spice-mines` (Ships and places). No objective is involved.
- **Battle rows in other groups**:
  - `not-this-fight` (Force: "You cancel a battle, or you hide from a battle"). Its retired pair `they-slipped-away` is also in Force.
  - `incoming`, `they-reacted` and `full-response` (Plays: reacts to battles).
  - `loyal-beast` and `spared` (Plays: Houjix cancels battle damage).
- **Podrace / sabacc split three ways**:
  - `im-a-person-and-my-name-is-anakin` (Force) and `a-bet-against-watto` (People) are Podrace rows, while the other Podrace rows are in Ships and places.
  - `house-rules` (Ships and places) is a sabacc row, while the other sabacc rows (`lucky`, `gamblers-luck`, `wild-card`, `cheater`…) are in Plays.
- **Characters filed in Plays**: `rennek` ("Your Rennek's power is 6 or more") and `vul-tazaene` / `vul-tazaene-superstar` are alien character cards. `majority` (Senate majority) is in Plays while every other Senate row is in People.
- **Weapons filed in People**: `bowcaster` (Bowcaster hits) and `knocked-away` (Gaderffii Stick). The other weapon rows are in Battle.
- **Vehicle sales split**: `since-the-xp-38-came-out` (Plays) and `bought-lukes-landspeeder` (People) both describe Spaceport Speeders selling a vehicle.
- **Vehicles and starships filed in People**:
  - `i-used-to-bullseye-womp-rats` (T-16 Skyhopper).
  - `weve-got-to-give-them-more-time` (Mon Cal pilot on a Star Cruiser at a system).
- **Force and location rows in People**: `only-one-more-season` (Harvest retrieves 4 cards) belongs in Force. `those-units-on-the-south-ridge` (Force drain at a Tatooine site with Vaporator and Hydroponics) fits Ships and places better than People.
- **People rows in other groups**:
  - `sacrifice` (Force: 3 characters out of play), next to `gone` and `no-longer-on-the-table` in People.
  - `aboard` and `forfeit-zero` (Ships and places: deploy a droid; Tarn Mison).
  - `the-council` and `their-council` (Plays: 6 Jedi on table).
- **Dark Deal** (`this-deal-is-getting-worse-all-the-time` "We Had No Choice", `here-goes-nothing`, `pray-i-dont-alter-it-any-further`, `bring-my-shuttle`) is filed under Plays. It is really about Bespin: Cloud City control. The id `this-deal-is-getting-worse-all-the-time` also collides in name with the Objectives row `this-deal-is-getting-worse-all-the-time-ds`. That is harmless, but confusing.
- **Wiki intros** for People, Ships and places, Battle and Reach describe only a fraction of their rows (§1).

---

## 5. Implementation plan

Ticket first, on swccg-guild/work. One PR in billbisco/swccg-gemp, plus one wiki pass.

1. **Fix the board's sectioning (required; a server change, not just the catalog).**
   - Add a fixed `SECTION_ORDER` list (the 17 names in §2's order). Put it in `AchievementCatalog`, or in a small `achievements/sections.json` so the wiki script can read the same list.
   - Change `AchievementsRequestHandler.groups()` to bucket tiles by name. Buckets go in `SECTION_ORDER`, with unknown names (and "Other") last; tiles keep catalog order inside each bucket.
   - Tests:
     - a board built from the real catalog has exactly one section per name, and no duplicate `name`s;
     - every non-test catalog row (retired included) has a `group` in `SECTION_ORDER`. This guard stops b29/b33 and later batches from using an old name.
   - No JS change is needed: once names are unique, the Category dropdown and filters work as they are.
2. **Catalog edit.** A one-off script rewrites only the `"group"` value, by id, in `catalog.json` and `catalog-b*.json`. The files are pretty-printed with 2-space indent and one key per line, so a line-anchored replace inside each row keeps the diff to one line per row (697 lines: 689 live + 8 retired). No id, name, points, side or order changes.
3. **Tests that assert a group.**
   - `git grep 'row.group()'` finds **857** `assertEquals("<group>", row.group())` lines, one per test file `Achievement_<id>_Tests.java` (849 live + 8 retired). Current counts in them: Battle 91, Duels 12, Force 64, Game 21, Objectives 51, People 287, Plays 121, Reach 9, Ships and places 201.
   - **697 of them change.** Update them mechanically with the same id→group map: file name → id → new group.
   - `AchievementBoardTests` has 4 more group checks. 2 change: "Higher Total" and "Full of Surprises" go from `"Duels and Lightsaber Combat"` to `"Jedi & Sith"`. "Got Him!" (Battle) and `shell-hold-together` (Game) stay. Its `noneMatch` guard (no "—", "Premiere" or "[[" in a group) still passes, because "&" is allowed. Check that the board JSON and HTML escape "&": jQuery `.text()` and `.attr()` already do.
   - No test package folders need moving.
4. **Docs and tools in the repo.**
   - Update `achievement-tests/README.md` line 47 ("Package by catalog group…"). Its packages are historical, so the text should say new tests go in the batch folder.
   - Add the §3 rules to `achievement-tests/DESIGN.md`, plus a pointer in `ai-team-skills/shared/gemp-achievement-tests/SKILL.md`, so build batches place rows by rule.
   - Re-run `achievement-tests/tools/achaudit.py` so `audit/coverage.md` groups by the new names.
5. **Timing with b29/b33.** Either merge b29/b33 first and include their rows in the same remap (my §3d placements), or have those branches switch to the new names before they merge. The guard test from step 1 makes a missed row fail CI rather than appear as a stray section.
6. **Wiki** ([Achievements](https://wiki.swccg.com/wiki/Achievements), as Holocron Claude, after the deploy to Test and Play).
   - Rebuild the page from the catalog: 17 `== Section ==` blocks in `SECTION_ORDER`, each with the one-line intro from §2, rows in the same table format (keep each row's existing `[[link]]` on its name and its picture cells).
   - Rewrite the Totals block: 17 rows plus a Total row, the same columns, "There are N achievements in 17 sections…".
   - Add one bullet on [Talk:Achievements](https://wiki.swccg.com/wiki/Talk:Achievements) explaining the regroup.
   - Before saving, check for incoming links to old anchors (`Achievements#People`, `#Ships and places`, `#Plays`, `#Reach`, `#Duels and Lightsaber Combat`) with logged-in backlinks / `insource:` search. Repoint any you find: no redirects or anchors are needed before launch.
   - The script that writes the totals block isn't in the repo. Find it on the PC, or write it into `achievement-tests/tools/` so it uses `SECTION_ORDER`.
7. **Deploy** Test, then Play, as usual. No DB migration. Players' earned plaques move to the new sections automatically, because earns are keyed by id.
