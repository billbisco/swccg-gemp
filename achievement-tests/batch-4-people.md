# Batch 4 — People

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 4 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`PeopleGroupAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/PeopleGroupAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: ready: no questions**

54 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/people`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `survival-training` (3) **Survival Training** | You make an opponent's character missing. |  |  |
| 2 | `nobody-knows-where-he-is` (1) **Nobody Knows Where He Is** | Your character is missing. |  |  |
| 3 | `no-warning` (3) **No Warning** | Your Gravel Storm loses an opponent's character. | [Gravel Storm](https://swccg.com/wiki/Gravel_Storm) |  |
| 4 | `caught-in-the-rocks` (1) **Caught In The Rocks** | Your character is lost to Gravel Storm. | [Gravel Storm](https://swccg.com/wiki/Gravel_Storm) |  |
| 5 | `ill-see-you-in-hell` (3) **I'll See You In Hell** | Your Ice Storm makes an opponent's character missing. | [Ice Storm](https://swccg.com/wiki/Ice_Storm) |  |
| 6 | `left-out-in-the-cold` (1) **Left Out In The Cold** | Your character is missing because of an Ice Storm. | [Ice Storm](https://swccg.com/wiki/Ice_Storm) |  |
| 7 | `teeth-of-the-wind` (3) **Teeth Of The Wind** | Your Sandwhirl makes an opponent's character missing. | [Sandwhirl](https://swccg.com/wiki/Sandwhirl) |  |
| 8 | `lost-in-the-jundland` (1) **Lost In The Jundland** | Your character is missing because of a Sandwhirl. | [Sandwhirl](https://swccg.com/wiki/Sandwhirl) |  |
| 9 | `eaten-by-the-snake` (3) **Eaten By The Snake** | Your Vine Snake eats an opponent's character. | [Vine Snake](https://swccg.com/wiki/Vine_Snake) |  |
| 10 | `the-host` (1) **The Host** | Your character is eaten by a Vine Snake. | [Vine Snake](https://swccg.com/wiki/Vine_Snake) |  |
| 11 | `swallowed` (3) **Swallowed** | Your creature eats an opponent's character. |  |  |
| 12 | `eaten` (1) **Eaten** | Your character is eaten by a creature. |  |  |
| 13 | `the-dragon` (5) **The Dragon** | You defeat a Krayt Dragon. | [Krayt Dragon](https://swccg.com/wiki/Krayt_Dragon) |  |
| 14 | `dragon-bones` (1) **Dragon Bones** | Your Krayt Dragon is defeated. | [Krayt Dragon](https://swccg.com/wiki/Krayt_Dragon) |  |
| 15 | `i-find-your-lack-of-faith-disturbing` (5) **I Find Your Lack Of Faith Disturbing** | Your Vader chokes a character. | [Darth Vader](https://swccg.com/wiki/Darth_Vader) |  |
| 16 | `hkk` (1) **—Hkk!** | Your character is choked by an opponent's Vader. | [Darth Vader](https://swccg.com/wiki/Darth_Vader) |  |
| 17 | `disarmed` (3) **Disarmed** | You Disarm an opponent's character. |  |  |
| 18 | `negola-dewaghi-wooldugger` (1) **Negola Dewaghi Wooldugger** | Your character is Disarmed. |  |  |
| 19 | `take-her-away` (3) **Take Her Away** | You capture an opponent's character. |  |  |
| 20 | `a-traitor` (1) **A Traitor** | Your character is captured. |  |  |
| 21 | `hes-all-yours-bounty-hunter` (5) **He's All Yours, Bounty Hunter** | A bounty on an opponent's character resolves for you. |  |  |
| 22 | `the-price-on-your-head` (1) **The Price On Your Head** | A bounty on your character resolves for an opponent. |  |  |
| 23 | `undercover` (1) **Undercover** | You put a spy Undercover. |  |  |
| 24 | `break-cover` (3) **Break Cover** | You break cover. |  |  |
| 25 | `blown-cover` (1) **Blown Cover** | Your spy's cover is broken. |  |  |
| 26 | `wookiee-strangle` (5) **Wookiee Strangle** | Your Wookiee Strangle loses an opponent's character. | [Wookiee Strangle](https://swccg.com/wiki/Wookiee_Strangle) |  |
| 27 | `three-captives` (3) **Three Captives** | You have 3 captives at once. |  | At least 3 captives at once. Near miss: 2. |
| 28 | `five-captives` (5) **Five Captives** | You have 5 captives at once. |  | At least 5. Near miss: 4. |
| 29 | `three-of-yours` (1) **Three Of Yours** | An opponent has 3 of your characters captive at once. |  |  |
| 30 | `five-of-yours` (1) **Five Of Yours** | An opponent has 5 of your characters captive at once. |  |  |
| 31 | `captive-fury` (5) **Captive Fury** | Your Captive Fury lets one of your captives battle. | [Captive Fury](https://swccg.com/wiki/Captive_Fury) |  |
| 32 | `they-rose` (1) **They Rose** | An opponent's captive battles you because of Captive Fury. | [Captive Fury](https://swccg.com/wiki/Captive_Fury) |  |
| 33 | `human-shield` (3) **Human Shield** | Your Human Shield puts a hit on a captive, or you forfeit a captive with it. | [Human Shield](https://swccg.com/wiki/Human_Shield) |  |
| 34 | `in-front` (1) **In Front** | An opponent's Human Shield turns your weapon hit onto a captive. | [Human Shield](https://swccg.com/wiki/Human_Shield) |  |
| 35 | `mindscan` (3) **Mindscan** | Your Bane Malar mindscans an opponent's character. | [Bane Malar](https://swccg.com/wiki/Bane_Malar) |  |
| 36 | `waiting-for-you` (3) **Waiting For You** | Your Greedo threatens a smuggler. | [Greedo](https://swccg.com/wiki/Greedo) |  |
| 37 | `taken-by-maul` (5) **Taken By Maul** | Your Maul captures Amidala. | [Darth Maul](https://swccg.com/wiki/Darth_Maul), [Queen Amidala](https://swccg.com/wiki/Queen_Amidala) |  |
| 38 | `amidala-captured` (1) **Amidala Captured** | Your Amidala is captured by Maul. | [Darth Maul](https://swccg.com/wiki/Darth_Maul), [Queen Amidala](https://swccg.com/wiki/Queen_Amidala) |  |
| 39 | `gone` (5) **Gone** | You place an opponent's character out of play. |  |  |
| 40 | `no-longer-on-the-table` (1) **No Longer On The Table** | Your character is placed out of play. |  |  |
| 41 | `full-power-of-the-dark-side` (1) **Unlimited Power!** | Your Force Lightning targets one of your own characters. | [Force Lightning](https://swccg.com/wiki/Force_Lightning) | Renamed **Unlimited Power!** (Bill): the joke is the Emperor zapping his own Janus Greejatus or Sim Aloo with Force Lightning. Self-target is intended. The id stays `full-power-of-the-dark-side`. Near miss: Force Lightning on an opponent's character. |
| 42 | `you-will-be-destroyed` (5) **You Will Be Destroyed** | Your Force Lightning makes an opponent's character lost. | [Force Lightning](https://swccg.com/wiki/Force_Lightning) |  |
| 43 | `i-know` (1) **I Know** | One of your characters is frozen in carbonite. | [Carbon-Freezing](https://swccg.com/wiki/Carbon-Freezing) |  |
| 44 | `there-will-be-no-bargain` (1) **There Will Be No Bargain** | Your character is eaten by Opponent's Rancor. | [Rancor](https://swccg.com/wiki/Rancor) |  |
| 45 | `oona-ah` (5) **Oona, ah! Oooh la toova!** | Opponent's Rancor is lost. | [Rancor](https://swccg.com/wiki/Rancor) |  |
| 46 | `thousand-year-lunch` (1) **Thousand-Year Lunch** | Your character is eaten by Opponent's Sarlacc. | [Sarlacc](https://swccg.com/wiki/Sarlacc) |  |
| 47 | `strangle` (3) **Strangle** | Your Strangle causes Opponent's escort to be lost. | [Strangle](https://swccg.com/wiki/Strangle) |  |
| 48 | `first-chance-to-escape` (5) **First Chance to Escape** | Your Princess Leia Organa is released. | [Princess Leia Organa](https://swccg.com/wiki/Princess_Leia_Organa) |  |
| 49 | `hes-no-good-to-me-dead` (3) **He's No Good to Me Dead** | You freeze a character in carbonite. | [Carbon-Freezing](https://swccg.com/wiki/Carbon-Freezing) |  |
| 50 | `boscka` (5) **Boscka!** | Your Rancor eats Opponent's character. | [Rancor](https://swccg.com/wiki/Rancor) |  |
| 51 | `malakili-weeps` (1) **Malakili Weeps** | Your Rancor is lost. | [Rancor](https://swccg.com/wiki/Rancor) |  |
| 52 | `all-powerful-sarlacc` (5) **All-Powerful Sarlacc** | Your Sarlacc eats Opponent's character. | [Sarlacc](https://swccg.com/wiki/Sarlacc) |  |
| 53 | `aacccck` (1) **Aacccck!** | Your escort is lost to Opponent's Strangle. | [Strangle](https://swccg.com/wiki/Strangle) |  |
| 54 | `off-the-chain` (1) **Off the Chain** | Your captive Princess Leia Organa is released. | [Princess Leia Organa](https://swccg.com/wiki/Princess_Leia_Organa) |  |
