# Batch b08: the ground war, part 1 (swccg-guild/work#1685, part of #1673)

Proposal: [proposals/ground-war.md](proposals/ground-war.md), sections "Walkers (AT-AT and AT-ST)",
"Snowspeeders and other T-47s", "Speeder bikes and the Endor ground war". 17 achiever rows + 1 inverse row, all built.

- Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b08.json`
- Detection: `com.gempukku.swccgo.achievements.modules.Batch08Module` (each row at most once per player per game)
- Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b08/` (harnesses `GroundWar`, `LandingHarness`, `CannonHarness`)
- Engine hook (report only): `Card13_082` (Prepare For A Surface Attack) reports card fact `surface-attack-deployed` from
  `cardDeployed` of both its Reserve Deck deploys. Nothing else in the engine changed.

| Id | Name | Points | Side | Group | How it is detected | Tests |
|---|---|---|---|---|---|---|
| imperial-walkers-are-coming-in | Imperial Walkers Are Coming In | 1 | Dark Side | Ships and places | `PlayCardResult` (deployed) of an `AT_AT` to a `Hoth_site` | Blizzard Walker to North Ridge; near misses: to Tatooine, an AT-ST to North Ridge |
| walker-garrison | Walker Garrison | 5 | Dark Side | Ships and places | after an AT-AT deploys or completes a move: your AT-ATs at 3+ distinct Hoth sites | third site earns; 3 AT-ATs at 2 sites does not |
| you-may-start-your-landing | You May Start Your Landing | 5 | Dark Side | Force | `LostForceResult` with source You May Start Your Landing (not a drain), summed per victim per turn, 3+ | 3 marker sites earns; 2 does not; 2 + 2 in two turns does not (window resets) |
| weve-spotted-imperial-walkers | We've Spotted Imperial Walkers (inverse) | 1 | Light Side | Force | same moment, given to the player who lost the Force | 3 earns for Light only; 2 does not |
| all-terrain-armored-transport | All Terrain Armored Transport | 3 | Dark Side | Battle | `BattleResultDeterminedResult` at a site: winner's participants include an `AT_AT` and an `AT_ST` | Blizzard 2 + Blizzard Scout 1 win; Blizzard 2 alone does not |
| scout-walkers | Scout Walkers | 3 | Generic | Plays | a react (`MovedResult.isReact()` or `PlayCardResult.isAsReact()`) of an `AT_ST` whose destination is the battle or Force drain location | Dark: Blizzard Scout 1; Light: Tempest Scout 1 stolen with Free Ride; near miss: a Speeder Bike reacts |
| trample | Trample | 3 | Dark Side | Plays | `LostCardFromTableResult` of an opponent's character whose source card has the title Trample (so the Trample & Lightsaber Deficiency combo counts) | destiny 2 > ability 1 earns; destiny 1 does not |
| wall-of-fire | Wall Of Fire | 3 | Dark Side | Plays | `LostCardFromTableResult` of an opponent's `trooper` with source Wall Of Fire | destiny 2 > 1 trooper earns; destiny 1 does not |
| out-of-the-sky | Out Of The Sky | 3 | Dark Side | Battle | `HitResult` whose weapon is an `AT_AT_Cannon` (any target) | hit from the adjacent site earns; a miss does not |
| two-sites-away | Two Sites Away | 5 | Dark Side | Battle | same hit, Electro-Rangefinder on the cannon (or on its AT-AT), and `getDistanceBetweenSites` = 2 | hit 2 sites away earns (and Out Of The Sky); hit at the adjacent site with the Rangefinder does not |
| prepare-for-a-surface-attack | Prepare For A Surface Attack | 3 | Dark Side | Plays | card fact `surface-attack-deployed` (hook above) for a card now in play | Stalker deployed from Reserve Deck earns; declining the trigger does not |
| keep-tight-now | Keep Tight Now | 3 | Light Side | Ships and places | on a T-47 deploy: your `T_47`s on table, 4+ | fourth T-47 earns; 3 does not |
| rogue-squadron | Rogue Squadron | 5 | Light Side | Ships and places | on a T-47 deploy or a character deployed/moved aboard a T-47: Rogue 1-4 all on table and `piloted` | pilot deployed aboard Rogue 4 earns; pilot aboard Rogue 3 with Rogue 4 empty does not |
| good-shot-janson | Good Shot, Janson! | 3 | Light Side | Ships and places | `VehicleCrashedResult` by Power Harpoon of an opponent's vehicle | destiny 5 + maneuver 4 crashes Blizzard 2; destiny 4 does not; destiny 0 crashes your own Snowspeeder and does not |
| speeder-chase | Speeder Chase | 1 | Generic | Plays | card fact `interrupt-played` of Get Alongside That One or High-speed Tactics (either mode) | Light plays Get Alongside That One; Dark plays High-speed Tactics; Trample earns nothing |
| quick-jam-their-comlink | Quick, Jam Their Comlink | 3 | Generic | Battle | `BattleResultDeterminedResult`: a winner's participating `speeder_bike` with a character pilot aboard | Dark (Biker Scout Trooper) and Light (Paploo) wins; win with an unpiloted bike present does not |
| biker-scout-patrol | Biker Scout Patrol | 3 | Dark Side | Ships and places | on a speeder bike deploy or a biker scout deployed/moved aboard one: your speeder bikes with a `biker_scout` pilot, 4+ | fourth biker scout aboard earns; an Imperial Pilot on the fourth bike does not |
| glider-attack | Glider Attack | 3 | Light Side | Battle | `HitResult` by Ewok Glider of a character or creature | destiny 3 - 1 > 1 earns; destiny 2 does not |

Test count: 60 tests in 18 files, all passing. Whole achievement suite: 1185 tests, 0 failures. `achaudit.py`: 284 rows,
all "meets standard".

## Notes on card behaviour (no question for Bill)

- **Scout Walkers**: a react *away* from a battle does not count; the row says "reacts to a battle or Force drain".
- **Two Sites Away**: in GEMP the AT-AT can fire into a battle 2 sites away while it is not in that battle (the target
  must be participating), which is how the test plays it.
- **You May Start Your Landing**: the Effect fires once per control phase, so in practice one use with 3 marker sites
  earns it; Force lost to it over two turns does not add up.
- **Prepare For A Surface Attack** needs the hook because a `PlayCardResult` does not say which card's text deployed
  the card.

## Not built

None.
