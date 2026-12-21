# Batch b20: Epic Events and signature Effects, first half

swccg-guild/work#1697 (part of #1673). Source: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md)
section 8, rows 1 to 12 in table order (12 achiever rows and their 5 inverse rows, 17 rows in all). Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b20.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch20Module`. Tests: `achievements/b20/` (59 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

**Split with b21:** b20 takes rows 1 to 12 of section 8, from Your Focus Determines Your Reality to
**Sent To The Spice Mines** (last row taken by b20). b21 takes row 13 (Apology Accepted, Captain Needa) to the end.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| your-focus-determines-your-reality | Your Focus Determines Your Reality | 3 | Light Side | `AboutToUseCombatCardInsteadOfDestinyDrawResult` whose action source is Inner Strength marks the player; `LightsaberCombatResultDeterminedResult` / `DuelResultDeterminedResult` awards the winner if marked. Marks reset on `LightsaberCombatInitiatedResult` / `DuelInitiatedResult` and after each result | Obi-Wan uses a combat card and wins (Light); wins without using it; uses it and loses |
| fear-is-my-ally | Fear Is My Ally | 3 | Dark Side | same, Deep Hatred | Maul uses a combat card and wins (Dark); wins without; uses it and loses |
| im-a-person-and-my-name-is-anakin | I'm A Person, And My Name Is Anakin | 3 | Light Side | `RetrieveForceResult` with source title I Did It! (its only retrieval is the Boonta Eve Podrace one) | Podrace placed out of play, 4 of 6 retrieved; same with an empty Lost Pile (nothing retrieved) |
| can-you-spare-a-credit | Can You Spare A Credit? | 3 | Generic | new fact `used-opponents-force\|N` (hook below); the player must have an active `MAY_USE_OPPONENTS_FORCE` modifier from Beggar (the Beggar & Revolution combo counts as Beggar) or If The Trace Was Correct | Beggar (Light), If The Trace Was Correct with Maul escorting Padme (Dark), Beggar on table but own Force used |
| tatooine-is-sparsely-populated | Tatooine Is Sparsely Populated | 1 | Generic | same fact, to the opponent of the player who used the Force (any card) | both sides, own Force used |
| youre-far-too-trusting | You're Far Too Trusting | 5 | Dark Side | `BlownAwayCalculateForceLossStepResult`: planet system titled Alderaan, source Commence Primary Ignition | Alderaan hit; miss; Dantooine hit |
| dantooine-is-not-too-remote | Dantooine Is Not Too Remote | 5 | Dark Side | same, Dantooine | Dantooine hit; miss; Alderaan hit |
| an-effective-demonstration | An Effective Demonstration | 1 | Light Side | same result, Dantooine (any source), to the performer's opponent | Dantooine hit; miss; Alderaan hit |
| now-witness-the-firepower | Now Witness The Firepower | 10 | Dark Side | same result, distinct planet systems per performer reach 2 (any source) | Alderaan then Dantooine with two copies of Commence Primary Ignition; one hit and one miss |
| cried-out-in-terror | Cried Out In Terror | 3 | Light Side | same count, to the performer's opponent | same two games |
| its-operational | It's Operational! | 3 | Dark Side | `LostForceResult` with source title That Thing's Operational, victim not its owner, amount lost so far in that loss 3 or more | X = 2 + 1 site = 3; X = 2 + no site = 2 |
| its-a-trap | It's A Trap! | 1 | Light Side | same, to the victim | same |
| help-me-obi-wan-kenobi | Help Me, Obi-Wan Kenobi | 5 | Light Side | `RetrieveForceResult` with source title Death Star Plans (it only retrieves after its droid or Bothan Spy target carries the plans to a Yavin 4 site) | R2-X2 carries them home; Bothan Spy; plans stolen but not carried to Yavin 4 |
| youre-my-only-hope | You're My Only Hope | 5 | Light Side | `RetrieveForceResult` with source title Our Most Desperate Hour, running count 6 | Luke + Obi-Wan + BoShek = 6; Luke + Obi-Wan + Leia = 5 |
| begin-the-evacuation | Begin The Evacuation | 3 | Light Side | same, The First Transport Is Away!, 6 | 3 passengers (6); 2 passengers (4) |
| sent-to-the-spice-mines | Sent To The Spice Mines | 3 | Dark Side | `RetrieveForceResult` with source title Spice Mines Of Kessel | escort and captive reach Kessel; they stay at Tatooine |
| smashed-into-who-knows-what | Smashed Into Who-Knows-What | 1 | Light Side | `LostCardFromTableResult` whose action source is Spice Mines Of Kessel and whose card belongs to the other player (the captive) | same two games |

Inverse rows' side is the victim's side, as in the other batches (Base One Is Gone, Last Call).

## Engine hook

- `gemp-swccg-logic/.../logic/effects/UseForceEffect.java`: report-only `onFact(game, player, "used-opponents-force|N")`
  in the step that already writes "X uses N of Y's Force" to the game log. Nothing else reported when a player
  used Force from the opponent's Force Pile. No game behaviour changed.

## Found while testing (not changed)

- **If The Trace Was Correct** (`Card11_080`), required "Use opponent's Force" trigger: unlike Beggar (`Card1_044`), it
  does not check how much of the opponent's Force is already chosen, so with an empty Force Pile it asks "Choose amount
  of opponent's Force to use" again after every answer (seen with a deploy cost of 1; each answer also counts toward the
  card's 3-per-turn limit). The test uses the optional offer instead (Dark holds 1 Force of its own). A card fix for a
  later ticket: add `&& minOpponentForceToUse > useForceEffect.getAmountForOpponentToUse()` as Beggar does.
- Commence Primary Ignition blowing away Alderaan or Dantooine with no sites of them on table makes Light lose no Force
  in GEMP (the tests assert 0).

## Not built

None.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: Can You Spare A Credit? reads "You use Force from an opponent's Force Pile with If The Trace Was Correct or Beggar." (Beggar & Revolution still counts as Beggar; detection unchanged).
- Changed by Bill 21 Dec: It's Operational! and It's A Trap! need 3 or more Force at once (was 4); It's Operational! is 3 points (was 5), It's A Trap! stays 1.
