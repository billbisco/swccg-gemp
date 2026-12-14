# Batch 4 — Plays

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 4 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`PlaysGroupAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/PlaysGroupAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: waiting on Q4–Q6 for 9 rows (sabacc, the Dark Deal row, Hhhhrrrrr-ghh!, Full Power Of The Dark Side); the other 40 can start now**

49 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/plays`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `keep-firing` (3) **Keep Firing** | You play the same Interrupt 3 times in one turn. |  | Same Interrupt 3 times in one turn (at least). Near miss: 2, or 3 different Interrupts. |
| 2 | `i-sense-something` (3) **I Sense Something** | Your Sense cancels an opponent's Interrupt. | [Sense](https://swccg.com/wiki/Sense) |  |
| 3 | `strong-influence` (3) **Strong Influence** | Your Alter cancels an opponent's Effect. | [Alter](https://swccg.com/wiki/Alter) |  |
| 4 | `the-weak-minded` (1) **The Weak-Minded** | Opponent's Sense or Alter cancels your Interrupt or your Effect. | [Sense](https://swccg.com/wiki/Sense), [Alter](https://swccg.com/wiki/Alter) |  |
| 5 | `a-presence-ive-not-felt-since` (1) **A Presence I've Not Felt Since** | Your Sense cancels an Interrupt you played. | [Sense](https://swccg.com/wiki/Sense) |  |
| 6 | `i-am-altering-the-deal` (1) **I Am Altering The Deal** | Your Alter cancels your Effect. | [Alter](https://swccg.com/wiki/Alter) |  |
| 7 | `loyal-beast` (3) **Loyal Beast** | Your Houjix or your Ghhhk cancels 10 or more battle damage. | [Houjix](https://swccg.com/wiki/Houjix), [Ghhhk](https://swccg.com/wiki/Ghhhk) |  |
| 8 | `spared` (1) **Spared** | Opponent's Houjix or Ghhhk cancels 10 or more battle damage. | [Houjix](https://swccg.com/wiki/Houjix), [Ghhhk](https://swccg.com/wiki/Ghhhk) |  |
| 9 | `i-have-a-bad-feeling-about-this` (3) **I Have A Bad Feeling About This** | You retarget a card. |  |  |
| 10 | `deflected` (1) **Deflected** | An opponent retargets your card. |  |  |
| 11 | `he-made-a-fair-move` (3) **He Made A Fair Move** | Your Monnok or your Grimtaash makes an opponent lose cards from hand. | [Monnok](https://swccg.com/wiki/Monnok), [Grimtaash](https://swccg.com/wiki/Grimtaash) |  |
| 12 | `hhhhrrrrr-ghh` (1) **Hhhhrrrrr-ghh!** | You lose the cards you have two or more of from your hand. | [Monnok](https://swccg.com/wiki/Monnok), [Grimtaash](https://swccg.com/wiki/Grimtaash) | See Q6 (wording). |
| 13 | `lucky` (3) **Lucky** | You win a hand of sabacc. |  | See Q4 (sabacc tables). |
| 14 | `gamblers-luck` (5) **Gambler's Luck** | You win with perfect sabacc. |  | See Q4. |
| 15 | `wild-card` (3) **Wild Card** | You win sabacc with a clone card in your hand. |  | See Q4. |
| 16 | `cheater` (3) **Cheater** | You win sabacc after your Lando adds 1 to or subtracts 1 from your total. | [Lando Calrissian](https://swccg.com/wiki/Lando_Calrissian) | See Q4. Lando adds or subtracts 1, then you win. |
| 17 | `bad-luck` (1) **Bad Luck** | You lose a hand of sabacc. |  | See Q4. |
| 18 | `gamblers-folly` (1) **Gambler's Folly** | You lose to perfect sabacc. |  | See Q4. |
| 19 | `the-wager` (3) **The Wager** | You win a wager. |  |  |
| 20 | `the-house` (1) **The House** | You lose a wager. |  |  |
| 21 | `incoming` (3) **Incoming** | You react to a battle, or away from a battle. |  |  |
| 22 | `they-reacted` (1) **They Reacted** | An opponent reacts to a battle with you, or away from a battle with you. |  |  |
| 23 | `full-response` (5) **Full Response** | You react to one battle with 3 or more cards. |  | At least 3 cards react to one battle. Near miss: 2. |
| 24 | `grabbed` (1) **Grabbed** | You grab a card. |  |  |
| 25 | `grabbed-from-you` (1) **Grabbed From You** | An opponent grabs one of your cards. |  |  |
| 26 | `three-grabs` (3) **Three Grabs** | You grab 3 cards in one game. |  | At least 3 grabs in one game. Near miss: 2. |
| 27 | `stolen` (3) **Stolen** | You take a card from the other side of the Force. |  |  |
| 28 | `taken` (1) **Taken** | An opponent takes one of your cards to their side. |  |  |
| 29 | `three-down` (3) **Three Down** | You have 3 face-down cards on characters and sites at the same time. |  | At least 3 face-down cards on characters and sites at once. Near miss: 2. |
| 30 | `no-one-on-board` (3) **No One On Board** | Your Scanning Crew moves a Rebel from an opponent's hand to that player's Used Pile. | [Scanning Crew](https://swccg.com/wiki/Scanning_Crew) |  |
| 31 | `vul-tazaene` (3) **Vul Tazaene** | You add 2 to a destiny of 2 with Vul Tazaene. | [Vul Tazaene](https://swccg.com/wiki/Vul_Tazaene) |  |
| 32 | `vul-tazaene-superstar` (5) **Vul Tazaene: Superstar** | You add 2 to a destiny of 2 with Vul Tazaene while Kiffex is on table. | [Vul Tazaene](https://swccg.com/wiki/Vul_Tazaene), [Kiffex](https://swccg.com/wiki/Kiffex) |  |
| 33 | `rennek` (3) **Rennek** | Your Rennek's power is 6 or more. | [Rennek](https://swccg.com/wiki/Rennek) |  |
| 34 | `that-power` (1) **That Power** | An opponent's Rennek's power is 6 or more. | [Rennek](https://swccg.com/wiki/Rennek) |  |
| 35 | `celebration` (3) **Celebration** | You deploy a celebration. |  |  |
| 36 | `their-party` (1) **Their Party** | An opponent deploys a celebration. |  |  |
| 37 | `occupation` (3) **Occupation** | You deploy an occupation. |  |  |
| 38 | `occupied` (1) **Occupied** | An opponent deploys an occupation. |  |  |
| 39 | `im-with-you-too` (5) **I'm With You Too** | That's One, Count Me In, and I'm With You Too are all on table for you. | [That's One](https://swccg.com/wiki/That's_One), [Count Me In](https://swccg.com/wiki/Count_Me_In), [I'm With You Too](https://swccg.com/wiki/I'm_With_You_Too) |  |
| 40 | `their-chain` (1) **Their Chain** | An opponent has That's One, Count Me In, and I'm With You Too all on table. | [That's One](https://swccg.com/wiki/That's_One), [Count Me In](https://swccg.com/wiki/Count_Me_In), [I'm With You Too](https://swccg.com/wiki/I'm_With_You_Too) |  |
| 41 | `shields-up` (1) **Shields Up** | You play a defensive shield. |  |  |
| 42 | `majority` (3) **Majority** | You are in a senate majority. |  |  |
| 43 | `their-majority` (1) **Their Majority** | An opponent is in a senate majority. |  |  |
| 44 | `the-council` (5) **The Council** | You have 6 Jedi Knights and Jedi Masters on table. |  | At least 6 Jedi Knights and Jedi Masters on table at once. Near miss: 5. |
| 45 | `their-council` (1) **Their Council** | An opponent has 6 Jedi Knights and Jedi Masters on table. |  |  |
| 46 | `this-deal-is-getting-worse-all-the-time` (1) **This Deal Is Getting Worse All the Time** | Dark Deal is deployed on Bespin: Cloud City. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) | See Q5 (duplicate name, missing "who"). |
| 47 | `here-goes-nothing` (5) **Here Goes Nothing** | You occupy four Bespin locations and Dark Deal is canceled. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) |  |
| 48 | `pray-i-dont-alter-it-any-further` (5) **Pray I Don't Alter It Any Further** | You deploy Dark Deal on Bespin: Cloud City. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) |  |
| 49 | `bring-my-shuttle` (1) **Bring My Shuttle** | Your Dark Deal is canceled. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) |  |

## Questions for Bill

4. **Sabacc achievements and the new Sabacc tables.** Lucky, Gambler's Luck, Wild Card, Cheater, Bad Luck and Gambler's
   Folly are earned by sabacc played inside a Star Wars CCG game. The new Sabacc tables (#89, against the AI dealer) use
   the same engine, so today a hand won at a Sabacc table earns them too. Should Sabacc-table hands count, or only
   sabacc inside a Star Wars CCG game?
5. **Two achievements are both named "This Deal Is Getting Worse All The Time".** One is in Plays (1 point: "Dark Deal is
   deployed on Bespin: Cloud City.", with no "who"; it's the opponent's side of Pray I Don't Alter It Any Further). The
   other is in Objectives (5 points: "Your This Deal Is Getting Worse All The Time flips."). Suggestion: keep the
   Objectives name (it's the card's), and rename the Plays one to **"We Had No Choice"** with the wording "An opponent
   deploys [Dark Deal](https://swccg.com/wiki/Dark_Deal) on Bespin: Cloud City." OK, or another name?
6. **Two unclear descriptions.**
   - **Hhhhrrrrr-ghh!**: "You lose the cards you have two or more of from your hand." Suggested: "An opponent's
     [Monnok](https://swccg.com/wiki/Monnok) or [Grimtaash](https://swccg.com/wiki/Grimtaash) makes you lose cards from
     hand." (It's the other side of He Made A Fair Move.) OK?
   - **Full Power Of The Dark Side**: "Your [Force Lightning](https://swccg.com/wiki/Force_Lightning) targets one of your
     characters." Is targeting your *own* character intended?

