# Build plan: Decipher-era achievements (swccg-guild/work#1673)

Bill approved the proposals in `proposals/` (final 18 Dec 2026). They are built in batches. **Status (18 Dec 2026): all 24 batches are merged and live on Play** (each batch's notes are in `batch-bNN.md`; open questions for Bill are on swccg-guild/work#1702). Each batch adds:

- its catalog rows in `src/gemp-swccg-server/src/main/resources/achievements/catalog-bNN.json` (achiever rows and their inverse rows, in proposal order);
- its detection in one class `com.gempukku.swccgo.achievements.modules.BatchNNModule` (implements `AchievementListener`,
  public constructor taking `BattleAchievementWatcher.Earn`; found automatically by `AchievementModules`);
- real-card tests in `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/bNN/` following `README.md`;
- report-only engine hooks only where no existing result or fact says what happened (null-check the listener).

Batches never edit `catalog.json` or `BattleAchievementWatcher.java`, so they can be built in parallel.
A row that cannot be built as written is left out of the batch and listed in the batch ticket for Bill.

| Batch | Proposal file | Sections | Rows (approx.) | Merged |
|---|---|---|---|---|
| b01 | characters-and-factions | Musicians and the Max Rebo Band; Ewoks; Gungans | 18 | [#997](https://github.com/billbisco/swccg-gemp/pull/997) |
| b02 | characters-and-factions | Naboo; Jawas; Tusken Raiders and banthas; Moisture farmers | 18 | [#1000](https://github.com/billbisco/swccg-gemp/pull/1000) |
| b03 | characters-and-factions | Jabba's court and the Audience Chamber, first half of the rows | 20 | [#1003](https://github.com/billbisco/swccg-gemp/pull/1003) |
| b04 | characters-and-factions | Jabba's court and the Audience Chamber, second half | 21 | [#1007](https://github.com/billbisco/swccg-gemp/pull/1007) |
| b05 | characters-and-factions | Little-loved species; Many groups (rainbow decks); Excluding characters from battle | 17 | [#1005](https://github.com/billbisco/swccg-gemp/pull/1005) |
| b06 | characters-and-factions | Droids; Troopers and army units; Jedi, Sith and officers | 21 | [#1006](https://github.com/billbisco/swccg-gemp/pull/1006) |
| b07 | characters-and-factions | Professions | 14 | [#1008](https://github.com/billbisco/swccg-gemp/pull/1008) |
| b08 | ground-war | Walkers; Snowspeeders and other T-47s; Speeder bikes and the Endor ground war | 17 | [#998](https://github.com/billbisco/swccg-gemp/pull/998) |
| b09 | ground-war | Imperial command and leaders; Troopers and infantry; Artillery, mines and ground weapons | 21 | [#1004](https://github.com/billbisco/swccg-gemp/pull/1004) |
| b10 | ground-war | Battle of Naboo; Transports, skiffs, sandcrawlers, landspeeders, swoops and cloud cars | 19 | [#1009](https://github.com/billbisco/swccg-gemp/pull/1009) |
| b11 | ground-war | Matching pilots and named crews; Vehicle decks in general | 10 | [#1011](https://github.com/billbisco/swccg-gemp/pull/1011) |
| b12 | space-and-admirals-orders | 1. Snub fighters; 3. Matching pilots and named starships | 22 | [#999](https://github.com/billbisco/swccg-gemp/pull/999) |
| b13 | space-and-admirals-orders | 2. TIEs and the Imperial starfighter corps | 14 | [#1002](https://github.com/billbisco/swccg-gemp/pull/1002) |
| b14 | space-and-admirals-orders | 4. Capital starships and fleets | 20 | [#1010](https://github.com/billbisco/swccg-gemp/pull/1010) |
| b15 | space-and-admirals-orders | 5. Starship weapons (incl. Direct Hit); 6. Space battles, systems and film battles | 14 | [#1012](https://github.com/billbisco/swccg-gemp/pull/1012) |
| b16 | space-and-admirals-orders | 7. Admirals and fleet command; 8. Admiral's Orders (all) | 24 | [#1014](https://github.com/billbisco/swccg-gemp/pull/1014) |
| b17 | strategy-and-card-types | 1. Force retrieval; 3. Force generation; 5. Mains decks; 6. Interrupt-heavy play | 19 | [#1001](https://github.com/billbisco/swccg-gemp/pull/1001) |
| b18 | strategy-and-card-types | 2. Game results and play styles | 17 | [#1013](https://github.com/billbisco/swccg-gemp/pull/1013) |
| b19 | strategy-and-card-types | 4. Hand and pile play; 7. Effects, Defensive Shields and variety; 14. Locations | 16 | [#1016](https://github.com/billbisco/swccg-gemp/pull/1016) |
| b20 | strategy-and-card-types | 8. Epic Events and signature Effects, first half | 12 | [#1015](https://github.com/billbisco/swccg-gemp/pull/1015) |
| b21 | strategy-and-card-types | 8. Epic Events and signature Effects, second half | 12 | [#1017](https://github.com/billbisco/swccg-gemp/pull/1017) |
| b22 | strategy-and-card-types | 9. Objectives: second rows; 13. Jedi Tests #1 to #4 | 13 | [#1018](https://github.com/billbisco/swccg-gemp/pull/1018) |
| b23 | strategy-and-card-types | 10. Creatures; 11. Devices | 18 | [#1019](https://github.com/billbisco/swccg-gemp/pull/1019) |
| b24 | strategy-and-card-types | 12. Weapons not yet covered; 15. Podracing and Senate extras; 16. Equipment and starship devices | 22 | [#1020](https://github.com/billbisco/swccg-gemp/pull/1020) |

After each batch merges: deploy Test then Play, add its rows to the wiki Achievements page (pictures shown as a dash),
list its rows for pictures on swccg-guild/work#1661, close the batch ticket.
