# Batch b23: creatures and devices

swccg-guild/work#1700 (part of #1673). Source: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md)
sections 10 (Creatures) and 11 (Devices). Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b23.json`
(20 rows: 18 achiever rows and 2 inverse rows). Detection: `com.gempukku.swccgo.achievements.modules.Batch23Module`.
Tests: `achievements/b23/` (79 tests, all real-card games; harnesses `CreatureTable`, `DeviceTable`, `SpaceTable`;
`achaudit.py`: every row meets standard). **No engine hooks**: every row reads results GEMP already emits. Every row
is earned at most once per player per game.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| i-used-to-bullseye-womp-rats | I Used To Bullseye Womp Rats | 3 | Light Side | `BullseyedResult` whose bullseyeing card is Luke's T-16 Skyhopper; the T-16's owner | Luke's T-16 bullseyes a Womp Rat (Light only), the plain Incom T-16 has no bullseye, two bullseyes in two turns count once |
| this-is-no-cave | This Is No Cave | 3 | Generic | `EatenResult` by a Space Slug of an opponent's starfighter; or `DefeatedResult` by a Space Slug of an opponent's starfighter followed by that starfighter's `RelocatedBetweenLocationsResult` (to the Belly) | Dark slug sends the X-wing to the Belly, Dark slug eats the X-wing, Light slug eats the TIE, slug destinies too low (0 + 0) |
| the-cave-is-collapsing | The Cave Is Collapsing | 1 | Generic | inverse of the above, the starfighter's owner | X-wing eaten (Light), TIE sent to the Belly (Dark), X-wing survives |
| theres-something-alive-in-here | There's Something Alive In Here | 3 | Dark Side | `EatenResult` by a Dianoga of a character | Dianoga eats a trooper at the Trash Compactor, Dianoga misses (destiny 0), a Dragonsnake meal is not a Dianoga |
| hanging-in-the-wampa-cave | Hanging In The Wampa Cave | 1 | Dark Side | `PlayCardResult` of Frozen Dinner, Immediate Effect (the Hoth card) | Frozen Dinner on a trooper alone at Wampa Cave (Dark only), the Virtual Frozen Dinner (an Effect deployed on table) |
| chewing-on-the-power-cables | Chewing On The Power Cables | 3 | Generic | `ParasiteAttachedResult` of a Mynock onto an opponent's starfighter | Dark Mynock on the X-wing, Light Mynock on the TIE, Dark Mynock on Dark's own TIE |
| something-spat-him-out | Something Spat Him Out | 3 | Dark Side | `DefeatedResult` whose defeating cards include a Dragonsnake, victim a character | Dragonsnake defeats a trooper, Dragonsnake defeats R2-D2 ("may attack droids"), a Dianoga defeat is not a Dragonsnake |
| ill-take-that-one | I'll Take That One | 3 | Generic | `StolenResult` of a droid that still carries a Restraining Bolt, the thief having a Caller at the droid's site | Dark Caller steals Light's bolted R2-D2, Light Caller steals Dark's bolted EV-9D9, no bolt means no steal |
| your-droids-theyll-have-to-wait-outside | Your Droids, They'll Have To Wait Outside | 3 | Generic | when a Droid Detector, Wuher, Restraining Bolt or Dismantle On Sight deploys (`PlayCardResult`), count the deploying player's own cards of those titles on table; 3 or more | third Droid Detector (Dark), Wuher + bolt + Droid Detector (Dark), three Light bolts deployed one by one (Light; none after two), two detectors, the opponent's bolt does not count |
| they-never-even-asked-me-any-questions | They Never Even Asked Me Any Questions | 3 | Dark Side | `LostForceResult` whose source is the player's Interrogation Array or Aiiii! Aaa! Agggggggggg!, lost by the opponent | Interrogation Array, Aiiii!, both in one turn count once, a Force drain at Light's site |
| i-feel-terrible | I Feel Terrible | 1 | Light Side | inverse of the above, the player who lost the Force | Interrogation Array, Aiiii!, a Force drain |
| detention-block-aa-23 | Detention Block AA-23 | 3 | Dark Side | `RetrieveForceResult` whose source is the player's own Corporal Prescott or Torture | Prescott retrieves for the imprisoned Leia (delivered to prison by her escort), Torture on the stolen R2-D2 at the Droid Workshop, a drain at the prison instead |
| lobots-implant | Lobot's Implant | 3 | Light Side | `StackedFromHandResult` onto a Cyborg Construct remembers the card; its `PlayCardResult` from the stack earns | trooper stored then deployed from the Construct, the other trooper deployed from hand |
| hes-no-longer-on-our-scopes | He's No Longer On Our Scopes | 3 | Light Side | `ConcealedResult` of a starfighter now attached to an opponent's capital starship and carrying a Landing Claw (blueprints and attached cards are read directly: a 'concealed' card is inactive) | X-wing claws onto the Imperial-Class Star Destroyer, only Light's own Corvette present (no claw action) |
| im-taking-an-awful-risk-vader | I'm Taking An Awful Risk, Vader | 3 | Dark Side | completed `MovedResult` with `isReact()` of the mover's starship to a location where the mover's Homing Beacon is | Star Destroyer reacts to Light's battle at the Beacon's system, the same move made in Dark's move phase (not a react) |
| nothing-im-all-right | Nothing, I'm All Right | 3 | Light Side | `FiredWeaponResult` during a battle for a weapon on a starship that carries its owner's Targeting Computer, counted per weapon per battle (reset on `BattleInitiatedResult`); the 2nd shot earns | X-wing Laser Cannon fired twice with the Computer, fired once with its own action |
| new-hand | New Hand | 3 | Light Side | `PlayCardResult` of a Bionic Hand whose character is still Disarmed when it deploys (it re-arms right after) | Bionic Hand on Luke after Disarmed, the Virtual Bionic Hand on an armed Luke |
| fire-in-the-hold | Fire In The Hold | 3 | Light Side | Program Trap: `CancelCardOnTableResult` of a Program Trap whose source is a Fire Extinguisher. Battle: `CancelBattleResult` canceled by a Fire Extinguisher. Lateral Damage: the starship each Lateral Damage targets is noted when it deploys; when that Lateral Damage is lost (`LostCardFromTableResult`) with its target still on table and a Fire Extinguisher of the target's owner aboard it, the Extinguisher's immunity did it | trap 'explodes' on a Vine Snake destiny and is canceled, Extinguisher on R2-D2 cancels Dark's battle, Extinguisher deployed on R2-D2 aboard the X-wing makes Lateral Damage lost, Extinguisher on an astromech not aboard (Lateral Damage stays), R2-D2 lets the battle go on |
| backseat-driver | Backseat Driver | 3 | Light Side | a character's `PlayCardResult` (or completed move) leaves it attached to its owner's Luke's Backpack | Kabe deploys into the Backpack, Kabe deploys to the site |
| i-can-see-them | I Can See Them | 1 | Generic | Report-only fact `peeked` (`AchievementListener.reportPeek`), sent by the shared peek effects (every `PeekAt*Effect` base class, and `LookAtCardPileEffect` for face-down piles) when the cards are shown | Electrobinoculars peek and move (Light only); peek and leave it (Light only); Maul's Electrobinoculars (Dark only); Scanning Crew peeks at Light's hand (Dark only); near miss: Electrobinoculars on table, never used |

Groups: creatures in People (ground) and Ships and places (Space Slug, Mynock); devices in Plays, except Detention
Block AA-23 (Force), He's No Longer On Our Scopes and I'm Taking An Awful Risk, Vader (Ships and places) and
Nothing, I'm All Right (Battle). The inverse rows take the victim's side: I Feel Terrible is Light Side (the
Interrogation Array and Aiiii! are Dark cards), The Cave Is Collapsing is Generic.

## Engine hooks

None. The proposal suggested a `utinni-target-immune` hook in `AbstractUtinniEffect` for the Lateral Damage part of
Fire In The Hold; the watcher-only check above does the same without touching the engine. Batch b24's **You Hear Me,
Baby? Hold Together!** can use the same approach (or add the hook then).

## Not built

None: every row of sections 10 and 11 is built.

## Notes for Bill

- **Womp Rat card bug (GEMP).** [Womp Rat](https://wiki.swccg.com/wiki/Womp_Rat) (7_215, `Card7_215`) says "Lost if
  'bullseyed' by Luke's T-16 Skyhopper present", but its code checks for **Luke's X-34 Landspeeder**
  (`Filters.Lukes_X34_Landspeeder`), so a rat bullseyed by [Luke's T-16 Skyhopper](https://wiki.swccg.com/wiki/Luke's_T-16_Skyhopper)
  stays on table. The achievement still works (it rewards the bullseye itself). The card fix is a one-line game change,
  left out here because achievement batches must not change game behaviour.
- **I Can See Them** (ruled 18 Dec 2026): Bill: any peek counts, which also opens the row to cards that peek at the
  opponent's hand. Now "You peek at a card." Earned with e.g.
  [Electrobinoculars](https://wiki.swccg.com/wiki/Electrobinoculars),
  [Maul's Electrobinoculars](https://wiki.swccg.com/wiki/Maul's_Electrobinoculars),
  [Droid Sensorscope](https://wiki.swccg.com/wiki/Droid_Sensorscope) and
  [Scanning Crew](https://wiki.swccg.com/wiki/Scanning_Crew). GEMP reports it from the shared peek effects; a card that
  shows cards with its own code instead of one of those effects does not report it. Looking through your own Lost Pile
  (face up, e.g. while choosing a Force retrieval) is not a peek.
- **Hanging In The Wampa Cave** counts only the Hoth [Frozen Dinner](https://wiki.swccg.com/wiki/Frozen_Dinner)
  (Immediate Effect on a character at Wampa Cave). The two Virtual cards named Frozen Dinner (an Effect deployed on
  table, and a Defensive Shield) have nothing to do with the Wampa Cave, so they do not count.
- **Your Droids, They'll Have To Wait Outside** counts by title, so the Virtual Wuher and the Virtual Dismantle On Sight
  (a table Effect about Reserve Deck timing) count too. Narrowing it to the Decipher cards is a small change if wanted.
- **Something Spat Him Out**: a droid defeated by the Dragonsnake earns it too (a droid is a character); with an
  adjacent exterior site the droid is relocated, otherwise eaten.
