# Batch b30: location rows (Tatooine; Dagobah, Hoth and the war rooms; Cloud City, Jabba's Palace and Coruscant; Naboo, Yavin 4 and the Death Star)

swccg-guild/work#1719 (part of #1707). Source: [proposals/pass3-locations-and-combos.md](proposals/pass3-locations-and-combos.md)
section A2, sub-sections Tatooine; Dagobah, Hoth and the war rooms; Cloud City, Jabba's Palace and Coruscant; Naboo,
Yavin 4 and the Death Star, after Bill's review of 19 Dec 2026 (the removed rows are gone; the changed rows and the new
row Beggar's Canyon Run use the table wording). 21 rows, no inverse rows (the proposal gives none): all 21 built.
Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b30.json` (group "Ships and places").
Detection: `com.gempukku.swccgo.achievements.modules.Batch30Module`. Tests: `achievements/b30/` (77 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| in-greater-numbers | In Greater Numbers | 3 | Dark Side | `ForceDrainCompletedResult` at Tatooine: Bluffs by the dark side player, 3 or more stacked cards with `isBluffCard()` | Presence Of The Force on Bluffs, a bluff card placed in each of 3 Dark turns, drain of 4; 2 bluff cards (drain 3) |
| calling-your-bluff | Calling Your Bluff | 3 | Light Side | `LostForceResult` whose source is Tatooine: Bluffs (the flip action's source), not a drain and not battle damage, lost by the dark side player: the light side player earns it | Light flips Dark's Presence Of The Force bluff card, Dark loses 2 and the card; Light's drain at Bluffs (Force lost there, but to a drain) |
| the-jundland-wastes-are-not-to-be-traveled-lightly | The Jundland Wastes Are Not To Be Traveled Lightly | 3 | Generic | `BattleResultDeterminedResult`: the battle location carries an ability-to-draw-battle-destiny modifier (`ABILITY_REQUIRED_FOR_BATTLE_DESTINY_MODIFIER` / `..._HARD_REQUIREMENT_...` / `..._MORE_THAN_HARD_...`) whose source is that location itself; the winner earns it | Luke wins at Dune Sea (Light); Vader wins at Jundland Wastes (Dark); Vader wins at the Marketplace |
| canyon-ambush | Canyon Ambush | 1 | Generic | a card deployed (`PlayCardResult`) or moved (`MovedResult`) to Tatooine: Hutt Canyon; its owner occupies the site and has a Jawa there (light side player) or a Tusken Raider (dark side player) | Tusken Raider deployed (Dark); Jawa deployed (Light); Rebel Trooper deployed |
| republic-credits-are-no-good-out-here | Republic Credits Are No Good Out Here | 3 | Generic | `RetrieveForceResult` whose source is a Tatooine: Marketplace; each retrieval counted once (amount retrieved so far = 1), third one earns | Dark retrieves in 3 control phases (earned once, detail 3); Light retrieves 3 times; Dark twice |
| he-has-too-much-of-his-father-in-him | He Has Too Much Of His Father In Him | 3 | Light Side | card deployed or moved to Tatooine: Lars' Moisture Farm: the light side player has `Filters.Luke`, `Filters.Owen` and `Filters.Beru` there (the Reflections II combo counts for Owen and Beru) | Beru joins Luke and Owen; Owen Lars & Beru Lars joins Luke; Owen at the Marketplace |
| beggars-canyon-run | Beggar's Canyon Run | 3 | Light Side | `ForceDrainCompletedResult` at Tatooine: Beggar's Canyon by the light side player, who controls it with a T-16 there (same test as the card's `ControlsWithCondition`) | Incom T-16 Skyhopper holds it, drain 2; Rebel Trooper holds it, drain 1; Dark drains there |
| crazy-old-wizard | Crazy Old Wizard | 3 | Light Side | new fact `old-ben-revived` (hook below) | Old Ben revives the forfeited Rebel Trooper; Old Ben & Noble Sacrifice does the same; Light lets the forfeit stand; Ben Kenobi (7_4, printed 7_4o, Decipher errata 7_4d) revives Beru Lars at Cloud City: Chasm Walkway and at the Marketplace; Ben Kenobi declines; Field Dressing returns the trooper |
| last-minute-adjustments | Last-Minute Adjustments | 3 | Generic | new fact `podracer-bay-exchange` (hook below) remembered per player; at `PodraceFinishedResult` the winner earns it if they exchanged this game | Light exchanges a 7 for a 7 then wins with 25; Dark exchanges then wins with 29; Light wins without exchanging |
| help-you-i-can-yes | Help You I Can, Yes | 3 | Light Side | new fact `yodas-hut-attrition` (hook below) | Yoda at his hut cuts attrition 3 to 1 in a battle at the Marketplace; Light passes the hut |
| echo-command | Echo Command | 1 | Light Side | card deployed or moved to Hoth: Echo Command Center (War Room): the light side player controls it with a leader there | Rieekan deployed to the empty site; Rieekan beside a Stormtrooper; a Rebel Trooper alone |
| behind-enemy-lines | Behind Enemy Lines | 3 | Generic | existing card fact `battle-destiny-added` (from `AddBattleDestinyEffect`) whose card is the battle location, a location titled "... War Room ..." or Endor: Bunker; at `BattleResultDeterminedResult` the winner earns it if that fact named them and they initiated the battle | Dark wins its battle at Echo Command Center; Light wins its battle at Death Star: War Room; Light wins at Echo Command Center (the destiny there is Dark's) |
| house-rules | House Rules | 3 | Generic | `RetrieveForceResult` whose source is a Cloud City: Casino | Light's Lando wins Cloud City Sabacc at Light's Casino; Dark's Lando at Dark's Casino; Light's Lando wins at Chasm Walkway |
| why-are-they-doing-this | Why Are They Doing This? | 3 | Dark Side | `ForceDrainCompletedResult` at Cloud City: Interrogation Room by the dark side player with 1 or more captives present (`SpotOverride.INCLUDE_CAPTIVE`, as the card's own bonus counts them) | drain of 3 with Leia captive; drain of 1 with no captive |
| pieces-of-threepio | Pieces Of Threepio | 1 | Generic | `RetrieveForceResult` whose source is a Cloud City: Incinerator | Dark's Incinerator retrieves Fivedesix; Light's retrieves R2-X2; Dark's finds no droid |
| this-bounty-hunter-is-my-kind-of-scum | This Bounty Hunter Is My Kind Of Scum | 3 | Dark Side | `RetrieveForceResult` whose source is Jabba's Palace: Dungeon | Boba Fett delivers Leia, Dark retrieves 2; a Stormtrooper delivers her (no retrieval) |
| feeding-time | Feeding Time | 3 | Dark Side | `RetrieveForceResult` whose source is Jabba's Palace: Rancor Pit | the Rancor eats Luke, Dark retrieves; the same with an empty Lost Pile |
| senate-floor-fight | Senate Floor Fight | 3 | Generic | `BattleResultDeterminedResult` at a `Filters.Galactic_Senate` site; the winner earns it | Lott Dod beats Tendau Bendon (Dark); Senator Palpatine beats Aks Moe (Light); Vader wins at the Marketplace |
| coruscant-command | Coruscant Command | 3 | Dark Side | `BattleResultDeterminedResult` won by the dark side player at a battleground while they have a `Filters.general` at Coruscant: Imperial City | Veers at Imperial City: the added destiny 2 makes it 8 against 1; Veers in the battle instead |
| behind-the-laser-gates | Behind The Laser Gates | 3 | Generic | `DuelResultDeterminedResult` / `LightsaberCombatResultDeterminedResult`: the winning character is a Jedi or Dark Jedi at Naboo: Theed Palace Generator or Generator Core | Maul wins a duel at the Generator (Dark); Obi-Wan wins lightsaber combat at the Generator Core (Light); Maul wins a duel at the Marketplace |
| what-an-incredible-smell-youve-discovered | What An Incredible Smell You've Discovered | 1 | Light Side | `ForceDrainCompletedResult` at Death Star: Trash Compactor by the light side player | Light drains 2; Dark drains there; Light drains at the Marketplace |

## Engine hooks (report only, no game behaviour changed)

Each is a `PassthruEffect` appended after the card's own effect that calls the achievement listener when one is
attached (null-checked); it changes nothing in the game.

- `gemp-swccg-cards/.../set1/light/Card1_100.java` (Old Ben; the Reflections Gold `Card15_115` Old Ben & Noble Sacrifice
  and `Card1_100o` extend it): `onCardFact(game, player, "old-ben-revived", character)` after its
  `PlaceAtLocationFromLostPileEffect`, when the character is back in play. The placement only emits a
  `PlaceCardInPlayResult`, which does not say which card did it.
- `gemp-swccg-cards/.../set7/light/Card7_004.java` (Ben Kenobi; the printed `Card7_004o` and Decipher errata `Card7_004d`
  override the trigger and report the same way): the same fact `old-ben-revived`, so Ben Kenobi's revive earns Crazy Old
  Wizard too, at any site. The action notes Light's Lost Pile just before its `PlaceAtLocationFromLostPileEffect` and,
  after it, reports each card that was in that pile and is now back in play.
- `gemp-swccg-cards/.../set4/light/Card4_089.java` (Dagobah: Yoda's Hut): `onCardFact(game, player,
  "yodas-hut-attrition", hut)` after its `ReduceAttritionEffect`. No result is emitted for reduced attrition.
- `gemp-swccg-cards/.../set11/light/Card11_045.java` (Tatooine: Podracer Bay, both sides' actions):
  `onCardFact(game, player, "podracer-bay-exchange", bay)` after its `ExchangeStackedCardWithTopCardOfLostPileEffect`.
  The exchange emits `RaceDestinyStackedResult` and `ExchangedCardsInCardPileResult`, neither of which names the bay.

## Not built

None: every row of the four sections is built.

## Notes for Bill

- **Tatooine: Bluffs and Death Star: Trash Compactor have no Force icons.** [Tatooine: Bluffs](https://wiki.swccg.com/wiki/Tatooine:_Bluffs)
  (A New Hope, `Card2_150`) and [Death Star: Trash Compactor](https://wiki.swccg.com/wiki/Death_Star:_Trash_Compactor)
  (Premiere, `Card1_125`) print no Force icons, so nobody can Force drain there unless another card adds icons. In
  the Decipher pool that card is [Presence Of The Force](https://wiki.swccg.com/wiki/Presence_Of_The_Force) (Premiere,
  a dark side Effect: "Deploy on any location to add one [Dark Side Force] and one [Light Side Force]"); in Virtual,
  Quietly Observing (`Card1240_032`, a Virtual card in this GEMP) gives Bluffs its icons. So **In Greater
  Numbers** needs Dark to play Presence Of The Force on Bluffs (the tests do that), and **What An Incredible Smell
  You've Discovered** can only happen if the dark side puts Presence Of The Force on the Trash Compactor (or a Virtual
  card adds icons). Both rows are built as worded; Bill may want to know the Trash Compactor row is close to
  unreachable for a light side deck on its own.
- **What An Incredible Smell You've Discovered** is a Light Side row, so only the light side player's drain there earns
  it (a dark side drain at the Trash Compactor does not; there is a test for that).
- **Calling Your Bluff** is earned when the dark side player loses Force to a flipped bluff card (the card was not a
  character or vehicle, or the owner chose not to deploy it). In the tests a flipped Stormtrooper could not be
  deployed to Bluffs either, so it too cost Dark 2 Force; the near-miss test is therefore Force lost at Bluffs to a
  Force drain.
- **Echo Command** and **He Has Too Much Of His Father In Him** are checked when one of your cards is deployed or moves
  to the site, not when an opponent's card leaves it (keeps the check to the moment something arrives there).
