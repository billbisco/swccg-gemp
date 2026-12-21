# Batch b09: Imperial command and leaders, troopers and infantry, artillery, mines and ground weapons

Ticket swccg-guild/work#1686 (part of #1673). Rows from [proposals/ground-war.md](proposals/ground-war.md), sections
"Imperial command and leaders on the ground", "Troopers and infantry" and "Artillery, mines and ground weapons".
Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b09.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch09Module`. Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b09/`
(shared table: `B09Table`). Every row is earned at most once per player per game. None of these rows has an inverse
row (the proposal gives "none" for each).

Board rows are checked only when one of the player's characters, vehicles or sentry Effects is deployed or a
character or vehicle finishes a move, and only for that card's owner. Battle rows read the winner's participants
once, when the battle ends; Interrupts noted during a battle (Prepare Your Troops, Trooper Charge, Pinned Down) are
forgotten when the battle ends or a new one starts.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| prepare-your-troops | Prepare Your Troops | 3 | Generic | New card facts `battle-destiny-added` / `battle-destiny-limited` with Imperial Command or Rebel Leadership as the card, while the player's general takes part in a battle at a site; awarded if that player wins the battle. | 4: catalog; Imperial Command adds a destiny for Veers, Dark wins; Rebel Leadership limits Dark to 1 destiny for Rieekan, Light wins; near miss: Imperial Command for Veers, Dark loses |
| well-earned-command | Well-earned Command | 3 | Dark Side | `BattleEndedResult` at a site: a winner's participating general or commander has Well-earned Command attached. | 3: catalog; Veers with it wins; near miss: Veers with it elsewhere, Stormtroopers win |
| the-chain-of-command | The Chain Of Command | 3 | Generic | Board check: 3 or more of your active generals. | 5: catalog; Veers deployed next to Tagge and Nevar (Dark); Madine next to Dodonna and Rieekan (Light); near misses: Ozzel next to Motti and Tagge (admirals no longer count); Imperial Commander next to Tagge and Veers |
| prepare-for-ground-assault | Prepare For Ground Assault | 3 | Generic | Board check: one site where your cards include a general, a vehicle and a trooper (cards aboard a vehicle count at its site, so a general piloting the vehicle is both). | 4: catalog; Stormtrooper deployed to Veers and a Speeder Bike (Dark); Echo Base Trooper deployed to Rieekan and a Snowspeeder at Hoth: North Ridge (Light); near miss: the trooper at another site |
| sentry-duty | Sentry Duty | 3 | Generic | Board check: your Hoth Sentry + your McQuarrie on Hoth, your Death Star Sentry + your Grenwick on Death Star, or your Yavin Sentry + your Grondorn on Yavin 4 (the partners' own condition). | 4: catalog; Grenwick deployed to a Death Star site with Death Star Sentry (Dark); McQuarrie deployed to Hoth: North Ridge with Hoth Sentry (Light); near miss: Grenwick deployed off the Death Star |
| combined-operations | Combined Operations | 3 | Generic | `BattleEndedResult` at a site: winner has Battle Deployment or Combined Fleet Action active, and occupies a system related to the site. | 4: catalog; Battle Deployment + Devastator at Tatooine, Dark wins at the Marketplace; Combined Fleet Action + Corellian Corvette, Light wins; near miss: Battle Deployment, Tatooine unoccupied |
| send-a-detachment-down | Send A Detachment Down | 3 | Generic | `BattleEndedResult` at a site: among the winner's own participants, every card with ability above 0 (`getAbility` with permanent pilots) is a trooper or a creature vehicle, and there is at least one. | 5: catalog; 2 Stormtroopers win (Dark); 2 Rebel Troopers win (Light); a Stormtrooper and a Dewback win; near miss: 2 Stormtroopers and Admiral Motti win |
| trooper-charge | Trooper Charge | 3 | Dark Side | New card fact `trooper-charge` (the charging trooper) in Trooper Charge's result; awarded if that player wins the battle. | 3: catalog; charging Stormtrooper wins (then is forfeited); near miss: charging Stormtrooper loses |
| weve-been-ambushed | We've Been Ambushed | 3 | Generic | New card fact `drain-canceled-with` (the canceling card) from `CancelForceDrainEffect`; card is Counter Surprise Assault or Surprise Counter Assault. | 4: catalog; Counter Surprise Assault cancels Light's drain at Chasm Walkway (mobile) (Dark); Surprise Counter Assault cancels Dark's drain at Endor: Dense Forest (Light); near miss: the drain canceled by Ommni Box |
| reinforcements | Reinforcements | 3 | Generic | `RetrieveForceResult` from Imperial or Rebel Reinforcements reaching its 2nd card. | 4: catalog; Imperial Reinforcements destiny 2 retrieves 2 Stormtroopers (Dark); Rebel Reinforcements destiny 2 retrieves 2 Rebel Troopers (Light); near miss: destiny 1, 1 card |
| counterattack | Counterattack | 1 | Generic | Existing card fact `interrupt-played` with Counterattack or Here We Go Again. | 4: catalog; Counterattack after Light's battle (Dark); Here We Go Again after Dark's battle (Light); near miss: battle ends, Counterattack not played |
| close-the-blast-doors | Close The Blast Doors! | 3 | Dark Side | New card fact `full-scale-alert` in Full Scale Alert's success branch (destiny < Stormtroopers on table). | 3: catalog; destiny 2 < 3 Stormtroopers blocks the Rebel Trooper's move; near miss: destiny 3, nothing blocked |
| concentrate-all-fire | Concentrate All Fire | 3 | Generic | `HitResult` on a vehicle, or `VehicleCrashedResult`, where the weapon (the result's card, or the weapon now firing) is artillery. | 4: catalog; E-web Blaster hits a Snowspeeder (Dark); Atgar Laser Cannon crashes Blizzard Scout 1 (Light); near miss: E-web Blaster hits a Rebel Trooper |
| prepare-to-open-shield | Prepare To Open Shield | 3 | Light Side | `IonizedResult` on a capital starship while Planet Defender Ion Cannon is the weapon firing (the result does not name the weapon). | 3: catalog; destiny 4 + 3 > Devastator's armor 6; near miss: destiny 3 |
| the-first-transport-is-away | The First Transport Is Away! | 5 | Light Side | `RetrieveForceResult` from The First Transport Is Away! (first card retrieved). | 3: catalog; Luminous with 1 passenger reaches Ord Mantell, Light retrieves 2; near miss: no passengers, X = 0, nothing retrieved |
| repeating-fire | Repeating Fire | 3 | Light Side | `FiredWeaponResult` of Medium Repeating Blaster Cannon with 2 targets, both characters, none missed. | 3: catalog; 2 + 2 > 2 hits both Stormtroopers; near miss: 1 + 1 misses both |
| minefield | Minefield | 3 | Generic | `LostCardFromTableResult` whose weapon (source card, or the weapon now firing) is a mine, and the lost card is an opponent's character, vehicle or starship. | 4: catalog; Dark's Infantry Mine kills a deploying Rebel Trooper; Light's Infantry Mine kills a deploying Stormtrooper; near miss: Luke survives, only the mine is lost |
| booma | Booma | 3 | Light Side | `LostCardFromTableResult` whose weapon is Booma; lost card is an opponent's character or vehicle. | 3: catalog; destiny 1 < 2 present, a Stormtrooper is lost; near miss: destiny 2, nothing lost |
| fire-at-will | Fire At Will | 3 | Generic | `PlayCardResult` of a weapon deployed while a battle is on. | 4: catalog; Rapid Fire puts Quad Laser Cannon on the Corvette (Light); Heavy Fire Zone puts Turbolaser Battery on Devastator (Dark); near miss: Turbolaser Battery deployed in the deploy phase |
| pinned-down | Pinned Down | 5 | Generic | New card fact `battle-destiny-added` with Outflank or Firefight as the card; awarded if that player wins the battle. | 4: catalog; Outflank with E-webs at both neighbouring Endor sites, Dark wins; Firefight with cannons there, Light wins; near miss: Outflank, Dark loses |
| energy-shell | Energy Shell | 3 | Dark Side | `HitResult` whose weapon is Energy Shell Launchers. | 3: catalog; destiny 1 = the Rebel Trooper's destiny number; near miss: destiny 3 |

Total: 21 rows (21 achiever rows, no inverse rows), 76 tests.

## Engine hooks (report only, each null-checks the achievement listener)

- `AddUntilEndOfBattleModifierEffect` (logic): new no-op `afterModifierAdded(game)`, called once the modifier is added.
  Only the two effects below override it.
- `AddBattleDestinyEffect` (cards): reports `battle-destiny-added` (player with the added destiny, the action's source
  card). Every card that adds battle destiny through this effect now reports it; the module reads only Imperial Command,
  Rebel Leadership, Outflank and Firefight.
- `DrawsNoMoreThanBattleDestinyEffect` (cards): reports `battle-destiny-limited` (performing player, source card).
- `CancelForceDrainEffect` (cards): next to the existing `drain-canceled` fact, also reports `drain-canceled-with`
  (canceling player, the canceling card).
- `Card1_246` Full Scale Alert: `full-scale-alert` when its destiny succeeds and movement is blocked.
- `Card1_274` Trooper Charge: `trooper-charge` with the charging trooper, when the Interrupt resolves.

## Not built

None.

## Notes for Bill

- **Sentry Duty** counts the sentry by title, as the partners' own text does ("your Hoth Sentry", ...), so the Virtual
  Defensive Shield versions of Death Star Sentry and Yavin Sentry count too, though the row says "sentry Effect".
- **Prepare Your Troops** needs the battle option of the Interrupt (add a destiny, or limit the opponent's), with your
  general in the battle at a site when it resolves; taking a card into hand with Imperial Command does not count. The
  Reflections Gold combo cards and any Virtual version that uses the same effects count too.
- **Concentrate All Fire** is built as worded: any vehicle your artillery hits or crashes, not only an opponent's.
- **Minefield** is tested with Infantry Mine; Vehicle Mine and Timer Mine use the same rule (lost card's source is the
  mine, or the mine is the weapon firing).
- **The First Transport Is Away!** reads "your Medium Transport" as the Utinni Effect's target, which the card allows to
  be any medium transport; the test uses Luminous (a Medium Transport) because it needs no separate pilot.
- **Combined Operations** overlaps the Admiral's Order theme (the proposal says keep one of the two); batch b16 builds
  the Admiral's Orders rows.
- **Counterattack** counts the Interrupt as played even if the opponent then cancels it ("You play ...").

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: **The Chain Of Command** counts generals only: "You have 3 or more generals on table." (was
  admirals and generals; Imperial Admiralty covers admirals). Note: Dark Side has only two non-Virtual generals in GEMP
  (General Tagge; General Veers / Veers, one persona), so Dark needs a Virtual general (General Nevar, General
  Grievous, Allegiant General Pryde, Hux...) for this row; Light has many (Dodonna, Rieekan, Madine, Calrissian,
  McQuarrie, Walex Blissex, General Jar Jar, Gungan General, Obi-Wan...).
- Changed by Bill 21 Dec: **Send A Detachment Down**: "You win a battle at a site where all your ability there comes
  from troopers and/or creature vehicles." (was 5 or more troopers). A non-trooper character riding a creature vehicle
  adds its own ability, so it breaks the row.
- **The Chain Of Command** is Light Side (21 Dec 2026): Dark has only two Decipher generals (General Tagge, General Veers), so 3 would need Virtual cards, which Bill doesn't want required. Imperial Admiralty (3 admirals) is Dark's row.
