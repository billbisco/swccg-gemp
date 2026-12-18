# Batch b12: snub fighters, matching pilots and named starships

Ticket: swccg-guild/work#1689 (part of #1673). Proposal: [space-and-admirals-orders.md](proposals/space-and-admirals-orders.md),
sections "1. Snub fighters and the Rebel starfighter mix" and "3. Matching pilots and named starships".
Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b12.json` (group "Ships and places").
Detection: `com.gempukku.swccgo.achievements.modules.Batch12Module`. Tests: `achievements/b12/` (shared setup in
`SpaceBattleHarness`). Every row is earned at most once per player per game.

No row in these two sections has an inverse row (all say "none" in the Inverse column), so the batch is 22 achiever rows.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| all-fighters-follow-me | All Fighters Follow Me | 3 | Light Side | `BattleEndedResult`: Light won at a system or sector; its participating starships (when the result was determined) cover 3+ of the model filters A-wing, B-wing, X-wing, Y-wing, Z-95. Squadrons carry their class as model types, so they count. | 4: catalog; A-wing + B-wing + X-wing; Y-wing Assault Squadron as the third class; near miss two A-wings + B-wing (2 classes) |
| balanced-attack | Balanced Attack | 3 | Light Side | Card fact `balanced-attack\|n` from Balanced Attack (`Card7_084`, new hook) when its attrition is actually added; n >= 3. | 3: catalog; X-wing + A-wing + B-wing adds 3 (attrition 2 + 3 = 5); near miss two classes add 2 |
| lock-s-foils-in-attack-position | Lock S-foils In Attack Position | 3 | Light Side | `BattleEndedResult`: Light won at a system or sector, in Light's own turn, with 2+ X-wings/B-wings participating, and Light's S-foils on table has its "locked" data set (set by its control-phase action, cleared at the start of Light's next turn). No hook. | 5: catalog; locked + X-wing + B-wing; not used; only one X-wing; won in Dark's next turn |
| green-squadron | Green Squadron | 3 | Light Side | `BattleEndedResult`: Light won at a system or sector and every participating Light starship is an A-wing. | 3: catalog; A-wing + Green Squadron A-wing; near miss with an X-wing |
| gold-squadron | Gold Squadron | 3 | Light Side | Same, all Y-wings (model type; Y-wing Assault Squadron counts). | 3: catalog; Y-wing + Y-wing Assault Squadron; near miss with an X-wing |
| blue-squadron | Blue Squadron | 3 | Light Side | Same, all B-wings (B-wing Attack Squadron counts). | 3: catalog; B-wing + B-wing Attack Squadron; near miss with an X-wing |
| headhunters | Headhunters | 3 | Light Side | Same, all Z-95s (`Filters.Z_95`: Z-95 Headhunter and modified Z-95s such as Tala 1). | 3: catalog; Z-95 + Tala 1; near miss with an X-wing |
| b-wing-barrage | B-wing Barrage | 3 | Light Side | `FiredWeaponResult` during a battle, firing card is a Light B-wing; distinct weapons (card or permanent weapon) per B-wing, reset at each battle start and end; 2 earns. | 4: catalog; torpedoes then ion cannon; near misses torpedoes only, and one weapon in each of two battles |
| green-leaders-shot | Green Leader's Shot | 3 | Light Side | `HitResult` with hit-by card titled A-wing Cannon (Light) and a starfighter or squadron hit. The module sees starship hits directly (the main watcher's onHit ignores them). | 3: catalog; hit with destiny 6; miss with destiny 0 |
| koensayr-line | Koensayr Line | 3 | Light Side | `RetrieveForceResult` with source card titled Koensayr Manufacturing (also as a combo half: Incom Corporation & Koensayr Manufacturing) and a Y-wing as the card retrieved. | 4: catalog; Y-wing retrieved; the combo card retrieves a Y-wing; near miss only an X-wing in the Lost Pile |
| headhunter-cover | Headhunter Cover | 3 | Light Side | Card fact `close-air-support` from Close Air Support (`Card9_032`) and from the combo card Close Air Support & Commando Training (`Card15_028`, same report-only hook) when either "add one battle destiny" action resolves. | 4: catalog; scout at Endor: Back Door adds a destiny with the Z-95 at Endor; the same with the combo card; near miss Z-95 at another system (action not offered) |
| standing-by | Standing By | 3 | Generic | `BattleEndedResult`: winner has 2+ participating starfighters each with a pilot (from `getPilotCardsAboard`) that `isMatchingPair` with it. A permanent pilot does not count as a matching pilot. | 4: catalog; Light Red 1/Red Leader + Gold 1/Dutch; Dark Black 2/DS-61-2 + Black 3/DS-61-3; near miss Luke in Gold 1 |
| man-your-ships | Man Your Ships | 3 | Generic | Card fact `matching-pair-deployed` (new `ReportMatchingPairDeployedEffect`, appended to the deploy action of Squadron Assignments `Card9_039`, Get To Your Ships! `Card14_031` and Combat Response `Card9_121`); counts distinct starfighters per player per game, 3 earns. | 4: catalog; Light three pairs with Squadron Assignments; Dark three pairs with Combat Response; near miss two pairs + a third deployed from hand normally |
| red-five-standing-by | Red Five Standing By | 3 | Light Side | `BattleEndedResult`: Light won with a participating Red 5 (persona) piloted by Luke and with R2-D2 aboard (`Filters.hasAboard`, which includes Artoo-Detoo In Red 5's permanent astromech). | 4: catalog; Red 5 + Luke + R2-D2; Artoo-Detoo In Red 5 + Luke; near miss without R2-D2 |
| wingmen | Wingmen | 3 | Light Side | `ExcludedFromBattleResult`: a Dark starfighter or combat vehicle excluded by a Light card titled Antilles Maneuver. | 3: catalog; TIE Advanced excluded; near miss Antilles Maneuver's Corellian Slip text |
| bravo-squadron | Bravo Squadron | 3 | Light Side | `BattleEndedResult`: Light won at a system and every participating Light starship is an N-1 starfighter. | 3: catalog; Bravo 1/Ric + Bravo 2/Dolphe; near miss with an X-wing |
| shes-got-it-where-it-counts | She's Got It Where It Counts | 3 | Light Side | `PlayCardResult` (deployed): Special Modifications attached to Light's Millennium Falcon (persona). | 3: catalog; on the Falcon; near miss on an X-wing |
| two-of-them-coming-right-at-us | Two Of Them, Coming Right At Us | 3 | Generic | `BattleEndedResult`: winner has exactly 1 participating starship, loser 2+. | 4: catalog; Light A-wing vs two TIEs; Dark Slave I vs X-wing + Y-wing; near miss 1 vs 1 |
| there-will-be-a-substantial-reward | There Will Be A Substantial Reward | 3 | Dark Side | `BattleEndedResult`: Dark won at a system or sector with 2+ participating Slave I, Hound's Tooth, IG-2000, Mist Hunter or Punishing One (by persona, so the "X In Y" versions count). | 3: catalog; Boba Fett In Slave I + Zuckuss In Mist Hunter; near miss Slave I + TIE |
| the-emperors-arrival | The Emperor's Arrival | 3 | Dark Side | `BattleEndedResult`: Dark won at a system with a participating Emperor's Personal Shuttle that has the Emperor aboard. | 3: catalog; Emperor aboard; near miss Vader aboard |
| lord-vaders-shuttle | Lord Vader's Shuttle | 3 | Dark Side | `BattleEndedResult`: Dark won at a system with a participating Vader's Personal Shuttle (persona) that has Vader aboard (pilot or passenger). | 3: catalog; Vader aboard; near miss Emperor aboard |
| it-checks-out | It Checks Out | 1 | Light Side | `PlayCardResult` (deployed): Tydirium. | 3: catalog; Tydirium deployed (with Han aboard); near miss a Y-wing |

## Engine hooks (report-only, listener null-checked)

- `Card7_084` (Balanced Attack): its `AddToAttritionEffect` reports `balanced-attack|<amount>` after adding, only when
  the attrition can apply (Light drew an uncanceled battle destiny, the same check the effect makes).
- `Card9_032` (Close Air Support; `Card15_027` extends it): a `PassthruEffect` after each "add one battle destiny"
  action reports `close-air-support`.
- New `cards/effects/ReportMatchingPairDeployedEffect`, appended after the simultaneous deploy in `Card9_039`
  (Squadron Assignments), `Card14_031` (Get To Your Ships!) and `Card9_121` (Combat Response): reports
  `matching-pair-deployed` with the starfighter when it is on table with a matching pilot aboard.

## Notes for Bill

- **Tydirium (It Checks Out):** GEMP will not deploy Tydirium unpiloted to a system where you have no presence; it
  asks for a pilot to deploy aboard at the same time. The row still earns on any deployment of Tydirium.
- **Standing By:** a starship's permanent pilot is not counted as its matching pilot (the row says "piloted by their
  matching pilot"); GEMP's `Filters.hasMatchingPilotAboard` would have counted every permanent-pilot starfighter, so
  the module checks the pilot characters aboard instead.
- **Balanced Attack:** only the Decipher card (`Card7_084`) is hooked. The two Virtual "Balanced Attack" cards
  (`Card1114_003`, `Card1210_146`) have different game text (corvette/cruiser/frigate) and do not add to attrition.
- **S-foils:** the Virtual S-foils (`Card1271_042`) has different text and never "locks"; only the Decipher card can earn
  Lock S-foils In Attack Position.

## Not built

None. All 22 rows are built and tested.
