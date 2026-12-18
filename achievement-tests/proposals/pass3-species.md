# Pass 3: species coverage audit and proposals

Coverage audit of every species that has Decipher-era character cards (sets 1-15 and 101-112), for Bill's 18 Dec question: does every group have at least 2 achievements that a deck built around it can earn with its own cards? Written to [DESIGN.md](../DESIGN.md) and the pass 3 brief. Research only: nothing built.

**Method.** Species came from GEMP's card data (`species` in `card_blueprint_database.json`, the same value `setSpecies` writes in each card class). 756 Decipher characters; 51 species have 2 or more Decipher cards, 32 have exactly 1. The 96 Decipher aliens with no species set were read by lore: almost all are human (Lando, Boba Fett, Talon Karrde, Cloud City troopers); only **Advosze** and **Makurth** print a species name GEMP lacks, both single cards. Every existing row in the catalog (catalog.json and catalog-b01..b24.json, retired rows skipped, 724 rows) was checked against each group's titles and species, and the module code was read where a row's wording did not settle what it keys on. Every mechanic proposed below was confirmed in the card's Java class (named in the last column).

## Headline findings

1. **Snivvians: yes, they already have 4.** Bill's Zutton idea was built as **Tortured Artist** ("You win a battle in which your Zutton reduces an opponent's total battle destiny", 3 points, Light, [Zutton](https://wiki.swccg.com/wiki/Zutton)); it is live in the catalog (catalog-b05.json; `zutton` card fact in Batch05Module). Snivvians also have **Snaggletooth** (3 on table), **Paid Very Well By Jabba** (Geezum at the Audience Chamber) and **Cantina Regular** ([Rachalt Hyst](https://wiki.swccg.com/wiki/Rachalt_Hyst) makes a drawn Interrupt lost).
2. **18 of the 51 groups were below 2**: Mon Calamari, Twi'lek, Gran, Klatooinian, H'nemthe, Toydarian (Watto), Quarren, Pacithhip, Dresselian, Defel, Talz, Dug (Sebulba), Anx, Arcona, Nimbanel, Baragwin, Amanin and Sullustan. This file proposes **30 rows** that bring every one of them to 2 or more, **2 optional extras** for groups already at 2, and **4 rows for one-card species** (36 in all). At most one count row per species; the rest reward the cards' own game text.
3. **Bill's 'cards which switch the destinies'**: besides Zutton (built), the Decipher pool has several species cards that reset or change destinies. Proposed here: Rune Haako (Neimoidian, resets a destiny that matches his chosen number to 0), First Officer Thaneespi (Mon Calamari, resets the opponent's total battle destiny to 0), Kal'Falnl C'ndros (Quor'sav, same), Ree-Yees (Gran, +3 to a destiny of 3), Watto's Chance Cube (Toydarian, +2 battle destiny or 0), Bok Askol (Pacithhip, destiny 5+ makes him power +4) and Salacious Crumb (Kowakian, odd destiny lost).
4. **Correction (coordinator, 18 Dec):** this audit first said Bothawui and Agents In The Field could not be earned. That was wrong. Every Special Edition operative "may deploy one site to <its planet> from Reserve Deck", and generic ◇ Decipher sites (Swamp, Jungle, Forest, Desert, Spaceport City, ...) deployed to a planet are that planet's sites in GEMP (`partOfSystem`). The Bothawui row's own test (catalog-b05) does exactly this with a Swamp and a Jungle. Both rows stay as built; the Gran, H'nemthe and Pacithhip decks can earn Agents In The Field / Bothawui with Decipher cards.
5. **Bill's "Elor's Madoc"** is [Ellorrs Madak](https://wiki.swccg.com/wiki/Ellorrs_Madak) (Premiere Effect: gives a non-pilot pilot skill and +2 to what they pilot, or +1 on a pilot). Its Decipher partner is the Duros [Leslomy Tacema](https://wiki.swccg.com/wiki/Leslomy_Tacema), who at the Audience Chamber adds 2 more, so a character with Ellorrs Madak adds 4: row **Duros Navigator** below. If the devices/weapons pass also proposes an Ellorrs Madak row, keep one of the two.

## Coverage table (before this file)

"Count" counts rows a deck of that group can practically earn with the group's own cards; shared rows (*) count only where the group's own cards are what earns them (for example, all Bith are musicians, so Lapti Nek counts for Bith). Rows that depend heavily on the opponent are noted.

| Group (species) | Decipher cards | Existing achievements a deck of that group can earn (* = shared row the group's own cards earn) | Count | Gap? | After this file |
|---|---|---|---|---|---|
| Corellian | 30 | Corellian Brotherhood, Spice Trader, Scoundrels*, Shoot First* | 4 | no | — |
| Jawa | 18 | Utinni!, Scavengers, Jawa Siesta, Hero Of The Dune Sea, Utinni! Utinni!, Jawa Trading Party, Mounted Patrol, Into The Sandcrawler* | 8 | no | — |
| Ewok | 15 | Part Of The Tribe, Yub Nub, Not Bad For A Little Furball, Short Help Is Better Than No Help, Glider Attack | 5 | no | — |
| Alderaanian | 14 | First Chance to Escape, The Heroes Of Yavin, Double Agents* (Leia, Boushh, Tycho are spies) | 3 | no (all Leia-centred; see note) | — |
| Neimoidian | 12 | Trade Federation, Wipe Them Out, All Of Them | 2 | no | + A Sharp Legal Mind (optional) |
| Gungan | 11 | Wesa Gotta Grand Army, Gungans No Die'n Without A Fight, Exsqueeze Me, Energy Shield, Gungan Grand Army | 5 | no | — |
| Wookiee | 10 | Laugh It Up, Fuzzball, Bowcaster, Wookiee Strangle, The Heroes Of Yavin | 4 | no | — |
| Nikto | 9 | Kajain'sa'Nikto, Klaatu Barada Nikto, Palace Guards, Klaatu's Gambit | 4 | no | — |
| Bith | 8 | Mad About Me, Lapti Nek*, Cantina Band*, The Wager* (Figrin D'an / Barquin D'an wagers) | 4 | no | — |
| Rodian | 7 | Oota Goota, Solo?, Notorious Sycophant, Waiting For You (Greedo), A Substantial Reward* | 4 | no | — |
| Snivvian | 6 | Snaggletooth, Paid Very Well By Jabba, Tortured Artist (Zutton), Cantina Regular (Rachalt Hyst) | 4 | no | — |
| Hutt | 5 | His High Exaltedness, Soon You Will Learn To Appreciate Me, Truly Loyal, Jabba's Sail Barge | 4 | no | — |
| Ithorian | 5 | Hammerhead, Herd Ship, Stolen* (Momaw Nadon snares a creature) | 3 | no | — |
| Mon Calamari | 5 | Ackbar's Command; You Hear Me, Baby? Hold Together!* (Major Haash'n, but only if the opponent plays Lateral Damage) | 1-2 | **yes** | + Mon Calamari Refugees, We've Got To Give Them More Time → 3-4 |
| Twi'lek | 5 | Lapti Nek* (Oola, Lyn Me are musicians); nothing Twi'lek | 0-1 | **yes** | + Ryll Spice, Desperate To Escape, Die Wanna Wanga → 3-4 |
| Tusken Raider | 5 | Sand People, Single File, Bantha Rider, Scavenged, Raid Instigator, Big Game Hunter, Knocked Away | 7 | no | — |
| Gran | 5 | Bothawui (via Bothawui Operative; earnable: generic ◇ sites (Swamp, Jungle, Forest, Desert, Spaceport City...) deployed to the planet are that planet's sites) | 1 | **yes** | + Kinyen, Fond Of Making Things Explode → 2 |
| Klatooinian | 5 | Klaatu Barada Nikto (Barada) | 1 | **yes** | + Klatooine, Bodyguard → 3 |
| Weequay | 5 | Skiff Crew, An Offering To Quay, Marksman, Palace Guards | 4 | no | — |
| Ugnaught | 4 | Prepare The Chamber, Cheap Manual Labor | 2 | no | + Good At Finding Missing Items (shared) → 3 |
| Gamorrean | 4 | Stand Guard At The Entrance, Gamorrean Guards, Palace Guards | 3 | no | — |
| Ishi Tib | 4 | Hates Her Job, Efficient Organizers | 2 | no | — |
| H'nemthe | 4 | Agents In The Field (Nal Hutta / Anoat Operatives; earnable: generic ◇ sites (Swamp, Jungle, Forest, Desert, Spaceport City...) deployed to the planet are that planet's sites) | 1 | **yes** | + Nightlilly, Starfaring Explorers → 2 |
| Trandoshan | 3 | The Success Of Bossk, T'doshok, Fire In The Hole (Bossk's Mortar Gun) | 3 | no | — |
| Toydarian (3 Watto cards) | 3 | You're A Slave? (No Money, No Parts, No Deal! flips with Watto at the Junkyard) | 1 | **yes** | + Loaded Cube → 2 |
| Quarren | 3 | none | 0 | **yes** | + Squid Heads, Embezzlement → 2 |
| Pacithhip | 3 | Docking Bay (Ketwol); Agents In The Field (Dantooine Operative; earnable: generic ◇ sites (Swamp, Jungle, Forest, Desert, Spaceport City...) deployed to the planet are that planet's sites) | 2 | no (extra row optional) | + A Warrior After All → 2 |
| Aqualish | 3 | He Doesn't Like You, I Have The Death Sentence On Twelve Systems | 2 | no | — |
| Dresselian | 3 | Scout Patrol* (all three are scouts) | 1 | **yes** | + Combat The Subjugation, Strike Logistics → 3 |
| Defel | 2 | Not This Fight* (the Defel 'hides' from battle; GEMP fires `hide-from-battle`) | 1 | **yes** | + Mos Eisley Alien Community → 2 |
| Talz | 2 | none | 0 | **yes** | + Friend And Protector, Muftak And Kabe → 2 |
| Dug (2 Sebulba cards) | 2 | Mind Tricks Don't Work On Me. Only Money.* (dark Podrace win, usually with Sebulba's Podracer) | 1 | **yes** | + Bad Tempered → 2 |
| Anx | 2 | none (The True Rulers Of The Republic* needs 5 senators; Horox is only 1) | 0 | **yes** | + A Bet Against Watto, Known For His Patience → 2 |
| Chadra-Fan | 2 | Juri Juice, Sticky Fingers | 2 | no | — |
| Devaronian | 2 | Shady Past (Labria), Wild Card* (the Devaronian 'clones' its sabacc destiny) | 2 | no | — |
| Abyssin | 2 | From Byss, Monoc, Too Many Of Them* (Abyssin Ornament) | 3 | no | — |
| Florn Lamproid | 2 | Dangerous Predator, Poison Stinger | 2 | no | — |
| Arcona | 2 | Incoming* (the Arcona moves away as a 'react') | 1 | **yes** | + Salt Consumption → 2 |
| Saurin | 2 | Combat Expert, Guarded By His Cousin | 2 | no | — |
| Nimbanel | 2 | none | 0 | **yes** | + Fortune Teller, The Next Write-Off → 2 |
| Chevin | 2 | Gun Runners, Truly Loyal | 2 | no | — |
| Baragwin | 2 | Fire At Will* (Hermi Odle deploys a blaster as a 'react' in battle) | 1 | **yes** | + Good At Finding Missing Items → 2 |
| Kitonak | 2 | Lead Jizz Wailer, Kitonak Chorus, Lapti Nek* | 3 | no | — |
| Whiphid | 2 | In League With Lady Valarian, You Can Go About Your Business* (J'Quille excludes) | 2 | no | — |
| Skrilling | 2 | Regarded As Whiners, Scavenged* (Skrilling steals during Tusken Scavengers), Stolen* | 3 | no | — |
| Elom | 2 | Rebel Courier, Avenge The Invasion | 2 | no | — |
| Yuzzum | 2 | Jam Session (Joh Yowza, light), Lapti Nek*, Cantina Band* | 3 | no (the dark Yuzzum has only band rows) | + Hunt In Packs (optional) |
| Ortolan | 2 | Jedi Rocks (Max Rebo), Galactic Dance (Max Rebo), Lapti Nek* | 3 | no | — |
| Yarkora | 2 | Mysterious And Secretive, Counter-Espionage | 2 | no (Counter-Espionage is opponent-dependent) | — |
| Amanin | 2 | Head Hunter (Amanaman) | 1 | **yes** | + Primitive Hunters → 2 |
| Sullustan | 2 | none | 0 | **yes** | + Yeah, I Said Closer!, Blue Five → 2 |

**Alderaanian note.** All Alderaanian rows are Leia rows (14 Decipher cards, but 7 are Leia personas; the others are Rebel Trooper, Corporal Beezer, Tycho Celchu, Liana Merian). No new row proposed: Leia rows and Double Agents cover a Leia deck, and a "3 Alderaanians" row would mostly mean Leia plus 2 Rebel Troopers.

**Corellian, Jawa, Ewok, Gungan, Tusken**: well covered (4-8 rows each); nothing proposed.

## Proposals

Points: count rows 3 (DESIGN §2, the house standard); "your card does its thing" rows that need a specific rare card or a two-card combo 3; rows a single card does almost by itself 1. No row here takes something big from the opponent that they can see coming, so no new inverse rows (DESIGN §3); where an existing family row already covers the victim, the Inverse column says which.

### Mon Calamari

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Mon Calamari Refugees** | You have 3 or more Mon Calamari on table. | 3 | Light | none: your own board or deck theme (§3) | [Admiral Ackbar](https://wiki.swccg.com/wiki/Admiral_Ackbar) (Death Star II)<br>[First Officer Thaneespi](https://wiki.swccg.com/wiki/First_Officer_Thaneespi) (Death Star II)<br>[Major Haash'n](https://wiki.swccg.com/wiki/Major_Haash'n) (Death Star II)<br>[Captain Verrack](https://wiki.swccg.com/wiki/Captain_Verrack) (Death Star II)<br>[Loci Rosen](https://wiki.swccg.com/wiki/Loci_Rosen) (Tatooine) | Table check like the other species counts (Batch05 `checkBoard`): your characters passing `Filters.Mon_Calamari_character` (species MON_CALAMARI; all 5 Decipher cards carry it). **easy** |
| **We've Got To Give Them More Time** | You win a battle at a system in which your First Officer Thaneespi pilots a Star Cruiser with another Mon Calamari pilot aboard. | 3 | Light | none: your own board or deck theme (§3) | [First Officer Thaneespi](https://wiki.swccg.com/wiki/First_Officer_Thaneespi) (Death Star II)<br>[Admiral Ackbar](https://wiki.swccg.com/wiki/Admiral_Ackbar) (Death Star II)<br>[Major Haash'n](https://wiki.swccg.com/wiki/Major_Haash'n) (Death Star II)<br>[Captain Verrack](https://wiki.swccg.com/wiki/Captain_Verrack) (Death Star II)<br>[Home One](https://wiki.swccg.com/wiki/Home_One) (Death Star II)<br>[Mon Calamari Star Cruiser](https://wiki.swccg.com/wiki/Mon_Calamari_Star_Cruiser) (Death Star II)<br>[Mon Calamari Star Cruiser](https://wiki.swccg.com/wiki/Mon_Calamari_Star_Cruiser) (Second Anthology) | `onBattleEnded`: winner's participating starships include a `Filters.Star_Cruiser` piloted by Thaneespi with another `Filters.Mon_Calamari_character` pilot aboard (the exact condition of her `ResetTotalBattleDestinyModifier` in `Card9_012`, which resets the opponent's total battle destiny to 0 unless they have more than 6 ability piloting there). Home One counts as a Star Cruiser, so Ackbar + Thaneespi on Home One earns it. **easy** |

### Twi'lek

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Ryll Spice** | You have 3 or more Twi'leks on table. | 3 | Dark | none: your own board or deck theme (§3) | [Bib Fortuna](https://wiki.swccg.com/wiki/Bib_Fortuna) (Jabba's Palace)<br>[Bib Fortuna](https://wiki.swccg.com/wiki/Bib_Fortuna_%28Reflections_III%29) (Reflections III)<br>[Lyn Me](https://wiki.swccg.com/wiki/Lyn_Me) (Special Edition)<br>[Orn Free Taa](https://wiki.swccg.com/wiki/Orn_Free_Taa) (Coruscant)<br>[Oola](https://wiki.swccg.com/wiki/Oola) (Jabba's Palace) | Table check: your characters of species TWILEK. Dark because the Decipher pool gives the dark side exactly 3 unique Twi'leks (Bib Fortuna, Lyn Me, Orn Free Taa); the light side has only Oola until Virtual Aayla Secura / Hera Syndulla, which also count. **easy** |
| **Desperate To Escape** | Your Oola reveals an opponent's hand and places 1 or more cards from it in their Used Pile. | 3 | Light | none: the cards go to the Used Pile, not lost, and a control-phase reveal is not something the other player can see coming (§3) | [Oola](https://wiki.swccg.com/wiki/Oola) (Jabba's Palace) | New `onCardFact("oola-dance", self)` after the `PutCardsFromHandOnUsedPileEffect` in `Card6_029` resolves with 1 or more cards (her control-phase action: X Force to reveal, every unique male Imperial or unique male alien goes to the Used Pile). **medium** |
| **Die Wanna Wanga** | Your Bib Fortuna, while with Jabba, places your Force Pile in your Used Pile and activates Force. | 3 | Dark | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Bib Fortuna](https://wiki.swccg.com/wiki/Bib_Fortuna_%28Reflections_III%29) (Reflections III)<br>[Jabba The Hutt](https://wiki.swccg.com/wiki/Jabba_The_Hutt) (Jabba's Palace)<br>[Jabba](https://wiki.swccg.com/wiki/Jabba) (Special Edition)<br>[Mighty Jabba](https://wiki.swccg.com/wiki/Mighty_Jabba) (Jabba's Palace Sealed Deck)<br>[Jabba Desilijic Tiure](https://wiki.swccg.com/wiki/Jabba_Desilijic_Tiure) (Reflections III) | New `onCardFact("bib-reactivate", self)` in `Card13_055` after its `PlaceForcePileOnUsedPileEffect` + `ActivateForceEffect` (the action only exists while Bib is with Jabba, so the fact alone proves the combo). **medium** |

### Gran

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Kinyen** | You have 3 or more Gran on table. | 3 | Generic | none: your own board or deck theme (§3) | [Aks Moe](https://wiki.swccg.com/wiki/Aks_Moe) (Coruscant)<br>[Baskol Yeesrim](https://wiki.swccg.com/wiki/Baskol_Yeesrim) (Coruscant)<br>[Ree-Yees](https://wiki.swccg.com/wiki/Ree-Yees) (Jabba's Palace)<br>[Gran](https://wiki.swccg.com/wiki/Gran) (Jabba's Palace)<br>[Bothawui Operative](https://wiki.swccg.com/wiki/Bothawui_Operative) (Special Edition) | Table check: your characters of species GRAN. Both sides reach 3 with Decipher cards: dark Aks Moe, Baskol Yeesrim, Ree-Yees; light Gran (restricted 3) plus Bothawui Operatives (unrestricted). **easy** |
| **Fond Of Making Things Explode** | Your Ree-Yees adds 3 to a battle destiny of 3. | 3 | Dark | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Ree-Yees](https://wiki.swccg.com/wiki/Ree-Yees) (Jabba's Palace) | New `onCardFact("ree-yees", self)` in `Card6_121` after its `ModifyDestinyEffect` (+3 to a just-drawn battle destiny of 3, up to three times a battle). Same pattern as the catalog's Vul Tazaene row. **medium** |

### Klatooinian

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Klatooine** | You have 3 or more Klatooinians on table. | 3 | Generic | none: your own board or deck theme (§3) | [Chokk](https://wiki.swccg.com/wiki/Chokk) (Coruscant)<br>[Kithaba](https://wiki.swccg.com/wiki/Kithaba) (Jabba's Palace)<br>[Barada](https://wiki.swccg.com/wiki/Barada) (Jabba's Palace)<br>[Umpass-stay](https://wiki.swccg.com/wiki/Umpass-stay) (Special Edition)<br>[Klatooinian Revolutionary](https://wiki.swccg.com/wiki/Klatooinian_Revolutionary) (Jabba's Palace) | Table check: your characters of species KLATOOINIAN. Dark: 4 unique dark Klatooinians (Chokk, Kithaba, Barada, Umpass-stay); the light side has only Klatooinian Revolutionary (unrestricted, so a light 3 also works). Could be Generic for that reason; Bill's call. **easy** |
| **Bodyguard** | You win a battle you are defending in which your Chokk and your alien leader both take part. | 3 | Dark | none: your own board or deck theme (§3) | [Chokk](https://wiki.swccg.com/wiki/Chokk) (Coruscant)<br>[Jabba The Hutt](https://wiki.swccg.com/wiki/Jabba_The_Hutt) (Jabba's Palace)<br>[Jabba](https://wiki.swccg.com/wiki/Jabba) (Special Edition)<br>[Bib Fortuna](https://wiki.swccg.com/wiki/Bib_Fortuna) (Jabba's Palace)<br>[Ephant Mon](https://wiki.swccg.com/wiki/Ephant_Mon) (Jabba's Palace)<br>[Prince Xizor](https://wiki.swccg.com/wiki/Prince_Xizor) (Reflections II) | `onBattleEnded`: you are the defender and the winner; your participating characters include Chokk and a card passing `Filters.and(Filters.alien, Filters.leader)` (Jabba, Bib Fortuna, Ephant Mon, Xizor...). Chokk's `Card12_099` gives that leader defense value +2 and himself power +3 when defending. **easy** |

### H'nemthe

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Nightlilly** | Your M'iiyoom Onith reveals an opponent's hand and makes 1 or more cards from it lost. | 3 | Dark | none: when 2 or more cards go, the catalog's Hhhhrrrrr-ghh! already covers the victim (§3) | [M'iiyoom Onith](https://wiki.swccg.com/wiki/M'iiyoom_Onith) (Premiere) | New `onCardFact("miiyoom", self)` in `Card1_187` after its `LoseCardsFromHandEffect` with 1 or more cards (control-phase action: X Force to reveal the hand; every unique male Rebel and unique male alien is lost). **medium** |
| **Starfaring Explorers** | You have 3 or more H'nemthe on table. | 3 | Generic | none: your own board or deck theme (§3) | [M'iiyoom Onith](https://wiki.swccg.com/wiki/M'iiyoom_Onith) (Premiere)<br>[H'nemthe](https://wiki.swccg.com/wiki/H'nemthe) (Jabba's Palace)<br>[Nal Hutta Operative](https://wiki.swccg.com/wiki/Nal_Hutta_Operative) (Special Edition)<br>[Anoat Operative (Light)](https://wiki.swccg.com/wiki/Anoat_Operative) (Special Edition) | Table check: your characters of species HNEMTHE. Dark: M'iiyoom Onith + Nal Hutta Operatives (unrestricted); light: H'nemthe + Anoat Operative (both unrestricted). **easy** |

### Toydarian (Watto)

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Loaded Cube** | Your Watto's Chance Cube comes up even and adds two battle destiny. | 3 | Dark | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Watto's Chance Cube](https://wiki.swccg.com/wiki/Watto's_Chance_Cube) (Tatooine)<br>[Watto](https://wiki.swccg.com/wiki/Watto) (Tatooine)<br>[Watto](https://wiki.swccg.com/wiki/Watto) (Tatooine)<br>[Watto, Junk Dealer](https://wiki.swccg.com/wiki/Watto,_Junk_Dealer_%28Reflections_Gold%29) (Reflections Gold) | New `onCardFact("chance-cube-even", card)` in `Card11_090` on the even branch (`AddBattleDestinyEffect`, 2). The odd branch resets your own total battle destiny to 0, so the row rewards the gamble paying off. Watto fetches the cube from Reserve Deck every turn. **medium** |

### Quarren

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Squid Heads** | You have 3 or more Quarren on table. | 3 | Dark | none: your own board or deck theme (§3) | [Tikkes](https://wiki.swccg.com/wiki/Tikkes) (Coruscant)<br>[Quarren](https://wiki.swccg.com/wiki/Quarren) (Jabba's Palace)<br>[Tessek](https://wiki.swccg.com/wiki/Tessek) (Jabba's Palace) | Table check: your characters of species QUARREN. Dark: Tikkes + Quarren (unrestricted). The light side has only Tessek. **easy** |
| **Embezzlement** | You Force drain at a site where you have a non-unique alien while your Tessek is at the Audience Chamber. | 3 | Light | none: your own board or deck theme (§3) | [Tessek](https://wiki.swccg.com/wiki/Tessek) (Jabba's Palace)<br>[Jabba's Palace: Audience Chamber (Light)](https://wiki.swccg.com/wiki/Jabba's_Palace:_Audience_Chamber) (Jabba's Palace)<br>[Jabba's Palace: Audience Chamber (Dark)](https://wiki.swccg.com/wiki/Jabba's_Palace:_Audience_Chamber_%28Dark%29) (Jabba's Palace) | `ForceDrainCompletedResult` for you at a site where you have a `Filters.and(Filters.non_unique, Filters.alien)` while your Tessek is at `Filters.Audience_Chamber`: exactly the `ForceDrainModifier` (+1) in `Card6_044`. **easy** |

### Pacithhip

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **A Warrior After All** | Your Bok Askol draws a destiny of 5 or more and is power +4 for the turn. | 3 | Dark | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Bok Askol](https://wiki.swccg.com/wiki/Bok_Askol) (Theed Palace) | New `onCardFact("bok-askol-warrior", self)` in `Card14_075` on the (5+) branch of its deploy-phase destiny (`ModifyPowerUntilEndOfTurnEffect` +4). Lore: 'Bok Askol's destiny remained a mystery for years.' **medium** |

### Dresselian

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Combat The Subjugation** | Your Orrimaarko makes an opponent lose 2 Force after a battle you win against an Imperial. | 3 | Light | none: your own board or deck theme (§3) | [Orrimaarko](https://wiki.swccg.com/wiki/Orrimaarko) (Endor) | `onBattleEnded`: you win, your Orrimaarko and an opponent's `Filters.Imperial` took part (the trigger in `Card8_023` is `TriggerConditions.wonBattle` + `LoseForceEffect` 2). Opponent-proof in practice: almost every dark side deck fields Imperials. **easy** |
| **Strike Logistics** | Your Major Panno lets you activate 4 additional Force in one turn. | 3 | Light | none: your own board or deck theme (§3) | [Major Panno](https://wiki.swccg.com/wiki/Major_Panno) (Death Star II)<br>[Orrimaarko](https://wiki.swccg.com/wiki/Orrimaarko) (Endor)<br>[Dresselian Commando](https://wiki.swccg.com/wiki/Dresselian_Commando) (Endor) | New `onCardFact("panno-activate|N", self)` in `Card9_027` after its `ActivateForceEffect`; award when N reaches 4 (2 per related exterior battleground site you occupy with a scout, limit 4: so 2 such sites with scouts). **medium** |

### Defel and Morseerian

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Mos Eisley Alien Community** | Your Arleil Schous or Chall Bekan takes a non-unique alien into hand from your Reserve Deck when deployed. | 1 | Generic | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Arleil Schous](https://wiki.swccg.com/wiki/Arleil_Schous) (Official Tournament Sealed Deck)<br>[Chall Bekan](https://wiki.swccg.com/wiki/Chall_Bekan) (Official Tournament Sealed Deck) | Mirror cards (Light Defel / Dark Morseerian, same text). New `onCardFact("alien-community", self)` after the `TakeCardIntoHandFromReserveDeckEffect` in `Card106_001` and `Card106_011` takes a card. **medium** |

### Talz

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Friend And Protector** | Your Talz forfeits itself in place of your other character hit by a weapon at the same site, restoring that character. | 3 | Light | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Talz](https://wiki.swccg.com/wiki/Talz) (Premiere)<br>[Kabe](https://wiki.swccg.com/wiki/Kabe) (Premiere) | New `onCardFact("talz-protect", target)` in `Card1_031` after `ForfeitCardFromTableEffect` + `RestoreCardToNormalEffect` (its battle-damage action); count only when the restored character is yours. Lore: 'Muftak is a friend and protector of Kabe.' **medium** |
| **Muftak And Kabe** | You win a battle in which your Talz and your Kabe both take part. | 3 | Light | none: your own board or deck theme (§3) | [Talz](https://wiki.swccg.com/wiki/Talz) (Premiere)<br>[Caldera Righim](https://wiki.swccg.com/wiki/Caldera_Righim) (Tatooine)<br>[Kabe](https://wiki.swccg.com/wiki/Kabe) (Premiere) | `onBattleEnded`: winner's participating characters include a `Filters.species(Species.TALZ)` and Kabe. **easy** |

### Dug (Sebulba)

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Bad Tempered** | Your Sebulba makes an opponent's character power -3 in a battle you win. | 3 | Dark | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Sebulba](https://wiki.swccg.com/wiki/Sebulba) (Tatooine)<br>[Sebulba](https://wiki.swccg.com/wiki/Sebulba) (Tatooine) | New `onCardFact("sebulba-target", target)` in `Card11_062`/`Card11_063` after its `ModifyPowerUntilEndOfTurnEffect` (-3 to a character of ability < 3), remembered for the battle; award in `onBattleEnded` if that player wins. **medium** |

### Anx

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **A Bet Against Watto** | Your Graxol Kelvyyn retrieves Force because Anakin's Podracer is leading the Podrace. | 3 | Light | none: your own board or deck theme (§3) | [Graxol Kelvyyn](https://wiki.swccg.com/wiki/Graxol_Kelvyyn) (Coruscant)<br>[Anakin's Podracer](https://wiki.swccg.com/wiki/Anakin's_Podracer) (Tatooine)<br>[Boonta Eve Podrace (Light)](https://wiki.swccg.com/wiki/Boonta_Eve_Podrace) (Tatooine)<br>[Tatooine: Podrace Arena (Light)](https://wiki.swccg.com/wiki/Tatooine:_Podrace_Arena) (Tatooine) | New `onCardFact("graxol-bet", self)` in `Card12_006` on its retrieve branch (`GameConditions.isLeadingPodrace(Anakins_Podracer)` at the end of the opponent's turn, `RetrieveForceEffect` 1). **medium** |
| **Known For His Patience** | You win a battle at a battleground system while your Horox Ryyder is in a senate majority. | 3 | Light | none: your own board or deck theme (§3) | [Horox Ryyder](https://wiki.swccg.com/wiki/Horox_Ryyder) (Coruscant) | `onBattleEnded` at a `Filters.battleground_system` you win, with your Horox Ryyder on table and `InSenateMajorityCondition` true for him: his `MayNotDrawMoreThanBattleDestinyModifier` (opponent draws at most 1 battle destiny there) was in force. The catalog's Majority row already reads the majority state. **easy** |

### Arcona

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Salt Consumption** | You have 3 or more cards stacked under your Hem Dazon at once. | 3 | Dark | none: your own board or deck theme (§3) | [Hem Dazon](https://wiki.swccg.com/wiki/Hem_Dazon) (A New Hope) | Table check after each result: cards stacked on your Hem Dazon (`getStackedCards`) ≥ 3, i.e. his power is 4 or more ('Power = 1 + number of cards underneath'; one card per deploy phase from hand or Force Pile, via `StackCardFromHandOrForcePileEffect` in `Card2_090`). **easy** |

### Nimbanel

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Fortune Teller** | Your Tawss Khaa correctly predicts the winner of a battle you initiated. | 3 | Light | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Tawss Khaa](https://wiki.swccg.com/wiki/Tawss_Khaa) (Special Edition) | New `onCardFact("tawss-khaa-correct", self)` in `Card7_044` on the correct-prediction branch (`PredictWinnerEffect`, then 'Retrieve 1 Force randomly'). Either predicted winner counts, so a player can earn it while losing the battle. **medium** |
| **The Next Write-Off** | You Force drain for 2 or more at your Mosep's site or an adjacent site. | 3 | Dark | none: your own board or deck theme (§3) | [Mosep](https://wiki.swccg.com/wiki/Mosep) (A New Hope) | `ForceDrainCompletedResult` of 2 or more at `Filters.sameOrAdjacentSite(Mosep)`: Mosep's `SpecialFlagModifier` in `Card2_097` makes that Force come from the opponent's Reserve Deck. **easy** |

### Baragwin and Ugnaught

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Good At Finding Missing Items** | Your Baragwin, Ugnaught or Yoxgit gets a weapon or device back from your Lost Pile. | 1 | Generic | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Baragwin](https://wiki.swccg.com/wiki/Baragwin) (Jabba's Palace)<br>[Ugnaught](https://wiki.swccg.com/wiki/Ugnaught) (Cloud City)<br>[Yoxgit](https://wiki.swccg.com/wiki/Yoxgit) (Jabba's Palace)<br>[Hermi Odle](https://wiki.swccg.com/wiki/Hermi_Odle) (Jabba's Palace) | New `onCardFact("lost-pile-salvage", card)` in `Card6_006` (retrieve top card / exchange with a card in hand), `Card5_105` and `Card6_047` (`TakeCardIntoHandFromLostPileEffect`) when the card taken is a weapon or device. Answers Bill's 'other devices or weapons' theme from the species side. **medium** |

### Amanin

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Primitive Hunters** | Your Amanin, alone, makes a creature lost and you retrieve Force for it. | 3 | Dark | none: your own board or deck theme (§3) | [Amanin](https://wiki.swccg.com/wiki/Amanin) (Jabba's Palace)<br>[Rancor](https://wiki.swccg.com/wiki/Rancor) (Jabba's Palace)<br>[Wampa](https://wiki.swccg.com/wiki/Wampa) (Hoth) | New `onCardFact("amanin-hunt", creature)` in `Card6_093` after its `PlaceCardOutOfPlayFromLostPileEffect` + `RetrieveForceEffect` (Amanin alone causes a non-selective creature to be lost; retrieve Force equal to its deploy cost). Your own creature counts too. **medium** |

### Sullustan

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Yeah, I Said Closer!** | You win a battle in which your Nien Nunb and your General Calrissian both take part. | 3 | Light | none: your own board or deck theme (§3) | [Nien Nunb](https://wiki.swccg.com/wiki/Nien_Nunb) (Death Star II)<br>[General Calrissian](https://wiki.swccg.com/wiki/General_Calrissian) (Death Star II) | `onBattleEnded`: winner's participants include Nien Nunb and `Filters.General_Calrissian` (the `WithCondition` on Nien's `AddsBattleDestinyModifier` in `Card9_028`: 'when with General Calrissian may add one battle destiny'). **easy** |
| **Blue Five** | Your B-wing piloted by Ten Numb hits a starship with its weapon. | 3 | Light | none: your own board or deck theme (§3) | [Ten Numb](https://wiki.swccg.com/wiki/Ten_Numb) (Death Star II)<br>[Blue Squadron 5](https://wiki.swccg.com/wiki/Blue_Squadron_5) (Death Star II)<br>[Blue Squadron B-wing](https://wiki.swccg.com/wiki/Blue_Squadron_B-wing) (Death Star II) | Weapon-hit result on a starship target where the firing starship is a B-wing piloted by Ten Numb (his `TotalWeaponDestinyModifier` +2 in `Card9_029`). Needs the shared starship-hit change the space rows already wait for (`onHit` ignores starships today). **medium** |

### Extras for groups already at 2 (destiny tricks and the dark Yuzzum)

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **A Sharp Legal Mind** | Your Rune Haako's chosen number matches an opponent's destiny and resets it to 0. | 3 | Dark | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Rune Haako](https://wiki.swccg.com/wiki/Rune_Haako) (Coruscant) | New `onCardFact("rune-haako", drawnCard)` in `Card12_117` inside `action2` (`ResetDestinyEffect` 0) of the proxy trigger. Neimoidian; the kind of 'switch the destiny' card Bill asked about. **medium** |
| **Hunt In Packs** | You capture an opponent's character with We Have A Prisoner at a site where your Yuzzum is. | 3 | Dark | none: your own board or deck theme (§3); the capture is covered by A Traitor | [Yuzzum](https://wiki.swccg.com/wiki/Yuzzum) (Jabba's Palace)<br>[We Have A Prisoner](https://wiki.swccg.com/wiki/We_Have_A_Prisoner) (A New Hope)<br>[We Have A Prisoner](https://wiki.swccg.com/wiki/We_Have_A_Prisoner) (Reflections Gold) | Capture result whose source card is We Have A Prisoner, at a site with your `Filters.Yuzzum` (the dark Yuzzum fetches We Have A Prisoner from Reserve Deck when a bounty hunter or Rodian is present, `TakeCardIntoHandFromReserveDeckEffect` in `Card6_137`). Gives the dark Yuzzum a row of its own (Jam Session is the light Joh Yowza). **medium** |

### One-card species

| Name | Description | Points | Side | Inverse row | Cards (wiki links) | How GEMP sees it |
|---|---|---|---|---|---|---|
| **Ah-hahahahaha!** | Your Salacious Crumb makes an opponent's battle destiny card lost. | 1 | Dark | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Salacious Crumb](https://wiki.swccg.com/wiki/Salacious_Crumb) (Jabba's Palace) | New `onCardFact("crumb", card)` in `Card6_122` after its `LoseDestinyCardEffect` (odd battle destiny drawn by the opponent at the same or adjacent site). Kowakian. 1 point: Crumb does this on his own once he is on table. **medium** |
| **Outdrawn** | Your Kal'Falnl C'ndros resets an opponent's total battle destiny to 0. | 3 | Light | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Kal'Falnl C'ndros](https://wiki.swccg.com/wiki/Kal'Falnl_C'ndros) (Premiere)<br>[Kitik Keed'kak](https://wiki.swccg.com/wiki/Kitik_Keed'kak) (Premiere) | New `onCardFact("kalfalnl", self)` in `Card1_015` after `ResetTotalBattleDestinyFromDrawsEffect` (both players drew exactly one battle destiny and yours was higher). Quor'sav; another 'switch the destiny' card. **medium** |
| **Lucky Guess** | Your Leesub Sirln guesses the card type of a card in an opponent's hand and it is lost. | 3 | Light | none: a card ability used on the spot; nothing the other player sees coming (§3) | [Leesub Sirln](https://wiki.swccg.com/wiki/Leesub_Sirln) (Premiere) | New `onCardFact("leesub", card)` in `Card1_016` after its `LoseCardFromHandEffect` (correct guess). Qiraash. **medium** |
| **Duros Navigator** | You win a battle in which your starship or vehicle is piloted by your character with Ellorrs Madak while your Leslomy Tacema is at the Audience Chamber. | 3 | Light | none: your own board or deck theme (§3) | [Leslomy Tacema](https://wiki.swccg.com/wiki/Leslomy_Tacema) (Jabba's Palace)<br>[Ellorrs Madak](https://wiki.swccg.com/wiki/Ellorrs_Madak) (Premiere)<br>[Jabba's Palace: Audience Chamber (Light)](https://wiki.swccg.com/wiki/Jabba's_Palace:_Audience_Chamber) (Jabba's Palace) | `onBattleEnded` table check: a winning participating starship or vehicle piloted by a character with Ellorrs Madak attached, while your Leslomy Tacema is at `Filters.Audience_Chamber` (her `ModifyGameTextModifier` in `Card6_026` adds 2 to Ellorrs Madak's bonus: +4 for a non-pilot, +3 for a pilot). Duros. This is the Decipher 'Elor's Madoc' Bill named; if the devices pass proposes an Ellorrs Madak row, keep one of the two. **easy** |

## One-card species (32)

Most are covered by profession or family rows; a dedicated row is proposed above only where the single card has a strong, earnable moment (Ah-hahahahaha!, Outdrawn, Lucky Guess, Duros Navigator).

| Species | Card | Already earns | Suggestion |
|---|---|---|---|
| Bothan | [Bothan Spy](https://wiki.swccg.com/wiki/Bothan_Spy) (Special Edition) | Bothan SpyNet, Many Bothans Died, Help Me, Obi-Wan Kenobi | Fine (Bothawui is earnable; see the correction at the top). |
| Duros | [Leslomy Tacema](https://wiki.swccg.com/wiki/Leslomy_Tacema) (Jabba's Palace) | — | **Duros Navigator** (above). |
| Kowakian | [Salacious Crumb](https://wiki.swccg.com/wiki/Salacious_Crumb) (Jabba's Palace) | — | **Ah-hahahahaha!** (above). |
| Quor'sav | [Kal'Falnl C'ndros](https://wiki.swccg.com/wiki/Kal'Falnl_C'ndros) (Premiere) | — | **Outdrawn** (above). Her 'overprotective' pair [Kitik Keed'kak](https://wiki.swccg.com/wiki/Kitik_Keed'kak) (Premiere) (Yam'rii, lost at the same site as Kal'Falnl) only works if the opponent plays Kal'Falnl: not proposed. |
| Qiraash | [Leesub Sirln](https://wiki.swccg.com/wiki/Leesub_Sirln) (Premiere) | — | **Lucky Guess** (above). |
| Morseerian | [Chall Bekan](https://wiki.swccg.com/wiki/Chall_Bekan) (Official Tournament Sealed Deck) | — | Shares **Mos Eisley Alien Community** with the Defel Arleil Schous (above). |
| Falleen | [Prince Xizor](https://wiki.swccg.com/wiki/Prince_Xizor) (Reflections II) | Vengeance Of The Dark Prince (Agents Of Black Sun flips) | none |
| Anzati | [Dannik Jerriko](https://wiki.swccg.com/wiki/Dannik_Jerriko) (A New Hope) | Head Hunter, Contract Killers | none |
| Pa'lowick | [Sy Snootles](https://wiki.swccg.com/wiki/Sy_Snootles) (Special Edition) | Galactic Dance, Lapti Nek, Jedi Rocks | none |
| Shawda Ubb | [Rappertunie](https://wiki.swccg.com/wiki/Rappertunie) (Special Edition) | Lapti Nek, Cantina Band | none (power-0 'target' is a modifier; rejected for musicians in round 1) |
| Lutrillian | [Treva Horme](https://wiki.swccg.com/wiki/Treva_Horme) (Cloud City) | Since The XP-38 Came Out (her Interrupt 'sale') | none |
| Hoover | [Attark](https://wiki.swccg.com/wiki/Attark) (Jabba's Palace) | Let Go Your Conscious Self (Seekers) | none |
| Sakiyan / Gand / Gotal | [Djas Puhr](https://wiki.swccg.com/wiki/Djas_Puhr) (Premiere), [Zuckuss](https://wiki.swccg.com/wiki/Zuckuss) (Dagobah), [Feltipern Trevagg](https://wiki.swccg.com/wiki/Feltipern_Trevagg) (Premiere) | A Substantial Reward; Taxation (Trevagg) | none |
| Kubaz | [Garindan](https://wiki.swccg.com/wiki/Garindan) (Premiere) | Double Agents | none |
| Imzig | [Trooper Utris M'Toc](https://wiki.swccg.com/wiki/Trooper_Utris_M'toc) (Cloud City) | Wing Guard | none |
| Cerean / Kel Dor | [Ki-Adi-Mundi](https://wiki.swccg.com/wiki/Ki-Adi-Mundi) (Coruscant), [Plo Koon](https://wiki.swccg.com/wiki/Plo_Koon) (Coruscant) | The Council | Plo Koon's cancel-and-redraw at the Jedi Council Chamber could join a future 'redraw a destiny' family; not proposed alone. |
| Chagrian | [Mas Amedda](https://wiki.swccg.com/wiki/Mas_Amedda) (Coruscant) | Majority | none |
| Vuvrian | [Wioslea](https://wiki.swccg.com/wiki/Wioslea) (Premiere) | — | Possible later row: Wioslea 'purchases' an opponent's transport vehicle or droid (`PurchaseEffect`; it does not fire GEMP's stolen result, so Stolen does not cover it). Left out: needs the opponent to leave an unoccupied vehicle or droid beside her. |
| Ranat | [Reegesk](https://wiki.swccg.com/wiki/Reegesk) (A New Hope) | — | Possible later row: Reegesk takes a vehicle, droid, weapon or device from the opponent's Lost Pile (`TakeCardIntoHandFromLostPileEffect` on their pile). Fits Bill's 'weapons and devices' theme; left for the devices pass. |
| Swokes Swokes, Xexto, Siniteen, Brizzit, Wol Cabbasshite, Sic-Six, Lobel, Sarkan, Shistavanen | [Gragra](https://wiki.swccg.com/wiki/Gragra) (Tatooine), [Freon Drevan](https://wiki.swccg.com/wiki/Freon_Drevan) (Coruscant), [Brainiac](https://wiki.swccg.com/wiki/Brainiac) (A New Hope), [Tzizvvt](https://wiki.swccg.com/wiki/Tzizvvt) (A New Hope), [Ghoel](https://wiki.swccg.com/wiki/Ghoel) (Jabba's Palace), [Sic-Six](https://wiki.swccg.com/wiki/Sic-Six) (Jabba's Palace), [Lobel](https://wiki.swccg.com/wiki/Lobel) (Special Edition), [Melas](https://wiki.swccg.com/wiki/Melas) (Special Edition), [Shistavanen Wolfman](https://wiki.swccg.com/wiki/Shistavanen_Wolfman) (Premiere) | profession / generic rows (the Wolfman's react move earns Incoming) | none: modifier-only text |
| Not tagged in GEMP | [Advosze](https://wiki.swccg.com/wiki/Advosze) (A New Hope), [Makurth](https://wiki.swccg.com/wiki/Makurth) (Special Edition) | — | Data fix, not an achievement: GEMP has no ADVOSZE or MAKURTH species, so they count for no group in the many-groups rows. *Done 18 Dec 2026 (Bill approved): `Species.ADVOSZE` and `Species.MAKURTH` added and set on both cards; they now count in the species and many-groups rows.* |

## Existing rows to fix

| Row | Problem | Suggested fix |
|---|---|---|
| **Bothawui** (catalog-b05, 3, Light): "You have your Bothawui Operative and 2 or more Bothans at Bothawui sites." | **Earnable as built (correction):** operatives deploy sites to their own planet from Reserve Deck, and generic ◇ Decipher sites placed at a planet are that planet's sites in GEMP. No change needed. |
| **Agents In The Field** (catalog-b07, 3, Generic): "You have 3 or more operatives, each at a site of the planet named in its title." | **Earnable as built (correction):** operatives deploy sites to their own planet from Reserve Deck, and generic ◇ Decipher sites placed at a planet are that planet's sites in GEMP. No change needed. |
| **Counter-Espionage** (Yarkora) | Needs the opponent to put a spy Undercover. Opponent-dependent (DESIGN §2a). | Keep as the Yarkora's second row only if Bill accepts it; otherwise a Yarkora replacement would be thin (the Yarkora's own text is Undercover-breaking). |
| **T'doshok** (Trandoshan) | Needs an opponent's Wookiee in the battle. | Trandoshans still have 2 others (The Success Of Bossk, Fire In The Hole); no change needed. |
| **You Hear Me, Baby? Hold Together!** (Major Haash'n route) | Haash'n only earns it if the opponent plays Lateral Damage; not counted as a Mon Calamari row above. | none |

## Rejected ideas

- **Orange Goo** (Sebulba places Jar Jar out of play, [Sebulba](https://wiki.swccg.com/wiki/Sebulba) (Tatooine) + [Jar Jar Binks](https://wiki.swccg.com/wiki/Jar_Jar_Binks) (Tatooine)): exists in GEMP (`PlaceCardOutOfPlayFromTableEffect`), but needs the opponent's Jar Jar present: opponent-dependent. Gone already rewards placing any character out of play.
- **Defel 'Revolution' combo** (the dark [Defel](https://wiki.swccg.com/wiki/Defel) (A New Hope) makes the opponent lose 1 Force at a site affected by Revolution): Revolution is a Light Side Effect, so the dark Defel only scores off the opponent's card.
- **Klatooinian Revolutionary 'reacts' to a Hutt** ([Klatooinian Revolutionary](https://wiki.swccg.com/wiki/Klatooinian_Revolutionary) (Jabba's Palace)): the only light Klatooinian, but it needs the opponent's Hutt.
- **Gran (light) retrieving when the opponent initiates battle** ([Gran](https://wiki.swccg.com/wiki/Gran) (Jabba's Palace)): the opponent decides.
- **Lyn Me / Rappertunie / Umpass-stay power modifiers**: modifier-only; round 1 rejected these for musicians and the band rows reward them.
- **Mon Calamari: Captain Verrack weapon destiny row**: the Star Cruiser crew row and the count row cover the group; Verrack's +1/+2 is a modifier with no moment of its own (Turbolaser Batteries and Intruder already reward capital hits).
- **Alderaanian count row**: mostly Leia plus Rebel Troopers; Leia rows already cover the group.
- **Bib Fortuna (Jabba's Palace) letting Gamorreans and Niktos 'react'**: it is a modifier, and Palace Guards already rewards the defence it enables; the Reflections III Bib got the row instead.
- **Tessek activating Force when the opponent deploys a destiny-1 character**: the opponent decides; Embezzlement uses his Force drain bonus instead.
- **Dresselian Commando limiting the opponent to one battle destiny**: only against a non-unique alien, which the opponent controls.
- **A row for each Nightfall/Sunsdown cancel retrieval** (Snivvian, Whiphid): already rejected in round 1 (needs the opponent to cancel their own Effect).
- **Win a game with only one species**: Bill dislikes all of these (15 Dec).

## Open questions for Bill

1. (Withdrawn by the coordinator: Bothawui and Agents In The Field are earnable with generic sites; no question for Bill.)
2. (Resolved by the coordinator under Bill's 18 Dec preference for flexible rows: Klatooine is Generic, since the light Klatooinian Revolutionary is unrestricted.)
3. **Advosze and Makurth** have no species in GEMP ([Advosze](https://wiki.swccg.com/wiki/Advosze), [Makurth](https://wiki.swccg.com/wiki/Makurth)), so they count for no group in Over Six Million Forms Of Communication, Scum And Villainy and Alliance Of Many Worlds. Add the two species to GEMP (a small card-data change)? *Done 18 Dec 2026: Bill approved; both species are in GEMP and set on the two cards.*
