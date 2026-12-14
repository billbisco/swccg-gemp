# Batch 3 — Force

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 3 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`ForceGroupAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/ForceGroupAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: waiting on Q1 for `eight-drains` only; the other 26 rows can start now**

27 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/force`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `dont-underestimate-the-force` (3) **Don't Underestimate The Force** | You complete a Force drain of 5 or more. |  | Copy Your Powers Are Weak, Old Man: a site where the drain totals exactly 5 (icons + drain modifiers). Near miss: 4. |
| 2 | `the-power-of-the-force` (5) **The Power Of The Force** | You complete a Force drain of 6 or more. |  | Same, exactly 6. Assert 3+ and 5+ rows also earned. Near miss: 5. |
| 3 | `curse-my-metal-body` (1) **Curse My Metal Body** | An opponent completes a Force drain of 3 or more against you. |  | Mirror of the 3+ drain; already asserted in the worked example, needs its own file and near miss (2). |
| 4 | `i-felt-a-great-disturbance` (1) **I Felt A Great Disturbance** | An opponent completes a Force drain of 5 or more against you. |  |  |
| 5 | `suddenly-silenced` (1) **Suddenly Silenced** | An opponent completes a Force drain of 6 or more against you. |  |  |
| 6 | `three-locations` (1) **Three Locations** | You Force drain at 3 different locations in one turn. |  | Drain at 3 sites in one control phase. Near miss: 2. Locations counted once even if drained twice. |
| 7 | `five-locations` (3) **Five Locations** | You Force drain at 5 different locations in one turn. |  | 5 sites. Assert Three Locations too. Near miss: 4. |
| 8 | `six-locations` (5) **Six Locations** | You Force drain at 6 different locations in one turn. |  | 6 sites. Near miss: 5. |
| 9 | `drained-at-three` (1) **Drained At Three** | An opponent Force drains you at 3 different locations in one turn. |  |  |
| 10 | `drained-at-five` (1) **Drained At Five** | An opponent Force drains you at 5 different locations in one turn. |  |  |
| 11 | `drained-at-six` (1) **Drained At Six** | An opponent Force drains you at 6 different locations in one turn. |  |  |
| 12 | `not-this-fight` (3) **Not This Fight** | You cancel a battle, or you hide from a battle. |  | Two tests: a real battle-cancel card, and a hide-from-battle card. Near miss: the battle goes ahead. |
| 13 | `they-slipped-away` (1) **They Slipped Away** | An opponent cancels a battle with you, or hides from a battle with you. |  |  |
| 14 | `it-could-be-worse` (3) **It Could Be Worse** | You reduce a Force loss with It Could Be Worse. | [It Could Be Worse](https://swccg.com/wiki/It_Could_Be_Worse) |  |
| 15 | `its-worse` (3) **It's Worse** | Your It's Worse cancels It Could Be Worse, or raises Force an opponent loses from a battle. | [It's Worse](https://swccg.com/wiki/It's_Worse), [It Could Be Worse](https://swccg.com/wiki/It_Could_Be_Worse) |  |
| 16 | `it-soon-was` (1) **It Soon Was** | Opponent's It's Worse cancels your It Could Be Worse, or raises Force you lose. | [It's Worse](https://swccg.com/wiki/It's_Worse), [It Could Be Worse](https://swccg.com/wiki/It_Could_Be_Worse) |  |
| 17 | `millions-of-voices` (5) **Millions Of Voices** | Your A Disturbance In The Force or your A Tremor In The Force resolves. | [A Disturbance In The Force](https://swccg.com/wiki/A_Disturbance_In_The_Force), [A Tremor In The Force](https://swccg.com/wiki/A_Tremor_In_The_Force) |  |
| 18 | `never-for-attack` (5) **Never For Attack** | Your Knowledge And Defense resolves. | [Knowledge And Defense](https://swccg.com/wiki/Knowledge_And_Defense) |  |
| 19 | `the-dark-side-are-they` (5) **The Dark Side Are They** | Your Anger, Fear, Aggression resolves. | [Anger, Fear, Aggression](https://swccg.com/wiki/Anger,_Fear,_Aggression) |  |
| 20 | `consume-you-it-will` (1) **Consume You It Will** | Opponent's Anger, Fear, Aggression resolves against you. | [Anger, Fear, Aggression](https://swccg.com/wiki/Anger,_Fear,_Aggression) |  |
| 21 | `numbers` (5) **Numbers** | Opponent loses Force to your Never Tell Me The Odds or your 3,720 To 1. | [Never Tell Me The Odds](https://swccg.com/wiki/Never_Tell_Me_The_Odds), [3,720 To 1](https://swccg.com/wiki/3,720_To_1) |  |
| 22 | `the-possibility` (1) **The Possibility** | You lose Force to Never Tell Me The Odds or 3,720 To 1. | [Never Tell Me The Odds](https://swccg.com/wiki/Never_Tell_Me_The_Odds), [3,720 To 1](https://swccg.com/wiki/3,720_To_1) |  |
| 23 | `lost-in-the-shuffle` (3) **Lost In The Shuffle** | You cancel an opponent's insert card. |  | Cancel an opponent's insert card with a real card. Near miss: your own insert card. |
| 24 | `it-never-fired` (1) **It Never Fired** | Your insert card is canceled. |  |  |
| 25 | `atrocity` (3) **Atrocity** | An opponent loses Force to your Imperial Atrocity or your Imperial Propaganda. | [Imperial Atrocity](https://swccg.com/wiki/Imperial_Atrocity), [Imperial Propaganda](https://swccg.com/wiki/Imperial_Propaganda) |  |
| 26 | `the-broadcast` (1) **The Broadcast** | You lose Force to an opponent's Imperial Atrocity or Imperial Propaganda. | [Imperial Atrocity](https://swccg.com/wiki/Imperial_Atrocity), [Imperial Propaganda](https://swccg.com/wiki/Imperial_Propaganda) |  |
| 27 | `eight-drains` (5) **Eight Drains** | You cancel more than 8 Force drains in one game. |  | Real Force-drain cancels in one game; see Q1 for 8 vs 9. |

## Questions for Bill

1. **Eight Drains: 8, or more than 8?** The wording says "You cancel *more than* 8 Force drains in one game", and the code
   matches (9 or more, [`ReachAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/ReachAwards.java)), but the name is *Eight* Drains. Should 8 cancels earn it?

