# Batch b27: one-card species rows and Powerless

swccg-guild/work#1716 (part of #1707). Source: [proposals/pass3-species.md](proposals/pass3-species.md), sections
"Rows for the one-card species Bill named (added 19 Dec)" (14 rows) and "Any group: an opponent's total power reduced
to 0 (added 19 Dec)" (Powerless): 15 achiever rows, no inverse rows (every row's Inverse column is "none"). Catalog
rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b27.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch27Module`. Tests: `achievements/b27/` (53 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

Group: the 14 species rows are People; Powerless is Battle.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| exceptional-sensory-skills | Exceptional Sensory Skills | 3 | Light Side | new card fact `plo-koon-redraw` (hook below) | Plo Koon at the Jedi Council Chamber re-draws Light's battle destiny 1 as 5; keeps the 1 |
| order-in-the-senate | Order In The Senate | 3 | Light Side | `LostForceResult` whose source is the player's Mas Amedda, loss reaching 2 (`getAmountOfForceLost`), Mas Amedda `Filters.with(Valorum)` | Mas Amedda with Valorum at the Galactic Senate (senate majority, Luke at a battleground site, Corellian Corvette at Tatooine); without Valorum |
| bought-lukes-landspeeder | Bought Luke's Landspeeder | 3 | Light Side | `PurchaseResult` (only Wioslea's `PurchaseEffect` emits it), or the existing `sale-completed` card fact when the player's Wioslea is at the sold card's site | Wioslea purchases a Mouse Droid (destiny 4); purchase fails (destiny 0); Spaceport Speeders sells the X-34 at Wioslea's site; sells it at Mos Eisley away from her |
| willing-to-steal-anything | Willing To Steal Anything | 3 | Dark Side | new card fact `reegesk-take` (hook below) | Blaster Rifle from Light's Lost Pile; Ronto from Light's Crash Site Memorial; control phase without the action |
| street-corner-market | Street-Corner Market | 3 | Dark Side | new card fact `gragra` naming the target; only an opponent's card counts | Light uses 2 Force; Light returns Luke to hand; Dark lets the deploy go |
| two-is-enough | Two Is Enough | 3 | Light Side | `BattleResultDeterminedResult` at a site: the player's Freon Drevan participating and `BattleState.getNumBattleDestinyDrawn` &ge; 2 | Freon Drevan + Sergeant Hollis + Echo Base Trooper draw 2; without the Echo Base Trooper draw 1 |
| hes-the-brains-sweetheart | He's The Brains, Sweetheart | 3 | Light Side | `getPower` of a participating Brainiac &ge; 4 at `BattleInitiatedResult`, `BattleDestinyDrawsCompleteForBothPlayersResult` and `BattleResultDeterminedResult` | Dark holds 6 cards (power 4); Dark holds 3 (power 3) |
| wings-of-jandoon | Wings Of Jandoon | 1 | Light Side | `MovedUsingLandspeedResult` of Tzizvvt that completes a move and is not its first step (landspeed moves one site per step, so the move covered 2 sites); not a 'react' | Cantina to Marketplace (two sites); Docking Bay 94 to Cantina (one site) |
| often-tries-to-lick-passersby | Often Tries To Lick Passersby | 3 | Light Side | new card fact `ghoel` naming the target on success; only an opponent's character counts | Ghoel stops a Stormtrooper; Ghoel stops Light's own Luke |
| avoided-by-pilots | Avoided By Pilots | 3 | Generic | `ForfeitedCardToLostPileFromTableResult` (from location) / `ForfeitedCardToUsedPileFromTableResult` (battle location) of a pilot character, at a site where the forfeiting player's opponent has an active Sic-Six or Lobel | Dark forfeits an Imperial Pilot at Sic-Six's site (Light); Light forfeits Biggs at Lobel's site (Dark); Dark forfeits a Stormtrooper |
| curiosity-in-other-aliens | Curiosity In Other Aliens | 3 | Light Side | Melas remembered when deployed; on each deploy, completed move or relocation, count the owner's other aliens present with him (&ge; 3) | Melas deployed to three Shistavanen Wolfmen; two Wolfmen and Luke |
| wolf-pack | Wolf Pack | 3 | Light Side | on a Shistavanen's `PlayCardResult`, count the owner's Shistavanen characters on table (&ge; 3) | third Wolfman deployed; Lak Sivrak as the third; two Wolfmen and Luke |
| kickback | Kickback | 1 | Dark Side | new card fact `advosze-kickback` (hook below) | Blaster Rifle deployed at Advosze's site (Force pile -2 + 1); at another site |
| terrifying-scream | Terrifying Scream | 1 | Dark Side | existing `DestinyAddedToTotalPowerOrAttritionResult` whose source is Makurth, added to total power | Makurth screams (total power 2 + 6 + 3 = 11); no scream (8) |
| powerless | Powerless | 3 | Generic | see below | Glancing Blow on a lone Vader in battle (Light); Disarmed on a power-1 Rebel Trooper (Dark); Glancing Blow with a Stormtrooper beside Vader; Disarmed on Luke (power 2) |

### Powerless: how it is checked

For player P and opponent O at location L: O has a character, vehicle or starship present at L (taking part in the
battle, if L is the battle location) whose printed power is above 0; `getTotalPowerAtLocation(L, O, inBattle, false)`
is 0; and at least one modifier that lowered it is P's card: a `POWER` modifier with a negative amount or an
`UNMODIFIABLE_POWER` reset in the `ModifierCollector` of one of O's cards there, or a `TOTAL_POWER_AT_LOCATION`
modifier at L with a negative amount for O. Battle destiny is not counted.

When: in `onResponsesFinished`, only while a player has not earned it. From `BattleInitiatedResult` until the battle
result is determined: the battle location only. Outside battles: only when the batch held a `PlayCardResult`,
`DisarmedResult`, `ResetOrModifyCardAttributeResult` or a completed move, and then only the locations where a player
has a character, vehicle or starship present, stopping once both players have it. Nothing is checked during the
rest of a battle (damage segment) or once both players have earned it.

## Engine hooks (report only, no game behaviour changed)

All use the existing pattern (`game.getAchievementListener()`, null-checked, `onCardFact`).

- `gemp-swccg-cards/.../set12/light/Card12_021.java` (Plo Koon, Coruscant): a `PassthruEffect` after its
  `CancelDestinyAndCauseRedrawEffect` reports `plo-koon-redraw` (no result says who canceled a destiny).
- `gemp-swccg-cards/.../set2/dark/Card2_102.java` (Reegesk): `reegesk-take` with the card, from the
  `cardTakenIntoHand` callback of its Lost Pile `TakeCardIntoHandFromLostPileEffect`; and a `PassthruEffect` after its
  Crash Site Memorial `TakeStackedCardIntoHandEffect` (with Reegesk as the card; that effect has no callback).
- `gemp-swccg-cards/.../set11/dark/Card11_058.java` (Gragra): `gragra` with the target when the opponent makes the
  choice, or when the card is returned because they cannot pay 2 Force (new private helper `reportGragra`).
- `gemp-swccg-cards/.../set6/light/Card6_016.java` (Ghoel): `ghoel` with the target on the success branch.
- `gemp-swccg-cards/.../set2/dark/Card2_082.java` (Advosze): a `PassthruEffect` after the kickback's
  `ActivateForceEffect` reports `advosze-kickback`.

The hooks sit in the Decipher card classes named by the rows; Virtual versions of Plo Koon, Reegesk etc. (different
text) do not report them. Title-based rows (Brainiac, Melas, Wolf Pack's species, Sic-Six/Lobel, Mas Amedda, Wioslea,
Freon Drevan, Makurth) also count any other version with that title.

## Notes for Bill

- Order In The Senate counts either of Mas Amedda's two routes (his control-phase action or his end-of-control-phase
  required loss), as the proposal says; the test plays the action.
- Avoided By Pilots counts any forfeit of an opponent's pilot character from that site (battle damage or attrition),
  whatever its forfeit value after the -2.

## Not built

None.
