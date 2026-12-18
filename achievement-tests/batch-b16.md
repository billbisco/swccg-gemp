# Batch b16: Admirals, fleet command and the Admiral's Orders (swccg-guild/work#1693, part of #1673)

Proposal: [proposals/space-and-admirals-orders.md](proposals/space-and-admirals-orders.md), sections "7. Admirals and
fleet command" and "8. Admiral's Orders (all 16)" (8.1 to 8.10). 26 achiever rows and 1 inverse row (You Have Failed Me
For The Last Time), all built. The other inverse cells in these sections name family rows: **Outflanked** and **Spun
Out** are built here; **Direct Hit** (Second Shot, Point Blank Range) belongs to batch b15; **Blasted** (Shoot First)
already exists.

- Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b16.json` (27 rows, proposal order; groups:
  People, Ships and places, Battle, and Plays for every section 8 row)
- Detection: `com.gempukku.swccgo.achievements.modules.Batch16Module` (each row at most once per player per game)
- Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b16/` (harnesses `OrdersHarness`,
  `SpinHarness`, `ForceLossHarness`, `SmugglerHarness`)
- Overlap check: b09's **Combined Operations** (win at a *site* related to a system you occupy with Battle Deployment /
  Combined Fleet Action) is a different moment from **Fleet And Fighters** (win at a *system* with both a starfighter and
  a capital starship). b09's **Prepare Your Troops** is the general-at-a-site branch of Imperial Command / Rebel
  Leadership; **Admiral's Command** is the admiral-at-a-system branch. No row is duplicated.

## Engine hooks (report only, no game behaviour changed)

