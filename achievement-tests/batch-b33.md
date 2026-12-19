# Batch b33: weapons with a moment of their own

swccg-guild/work#1722 (part of #1707). Source: [proposals/pass3-weapons-devices-pilots.md](proposals/pass3-weapons-devices-pilots.md)
section 4 (Weapons with a moment of their own), with Bill's review of 19 Dec 2026 applied: 12 achiever rows and the one
inverse row (Caught In The Blast, for Blow The Bunker). Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b33.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch33Module`. Tests: `achievements/b33/` (55 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

Group: the space rows (Got Him! I Got Him!, Lateral Thrusters, Cover Me) are in "Ships and places", like batch 15's
starship-weapon rows; Saber Throw is in "Duels and Lightsaber Combat"; the rest are "Battle".

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| disintegrated | Disintegrated | 3 | Generic | `LostCardFromTableResult` of an opponent's character whose source (or the weapon firing) is titled Disruptor Pistol (`buildFireWeaponLostAction` makes the target lost; it never 'hits') | Light pistol (7_157) makes a Stormtrooper lost; Dark pistol (7_319) makes a Rebel Trooper lost; draw 1 vs defense 1 misses; Blaster Rifle hit |
| saber-throw | Saber Throw | 3 | Dark Side | new fact `saber-throw` (hook below) | Vader (1_168) throws Darth Vader's Lightsaber (9_178) in an Epic Duel and the saber goes to the Used Pile; Vader passes the step |
| bounty-hunters-we-dont-need-their-scum | Bounty Hunters! We Don't Need Their Scum | 3 | Dark Side | `HitResult`s of characters by IG-88's Pulse Cannon within one weapon firing (counted per `WeaponFiringState`) &ge; 2 | X = 2 hits both Rebel Troopers; X = 2 hits one of two; X = 1 hits one |
| covering-fire | Covering Fire | 3 | Generic | `FiredWeaponResult` during a battle, counted per weapon card (or card with a permanent weapon); reset on `BattleInitiatedResult` / `BattleEndedResult` | Dr. Evazan's Sawed-off Blaster fires 3 times (Dark); BlasTech E-11B 3 times (Light); 2 shots; 4 shots reported once; 2 + 1 across two battles, then 3 in a third |
| ewok-archers | Ewok Archers | 3 | Light Side | `HitResult` by a weapon titled Ewok Bow (any target) | Wicket's bow hits a Stormtrooper; bow misses; BlasTech E-11B hit |
| ground-buzzer | Ground Buzzer | 3 | Light Side | `HitResult` of a character by Surface Defense Cannon | Falcon landed at Docking Bay 94 hits a Stormtrooper; miss |
| got-him-i-got-him | Got Him! I Got Him! | 3 | Generic | `LostCardFromTableResult` of an opponent's starfighter while X-wing Laser Cannon or SFS L-s9.3 Laser Cannons fire (only X = 3 makes the target lost, however X = 3 was reached: Force, Red Squadron 4, Saber 1); or of an opponent's starship whose source is Power Pivot / Relentless Pursuit | X-wing Laser Cannon X = 3 (Light); SFS X = 3 (Dark); Power Pivot after a hit (Light); Relentless Pursuit after a hit (Dark); plain X = 0 hit |
| lateral-thrusters | Lateral Thrusters | 1 | Generic | new fact `starship-power-reset-to-zero` (hooks below), target owned by the opponent | Power Pivot zeroes a TIE Interceptor (Light); Relentless Pursuit zeroes an X-wing (Dark); Power Pivot's other option |
| cover-me | Cover Me | 3 | Dark Side | `HitResult` of a starfighter by Boosted TIE Cannon | TIE Advanced x1 hits an X-wing; miss; hit on a Corellian Corvette |
| blow-the-bunker | Blow The Bunker | 3 | Light Side | `LostCardFromTableResult` of an opponent's card whose source is Explosive Charge (the destiny > 4 branch of `Card8_090`; no hook needed) | charge draws 5 at Endor: Bunker and everything there is lost; charge draws 4 (only the charge is lost) |
| caught-in-the-blast | Caught In The Blast | 1 | Dark Side | same result, credited to the owner of the lost card | the same blast (3 Stormtroopers lost, reported once); draw 4 |
| precise-attack | Precise Attack | 3 | Dark Side | `HitResult` of an opponent's character or vehicle whose cause card is Precise Attack | two Blaster Rifles combine 3 + 4 on Obi-Wan; 1 + 1 misses; one rifle alone hits a Rebel Trooper |
| go-for-the-legs | Go For The Legs | 3 | Generic | `HitResult` of an opponent's vehicle by a weapon (or permanent weapon), or `VehicleCrashedResult` whose crashing card is the player's weapon | Boba Fett's Blaster Rifle hits a Snowspeeder (Dark); Leia's Blaster Rifle hits Blizzard Scout 1 (Light); Atgar Laser Cannon crashes Blizzard Scout 1 (Light); rifle hits a character; rifle misses |

## Engine hooks (report only, no game behaviour changed)

- `gemp-swccg-cards/.../set9/dark/Card9_178.java` (Darth Vader's Lightsaber, Death Star II): a `PassthruEffect` after
  the "'Throw' lightsaber" action's `ModifyEachDuelDestinyUntilEndOfDuelEffect` calls
  `onCardFact(game, playerId, "saber-throw", self)`. Nothing else in the engine says the throw happened.
- `gemp-swccg-cards/.../set7/light/Card7_098.java` (Power Pivot) and `set7/dark/Card7_260.java` (Relentless Pursuit): a
  `PassthruEffect` after the "Reduce starship power to 0" option's `ResetPowerEffect` calls
  `onCardFact(game, playerId, "starship-power-reset-to-zero", finalTarget)`. `ResetPowerEffect` emits no result.

## Notes

- Saber Throw: GEMP offers the throw (an optional trigger) at the duel's "add or modify duel destinies" step whenever
  the Vader holding the saber is in the duel; the row is earned on the throw, whatever the duel's result (Bill, 19 Dec).
- Blow The Bunker: in GEMP the Explosive Charge is itself a weapon at the site, so it is lost with the other cards; the
  row only needs one opponent's card lost to the blast.
- Covering Fire counts every firing of the same weapon card in one battle, not only "may fire repeatedly" repeats.

## Not built

None.
