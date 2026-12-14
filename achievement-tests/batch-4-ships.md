# Batch 4 — Ships and places

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 4 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`ShipsGroupAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/ShipsGroupAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: ready: no questions**

37 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/ships`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `stay-on-target` (3) **Stay On Target** | You make an Attack Run. | [Attack Run](https://swccg.com/wiki/Attack_Run) |  |
| 2 | `pull-up` (1) **Pull Up** | Your starfighter is lost in the trench during an Attack Run. | [Attack Run](https://swccg.com/wiki/Attack_Run) |  |
| 3 | `fast-enough-for-you` (5) **Fast Enough For You** | You complete a Kessel Run and retrieve Force. | [Kessel Run](https://swccg.com/wiki/Kessel_Run) |  |
| 4 | `the-spice-mines` (1) **The Spice Mines** | Your starship is lost on a Kessel Run. | [Kessel Run](https://swccg.com/wiki/Kessel_Run) |  |
| 5 | `rycars-run` (5) **Rycar's Run** | You complete Rycar's Run and retrieve Force. | [Rycar's Run](https://swccg.com/wiki/Rycar's_Run) |  |
| 6 | `they-made-the-run` (1) **They Made The Run** | An opponent completes Rycar's Run and retrieves Force. | [Rycar's Run](https://swccg.com/wiki/Rycar's_Run) |  |
| 7 | `they-do-not-concern-me` (3) **They Do Not Concern Me** | An opponent's starship is lost to asteroid destiny. |  |  |
| 8 | `lost-in-the-field` (1) **Lost In The Field** | Your starship is lost to asteroid destiny. |  |  |
| 9 | `ion-control` (3) **Ion Control** | Your Ion Cannon hits a starship. |  | Any Ion Cannon hit on a starship (ionized). Near miss: the shot misses. |
| 10 | `disabled` (1) **Disabled** | Your starship is hit by an Ion Cannon. |  |  |
| 11 | `crashed` (3) **Crashed** | You crash an opponent's vehicle. |  |  |
| 12 | `downed` (1) **Downed** | Your vehicle is crashed. |  |  |
| 13 | `collapsed` (5) **Collapsed** | Your Proton Bombs collapse an interior site. | [Proton Bombs](https://swccg.com/wiki/Proton_Bombs) |  |
| 14 | `bombing-run` (5) **Bombing Run** | You win a battle at a Bombing Run. | [Bombing Run](https://swccg.com/wiki/Bombing_Run) |  |
| 15 | `revolution` (3) **Revolution** | You rotate a location with Revolution. | [Revolution](https://swccg.com/wiki/Revolution) |  |
| 16 | `turned-around` (1) **Turned Around** | Your location is rotated by Revolution. | [Revolution](https://swccg.com/wiki/Revolution) |  |
| 17 | `location-location-location` (3) **Location, Location, Location** | You deploy 3 locations in one turn. |  | At least 3 locations deployed by one player in one turn. Near miss: 2. |
| 18 | `system-after-system` (5) **System After System** | You deploy 5 locations in one turn. |  | At least 5. Assert the 3+ row too. Near miss: 4. |
| 19 | `they-built-it` (1) **They Built It** | An opponent deploys 3 or more locations in one turn. |  |  |
| 20 | `picked-up` (3) **Picked Up** | Your mouse droid picks up an opponent's Utinni Effect. | [Mouse Droid](https://swccg.com/wiki/Mouse_Droid) |  |
| 21 | `new-order` (3) **New Order** | You change the order of the sites on the table. |  |  |
| 22 | `laser-cannon` (1) **Laser Cannon** | You fire a laser cannon. |  | Any weapon with the Laser Cannon keyword. Near miss: a non-laser starship weapon. |
| 23 | `aboard` (1) **Aboard** | You deploy a droid to a starship. |  |  |
| 24 | `tractor-beam` (5) **Tractor Beam** | Your tractor beam captures a starship. |  |  |
| 25 | `caught-in-the-beam` (1) **Caught In The Beam** | Your starship is captured by a tractor beam. |  |  |
| 26 | `squadron` (3) **Squadron** | You replace starfighters with a squadron, or you deploy a squadron. |  |  |
| 27 | `docking-bay` (3) **Docking Bay** | Your Ketwol or Brangus Glee exchanges a docking bay with the top card of your Lost Pile. | [Ketwol](https://swccg.com/wiki/Ketwol), [Brangus Glee](https://swccg.com/wiki/Brangus_Glee) |  |
| 28 | `forfeit-zero` (3) **Forfeit Zero** | Your Tarn Mison makes the characters aboard a starship forfeit = 0. | [Tarn Mison](https://swccg.com/wiki/Tarn_Mison) |  |
| 29 | `i-did-it` (5) **I Did It!** | You win Boonta Eve Podrace. | [Boonta Eve Podrace](https://swccg.com/wiki/Boonta_Eve_Podrace) |  |
| 30 | `youre-bantha-fodder` (1) **You're Bantha Fodder** | You lose Boonta Eve Podrace. | [Boonta Eve Podrace](https://swccg.com/wiki/Boonta_Eve_Podrace) |  |
| 31 | `its-skywalker` (3) **It's Skywalker** | You draw 3 race destiny in one podrace draw. | [Boonta Eve Podrace](https://swccg.com/wiki/Boonta_Eve_Podrace) |  |
| 32 | `move-move-move` (5) **Move! Move! Move!** | Your Deactivate The Shield Generator blows away the Bunker. | [Deactivate The Shield Generator](https://swccg.com/wiki/Deactivate_The_Shield_Generator) |  |
| 33 | `yee-haaa` (5) **Yee-haaa!** | Your piloted starfighter blows away the Death Star II with That Thing's Operational. | [That Thing's Operational](https://swccg.com/wiki/That_Thing's_Operational) |  |
| 34 | `now-this-is-podracing` (5) **Now This Is Podracing!** | Your Bravo Fighter blows away the Blockade Flagship. | [Bravo Fighter](https://swccg.com/wiki/Bravo_Fighter), [Blockade Flagship](https://swccg.com/wiki/Blockade_Flagship) |  |
| 35 | `the-shield-is-down` (1) **The Shield Is Down** | Opponent blows away the Bunker. | [Deactivate The Shield Generator](https://swccg.com/wiki/Deactivate_The_Shield_Generator) |  |
| 36 | `fully-armed-and-operational` (1) **Fully Armed and Operational** | Opponent blows away your Death Star II. | [That Thing's Operational](https://swccg.com/wiki/That_Thing's_Operational) |  |
| 37 | `they-all-broke-ed` (1) **They All Broke-ed** | Opponent blows away your Blockade Flagship. | [Blockade Flagship](https://swccg.com/wiki/Blockade_Flagship) |  |
