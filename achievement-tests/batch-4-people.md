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
| 1 | `survival-training` (3) **Survival Training** | You make an opponent's character missing. |  | Done. Ice Storm (both sides) and Sandwhirl; near miss: storm catching only your own character. |
| 2 | `nobody-knows-where-he-is` (1) **Nobody Knows Where He Is** | Your character is missing. |  | Done. Both sides; near miss: Gravel Storm makes a character lost, not missing. |
| 3 | `no-warning` (3) **No Warning** | Your Gravel Storm loses an opponent's character. | [Gravel Storm](https://swccg.com/wiki/Gravel_Storm) | Done. Gravel Storm is Dark only. Near miss: destiny = ability. |
| 4 | `caught-in-the-rocks` (1) **Caught In The Rocks** | Your character is lost to Gravel Storm. | [Gravel Storm](https://swccg.com/wiki/Gravel_Storm) | Done. Light only (Gravel Storm targets opponents and is Dark). Near miss: destiny = ability. |
| 5 | `ill-see-you-in-hell` (3) **I'll See You In Hell** | Your Ice Storm makes an opponent's character missing. | [Ice Storm](https://swccg.com/wiki/Ice_Storm) | Done. Both sides; near misses: own character only, Sandwhirl. |
| 6 | `left-out-in-the-cold` (1) **Left Out In The Cold** | Your character is missing because of an Ice Storm. | [Ice Storm](https://swccg.com/wiki/Ice_Storm) | Done. Both sides; near miss: Sandwhirl. |
| 7 | `teeth-of-the-wind` (3) **Teeth Of The Wind** | Your Sandwhirl makes an opponent's character missing. | [Sandwhirl](https://swccg.com/wiki/Sandwhirl) | Done. Both sides; near misses: own character only, Ice Storm. |
| 8 | `lost-in-the-jundland` (1) **Lost In The Jundland** | Your character is missing because of a Sandwhirl. | [Sandwhirl](https://swccg.com/wiki/Sandwhirl) | Done. Both sides; near miss: Ice Storm. |
| 9 | `eaten-by-the-snake` (3) **Eaten By The Snake** | Your Vine Snake eats an opponent's character. | [Vine Snake](https://swccg.com/wiki/Vine_Snake) | Done. Both Vine Snakes; snake starts attached (setup). Near misses: destiny = ability, own host, Rancor. |
| 10 | `the-host` (1) **The Host** | Your character is eaten by a Vine Snake. | [Vine Snake](https://swccg.com/wiki/Vine_Snake) | Done. Both sides; near misses: survives, Rancor. |
| 11 | `swallowed` (3) **Swallowed** | Your creature eats an opponent's character. |  | Done. Dark Rancor attack, Light Vine Snake; near miss: creature eats its owner's character. |
| 12 | `eaten` (1) **Eaten** | Your character is eaten by a creature. |  | Done. Both sides; near miss: host survives. |
| 13 | `the-dragon` (5) **The Dragon** | You defeat a Krayt Dragon. | [Krayt Dragon](https://swccg.com/wiki/Krayt_Dragon) | Done. Light attacks the Krayt Dragon (Dark only). Near misses: attack falls short, Rancor defeated. |
| 14 | `dragon-bones` (1) **Dragon Bones** | Your Krayt Dragon is defeated. | [Krayt Dragon](https://swccg.com/wiki/Krayt_Dragon) | Done. Near misses: Dragon survives, Rancor defeated. |
| 15 | `i-find-your-lack-of-faith-disturbing` (5) **I Find Your Lack Of Faith Disturbing** | Your Darth Vader, Dark Lord Of The Sith chokes an opponent's character. | [Darth Vader](https://swccg.com/wiki/Darth_Vader) | Done. Darth Vader, Dark Lord Of The Sith (7_175), Dark only. Near miss: destiny = ability. |
| 16 | `hkk` (1) **—Hkk!** | Your character is choked by an opponent's Darth Vader, Dark Lord Of The Sith. | [Darth Vader](https://swccg.com/wiki/Darth_Vader) | Done. Near miss: failed choke. |
| 17 | `disarmed` (3) **Disarmed** | You Disarm an opponent's character. |  | Done. Both Disarmed cards (1_214, 1_048). Near miss: the Disarmed side. |
| 18 | `negola-dewaghi-wooldugger` (1) **Negola Dewaghi Wooldugger** | Your character is Disarmed. |  | Done. Both sides. |
| 19 | `take-her-away` (3) **Take Her Away** | You capture an opponent's character. |  | Done. We Have A Prisoner (Vader seizes) and Maul/Amidala; near miss: forfeit without capture. Only Dark captures with these cards. |
| 20 | `a-traitor` (1) **A Traitor** | Your character is captured. |  | Done. Near miss: forfeited, not captured. |
| 21 | `hes-all-yours-bounty-hunter` (5) **He's All Yours, Bounty Hunter** | A bounty on an opponent's character resolves for you. |  | Done. Bounty on Leia, captured by We Have A Prisoner, seized by Boba Fett, delivered to the Dungeon (retrieve 9 + Dungeon 2). **Code fix:** it was reported once per Force card retrieved (9 times); now once per bounty. Near miss: no Bounty. |
| 22 | `the-price-on-your-head` (1) **The Price On Your Head** | A bounty on your character resolves for an opponent. |  | Done. Same game; near miss: no Bounty. |
| 23 | `undercover` (1) **Undercover** | You put a spy Undercover. |  | Done. Both Undercover cards. Near miss: breaking cover does not earn it again. |
| 24 | `break-cover` (3) **Break Cover** | Your spy breaks cover. |  | Done. Both sides; near miss: Pol Treidum breaks it for you. |
| 25 | `blown-cover` (1) **Blown Cover** | Your spy's cover is broken by an opponent. |  | Done. Pol Treidum (destiny = ability) and Hutt Smooch. **Code fix:** a capture of an undercover spy (Hutt Smooch: "cover is broken") broke cover silently and never earned this; the watcher now treats it as a blown cover. Near misses: destiny one off, breaking your own cover. |
| 26 | `wookiee-strangle` (3) **Wookiee Strangle** | Your Wookiee Strangle loses an opponent's character. | [Wookiee Strangle](https://swccg.com/wiki/Wookiee_Strangle) | Done. Light only (card is Light). Near miss: tied totals. |
| 27 | `three-captives` (3) **Three Captives** | You have 3 captives at once. |  | At least 3 captives at once. Done. Earlier captives put in place with CaptureCardWith; the last capture is real. Near miss: 2. Five at once also earns it. |
| 28 | `five-captives` (5) **Five Captives** | You have 5 captives at once. |  | At least 5. Done. Near miss: 4. |
| 29 | `three-of-yours` (1) **Three Of Yours** | An opponent has 3 of your characters captive at once. |  | Done. Near miss: 2. |
| 30 | `five-of-yours` (1) **Five Of Yours** | An opponent has 5 of your characters captive at once. |  | Done. Near miss: 4. |
| 31 | `captive-fury` (5) **Captive Fury** | Your Captive Fury lets one of your captives battle. | [Captive Fury](https://swccg.com/wiki/Captive_Fury) | Done. Battle played to the end; reported once. Near miss: battling the escort without Captive Fury. |
| 32 | `they-rose` (1) **They Rose** | An opponent's captive battles you because of Captive Fury. | [Captive Fury](https://swccg.com/wiki/Captive_Fury) | Done. Near miss: no Captive Fury. |
| 33 | `human-shield` (3) **Human Shield** | Your Human Shield puts a hit on a captive, or you forfeit a captive with it. | [Human Shield](https://swccg.com/wiki/Human_Shield) | Done. Both halves (forfeit captive; hit turned onto the captive). **Code fix:** the USED half never earned: a captive that is hit is lost at once, so Human Shield's "captive is hit" check failed (Card5_145). Near miss: Dark keeps Human Shield, the escort is hit. |
| 34 | `in-front` (1) **In Front** | An opponent's Human Shield turns your weapon hit onto a captive. | [Human Shield](https://swccg.com/wiki/Human_Shield) | Done. Needs the Human Shield fix above. Near misses: forfeit half, no Human Shield. |
| 35 | `mindscan` (3) **Mindscan** | Your Bane Malar mindscans an opponent's character. | [Bane Malar](https://swccg.com/wiki/Bane_Malar) | Done. Bane Malar (6_095), Dark only. Near miss: equal ability, no mindscan offered. |
| 36 | `waiting-for-you` (3) **Waiting For You** | Your Greedo threatens an opponent's smuggler. | [Greedo](https://swccg.com/wiki/Greedo) | Done. Greedo (2_089), Dark only. Near miss: threat canceled with the Force Pile. |
| 37 | `taken-by-maul` (5) **Taken By Maul** | Your Maul captures Amidala. | [Darth Maul](https://swccg.com/wiki/Darth_Maul), [Queen Amidala](https://swccg.com/wiki/Queen_Amidala) | Done. I Will Find Them Quickly, Master. Near misses: a Stormtrooper seizes Amidala; Vader captures someone else. |
| 38 | `amidala-captured` (1) **Amidala Captured** | Your Amidala is captured by Maul. | [Darth Maul](https://swccg.com/wiki/Darth_Maul), [Queen Amidala](https://swccg.com/wiki/Queen_Amidala) | Done. Near miss: a Stormtrooper seizes her. |
| 39 | `gone` (5) **Gone** | You place an opponent's character out of play. |  | Done. The Circle Is Now Complete (Dark) and Full Of Surprises (Light). Near miss: your own Luke placed out of play. Sarlacc counts (Bill, swccg-guild/work#1666): "Anything eaten by Sarlacc is placed out of play", so a Sarlacc eating an opponent's character earns Gone for the Sarlacc's owner (the creature attack has no performing player; the watcher credits the eater). Near misses: Sarlacc eating its owner's own Stormtrooper; Rancor's eat (lost, not out of play). |
| 40 | `no-longer-on-the-table` (1) **No Longer On The Table** | Your character is placed out of play. |  | Done. Both sides; near miss: a character lost (Gravel Storm), not placed out of play. |
| 41 | `full-power-of-the-dark-side` (1) **Unlimited Power!** | Your Force Lightning targets one of your own characters. | [Force Lightning](https://swccg.com/wiki/Force_Lightning) | Renamed **Unlimited Power!** (Bill): the joke is the Emperor zapping his own Janus Greejatus or Sim Aloo with Force Lightning. Self-target is intended. The id stays `full-power-of-the-dark-side`. Done. USED and LOST halves on Janus Greejatus. **Code fix:** the LOST half targeting your own character never earned it (Card9_136). Near miss: Force Lightning on an opponent's character. |
| 42 | `you-will-be-destroyed` (5) **You Will Be Destroyed** | Your Force Lightning makes an opponent's character lost. | [Force Lightning](https://swccg.com/wiki/Force_Lightning) | Done. Near misses: destiny + 1 = defense value, losing your own Janus. |
| 43 | `i-know` (1) **I Know** | One of your characters is frozen in carbonite. | [Carbon-Freezing](https://swccg.com/wiki/Carbon-Freezing) | Done. Carbon-Freezing with Console, two Ugnaughts and Dark-controlled Carbonite Chamber (+2). Near miss: total 10. |
| 44 | `there-will-be-no-bargain` (1) **There Will Be No Bargain** | Your character is eaten by an opponent's Rancor. | [Rancor](https://swccg.com/wiki/Rancor) | Done. Near miss: Sarlacc eats instead. |
| 45 | `oona-ah` (5) **Oona, ah! Oooh la toova!** | An opponent's Rancor is lost. | [Rancor](https://swccg.com/wiki/Rancor) | Done. Light attacks and defeats the Rancor. Near misses: Rancor survives, Krayt Dragon lost. |
| 46 | `thousand-year-lunch` (1) **Thousand-Year Lunch** | Your character is eaten by an opponent's Sarlacc. | [Sarlacc](https://swccg.com/wiki/Sarlacc) | Done. Near miss: Rancor eats instead. |
| 47 | `strangle` (3) **Strangle** | Your Strangle causes an opponent's escort to be lost. | [Strangle](https://swccg.com/wiki/Strangle) | Done. Near miss: escort (Kitik) survives. |
| 48 | `first-chance-to-escape` (5) **First Chance to Escape** | Your Leia is released. | [Princess Leia Organa](https://swccg.com/wiki/Princess_Leia_Organa), [Leia Organa](https://swccg.com/wiki/Leia_Organa) | Done. Released by Strangle. **Ruling (Bill, 15 Dec 2026, swccg-guild/work#1667):** any Leia counts, i.e. every card with the Leia persona (`Filters.Leia`); wording changed from "Your Princess Leia Organa is released." Earned: Princess Leia Organa (6_032) and Leia Organa (1_017) released. Near misses: Han Solo (1_011) released, Princess Leia still captive. |
| 49 | `hes-no-good-to-me-dead` (3) **He's No Good to Me Dead** | You freeze a character in carbonite. | [Carbon-Freezing](https://swccg.com/wiki/Carbon-Freezing) | Done. Near miss: total 10. |
| 50 | `boscka` (5) **Boscka!** | Your Rancor eats an opponent's character. | [Rancor](https://swccg.com/wiki/Rancor) | Done. Near misses: Sarlacc, Vine Snake. |
| 51 | `malakili-weeps` (1) **Malakili Weeps** | Your Rancor is lost. | [Rancor](https://swccg.com/wiki/Rancor) | Done. Near misses: Rancor survives, Krayt Dragon lost. |
| 52 | `all-powerful-sarlacc` (5) **All-Powerful Sarlacc** | Your Sarlacc eats an opponent's character. | [Sarlacc](https://swccg.com/wiki/Sarlacc) | Done. Near miss: Rancor eats instead. |
| 53 | `aacccck` (1) **Aacccck!** | Your escort is lost to an opponent's Strangle. | [Strangle](https://swccg.com/wiki/Strangle) | Done. Near miss: escort survives. |
| 54 | `off-the-chain` (1) **Off the Chain** | Your captive Leia is released. | [Princess Leia Organa](https://swccg.com/wiki/Princess_Leia_Organa), [Leia Organa](https://swccg.com/wiki/Leia_Organa) | Done. Same ruling as First Chance to Escape (any Leia persona card; wording changed from "Your captive Princess Leia Organa is released."). Earned by Dark (the captor) for Princess Leia Organa and Leia Organa. Near misses: Han Solo released, Princess Leia still captive. |