| Card(s) | Fact | Why |
|---|---|---|
| `Card9_002` Combined Fleet Action, `Card9_092` Battle Deployment | `order-vehicle-deployed` (card = the vehicle), from `cardDeployed` of the order's `DeployCardFromReserveDeckEffect` | `PlayCardResult` does not say which action deployed the card (Rolling Out) |
| `Card9_003` Concentrate All Fire, `Card9_093` Fighter Cover | `weapon-destiny-redrawn` (card = the order), after `CancelDestinyAndCauseRedrawEffect` | nothing reports the cancel-and-redraw (Second Shot); the module ties it to the current `WeaponFiringState` |
| `Card9_004` I'll Take The Leader, `Card9_094` Fighters Coming In | `starfighter-relocated-to-docking-bay` (card = the starfighter), after `PlaceAtLocationFromLostPileEffect`, only if the starfighter is back in play | `PlaceCardInPlayResult` has no source (Back To The Hangar) |
| `Card9_005` Taking Them With Us, `Card9_095` Intensify The Forward Batteries (both the owner's and the opponent's action) | `capital-defense-reduced` (card = the target), after the -4 | nothing reports the defense reduction (Point Blank Range) |
| `Card10_014` No Questions Asked | `no-questions-asked-fire` (card = the blaster) before `FireWeaponEffect`; `no-questions-asked-move` (card = the smuggler) after the move, only if it moved | the hit/move results do not say they came through the order (Shoot First, Smuggler's Shortcut) |
| `Card10_032` Black Sun Fleet | `black-sun-fleet-move` (card = the starship) after the move, only if it moved | same (Black Sun Rising) |

Existing facts reused: `battle-destiny-added` from `AddBattleDestinyEffect` (Admiral's Command).

## Rows

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| imperial-admiralty | Imperial Admiralty | 3 | Dark Side | `PlayCardResult` (deployed) of a Dark admiral character: Dark's admiral characters in play, 3+ | Motti + Ozzel, Chiraneau deployed earns; Captain Piett as the third does not |
| youre-in-command-now-admiral-piett | You're In Command Now, Admiral Piett | 3 | Dark Side | `BattleEndedResult`, Dark won at a system: a participating Dark `Executor` that `hasPiloting(Piett)` | Admiral Piett piloting the Executor earns; Chiraneau piloting it does not |
| ackbars-command | Ackbar's Command | 3 | Light Side | same, Light: `Home_One` piloted by `Ackbar` | Ackbar in Home One earns; Ackbar in a Mon Calamari Star Cruiser does not |
| the-chimaera | The Chimaera | 3 | Dark Side | same, Dark: a `Star_Destroyer` piloted by `Thrawn` | Thrawn in the Chimaera earns; Chiraneau in it does not |
| admirals-command | Admiral's Command | 3 | Generic | card fact `battle-destiny-added` from a card titled Imperial Command... / Rebel Leadership..., battle at a system, the player's admiral character participating | Imperial Command for Chiraneau (Dark) and Rebel Leadership for Ackbar (Light) earn; Imperial Command's "limit to one battle destiny" choice does not |
| prepare-for-my-arrival | Prepare For My Arrival | 3 | Dark Side | `PlayCardResult` (deployed) of Alert My Star Destroyer! attached to the owner's character | Chiraneau shuttles aboard a Star Destroyer and gets 7_220: earns; the Virtual 208_38 deployed on table does not |
| as-clumsy-as-he-is-stupid | As Clumsy As He Is Stupid | 3 | Generic | `LostCardFromTableResult` / `ForfeitedCardToLostPileFromTableResult` of an admiral character: the owner's opponent earns it | Motti forfeited (Light earns), Ackbar forfeited (Dark earns); Captain Piett forfeited does not |
| you-have-failed-me-for-the-last-time | You Have Failed Me For The Last Time | 1 | Generic | same result, the owner earns it | same cases, other seat |
| fleet-orders | Fleet Orders | 1 | Generic | `PlayCardResult` (deployed) of an `Admirals_Order` | Battle Deployment (Dark), Combined Fleet Action (Light) earn; the Effect Battle Order does not |
| countermanded | Countermanded | 3 | Generic | same result, while another Admiral's Order owned by the opponent is still on table (`AdmiralsOrderRule` places it in the Used Pile right after) | both directions earn; replacing your own Fighter Cover does not |
| outflanked | Outflanked | 1 | Generic | `LostForceResult` (not drain, not battle damage) whose source is an opponent's Admiral's Order: the loser earns it | Capital Support (Dark earns), We're In Attack Position Now (Light earns); Light's own Let's Go Left costing Light 1 does not |
| spun-out | Spun Out | 1 | Generic | `LostCardFromTableResult` of a starfighter whose source is an opponent's I'll Try Spinning / The Deflector Shield Is Too Strong | both directions earn; losing your own duel does not |
| nothing-gets-off-the-system | Nothing Gets Off The System | 3 | Generic | `LostForceResult` from the order owner's Capital Support / We're In Attack Position Now, loser = the opponent | both orders earn; Let's Go Left Force loss does not |
| admiral-on-the-bridge | Admiral On The Bridge | 1 | Generic | `PlayCardResult` (deployed) of an admiral character attached to the owner's capital starship while Capital Support (9_1) or We're In Attack Position Now (9_96) is on table (the Virtual Capital Support has other text, so only these two count) | Piett aboard a Star Destroyer for 2 (Dark), Ackbar aboard a Star Cruiser for 2 (Light) earn; Piett for the full 4 with no order does not |
| fleet-and-fighters | Fleet And Fighters | 3 | Generic | `BattleEndedResult`, winner at a system with both a starfighter and a capital starship participating, the winner's Combined Fleet Action / Battle Deployment on table | Star Destroyer + TIE (Dark), Star Cruiser + X-wing (Light) earn; a lone Star Destroyer does not |
| rolling-out | Rolling Out | 1 | Generic | card fact `order-vehicle-deployed` for a combat vehicle now in play | Imperial Walker via Battle Deployment, Snowspeeder via Combined Fleet Action earn; the walker deployed from hand does not |
| concentrate-fire | Concentrate Fire | 3 | Generic | `FiredWeaponResult` during a battle by the player's starfighter while the player's Concentrate All Fire / Fighter Cover is on table: distinct starfighters, 3+; reset at battle start/end | three A-wings (Light), three TIEs (Dark) earn (not after two); only two firing does not |
| second-shot | Second Shot | 3 | Generic | card fact `weapon-destiny-redrawn` remembers the current `WeaponFiringState`; a `HitResult` by the player's weapon in that same firing earns it | A-wing Cannon redraw hits (Light), TIE Cannon redraw hits (Dark) earn; a redraw that misses does not |
| back-to-the-hangar | Back To The Hangar | 3 | Generic | card fact `starfighter-relocated-to-docking-bay` for the player's own starfighter | forfeited X-wing (Light) and TIE (Dark) relocated to Docking Bay 94 earn; declining the relocation does not |
| docking-bay-drain | Docking Bay Drain | 1 | Generic | `ForceDrainCompletedResult` at a docking bay with an active `FORCE_DRAIN_AMOUNT` modifier from the drainer's I'll Take The Leader / Fighters Coming In giving that player +1 or more | drains of 2 at Docking Bay 94 for both sides earn; Light draining 1 without occupying Tatooine does not |
| point-blank-range | Point Blank Range | 3 | Generic | card fact `capital-defense-reduced` (current battle, opponent's starship), then a `HitResult` on it by the player's starship weapon in the same battle | Heavy Turbolaser Battery after the -4, both sides, earn; a hit without the reduction does not |
| thats-a-good-trick | That's A Good Trick | 3 | Generic | `LostCardFromTableResult` of an opponent's starfighter whose source is the player's I'll Try Spinning / The Deflector Shield Is Too Strong | both orders earn; a tied duel does not |
| oops | Oops! | 1 | Generic | same result, the lost starfighter is the order owner's own | both orders earn; winning the duel does not |
| torpedoes-away | Torpedoes Away | 3 | Generic | `LostForceResult` from the owner's Let's Go Left / Nothing Can Get Through Our Shield with Force lost so far 2+, loser = the opponent | Proton Torpedoes (Light), Droid Starfighter Laser Cannons (Dark) earn; the A-wing Cannon (1 Force) does not |
| shoot-first | Shoot First | 3 | Light Side | card fact `no-questions-asked-fire` arms the blaster; a `HitResult` on an opponent's character by it (fired by a smuggler) before its `FiredWeaponResult` earns it | Han's Heavy Blaster Pistol hits Motti in the control phase; a miss does not |
| smugglers-shortcut | Smuggler's Shortcut | 1 | Light Side | card fact `no-questions-asked-move` for the player's smuggler | Han moves Mos Eisley to Docking Bay 94 in the control phase; the same move in the move phase does not |
| black-sun-rising | Black Sun Rising | 3 | Dark Side | card fact `black-sun-fleet-move` remembers the starship and Dark's turn number; `BattleEndedResult` won by Dark in that same turn with the starship participating | Stinger moves Kessel to Tatooine and wins there; winning only on Dark's next turn does not |

Tests: 100 in `achievements/b16` (27 files; each has the catalog row, earned for the right seat only, and a near miss;
Generic rows are earned by both sides).

## Not built

None.

## Notes for Bill (GEMP behaviour found while testing; nothing changed)

- **Phase order and Black Sun Rising.** The move phase comes after the battle phase, so Black Sun Fleet's control-phase
  move is the only regular move a starship can make before battling in the same turn. The near-miss test therefore
  checks the turn window (a win on Dark's next turn does not count).
- **I'll Take The Leader / Fighters Coming In power -2.** "Starships without pilot characters aboard are power -2"
  also applies to starfighters with only a permanent pilot (X-wing, TIE Fighter), as the card text reads; the tests'
  damage numbers follow it.
- **Admiral On The Bridge.** Checked by the card on table (9_1 or 9_96), not by the cost actually paid; the tests assert
  the 2-Force saving.
