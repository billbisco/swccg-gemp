# Batch b10: Battle of Naboo; transports, skiffs, sandcrawlers, landspeeders, swoops and cloud cars

Ticket swccg-guild/work#1687 (part of #1673). Rows from [proposals/ground-war.md](proposals/ground-war.md), sections
"Battle of Naboo (Trade Federation army and Gungans)" and "Transports, skiffs, sandcrawlers, landspeeders, swoops and
cloud cars". Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b10.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch10Module`. Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b10/`
(shared table `B10Table`, Magnetic Suction Tube table `SuctionTube`). Every row is earned at most once per player per game.

Board rows are checked only when one of the player's cards that can change them is deployed or finishes a move, and
only for that card's owner. Battle rows read the winner's participants (plus the characters aboard their participating
vehicles) once, when the battle ends.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| begin-landing-your-troops | Begin Landing Your Troops | 3 | Dark Side | `BattleEndedResult` at a site: 2 or more piloted AATs among the winner's participants. | 3: catalog; 2 Armored Attack Tanks piloted by Battle Droid Pilots win; near miss: one of the 2 AATs unpiloted |
| the-invasion-is-on-schedule | The Invasion Is On Schedule | 3 | Dark Side | Board check after an AAT, MTT or STAP of yours deploys: you have one of each active. | 3: catalog; STAP deployed beside an AAT and an MTT; near miss: a second AAT deployed instead |
| landing-craft | Landing Craft | 3 | Dark Side | Board check after a vehicle or Landing Craft deploys or moves: 3 or more vehicles attached to (carried by) your Trade Federation Landing Craft. | 3: catalog; third vehicle (MTT) deployed aboard; near miss: third vehicle deployed beside it |
| gungan-grand-army | Gungan Grand Army | 3 | Light Side | `BattleEndedResult` at Naboo: Battle Plains: 2 or more creature vehicles among the winner's participants. | 3: catalog; 2 Kaadu win at Battle Plains; near miss: same 2 Kaadu win at Tatooine: Marketplace |
| jabbas-sail-barge | Jabba's Sail Barge | 3 | Dark Side | Board check after a character, the barge or its Passenger Deck deploys or moves: characters aboard your Jabba's Sail Barge (including its related sites) plus characters at your Passenger Deck site, 5 or more. | 4: catalog; 5th Gamorrean Guard deployed aboard as a passenger; 2 on the Passenger Deck + 3 aboard; near miss: 5th deployed beside the barge |
| skiff-fight | Skiff Fight | 3 | Generic | `BattleEndedResult` at a site: 2 or more skiffs among the winner's participants. | 4: catalog; 2 Skiffs driven by Mercenary Pilots win (Dark); 2 Skiffs driven by Palace Raiders win (Light); near miss: 1 Skiff |
| klaatus-gambit | Klaatu's Gambit | 3 | Dark Side | New card fact `damage-and-attrition-satisfied` (source card of the action) from `SatisfyAllBattleDamageAndAttritionEffect`; card is Klaatu, owned by that player. | 3: catalog; Klaatu forfeits the driven Skiff, all 4 damage satisfied, no Reserve Deck card lost; near miss: Klaatu at another site, damage paid from the Reserve Deck |
| hired-driver | Hired Driver | 3 | Generic | `BattleEndedResult`: a winner's participating transport vehicle whose driver (pilot slot) is Palace Raider or Mercenary Pilot. | 4: catalog; Palace Raider drives a Skiff (Light); Mercenary Pilot drives a Skiff (Dark); near miss: Palace Raider rides as a passenger, Han drives |
| jawa-trading-party | Jawa Trading Party | 3 | Generic | `BattleEndedResult` at a Tatooine site: a sandcrawler and 3 or more Jawas among the winner's participants and the characters aboard them. | 4: catalog; Sandcrawler + 3 Jawas (Light); Sandcrawler with a Jawa inside + 2 beside it (Dark); near miss: 2 Jawas |
| into-the-sandcrawler | Into The Sandcrawler | 3 | Generic | New card fact `sucked-up` (the character) in `UseMagneticSuctionTubeEffect` when destiny > ability; character owned by the opponent. | 4: catalog; Dark's tube sucks up a Rebel Trooper; Light's tube sucks up a Stormtrooper; near miss: destiny 1 = ability 1 |
| sucked-up | Sucked Up | 1 | Generic | Same fact; given to the owner of the character sucked up (inverse row). | 4: catalog; Light's Rebel Trooper sucked up; Dark's Stormtrooper sucked up; near miss: destiny 1 fails |
| since-the-xp-38-came-out | Since The XP-38 Came Out | 1 | Light Side | New card fact `sale-completed` in Spaceport Speeders (Card1_112, once the offer is drawn) and Treva Horme (Card5_009 and the printed Card5_009o, once the Interrupt is 'sold'). | 4: catalog; Spaceport Speeders sells Luke's X-34 Landspeeder at Mos Eisley; Treva Horme sells an Interrupt; near miss: a Ronto lost at Mos Eisley to I Thought They Smelled Bad On The Outside |
| tosche-station | Tosche Station | 3 | Light Side | Board check after a character or Tosche Station deploys or moves: `getForceGenerationFromLocation` at Tatooine: Tosche Station for the player is 6 or more. | 3: catalog; Chewbacca (power 6) deployed there, 1 + 6 = 7; near miss: Luke (higher forfeit, power 3) already there, 1 + 3 = 4 |
| swoop-gang | Swoop Gang | 3 | Dark Side | `BattleEndedResult`: 2 or more of the winner's participating swoops each driven by a Swoop Mercenary. | 3: catalog; 2 Flare-S Racing Swoops driven by Swoop Mercenaries win; near miss: a Mercenary Pilot drives the second swoop |
| cloud-car-escort | Cloud Car Escort | 3 | Generic | `BattleEndedResult` at a cloud sector: 2 or more cloud cars (Twin-pod or Talon I model types) or Patrol Craft among the winner's participants. | 4: catalog; 2 Combat Cloud Cars win (Dark); 2 Cloud Cars win (Light); near miss: 1 Combat Cloud Car |
| leia-hear-me | Leia, Hear Me | 3 | Generic | New card fact `weather-vane-rescue` (the character) in `RelocateFromLostInSpaceOrWeatherVaneToStarshipOrVehicle` when the card leaves Weather Vane for its owner's starship or vehicle, and in Rescue In The Clouds' USED branch (Card5_067). | 4: catalog; Rescue In The Clouds saves Luke (Light); Dark's Cloud Car rescues a Stormtrooper put there by Slip Sliding Away (Dark); near miss: Dark's Cloud Car captures Luke from Weather Vane |
| cavalry | Cavalry | 3 | Generic | `BattleEndedResult`: 3 or more creature vehicles among the winner's participants. | 4: catalog; 3 Kaadu win (Light); 2 Banthas + a Dewback win (Dark); near miss: 2 Kaadu |
| this-may-smell-bad-kid | This May Smell Bad, Kid | 1 | Light Side | Existing card fact `interrupt-played` with I Thought They Smelled Bad On The Outside. | 4: catalog; Ronto sacrificed for Luke; Tzizvvt's power doubled (2 to 4); near miss: a Tauntaun sacrificed by its own text |
| eopie-ride | Eopie Ride | 3 | Light Side | `BattleEndedResult`: a winner's participating Eopie with Amidala (persona) aboard as a passenger. | 3: catalog; Queen Amidala rides an Eopie in a win; near miss: Luke rides it |
| mounted-patrol | Mounted Patrol | 3 | Generic | `BattleEndedResult`, for each player: a participating Dewback of theirs with a Sandtrooper aboard, or Ronto with a Jawa aboard, and that player drew 1 or more battle destiny in that battle (`BattleState.getNumBattleDestinyDrawn`); won, lost or tied (Bill, 18 Dec 2026). | 7: catalog; Dewback + Sandtrooper draws destiny 3 and wins (Dark); Ronto + Jawa draws destiny 2 and wins (Light); Dewback + Sandtrooper draws and loses to Chewbacca (Dark); near misses: Dewback + Sandtrooper wins without drawing; Vader draws beside an unridden Dewback; Vader draws while the ridden Dewback is at another site |

