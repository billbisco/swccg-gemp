# Batch b04: Jabba's court and the Audience Chamber, second half

Ticket swccg-guild/work#1681 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
section "Jabba's court and the Audience Chamber", achiever rows 21 to 41 in table order: **Monoc** to **Head Hunter**
(batch b03 built rows 1 to 20, Favor Of The Court to Poison Stinger). None of these 21 rows has an inverse row (each
says "none" or "covered by" an existing family row). Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b04.json` (group People). Detection:
`com.gempukku.swccgo.achievements.modules.Batch04Module`. Tests:
`src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b04/` (shared table: `B04Table`, a copy of
b03's table with Light's Jabba's Palace: Audience Chamber, plus battle steps). Every row is earned at most once per
player per game.

Board rows are checked only when a character of the right kind is deployed or finishes a move, and only for that
card's owner (same-site rows only at that card's site). "At the Audience Chamber" = at a site titled Jabba's Palace:
Audience Chamber (either side's). Battle rows read the battle that just ended (`BattleEndedResult`): the winner's and
loser's participating characters.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| monoc | Monoc | 3 | Dark Side | `PutCardInCardPileFromOffTableResult` to the Used Pile whose action source is the card itself and the card is an Abyssin (Myo is one): their own 'regenerate' text. Counted per player per game; earned at the 2nd. | 3: catalog; Myo and an Abyssin both forfeited and 'regenerated' in one battle; near miss: Myo regenerates, a Chevin is forfeited |
| truly-loyal | Truly Loyal | 3 | Dark Side | Battle won with Ephant Mon and a Jabba persona among the winner's characters. | 3: catalog; Ephant Mon + Jabba The Hutt win; near miss: Ephant Mon + Chevin win |
| tdoshok | T'doshok | 3 | Dark Side | Battle won with a Bossk persona or Trandoshan among the winner's characters and a Wookiee among the loser's. | 3: catalog; 2 Trandoshans beat a Wookiee; near miss: they beat a Rebel Trooper |
| guarded-by-his-cousin | Guarded By His Cousin | 3 | Light Side | Battle won with a winner's Saurin that has Sai'torr Kal Fas attached. | 3: catalog; Sai'torr Kal Fas deployed on a Saurin, which then wins; near miss: Saurin alone wins |
| counter-espionage | Counter-Espionage | 3 | Light Side | New card fact `yarkora-broke-cover` (Yarkora's 'break cover' action, after the cover is broken), the spy an opponent's. | 3: catalog; Yarkora destiny 1 = Garindan's ability; near miss: destiny 2 |
| avenge-the-invasion | Avenge The Invasion | 3 | Light Side | Battle won with an Elom among the winner's characters and an Imperial among the loser's. | 3: catalog; Elom beats a Stormtrooper; near miss: Elom and Rebel Troopers beat a Chevin |
| efficient-organizers | Efficient Organizers | 3 | Light Side | New card fact `reorder-force-pile` (Shasa Tiel's action, after the examine-and-reorder). | 3: catalog; Shasa Tiel reorders Dark's Force Pile in Dark's control phase; near miss: action available but not used |
| bo-shuda | His High Exaltedness (was Bo Shuda) | 5 | Dark Side | Board check: the player's Jabba persona at the Audience Chamber, and the player's aliens there (other than that Jabba) of 4 or more species other than Jabba's own (Hutt). | 4: catalog; 4th other species deployed to Jabba's court; near misses: 3 other species + Jabba; 3 other species + a second Hutt (Gardulla) |
| wretched-hive | Wretched Hive | 3 | Generic | Board check at the site an alien arrives at, if it is titled Tatooine: Cantina or Tatooine: Mos Eisley: the player's aliens there of 4 or more different species. | 9: catalog; Dark earns it (4th species to Dark's Cantina); Light earns it; an Advosze is the 4th species; a Makurth is the 4th species; Advosze and Makurth carry their species; near misses: a 2nd Rodian (3 species), Rodian + Advosze + Makurth + a 2nd Rodian (3 species), 4 species at the Marketplace |
| he-doesnt-like-you | He Doesn't Like You | 3 | Dark Side | Board check: Ponda Baba at the Audience Chamber, 2 or more other Aqualish of the player on table. | 3: catalog; 2nd Aqualish deployed; near miss: Ponda Baba at the Marketplace |
| i-have-the-death-sentence-on-twelve-systems | I Have The Death Sentence On Twelve Systems | 3 | Dark Side | Battle won with Ponda Baba and Dr. Evazan (by title, so the combo card counts) among the winner's characters. | 3: catalog; Ponda Baba + Dr. Evazan win; near miss: Ponda Baba + Aqualish win |
| oota-goota-solo | Oota Goota, Solo? | 3 | Dark Side | When a Rodian is deployed: 3 or more Rodian characters of the player on table. | 3: catalog; 3rd Rodian deployed; near miss: Chevin deployed |
| palace-guards | Palace Guards | 3 | Dark Side | Battle won by the defender at a Jabba's Palace site with 2 or more of the winner's Gamorreans, Niktos or Weequay taking part. | 3: catalog; Gamorrean Guard + Nikto defend the Audience Chamber; near miss: same two attack there |
| kajainsanikto | Kajain'sa'Nikto | 3 | Dark Side | When a Nikto is deployed: 3 or more Nikto characters of the player on table. | 3: catalog; 3rd Nikto deployed; near miss: Barada (Klatooinian) deployed |
| klaatu-barada-nikto | Klaatu Barada Nikto | 3 | Dark Side | Board check at the site Klaatu, Barada or a Nikto arrives at: the player's Klaatu, Barada and another Nikto (not Klaatu) there. | 3: catalog; Nikto deployed to Klaatu and Barada; near miss: Barada at another site |
| gamorrean-guards | Gamorrean Guards | 3 | Dark Side | Battle won with 2 or more of the winner's Gamorreans armed with a Gamorrean Ax taking part. | 3: catalog; 2 armed Gamorrean Guards win; near miss: 1 armed, 1 not |
| skiff-crew | Skiff Crew | 3 | Dark Side | Board check at the site a Weequay arrives at: 3 or more Weequay of the player there. | 3: catalog; 3rd Weequay deployed to the same site; near miss: 3rd at another site |
| an-offering-to-quay | An Offering To Quay | 3 | Dark Side | `LostCardFromTableResult`: the player's bantha lost by the action of the player's Weequay Hunter (its sacrifice). | 3: catalog; Weequay Hunter sacrifices the Bantha at the start of a battle; near miss: the Bantha forfeited in a battle |
| soon-you-will-learn-to-appreciate-me | Soon You Will Learn To Appreciate Me | 5 | Dark Side | On a capture, captive transfer or custody result, and when a Jabba persona deploys or moves: a Jabba at the Audience Chamber escorting an opponent's Leia persona. | 4: catalog; Hutt Smooch captures undercover Leia, seized by Jabba at the Audience Chamber; near misses: same at the Marketplace, a Stormtrooper escorts her at the Audience Chamber |
| marksman | Marksman | 3 | Dark Side | `LostCardFromTableResult`: an opponent's character lost by the action of the player's Weequay Marksman or IG-88 (their 'assassinate'). | 3: catalog; Weequay Marksman's Blaster Rifle hits a Rebel Trooper and he assassinates it; near miss: hit, not assassinated |
| head-hunter | Head Hunter | 5 | Dark Side | New card fact `head-hunter-victim` from Amanaman ('behead') and Dannik Jerriko ('eat the soup'), counted per card (card id) per game; earned at the 2nd victim of one card. | 3: catalog; Amanaman beheads in two battles; near miss: one victim each for Amanaman and Dannik Jerriko |

Total: 21 rows, 66 tests.

## Engine hooks (report only, each null-checks the achievement listener)

- `Card6_046` Yarkora: `yarkora-broke-cover` with the spy, after its 'break cover' destiny succeeded and the spy is no
  longer undercover. `CoverBrokenResult` names no source card.
- `Card6_039` Shasa Tiel: `reorder-force-pile` with Shasa Tiel, after her examine-and-reorder of the opponent's Force
  Pile. No result exists for a peek-and-reorder.
- `Card6_092` Amanaman and `Card2_084` Dannik Jerriko: `head-hunter-victim` with the card, in the callback after the
  victim is placed out of play. `PlacedCardOutOfPlayFromOffTableResult` names no source card, and the beheaded /
  soup-eaten flags are set only after that result is emitted.

## Not built

None.

## Notes for Bill

- **His High Exaltedness** (was Bo Shuda; ruled 18 Dec 2026): Bill asked for 4 other species, and a new name, since
  [Bo Shuda](https://wiki.swccg.com/wiki/Bo_Shuda) is a Light Side card and
  [Jabba's Twerps](https://wiki.swccg.com/wiki/Jabba's_Twerps) is also a card title. "His High Exaltedness" is
  C-3PO's title for Jabba in Return of the Jedi. Now: "You have Jabba at the Audience Chamber with your aliens of 4 or more other species there." Jabba's own species (Hutt) is not one of the 4,
  so another Hutt (Gardulla) there adds nothing.
- **His High Exaltedness, Wretched Hive**: species are read from the printed species line; a character with no species line
  (e.g. untagged aliens, see the proposal's data note) adds no species. Advosze and Makurth have carried their own species (`ADVOSZE`, `MAKURTH`) since 18 Dec 2026.
- **Head Hunter**: only the Decipher Amanaman and Dannik Jerriko (A New Hope) report victims. The Virtual Dannik
  Jerriko cards do not (not hooked in this batch).
- **Marksman**: the test uses Weequay Marksman; IG-88 is detected the same way (his own 'assassinate' action) but has
  no test of its own.
