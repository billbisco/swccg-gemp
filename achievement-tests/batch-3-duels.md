# Batch 3 — Duels and Lightsaber Combat

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 3 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`LightsaberAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/LightsaberAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: waiting on Q2 for `maul-strikes` and `no-match-for-a-sith` only; the other 8 rows can start now**

10 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/duels`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `higher-total` (3) **Higher Total** | You win lightsaber combat. |  |  |
| 2 | `lowest-total` (1) **Lowest Total** | You lose lightsaber combat. |  |  |
| 3 | `the-difference-is-5` (5) **The Difference Is 5** | You win lightsaber combat by 5 or more, and the losing character is lost. |  | Lightsaber combat won by exactly 5 with the loser lost. Near misses: won by 4; won by 5 but the loser survives. |
| 4 | `maul-strikes` (5) **Maul Strikes** | Your Maul wins a duel. | [Darth Maul](https://swccg.com/wiki/Darth_Maul) | See Q2 (duel only, or lightsaber combat too). |
| 5 | `no-match-for-a-sith` (1) **No Match For A Sith** | Your character loses a duel to Maul. | [Darth Maul](https://swccg.com/wiki/Darth_Maul) | See Q2. |
| 6 | `the-chosen-one` (5) **The Chosen One** | Your Darth Maul's Demise places Maul out of play. | [Darth Maul's Demise](https://swccg.com/wiki/Darth_Maul's_Demise) |  |
| 7 | `more-powerful-than-you-can-imagine` (1) **More Powerful Than You Can Imagine** | Your Obi-Wan loses an Epic Duel. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Obi-Wan Kenobi](https://swccg.com/wiki/Obi-Wan_Kenobi) |  |
| 8 | `full-of-surprises` (5) **Full of Surprises** | You win an Epic Duel against Vader. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Darth Vader](https://swccg.com/wiki/Darth_Vader) |  |
| 9 | `now-i-am-the-master` (3) **Now I Am the Master** | You win an Epic Duel against Obi-Wan. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Obi-Wan Kenobi](https://swccg.com/wiki/Obi-Wan_Kenobi) |  |
| 10 | `obi-wan-has-taught-you-well` (1) **Obi-Wan Has Taught You Well** | Your Vader loses an Epic Duel. | [Epic Duel](https://swccg.com/wiki/Epic_Duel), [Darth Vader](https://swccg.com/wiki/Darth_Vader) |  |

## Questions for Bill

2. **Maul Strikes / No Match For A Sith: duels only, or lightsaber combat too?** "Your Maul wins a duel." The code counts
   only duels ([`SpecialBattleAwards.fromDuel`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/SpecialBattleAwards.java)), for any card with "Maul" in its title.
   Most of [Darth Maul](https://swccg.com/wiki/Darth_Maul)'s Episode I cards fight in *lightsaber combat*, not duels. Should
   Maul winning lightsaber combat count too?

