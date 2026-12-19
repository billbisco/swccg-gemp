# Batch b31: pass-3 systems, bad weapons and pilot boosts

Ticket: swccg-guild/work#1720 (part of #1707). Source rows: [pass3-locations-and-combos.md](proposals/pass3-locations-and-combos.md)
§ A2 "Systems" and [pass3-weapons-devices-pilots.md](proposals/pass3-weapons-devices-pilots.md) § 1 "Bad weapons" and
§ 3 "Pilot boosts", as approved in Bill's review of 19 Dec 2026 (the four "new" rows included). No row in these sections
has an inverse row (every Inverse cell says "none").

Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b31.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch31Module`. Tests: `achievements/b31/` (harnesses `B31Table`,
`SystemsTable`, `PilotTable`). Every row is earned at most once per player per game.

## Rows built (19)

| id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| i-have-felt-him | I Have Felt Him | 3 | Dark Side | new fact `meditation-chamber-ability` (Card4_163) during a battle; awarded when that player wins that battle (`BattleEndedResult`) | 3 |
| gall-garrison | Gall Garrison | 3 | Dark Side | `LostCardFromTableResult` of a character whose source card is Gall (Gall's own trigger checks the blaster/rifle hit); credited to the player using Gall | 3 |
| the-bounty-hunter-we-ran-into-on-ord-mantell | The Bounty Hunter We Ran Into On Ord Mantell | 1 | Dark Side | after a Dark deploy or completed move: a Dark `bounty_hunter` whose location is part of Ord Mantell (aboard a starship at the system counts) | 4 |
| no-star-system-will-dare-oppose-the-emperor-now | No Star System Will Dare Oppose The Emperor Now | 3 | Dark Side | `LostForceResult` from a drain reaching 3 with `ForceDrainState` location at Alderaan | 4 |
| fresh-from-the-fondor-yards | Fresh From The Fondor Yards | 3 | Dark Side | deployed `PlayCardResult` of an Executor persona whose location is Fondor | 4 |
| top-of-the-class | Top Of The Class | 3 | Dark Side | (a) `DestinyDrawnResult` (not canceled, not substituted) of the owner's trooper with an active DESTINY modifier from Raithal; (b) `LostForceResult` from Never Tell Me The Odds / 3,720 To 1 (titles, so combos and Virtual count) while the causer has a trooper on table that Raithal's modifier affects | 5 |
| local-suppliers | Local Suppliers | 1 | Generic | Carida / Rendili: `RetrieveForceResult` whose source card has that title (no hook needed); Nal Hutta / Kirdo III: new fact `system-fetch` after the take-into-hand effect was carried out | 6 |
| supply-lines | Supply Lines | 3 | Generic | the same sources plus Tibrin's `system-fetch`; awarded when one player has 2 different system titles in one game | 4 |
| tibrin-trade | Tibrin Trade | 3 | Light Side | new fact `system-fetch` in Card6_087 after the exchange was carried out | 3 |
| stun-setting | Stun Setting | 3 | Generic | new fact `weapon-succeeded` in the "Succeeded" branches of the builders for Mos Eisley Blaster, the three Electropoles, Ewok Spear (both success branches), Amidala's Blaster (character branch only) and IG-88's Neural Inhibitor; the target must be an opponent's character | 4 |
| we-must-be-cautious | We Must Be Cautious | 1 | Generic | `FiredWeaponResult` of a card titled Mos Eisley Blaster, credited to its owner (hit, miss or success) | 4 |
| blast-it | Blast It! | 1 | Generic | new fact `weapon-backfired` in the Jawa Blaster "explodes" branches (destiny 0 and failed draw), Bossk's Mortar Gun "Gun explodes" branches, the Concussion Grenade destiny-0 branch and the Power Harpoon destiny-0 crash | 4 |
| hokey-religions-and-ancient-weapons | Hokey Religions And Ancient Weapons | 3 | Generic | `FiredWeaponResult` during a battle of Ewok Bow, Ewok Spear, Gaderffii Stick, Gamorrean Ax, Vibro-Ax or any title containing "Electropole": distinct firing cards per player; awarded on that player's won `BattleEndedResult` at 2 or more | 4 |
| somebody-has-to-save-our-skins | Somebody Has To Save Our Skins | 3 | Light Side | `HitResult` by Leia's Sporting Blaster or Leia's Blaster Rifle (any target, any firer); also a `LostCardFromTableResult` of one of the targets while that weapon is firing (the Virtual sporting blaster's "target lost") | 3 |
| an-accident-occurs | An Accident Occurs | 3 | Generic | `LostCardFromTableResult` of an opponent's character whose source card carries the title Friendly Fire or Collateral Damage (`getTitles()`, so the Alter combos count) | 4 |
| the-best-star-pilot-in-the-galaxy | The Best Star-Pilot In The Galaxy | 3 | Generic | on deploys of characters, starships, vehicles and Effects, completed moves (embark included) and battle start: per starship/vehicle of the player, POWER modifiers summed per pilot (source = the pilot or a card attached to it, pilot `hasPiloting` the craft); 4 or more | 4 |
| just-like-beggars-canyon-back-home | Just Like Beggar's Canyon Back Home | 5 | Generic | the same sum, 5 or more | 4 |
| im-a-pilot-you-know | I'm A Pilot, You Know | 3 | Generic | won `BattleEndedResult`: a participating starship/vehicle of the winner piloted (`hasPiloting`) by the winner's character with Ellorrs Madak or Baniss Keeg attached | 4 |
| ill-take-it-from-here | I'll Take It From Here | 3 | Generic | new fact `permanent-pilots-removed` in the "Result: Succeeded" branch of Card2_032 / Card2_118 | 4 |

Test count: 75 tests in 19 files (each file: catalog row, earned with real cards, near miss, right seat; both sides for
Generic rows where a Decipher card exists on each side).

## Engine hooks added (report only, null-checked listener, no game change)

- `FireWeaponActionBuilder`: private helper `reportWeaponFact`; `weapon-succeeded` (card = target) in
  `buildFireWeaponModifyForfeitAction`, `buildFireWeaponElectropoleAction`, `buildFireWeaponEwokSpearAction` (2 branches),
  `buildFireWeaponAmidalasBlasterAction` (character branch), `buildFireWeaponIG88sNeuralInhibitorAction`; `weapon-backfired`
  (card = weapon) in `buildFireWeaponJawaBlasterAction` (2), `buildFireWeaponBossksMortarGunAction` (2),
  `buildFireWeaponConcussionGrenadeAction` (destiny 0) and `buildFireWeaponPowerHarpoonAction` (destiny 0). None of these
  moments had a result of their own (these weapons never 'hit').
- `Card4_163` (Executor: Meditation Chamber): `meditation-chamber-ability` after `ApplyAbilityToDrawBattleDestinyEffect`.
- `Card6_168` (Nal Hutta), `Card6_084` (Kirdo III): `system-fetch` after `TakeCardIntoHandFromReserveDeckEffect`, only if
  it was carried out (a card was taken). `Card6_087` (Tibrin): `system-fetch` after
  `ExchangeCardsInHandWithCardInCardPileEffect`, only if carried out (its `ExchangedCardsInCardPileResult` has no source).
- `Card2_032` (Eject! Eject!), `Card2_118` (Come With Me): `permanent-pilots-removed` (card = the starfighter).

## Notes for Bill

- **The Bounty Hunter We Ran Into On Ord Mantell** is given to the Dark Side player only (the row is Dark Side). Any Ord
  Mantell location counts, and a bounty hunter aboard a starship at the system counts.
- **Blast It!**: in GEMP a Jawa Blaster or Bossk's Mortar Gun also explodes when the weapon destiny draw fails (no card to
  draw); that counts too, since the card "explodes". The Concussion Grenade and Power Harpoon count only on an actual 0.
  Tests cover the Jawa Blaster and the Concussion Grenade; the Mortar Gun and Power Harpoon use the same fact.
- **Stun Setting**: tests cover the Mos Eisley Blaster (Dark) and the Electropole (Light); the other listed weapons report
  the same fact from their own builder branch. Amidala's Blaster against a creature makes it lost, which is not "against
  an opponent's character", so only its character branch reports.
- **Top Of The Class** (b): Raithal's Dark Side text affects only the Dark player's troopers, so in practice only Dark
  earns it, as the Side says.

## Not built

None.

## Retired after build

- **Supply Lines** (supply-lines): retired 19 Dec 2026. Bill: "Local Suppliers is ok. Supply Lines is too much." The row stays in catalog-b31.json with `"retired": true`; its tests now show the same games earn nothing for it.
