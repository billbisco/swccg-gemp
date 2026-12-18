# Batch b15: starship weapons; space battles, systems and the battles of the films (swccg-guild/work#1692, part of #1673)

Proposal: [proposals/space-and-admirals-orders.md](proposals/space-and-admirals-orders.md), sections "5. Starship weapons"
and "6. Space battles, systems and the battles of the films". 14 achiever rows and 3 inverse rows (That Blast Came From
The Death Star!, Lost In The Superstructure, Hiding In The Asteroids), all built: 17 rows.

- Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b15.json` (group "Ships and places")
- Detection: `com.gempukku.swccgo.achievements.modules.Batch15Module` (each row at most once per player per game)
- Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b15/` (harness `B15Harness`, copied from b12's space harness)
- Engine hooks: none. Every row uses an existing result (`HitResult` incl. its stamped cause card, `FiredWeaponResult`,
  `BattleEndedResult`, `LostCardFromTableResult`, `LostForceResult`, `CaptureCharacterResult`, deploy/move/loss results).

**Direct Hit** is the general family inverse row for every starship-weapon row (b12 Green Leader's Shot, b13 Scythe Squadron,
b14 and this batch): any starship hit by an opponent's weapon (weapon card or permanent weapon), earned by the starship's
owner. The main watcher's `onHit` still ignores starships; the module handles them.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| fire-at-will-commander | Fire At Will, Commander | 5 | Dark Side | `HitResult`: hit by Dark's card titled Superlaser Mark II, target a capital starship | 3: catalog; Superlaser 2+2+2 hits Mon Cal Star Cruiser (armor 5); 1+1+1 misses |
| that-blast-came-from-the-death-star | That Blast Came From The Death Star! | 1 | Light Side | same hit, earned by the capital starship's owner (opponent of the shooter) | 3: catalog; Superlaser hit; near miss Turbolaser Battery hits the same Star Cruiser |
| three-from-above | Three From Above | 5 | Generic | `HitResult` during a battle by a starship weapon card (or a starship's permanent weapon) on an opponent's starship; distinct starships per player per battle, reset at battle start/end; 3 earns | 4: catalog; Dark 3 Turbolaser Batteries hit 3 Corvettes (not after 2, Count 1); Light 3 Heavy Turbolaser Batteries hit 3 Star Destroyers; window: 2 hits at Kashyyyk + 1 in the next battle at Tatooine |
| combined-attack | Combined Attack | 3 | Light Side | `HitResult` whose cause card (stamped by the action stack) is Light's Combined Attack, target an opponent's starship | 4: catalog; two X-wing Laser Cannons combine 2+3 > TIE maneuver 3; 1+1 misses; one cannon alone hits without Combined Attack |
| intruder | Intruder | 3 | Generic | `HitResult`: hit by a card titled Intruder Missile, target a capital starship | 4: catalog; Light B-wing missile 6+1 > ISD armor 6; Dark TIE Bomber missile 5 > Corvette armor 4; 5+1 misses |
| turbolaser-batteries | Turbolaser Batteries | 3 | Generic | `HitResult`: hit by a card titled Turbolaser Battery or Heavy Turbolaser Battery, target a capital starship | 4: catalog; Dark Turbolaser Battery hits Corvette; Light Heavy Turbolaser Battery hits ISD; near miss Turbolaser Battery hits an X-wing (starfighter) |
| stay-sharp | Stay Sharp! | 3 | Light Side | `HitResult` with cause card Light's Stay Sharp! on an opponent's starship, then that starship's `LostCardFromTableResult` in the same turn (the hit-outside-battle rule makes it lost) | 3: catalog; Heavy Turbolaser Battery via Stay Sharp! 4+4-1 > 6, ISD lost; 1+3-1 misses |
| crossfire | Crossfire | 3 | Dark Side | `FiredWeaponResult` in a battle by Dark: a `TOTAL_POWER_AT_LOCATION` modifier at the battle location from Dark's card titled Crossfire gives Dark +5 (its condition "fired two weapons" is met) | 3: catalog; after 1st Turbolaser Battery power 8, not earned; after 2nd power 13, earned once; two weapons without Crossfire (power 8) |
| direct-hit | Direct Hit | 1 | Generic | `HitResult` on a starship hit by an opponent's weapon card or permanent weapon; earned by the starship's owner | 4: catalog; Light's Corvette hit by Turbolaser Battery; Dark's ISD hit by Heavy Turbolaser Battery; a miss |
| close-up-formation | Close Up Formation | 3 | Generic | `BattleEndedResult`, at a system or sector: the winner has 6+ participating starships | 4: catalog; Light 6 Corvettes vs TIE; Dark 6 TIE Fighters vs X-wing; 5 Corvettes |
| direct-control | Direct Control | 3 | Generic | after a deploy (`PlayCardResult`), a move (`MovedResult`), a card lost/forfeited from table or a battle end: count `battleground_system` locations each player `controls`; 3 earns | 4: catalog; Light deploys a 3rd Corvette to Yavin 4; Dark deploys a 3rd ISD to Yavin 4; near miss 3rd Corvette to Alderaan (Light icon only, not a battleground) |
| into-the-superstructure | Into The Superstructure | 3 | Dark Side | `LostCardFromTableResult`: a starship lost with source card a Death Star II sector (`Filters.Death_Star_II_sector`), sector owned by the opponent of the starship's owner; earned by the sector's owner | 3: catalog; Corvette leaves Coolant Shaft with movement destiny 0 and is lost; destiny 1 survives |
| lost-in-the-superstructure | Lost In The Superstructure | 1 | Light Side | same moment, earned by the starship's owner | 3: catalog; same two cases |
| trade-federation-blockade | Trade Federation Blockade | 3 | Dark Side | `BattleEndedResult`: Dark won at a system and every Dark participating starship has `Icon.TRADE_FEDERATION` | 3: catalog; Battleship + Droid Starfighter at Naboo; near miss with a TIE Fighter among them |
| into-the-asteroid-field | Into The Asteroid Field | 3 | Light Side | `LostForceResult` (not a drain) with source card titled Asteroid Sanctuary, amount lost so far in that loss 2+, loser is the opponent of the Sanctuary's owner | 3: catalog; 2 Asteroid Fields at Hoth, Dark loses 2; Dark TIE in the 2nd field, loses 1 |
| hiding-in-the-asteroids | Hiding In The Asteroids | 1 | Dark Side | same moment, earned by the player losing the Force | 3: catalog; same two cases |
| recovered-from-space | Recovered From Space | 3 | Dark Side | `CaptureCharacterResult` with source card titled Lost In Space, captured by the opponent of the captive's owner (Lost In Space's capture needs a capital starship present) | 3: catalog; Luke forfeited, Lost In Space deployed, ISD captures him in Dark's move phase; near miss Light's Corvette rescues him |

Tests: 57 in `achievements/b15` (17 files).

## Not built

None.

## Notes for Bill

- **Lost In The Superstructure** is given only when the sector belongs to the other player (the moment of Into The
  Superstructure). Death Star II sectors are Dark cards, so it is a Light Side row. The sectors also make Dark's own
  starships draw movement destiny during an attempt to blow away Death Star II; losing your own starship to your own
  sector does not earn it.
- **Turbolaser Batteries**: the Premiere [Turbolaser Battery](https://wiki.swccg.com/wiki/Turbolaser_Battery) is Dark only;
  [Heavy Turbolaser Battery](https://wiki.swccg.com/wiki/Heavy_Turbolaser_Battery) exists for both sides, so the row is Generic as written.
- **Crossfire**: only the Decipher [Crossfire](https://wiki.swccg.com/wiki/Crossfire) Effects (Endor `8_121`, Reflections Gold `15_177`)
  have the "+5 total power" text; the Virtual and Defensive Shield cards titled Crossfire have other text and cannot earn it.
- **Three From Above** counts different starships hit; hitting the same starship twice counts once.
