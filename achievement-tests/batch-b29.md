# Batch b29 (swccg-guild/work#1718, part of #1707)

Source: [proposals/pass3-factions-and-classes.md](proposals/pass3-factions-and-classes.md) sections F (Starships) and G (Vehicles), and [proposals/pass3-locations-and-combos.md](proposals/pass3-locations-and-combos.md) sections B2 (combo-card rows) and B3 (starting credits). No row in these sections has an inverse row (each says "none" with its §3 reason).
Detection: `achievements/modules/Batch29Module.java`. Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b29/` (harnesses `B29Harness`, `CreditsHarness`, `KesselRunHarness`).

| id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| black-squadron | Black Squadron | 3 | Dark Side | `PlayCardResult` / moves of a Black Squadron TIE, a Death Star Assault Squadron or a pilot aboard one: count the owner's piloted `Filters.Black_Squadron_tie` (+3 per Death Star Assault Squadron) | 4: third piloted TIE deploys; DSAS alone = 3; unpiloted Black 2 does not count |
| forward-scouts | Forward Scouts | 3 | Dark Side | `PlayCardResult.isAsReact()` to a system/sector where the player's TIE Vanguard is | 3: TIE Vanguard's react deploy; Slave I reacts to a system without the Vanguard |
| planetary-assault | Planetary Assault | 3 | Dark Side | `BattleEndedResult` at a planet site; the winner has a Victory-class Star Destroyer at `Filters.relatedSystem(site)` | 3: VSD at Tatooine; VSD at Kessel |
| escort-frigate | Escort Frigate | 3 | Light Side | `PlayCardResult` of a Nebulon-B / modified Nebulon-B: 3+ on table | 4: third frigate; Redemption counts; 2 frigates + corvette |
| on-a-diplomatic-mission | On A Diplomatic Mission | 3 | Light Side | `PlayCardResult` of a Corellian corvette: 3+ on table, one `Filters.Tantive_IV` | 3: with Tantive IV; 3 corvettes without it |
| dark-force | Dark Force | 3 | Dark Side | deploy or move of a Dreadnaught-Class Heavy Cruiser (model type): 2+ of the owner's at that system | 3: second at Kessel; split over 2 systems |
| restricted-jamming-technology | Restricted Jamming Technology | 1 | Dark Side | `PlayCardResult.isAsReact()` of the owner's `Filters.Slave_I` (it deploys with its pilot simultaneously) | 3: react with Boba Fett; normal deploy-phase deploy |
| underworld-channels | Underworld Channels | 3 | Light Side | `LostForceResult` whose source is the player's LE-BO2D9 and loser the opponent | 3: after a completed Kessel Run; no run, no action offered |
| across-the-dune-sea | Across The Dune Sea | 3 | Generic | `BattleEndedResult` at a site: one of the winner's participating vehicles has 3+ non-captive characters attached | 4: Dark Skiff; Light Skiff; 2 aboard + 1 beside |
| two-halves | Two Halves | 3 | Generic | `PlayCardResult` (play or deploy) of a card with 2+ titles (or " & " in the title): 3 different titles per player per game | 4: three Light and three Dark combo Effects; 2 combos + Aim High |
| better-together | Better Together | 5 | Generic | existing `battle-destiny-added` fact from Gift Of The Mentor & Skywalkers / Dark Collaboration & Charming To The Last; sums that source's `NUM_BATTLE_DESTINY_DRAWS` modifiers: 4+ | 4: Light +4; Dark +4 with Leia; Light +2 |
| fast-on-the-draw | Fast On The Draw | 3 | Generic | new `fast-on-the-draw` card fact (hooks below) | 6: Quick Draw blaster; Quick Reflexes Hidden Weapons; Quick Reflexes Blaster Rifle; Quick Reflexes & All Wrapped Up; blaster from hand |
| no-time-to-discuss-this-as-a-committee | No Time To Discuss This As A Committee | 3 | Light Side | existing `battle-damage-canceled\|N` fact (N > 0) whose source carries the title We're Leaving | 4: We're Leaving; Credits Will Do Fine & We're Leaving; Light-initiated battle |
| theres-nothing-for-me-here-now | There's Nothing For Me Here Now | 3 | Light Side | on `BattleInitiatedResult` and `BattleResultDeterminedResult`: the player's participating Luke has a POWER modifier whose source is their own (lost) Owen Lars / Beru Lars (titles, so the Reflections II combo counts) | 3: Owen lost in Dark's battle, then Luke battles; Owen lost in Light's own turn |
| dont-get-technical-with-me | Don't Get Technical With Me | 3 | Light Side | new `artoo-no-battle-destiny` card fact | 3: played with R2-D2 + C-3PO; option not offered without C-3PO |
| paid-in-full | Paid In Full | 1 | Generic | new `credits-spent\|S\|B` fact: S == B > 0 | 4: Light 2+3; Dark 2+3; Light 2 of 5 |
| money-well-spent | Money Well Spent | 1 | Generic | new `bought-with-credits\|N` card facts; ticked off on `PlayCardResult`; earned when the last of 2+ is played | 4: Light both; Dark both; Light only one |
| big-spender | Big Spender | 1 | Generic | the same `bought-with-credits\|N` fact with N >= 4 | 4: Revolution; Security Precautions; 3 + 2 |

## Engine hooks (report only, null-checked listener)

- `gemp-swccg-cards/.../set4/light/Card4_032.java` (Quick Draw) and `set15/light/Card15_030.java` (Crack Shot & Quick Draw): `DeployCardFromLostPileEffect.cardDeployed` reports `fast-on-the-draw` when the blaster is in play. GEMP gives no way to tell which card deployed a card from the Lost Pile.
- `set6/dark/Card6_146.java` (Quick Reflexes): a `PassthruEffect` after the Hidden Weapons take reports `fast-on-the-draw` if the card is in hand (the explicit-card take path never fills `cardsTakenIntoHand`); the blaster branch reports through `cardDeployed`.
- `set15/dark/Card15_200.java` (Quick Reflexes & All Wrapped Up): `cardTakenIntoHand` reports `fast-on-the-draw`.
- `set6/light/Card6_060.java` (Artoo, I Have A Bad Feeling About This): its "opponent draws no battle destiny" option reports `artoo-no-battle-destiny`.
- `gemp-swccg-logic/.../pregame/PlayersShuffleAndDrawStartingHandGameProcess.java`: after a credit purchase, one `bought-with-credits|N` card fact per card bought and one `credits-spent|S|B` fact. No result existed for the purchase.

## Notes

- Crack Shot & Quick Draw (15_30) counts for Fast On The Draw: its text is the Quick Draw half ("deploy a blaster from your Lost Pile"), per the combo-card credit rule.
- Dark Force counts only the model type Dreadnaught-Class Heavy Cruiser, as the row says (not Mandator IV / Mega-class Virtual "Dreadnaughts").
- No Time To Discuss needs some damage left to cancel (N > 0), which is what the card's own condition requires anyway.

## Removed by Bill (19 Dec)

- **Put Captain Solo In The Cargo Hold** (3, Dark Side, "Your character aboard your Slave I escorts a captive."). Bill kept Restricted Jamming Technology as the Slave I row instead ("This one is better as it's a usability that the card Boba Fett in Slave I doesn't have"). It was built and then removed before merge (catalog row, detection and tests); it was never live, so it is deleted rather than retired.

## Not built

None.
