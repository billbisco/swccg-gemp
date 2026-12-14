# Batch 3 — Reach and Game

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 3 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`ReachAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/ReachAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: waiting on Q3 for the two Life Force rows only; the other 8 rows can start now**

10 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/reach (Reach) and game (Game)`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `twenty-power` (5) **Twenty Power** | You have a character with power 20 or more. |  | A character whose power reaches 20 (modifiers count). Near miss: 19. |
| 2 | `landspeed-3` (3) **Landspeed 3** | You have a character with landspeed 3. |  | Applied Bill's "at least" rule: landspeed 3 or more counts. Today the code needs exactly 3, so change it to >= 3. |
| 3 | `tourist` (3) **Tourist** | One of your characters is at 4 or more different systems in one turn. |  | One character at 4 systems (or their sites) in one turn by real movement. Near miss: 3. |
| 4 | `tallon-roll` (3) **Tallon Roll** | Your Tallon Roll is successful. | [Tallon Roll](https://swccg.com/wiki/Tallon_Roll) |  |
| 5 | `right-behind-you` (1) **Right Behind You** | Opponent's Tallon Roll is successful against you. | [Tallon Roll](https://swccg.com/wiki/Tallon_Roll) |  |
| 6 | `super-trample` (3) **Super Trample** | You Trample a Jedi. | [Trample](https://swccg.com/wiki/Trample) |  |
| 7 | `only-a-master-of-evil` (3) **Only A Master Of Evil** | Your Obi-Wan wins a Duel. | [Obi-Wan Kenobi](https://swccg.com/wiki/Obi-Wan_Kenobi) |  |
| 8 | `shell-hold-together` (5) **She'll Hold Together** | You win the game with only 1 Life Force. |  | NOT BUILT YET: no award code exists. Build it after Q3, at game end (GameRecorder / mediator). Test with a real game that ends. |
| 9 | `that-is-why-you-fail` (1) **That Is Why You Fail** | You lose the game to an opponent with only 1 Life Force. |  | NOT BUILT YET, mirror of She'll Hold Together. See Q3. |
| 10 | `ten-games` (3) **Ten Games** | You finish 10 or more games in a season. |  | Built in GameRecorder/SeasonGames (league season pairings; a forfeit is not a finished game). Not an engine moment: test it at service level with 10 PLAYED pairings vs 9, and 9 played + 1 forfeit. |

## Questions for Bill

3. **She'll Hold Together / That Is Why You Fail (not built yet).** "You win the game with only 1 Life Force." Two details:
   (a) Life Force = Reserve Deck + Force Pile + Used Pile when the game ends, and it must be exactly 1? (b) Does every win
   count (the opponent's Life Force running out, a concession, a timeout), or only a win where the opponent's Life
   Force ran out?

