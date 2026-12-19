# Batch b32: hidden weapons and capturing, devices not yet featured

swccg-guild/work#1721 (part of #1707). Source: [proposals/pass3-weapons-devices-pilots.md](proposals/pass3-weapons-devices-pilots.md)
sections 2 (Hidden weapons and capturing) and 5 (Devices not yet featured), as approved in Bill's review of 19 Dec 2026:
16 achiever rows. Neither section has an inverse row (Blow The Bunker and its inverse Caught In The Blast are in
section 4, left to the batch that builds section 4). Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b32.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch32Module`. Tests: `achievements/b32/` (58 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| as-you-wish | As You Wish | 5 | Dark Side | `CaptureCharacterResult` whose source card's title starts "Hidden Weapons" (also the Reflections Gold combo), captive the opponent's | destiny 2 captures (Dark); destiny 6 makes it lost; We Have A Prisoner capture |
| concentrate-all-fire-on-that-super-star-destroyer | Concentrate All Fire On That Super Star Destroyer | 5 | Light Side | `HitResult` on a card accepted by `Filters.Executor` (any version), weapon owner not the Executor's owner | Heavy Turbolaser Battery 7 + 7 - 1 hits Executor (armor 12); 7 + 6 - 1 misses; hits an Imperial-Class Star Destroyer |
| modified-for-battle | Modified For Battle | 1 | Generic | a device deployed on (or transferred to) a starship: count the owner's devices on all their starships, award at 3 | 2 + 1 across two Star Destroyers (Dark); 2 + 1 across two Corvettes (Light); 2 in all |
| watch-yourself | Watch Yourself | 3 | Generic | weapon `PlayCardResult` during a battle is remembered until that battle ends (cleared at each battle start and end); its `FiredWeaponResult` awards the owner, hit or miss | Heavy Fire Zone's Turbolaser Battery fires (Dark); Rapid Fire's Quad Laser Cannon fires (Light); battery deployed in the deploy phase then fired |
| i-want-them-alive | I Want Them Alive | 3 | Dark Side | `CaptureCharacterResult` during a battle whose source title contains "We Have A Prisoner" or "All Wrapped Up" | We Have A Prisoner captures the forfeited Rebel Trooper; forfeit allowed; Hidden Weapons capture |
| bring-me-solo-and-the-wookiee | Bring Me Solo And The Wookiee | 3 | Dark Side | `CaptureCharacterResult` whose escort (`getSeizedBy`) has Binders attached and now escorts 2 or more captives | Vader with Binders seizes his second captive; his first |
| into-the-dungeon | Into The Dungeon | 3 | Dark Side | `DeliveredCaptiveToPrisonResult`, to the escort's owner | Boba delivers Leia at Jabba's Palace: Dungeon; holds her there without delivering |
| cut-them-loose | Cut Them Loose | 3 | Light Side | new fact `droid-release` (hooks below) names the captive; the following `ReleaseCaptiveResult` of that captive awards | Arc Welder on R5-D4 releases a Rebel Trooper; 8D8 draws 4 and releases Leia; 8D8 draws 3 |
| your-friend-is-quite-a-mercenary | Your Friend Is Quite A Mercenary | 5 | Generic | `CaptureCharacterResult` whose source title contains "Oo-ta Goo-ta"; `LostCardFromTableResult` of a character whose source title contains "Quite A Mercenary"; opponent's character in both | Oo-ta Goo-ta captures Han after Nabrun Leids (Dark); Quite A Mercenary after Elis Helrot makes the Stormtrooper lost (Light); Oo-ta after Nabrun moved Talz (no Rebel) |
| fully-charged | Fully Charged | 3 | Generic | `HitResult` by a blaster rifle (keyword) or artillery weapon whose firing card has Portable Fusion Generator attached | Snowtrooper's Blaster Rifle (Dark); Echo Base Trooper's Blaster Rifle (Light); rifle without a generator |
| ambulatory-power-generator | Ambulatory Power Generator | 3 | Generic | `HitResult` by an artillery weapon or Light Repeating Blaster Rifle with the owner's power droid present (`Filters.presentWith(..., power_droid)`, the test GEMP uses to power them) | E-web with EG-6 (Dark); Medium Repeating Blaster Cannon with EG-4 (Light); E-web powered by a Portable Fusion Generator |
| defending-the-power-generators | Defending The Power Generators | 3 | Light Side | `HitResult` by the Light player's artillery weapon at a site accepted by `Filters.Main_Power_Generators` | cannon at the Main Power Generators with no other power source; cannon at the Ice Plains with EG-4 |
| firing-from-the-trenches | Firing From The Trenches | 3 | Light Side | `HitResult` by an artillery weapon whose firing card has Artillery Remote attached and is at another site | remote fires the Golan at Docking Bay 94 from the Cantina; from the docking bay itself |
| the-eyes-of-the-empire | The Eyes Of The Empire | 3 | Dark Side | new fact `observation-holocam-power` (hook below) during a battle; award on a won `BattleEndedResult` | Holocam adds the North Ridge Snowtrooper and Dark wins; adds it and Dark loses; Dark wins without it |
| boushhs-disguise | Boushh's Disguise | 3 | Light Side | won `BattleEndedResult`: a participating Rebel of the winner has Mercenary Armor attached (read from the table, see notes) | Leia in the armor wins; Leia in the armor loses to Vader |
| bens-journal | Ben's Journal | 3 | Light Side | new fact `obi-wans-journal-cancel` (hook below) | Luke cancels the Blaster Rifle's weapon destiny; Light lets it stand |

## Engine hooks (report only, no game behaviour changed)

- `gemp-swccg-cards/.../set6/light/Card6_049.java` (Arc Welder): `onCardFact(game, player, "droid-release", captive)`
  just before its `ReleaseCaptiveEffect`. `ReleaseCaptiveResult` has no source card, so nothing else says which card
  released the captive.
- `gemp-swccg-cards/.../set6/light/Card6_001.java` (8D8): the same fact, with the randomly chosen captive, on the
  successful branch (destiny &gt; 3).
- `gemp-swccg-cards/.../set1/dark/Card1_204.java` (Observation Holocam): a `PassthruEffect` after its
  `ModifyTotalPowerUntilEndOfBattleEffect` reports `observation-holocam-power` with the character whose power was added.
- `gemp-swccg-cards/.../set10/light/Card10_015.java` (Obi-Wan's Journal): a `PassthruEffect` after its
  `CancelDestinyEffect` reports `obi-wans-journal-cancel` (no result says who canceled a destiny).

The Virtual Observation Holocam (219_17) has different text and does not report the fact.

## Notes for Bill

- **Mercenary Armor ([Mercenary Armor](https://wiki.swccg.com/wiki/Mercenary_Armor), Reflections II, `Card10_011`)
  looks broken in GEMP**: deployed on Leia Organa, her power stays 3 (the card says "power +3"), and
  `Filters.hasAttached(Mercenary Armor)` does not find the armor on her. A likely cause: its modifiers apply to "a Rebel
  without armor", and the armor = 4 it gives makes her a Rebel with armor. Boushh's Disguise does not depend on the
  power (the row reads the table directly), and its tests do not assert her power or the battle damage, so they will
  keep passing once the card is fixed. Worth a card ticket.
- I Want Them Alive counts only captures made during a battle, so We Have A Prisoner's other option (capturing everyone
  aboard a captured starship, which is not "instead of being lost or forfeited") does not count. The All Wrapped Up
  route is detected by title the same way as We Have A Prisoner; only the We Have A Prisoner route is played in the
  tests.
- Defending The Power Generators counts only the Light player's artillery (the row is Light Side: only the Light Side
  text of the site powers artillery). Dark artillery powered by a droid at that site earns Ambulatory Power Generator
  instead.
- Bring Me Solo And The Wookiee is checked when a captive is seized; a captive handed to a new escort
  (`TransferredCaptiveToNewEscortResult`, which has no getters) is not checked.
- Ambulatory Power Generator and Defending The Power Generators count hits only, not the Atgar Laser Cannon's "crashes"
  result, as worded.

## Not built

None.
