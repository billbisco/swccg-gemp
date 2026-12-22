# Batch 4 — Ships and places

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 4 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`ShipsGroupAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/ShipsGroupAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: done: all 37 rows have real-card tests (Claude, 15 Dec 2026); rows 38–40 are later inverse rows, also done.**

37 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/ships`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `stay-on-target` (3) **Stay On Target** | You make an Attack Run. | [Attack Run](https://swccg.com/wiki/Attack_Run) | Done. Earned on a hit, a miss and a shot-down lead; Light only (Attack Run is a Light Epic Event). Near miss: That Thing's Operational. |
| 2 | `pull-up` (1) **Pull Up** | Your starfighter is lost in the trench during an Attack Run. | [Attack Run](https://swccg.com/wiki/Attack_Run) | Done. A TIE in the trench shoots down the lead X-wing during Provide Cover (TrenchHarness). Light only: only Dark weapons fire in a run. |
| 3 | `fast-enough-for-you` (5) **Fast Enough For You** | You complete a Kessel Run and retrieve Force. | [Kessel Run](https://swccg.com/wiki/Kessel_Run) | Done. Light only (Kessel Run is Light). Code fix: one RetrieveForceResult per card retrieved reported it 3 times; now counted once per run. |
| 4 | `the-spice-mines` (1) **The Spice Mines** | Your starship is lost on a Kessel Run. | [Kessel Run](https://swccg.com/wiki/Kessel_Run) | Done. Code fix: The Spice Mines was never wired; now earned when a starship is lost to Kessel Run's destiny 0. |
| 5 | `rycars-run` (5) **Rycar's Run** | You complete Rycar's Run and retrieve Force. | [Rycar's Run](https://swccg.com/wiki/Rycar's_Run) | Done. Light only. Counted once per run (same fix as Fast Enough For You). |
| 6 | `they-made-the-run` (1) **They Made The Run** | An opponent completes Rycar's Run and retrieves Force. | [Rycar's Run](https://swccg.com/wiki/Rycar's_Run) | Done. Dark earns it when Light completes Rycar's Run. |
| 7 | `they-do-not-concern-me` (3) **They Do Not Concern Me** | An opponent's starship is lost to asteroid destiny. |  | Done. Both seats: Y-wing and TIE at the Big One, destiny > maneuver at the end of the owner's control phase. |
| 8 | `lost-in-the-field` (1) **Lost In The Field** | Your starship is lost to asteroid destiny. |  | Done. Both seats (same AsteroidHarness). |
| 9 | `ion-control` (3) **Ion Control** | Your Ion Cannon hits a starship. |  | Done. Both seats: Ion Cannon on Devastator, SW-4 Ion Cannon on a Y-wing. Near misses: a miss, and a laser cannon hit. (Plan: Any Ion Cannon hit on a starship (ionized). Near miss: the shot misses.) |
| 10 | `disabled` (1) **Disabled** | Your starship is hit by an Ion Cannon. |  | Done. Both seats. |
| 11 | `crashed` (3) **Crashed** | You crash an opponent's vehicle. |  | Done. Dark: Crash Landing. Light: Ewok Catapult. |
| 12 | `downed` (1) **Downed** | Your vehicle is crashed. |  | Done. Both seats. |
| 13 | `collapsed` (5) **Collapsed** | You collapse a site. | [Proton Bombs](https://wiki.swccg.com/wiki/Proton_Bombs), [Collapsing Corridor](https://wiki.swccg.com/wiki/Collapsing_Corridor) | Done. Reworked by Bill 17 Dec 2026 (swccg-guild/work#1673; was "Your Proton Bombs collapse an interior site."): any card that collapses a site, own site included. Dark only in practice (both cards are Dark). Tests: bombs collapse the Cantina; Collapsing Corridor collapses Light's Echo Corridor and Dark's own Echo Command Center; near misses destiny 4 (bombs) and 2 (Corridor). |
| 14 | `bombing-run` (5) **Bombing Run** | You win a battle at a Bombing Run. | [Bombing Run](https://swccg.com/wiki/Bombing_Run) | Done. Both seats win a battle at Tatooine: Dune Sea with Bombing Run; near miss: the same win at Jawa Camp. |
| 15 | `revolution` (3) **Revolution** | You rotate a location with Revolution. | [Revolution](https://swccg.com/wiki/Revolution) | Done. Light only (Revolution is Light). Rotating its own location also counts. |
| 16 | `turned-around` (1) **Turned Around** | Your location is rotated by Revolution. | [Revolution](https://swccg.com/wiki/Revolution) | Done. Both seats: the rotated location's owner earns it, whoever deployed Revolution. |
| 17 | `location-location-location` (3) **Location, Location, Location** | You deploy 3 locations in one turn. |  | Done. Both seats; 5 locations report it on the 3rd, 4th and 5th; the count resets next turn. (Plan: At least 3 locations deployed by one player in one turn. Near miss: 2.) |
| 18 | `system-after-system` (5) **System After System** | You deploy 5 locations in one turn. |  | Done. Both seats; also asserts the 3+ row. (Plan: At least 5. Assert the 3+ row too. Near miss: 4.) |
| 19 | `they-built-it` (1) **They Built It** | An opponent deploys 3 or more locations in one turn. |  | **Retired** (Bill, 18 Dec 2026, dropped: inverse row with no signature card). No longer earned; the catalog row stays flagged `"retired": true` so awards stored before then still show. Tests now prove the moment earns nothing. |
| 20 | `picked-up` (3) **Picked Up** | Your mouse droid picks up an opponent's Utinni Effect. | [Mouse Droid](https://swccg.com/wiki/Mouse_Droid) | Done. Dark only (MSE-6 is Dark): the mouse relocates Light's Yerka Mig onto itself. Near miss: declining. |
| 21 | `new-order` (3) **New Order** | You change the order of the sites on the table. |  | Done. Dark: Retract The Bridge. Light: General Solomahal. Code fix: choosing the same order no longer earns it. |
| 22 | `laser-cannon` (1) **Laser Cannon** | You fire a laser cannon. |  | Done. Both seats (Quad Laser Cannon, Enhanced TIE Laser Cannon), earned on a miss too. Near miss: Ion Cannon. (Plan: Any weapon with the Laser Cannon keyword. Near miss: a non-laser starship weapon.) |
| 23 | `aboard` (1) **Aboard** | You deploy a droid to a starship or vehicle. |  | Done. Both seats (R2-X2, R1-G4). Near miss: the droid deployed to a site. |
| 24 | `tractor-beam` (5) **Tractor Beam** | Your tractor beam captures a starship. |  | Done. Dark only (tractor beams are Dark). A capture is a seize: the Corvette becomes Dark's. |
| 25 | `caught-in-the-beam` (1) **Caught In The Beam** | Your starship is captured by a tractor beam. |  | Done. Light only, as above. |
| 26 | `squadron` (3) **Squadron** | You replace starfighters with a squadron, or you deploy a squadron. |  | Done. Light replaces 3 Y-wings; Dark deploys The Emperor's Shield. Code fix: deploying a squadron (the catalog's second clause) was not wired. |
| 27 | `docking-bay` (3) **Docking Bay** | Your Ketwol or Brangus Glee exchanges a docking bay with the top card of your Lost Pile. | [Ketwol](https://swccg.com/wiki/Ketwol), [Brangus Glee](https://swccg.com/wiki/Brangus_Glee) | Done. Both seats (Ketwol, Brangus Glee). Near miss: Brangus Glee (V)'s random-card exchange. |
| 28 | `forfeit-zero` (3) **Forfeit Zero** | Your Tarn Mison makes the characters aboard a starship forfeit = 0. | [Tarn Mison](https://swccg.com/wiki/Tarn_Mison) | Done. Light only (Tarn Mison is Light). Near miss: Luke pilots instead. |
| 29 | `i-did-it` (5) **I Did It!** | You win Boonta Eve Podrace. | [Boonta Eve Podrace](https://swccg.com/wiki/Boonta_Eve_Podrace) | Done. Both seats (Anakin's Podracer 25; Sebulba's Podracer 29). Near miss: 24. |
| 30 | `youre-bantha-fodder` (1) **You're Bantha Fodder** | You lose Boonta Eve Podrace. | [Boonta Eve Podrace](https://swccg.com/wiki/Boonta_Eve_Podrace) | Done. Both seats. |
| 31 | `its-skywalker` (3) **It's Skywalker** | You draw 3 race destiny in one podrace draw. | [Boonta Eve Podrace](https://swccg.com/wiki/Boonta_Eve_Podrace) | Done. Light only (Anakin's Podracer draws 3 after trailing). Near miss: the usual 2. |
| 32 | `move-move-move` (5) **Move! Move! Move!** | Your Deactivate The Shield Generator blows away Endor: Bunker. | [Deactivate The Shield Generator](https://swccg.com/wiki/Deactivate_The_Shield_Generator) | Done. Light only. Light's own Bunker also counts. |
| 33 | `yee-haaa` (5) **Yee-haaa!** | Your piloted starfighter blows away the Death Star II with That Thing's Operational. | [That Thing's Operational](https://swccg.com/wiki/That_Thing's_Operational) | Done. Light only. Near miss: 3 + 4 + 1 (Reactor Core) = 8. |
| 34 | `now-this-is-podracing` (5) **Now This Is Podracing!** | Your Bravo Fighter blows away the Blockade Flagship. | [Bravo Fighter](https://swccg.com/wiki/Bravo_Fighter), [Blockade Flagship](https://swccg.com/wiki/Blockade_Flagship) | Done. Light only. Near miss: destiny 6. |
| 35 | `the-shield-is-down` (1) **The Shield Is Down** | An opponent's Deactivate The Shield Generator blows away your Endor: Bunker. | [Deactivate The Shield Generator](https://swccg.com/wiki/Deactivate_The_Shield_Generator) | Done. Dark only; nobody earns it when Light blows away its own Bunker. |
| 36 | `fully-armed-and-operational` (1) **Fully Armed and Operational** | An opponent blows away your Death Star II. | [That Thing's Operational](https://swccg.com/wiki/That_Thing's_Operational) | Done. Dark only. |
| 37 | `they-all-broke-ed` (1) **They All Broke-ed** | An opponent blows away your Blockade Flagship. | [Blockade Flagship](https://swccg.com/wiki/Blockade_Flagship) | Done. Dark only. |
| 38 | `here-they-come` (1) **Here They Come!** | An opponent wins a battle against you at a Bombing Run. | [Bombing Run](https://wiki.swccg.com/wiki/Bombing_Run) | **Done.** Inverse row of `bombing-run` (second pass): the battle's loser earns it. Both sides tested. Near miss: the same loss at a site without Bombing Run. |
| 39 | `we-have-no-weapons` (1) **We Have No Weapons** | An opponent blows away a planet system. | [Commence Primary Ignition](https://wiki.swccg.com/wiki/Commence_Primary_Ignition), [Alderaan](https://wiki.swccg.com/wiki/Alderaan), [Dantooine](https://wiki.swccg.com/wiki/Dantooine) | **Done.** Inverse row of `fear-will-keep-the-local-systems-in-line` (second pass): the opponent of the player who blew it away. Counts each planet. Near miss: a missed Superlaser shot. |
| 40 | `cave-in` (1) **Cave-In** | Your site is collapsed. | [Proton Bombs](https://wiki.swccg.com/wiki/Proton_Bombs), [Collapsing Corridor](https://wiki.swccg.com/wiki/Collapsing_Corridor) | **Done.** Inverse row of `collapsed` (Bill 17 Dec 2026, swccg-guild/work#1673): the owner of a site an opponent collapses earns it. Light in practice. Near misses: Dark collapsing its own War Room, bombs drawing 4. |

Changed by Bill 21 Dec: Aboard counts a droid deployed to a vehicle too. New test: R2-X2 deployed aboard a [SoroSuub V-35 Landspeeder](https://swccg.com/wiki/SoroSuub_V-35_Landspeeder) (1_151).
