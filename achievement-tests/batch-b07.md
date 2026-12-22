# Batch b07: professions

Ticket swccg-guild/work#1684 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
section "Professions". Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b07.json` (group People).
Detection: `com.gempukku.swccgo.achievements.modules.Batch07Module`. Tests:
`src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b07/` (shared table `B07Table`, freezing table
`ChamberHarness`). No row in this section has an inverse row (all are "your own board or deck theme"). Every row is
earned at most once per player per game. One report-only hook: Labria (Card1_184) for Shady Past (since 21 Dec 2026).

Board rows are checked only when one of the player's profession characters (bounty hunter, smuggler, gambler, thief,
spy, information broker, tax collector, mercenary, assassin, gas miner, Ugnaught or operative) is deployed or finishes a
move, and only for that card's owner. Rows whose side is Dark Side are given only to the Dark Side player.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| a-substantial-reward | A Substantial Reward | 3 | Dark Side | Board check: 3 or more of your active bounty hunter characters. | 3: catalog; Dengar joins Bossk and IG-88; near miss: Labria as the third |
| scoundrels | Scoundrels | 3 | Generic | Board check: 3 or more of your smugglers on table. | 5: catalog; Light (Han, Chewbacca, Corellian) and Dark (Wooof, Pote Snitkin, Ephant Mon); 3 smugglers split 1/2 over two sites; near miss: Han, Chewbacca + a Rebel Trooper |
| table-stakes | Table Stakes | 3 | Generic | Board check: 3 or more of your gamblers on table. | 4: catalog; Light (3 Devaronians) and Dark (Klaatu, Thul Fain, Vedain); near miss: 2 Devaronians + opponent's Klaatu + a Chadra-Fan |
| con-artists | Con Artists | 3 | Generic | Board check: 3 or more of your thieves on table. | 4: catalog; Light (3 Chadra-Fans) and Dark (Tonnika Sisters, Reegesk, 4-LOM); near miss: 2 Chadra-Fans + opponent's Reegesk + a Devaronian |
| double-agents | Double Agents | 3 | Generic | Board check: 3 or more of your spies on table. | 4: catalog; Light (3 Bothan Spies) and Dark (Garindan, Fozec, J'Quille); near miss: 2 Bothan Spies + opponent's Garindan + a Devaronian |
| intelligence-network | Intelligence Network | 3 | Generic | Board check: 3 or more of your information brokers on table. | 4: catalog; Light (Talon Karrde, Mirax, Leebo) and Dark (Labria, Lathe, Murttoc Yine); near miss: Labria, Lathe + Garindan |
| shady-past | Shady Past | 3 | Dark Side | Report-only hook in Labria (Card1_184): when her revealed card is not a vehicle or starship she reports `labria-reveal-kept` through `AchievementListener.onCardFact`; the module gives the row to Labria's owner. | 3: catalog; Labria reveals the Tonnika Sisters (put on the Force Pile); near miss: she reveals a Dewback (lost) |
| taxation | Taxation | 3 | Dark Side | Board check: 2 or more of your tax collectors on table. | 3: catalog; Gailid joins Feltipern Trevagg; near miss: Feltipern + Labria |
| hired-guns | Hired Guns | 3 | Generic | Board check: 2 or more of your mercenaries (keyword MERCENARY) on table. | 5: catalog; 2nd Abyssin (Dark); Doallyn joining Rakes Jevorik (Light); near misses: 1 Abyssin + Wooof (Dark); Rakes Jevorik + Rebel Guard (Light) |
| contract-killers | Contract Killers | 3 | Dark Side | Board check: 3 or more of your assassins on table. | 3: catalog; Dengar joins Dannik Jerriko and Kithaba; near miss: Bossk as the third |
| tibanna-gas | Tibanna Gas | 3 | Generic | Board check: 3 or more of your gas miners at Cloud City locations. | 4: catalog; Light (3 Tibanna Gas Miners at Chasm Walkway) and Dark (3 at Upper Walkway); near miss: third miner deployed to Tatooine: Cantina |
| prepare-the-chamber | Prepare The Chamber | 3 | Dark Side | `FrozenResult`: the freezing (performing) player has 2 or more of their Ugnaught characters at a Cloud City: Carbonite Chamber site. | 3: catalog; Carbon-Freezing freezes Han with 2 Ugnaughts at the chamber; near miss: Han frozen with 1 Ugnaught there, the other at the Marketplace |
| cheap-manual-labor | Cheap Manual Labor | 3 | Dark Side | Board check: 3 or more of your Ugnaught characters on table. | 3: catalog; 3rd Ugnaught; near miss: 2 Ugnaughts + Light's Grugnak, Labria deployed |
| agents-in-the-field | Agents In The Field | 3 | Generic | Board check: 3 or more of your operatives, each at a site whose system is its title minus " Operative". | 4: catalog; Light and Dark Kashyyyk Operatives at three Kashyyyk sites; near miss: third is a Kiffex Operative at a Kashyyyk site |

## Pool check ("N on table" against uniqueness)

Every count can be reached in the GEMP pool by the side(s) the row names:

- Bounty hunters (Dark): Bossk, IG-88, Dengar, 4-LOM, Zuckuss, Boba Fett and more, all unique but different personas.
- Smugglers at one site: Light has the restricted-3 Corellian plus many unique smugglers; Dark has Wooof, Pote Snitkin, Ephant Mon and the unrestricted Mercenary Pilot / Outer Rim Scout.
- Gamblers: Light has the unrestricted Devaronian; Dark has Klaatu, Thul Fain, Vedain, Watto, Gardulla (unique).
- Thieves: Light has the unrestricted Chadra-Fan; Dark has Tonnika Sisters, Reegesk, 4-LOM, Coilen (unique).
- Spies: Light has the unrestricted Bothan Spy; Dark has the unrestricted Probe Droid plus Garindan, Fozec, J'Quille.
- Information brokers: Light has exactly three Decipher personas (Talon Karrde, Mirax, Leebo) plus virtual ones; Dark has Labria, Lathe, Murttoc Yine, Grotto Werribee and more.
- Tax collectors (Dark): Feltipern Trevagg, Gailid, Orn Free Taa: 3 unique, so 2 is reachable.
- Mercenaries (Dark): the unrestricted Abyssin, Chevin, Swoop Mercenary.
- Assassins (Dark): Dannik Jerriko, Dengar, Kithaba (unique), Rodian and Weequay Marksman (restricted 3).
- Gas miners: Tibanna Gas Miner is unrestricted on both sides.
- Ugnaughts (Dark): the unrestricted Ugnaught. Light has only Grugnak and Yoxgit (one persona in two versions), so Light can never have 3.
- Operatives: unrestricted on both sides, but the operative rule (GEMP `OperativesRule`) loses one of two same-title operatives at one location on their matching planet, so the three must stand at different sites (or be different operatives).

## Notes for Bill

- **Hired Guns** (ruled 18 Dec 2026): Bill doesn't want Virtual cards required, so the row is now "You have 2 or more
  mercenaries on table." and Generic. Light earns it with the Decipher-era
  [Sergeant Doallyn](https://wiki.swccg.com/wiki/Sergeant_Doallyn) and
  [Rakes Jevorik](https://wiki.swccg.com/wiki/Rakes_Jevorik_%28Reflections_Gold%29); Dark with e.g. 2
  [Abyssin](https://wiki.swccg.com/wiki/Abyssin).
- **Prepare The Chamber** counts the freezing player's Ugnaughts at any Cloud City: Carbonite Chamber site (there is
  one per game in practice). The frozen character may belong to either player, as the wording says.

## Not built

None: all 14 rows are built.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: **Scoundrels** counts smugglers anywhere on table: "You have 3 or more smugglers on table."
  (was "at the same site").
- Changed by Bill 21 Dec: **Shady Past** is now just Labria's text succeeding: "Your Labria reveals the top card of your
  Reserve Deck and it is not a vehicle or starship." (was Labria at a Tatooine site with 3 other thieves, gamblers or
  information brokers there). Only the Premiere Labria has the vehicle-or-starship clause; the Virtual Labrias
  (Card1102_040, Card1210_016) reveal and place any card and do not report the fact.
