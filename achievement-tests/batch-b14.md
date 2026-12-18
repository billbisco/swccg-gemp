# Batch b14: Capital starships and fleets (swccg-guild/work#1691, part of #1673)

Proposal: [proposals/space-and-admirals-orders.md](proposals/space-and-admirals-orders.md), section "4. Capital
starships and fleets". 20 achiever rows and 3 inverse rows (Abandon Ship, We've Lost Our Bridge Deflector Shields,
Our Cruisers Can't Repel Firepower Of That Magnitude): all 23 built. The other 17 rows say "none" in the Inverse column.

- Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b14.json` (group "Ships and places")
- Detection: `com.gempukku.swccgo.achievements.modules.Batch14Module` (each row at most once per player per game)
- Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b14/` (harness `FleetHarness`, copied from b12's space harness)

## Engine hooks (report only, nothing in the game changes)

| File | Fact | Why |
|---|---|---|
| `cards/set1/dark/Card1_270.java` (Tallon Roll; `Card15_288` extends it), `cards/set10/dark/Card10_035.java` (Dark Maneuvers & Tallon Roll) | card fact `tallon-roll-failed` for the targeted starfighter's owner, card = the Tallon Roll | Reported when the roll does not make the opponent's starfighter lost: the TIE is lost (lower total, or Dark's destiny draw failed), a tie, or no result. Nothing else says a Tallon Roll failed (only success had the `tallon-roll` fact). |
| `logic/effects/CancelCardBeingPlayedEffect.java` | card fact `tallon-roll-canceled` (player = the canceling card's owner, card = the Tallon Roll) | It's A Hit! (and Sense) cancel a Tallon Roll being played; no result says which card was canceled. Next to the existing `its-worse` / `sense-alter` facts. |
| `cards/set7/light/Card7_092.java`, `cards/set105/light/Card105_002.java` (Hit And Run) | card fact `hit-and-run` (player = who played it) | A `PassthruEffect` after `MoveCardsAwayEffect`; `MovedResult` does not carry the action source. |
| `logic/effects/MayNotMoveOrBattleUntilEndOfTurnEffect.java` | the existing card fact `taken-out-of-battle` | Same line `MayNotBattleUntilEndOfTurnEffect` / `...UntilEndOfPlayersNextTurnEffect` already had (batch b05). Rebel Barrier, Imperial Barrier and Perimeter Patrol use this effect. **Side effect on b05:** b05's *You Can Go About Your Business* ("...stop it from battling...") now also counts a Barrier or Perimeter Patrol used on an opponent's character, which matches its wording. |

## Rows

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| engage-those-star-destroyers | Engage Those Star Destroyers | 3 | Light Side | `LostCardFromTableResult` / `ForfeitedCardToLostPileFromTableResult` of a Star Destroyer model (Imperial, Interdictor, Resurgent, Super, Victory) while a battle is on; at `BattleEndedResult` the winner earns it if the loser lost one | 2 Mon Cal Star Cruisers beat an ISD that is forfeited: earned (Light only); damage paid from Reserve: nothing |
| abandon-ship | Abandon Ship | 1 | Dark Side | same moment, the Star Destroyer's owner | same two games, Dark only |
| too-late | Too Late! | 5 | Light Side | lost/forfeited card whose blueprint has the Executor persona: the owner's opponent earns it | Home One + Mon Cal beat the Executor, Executor forfeited: earned; Executor survives: nothing |
| weve-lost-our-bridge-deflector-shields | We've Lost Our Bridge Deflector Shields | 1 | Dark Side | same moment, the owner | same two games |
| your-fleet-is-lost | Your Fleet Is Lost | 3 | Dark Side | lost/forfeited Mon Calamari Star Cruiser model (`Filters.Star_Cruiser`): the owner's opponent | 2 ISDs beat a Mon Cal that is forfeited: earned; Mon Cal survives: nothing |
| our-cruisers-cant-repel-firepower-of-that-magnitude | Our Cruisers Can't Repel Firepower Of That Magnitude | 1 | Light Side | same moment, the owner | same two games |
| imperial-fleet-in-orbit | Imperial Fleet In Orbit | 3 | Dark Side | on a deploy (`PlayCardResult`) or move (`MovedResult`) of a Star Destroyer: your Star Destroyers at that system, 3+ | third ISD deployed to Kashyyyk: earned; 3 ISDs but split 2 + 1 over Kashyyyk and Kessel: nothing |
| the-imperial-starfleet | The Imperial Starfleet | 5 | Dark Side | same trigger: your Star Destroyers on table, 5+ | fifth ISD deployed: earned; fourth: nothing |
| massing-near-sullust | Massing Near Sullust | 3 | Light Side | same trigger for a Star Cruiser: your Star Cruisers at that system, 3+ | third Mon Cal moves Sullust -> Mon Calamari: earned; a Corellian Corvette moves there instead: nothing |
| blockade-runner | Blockade Runner | 3 | Light Side | `BattleEndedResult` at a system, Light won: 2+ participating Corellian Corvette models | 2 corvettes beat a TIE: earned; corvette + X-wing: nothing |
| the-medical-frigate | The Medical Frigate | 3 | Light Side | same, Light won: a participating NEBULON_B_FRIGATE or MODIFIED_NEBULON_B_FRIGATE (Redemption) | Nebulon-B Frigate beats a TIE: earned; corvette: nothing |
| katana-fleet | Katana Fleet | 3 | Dark Side | same, Dark won: a participating DREADNAUGHT_CLASS_HEAVY_CRUISER model | Dreadnaught beats an X-wing: earned; Victory-class SD: nothing |
| victory-fleet | Victory Fleet | 3 | Dark Side | same, Dark won: 2+ participating VICTORY_CLASS_STAR_DESTROYER | 2 Victory-class SDs win: earned; Victory + Imperial: nothing |
| lord-vaders-flagship | Lord Vader's Flagship | 5 | Dark Side | `PlayCardResult` of Flagship Operations attached to a card with the Executor persona | 9_125 deployed on the Executor (5 Executor sites on table): earned; on an ISD: nothing |
| flying-hangar | Flying Hangar | 3 | Generic | on a deploy/move/docking transfer of a starship that is now in a capital starship's starfighter capacity: starfighters in that capital's starfighter capacity, 4+; the capital's owner earns it | 4th TIE deployed aboard an ISD (Dark) and 4th X-wing aboard Home One (Light): earned; 3rd TIE: nothing |
| witness-the-firepower | Witness The Firepower | 3 | Generic | `BattleResultDeterminedResult` at a system or sector: `BattleState.getTotalPower` 30+ for each player | Executor + 3 ISDs (36, Dark); Home One + 3 Mon Cal (30, Light): earned by that side only; 28: nothing |
| hold-your-fire-theres-no-life-forms | Hold Your Fire, There's No Life Forms | 3 | Generic | `RelocatedBetweenLocationsResult` whose action source is Escape Pod or Evacuate? moving your character; also `RelocatingBetweenLocationsResult` from Evacuate? to a non-site (its relocate-to-your-capital-starship branch only emits that result) | Escape Pod (Light) and Evacuate? (Dark) save a trooper from a forfeited capital starship: earned; corvette forfeited without Escape Pod: nothing. The Evacuate?-to-a-starship branch is not covered by a test. |
| patch-her-up | Patch Her Up | 3 | Generic | `PutCardToHandFromOffTableResult` of a starship whose action source is Docking And Repair Facilities or Return To Base | X-wing from DARF (Light), TIE from Return To Base (Dark): earned; X-wing from the Lost Pile with It's A Hit!: nothing |
| too-close-to-the-system | Too Close To The System | 3 | Generic | card fact `taken-out-of-battle` (hook above) on an opponent's starship | Rebel Barrier on a just-deployed TIE (Light), Imperial Barrier on an X-wing (Dark): earned; Rebel Barrier on General Tagge: nothing |
| collision-course | Collision Course | 3 | Light Side | `LostCardFromTableResult` of an opponent's starship with source card Collision! | destiny 1 vs 2 TIEs, Dark loses one: earned; destiny 2: nothing |
| out-of-control | Out Of Control | 3 | Dark Side | `LostCardFromTableResult` of an opponent's starfighter with a source card whose title starts "I've Got A Problem Here" (so the Reflections combo counts) | destiny 5 vs X-wing maneuver 4: earned; destiny 4: nothing |
| corellian-slip | Corellian Slip | 3 | Light Side | card facts `tallon-roll-failed` / `tallon-roll-canceled` (hooks above), for the Tallon Roll player's opponent | Tallon Roll loses the TIE: earned; It's A Hit! cancels it: earned; Tallon Roll succeeds: nothing |
| strike-and-fade | Strike And Fade | 3 | Light Side | `HitResult` during a battle where your starship's weapon hits an opponent's starship (remembered for the battle); card fact `hit-and-run` (hook above) while one of those starships is now away from the battle location | A-wing Cannon hits a TIE, Hit And Run moves the A-wing to Kessel: earned; cannon misses: nothing |

Test count: 23 files, 75 tests (each file: catalog row, earned with the right seat only, a near miss; Generic rows test both seats). Whole achievement suite with Maven (`-pl gemp-swccg-server -am`): 1832 tests, 0 failures, 0 errors. `achaudit.py`: all 23 rows "meets standard", harness `FleetHarness` clean.

## Notes and things Bill may want to look at

- **Massing Near Sullust (test only):** in the test scenario GEMP offers no deploy action for a Mon Calamari Star
  Cruiser (9_79, 107_1) or Home One (9_74) from hand, even at Mon Calamari with enough Force, while a Corellian
  Corvette or Nebulon-B Frigate deploys fine there. So the test plays the moment as a move (Sullust -> Mon Calamari);
  the module counts deploys and moves alike. Worth a look as a possible card bug: the
  [Mon Calamari Star Cruiser](https://wiki.swccg.com/wiki/Mon_Calamari_Star_Cruiser) says "Deploys only at Mon Calamari
  or any Rebel Base", and [Home One](https://wiki.swccg.com/wiki/Home_One) has no deploy restriction.
- **Too Close To The System:** any card that stops an opponent's starship from battling through the may-not-battle
  effects counts (Rebel Barrier, Imperial Barrier, Egregious Pilot Error, Perimeter Patrol and others using the same
  effects), which is what the wording says. Egregious Pilot Error and Perimeter Patrol are not covered by a test.
- **Corellian Slip:** a Tallon Roll canceled by any card (It's A Hit!, Sense) counts as failed. Immunity (Gold
  Squadron 1, Rayc Ryjerd) stops Tallon Roll from targeting at all, so it cannot produce a failed roll (as the proposal says).
- **Hold Your Fire:** only the Premiere Escape Pod (1_79) and Evacuate? (1_245) relocate characters; the Virtual
  versions of those titles do other things and never earn it.

## Not built

None.
