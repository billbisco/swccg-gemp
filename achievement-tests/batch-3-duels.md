# Batch 3 — Duels and Lightsaber Combat

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 3 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`LightsaberAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/LightsaberAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: done.** All 10 rows have real-card tests. `achaudit.py` marks every one of those ids "meets standard", with no shortcuts. Bill answered Q2 on 14 Dec 2026.

10 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/duels`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `higher-total` (3) **Higher Total** | You win lightsaber combat. |  | **Done.** Each side wins by 1. A tie earns nothing. |
| 2 | `lowest-total` (1) **Lowest Total** | You lose lightsaber combat. |  | **Done.** Each side loses by 1. A tie earns nothing. |
| 3 | `the-difference-is-5` (5) **The Difference Is 5** | You win lightsaber combat by 5 or more, and the losing character is lost. |  | **Done.** Lightsaber combat won by exactly 5 with the loser lost. Near misses: won by 4; won by 5 but the loser survives (Tarfful returns Yoda to hand). |
| 4 | `maul-strikes` (3) **Maul Strikes** | Your Maul wins a duel or lightsaber combat. | [Darth Maul](https://swccg.com/wiki/Darth_Maul) | **Done.** Duel and lightsaber combat (Bill). Near miss: a non-Maul character winning. |
| 5 | `no-match-for-a-sith` (1) **No Match For A Sith** | Your character loses a duel or lightsaber combat to Maul. | [Darth Maul](https://swccg.com/wiki/Darth_Maul) | **Done.** Duel and lightsaber combat (Bill). Near miss: a non-Maul character winning. |
| 6 | `the-chosen-one` (5) **The Chosen One** | Your Darth Maul's Demise places Maul out of play. | [Darth Maul's Demise](https://swccg.com/wiki/Darth_Maul's_Demise) | **Done.** Destiny 7 places Maul out of play. Destiny 6 leaves him on table and earns nothing. |
| 7 | `more-powerful-than-you-can-imagine` (1) **More Powerful Than You Can Imagine** | Your Obi-Wan loses an Epic Duel. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Obi-Wan Kenobi](https://swccg.com/wiki/Obi-Wan_Kenobi) | **Done.** Obi-Wan loses. Vader losing earns nothing. |
| 8 | `full-of-surprises` (3) **Full of Surprises** | You win a duel against Vader. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Darth Vader](https://swccg.com/wiki/Darth_Vader) | **Done.** Vader loses. Obi-Wan losing earns nothing. |
| 9 | `now-i-am-the-master` (3) **Now I Am the Master** | You win a duel against Obi-Wan. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Obi-Wan Kenobi](https://swccg.com/wiki/Obi-Wan_Kenobi) | **Done.** Obi-Wan loses. Vader losing earns nothing. |
| 10 | `obi-wan-has-taught-you-well` (1) **Obi-Wan Has Taught You Well** | Your Vader loses a duel. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Darth Vader](https://swccg.com/wiki/Darth_Vader) | **Done.** Vader loses. Obi-Wan losing earns nothing. |

## What the real-card tests found

- **The Difference Is 5 required the loser to be lost. Fixed.** A margin of 5 used to award it even when the losing character stayed on table. [`LightsaberAwards.from`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/LightsaberAwards.java) now takes that as a flag, and [`onLightsaber`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java) sets the flag only when the loser is in the Lost Pile or on top of it. Won by 4, and won by 5 with Tarfful saving Yoda, earn Higher Total and Lowest Total but not the blowout. Catalog wording was already "and the losing character is lost."
- **Darth Maul's Demise was never offered on an empty Lost Pile. Fixed.** The search is optional and only follows a successful destiny. [`Card13_012`](../src/gemp-swccg-cards/src/main/java/com/gempukku/swccgo/cards/set13/light/Card13_012.java) no longer requires the Lost Pile to already have a card. A destiny of 7 places Maul out of play. A destiny of 6 does not.

## Bill's answers (14 Dec 2026)

2. **Maul: both.** Maul Strikes and No Match For A Sith count a duel **or lightsaber combat**. Wording is now "Your Maul
   wins a duel or lightsaber combat." / "Your character loses a duel or lightsaber combat to Maul." Catalog, code and
   wiki all updated.

Changed by Bill 21 Dec: Full of Surprises, Now I Am the Master and Obi-Wan Has Taught You Well count any duel, the Epic Duel included (Full of Surprises 5 -> 3 points). New tests: [The Circle Is Now Complete](https://swccg.com/wiki/The_Circle_Is_Now_Complete) (1_271) plain duel, Vader beats Obi-Wan; [Take Your Father's Place](https://swccg.com/wiki/Bring_Him_Before_Me_/_Take_Your_Father%27s_Place) Luke/Vader duel, Luke wins (Vader winning is the near miss). More Powerful Than You Can Imagine and It Is Your Destiny keep "Epic Duel".
