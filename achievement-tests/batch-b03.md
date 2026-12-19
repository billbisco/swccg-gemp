# Batch b03: Jabba's court and the Audience Chamber, first half

Ticket swccg-guild/work#1680 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
section "Jabba's court and the Audience Chamber", achiever rows 1 to 20 in table order: **Favor Of The Court** to
**Poison Stinger** (last row taken: Poison Stinger; batch b04 starts at row 21, **Monoc**). None of these 20 rows has an
inverse row. Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b03.json` (group People).
Detection: `com.gempukku.swccgo.achievements.modules.Batch03Module`. Tests:
`src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b03/` (shared table: `B03Table`, which adds
Light's Jabba's Palace: Audience Chamber to the default sites). Every row is earned at most once per player per game.

Board rows are checked only when one of the player's characters (or a Sai'torr Kal Fas) is deployed or finishes a move,
and only for that card's owner; the check returns at once unless one of the player's characters is at the Audience
Chamber. "At the Audience Chamber" = at a site titled Jabba's Palace: Audience Chamber (either side's). "On table" = an
active character of that player anywhere. Leaders are matched by title (Bossk by persona, so Bossk With Mortar Gun
counts too); groups by species, except musicians (keyword) and moisture farmers (the Moisture Farmer card).

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| favor-of-the-court | Favor Of The Court | 5 | Generic | Board check over the 24 (leader, group) pairs: 3 or more leaders of yours at the Audience Chamber, each with 1 or more other characters of its group of yours on table. Pairs: the 17 leader rows below plus Momaw Nadon (Ithorians), Ponda Baba (Aqualish), Ardon "Vapor" Crell (Moisture Farmers), Kalit and Wittin (Jawas), Max Rebo and Greeata (musicians). | 5: catalog; Light (Kabe, Momaw Nadon, Droopy: the Kitonak deployed last); Dark (Myo, Ephant Mon, Bossk: the Trandoshan deployed last); near misses: third leader at another site, third leader with no group member |
| juri-juice | Juri Juice | 3 | Light Side | Board check: Kabe at the Audience Chamber, 2 or more other Chadra-Fans. | 4: catalog; 2nd Chadra-Fan deployed; near misses: Kabe at Marketplace, 1 Chadra-Fan + Rebel Trooper |
| dangerous-predator | Dangerous Predator | 3 | Light Side | Board check: Dice Ibegon, 2 or more other Florn Lamproids. | 4: as Juri Juice |
| from-byss | From Byss | 3 | Dark Side | Board check: Myo, 2 or more other Abyssins. | 4: as Juri Juice (near miss with a Stormtrooper) |
| gun-runners | Gun Runners | 3 | Dark Side | Board check: Ephant Mon, 2 or more other Chevins. | 4 |
| in-league-with-lady-valarian | In League With Lady Valarian | 3 | Dark Side | Board check: J'Quille, 2 or more other Whiphids. | 4 |
| regarded-as-whiners | Regarded As Whiners | 3 | Dark Side | Board check: Pote Snitkin, 2 or more other Skrillings. | 4 |
| raid-instigator | Raid Instigator | 3 | Dark Side | Board check: Taym Dren-garen, 2 or more Tusken Raiders. | 4 |
| the-success-of-bossk | The Success Of Bossk | 3 | Dark Side | Board check: any Bossk persona character, 2 or more other Trandoshans. | 4 |
| combat-expert | Combat Expert | 3 | Light Side | Board check: Garon Nas Tal, 2 or more other characters that are Saurins or have Sai'torr Kal Fas attached (`Filters.trainedBy`). Also checked when Sai'torr Kal Fas is deployed. | 5: as Juri Juice, plus Sai'torr Kal Fas deployed on a Rebel Trooper as the 2nd |
| mysterious-and-secretive | Mysterious And Secretive | 3 | Light Side | Board check: Saelt-Marae, 2 or more other Yarkora. | 4 |
| rebel-courier | Rebel Courier | 3 | Light Side | Board check: Tanus Spijek, 2 or more other Elom. | 4 |
| hates-her-job | Hates Her Job | 3 | Light Side | Board check: Shasa Tiel, 2 or more other Ishi Tibs. | 4 |
| lead-jizz-wailer | Lead Jizz Wailer | 3 | Light Side | Board check: Droopy McCool, 2 or more other Kitonaks. | 4 |
| paid-very-well-by-jabba | Paid Very Well By Jabba | 3 | Light Side | Board check: Geezum, 2 or more other Snivvians. | 4 |
| stand-guard-at-the-entrance | Stand Guard At The Entrance | 3 | Dark Side | Board check: Ortugg, 2 or more other Gamorreans. | 4 |
| notorious-sycophant | Notorious Sycophant | 3 | Dark Side | Board check: Beedo, 2 or more other Rodians. | 4 |
| spice-trader | Spice Trader | 3 | Light Side | Board check: Palejo Reshad, 2 or more other Corellians. | 4 |
| sticky-fingers | Sticky Fingers | 3 | Light Side | Kabe and Retractable Arm: `StolenResult` whose stolen weapon or device was taken from an opponent's card and is now attached to the thief's Kabe, or to the thief's R-unit droid carrying the thief's Retractable Arm (the Arm attaches the stolen card to its droid). Chadra-Fan: new card fact `steal-by` (Chadra-Fan, after the stolen weapon is in its owner's hand). | 7: catalog; Kabe steals Dark's Blaster Rifle (destiny 0 &lt; 3); Chadra-Fan steals it from Dark's hand; Retractable Arm on R2-X2 steals it (destiny 3 &gt; 2); near misses: Kabe's destiny 3 fails, Chadra-Fan declines, the Arm's destiny 2 fails |
| poison-stinger | Poison Stinger | 3 | Light Side | `HitResult` whose hitting card is Dice Ibegon and whose target is an opponent's character. | 3: catalog; stinger destiny 1 = Stormtrooper's ability (hit); near miss: destiny 2 |

Total: 20 rows, 84 tests.

## Engine hooks (report only, each null-checks the achievement listener)

- `Card6_009` Chadra-Fan: `steal-by` with the Chadra-Fan, after its 'steal' put the opponent's character weapon into
  the player's hand. `StolenResult` names no source card, and a steal from hand has no holder to read it from.

## Not built

None.

## Notes for Bill

- **Sticky Fingers** (Kabe, Retractable Arm): a 'steal' counts only when the card was taken from an opponent's card, as
  worded. Retractable Arm was added on 19 Dec 2026 (Bill: "Agreed that you should also include Retractable arm").
- **Favor Of The Court**: two leaders of one group count as two leaders (Max Rebo and Greeata, both musicians), and a
  leader can be another leader's group member (Greeata is a musician for Max Rebo and a Rodian for Beedo). The row does
  not exclude either.
- **Combat Expert**: Premiere Sai'torr Kal Fas deploys on a character; the Virtual versions deploy on table and train
  no one, so only the Premiere card adds a "character with Sai'torr Kal Fas".
