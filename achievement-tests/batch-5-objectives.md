# Batch 5 — Objectives

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 5 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`IconicAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/IconicAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: ready: no questions. Do it last; reuse the setup helpers from batches 3–4. Each row: the objective deployed, its flip conditions met with real cards, the flip; near miss: one condition short**

36 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/objectives`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `size-matters-not` (5) **Size Matters Not** | You complete Jedi Test #5. | [Jedi Test #5](https://swccg.com/wiki/Jedi_Test_%235) |  |
| 2 | `more-dangerous-than-you-realize` (5) **More Dangerous Than You Realize** | Your Dantooine Base Operations flips. | [Dantooine Base Operations](https://swccg.com/wiki/Dantooine_Base_Operations) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Generic ◇ sites on Dantooine. |
| 3 | `systems-will-slip-through-your-fingers` (5) **Systems Will Slip Through Your Fingers** | Your Hidden Base flips. | [Hidden Base](https://swccg.com/wiki/Hidden_Base) |  |
| 4 | `liberation` (5) **Liberation** | Your Local Uprising flips. | [Local Uprising](https://swccg.com/wiki/Local_Uprising) |  |
| 5 | `save-you-it-can` (5) **Save You It Can** | Your Mind What You Have Learned flips. | [Mind What You Have Learned](https://swccg.com/wiki/Mind_What_You_Have_Learned) |  |
| 6 | `sometimes-i-amaze-even-myself` (5) **Sometimes I Amaze Even Myself** | Your Rescue The Princess flips. | [Rescue The Princess](https://swccg.com/wiki/Rescue_The_Princess) |  |
| 7 | `garrison-destroyed` (5) **Garrison Destroyed** | Your Rebel Strike Team flips. | [Rebel Strike Team](https://swccg.com/wiki/Rebel_Strike_Team) |  |
| 8 | `independent-operation` (5) **Independent Operation** | Your Quiet Mining Colony flips. | [Quiet Mining Colony](https://swccg.com/wiki/Quiet_Mining_Colony) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
| 9 | `or-be-destroyed` (5) **Or Be Destroyed** | Your You Can Either Profit By This flips. | [You Can Either Profit By This](https://swccg.com/wiki/You_Can_Either_Profit_By_This) |  |
| 10 | `i-am-a-jedi` (5) **I Am A Jedi** | You complete You Must Confront Vader. | [You Must Confront Vader](https://swccg.com/wiki/You_Must_Confront_Vader) |  |
| 11 | `i-can-save-him` (5) **I Can Save Him** | Your There Is Good In Him flips. | [There Is Good In Him](https://swccg.com/wiki/There_Is_Good_In_Him) |  |
| 12 | `one-in-a-million` (5) **One In A Million** | Your Massassi Base Operations flips. | [Massassi Base Operations](https://swccg.com/wiki/Massassi_Base_Operations) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
| 13 | `no-love-for-the-empire` (5) **No Love For The Empire** | Your Agents In The Court flips. | [Agents In The Court](https://swccg.com/wiki/Agents_In_The_Court) |  |
| 14 | `this-place-can-be-a-little-rough` (5) **This Place Can Be A Little Rough** | Your Watch Your Step flips. | [Watch Your Step](https://swccg.com/wiki/Watch_Your_Step) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
| 15 | `sanity-and-compassion` (5) **Sanity And Compassion** | Your Plead My Case To The Senate flips. | [Plead My Case To The Senate](https://swccg.com/wiki/Plead_My_Case_To_The_Senate) |  |
| 16 | `well-need-a-new-one` (5) **We'll Need A New One** | Your The Hyperdrive Generator's Gone flips. | [The Hyperdrive Generator's Gone](https://swccg.com/wiki/The_Hyperdrive_Generator's_Gone) |  |
| 17 | `duel-of-the-fates` (5) **Duel Of The Fates** | Your We'll Handle This flips. | [We'll Handle This](https://swccg.com/wiki/We'll_Handle_This) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Near miss: Maul at an exterior site. |
| 18 | `they-will-be-lost-and-confused` (5) **They Will Be Lost And Confused** | Your We Have A Plan flips. | [We Have A Plan](https://swccg.com/wiki/We_Have_A_Plan) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Near miss: Throne Room contested. |
| 19 | `must-not-become-a-jedi` (1) **Must Not Become a Jedi** | Your opponent completes Jedi Test #5. | [Jedi Test #5](https://swccg.com/wiki/Jedi_Test_%235) |  |
| 20 | `carbon-chamber-testing` (5) **Carbon Chamber Testing** | Your Carbon Chamber Testing flips. | [Carbon Chamber Testing](https://swccg.com/wiki/Carbon_Chamber_Testing) |  |
| 21 | `hunt-down-and-destroy-the-jedi` (5) **Hunt Down And Destroy The Jedi** | Your Hunt Down And Destroy The Jedi flips. | [Hunt Down And Destroy The Jedi](https://swccg.com/wiki/Hunt_Down_And_Destroy_The_Jedi) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Near miss: Luke at a battleground. |
| 22 | `imperial-occupation` (5) **Imperial Occupation** | Your Imperial Occupation flips. | [Imperial Occupation](https://swccg.com/wiki/Imperial_Occupation) |  |
| 23 | `isb-operations` (5) **ISB Operations** | Your ISB Operations flips. | [ISB Operations](https://swccg.com/wiki/ISB_Operations) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Four ISB agents (lore names ISB/Rebels). |
| 24 | `ralltiir-operations` (5) **Ralltiir Operations** | Your Ralltiir Operations flips. | [Ralltiir Operations](https://swccg.com/wiki/Ralltiir_Operations) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Generic ◇ sites on Ralltiir. |
| 25 | `endor-operations` (5) **Endor Operations** | Your Endor Operations flips. | [Endor Operations](https://swccg.com/wiki/Endor_Operations) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
| 26 | `this-deal-is-getting-worse-all-the-time-ds` (5) **This Deal Is Getting Worse All The Time** | Your This Deal Is Getting Worse All The Time flips. | [This Deal Is Getting Worse All The Time](https://swccg.com/wiki/This_Deal_Is_Getting_Worse_All_The_Time) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
| 27 | `court-of-the-vile-gangster` (5) **Court Of The Vile Gangster** | Your Court Of The Vile Gangster flips. | [Court Of The Vile Gangster](https://swccg.com/wiki/Court_Of_The_Vile_Gangster) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
| 28 | `young-fool` (1) **Young Fool** | Opponent completes You Must Confront Vader. | [You Must Confront Vader](https://swccg.com/wiki/You_Must_Confront_Vader) |  |
| 29 | `take-your-fathers-place` (5) **Take Your Father's Place** | Your Bring Him Before Me flips. | [Bring Him Before Me](https://swccg.com/wiki/Bring_Him_Before_Me) |  |
| 30 | `the-ultimate-power-in-the-universe` (5) **The Ultimate Power In The Universe** | Your Set Your Course For Alderaan flips. | [Set Your Course For Alderaan](https://swccg.com/wiki/Set_Your_Course_For_Alderaan) |  |
| 31 | `fearless-and-inventive` (5) **Fearless And Inventive** | Your My Kind Of Scum flips. | [My Kind Of Scum](https://swccg.com/wiki/My_Kind_Of_Scum) |  |
| 32 | `vengeance-of-the-dark-prince` (5) **Vengeance Of The Dark Prince** | Your Agents Of Black Sun flips. | [Agents Of Black Sun](https://swccg.com/wiki/Agents_Of_Black_Sun) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Near miss: Luke at a battleground. |
| 33 | `i-will-make-it-legal` (5) **I Will Make It Legal** | Your My Lord, Is That Legal? flips. | [My Lord, Is That Legal?](https://swccg.com/wiki/My_Lord,_Is_That_Legal%3F) |  |
| 34 | `youre-a-slave` (5) **You're A Slave?** | Your No Money, No Parts, No Deal! flips. | [No Money, No Parts, No Deal!](https://swccg.com/wiki/No_Money,_No_Parts,_No_Deal!) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
| 35 | `at-last-we-will-have-revenge` (5) **At Last We Will Have Revenge** | Your Let Them Make The First Move flips. | [Let Them Make The First Move](https://swccg.com/wiki/Let_Them_Make_The_First_Move) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. Near miss: Qui-Gon at an exterior site. |
| 36 | `in-complete-control` (5) **In Complete Control** | Your Invasion flips. | [Invasion](https://swccg.com/wiki/Invasion) | Done. Objective placed on table (startup text skipped); flips through its own text at the next phase change. |
