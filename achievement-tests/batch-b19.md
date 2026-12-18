# Batch b19: hand and pile play, Effects, Defensive Shields and variety, locations

swccg-guild/work#1696 (part of #1673). Source: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md)
sections 4 (Hand, Reserve Deck, Used Pile and Lost Pile play), 7 (Effects, Defensive Shields and deck variety) and
14 (Locations). 16 achiever rows and 1 inverse row (Interrogated): all 17 built. Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b19.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch19Module`. Tests: `achievements/b19/` (69 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| patience-you-must-have | Patience You Must Have | 3 | Generic | hand sizes of both players on `PutCardToHandFromOffTableResult` (draws and takes), `ReturnedCardToHandFromTableResult`, `ReturnedCardToHandFromOffTableResult`; 16 or more | 15 + normal draw (both sides), 14 + 1, 15 + 2 draws earns once |
| and-now-your-highness | And Now, Your Highness | 3 | Dark Side | `HypoQuestionAnsweredResult` (answered Yes/No: the answerer's opponent earns it); refusing is `LostForceResult` with source card Hypo, victim not its owner | answer, refuse and lose 1 Force, no captive (no question offered) |
| interrogated | Interrogated | 1 | Light Side | inverse of the above, same moment: the answering / Force-losing player | answer, refuse (counted once), no captive |
| always-in-motion-is-the-future | Always In Motion Is The Future | 3 | Generic | existing `LookedAtCardsInCardPileResult` whose source is the player's own Electrobinoculars, Maul's Electrobinoculars or Droid Sensorscope; per-game count 3 | Electrobinoculars x2 + Sensorscope (Light), Maul's Electrobinoculars x3 (Dark), 2 uses, 2 + 2 over two turns (earned once, at 3) |
| beware-of-the-dark-side | Beware Of The Dark Side | 3 | Generic | new fact `recirculated-by-card` in `RecirculateEffect` (only when the action has a source card; the end-of-turn re-circulation is a game process without one), reported for the source card's owner | Descent Into The Dark (Light), General Tagge 221_20 "re-circulate" (Dark), end-of-turn re-circulation of both piles |
| do-or-do-not-there-is-no-try | Do. Or Do Not. There Is No Try. | 3 | Generic | new fact `took-into-hand-from-own-pile` in `TakeOneCardIntoHandFromOffTableEffect`: the card came from the player's own Used Pile or Force Pile and the action is game text or an Interrupt (the normal draw is a card pile action and does not count) | Tunnel Vision (Force Pile), Jedi Levitation 4_53 (Used Pile), Blow Parried 13_58 (top of Force Pile, Dark), two normal draws |
| heres-where-the-fun-begins | Here's Where The Fun Begins | 3 | Light Side | new fact `interrupt-played-from-lost-pile` in `PlayInterruptAction`, awarded when the player has This Place Can Be A Little Rough on table | Bith Shuffle from Lost Pile via the flipped objective (then out of play), Bith Shuffle from hand |
| its-not-wise-to-upset-a-wookiee | It's Not Wise To Upset A Wookiee | 3 | Light Side | new fact `savrip-forfeit` in Mantellian Savrip (1_55) after its forfeit-from-hand effect, when the card has left the hand | Luke forfeited from hand after losing to Vader, paying the 5 from Reserve Deck instead |
| what-a-piece-of-junk | What A Piece Of Junk! | 3 | Generic | per-player set of `CardCategory` from `PlayCardResult` (played card's owner) plus the existing `interrupt-played` fact for Interrupts; 7 | location, starship, character, weapon, device, Effect, Interrupt (both sides); 6 types with a repeated character |
| the-phantom-menace | The Phantom Menace | 3 | Generic | on `PlayCardResult` of an Effect, the owner's Effects in play are counted; 8 | 7 Blaster Racks + 1 (Dark), 7 Scanner Techs + 1 (Light), 6 + 1 with 2 of the opponent's Effects on table |
| angle-the-deflector-shield | Angle The Deflector Shield | 5 | Generic | on `PlayCardResult` of a Defensive Shield, the owner's shields in play are counted; 6 | 5 on table + 1 played from Fear Is My Ally / An Unusual Amount Of Fear (both sides), 4 + 1 |
| full-deflector-shields | Full Deflector Shields | 10 | Generic | same count, 10 | 9 + 1 (both sides; Angle also earned), 8 + 1 |
| such-quick-reflexes | Such Quick Reflexes | 3 | Generic | `PlayCardResult` (deployed) of an Effect with subtype IMMEDIATE; per-game count 3 | 3 Tentacles on Light's Interrupts (Dark), 3 Grappling Hooks on Dark's Interrupts (Light), 2 |
| exactly-as-planned | Exactly As Planned | 1 | Generic | `PlayCardResult` (deployed) of the player's card with subtype Utinni Effect (Bill, 18 Dec 2026: "completed" means resolved) | Kessel Run deployed on Han (Light), Spice Mines Of Kessel (Dark); near miss: Grappling Hook, an Immediate Effect |
| three-utinnis | Three Utinnis | 3 | Generic | same result, per-game count 3 (each play counts, a copy played again counts again) | 3 Spice Mines over three Dark turns, 3 Kessel Runs over six Light turns, 2 |
| crude-but-adequate | Crude, But Adequate | 3 | Generic | existing `ConvertLocationResult` whose new location's owner differs from the old location's owner | Dark's Chasm Walkway over Light's, Light's Marketplace over Dark's, a new location (Tatooine) |
| hold-the-planet | Hold The Planet | 3 | Generic | on `PlayCardResult` of a non-location, non-Effect, non-shield card and on any `MovedResult`, the player's occupied top locations are grouped by system (`getPartOfSystem()`, or the title for the system itself); 5 in one group | 4 Tatooine sites + X-wing to Tatooine (Light), system + 3 sites + Stormtrooper to the 4th site (Dark), 4 Tatooine + Chasm Walkway |

## Engine hooks (report only; each null-checks the listener, no game behaviour changed)

- `gemp-swccg-logic/.../logic/effects/choose/TakeOneCardIntoHandFromOffTableEffect.java`: notes the pile the card came
  from before moving it; afterwards `onCardFact(player, "took-into-hand-from-own-pile", card)` when it came from the
  player's own Used Pile or Force Pile and the action is from game text or an Interrupt. Why: `PutCardToHandFromOffTableResult`
  does not say which pile the card left, and the normal draw uses the same effect.
- `gemp-swccg-logic/.../logic/actions/PlayInterruptAction.java`: next to the existing `interrupt-played` fact,
  `onCardFact(player, "interrupt-played-from-lost-pile", card)` when the Interrupt is played from a Lost Pile.
- `gemp-swccg-logic/.../logic/effects/RecirculateEffect.java`: `onCardFact(sourceOwner, "recirculated-by-card", source)`
  when the re-circulating action has a source card. Why: `RecirculateResult` carries only the performing player, which
  is null for required triggers such as Descent Into The Dark's, so a card's re-circulation cannot be told from the
  end-of-turn one by the result alone.
- `gemp-swccg-cards/.../cards/set1/light/Card1_055.java` (Mantellian Savrip): `onCardFact(player, "savrip-forfeit", card)`
  after its forfeit-from-hand effect, if the card left the hand.

## Notes for Bill

- **Angle The Deflector Shield / Full Deflector Shields**: Defensive Shields can be ordinary cards in the deck and are
  played from hand (GEMP allows it in your control phase), so 6 or 10 shields need no Virtual cards (Bill, 18 Dec 2026;
  an earlier note here wrongly said they did). The rows count shields on table however they got there. Tests play the last
  shield from the Starting Effect and, for Angle The Deflector Shield, from hand.
- **Exactly As Planned / Three Utinnis** (ruled 18 Dec 2026): Bill: "completed" simply means resolved, i.e. the
  Utinni Effect is played and lands on its target. Old rows: "One of your Utinni Effects is completed." (3) and "You
  complete 3 Utinni Effects in one game." (5); GEMP recorded completion for only 9 cards, so most Utinni Effects (e.g.
  [Organa's Ceremonial Necklace](https://wiki.swccg.com/wiki/Organa's_Ceremonial_Necklace)) could never earn them. New
  rows: "You play an Utinni Effect." (1) and "You play 3 Utinni Effects in one game." (3), earned when the Utinni
  Effect is played to table, any of them. Kessel Run is unique, so Light's three need six turns in the test; Spice
  Mines Of Kessel is offered again only from Dark's next turn.
- **Here's Where The Fun Begins**: counts an Interrupt played from the player's Lost Pile while their This Place Can Be
  A Little Rough is on table (the fact does not say which card allowed the play).
- **Beware Of The Dark Side**: General Tagge (221_20, Virtual) is the Dark Side card used in the test; Descent Into The
  Dark is the only Decipher card. The card's owner earns it, whichever player re-circulates.

## Not built

None.
