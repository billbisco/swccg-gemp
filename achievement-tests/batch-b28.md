# Batch b28: troopers, guards and courts; professions; droid types

swccg-guild/work#1717 (part of #1707). Source: [proposals/pass3-factions-and-classes.md](proposals/pass3-factions-and-classes.md)
sections A (Troopers, guards and courts, gap fills), B (Professions: accountants, tax collectors, gas miners, gunners,
bounty hunters) and D (Droid types), with Bill's review of 19 Dec 2026 applied: 16 achiever rows, none with an inverse
row (each is about your own board or deck theme, §3). Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b28.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch28Module`. Tests: `achievements/b28/` (65 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

Section B's bounty hunter row (As You Wish) is kept in pass3-weapons-devices-pilots.md (the proposal says so), so it is
not built here.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| on-the-double | On The Double | 3 | Generic | `onResponsesFinished`: one batch of 4 completed `MovedUsingLandspeedResult`s holding an Imperial Squad Leader or Rebel Squad Leader and exactly 3 other troopers of the same owner to the same site (Rebel Guards count with the Rebel Squad Leader); the squad trigger adds the 3 to the leader's move, so all four arrive together | Imperial Squad Leader + 3 Stormtroopers (Dark); Rebel Squad Leader + 2 Rebel Troopers + Rebel Guard (Light); leader moves alone |
| hold-the-line | Hold The Line | 3 | Generic | completed `MovedResult` with `isReact()` to a Hoth site where the mover's Echo Base Trooper Officer or Snowtrooper Officer is, a trooper moving; or new fact `shawn-valdez` (hook below) with the trooper now at the battle location | Snowtrooper reacts to the Snowtrooper Officer's Echo Corridor (Dark); Shawn Valdez moves an Echo Base Trooper into his battle (Light); regular move to the officer's site |
| paired-with-a-veteran | Paired With A Veteran | 1 | Generic | new fact `recruit-boost` (hook below); or a Rebel Trooper Recruit / Stormtrooper Cadet forfeited (`AboutToForfeitCardFromTableResult` remembers whether the owner's leader or non-recruit / non-cadet trooper was at its site, `ForfeitedCardTo...PileFromTableResult` awards) | Cadet boosts a Stormtrooper (Dark); Recruit boosts a Rebel Trooper (Light); Recruit forfeited beside a Rebel Trooper (Light); Recruit forfeited alone |
| attention-this-is-lando-calrissian | Attention! This Is Lando Calrissian | 3 | Generic | on deploy / completed move: the player's Lando (`Filters.Lando`) at a Cloud City site with 2 or more of their Cloud City troopers there | second Cloud City Trooper joins Lando (Light); the same with Dark's Lando (Dark); trooper deployed to another Cloud City site |
| sworn-protectors | Sworn Protectors | 3 | Dark Side | `BattleEndedResult`: the winner's participants include a Royal Guard armed with a Force Pike | armed Royal Guard wins; unarmed Royal Guard wins |
| senate-guard | Senate Guard | 1 | Generic | new fact `coruscant-guard` (hook below) | Dark guard boosts Aks Moe; Light guard boosts Tendau Bendon; guard deployed, action unused |
| guard-duty | Guard Duty | 3 | Generic | on deploy / move: the player's characters titled Rebel Guard or with the Imperial Trooper Guard keyword (Dainsom counts) &ge; 3 | third Imperial Trooper Guard (Dark); third Rebel Guard (Light); 2 Rebel Guards + Rebel Squad Leader (guard keyword, not a Rebel Guard) |
| guards-of-the-senate | Guards Of The Senate | 3 | Generic | on deploy / move / Coruscant Guard action: a player with 2 or more Coruscant Guards at Galactic Senate holds `getPlayerWithSenateMajority` | Dark's second guard with Aks Moe; Light's with Tendau Bendon; no senator (no majority); the other side holds the majority |
| the-imperial-ruling-council | The Imperial Ruling Council | 3 | Dark Side | **retired** 21 Dec 2026, no longer awarded | Sim Aloo joining the Emperor and Janus earns The Emperor's Council only |
| moseps-assistant | Mosep's Assistant | 3 | Dark Side | `ForceDrainCompletedResult` at a Jabba's Palace site while the drainer's Gailid is at the Audience Chamber | drain of 2 at the Audience Chamber; drain of 1 with Gailid at the Entrance Cavern |
| cooking-the-books | Cooking The Books | 3 | Generic | on deploy / move: the player's accountants (`Filters.accountant`) &ge; 2 | Gailid joins Mosep (Dark); Tessek joins Kebyc (Light); Mosep + Stormtrooper |
| willrow-hood | Willrow Hood | 3 | Generic | `ForceDrainCompletedResult` at a Bespin cloud sector while the drainer's Tibanna Gas Miner is at a Cloud City site | Light drains 3 at Bespin: Cloud City; Dark drains 3; Dark's miner on Tatooine (drain 2) |
| tail-gunner | Tail Gunner | 3 | Generic | `HitResult`: target a starship or vehicle; weapon a starship / vehicle weapon (or a permanent weapon); the starship or vehicle that fired it (`getCardFiringWeapon()`, else the weapon's bearer) has the owner's gunner aboard (`Filters.hasAboard`) | Turbolaser Battery hits with Imperial Gunner aboard (Dark); Heavy Turbolaser Battery with Rogue Gunner (Light); hit with the gunner elsewhere; miss with the gunner aboard |
| see-if-you-cant-lock-it-down | See If You Can't Lock It Down | 3 | Generic | `BattleEndedResult`: the winner's droids aboard a starship or vehicle at the battle location &ge; 2 | Star Destroyer with R5-A2 and R4-M9 (Dark); Star Cruiser with R5-D4 and R2-X2 (Light); one droid aboard |
| gonk | Gonk! | 3 | Generic | new fact `power-doubled` (hook below), card a power droid of the player | EG-6 drawn while Dark has less power (Dark); EG-4 (Light); EG-6 drawn with more power (nothing doubled) |
| fixit | Fixit | 3 | Generic | new fact `medical-droid` (hooks below), card a medical droid of the player | 2-1B places the Rebel Guard lost to Luke? Luuuuke! in the Used Pile (Light); FX-10 places the forfeited 'hit' Stormtrooper (Dark); 2-1B at another site |

## Engine hooks (report only, no game behaviour changed)

- `gemp-swccg-cards/.../set3/light/Card3_019.java` (Shawn Valdez): `onCardFact(game, playerId, "shawn-valdez",
  trooperToMove)` in the passthru that follows each trooper's regular move. His move is a regular move
  (`MoveCardAsRegularMoveEffect`), so `isReact()` does not see it.
- `gemp-swccg-cards/.../set106/light/Card106_006.java` (Rebel Trooper Recruit) and `set106/dark/Card106_016.java`
  (Stormtrooper Cadet): `onCardFact(game, playerId, "recruit-boost", self)` with the power +1, when the target is not the
  card itself. GEMP's target filter (`Filters.present(self)`) already excludes the card itself, so a recruit cannot
  boost itself; the check only guards the wording "another".
- `gemp-swccg-cards/.../set12/light/Card12_003.java` and `set12/dark/Card12_100.java` (Coruscant Guard):
  `onCardFact(game, playerId, "coruscant-guard", self)` with the politics +2.
- `gemp-swccg-logic/.../logic/effects/DoublePowerPresentInBattleEffect.java`: `onCardFact(game, player,
  "power-doubled", actionSource)` after the doubling modifier is added. Only EG-6 (`Card1_175`) and EG-4 (`Card3_008`)
  use this effect, so one hook covers both (the proposal suggested one in each card).
- `gemp-swccg-cards/.../set3/light/Card3_001.java` (2-1B): a passthru after `PutCardFromLostPileInUsedPileEffect` reports
  `onCardFact(game, playerId, "medical-droid", self)`.
- `gemp-swccg-cards/.../set3/light/Card3_009.java` (FX-7) and `set3/dark/Card3_086.java` (FX-10): the same fact in both
  branches (a 'hit' character about to be lost is placed in the Used Pile; about to be forfeited is forfeited to the
  Used Pile).

## Found while building (not changed)

- **Hold The Line**: the officers' react is offered on the officer card ("Move trooper as a 'react'"), and the trooper is
  chosen next.
- **Paired With A Veteran**: the forfeit clause counts any leader or non-recruit / non-cadet trooper of yours at the site,
  as the row says ("your leader or veteran trooper"); the cards' own attrition text also requires a Rebel [Imperial]
  leader, which the row does not.
- **Willrow Hood**: Tibanna Gas Miner adds 1 only to drains at cloud sectors related to its site, so a miner on Tatooine
  adds nothing (drain 2 in the near miss).

## Not built

None. (As You Wish is built with pass3-weapons-devices-pilots.md, per the proposal.)

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: The Imperial Ruling Council is retired (`"retired": true`): it is redundant with The Emperor's Council, which no longer needs Vader.
