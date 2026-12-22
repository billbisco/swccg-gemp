# Batch 3 — Reach and Game

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 3 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`ReachAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/ReachAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: done.** All 10 rows have real-card tests. `achaudit.py` marks every one of these ids "meets standard", with no shortcuts.

10 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/reach (Reach) and game (Game)`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `twenty-power` (5) **Twenty Power** | You have a character with power 20 or more. |  | **Done.** Hem Dazon at 20 power, and 19. Brainiac at 20, and 19. |
| 2 | `landspeed-3` (3) **Landspeed 3** | You have a character with landspeed 3 or more. |  | **Done.** Landspeed 3 earns. Landspeed 2 does not. The check is 3 or more. |
| 3 | `tourist` (3) **Tourist** | One of your characters is at 4 or more different systems in one turn. |  | **Retired** 21 Dec 2026. The old moment no longer earns it. |
| 4 | `tallon-roll` (3) **Tallon Roll** | Your Tallon Roll is successful. | [Tallon Roll](https://swccg.com/wiki/Tallon_Roll) | **Done.** A successful roll earns it. A failed destiny draw does not. |
| 5 | `right-behind-you` (1) **Right Behind You** | An opponent's Tallon Roll is successful against you. | [Tallon Roll](https://swccg.com/wiki/Tallon_Roll) | **Done.** The player who lost the starfighter earns it. A failed roll earns nothing. |
| 6 | `super-trample` (5) **Super Trample** | You Trample a Jedi. | [Trample](https://swccg.com/wiki/Trample) | **Done.** Trample on Obi-Wan earns it. Trample on a Rebel Trooper does not. |
| 7 | `only-a-master-of-evil` (3) **Only A Master Of Evil** | Your Obi-Wan wins a duel. | [Obi-Wan Kenobi](https://swccg.com/wiki/Obi-Wan_Kenobi) | **Done.** Obi-Wan wins The Circle Is Now Complete with his lightsaber. Without it, he loses and nobody earns it. |
| 8 | `shell-hold-together` (5) **She'll Hold Together** | You win the game with only 1 Life Force. |  | **Done.** Win at exactly 1 earns it. Win at 2 does not. A concession at 1 earns it. |
| 9 | `that-is-why-you-fail` (1) **That Is Why You Fail** | You lose the game to an opponent with only 1 Life Force. |  | **Done.** The loser earns it when the winner has exactly 1, including a concession. A winner at 2 earns nothing. |
| 10 | `ten-games` (3) **Ten Games** | You finish 10 or more games in a season. |  | **Done.** 10 PLAYED pairings earn it. 9 do not. 9 played and 1 forfeit do not. |
| 11 | `imperial-walkers-on-the-north-ridge` (1) **Imperial Walkers On The North Ridge** | Your Jedi is Trampled by an opponent. | [Trample](https://wiki.swccg.com/wiki/Trample), [Obi-Wan Kenobi](https://wiki.swccg.com/wiki/Obi-Wan_Kenobi) | **Done.** Inverse row of `super-trample` (second pass). Near miss: a Rebel Trooper (not a Jedi) Trampled. |

## What the tests found

- **Landspeed 3** is 3 or more. The catalog, the watcher, and the Achievements wiki row all say that.
- **She'll Hold Together** and **That Is Why You Fail** are awarded when the game ends. Life Force is Reserve Deck + Force Pile + Used Pile, exactly 1. Any win counts.
- **Ten Games** is awarded from the season count in `GameRecorder`, on the 10th PLAYED pairing. A forfeit is not a finished game.

## Bill's answers (14 Dec 2026)

3. **Life Force = Reserve Deck + Force Pile + Used Pile, exactly 1, and any win counts** where the winner has only 1
   Life Force left.

Changed by Bill 21 Dec: Tourist is retired (Bill could not see how a player would set out to reach it; a hyperspeed row replaces it). The catalog row stays with `"retired": true`; the watcher's system tracking for it is removed; its tests assert that 4 systems in one turn no longer earns it.
