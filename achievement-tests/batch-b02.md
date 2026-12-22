# Batch b02: Naboo, Jawas, Tusken Raiders and banthas, moisture farmers

Ticket swccg-guild/work#1679 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
sections "Naboo: Queen, handmaidens and Royal Naboo Security", "Jawas", "Tusken Raiders and banthas" and "Moisture
farmers". Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b02.json` (group People).
Detection: `com.gempukku.swccgo.achievements.modules.Batch02Module`. Tests:
`src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b02/` (shared table: `B02Table`). Every row is
earned at most once per player per game. No row in these sections has an inverse row (all "none" in the proposal).

Board rows are checked only when a character, vehicle, Jawa Siesta or Jawa Pack is deployed or finishes a move, and
only for that card's owner.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| this-is-my-decoy | This Is My Decoy | 3 | Light Side | Board check: your Amidala and 2 or more of your other handmaidens at one site. | 3: catalog; Saché deployed beside Queen Amidala and Sabé; near miss: Rebel Trooper instead of a 2nd handmaiden |
| the-queens-decoy | The Queen's Decoy | 3 | Light Side | `PlacedCardOutOfPlayFromTableResult` of Sabé caused by Sabé herself, then that player's next deploy is Amidala from Reserve Deck or Lost Pile. | 3: catalog; Sabé's action deploys Queen Amidala from Reserve Deck; near miss: Amidala deployed from hand beside Sabé |
| we-are-brave-your-highness | We Are Brave, Your Highness | 3 | Light Side | Board check: 3 or more of your Royal Naboo Security characters at Naboo locations. | 4: catalog; Perosei is the 3rd at Theed Palace Throne Room; near misses: Perosei to Cloud City, Rebel Trooper as the 3rd |
| weapon-training | Weapon Training | 3 | Light Side | `LostForceResult` whose source card is Captain Panaka (his "hit with a blaster" trigger), lost by an opponent, 2nd Force lost. | 3: catalog; Panaka's Blaster hits a Stormtrooper, Dark loses 2; near miss: Panaka, Protector Of The Queen makes the same hit (no Force loss text) |
| utinni | Utinni! | 3 | Generic | `BattleEndedResult`: winner's participating characters (at least 1) are all Jawas. | 4: catalog; 3 Light Jawas win; 3 Dark Jawas win; near miss: 2 Jawas + Rebel Trooper win |
| scavengers | Scavengers | 3 | Generic | Board check: 3 or more of your Jawa characters on table. | 5: catalog; Kalit 3rd (Light); Wittin 3rd (Dark); near misses: Rebel Trooper as 3rd, opponent's Jawas on the site |
| jawa-siesta | Jawa Siesta | 3 | Generic | Board check: your Jawa Siesta / Jawa Pack has Kalit's / Wittin's "doubled" game text modification (no Jawa count). | 5: catalog; Kalit deployed with Jawa Siesta on table (Light); Wittin with Jawa Pack (Dark); Kalit with only 1 other Jawa still earns it; near miss: Jawas without Kalit |
| hero-of-the-dune-sea | Hero Of The Dune Sea | 3 | Generic | `HitResult` by a Jawa weapon on an opponent's character; `ExcludedFromBattleResult` whose excluding card is a Jawa weapon; new card fact `jawa-weapon-steal` (Jawa Ion Gun stole the droid). | 6: catalog; Jawa Blaster hits Rebel Trooper (Dark); Jawa Ion Gun steals R1-G4 (Light); Jawa Ion Gun excludes Stormtrooper (Light); near misses: Jawa Blaster misses, Ion Gun destiny ≠ defense value |
| utinni-utinni | Utinni! Utinni! | 3 | Generic | Card fact `drain-canceled-by` (same report-only hook as b01, in `AbstractInterrupt`) with your Herat or Aved Luun as the granting card, and 3 or more of your Jawas on table. | 4: catalog; Aved Luun's Utinni! cancels Dark's drain (Light); Herat's cancels Light's drain (Dark); near miss: Utinni! cancels Jawa Pack instead |
| sand-people | Sand People | 3 | Dark Side | `BattleEndedResult`: winner's participating characters (at least 1) are all Tusken Raiders; banthas are vehicles, so not checked. | 3: catalog; 2 Tusken Raiders + a Bantha win; near miss: Tusken Raider + Stormtrooper win |
| single-file | Single File | 3 | Dark Side | Board check: 4 or more of your non-unique Tusken Raiders present at one site. | 4: catalog; 4th Tusken Raider deployed; near misses: URoRRuR'R'R (unique) as 4th, 4th at another site |
| bantha-rider | Bantha Rider | 3 | Dark Side | `BattleDestinyDrawsCompleteForPlayerResult`: an active battle-destiny modifier from RR'uruurrr or URoRRuR'R'R's Bantha for that player, and the player drew more battle destiny than they would have without it. No hook. | 5: catalog; RR'uruurrr riding a Bantha; URoRRuR'R'R riding his Bantha; near misses: RR'uruurrr beside (not riding) the Bantha, the added destiny not drawn |
| knocked-away | Knocked Away | 3 | Dark Side | New card fact `knocked-away` (target character) once Gaderffii Stick's "knocked away" modifier is added; target is an opponent's character. | 3: catalog; destiny 3 + 3 knocks away a Rebel Trooper's Blaster Rifle; near miss: total 5 |
| scavenged | Scavenged | 3 | Dark Side | New card fact `scavenged\|n` from Tusken Scavengers: n = cards found now in the opponent's Lost Pile or (stolen with Skrilling) in your Used Pile; 2 or more. | 4: catalog; 2 Blaster Rifles lost; 2 stolen with Skrilling; near miss: only 1 rifle lost |
| those-units-on-the-south-ridge | Those Units On The South Ridge | 3 | Light Side | `ForceDrainCompletedResult` at any exterior site with your Vaporator and your Hydroponics Station attached to it. | 5: catalog; drain at the Marketplace with both devices; drain at Endor: Dense Forest (off Tatooine) with both; near misses: interior site with both, Vaporator only |
| power-converters | Power Converters | 3 | Light Side | Board check: 3 or more of your characters titled Moisture Farmer. | 3: catalog; 3rd Moisture Farmer deployed; near miss: Ardon "Vapor" Crell as the 3rd |
| only-one-more-season | Only One More Season | 3 | Light Side | `RetrieveForceResult` from your Harvest reaching 4 cards retrieved. | 3: catalog; Owen and Beru at Lars' Moisture Farm, 4 retrieved; near miss: Beru elsewhere, 2 retrieved |
| vapor | Vapor | 3 | Light Side | Board check: your Ardon Crell at an Audience Chamber and 2 or more of your Moisture Farmers on table. | 4: catalog; Ardon deployed to the Audience Chamber; near misses: Ardon at the Marketplace, only 1 farmer |

