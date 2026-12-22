# Batch b03: Jabba's court and the Audience Chamber, first half

Ticket swccg-guild/work#1680 (part of #1673). Rows from [proposals/characters-and-factions.md](proposals/characters-and-factions.md),
section "Jabba's court and the Audience Chamber", achiever rows 1 to 20 in table order: **Favor Of The Court** to
**Poison Stinger** (last row taken: Poison Stinger; batch b04 starts at row 21, **Monoc**). None of these 20 rows has an
inverse row. Catalog rows: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b03.json` (group People).
Detection: `com.gempukku.swccgo.achievements.modules.Batch03Module`. Tests:
`src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b03/` (shared table: `B03Table`, which adds
Light's Jabba's Palace: Audience Chamber to the default sites). Every row is earned at most once per player per game.

Board rows are checked only when one of the player's characters (or a Sai'torr Kal Fas) is deployed or finishes a move,
and only for that card's owner; after The Success Of Bossk and Favor Of The Court, the leader rows are skipped unless
one of the player's characters is at the Audience Chamber. "At the Audience Chamber" = at a site titled Jabba's Palace: Audience Chamber (either side's). "On table" = an
active character of that player anywhere. Leaders are matched by title; groups by species.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| favor-of-the-court | Favor Of The Court | 3 | Generic | Board check: 6 or more of your active characters at a Jabba's Palace: Audience Chamber. | 5: catalog; Light (6th Rebel Trooper deployed there) and Dark (6th Stormtrooper); near misses: 6th deployed to another site, 5 of yours + an opponent's character there |
| juri-juice | Juri Juice | 3 | Light Side | Board check: Kabe at the Audience Chamber, 2 or more other Chadra-Fans. | 4: catalog; 2nd Chadra-Fan deployed; near misses: Kabe at Marketplace, 1 Chadra-Fan + Rebel Trooper |
| dangerous-predator | Dangerous Predator | 3 | Light Side | Board check: Dice Ibegon, 2 or more other Florn Lamproids. | 4: as Juri Juice |
| from-byss | From Byss | 3 | Dark Side | Board check: Myo, 2 or more other Abyssins. | 4: as Juri Juice (near miss with a Stormtrooper) |
| gun-runners | Gun Runners | 3 | Dark Side | Board check: Ephant Mon, 2 or more other Chevins. | 4 |
| in-league-with-lady-valarian | In League With Lady Valarian | 3 | Dark Side | Board check: J'Quille, 2 or more other Whiphids. | 4 |
| regarded-as-whiners | Regarded As Whiners | 3 | Dark Side | Board check: Pote Snitkin, 2 or more other Skrillings. | 4 |
| raid-instigator | Raid Instigator | 3 | Dark Side | Board check: Taym Dren-garen, 2 or more Tusken Raiders. | 4 |
| the-success-of-bossk | The Success Of Bossk | 3 | Dark Side | Board check: 3 or more of your Trandoshan characters on table (Bossk is a Trandoshan); no Audience Chamber. | 4: catalog; Bossk + 2 Trandoshans at the Marketplace; 3 Trandoshans without Bossk; near miss: Bossk + 1 Trandoshan + a Stormtrooper |
| combat-expert | Combat Expert | 3 | Light Side | Board check: Garon Nas Tal at the Audience Chamber, 2 or more other characters of yours on table that are Saurins or have Sai'torr Kal Fas attached (`Filters.trainedBy`, any species). Also checked when Sai'torr Kal Fas is deployed. | 6: catalog; 2nd Saurin deployed; Bill's example both ways (Garon + 1 Saurin, Sai'torr Kal Fas deployed on a Rebel Trooper; and Garon deployed last to join them); near misses: Garon at another site, 1 Saurin + a Rebel Trooper |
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
- Changed by Bill 21 Dec 2026: Favor Of The Court is "You have 6 or more of your characters at the Audience Chamber."
  (was 3 group-boosting leaders there each with a group member; Bill: specifying leaders is unwieldy, some
  representatives aren't leaders), 3 points (was 5). The Success Of Bossk is "You have 3 or more Trandoshans on
  table." (Bossk counts as one; no Audience Chamber), section Species (was Jabba's Palace). Combat Expert reworded to
  "You have Garon Nas Tal at the Audience Chamber and 2 or more other characters on table that are Saurins or carry
  Sai'torr Kal Fas."; detection already met Bill's example (Garon at the Audience Chamber, 1 Saurin, 1 other character
  carrying Sai'torr Kal Fas), now tested in both deploy orders.
- **Combat Expert**: Premiere Sai'torr Kal Fas deploys on a character; the Virtual versions deploy on table and train
  no one, so only the Premiere card adds a "character with Sai'torr Kal Fas".
