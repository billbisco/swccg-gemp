# Batch 1 — the eight #1403 moments

Standard: [README](README.md). A batch is done when every row has a test file that meets the standard and every
question below has Bill's answer written next to it.

Status: **3 worked examples done** (Got Him!, Your Powers Are Weak, Old Man, and the new Fear Will Keep the Local
Systems in Line). Bill answered every question on 14 Dec 2026 (answers at the bottom), so the 13 rows below are
ready to build.

| # | #1403 moment | Achievement id | Who earns it | Mirror (other seat) | Real cards the test should use |
|---|---|---|---|---|---|
| 1 | 30 Battle Damage | `intensify-forward-firepower` (5) | player dealing 30+ | `ive-got-a-problem-here` (1) | Copy Got Him!: enough power at one site for exactly 30, and 29 for the near miss |
| 2 | Blew Away the Death Star | `great-shot-kid` (5) | player who blows it away | `our-moment-of-triumph` (1) | Death Star system and [Attack Run](https://swccg.com/wiki/Attack_Run) (2_42) with a real starfighter: the only way it is blown away |
| 3 | Blew Away the Main Power Generators | `the-shield-will-be-down-in-moments` (5) | Dark player | `imperial-troops-have-entered-the-base` (1) | Hoth: Main Power Generators (1st Marker); near miss: blowing away the Hoth system |
| 4a | Blew Away a System with Commence Primary Ignition | `the-rebels-are-there` (5) | Dark player | `no-escape-this-time` (1) | Hoth system and Commence Primary Ignition; near miss: Hoth blown away without CPI |
| 4b | (same) | `you-may-fire-when-ready` (5) | Dark player | `base-one-is-gone` (1) | Yavin 4 system and Commence Primary Ignition |
| 4c | (same, any planet) | `fear-will-keep-the-local-systems-in-line` (3) | player who blows it away | none | **Done**: [worked example](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/ships/Achievement_fear_will_keep_the_local_systems_in_line_Tests.java) |
| 5 | Converted Luke | `it-is-your-destiny` (10) | Dark player who wins the Epic Duel | `noooooooooooo` (3) | Epic Duel, a Luke persona loses and crosses |
| 6 | Converted Vader | `you-were-right` (10) | Light player | `tell-your-sister` (3) | Two tests, one per way Vader converts: [Anakin Skywalker](https://swccg.com/wiki/Anakin_Skywalker) (Death Star II Interrupt, 9_48: when Luke is about to be lost with Vader present, destiny +6 if the Emperor is present, more than 12 crosses Vader) and [I Can Save Him](https://swccg.com/wiki/There_Is_Good_In_Him_/_I_Can_Save_Him) (9_61 flipped: Vader with Luke, destiny more than 14). Near miss: each destiny one short |

That's 13 achievements to build (4c is done). A mirror gets its own file with its own near-miss test (README section 2).

## Things the real-card tests must check, found while reading the code

- **Great Shot, Kid may be reported twice for one blow-away.** [`onBlownAway`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java)
  gives it through both [`IconicAwards.blownAwayIconic`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/IconicAwards.java)
  (title "Death Star") and [`DeathStarAwards.from`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/DeathStarAwards.java)
  (Death Star system filter). The mediator keeps one per game, so nothing is stored twice, but `AssertEarned`
  expects one report. Fix the code, not the test.
- **Vader crossing may never fire.** [`onCrossed`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java)
  checks that the *owner* of the crossed Vader is the Light Side player. If crossing changes the side but not
  the owner, You Were Right and Tell Your Sister are never earned. Only a real crossing test will tell.
- **Luke and Vader are matched by "title contains Luke / Vader".** The test should use the persona cards a
  player would really use, not only Premiere Luke and Vader.

## Bill's answers (14 Dec 2026)

1. **Formats.** Achievements are earned in any game of any format. A format only matters through which cards are
   legal in it. The format gate is gone: [`FormatLadder.allows`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/FormatLadder.java)
   is always true. Tests don't need a special format.
2. **Any system with Commence Primary Ignition.** A third, general "blow up a planet" achievement was added:
   **Fear Will Keep the Local Systems in Line**, "You blow away a planet system." (3 points, any planet system, any
   card; the Death Star systems aren't planets). Hoth and Yavin 4 keep their own rows.
3. **Converted Vader.** The main way is [Anakin Skywalker](https://swccg.com/wiki/Anakin_Skywalker). He can also be
   converted by [There Is Good In Him / I Can Save Him](https://swccg.com/wiki/There_Is_Good_In_Him_/_I_Can_Save_Him).
   Test both.
4. **Converted Luke.** Correct: only an Epic Duel.
5. **Death Star.** The Death Star is blown away only by [Attack Run](https://swccg.com/wiki/Attack_Run). The Death
   Star II has its own achievements and is blown away only by
   [That Thing's Operational](https://swccg.com/wiki/That_Thing%27s_Operational). It stays out of Great Shot, Kid.
