# Batch b11: the ground war, part 4 (swccg-guild/work#1688, part of #1673)

Proposal: [proposals/ground-war.md](proposals/ground-war.md), sections "Matching pilots and named crews" and
"Vehicle decks in general". 10 achiever rows, no inverse rows (the proposal gives none for these sections), all built.
(The "Collapsed" catalog change in that file was already made in `catalog.json` and is not part of this batch.)

- Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b11.json`
- Detection: `com.gempukku.swccgo.achievements.modules.Batch11Module` (each row at most once per player per game)
- Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b11/` (harnesses `B11Table`, `CombatVehicles`)
- Engine hooks (report only, null-checked listener, no game behaviour changed):
  - `Card3_046` (Nice Of You Guys To Drop By; also used by the Reflections Gold `Card15_110` and the combo
    `Card15_111`, which delegate to it): reports card fact `missing-character-sent-to-used-pile` for the targeted
    character, if it is still missing, as the effect is carried out. The card emits no result for this.
  - `Card4_087` (Dagobah: Swamp): after each 'sink' (both sides of the site), a `PassthruEffect` reports card fact
    `sunk-at-dagobah-swamp` for every starship or vehicle that has left the table. The sink emits no result naming the
    site.

| Id | Name | Points | Side | Group | How it is detected | Tests |
|---|---|---|---|---|---|---|
| matched-up | Matched Up | 3 | Generic | Battle | `BattleResultDeterminedResult` at a site: a winner's participating vehicle with a pilot character aboard for which `isMatchingPair` (Rebel Flight Suit included) | Rogue 1 + Commander Luke (Light) and Blizzard 1 + Veers (Dark) win; Rogue 1 + Zev and a Snowspeeder with only its permanent pilot win and earn nothing |
| weve-found-them | We've Found Them | 3 | Generic | People | `FoundResult` of your own character (search parties, Found Someone You Have, the Virtual Nice Of You Guys); card fact from Nice Of You Guys To Drop By (hook); `CaptureCharacterResult` by the opponent of a character that was missing (`cardWasMissing`, Corporal Oberk) or that this player just found (Hunting Party: found, then captured) | Found Someone You Have and Nice Of You Guys (Light); Corporal Oberk and Hunting Party (Dark); Oberk's failed destiny earns nothing |
| ground-assault | Ground Assault | 1 | Generic | Ships and places | on a vehicle deploy: your `combat_vehicle`s on table, 3+ | 3rd Snowspeeder (Light) / Speeder Bike (Dark) earns; 2 does not |
| armored-column | Armored Column | 3 | Generic | Ships and places | same check, 5+ | 5th earns (both sides); 4 does not |
| mechanized-division | Mechanized Division | 5 | Generic | Ships and places | same check, 7+ | 7th earns (both sides); 6 does not |
| stay-in-formation | Stay In Formation | 3 | Generic | Ships and places | on a vehicle deploy: your non-unique (`!Filters.unique`) vehicles on table grouped by title, 4+ of one title | 4th Snowspeeder (Light) / Speeder Bike (Dark) earns; 3 Snowspeeders + a Sandspeeder does not |
| landspeed-6 | Landspeed 6 | 3 | Generic | Reach | `getLandspeed` >= 6 on your vehicles, checked on deploys, completed moves, embarks and phase starts/ends (so turn-long Interrupts like Accelerate count), until earned | Sensor Panel on a Speeder Bike (Light); R4-M9 aboard a Speeder Bike, Accelerate on a biker-scout-piloted Speeder Bike (Dark); Sensor Panel on a Snowspeeder (5) does not |
| combined-arms | Combined Arms | 5 | Generic | Ships and places | `PlayCardResult` (deployed, incl. the other card of a pair): per player, the set of vehicle subtypes COMBAT/TRANSPORT/SHUTTLE/CREATURE deployed this game | Light over two turns (once only; a 5th vehicle does not repeat it); Dark in one phase; combat + transport + shuttle + a 2nd combat does not |
| crash-site-memorial | Crash Site Memorial | 3 | Light Side | Ships and places | `StackedCardResult` onto a card titled Crash Site Memorial (Traffic Control & Crash Site Memorial counts): stacked cards there now, 3+ | forfeited R4-E1 stacked as the 3rd card earns; as the 2nd does not |
| well-never-get-it-out-now | We'll Never Get It Out Now | 1 | Generic | Ships and places | card fact `sunk-at-dagobah-swamp` (hook above), given to the sunk card's owner | Light's Snowspeeder sinks to Used Pile at end of Light's turn; Dark's Speeder Bike to Lost Pile at end of Dark's turn; Light's Snowspeeder there at end of Dark's turn does not sink |

Test count: 43 tests in 10 files, all passing. `achaudit.py`: all 10 rows "meets standard"; harnesses clean.

## Notes on card behaviour and choices (no question for Bill)

- **Matched Up**: a permanent pilot is not a matching pilot. GEMP's `Filters.hasMatchingPilotAboard` treats a
  permanent pilot as matching, which would give the row to every Snowspeeder or AT-ST scout; the row says "piloted by
  its matching pilot" and lists named pilot pairs, so only a pilot character aboard counts (same rule as batch b12's
  Standing By).
- **We've Found Them**: Nice Of You Guys To Drop By (Hoth / Reflections Gold) sends the missing character to Used
  Pile rather than finding it; the row names the card, so it counts. The Virtual Nice Of You Guys (1104_13, 1220_149)
  finds with `FindMissingCharacterEffect` and counts through `FoundResult`.
- **Stay In Formation**: Armored Attack Tank, listed in the proposal, is restricted (•••), so 3 copies at most: it
  cannot earn the row alone. Snowspeeder, Rebel Snowspeeder, Sandspeeder, Speeder Bike, Single Trooper Aerial Platform
  and Blizzard Walker can.
- **Landspeed 6**: Swoop Mercenary on a swoop and Flare-S Racing Swoop (landspeed = driver's ability) count the same
  way; checked through GEMP's own `getLandspeed`.
- **Ground Assault / Armored Column / Mechanized Division**: "your" combat vehicles = cards you own on table (a stolen
  vehicle stays its owner's, as in batch b08's Keep Tight Now).

## Not built

None.
