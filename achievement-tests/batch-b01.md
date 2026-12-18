# Batch b01: musicians and the Max Rebo Band, Ewoks, Gungans

Ticket swccg-guild/work#1678 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
sections "Musicians and the Max Rebo Band", "Ewoks" and "Gungans". Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b01.json` (group People). Detection:
`com.gempukku.swccgo.achievements.modules.Batch01Module`. Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b01/`
(shared table: `B01Table`). Every row is earned at most once per player per game.

Board rows are checked only when one of the player's characters, vehicles or Gungan Energy Shield is deployed or
finishes a move, and only for that card's owner.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| lapti-nek | Lapti Nek | 3 | Generic | Board check: 3 or more of your active musician characters at one site. | 4: catalog; Light (Kitonaks) and Dark (Tech Mo'r, Lyn Me, Rappertunie) deploy the 3rd; near miss: 2 musicians + opponent's musician + a Rebel Trooper |
| jedi-rocks | Jedi Rocks | 5 | Generic | Board check: at a Jabba's Palace: Audience Chamber, 5 or more of your musicians, one of them Max Rebo or Greeata. | 6: catalog; Light (Max Rebo) and Dark (Greeata); near misses: Max + 3 others, 5 musicians without a leader, the same band at another site |
| mad-about-me | Mad About Me | 3 | Generic | Board check: 3 or more of your Bith at one site. | 4: catalog; Light (Figrin, Doikk, Nalan) and Dark (Tech Mo'r, Lirin Car'n, Barquin); near miss: 2 Bith + a Kitonak |
| the-modal-nodes | Double Or Nothing (was The Modal Nodes) | 3 | Generic | Card fact `wager-win-by`, reported for whichever player wins a 'wager' by Figrin D'an, Barquin D'an, Vedain or Jabba Desilijic Tiure (Bill, 18 Dec 2026: no other Bith needed). | 8: catalog; Figrin wins alone (Light); Dark wins Figrin's wager (Dark only); Barquin wins alone (Dark); Vedain won by Dark, Vedain won by Light; Jabba Desilijic Tiure won by Dark; near miss: a tied Vedain wager |
| cantina-band | Cantina Band | 5 | Generic | `BattleEndedResult`: winner's participating characters (at least 1) are all musicians. | 4: catalog; Light Kitonaks win; Dark Rappertunie + Tech Mo'r win; near miss: Kitonak + Rebel Trooper win |
| galactic-dance | Galactic Dance | 3 | Generic | New card fact `drain-canceled-by` (the card whose game text let the Interrupt cancel the drain) = your Max Rebo or Sy Snootles. | 4: catalog; Max Rebo's Bith Shuffle cancels Dark's drain (Light); Sy Snootles' Ommni Box cancels Light's drain (Dark); the Virtual Max Rebo's Bith Shuffle cancels Dark's drain (Light); near miss: Bith Shuffle played only to shuffle |
| jam-session | Jam Session | 3 | Light Side | New card fact `jam` in Joh Yowza; the jammed card is an opponent's. | 3: catalog; Joh jams Bok Askol's destiny; near miss: Joh lets it stand |
| charming-to-the-last | Charming To The Last | 3 | Generic | New card fact `charm` in Jess and Rystall; target is an opponent's character. | 4: catalog; Jess charms Wuher (Light); Rystall charms a Rebel Trooper (Dark); near miss: Jess charms her own Kitonak |
| not-on-the-guest-list | Not On The Guest List | 3 | Generic | New card fact `bouncer` in Nizuc Bek and Neb Dulo, sent once the target has moved away or been lost. | 5: catalog; Nizuc: target lost, target moves away (Dark); Neb Dulo: target lost (Light); near miss: Nizuc's trigger passed |
| we-dont-serve-their-kind-here | We Don't Serve Their Kind Here | 3 | Dark Side | `LostCardFromTableResult` whose source card is Wuher; lost card is an opponent's weapon or droid. | 3: catalog; Wuher loses Light's CZ-3 (and Dark's R1-G4); near miss: only Dark's own R1-G4 |
| last-call | Last Call | 1 | Light Side | Same result, credited to the lost card's owner (inverse of We Don't Serve Their Kind Here). | 3: catalog; CZ-3 lost to Wuher; near miss: only Dark's own droid lost |
| part-of-the-tribe | Part Of The Tribe | 3 | Light Side | Board check: 4 or more of your Ewoks at Endor locations. | 3: catalog; 4th Ewok Spearman deployed at Endor: Dense Forest; near miss: 3 Ewoks + Rebel Trooper |
| yub-nub | Yub Nub | 3 | Light Side | `BattleEndedResult`: winner's participating characters (at least 1) are all Ewoks. | 3: catalog; 2 Spearmen win; near miss: Spearman + Rebel Trooper win |
| not-bad-for-a-little-furball | Not Bad For A Little Furball | 3 | Light Side | `VehicleCrashedResult.getCrashedByCard()` or `LostCardFromTableResult.getSourceCard()` is Ewok Log Jam, Ewok And Roll or Ewok Catapult; the vehicle is an opponent's. | 4: catalog; Ewok And Roll crashes Tempest Scout 3; Ewok Log Jam loses it; near miss: Ewok And Roll destiny too low |
| short-help-is-better-than-no-help | Short Help Is Better Than No Help | 3 | Light Side | New card fact `ewok-rescue` in Ewok Rescue: after a captive is released, or after the Ewok moves to the battle as a 'react'. | 4: catalog; release; 'react' move; near miss: release destiny too low |
| wesa-gotta-grand-army | Wesa Gotta Grand Army | 3 | Light Side | Board check: 4 or more of your Gungans on table. | 3: catalog; 4th Gungan Warrior deployed; near miss: 3 Gungans + Rebel Trooper |
| gungans-no-dien-without-a-fight | Gungans No Die'n Without A Fight | 3 | Light Side | `BattleEndedResult`: winner's participating characters (at least 1) are all Gungans. | 3: catalog; 2 Gungan Warriors win; near miss: Gungan + Rebel Trooper win |
| exsqueeze-me | Exsqueeze Me | 3 | Light Side | New card fact `gungan-destiny` in Gungan General (card reached hand) and Captain Tarpals (card deployed). | 4: catalog; General takes the Gungan Warrior destiny into hand; Tarpals deploys it; near miss: a Rebel Trooper drawn |
| energy-shield | Energy Shield | 3 | Light Side | Board check: your Fambaa with 2 or more characters aboard at the site of your Gungan Energy Shield. | 3: catalog; shield deployed where the Fambaa carries 2 Gungan Warriors; near miss: 1 rider |