Total: 18 rows (18 achiever rows, no inverse rows), 69 tests.

## Engine hooks (report only, each null-checks the achievement listener)

- `AbstractInterrupt` (granted "Cancel Force drain" actions): reports `drain-canceled-by` with each card whose
  `MayPlayToCancelForceDrainModifier` allowed the play, after the drain is canceled. **Identical to batch b01's
  hook** (copied byte for byte from b01's commit), so the two branches merge cleanly.
- `FireWeaponActionBuilder.buildFireWeaponGaderffiStickAction`: `knocked-away` with the target, after the "may not be
  fired" modifier is added.
- `FireWeaponActionBuilder.buildFireWeaponJawaIonGunAction`: `jawa-weapon-steal` with the droid, after it is stolen
  (the existing `StolenResult` carries no source card, and the weapon-firing state is already cleared by then).
- `Card1_275` Tusken Scavengers: `scavenged|n` after the cards found are made lost or stolen.

## Notes for Bill

- Changed by Bill 21 Dec 2026: Scavengers is "You have 3 or more Jawas on table." (was 4). Jawa Siesta drops the Jawa
  count: "Your Kalit's Jawa Siesta or your Wittin's Jawa Pack is on table doubled." ("doubled" unchanged). Those Units
  On The South Ridge drops Tatooine: "You Force drain at an exterior site where you have a Vaporator and a Hydroponics
  Station." (so a Farm that lets the devices deploy elsewhere works); section Force (was Locations), as it no longer
  names a location.

- **Jawa Siesta: "doubled" is one card, not two copies.** The proposal's "How GEMP sees it" said "2 copies of Jawa
  Siesta"; Kalit's text makes your one Jawa Siesta "doubled" (GEMP doubles its forfeit bonus). Built to the card text
  and the row's wording ("is on table doubled"): one Jawa Siesta with Kalit (or Jawa Pack with Wittin) on table.
- **Bantha Rider** counts only when the added battle destiny is actually drawn (a player who passes on drawing it does
  not earn the row). Say if "adds" should count without the draw.
- **The Queen's Decoy** in GEMP: Sabé's action deploys Amidala from Reserve Deck or Lost Pile; both count.

## Not built

None.
