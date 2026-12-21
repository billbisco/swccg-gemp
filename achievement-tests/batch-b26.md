# Batch b26: pass 3 species rows, part 2

swccg-guild/work#1715 (part of #1707). Source: [proposals/pass3-species.md](proposals/pass3-species.md), sections Dug
(Sebulba), Anx, Arcona, Nimbanel, Baragwin and Ugnaught, Amanin, Sullustan, Yarkora (added 19 Dec), Extras for groups
already at 2 (destiny tricks and the dark Yuzzum) and One-card species (the 4-row section). 19 achiever rows; every row's
Inverse column is "none", so there are no inverse rows. Names, descriptions, points and sides are the table rows as
written after Bill's 19 Dec review (Bad Tempered at 1 point, no battle win; Salt-Free and T'bac Farmers added).

Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b26.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch26Module`. Tests: `achievements/b26/` (70 tests, all real-card games;
shared table `B26Table`; `achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| bad-tempered | Bad Tempered | 1 | Dark Side | new fact `sebulba-power` (hook below) naming an opponent's character | Sebulba makes a Rebel Trooper power 0 in battle (Dark); battle without using his text |
| a-bet-against-watto | A Bet Against Watto | 3 | Light Side | `RetrieveForceResult` whose source is Graxol Kelvyyn (he retrieves only when Anakin's Podracer leads), amount > 0 | Light leads 9 to 0 at the end of Dark's turn (Light); Dark leads 7 to 0, Graxol makes Light lose 1 Force |
| known-for-his-patience | Known For His Patience | 3 | Light Side | `BattleEndedResult` won at a `Filters.battleground_system`, while the winner's Horox Ryyder meets `InSenateMajorityCondition` | B-wing wins at Kashyyyk, Horox alone at the Galactic Senate (Light); Horox away from the Senate; a win at a site |
| salt-consumption | Salt Consumption | 3 | Dark Side | `StackedCardResult` onto Hem Dazon (cards from hand), and at the end of each deploy phase for every Hem Dazon seen (cards from the Force Pile report no result): 3+ stacked cards | 3 from hand over 3 deploy phases (Dark); 3rd from the Force Pile, earned as the phase ends; 2 cards |
| salt-free | Salt-Free | 3 | Light Side | `PlayCardResult` of a deployed Arcona: 3+ of the owner's characters of species Arcona on table | 3rd Arcona deployed (Light); 2 Arcona + Rebel Trooper; 2 Arcona counting Dark's Hem Dazon |
| fortune-teller | Fortune Teller | 3 | Light Side | new fact `tawss-khaa-correct` (hook below) | predicts Light, Light wins (Light); predicts Dark, Light wins and loses 1 Force |
| the-next-write-off | The Next Write-Off | 3 | Dark Side | `LostForceResult` from a Force drain, any amount, lost from the Reserve Deck by the drainer's opponent, drain location `Filters.sameOrAdjacentSite(Mosep)` of the drainer's Mosep | drain 2 at Mosep's site (Dark); drain 2 next to Mosep; drain 1 at Mosep's site; drain far from Mosep |
| good-at-finding-missing-items | Good At Finding Missing Items | 1 | Generic | Ugnaught / Yoxgit: `PutCardToHandFromOffTableResult` whose action source is Ugnaught or Yoxgit and card a weapon or device; Baragwin: `RetrieveForceResult` from a Baragwin whose retrieved card is a weapon or device, and new fact `baragwin-exchange` (hook below) | Yoxgit takes a blaster (Light); Ugnaught takes a Utility Belt (Dark); Baragwin retrieves a blaster; Baragwin exchange; Baragwin retrieves a Skiff (no) |
| primitive-hunters | Primitive Hunters | 3 | Dark Side | `RetrieveForceResult` whose source is Amanin (his only retrieval: alone, a non-selective creature he made lost), amount > 0 | Amanin alone defeats a Worrt and retrieves 2 (Dark); declines the retrieval; not alone |
| yeah-i-said-closer | Yeah, I Said Closer! | 3 | Light Side | `BattleEndedResult`: the winner's participants include Nien Nunb (persona) and General Calrissian | both win at the Marketplace (Light); Nien with a Rebel Trooper; both lose to Vader |
| blue-five | Blue Five | 3 | Light Side | `HitResult` on a starship whose firing starship (or the weapon's carrier) is a B-wing with Ten Numb among its pilots | Blue Squadron 5 with Ten Numb hits a TIE (0 + 2 + 2) (Light); same shot with a Rebel Pilot misses; Rebel Pilot hits with a 2 |
| tbac-farmers | T'bac Farmers | 3 | Light Side | `PlayCardResult` of a deployed Yarkora: 3+ of the owner's Yarkora on table (Saelt-Marae counts) | Saelt-Marae as the 3rd (Light); 2 Yarkora + Rebel Trooper; 3 more deployed one by one, earned once on the 3rd |
| true-motivations | True Motivations | 3 | Light Side | new fact `saelt-marae-peek` (hook below) | peeks at Dark's Reserve Deck with a Rodian present (Light); against a Stormtrooper the action is not offered |
| a-sharp-legal-mind | A Sharp Legal Mind | 3 | Dark Side | new fact `rune-haako-reset` (hook below) naming the opponent's destiny card | chooses 2, Light draws 2, reset to 0 (Dark); chooses 3 against a 2 |
| hunt-in-packs | Hunt In Packs | 3 | Dark Side | any `CaptureCharacterResult` of an opponent's character (capturer: the performing player, else the victim's opponent), at the battle site (or the victim's site) where the capturer's Yuzzum is | We Have A Prisoner with the Yuzzum there; Hunting Party with the Yuzzum's search party; Yuzzum at another site |
| ah-hahahahaha | Ah-hahahahaha! | 1 | Dark Side | new fact `salacious-crumb-lost` (hook below) | Light's odd battle destiny is lost (Dark); even destiny (Light uses 1 Force) |
| outdrawn | Outdrawn | 3 | Light Side | new fact `kalfalnl-reset` (hook below) | Light 5 against Dark 2 + 1, Dark's total 0 (Light); 3 against 3 + 1, no reset |
| lucky-guess | Lucky Guess | 3 | Light Side | new fact `leesub-correct` (hook below) naming the opponent's card | guesses Imperial, the Stormtrooper is lost (Light); guesses Rebel |
| duros-navigator | Duros Navigator | 3 | Light Side | `BattleEndedResult`: a winning starship or vehicle has a pilot of the winner with Ellorrs Madak attached, and the winner's Leslomy Tacema is at the Audience Chamber | X-wing at 8 with the Rebel Pilot + Ellorrs Madak, Leslomy at the Audience Chamber (Light); Leslomy elsewhere (6); no Ellorrs Madak |

## Engine hooks (report only, no game behaviour changed)

Each is an extra `PassthruEffect` appended after the effect it reports, calling
`game.getAchievementListener().onCardFact(...)` when a listener is attached (same pattern as Zutton's `zutton` fact).

- `gemp-swccg-cards/.../set11/dark/Card11_062.java` and `Card11_063.java` (Sebulba, Tatooine, both images):
  `sebulba-power` with the target, after `ModifyPowerUntilEndOfTurnEffect(-3)`. The power change emits
  `ResetOrModifyCardAttributeResult` with no source card.
- `gemp-swccg-cards/.../set7/light/Card7_044.java` (Tawss Khaa): `tawss-khaa-correct` on the correct-prediction branch
  (counts even when his Force retrieval is not allowed).
- `gemp-swccg-cards/.../set6/light/Card6_037.java` (Saelt-Marae): `saelt-marae-peek` after
  `PeekAtTopCardOfReserveDeckEffect` (the generic `peeked` fact names no source).
- `gemp-swccg-cards/.../set12/dark/Card12_117.java` (Rune Haako, Coruscant): `rune-haako-reset` with the drawn card,
  after `ResetDestinyEffect(0)`.
- `gemp-swccg-cards/.../set6/dark/Card6_122.java` (Salacious Crumb, Jabba's Palace): `salacious-crumb-lost` after
  `LoseDestinyCardEffect`.
- `gemp-swccg-cards/.../set1/light/Card1_015.java` (Kal'Falnl C'ndros): `kalfalnl-reset` after
  `ResetTotalBattleDestinyFromDrawsEffect`.
- `gemp-swccg-cards/.../set1/light/Card1_016.java` (Leesub Sirln, Premiere): `leesub-correct` with the revealed card,
  after `LoseCardFromHandEffect` on a correct guess.
- `gemp-swccg-cards/.../set6/light/Card6_006.java` (Baragwin, Jabba's Palace): its exchange (control phase) puts no
  card in any result, so a `PassthruEffect` before the exchange notes the weapons and devices in the Lost Pile (only
  when a listener is attached) and one after it reports `baragwin-exchange` for the one now in hand.

The Virtual reprints with their own classes (Sebulba 1115_61 / 1250_10 / 211_*, Leesub Sirln 200_17 / 601_226, Salacious
Crumb 1282_5 / 226_11, Tawss Khaa 1107_10 / 1230_82, Rune Haako, Legal Counsel 14_86 / 14_87, Baragwin 1261_62 / 2261_*)
have no hook; the rows count only the Decipher cards' own text, as the proposals name them.

## Notes for Bill

- **Good At Finding Missing Items**: the proposal's card list also names [Hermi Odle](https://wiki.swccg.com/wiki/Hermi_Odle)
  (a Baragwin), but his text deploys a blaster from the Reserve Deck, not from the Lost Pile, so he cannot earn it. The
  row counts Baragwin's two texts (retrieving a weapon or device on top of the Lost Pile, and the control-phase
  exchange), Ugnaught's and Yoxgit's. Baragwin's retrieval of a transport vehicle does not count (the row says weapon
  or device).
- **Ah-hahahahaha!**: in GEMP the odd destiny card goes to the Lost Pile but its number still counts toward the total;
  the row is about the card being made lost, so this does not change it.
- **Hunt In Packs**: in a first try of the near-miss game a Rodian (no warrior icon) battled, and the "captured" Rebel
  Trooper went to Light's Used Pile instead of becoming a captive (no escort; not investigated further). The near-miss
  game uses Dengar (a warrior) instead.

## Not built

None: all 19 rows are built.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: The Next Write-Off reads "You Force drain at your Mosep's site or an adjacent site and an opponent loses Force from their Reserve Deck." (Mosep's own effect, any amount).
- Changed by Bill 21 Dec: Hunt In Packs reads "You capture an opponent's character at a site where your Yuzzum is." (any capture, not only We Have A Prisoner).
