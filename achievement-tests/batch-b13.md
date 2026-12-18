# Batch b13: TIEs and the Imperial starfighter corps (swccg-guild/work#1690, part of #1673)

Proposal: [proposals/space-and-admirals-orders.md](proposals/space-and-admirals-orders.md), section "2. TIEs and the
Imperial starfighter corps". 14 achiever rows, all built. No inverse rows: 13 rows say "none" (§3.1/§3.2), and
Scythe Squadron's inverse is the family row **Direct Hit**, which belongs to batch b15 (section 5), so it is not built here.

- Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b13.json` (group "Ships and places")
- Detection: `com.gempukku.swccgo.achievements.modules.Batch13Module` (each row at most once per player per game)
- Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b13/` (harness `TieHarness`, copied from b12's space harness)
- Engine hook (report only): `Card7_235` (Planetary Subjugation) reports card fact `planetary-subjugation|<n>` after its
  "add up to 5" `ModifyDestinyEffect` resolves, n = the amount chosen. Nothing else in the engine changed.

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| escort-formation | Escort Formation | 1 | Dark Side | `BattleEndedResult`, Dark won at a system or sector: distinct TIE model types (blueprint model types, so squadrons count by their models) among Dark's participating starships, 3+ | TIE Fighter + TIE Advanced x1 + TIE Interceptor earn; Death Star Assault Squadron (x1 + 2 TIE/ln) + TIE Interceptor earn; 2 TIE Fighters + x1 (2 models) do not |
| saber-squadron | Saber Squadron | 5 | Dark Side | on a deploy of a Saber or of a card aboard one, or a character embarking on one (`PlayCardResult` / `EmbarkedResult`): your Saber 1-4 on table, each `piloted` | DS-181-4 deployed aboard the empty Saber 4 earns; DS-181-4 aboard a TIE Scout (Saber 4 stays empty) does not |
| onyx-squadron | Onyx Squadron | 3 | Dark Side | `BattleEndedResult`, Dark won at a system or sector: all Dark's participating starships `TIE_Defender` | TIE Defender Mark I + Onyx 2 (Yorr) earn; TIE Defender + TIE Fighter do not |
| scimitar-squadron | Scimitar Squadron | 3 | Dark Side | same, all `TIE_sa` | TIE Bomber + 3 Scimitar Squadron TIEs earn; a TIE Fighter among them does not |
| long-range-scout | Long-Range Scout | 3 | Dark Side | on a deploy of a `TIE_sr`: your TIE Scouts on table, 3+ | third TIE Scout earns; a TIE Fighter beside two does not |
| onyx-leader | Onyx Leader | 3 | Dark Side | `BattleEndedResult` (not canceled, won or lost): Dark's participants include a `Yorr` and a `Jendon` | Onyx 1 (Jendon) + Onyx 2 (Yorr) battle together and earn; Yorr at another system does not |
| the-181st | The 181st | 5 | Dark Side | `BattleDestinyDrawsCompleteForPlayerResult` for Dark with 1+ uncanceled battle destiny: sum of the `TOTAL_BATTLE_DESTINY_AT_LOCATION` modifiers from your Fel at the battle location, 3+ (so only Fel versions whose text adds to total battle destiny, i.e. 9_99, count) | Fel (Saber 1) + Phennir (Saber 2) + TIE Interceptor: total destiny 1+1+3 earns; without the TIE Interceptor (+2) does not |
| stay-in-attack-formation | Stay In Attack Formation | 3 | Dark Side | `BattleEndedResult`, Dark won: a participating `Vaders_Custom_TIE` that passes `hasPiloting(Vader)` (permanent pilots count, so Death Star Assault Squadron counts) | Vader in his Custom TIE earns; Death Star Assault Squadron earns; DS-181-4 in the Custom TIE does not |
| interceptor-strike | Interceptor Strike | 3 | Dark Side | `FiredWeaponResult` during a battle by a Dark `TIE_Interceptor`: fires per weapon per Interceptor, 2+; reset at battle start/end | TIE Cannon fired twice in one battle earns (not after the first shot); once does not; once in each of two battles does not |
| bomber-destiny | Bomber Destiny | 3 | Dark Side | card fact `planetary-subjugation|n` (hook above) with n = 5, from Dark | +5 to a TIE Bomber battle destiny earns; +4 does not |
| off-the-assembly-line | Off The Assembly Line | 3 | Generic | Reworded again 18 Dec 2026 (Bill's second ruling, below): "Your squadron arrives (deployed, or by replacing starfighters)." `PlayCardResult` (deployed, any method) of your squadron (`Filters.squadron`), or `SquadronReplacementResult` of your squadron; either side; only the arriving card is looked at | Dark: Death Star Assault Squadron deployed to Wakeelmui earns; TIE Assault Squadron replaces 3 TIE Fighters and earns; Atmospheric Assault deploys TIE Assault Squadron without replacement and earns. Light: Y-wing Assault Squadron replaces 3 Y-wings at Yavin 4 and earns. Near misses: a TIE Fighter deploy, an X-wing deploy |
| obsidian-squadron | Obsidian Squadron | 3 | Dark Side | on a deploy of a starship with the Obsidian Squadron keyword: your such starships on table, 3+ | Obsidian 7 + Obsidian 8 + Obsidian Squadron TIE earn; a TIE Fighter as the third does not |
| scythe-squadron | Scythe Squadron | 3 | Dark Side | `HitResult` in the firing player's own move phase where the card firing the weapon is Scythe 1 or Scythe 3 and the target is an opponent's starship; earned when that starship's `LostCardFromTableResult` follows in the same move phase | Scythe 3 (Hebsly) TIE Cannon destiny 5 hits and loses the X-wing; destiny 1 misses and does not |
| ace-pilot | Ace Pilot | 3 | Generic | `PlayCardResult` (deployed) of Legendary Starfighter or Pride Of The Empire attached to your `starfighter` | Light: Legendary Starfighter on its X-wing; Dark: Pride Of The Empire (7_236) on its TIE Interceptor; near miss: the Virtual Pride Of The Empire (211_9) on a pilot |

Tests: 49 in `achievements/b13` (14 files, each with the catalog row, earned for the right seat only, and a near miss).

## Not built

None.

## Notes for Bill (GEMP behaviour found while testing; nothing changed)

- **TIE Assault Squadron and Sienar Fleet Systems (ruled 18 Dec 2026).** In GEMP, [TIE Assault Squadron](https://wiki.swccg.com/wiki/TIE_Assault_Squadron)
  ("Replaces 3 TIE/lns at one location") comes into play through the "Replace cards" action (squadron replacement),
  which does not count as deploying, so [Sienar Fleet Systems](https://wiki.swccg.com/wiki/Sienar_Fleet_Systems) ("Each
  time you deploy a TIE, retrieve 1 Force (or 3 if a TIE squadron)") does not retrieve for it, and the old row ("You
  retrieve 3 Force with Sienar Fleet Systems by deploying a TIE squadron.") could only be earned with
  [Death Star Assault Squadron](https://wiki.swccg.com/wiki/Death_Star_Assault_Squadron). Bill (swccg-guild/work#1702):
  count replacement too ("that makes it easier to use and achieve"); squadrons can also deploy directly with
  [Atmospheric Assault](https://wiki.swccg.com/wiki/Atmospheric_Assault) ("deploy one TIE Assault Squadron for free (no
  replacement is necessary)"), Virtual cards that let your TIE Assault Squadron deploy without replacement, and the
  Legacy Dantooine card ("your squadrons may deploy without replacement"). First rewording: "Your TIE squadron arrives
  (deployed or by replacing TIEs) while your Sienar Fleet Systems is on table."
  Second ruling (Bill, 18 Dec 2026): replacing is not deploying (rulebook: "Replacement is not deployment"), so Sienar
  Fleet Systems retrieving nothing on a replacement is correct GEMP behaviour and stays. But the achievement should be
  easy to earn and encourage squadrons in decks, on both sides: the row is now Generic, "Your squadron arrives (deployed,
  or by replacing starfighters).", with no Sienar Fleet Systems requirement. Light earns it with e.g.
  [Y-wing Assault Squadron](https://wiki.swccg.com/wiki/Y-wing_Assault_Squadron),
  [X-wing Assault Squadron](https://wiki.swccg.com/wiki/X-wing_Assault_Squadron) or
  [B-wing Attack Squadron](https://wiki.swccg.com/wiki/B-wing_Attack_Squadron). No card behaviour changed.
- **Kashyyyk (2_64) needs ability 6 for Dark.** Its Dark Side text ("Total ability of 6 or more required for you to draw
  battle destiny here") is why the 181st test at Kashyyyk draws two destinies with the TIE Interceptor (ability 6) and
  only Phennir's "if not able to otherwise" draw without it. The Bomber Destiny test battles at Tatooine instead.
- **Planetary Subjugation hook.** The fact is reported after the destiny modification runs, including the rare case where
  another card stops the destiny from being modified (the +5 was still chosen).
