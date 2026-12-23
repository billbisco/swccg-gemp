# Batch b25: pass 3 species, Mon Calamari to Talz

swccg-guild/work#1714 (part of #1707). Source: [proposals/pass3-species.md](proposals/pass3-species.md), sections
Mon Calamari, Twi'lek, Gran, Klatooinian, H'nemthe, Toydarian (Watto), Quarren, Pacithhip, Dresselian, Defel and
Morseerian, Talz, with Bill's 19 Dec review applied (Ryll Spice removed; Embezzlement, Muftak And Kabe changed; Jabba's
Majordomo and Resistance Fighters added). 21 achiever rows; every row's Inverse column is "none", so no inverse rows.
Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b25.json` (group People). Detection:
`com.gempukku.swccgo.achievements.modules.Batch25Module`. Tests: `achievements/b25/` (77 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

Board (count) rows are checked only when one of the player's characters is deployed (`PlayCardResult`), for that
card's owner, and only until all of them are given.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| mon-calamari-refugees | Mon Calamari Refugees | 3 | Light Side | deploy: 3+ of your active characters pass `Filters.Mon_Calamari_character` | Loci Rosen as the 3rd; 2 Mon Calamari + Rebel Trooper |
| weve-got-to-give-them-more-time | We've Got To Give Them More Time | 3 | Light Side | `BattleEndedResult` at a system: a winner's participating `Filters.Star_Cruiser` piloted by First Officer Thaneespi with another Mon Calamari pilot aboard (Thaneespi's own condition) | Thaneespi + Ackbar on a Mon Calamari Star Cruiser win at Kiffex; Thaneespi + Han Solo |
| desperate-to-escape | Desperate To Escape | 3 | Light Side | card fact `oola-dance` (new hook) | Oola sends Greedo to the Used Pile; reveals only a Rodian |
| die-wanna-wanga | Die Wanna Wanga | 3 | Dark Side | card fact `bib-reactivate` (new hook; the action exists only while Bib is with Jabba) | Bib with Jabba recycles the Force Pile; Bib away from Jabba has no action |
| jabbas-majordomo | Jabba's Majordomo | 3 | Dark Side | Redefined by Bill 23 Dec 2026: your alien deploys for free or for 0 Force to the location where your Jabba is. Engine report-only facts: "deploy-for-free" / "deploy-cost-start" (PlayCharacterAction, PlayCardToLocationAction) and "deploy-cost-zero" (PayDeployCostEffect); tracked by permanent card id (a card from the Reserve Deck gets a new card id). | 5: catalog; Rodian for 0 Force with Jabba (SE) and Scum And Villainy at the Audience Chamber; Rodian for free by Emergency Deployment to Jabba's site; near misses: Jabba alone (costs 1); 0-cost reductions away from Jabba |
| kinyen | Kinyen | 3 | Generic | deploy: 3+ of your characters of species Gran | Ree-Yees as 3rd (Dark); Bothawui Operative as 3rd (Light); 2 + Rodian; 2 + an opponent's Gran |
| fond-of-making-things-explode | Fond Of Making Things Explode | 3 | Dark Side | card fact `ree-yees` (new hook) | 3 + 3 = 6; a destiny of 2 (no action) |
| klatooine | Klatooine | 3 | Generic | deploy: 3+ of your characters of species Klatooinian | Umpass-stay as 3rd (Dark); 3rd Klatooinian Revolutionary (Light); 2 + Rodian; 2 + an opponent's Klatooinian |
| bodyguard | Bodyguard | 1 | Dark Side | deploy (`PlayCardResult`) or completed move (`MovedResult`) of the player's Chokk or alien leader (`Filters.alien_leader`): the other is the player's, at the same site | Chokk deploys to Ephant Mon; Ephant Mon moves to Chokk; Chokk with a Rodian; Chokk and Ephant Mon at different sites |
| nightlilly | Nightlilly | 3 | Dark Side | card fact `miiyoom` (new hook) | M'iiyoom makes Luke lost; reveals only a Rebel Trooper |
| starfaring-explorers | Starfaring Explorers | 3 | Generic | deploy: 3+ of your characters of species H'nemthe | Nal Hutta Operative as 3rd (Dark); Anoat Operative as 3rd (Light); 2 + Rodian; 2 + an opponent's H'nemthe |
| loaded-cube | Loaded Cube | 3 | Dark Side | card fact `chance-cube-even` (new hook, both Watto's Chance Cube cards) | even cube, then Dark draws 2 battle destiny; odd cube |
| squid-heads | Squid Heads | 3 | Dark Side | deploy: 3+ of your characters of species Quarren | 2nd Quarren as 3rd; 2 + Rodian; 2 + Light's Tessek |
| embezzlement | Embezzlement | 3 | Light Side | `ForceDrainCompletedResult`: drainer has an active Tessek at an Audience Chamber and a non-unique alien at the drained location (the same test as Tessek's +1 modifier) | Talz at the Marketplace, drain 1 + 1 = 2; Tessek not at the Audience Chamber; only a unique alien there |
| a-warrior-after-all | A Warrior After All | 3 | Dark Side | card fact `bok-askol-warrior` (new hook, the 5+ branch) | destiny 5, power 1 + 4; destiny 4 |
| combat-the-subjugation | Combat The Subjugation | 3 | Light Side | `LostForceResult` whose source is Orrimaarko, not battle damage or a drain, opponent's 2nd Force (his only Force-loss text is the won-against-an-Imperial trigger) | win against a Stormtrooper (Dark loses 2 + 3 damage); win against a Rodian |
| strike-logistics | Strike Logistics | 3 | Light Side | card fact `panno-activate|N` (new hook), N >= 4 | two other Endor sites occupied by scouts, 4 activated; one, 2 activated |
| resistance-fighters | Resistance Fighters | 3 | Light Side | deploy: 3+ of your characters of species Dresselian (`Species.DRESSELIAN`) | 3rd Commando; 2 Commandos + Orrimaarko; Orrimaarko + Commando + Major Panno; 2 Dresselians + Rebel Trooper |
| mos-eisley-alien-community | Mos Eisley Alien Community | 1 | Generic | `PutCardToHandFromOffTableResult` whose action source is Arleil Schous or Chall Bekan, a non-unique alien of the same owner | Arleil takes a Talz (Light); Chall Bekan takes a Rodian (Dark); Arleil's trigger not used |
| friend-and-protector | Friend And Protector | 3 | Light Side | card fact `talz-protect` (new hook; the card is the restored character) | Talz forfeits in place of the 'hit' Kabe; Kabe forfeited instead |
| muftak-and-kabe | Muftak And Kabe | 1 | Light Side | deploy: you have a character of species Talz and one of species Chadra-Fan | Kabe with a Talz; Chadra-Fan with Caldera Righim; 2 Talz, no Chadra-Fan |

## Engine hooks (report only)

Each is a `PassthruEffect` appended after the card's own effect that calls
`game.getAchievementListener().onCardFact(...)` when a listener is attached; no game behaviour changes.

| Card class | Fact | Why |
|---|---|---|
| `set6/light/Card6_029` (Oola) | `oola-dance` | after `PutCardsFromHandOnUsedPileEffect`, only when the revealed hand had a matching card; nothing reports what Oola placed |
| `set1/dark/Card1_187` (M'iiyoom Onith) | `miiyoom` | after `LoseCardsFromHandEffect`, only when the revealed hand had a matching card |
| `set13/dark/Card13_055` (Bib Fortuna, Reflections III) | `bib-reactivate` | after `ActivateForceEffect`; activation results carry no source |
| `set6/dark/Card6_121` (Ree-Yees) | `ree-yees` | after `ModifyDestinyEffect` (same pattern as the catalog's Vul Tazaene row) |
| `set11/dark/Card11_090`, `set15/dark/Card15_302` (Watto's Chance Cube, and its combo card) | `chance-cube-even` | after `AddBattleDestinyEffect(2)` on the even branch |
| `set14/dark/Card14_075` (Bok Askol) | `bok-askol-warrior` | after `ModifyPowerUntilEndOfTurnEffect(+4)` on the 5+ branch |
| `set9/light/Card9_027` (Major Panno) | `panno-activate|N` | after `ActivateForceEffect`, N = the amount chosen |
| `set1/light/Card1_031` (Talz) | `talz-protect` | after `RestoreCardToNormalEffect`; `RestoredToNormalResult` has no getters for the card or its source |

## Notes for Bill

- **Strike Logistics, GEMP vs the card**: Major Panno's text counts "each related exterior battleground site you
  occupy with a scout". GEMP (`Card9_027`, `Filters.relatedSite(self)`) does not count the site Panno himself is at, so
  4 additional Force needs scouts at **two other** related exterior battleground sites (the test uses Endor: Great
  Forest and Endor: Hidden Forest Trail with Panno at Endor: Dense Forest). The row follows GEMP; if Panno's own site
  should count, that is a card fix, not an achievement change.
- **Combat The Subjugation**: GEMP fires Orrimaarko's 2 Force loss as the battle is won, before the battle damage is
  paid; the row is earned when that loss reaches 2 cards.
- **Jabba's Majordomo**: also counts a deploy aboard a vehicle or starship at that site (the location the card is
  at), and Prince Xizor or any other alien leader as the partner, as the proposal says.

## Not built

None: every row in the eleven sections is built.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: Bodyguard reads "You have your Chokk and your alien leader at the same site." (no battle), 3 points became 1.
- Changed by Bill 21 Dec: Resistance Fighters reads "You have 3 or more Dresselians on table.": any Dresselian (Major Panno and Orrimaarko count with Dresselian Commandos).
