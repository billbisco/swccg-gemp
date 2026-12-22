# Batch 1 — the eight #1403 moments

Standard: [README](README.md). A batch is done when every row has a test file that meets the standard and every
question below has Bill's answer written next to it.

Status: **done.** The 3 worked examples and all 13 rows below have real-card tests. `achaudit.py` marks every
one of those ids "meets standard", with no shortcuts. The achievement suite is green (189 tests).

| # | #1403 moment | Achievement id | Who earns it | Mirror (other seat) | Real cards the test should use |
|---|---|---|---|---|---|
| 1 | 30 Battle Damage | `intensify-forward-firepower` (5) | player dealing 30+ | `ive-got-a-problem-here` (1) | **Done.** Exactly 30, and 29 for the near miss. A second battle of 30 is a second report. |
| 2 | Blew Away the Death Star | `great-shot-kid` (5) | player who blows it away | `our-moment-of-triumph` (1) | **Done.** [Attack Run](https://swccg.com/wiki/Attack_Run) (2_42). A missed run earns nothing. Blowing away the Death Star II does not count. |
| 3 | Blew Away the Main Power Generators | `the-shield-will-be-down-in-moments` (5) | Dark player | `imperial-troops-have-entered-the-base` (1) | **Done.** Hoth: Main Power Generators (1st Marker). Blowing away the Hoth system does not count. |
| 4a | Blew Away a System with Commence Primary Ignition | `the-rebels-are-there` (5) | Dark player | `no-escape-this-time` (1) | **Done.** Hoth with Commence Primary Ignition (2_130). A total of 8 does not blow it away. |
| 4b | (same) | `you-may-fire-when-ready` (5) | Dark player | `base-one-is-gone` (1) | **Done.** Yavin 4 with the same Commence Primary Ignition. |
| 4c | (same, any planet) | `fear-will-keep-the-local-systems-in-line` (3) | player who blows it away | none | **Done**: [worked example](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/ships/Achievement_fear_will_keep_the_local_systems_in_line_Tests.java) |
| 5 | Converted Luke | `it-is-your-destiny` (10) | Dark player who wins the Epic Duel | `noooooooooooo` (3) | **Done.** Cloud City Epic Duel (5_129) started by Vader's Obsession. Choosing to lose Luke instead of crossing him earns nothing. |
| 6 | Converted Vader | `you-were-right` (10) | Light player | `tell-your-sister` (3) | **Done.** Both ways: [Anakin Skywalker](https://swccg.com/wiki/Anakin_Skywalker) (9_48) and [I Can Save Him](https://swccg.com/wiki/There_Is_Good_In_Him_/_I_Can_Save_Him) (9_61). Each has a one-short destiny that does not cross him. |

That's 13 achievements to build (4c is done). A mirror gets its own file with its own near-miss test (README section 2).

## What the real-card tests found

- **Great Shot, Kid was reported twice. Fixed.** [`onBlownAway`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java)
  called both [`IconicAwards.blownAwayIconic`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/IconicAwards.java)
  and [`DeathStarAwards.from`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/DeathStarAwards.java)
  for a Death Star system. A real Attack Run then reported Great Shot, Kid and Our Moment of Triumph twice.
  Death Star systems are now awarded only by `DeathStarAwards`. Hoth, Yavin 4, and the generators still go through
  `blownAwayIconic`. The Attack Run test expects one report and passes.
- **Vader's owner does change, and the crossing awards fire.** [`crossOverCharacterOnTable`](../src/gemp-swccg-logic/src/main/java/com/gempukku/swccgo/game/state/GameState.java)
  sets the new owner before [`onCrossed`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java)
  runs. Anakin Skywalker and I Can Save Him both earn You Were Right for Light and Tell Your Sister for Dark.
- **Luke's Epic Duel awards were never reached. Fixed.** `isEpicDuel` looked at the epic-event state, which Attack
  Run and Commence Primary Ignition use. An Epic Duel is a duel. It now reads `DuelState.isEpicDuel()`. Crossing
  Luke earns It Is Your Destiny for Dark and NOOOOOOOOOOOO! for Light. Losing him instead earns neither.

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

Changed by Bill 21 Dec: `noooooooooooo` is now "Your Luke is crossed to the Dark Side." (any crossing, not only an Epic Duel). Take Your Father's Place crosses Luke when he wins its Luke/Vader duel and the destiny (+3 per card on Insignificant Rebellion) is more than 12; that also totally depletes Light's Life Force and ends the game in the same action. The watcher hears the crossing before the depletion, so the earn is stored and the in-game notice is sent while the game is still running (test: `AssertEarnedBeforeGameEnded`). The same holds for I Can Save Him crossing Vader (You Were Right, Tell Your Sister): tests now play that game to its end. Bill then ruled (21 Dec 2026) that `it-is-your-destiny` counts any crossing too: "An opponent's Luke is crossed to the Dark Side." The Dark player earns it, also before Take Your Father's Place ends the game.