Total: 19 rows (18 achiever rows + 1 inverse row), 72 tests.

## Engine hooks (report only, each null-checks the achievement listener)

- `AbstractInterrupt` (granted "Cancel Force drain" actions, USED and LOST): reports `drain-canceled-by` with each card whose `MayPlayToCancelForceDrainModifier` allowed the play, after the drain is canceled.
- `Card1_009` Figrin D'an, `Card7_166` Barquin D'an: `wager-win-by` with the wagering card, when its own player wins.
- `Card7_023` Joh Yowza: `jam` with the jammed card, once stacked.
- `Card6_021` Jess, `Card7_200` Rystall: `charm` with the charmed character.
- `Card6_116` Nizuc Bek, `Card7_034` Neb Dulo: `bouncer` with the target, after it moved away or was lost.
- `Card8_049` Ewok Rescue: `ewok-rescue` after a release succeeds or after the 'react' move reaches the battle.
- `Card14_012` Gungan General, `Card14_007` Captain Tarpals: `gungan-destiny` with the destiny card, once in hand / deployed.

## Not built

None.

## Notes for Bill

- **Cantina Band, Yub Nub, Gungans No Die'n Without A Fight**: built as worded ("all your characters are ..."), which a
  single musician / Ewok / Gungan winning a battle alone also meets. The proposal's "How GEMP sees it" note for Cantina
  Band said "at least 2 of them", but the description does not; say if it should need 2.
- **Last Call** side: the proposal gives no side for the inverse row. Only Dark has Wuher, so only Light can lose a card
  to an opponent's Wuher: catalog side "Light Side" (inverse rows use the victim's side, like Aacccck!).
- **Double Or Nothing** (was The Modal Nodes; ruled 18 Dec 2026): Bill: winning a 'wager' at all is the achievement,
  no other Bith needed, and a better name. Now "You win a 'wager'." The wager cards:
  [Figrin D'an](https://wiki.swccg.com/wiki/Figrin_D'an), [Barquin D'an](https://wiki.swccg.com/wiki/Barquin_D'an),
  [Vedain](https://wiki.swccg.com/wiki/Vedain) and
  [Jabba Desilijic Tiure](https://wiki.swccg.com/wiki/Jabba_Desilijic_Tiure). Whoever wins earns it, also when the
  opponent's card made the wager. Overlap: the older Plays row The Wager (`the-wager`, "You win a wager.", 3 points,
  Generic) is earned by the same moment from the same four cards.
- Galactic Dance also counts the Virtual Max Rebo (it grants Bith Shuffle or Ommni Box the same way), per DESIGN.md §1;
  Bill agreed 18 Dec 2026, and a test covers it (the Virtual Max Rebo alone at a battleground site).
