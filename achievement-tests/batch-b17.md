# Batch b17: Force retrieval, Force generation, mains decks, Interrupt-heavy play

swccg-guild/work#1694 (part of #1673). Source: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md)
sections 1, 3, 5 and 6. Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b17.json`.
Detection: `com.gempukku.swccgo.achievements.modules.Batch17Module`. Tests: `achievements/b17/` (88 tests, all
real-card games; `achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| luminous-beings-are-we | Luminous Beings Are We | 3 | Generic | `RetrieveForceResult` (one per card retrieved), game total per player reaches 5 | All Wings Report In 5 (Light), Short Range Fighters 5 (Dark), 4 (near miss), 4 + 4 over two turns |
| the-force-will-be-with-you-always | The Force Will Be With You, Always | 5 | Generic | same counter, 10 | All Wings + Wind Chimes 5 + 5 (Light), Short Range Fighters + Abyssin Ornament (Dark), 5 + 4, 5 + 5 over two turns |
| strong-am-i-with-the-force | Strong Am I With The Force | 5 | Generic | per-turn counter (key: whose turn + that player's turn number), 5 | 5 in a turn (both sides), 4, 4 + 4 over two turns |
| sacrifice | Sacrifice | 3 | Generic | `PlacedCardOutOfPlayFromTableResult` / `...FromOffTableResult` for a character: distinct characters per owner reach 3. Counted from the results, not from the out-of-play pile (the pile also holds cards set aside before the game) | 3 Noble Sacrifices (Light), 3 Stormtrooper Garrisons "Sacrifice" at end of turn (Dark), 2 and 2 + 1 maintained (near misses) |
| too-many-of-them | Too Many Of Them | 3 | Generic | `RetrieveForceResult` whose source title starts with Abyssin Ornament, Nar Shaddaa Wind Chimes, Short Range Fighters or All Wings Report In (combo cards included) and whose running count reaches 4 | 4 X-wings (Light), Abyssin Ornament 4 (Dark), 3, 2 + 2 from two cards |
| its-going-to-cost-you-something-extra | It's Going To Cost You Something Extra | 3 | Generic | new fact `retrieval-paid` when the player answers Yes to "use X Force to proceed"; awarded on that player's next `RetrieveForceResult`; cleared by their next `AboutToRetrieveForceResult` | pays Secret Plans (Light), pays Aim High (Dark), refuses, no Secret Plans |
| your-sad-devotion | Your Sad Devotion | 3 | Generic | new fact `retrieval-canceled\|<retriever>` in `CancelForceRetrievalEffect`; new fact `sense-alter-canceled` (canceled card) for Sense/Alter on an Interrupt or Utinni Effect whose game text says "retrieve"; `CancelCardOnTableResult` from Alter on such a Utinni Effect. Sense and Alter include combo cards carrying them as a half (Sense & Uncertain Is The Future, Alter & Collateral Damage (V), ...). | Secret Plans cancels (Dark), Aim High cancels (Light), Sense cancels On The Edge (Dark), Sense & Uncertain Is The Future cancels On The Edge (Dark), Alter & Collateral Damage (V) cancels Kessel Run (Dark), paid retrieval (near miss) |
| the-stolen-data-tapes | The Stolen Data Tapes | 1 | Generic | inverse of the above, same moment | Light's and Dark's canceled retrievals, the two combo-card cancels above, paid retrieval |
| imbalance | Imbalance | 3 | Dark Side | `LostForceResult` whose source card title starts with "Imbalance" (Imbalance, Imbalance & Shocking Revelation, Imbalance & Kintan Strider), victim is not the card's owner | Imbalance after All Wings Report In; Fear instead (near miss) |
| feel-the-force | Feel The Force | 3 | Generic | `ActivatedForceResult` per card, per-turn count 12 | 12 (both sides), 11, 6 + 6 in one turn, 11 + 11 over two turns |
| its-energy-surrounds-us | Its Energy Surrounds Us | 5 | Generic | same count, 16 | 16 (both sides), 15, 8 + 8 |
| credits-will-do-fine | Saving Up | 3 | Generic | Force Pile size checked on each `ActivatedForceResult`, 20 | 8 + 12 (Light), 8 + 12 (Dark), 7 + 12 |
| fresh-supplies | Fresh Supplies | 3 | Light Side | `PutCardToHandFromOffTableResult` whose action source is Hydroponics Station (1_37), the card its owner's; earned at the 2nd in one turn (the 2nd draw needs a Vaporator, per the card) | 2 draws with Vaporator, earned the moment the 2nd card goes into hand, 1 without, 1 + 1 over two turns |
| tibanna-gas-mining | Tibanna Gas Mining | 3 | Dark Side | on `PlayCardResult` of a card titled Floating Refinery (`Filters.Floating_Refinery`): one look over the cards in play for the owner's Floating Refineries, 2+ (Bill, 18 Dec 2026: 2, not 3; see below) | second Floating Refinery deployed onto Bespin: Cloud City earns (Dark only); one does not; Tibanna Floating Refinery (Virtual) + Floating Refinery does not |
| the-heroes-of-yavin | The Heroes Of Yavin | 5 | Light Side | on `PlayCardResult` of a character of the group, one look over the cards in play for all six personas owned by the player | R2-D2 deployed last; Wedge instead of Han; Wedge deployed |
| the-emperors-council | The Emperor's Council | 3 | Dark Side | same, Emperor (`Filters.Emperor`) / Janus Greejatus / Sim Aloo (no Vader) | Sim Aloo deployed last; Janus deployed last; Vader instead of Janus |
| death-star-council | Death Star Council | 3 | Dark Side | same, Vader / Tarkin / Motti / General Tagge | Tagge deployed last; Jerjerrod instead of Motti |
| im-getting-good-at-this | I'm Getting Good At This | 3 | Generic | existing `interrupt-played` fact; per-turn set of titles reaches 5 | 5 titles (Dark: Scanning Crew, Ommni Box, Defensive Fire, Fear, Imperial Supply; Light: Bith Shuffle, Blue Milk, Tunnel Vision, All Wings, Wind Chimes), 4 titles + a repeat, 3 + 2 over two turns |
| these-arent-the-droids-youre-looking-for | These Aren't The Droids You're Looking For | 3 | Generic | same fact, per-game count 20 | 10 + 10 Ommni Box over two turns (Dark), 20 Bith Shuffle (Light), 19 |
| express-delivery | Express Delivery | 3 | Generic | `RelocatedBetweenLocationsResult` whose action source title starts with Elis Helrot, Nabrun Leids, Lana Dobreed or Odin Nesloor and that moved 3 or more of the player's characters | Elis Helrot 3 (Dark), Nabrun Leids 3 (Light), 2 of 3 |

## Engine hooks (report only; each null-checks the listener)

- `gemp-swccg-cards/.../cards/effects/CancelForceRetrievalEffect.java`: `onCardFact(canceler, "retrieval-canceled|<retriever>", source)`
  after a retrieval is canceled (Secret Plans, Aim High, Come Here You Big Coward, Simple Tricks And Nonsense and the combos all use it).
- `gemp-swccg-logic/.../logic/effects/CancelCardBeingPlayedEffect.java`: next to the existing `sense-alter:` fact,
  `onCardFact(actor, "sense-alter-canceled", cardToCancel)`, so the canceled card is known.
- Secret Plans and Aim High, every version that asks "use X Force to proceed with Force retrieval" (7_240, 13_86,
  12_135, 1100_16, 8_34, 13_4, 12_44, 1100_2): `onCardFact(opponent, "retrieval-paid", self)` in the Yes branch.
- (Removed 21 Dec 2026) Hydroponics Station (1_37) no longer reports a `hydroponics-draw` fact: that callback ran only
  after the draw's responses, so Fresh Supplies now reads the `PutCardToHandFromOffTableResult` GEMP already emits.

## Not built

None. **Tibanna Gas Mining** was held back because the proposal said "You have 3 Floating Refineries on table at
once." and [Floating Refinery](https://wiki.swccg.com/wiki/Floating_Refinery) (Special Edition, GEMP `Card7_216`) is
restricted •• (at most 2 on table). Bill ruled on 18 Dec 2026 (swccg-guild/work#1702): "Let's change it to 2." Built
as "You have 2 Floating Refineries on table at once." Only cards titled Floating Refinery count; the Virtual
[Tibanna Floating Refinery](https://wiki.swccg.com/wiki/Tibanna_Floating_Refinery) does not.

## Notes for Bill

- **Your Sad Devotion / The Stolen Data Tapes**, Sense/Alter half: GEMP cannot see which option of a multi-option
  Interrupt was chosen before it is canceled, so a Sense or Alter counts when the canceled Interrupt or Utinni Effect has
  "retrieve" anywhere in its game text (On The Edge, Noble Sacrifice, All Wings Report In's Take-into-hand option too).
- **Imbalance**: GEMP offers Imbalance after each card retrieved ("Just retrieved 1 Force"), so X is usually 1; the
  row counts any amount, as written.
- **The Emperor's Council**: "the Emperor" is any card with the Emperor persona and "Emperor" in its title (GEMP's
  `Filters.Emperor`); Darth Sidious and Senator Palpatine do not count.
- **Too Many Of Them**: the detail shows 4 (the moment the fourth card came back), even when the card goes on to 5.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: Fresh Supplies reads "Your Hydroponics Station with a Vaporator lets you draw 2 Force into hand in one activate phase." It is earned the moment the second card goes into hand (the result GEMP emits as the card is put into hand), not after the draw's responses; the card hook was removed.
- Changed by Bill 21 Dec: The Emperor's Council reads "You have the Emperor, Janus Greejatus and Sim Aloo on table at once." (Vader dropped), 5 points became 3. The Imperial Ruling Council (b28) is retired in its favour.
