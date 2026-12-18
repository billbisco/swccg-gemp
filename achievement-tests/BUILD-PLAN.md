# Build plan: Decipher-era achievements (swccg-guild/work#1673)

Bill approved the proposals in `proposals/` (final 18 Dec 2026). They are built in batches. Each batch adds:

- its catalog rows in `src/gemp-swccg-server/src/main/resources/achievements/catalog-bNN.json` (achiever rows and their inverse rows, in proposal order);
- its detection in one class `com.gempukku.swccgo.achievements.modules.BatchNNModule` (implements `AchievementListener`,
  public constructor taking `BattleAchievementWatcher.Earn`; found automatically by `AchievementModules`);
- real-card tests in `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/bNN/` following `README.md`;
- report-only engine hooks only where no existing result or fact says what happened (null-check the listener).

Batches never edit `catalog.json` or `BattleAchievementWatcher.java`, so they can be built in parallel.
A row that cannot be built as written is left out of the batch and listed in the batch ticket for Bill.

| Batch | Proposal file | Sections | Rows (approx.) |
|---|---|---|---|
| b01 | characters-and-factions | Musicians and the Max Rebo Band; Ewoks; Gungans | 18 |
| b02 | characters-and-factions | Naboo; Jawas; Tusken Raiders and banthas; Moisture farmers | 18 |
| b03 | characters-and-factions | Jabba's court and the Audience Chamber, first half of the rows | 20 |
| b04 | characters-and-factions | Jabba's court and the Audience Chamber, second half | 21 |
| b05 | characters-and-factions | Little-loved species; Many groups (rainbow decks); Excluding characters from battle | 17 |
| b06 | characters-and-factions | Droids; Troopers and army units; Jedi, Sith and officers | 21 |
| b07 | characters-and-factions | Professions | 14 |
| b08 | ground-war | Walkers; Snowspeeders and other T-47s; Speeder bikes and the Endor ground war | 17 |
| b09 | ground-war | Imperial command and leaders; Troopers and infantry; Artillery, mines and ground weapons | 21 |
| b10 | ground-war | Battle of Naboo; Transports, skiffs, sandcrawlers, landspeeders, swoops and cloud cars | 19 |
| b11 | ground-war | Matching pilots and named crews; Vehicle decks in general | 10 |
| b12 | space-and-admirals-orders | 1. Snub fighters; 3. Matching pilots and named starships | 22 |
| b13 | space-and-admirals-orders | 2. TIEs and the Imperial starfighter corps | 14 |
| b14 | space-and-admirals-orders | 4. Capital starships and fleets | 20 |
| b15 | space-and-admirals-orders | 5. Starship weapons (incl. Direct Hit); 6. Space battles, systems and film battles | 14 |
| b16 | space-and-admirals-orders | 7. Admirals and fleet command; 8. Admiral's Orders (all) | 24 |
| b17 | strategy-and-card-types | 1. Force retrieval; 3. Force generation; 5. Mains decks; 6. Interrupt-heavy play | 19 |
| b18 | strategy-and-card-types | 2. Game results and play styles | 17 |
| b19 | strategy-and-card-types | 4. Hand and pile play; 7. Effects, Defensive Shields and variety; 14. Locations | 16 |
| b20 | strategy-and-card-types | 8. Epic Events and signature Effects, first half | 12 |
| b21 | strategy-and-card-types | 8. Epic Events and signature Effects, second half | 12 |
| b22 | strategy-and-card-types | 9. Objectives: second rows; 13. Jedi Tests #1 to #4 | 13 |
| b23 | strategy-and-card-types | 10. Creatures; 11. Devices | 18 |
| b24 | strategy-and-card-types | 12. Weapons not yet covered; 15. Podracing and Senate extras; 16. Equipment and starship devices | 22 |

After each batch merges: deploy Test then Play, add its rows to the wiki Achievements page (pictures shown as a dash),
list its rows for pictures on swccg-guild/work#1661, close the batch ticket.
