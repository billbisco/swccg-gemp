# Batch b24: weapons, Podracing and Senate extras, equipment and starship devices

swccg-guild/work#1701 (part of #1673). Source: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md)
sections 12 (Weapons not yet covered), 15 (Podracing and Senate extras) and 16 (Equipment loadouts and starship
devices, Bill 18 Dec): 21 achiever rows and their 5 inverse rows, 26 rows in all. Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b24.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch24Module`. Tests: `achievements/b24/` (106 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

Not duplicated: the catalog's I Did It! / You're Bantha Fodder (win / lose Boonta Eve Podrace, any side), the race
destiny row and Majority / Their Majority stay as they are; the new Podrace rows are earned alongside them.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| yoto-yoto | Yoto Yoto | 3 | Dark Side | `LostCardFromTableResult` whose source (or the weapon firing) is Thermal Detonator, card owned by the other player | detonation makes the Echo Base Trooper lost (Dark); destiny matches nothing |
| lost-in-the-blast | Lost In The Blast | 1 | Light Side | same result, to the owner of the card lost | same two games |
| let-go-your-conscious-self | Let Go Your Conscious Self | 3 | Generic | `LostCardFromTableResult` whose source is a Seeker (`Filters.seeker`), an opponent's character | Leia Seeker / Rebel Trooper (Dark); Tagge Seeker / Stormtrooper (Light); Leia Seeker takes Dark's own Stormtrooper |
| target-that-gun | Target That Gun | 3 | Generic | `HitResult` by an artillery weapon (`Filters.artillery_weapon`), to the weapon's owner | E-web Blaster hits (Dark); E-web misses; Medium Repeating Blaster Cannon hits (Light) |
| fire-everything | Fire Everything | 3 | Light Side | `FiredWeaponResult` in a battle once `FiredWeaponsInBattleCondition(player, 2, not lightsaber)` holds and the player has an active Aim High Effect (Endor, Reflections Gold) | two Blaster Rifles fired, total power 2 + 5; one fired |
| sharpshooter | Sharpshooter | 3 | Generic | `HitResult`: the card firing (or the weapon) is at a site 1 (or 2, Electro-Rangefinder) sites from the target's site | AT-AT Cannon from North Ridge into the Ice Plains (Dark); Medium Repeating Blaster Cannon from North Ridge (Light); E-web hit at the same site |
| too-accurate-for-sand-people | Too Accurate For Sand People | 3 | Dark Side | `HitResult` by Laser Projector on an opponent's character | Laser Projector at the Cantina hits; misses |
| no-disintegrations | No Disintegrations | 3 | Generic | `CaptureCharacterResult` or `ReturnedCardToHandFromTableResult` (a character) while a weapon is firing (`WeaponFiringState`), victim the weapon owner's opponent | Zuckuss' Snare Rifle captures (Dark); Stun Blaster returns a Stormtrooper to hand (Light); Snare Rifle misses |
| fire-in-the-hole | Fire In The Hole | 3 | Generic | `LostCardFromTableResult` whose source is Concussion Grenade or Bossk's Mortar Gun, an opponent's card | grenade (Light); Mortar Gun (Dark); grenade destiny 0 (only the thrower lost) |
| big-game-hunter | Big Game Hunter | 3 | Generic | `HitResult` by Luke's Hunting Rifle or URoRRuR'R'R's Hunting Rifle on a character or creature | Luke's rifle (Light); URoRRuR'R'R's rifle (Dark); miss |
| you-wont-walk-away-from-this-one-slave-scum | You Won't Walk Away From This One, Slave Scum | 3 | Generic | `DamagedPodracerResult` whose performing player does not own the Podracer | Pit Crews on Anakin's Podracer (Dark); Losing Track on Sebulba's (Light); Pit Crews on Dark's own; miss |
| bad-track | Bad Track | 1 | Generic | same result, to the Podracer's owner | same four games |
| tuskens-on-the-dune-turn | Tuskens On The Dune Turn | 3 | Generic | new fact `race-destiny-removed` (hooks below) naming a race destiny of the other player; Ben Quadinaros' swap seen as `RaceDestinyStackedResult` of an opponent's race destiny onto the performer's Podracer | Tusken Raider shoots (Dark); miss; A Step Backward on Sebulba's (Light); A Step Backward on Light's own only; Ben Quadinaros' swap (Dark); Podracer Collision (Dark) |
| youve-never-won-a-race | You've Never Won A Race? | 3 | Light Side | `PodraceFinishedResult`: `getPodraceWinner()` is the Light player | Light wins; Dark wins; total 24 |
| you-swindled-me | You Swindled Me! | 1 | Dark Side | same, to `getPodraceLoser()` when Light won | same three games |
| mind-tricks-dont-work-on-me-only-money | Mind Tricks Don't Work On Me. Only Money. | 3 | Dark Side | same, Dark wins | same three games |
| a-close-race | A Close Race | 1 | Light Side | same, the loser when Dark won | same three games |
| who-needs-a-podracer | Who Needs A Podracer? | 3 | Generic | at `PodraceFinishedResult`, the winner never stacked a race destiny on a Podracer of their own (`RaceDestinyStackedResult` onto a `Filters.Podracer`) | Dark wins on the arena; Light wins on the arena; Light wins with Anakin's Podracer |
| the-true-rulers-of-the-republic | The True Rulers Of The Republic | 3 | Generic | on a senator's `PlayCardResult` / completed move / relocation, count that player's senators (`Filters.senator`) at Galactic Senate | fifth Light senator deployed; fifth Dark senator; fourth Dark senator (with 4 Light senators there) |
| a-vote-of-no-confidence | A Vote Of No Confidence | 3 | Generic | new fact `vote-now-drew\|N` (hook below), N &ge; 4 | Light draws 4; Dark draws 4; Light chooses 3 of 4 |
| hero-of-a-thousand-devices | Hero Of A Thousand Devices | 3 | Generic | weapon or device deployed on (or transferred / relocated to) a character: its owner's weapons and devices attached to it &ge; 4 (permanent weapons don't count) | Echo Base Trooper's fourth piece (Light); Stormtrooper's fourth (Dark); third |
| all-troops-will-debark-for-ground-assault | All Troops Will Debark For Ground Assault | 3 | Generic | same check: a device whose title has "Backpack" and one whose title has "Utility Belt" | Tatooine Utility Belt + Echo Trooper Backpack (Light, mixed kit); Stormtrooper kit (Dark); backpack + Comlink |
| this-is-the-way | This Is The Way | 3 | Dark Side | same check: Mandalorian Armor and Jet Pack on one character | Jet Pack on Bossk in the armor; armor on Dengar, Jet Pack on Bossk |
| ive-made-a-lot-of-special-modifications-myself | I've Made A Lot Of Special Modifications Myself | 3 | Generic | device deployed on (or transferred to) a starship: its owner's devices attached to it &ge; 3 | Imperial-Class Star Destroyer's third device (Dark); Corellian Corvette's third (Light); second |
| a-few-maneuvers | A Few Maneuvers | 3 | Generic | `getManeuver` &ge; 8 of the starship a deployed card is or is on (starship, pilot, device, Special Modifications, a pilot's flight suit); of every starship when a battle starts; and of the player's starships after each result for the rest of a turn in which they played an Interrupt with "Maneuvers" in its title (A Few Maneuvers, Dark Maneuvers and combos) | A-wing 5 + Special Modifications 2 + Targeting Computer 1 (Light); A-wing at 7; Dengar In Punishing One 5 + Fusion Generator Supply Tanks 1 + Dark Maneuvers 2 (Dark); Punishing One at 7 |
| you-hear-me-baby-hold-together | You Hear Me, Baby? Hold Together! | 3 | Light Side | `CancelCardOnTableResult` of Lateral Damage whose source is the canceling player's own card (not Lateral Damage's own destiny); new fact `lateral-damage-canceled` when it is canceled as it is played; Lateral Damage lost by the Utinni rule while its target (remembered at deploy) is on table and `isImmuneToCardTitle(..., "Lateral Damage")` | Han's Toolkit cancels it on table; Han's Toolkit cancels it as it is played; Fire Extinguisher on R2-D2 aboard the Falcon (immunity); canceled by its own destiny |

Side of the inverse rows: the side of the player it happens to, as in the other batches (Lost In The Blast is Light
Side: only the Dark Thermal Detonator does it).

## Engine hooks (report only, no game behaviour changed)

- `gemp-swccg-cards/.../set12/dark/Card12_124.java` (Tusken Raider, Coruscant): `onCardFact(game, player,
  "race-destiny-removed", raceDestiny)` after the shot race destiny is taken into the opponent's hand. No result is
  emitted for a stacked card taken into hand.
- `gemp-swccg-cards/.../set11/dark/Card11_085.java` (Podracer Collision; Reflections Gold `Card15_271` extends it) and
  `gemp-swccg-cards/.../set15/dark/Card15_272.java` (Podracer Collision & Hit Racer): the same fact for the random race
  destiny returned to hand. (The b24 tests play the Tatooine Podracer Collision; the combo's copy of the hook is the
  same three lines and has no test of its own.)
- `gemp-swccg-cards/.../set11/light/Card11_030.java` (A Step Backward; `Card15_099` Losing Track & A Step Backwards
  uses it): the same fact for each top race destiny put in its owner's Used Pile (no result is emitted for stacked
  cards put in a Used Pile).
- `gemp-swccg-cards/.../set12/light/Card12_071.java` and `set12/dark/Card12_162.java` (Vote Now!; the Reflections Gold
  Vote Now! cards and the two combos extend them): `onCardFact(game, player, "vote-now-drew|N", self)` when the player
  picks N cards to draw (drawing into hand from the Reserve Deck emits no result).
- `gemp-swccg-logic/.../logic/effects/CancelCardBeingPlayedEffect.java`: `onCardFact(game, canceler,
  "lateral-damage-canceled", actionSource)` next to the existing Tallon Roll fact, when the card canceled as it is
  played is Lateral Damage (Major Haash'n and Han's Toolkit cancel it this way; a card canceled while being played
  emits no `CancelCardOnTableResult`).

The Lateral Damage immunity case needs no hook (the proposal suggested one in `AbstractUtinniEffect`): the module
remembers the target when Lateral Damage deploys and, when the Utinni rule makes it lost, checks that the target is
still on table and immune to it. So b24 does not touch `AbstractUtinniEffect`, which b23 (Fire In The Hold) may change.

## Found while building (not changed)

- **Sharpshooter** says "a target at an adjacent site"; the proposal's card list adds Electro-Rangefinder ("2 sites
  away also counts"), so the module counts targets 1 or 2 sites away. If Bill wants adjacent only, drop the `== 2`
  case in `Batch24Module.onHit`.
- **Artillery** in GEMP fires only with a power source present (power droid or fusion generator): the tests use EG-6
  (Dark) and EG-4 (Light). Not a rule of the row, just a setup need.
- **Dark Maneuvers** played twice on one starfighter does not add +4 in GEMP (same-title modifiers are not
  cumulative), so a Dark Side 8 needs a second kind of boost (the test uses Fusion Generator Supply Tanks).
- **Card ids change when a card moves zones** (`getCardId()`); per-card memory across zones must use
  `getPermanentCardId()`. Batch24Module does. Worth checking in other modules that remember cards by id.
- **An exception in a module stops the dispatch** of that result to the modules after it and to the main watcher
  (`AchievementModules.onEffectResult` has no per-module guard; `DefaultActionsEnvironment` catches and logs it).
  Found through a bug fixed during this batch. A per-module try/catch in `AchievementModules` would contain a faulty
  module; that file is shared, so it is left for a follow-up.
- Device counts follow what GEMP allows on table: a character can carry any number of weapons and devices (use is
  limited per turn), and the starship test uses capital starships (any number of devices).

## Not built

None.
