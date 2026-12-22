# Batch b06: droids, troopers and army units, Jedi, Sith and officers

Ticket swccg-guild/work#1683 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
sections "Droids", "Troopers and army units" and "Jedi, Sith and officers". Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b06.json` (group People). Detection:
`com.gempukku.swccgo.achievements.modules.Batch06Module`. Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b06/`
(shared table: `B06Table`). Every row is earned at most once per player per game. No row in these sections has an
inverse row (all are "your own board or deck theme", §3).

Board rows are checked only when one of the player's characters, weapons, vehicles, starships or Commando Training is
deployed or finishes a move, and only for that card's owner. Battle rows read the participants when the battle's
result was determined (`getCardsParticipatingWhenResultDetermined`, falling back to the participants at the end).

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| spare-parts | Spare Parts | 3 | Generic | Board check: distinct `ModelType`s among your droid characters on table, 4 or more. | 4: catalog; Light deploys 2-1B beside R2-D2, C-3PO, 'Bantha' Droid; Dark deploys EV-9D9 beside EG-6, 'Mouse' Droid, IT-O; near miss: K-3PO (a 2nd protocol droid) |
| we-seem-to-be-made-to-suffer | We Seem To Be Made To Suffer | 3 | Light Side | `BattleEndedResult`: R2-D2 and C-3PO personas among the winner's participants. | 3: catalog; R2-D2 + C-3PO + Rebel Trooper win; near miss: R2-D2 + K-3PO |
| human-cyborg-relations | Human-Cyborg Relations | 3 | Generic | `BattleEndedResult`: 2 or more droid characters and 2 or more other characters among the winner's participants. | 4: catalog; Light (R2-D2, 'Bantha' Droid, 2 Rebel Troopers); Dark (EG-6, 'Mouse' Droid, 2 Stormtroopers); near miss: 2 droids + 1 Rebel |
| droid-bounty-hunters | Droid Bounty Hunters | 3 | Dark Side | `BattleEndedResult`: 4-LOM and IG-88 personas among the winner's participants. | 3: catalog; 4-LOM + IG-88 win; near miss: 4-LOM + Stormtrooper (IG-88 absent) |
| roger-roger | Roger, Roger | 3 | Dark Side | Board check: 4 or more of your battle droids (`Filters.battle_droid`) on table. | 3: catalog; 4th Infantry Battle Droid deployed; near miss: 3 + a Destroyer Droid |
| destroyers | Destroyers! | 3 | Dark Side | `BattleEndedResult` (win or lose, either side starting it): 3 or more `Filters.destroyer_droid` among one player's participants. | 4: catalog; Dark battles with 2 Destroyer Droids + P-60; Light battles into them and loses; near miss: 2 in the battle, P-60 elsewhere |
| new-acquisitions | New Acquisitions | 3 | Dark Side | `LostForceResult` from a Force drain, amount 3 or more, while the drain (`ForceDrainState`) is at the Droid Workshop, Droid Junkheap or Incinerator and the drainer's EV-9D9 is at that site. | 4: catalog; drain of 3 at Cloud City: Incinerator (1 icon + 2 droids); drain of 3 at Droid Workshop (0 icons + 3 droids); near miss: drain of 2 |
| into-the-trenches | Into The Trenches | 3 | Light Side | `BattleEndedResult` at a Hoth location: 3 or more Echo Base troopers among the winner's participants. | 4: catalog; 3 Echo Base Troopers win at Hoth: Echo Corridor; near misses: 2 + Rebel Trooper; 3 at Cloud City |
| blizzard-force | Blizzard Force | 3 | Dark Side | Same, snowtroopers on Hoth. | 3: catalog; 3 Snowtroopers win at Echo Corridor; near miss: 2 + Stormtrooper |
| why-arent-you-at-your-post | Why Aren't You At Your Post? | 3 | Dark Side | Same, Death Star troopers at a Death Star location (`Filters.Death_Star_location`: the first Death Star, not Death Star II). | 4: catalog; 3 Death Star Troopers win at Docking Bay 327; near misses: 2 + Stormtrooper; 3 on Tatooine |
| move-along | Move Along | 3 | Dark Side | `BattleEndedResult`: the winner's participants include 3 or more of their sandtroopers (`Filters.sandtrooper`, the SANDTROOPER keyword: Sandtrooper, Trooper Davin Felth, Captain Mod Terrik, TD-110, TD-4445, Imperial Squad Leader) and the battle is on Tatooine or at a desert site. | 6: catalog; 2 Sandtroopers + Davin Felth win at Marketplace; 3 Sandtroopers win at the Desert (off Tatooine); near misses: 2 + Stormtrooper win; 3 win at Cloud City; 3 on Tatooine without a battle |
| wing-guard | Wing Guard | 3 | Generic | `BattleEndedResult` at a Cloud City location: 3 or more Cloud City troopers among the winner's participants. | 5: catalog; Light and Dark Cloud City Troopers win at Chasm Walkway; near misses: 2 + Rebel Trooper; 3 on Tatooine |
| emperors-royal-guard | Emperor's Royal Guard | 3 | Dark Side | Board check: 3 or more of your Royal Guards (`Filters.Royal_Guard`, unique ones too) on table; no Emperor needed (Bill, 22 Dec 2026). Moved to Professions & Droids. | 3: catalog; third Royal Guard deployed at Coruscant: Galactic Senate; near miss: the Emperor with 2 Royal Guards |
| scout-patrol | Scout Patrol | 3 | Generic | `BattleEndedResult`: every winner's participating character with ability > 0 is a scout (at least one). Droids (ability 0) do not break it. | 4: catalog; Bruckman + Midge + R2-D2 (Light); 2 Biker Scout Troopers at Endor: Dense Forest (Dark); near miss: Bruckman + Rebel Trooper |
| an-entire-legion | An Entire Legion | 3 | Generic | Board check: 6 or more of your troopers (`Filters.trooper`) on table. | 4: catalog; 6th Rebel Trooper (Light); 6th Stormtrooper (Dark); near miss: 5 + EG-6 |
| commando-training | Commando Training | 3 | Light Side | Board check: your Commando Training on table and 3 or more of your non-unique Rebels armed with a non-unique blaster (the card's own filter). | 4: catalog; 3rd Blaster deployed on a Rebel Trooper; near misses: no Commando Training; 3rd Blaster on Sergeant Bruckman (unique) |
| the-negotiations-were-short | The Negotiations Were Short | 3 | Light Side | `BattleEndedResult`: Qui-Gon and Obi-Wan personas among the winner's participants. | 3: catalog; Qui-Gon Jinn + Obi-Wan, Padawan Learner win; near miss: Qui-Gon + Rebel Trooper, Obi-Wan elsewhere |
| always-two-there-are | Always Two There Are | 3 | Dark Side | `BattleEndedResult` (win or lose): a Maul persona and a SIDIOUS-persona card titled Darth Sidious or Emperor (Senator Palpatine excluded) among the same player's participants. | 4: catalog; Maul + Darth Sidious battle; Light battles into Maul + Emperor and loses; near miss: Maul + Stormtrooper, Sidious elsewhere |
| this-bickering-is-pointless | This Bickering Is Pointless | 1 | Dark Side | `interrupt-played` fact for any card titled Dark Collaboration (Dark Collaboration, its Virtual reprint, Dark Collaboration & Charming To The Last), any option (Bill, 22 Dec 2026; was Tarkin, Motti and Tagge at one site). Moved to Interrupts & Effects. | 4: catalog; Dark Collaboration (1_239) played in a battle with Tarkin and Motti; the combo (15_230); near miss: the battle without it |
| trade-federation | Trade Federation | 3 | Dark Side | Board check: 3 or more of your Neimoidians on table. | 3: catalog; 3rd Neimoidian deployed; near miss: 2 + Infantry Battle Droid |
| wipe-them-out-all-of-them | Wipe Them Out, All Of Them | 3 | Dark Side | New card fact `sidious-destiny` in Darth Sidious's "Add one battle destiny" action (the card itself requires Coruscant and your Neimoidian in the battle). | 4: catalog; Sidious adds the destiny beside a Neimoidian Pilot at Coruscant: Docking Bay (2 draws offered); near misses: action available but not used; no Neimoidian, so no action |

Total: 21 rows (21 achiever rows, 0 inverse rows), 79 tests.

## "N on table" rows checked against uniqueness

Every count row can be reached with Decipher cards: Infantry Battle Droid, Sandtrooper, Stormtrooper, Rebel Trooper,
Royal Guard, Neimoidian Pilot, Blaster and Destroyer Droid are non-unique (unrestricted); Spare Parts needs 4
different droid cards (8 Decipher model types exist); This Bickering Is Pointless needs three different uniques. No row
was impossible.

## Engine hooks (report only, each null-checks the achievement listener)

- `Card14_078` Darth Sidious and its AI mirror `Card14_079`: after `AddBattleDestinyEffect` in the "Add one battle
  destiny" action, a `PassthruEffect` reports `onCardFact(playerId, "sidious-destiny", self)`. No existing result says
  which card added a battle destiny.

## Notes for Bill

- **Spare Parts and combo droids.** Artoo & Threepio (Reflections II) carries two model types (astromech and
  protocol), so it counts as two of the 4 model types. The row says "droids of 4 or more different model types",
  so this follows the wording; say if a combo card should count once.
- **We Seem To Be Made To Suffer.** Artoo & Threepio alone is both R2-D2 and C-3PO (it carries both personas), so it
  earns the row with one card. Follows the card's personas.
- **Always Two There Are.** Darth Maul (Tatooine) makes the opponent's total ability 0 unless they have a character
  of ability > 3 there, so with him a battle against small characters cannot start at all; the tests use Darth Maul,
  Young Apprentice.

## Not built

None. All 21 rows are built.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: **Move Along** is now a battle row: "You win a battle on Tatooine or at a desert site in which
  3 or more of your sandtroopers take part." (was "You have 3 or more sandtroopers on Tatooine."). Trooper Davin Felth
  carries the SANDTROOPER keyword in GEMP (all three versions), so he counts.
- Changed by Bill 21 Dec: **Commando Training** needs 3 armed non-unique Rebels instead of 4.
