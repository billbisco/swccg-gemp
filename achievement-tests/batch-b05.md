# Batch b05: little-loved species, many groups, excluding characters from battle

Ticket swccg-guild/work#1682 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
sections "Little-loved species (Bill's list)", "Many groups (rainbow decks)" and "Excluding characters from battle".
Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b05.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch05Module`. Tests:
`src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b05/` (shared tables: `B05Table`,
`ExclusionTable`). Every row is earned at most once per player per game.

Board rows are checked only when one of the player's characters is deployed (and Herd Ship and Bothawui also when
Momaw Nadon or a Bothan finishes a move), and only for that card's owner. The many-groups rows run a small matching (each character to one
group) only on those deploys, and only until earned.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| snaggletooth | Snaggletooth | 3 | Light Side | Board check: 3 or more of your `Species.SNIVVIAN` characters. | 4: catalog; Geezum is the 3rd Snivvian; near misses: Rebel Trooper as 3rd, opponent's Rachalt Hyst as 3rd |
| tortured-artist | Tortured Artist | 3 | Light Side | New card fact `zutton` (Zutton's action resolved) noted for the current battle; `BattleEndedResult`: Zutton's owner won and the opponent drew at least 1 battle destiny. | 4: catalog; Zutton cuts Grotto Werribee's destiny 1 to 0, Light wins; near misses: Dark draws no destiny, Light loses |
| cantina-regular | Cantina Regular | 3 | Dark Side | New card fact `rachalt` (the destiny card, after it went to the Lost Pile): an opponent's Interrupt. | 3: catalog; Rachalt makes Luke's Nabrun Leids destiny lost; near miss: a Rebel Trooper drawn (no action) |
| hammerhead | Hammerhead | 3 | Light Side | Board check: 3 or more of your Ithorians. | 3: catalog; Momaw Nadon is the 3rd; near miss: Rebel Trooper as 3rd |
| herd-ship | Herd Ship | 3 | Light Side | Board check: your Momaw Nadon at an Audience Chamber and 3 or more of your Ithorians (Momaw plus 2 others). | 4: catalog; Momaw deployed to the Audience Chamber; near misses: Momaw at the Marketplace, only 1 other Ithorian |
| kitonak-chorus | Kitonak Chorus | 3 | Light Side | Board check: 3 or more of your Kitonaks. | 3: catalog; Droopy McCool is the 3rd; near miss: Rebel Trooper as 3rd |
| corellian-brotherhood | Corellian Brotherhood | 3 | Generic | Board check: 3 or more of your `Filters.Corellian` characters. | 5: catalog; Han Solo 3rd (Light); Malakili 3rd (Dark); near misses: Rebel Trooper, opponent's Han |
| laugh-it-up-fuzzball | Laugh It Up, Fuzzball | 3 | Light Side | Board check: 3 or more of your Wookiees. | 4: catalog; Yarua is the 3rd; near misses: Rebel Trooper, opponent's Snoova |
| bowcaster | Bowcaster | 3 | Light Side | `HitResult`: the weapon has keyword BOWCASTER (or a permanent weapon with it, e.g. Chewie With Bowcaster), the target is an opponent's character. | 4: catalog; Bowcaster hits a Stormtrooper; Chewbacca's Bowcaster hits one; near miss: Bowcaster misses |
| bothan-spynet | Bothan SpyNet | 3 | Light Side | Board check: 3 or more of your Bothans. | 3: catalog; 3rd Bothan Spy; near miss: Rebel Trooper as 3rd |
| bothawui | Bothawui | 3 | Light Side | Board check: your Bothawui Operative anywhere on table (it is a Gran, not a Bothan) and 2 or more of your Bothans whose location passes `Filters.Bothawui_site` (any site of the Bothawui system). Also checked when a Bothan finishes a move. | 6: catalog; Swamp deployed to Bothawui, Operative deployed there, the Operative's own Reserve Deck action deploys Jungle to Bothawui, Bothan Spies at Swamp and Jungle (earned on the 2nd, Light only); Operative at Chasm Walkway still counts; near misses: 1 Bothan at Bothawui + 1 at Chasm Walkway, 2 Bothans at a Swamp of Kiffex, 2 Bothans at Bothawui without the Operative |
| many-bothans-died | Many Bothans Died | 5 | Light Side | `RetrieveForceResult` from your Death Star Plans (more than 0 retrieved) while its Utinni target is your Bothan. | 3: catalog; Bothan Spy carries the plans to Yavin 4, 6 retrieved; near miss: R2-X2 carries them |
| over-six-million-forms-of-communication | Over Six Million Forms Of Communication | 3 | Generic | Board check when one of your characters deploys: your aliens on table of 6 or more different species (species line). | 6: catalog; 6th species (Dark, at two sites); 6th species (Light); near misses: a 2nd Rodian (5 species), a Stormtrooper (no species), a Rebel Trooper (Alderaanian but not an alien) |
| scum-and-villainy | Scum And Villainy | 5 | Generic | Same check, 8 or more species (earns the 6-species row with it). | 4: catalog; 8th species (Dark, Jabba's Palace court + a Rodian); 8th species (Light); near miss: a 2nd Rodian (7 species, earns only the 6-species row) |
| alliance-of-many-worlds | Alliance Of Many Worlds | 3 | Generic | `BattleEndedResult`: the winner's participating characters can be matched to 4 different groups. | 5: catalog; Jawa, Ithorian, Kitonak, Bothan win (Light); Jawa, Tusken, Rodian, Gamorrean win (Dark); near misses: 2 Jawas + 2 others (3 groups), 4 groups that lose |
| imperial-purity | Imperial Purity | 3 | Dark Side | `RetrieveForceResult` whose source is your Empire's New Order. | 3: catalog; Light's Jawa forfeited, Dark retrieves 1; near miss: a Rebel Trooper forfeited |
| you-can-go-about-your-business | You Can Go About Your Business | 3 | Generic | `ExcludedFromBattleResult` (performing player excludes an opponent's character), plus new card fact `taken-out-of-battle` from the move-away-or-be-lost and may-not-battle effects. | 8: catalog; Obi-Wan makes a Stormtrooper lost (Light); J'Quille excludes a Rebel Trooper (Dark); Clash Of Sabers on a Stormtrooper (Light); bribing Trooper Jerrol Blendin (Light); Obi-Wan then a bribe count once; near misses: Blast The Door, Kid! excludes only your own Luke, Clash Of Sabers on your own Rebel Trooper |
| he-can-go-about-his-business | He Can Go About His Business | 1 | Generic | Inverse of the row above: the owner of the opponent's character. | 4: catalog; J'Quille excludes your Rebel Trooper (Light); Obi-Wan makes your Stormtrooper lost (Dark); near miss: your own Blast The Door excludes your Luke |

Total: 18 rows (17 achiever rows, 1 inverse row), 74 tests.

## Engine hooks (report only, each null-checks the achievement listener)

- `Card2_024` Zutton: after the "reduce opponent's total battle destiny by 1" effect, card fact `zutton` (Zutton).
- `Card11_061` Rachalt Hyst: after "cause that Interrupt to be lost", card fact `rachalt` with the destiny card, only
  if it is now in the Lost Pile.
- `ChooseToMoveAwayOrBeLostEffect` (Obi-Wan Kenobi, Obi-Wan's Cape, Move Along..., Nizuc Bek, Neb Dulo, ...): card
  fact `taken-out-of-battle` with the card, for the action's performing player, when the effect resolves.
- `MayNotBattleUntilEndOfTurnEffect` (Dioxis, Ng'ok, I Have A Very Bad Feeling About This, ...) and
  `MayNotMoveOrBattleUntilEndOfPlayersNextTurnEffect` (Clash Of Sabers, You Are Beaten, Egregious Pilot Error): the
  same fact for each target. Exclusions themselves need no hook: `ExcludedFromBattleResult` already carries the
  player who excluded.

## Notes for Bill

- Changed by Bill 21 Dec: Over Six Million Forms Of Communication is now "You have aliens of 6 or more different
  species on table." and Scum And Villainy "You have aliens of 8 or more different species on table." (species only,
  on table, no "2 of each"; was 3 and 5 groups of 2, species or professions). With Wretched Hive (batch b04, 4 species,
  1 point) they make a 4 / 6 / 8 progression worth 1 / 3 / 5. Only aliens count (a Rebel Trooper's Alderaanian species
  line does not), and the species is read from GEMP's species field (Advosze and Makurth have their own since 18 Dec).
  Alliance Of Many Worlds keeps the old groups (species or professions).
- **8 species is reachable with Decipher cards alone.** [Jabba's Palace](https://wiki.swccg.com/wiki/Jabba's_Palace)
  alone has 21 Dark Side and 24 Light Side alien species in GEMP's data. The test's Dark court:
  [Jabba The Hutt](https://wiki.swccg.com/wiki/Jabba_The_Hutt) (Hutt), [Bib Fortuna](https://wiki.swccg.com/wiki/Bib_Fortuna) (Twi'lek),
  [Gamorrean Guard](https://wiki.swccg.com/wiki/Gamorrean_Guard), [Nikto](https://wiki.swccg.com/wiki/Nikto),
  [Weequay Guard](https://wiki.swccg.com/wiki/Weequay_Guard), [Ephant Mon](https://wiki.swccg.com/wiki/Ephant_Mon) (Chevin),
  [Ree-Yees](https://wiki.swccg.com/wiki/Ree-Yees) (Gran) and a [Rodian](https://wiki.swccg.com/wiki/Rodian); Light:
  [Ishi Tib](https://wiki.swccg.com/wiki/Ishi_Tib), [Kitonak](https://wiki.swccg.com/wiki/Kitonak),
  [Max Rebo](https://wiki.swccg.com/wiki/Max_Rebo) (Ortolan), [Snivvian](https://wiki.swccg.com/wiki/Snivvian),
  [Chadra-Fan](https://wiki.swccg.com/wiki/Chadra-Fan), [Ithorian](https://wiki.swccg.com/wiki/Ithorian),
  [Bothan Spy](https://wiki.swccg.com/wiki/Bothan_Spy) and [Jawa](https://wiki.swccg.com/wiki/Jawa).

- **Tortured Artist**: GEMP offers Zutton's -1 just before battle destiny even when the opponent cannot draw any. The
  row counts only when the opponent drew at least one battle destiny (otherwise nothing was reduced).
- **You Can Go About Your Business** also counts every other card that uses the same engine effects: for example
  [Ng'ok](https://wiki.swccg.com/wiki/Ng'ok), [I Have A Very Bad Feeling About This](https://wiki.swccg.com/wiki/I_Have_A_Very_Bad_Feeling_About_This),
  Perimeter Scan (V), Turn It Off! Turn It Off! (V), Rystall (V) and [Dioxis](https://wiki.swccg.com/wiki/Dioxis)
  ("may not battle"). Only characters count, so [Egregious Pilot Error](https://wiki.swccg.com/wiki/Egregious_Pilot_Error)
  on starships does not. [Snoova](https://wiki.swccg.com/wiki/Snoova) counts when his Vibro-Ax excludes a target; when
  he captures the target instead, nothing is excluded, so it does not count (capture rows cover that).
- **Alliance Of Many Worlds: Rebel Trooper is an Alderaanian in GEMP.** [Rebel Trooper](https://wiki.swccg.com/wiki/Rebel_Trooper)
  carries the species ALDERAANIAN in GEMP's card data, so it counts as that group there. The species rows above count
  aliens only, so it adds nothing to them.
- **Wookiees that would not deploy in the tests.** In the test table (Open format, sites Tatooine: Marketplace and
  Cloud City: Chasm Walkway) GEMP offered no deploy action for [Wookiee](https://wiki.swccg.com/wiki/Wookiee) (7_50),
  [Chewbacca](https://wiki.swccg.com/wiki/Chewbacca) (2_3) or [Chewbacca Of Kashyyyk](https://wiki.swccg.com/wiki/Chewbacca_Of_Kashyyyk)
  (8_2), with enough Force, while [Yarua](https://wiki.swccg.com/wiki/Yarua) deployed. Not investigated (outside this
  batch); the Laugh It Up, Fuzzball tests deploy Yarua. Worth a card ticket.

## Not built

None. **Bothawui** was first left out because the b05 builder thought no Bothawui site exists. That was wrong:
GEMP's `Filters.Bothawui_site` is any site that is part of the Bothawui system, and generic (◇) sites such as
[Swamp](https://wiki.swccg.com/wiki/Swamp), [Jungle](https://wiki.swccg.com/wiki/Jungle), Forest, Desert, Farm and the
Spaceport sites deploy to [Bothawui](https://wiki.swccg.com/wiki/Bothawui). [Bothawui Operative](https://wiki.swccg.com/wiki/Bothawui_Operative)
itself, while at a Bothawui site, "may deploy one site to Bothawui from Reserve Deck" once in each of your deploy phases,
and [Local Uprising](https://wiki.swccg.com/wiki/Local_Uprising_/_Liberation) deploys a planet system with one ◇ site.
Built 18 Dec 2026 as originally approved (swccg-guild/work#1702): "You have your Bothawui Operative and 2 or more Bothans
at Bothawui sites." The test plays the Operative's Reserve Deck action for real, so that path works in GEMP. Reading
of the wording: the Operative counts anywhere on table; only the Bothans must be at Bothawui sites. In practice the
Operative's own bonuses (and its site action) need it at a Bothawui site too, so most players will have it there.