Total: 20 rows (19 achiever rows, 1 inverse row: Sucked Up), 72 tests.

## Engine hooks (report only; no game behaviour changes)

| File | Fact | Why |
|---|---|---|
| `gemp-swccg-cards/.../cards/effects/SatisfyAllBattleDamageAndAttritionEffect.java` | `damage-and-attrition-satisfied` (action source) | Klaatu's forfeit emits only `ForfeitedCardToLostPileFromTableResult`, which does not say which card's action forfeited it. |
| `gemp-swccg-logic/.../logic/effects/UseMagneticSuctionTubeEffect.java` | `sucked-up` (the character) | A successful 'suck up' relocates the character or puts it in the Used Pile through generic effects; nothing names the tube. |
| `gemp-swccg-cards/.../cards/set1/light/Card1_112.java` (Spaceport Speeders) | `sale-completed` (the vehicle or droid sold) | The sale is an activate-then-lose sequence with no result of its own (and a droid can go to the Used Pile instead). |
| `gemp-swccg-cards/.../cards/set5/light/Card5_009.java`, `Card5_009o.java` (Treva Horme, both text states) | `sale-completed` (the Interrupt sold) | The 'sell' puts the Interrupt on the opponent's Used Pile with no result naming the sale. |
| `gemp-swccg-cards/.../cards/effects/RelocateFromLostInSpaceOrWeatherVaneToStarshipOrVehicle.java` | `weather-vane-rescue` (the character) | Its result is shared with Lost In Space and does not say the card came from Weather Vane; fired only when it is stacked on Weather Vane and owned by the player rescuing it. |
| `gemp-swccg-cards/.../cards/set5/light/Card5_067.java` (Rescue In The Clouds, USED) | `weather-vane-rescue` (the character) | The character is placed in the Used Pile from Weather Vane's stack with no result naming the rescue. |

## Notes on how the cards behave in GEMP

- Characters aboard an open vehicle (Skiff, swoop, Eopie, Dewback, Ronto) add their own power in battle; characters
  inside an enclosed one (Sandcrawler) do not. A driver's "adds X to power of anything he pilots" does not apply to a
  transport he drives (Han Solo, Imperial Pilot); "pilots or drives" / "drives" text does (Mercenary Pilot, Palace
  Raider, Swoop Mercenary). Tests are written to those numbers.
- Weequay Skiff Master is restricted (•••): GEMP allows only 3 on table, so the Sail Barge tests use Gamorrean Guards.
- Capturing a character from Weather Vane with no escort at Cloud City makes it 'escape' to its owner's Used Pile; that
  is a capture (Take Her Away family), not a rescue, and earns nothing here.
- Mounted Patrol (ruled 18 Dec 2026): Bill dropped the win requirement, since players often deploy the pair defensively,
  and any source of the draw is fine. Now: "Your Dewback ridden by a Sandtrooper or your Ronto ridden by a Jawa is in a battle where you draw battle destiny." Awarded when the pair takes part in the battle and its
  owner drew a battle destiny, whoever wins.
- Every count was checked against card uniqueness (2 Armored Attack Tanks and 2 Combat Cloud Cars are within their
  ••• limit; the other counted cards are non-unique). All rows are buildable.

## Not built

None.
