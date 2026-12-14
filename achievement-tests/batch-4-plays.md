# Batch 4 — Plays

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 4 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`PlaysGroupAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/PlaysGroupAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: ready. All 49 rows can start (Bill answered Q4–Q6 on 14 Dec 2026).**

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
| 11 | `he-made-a-fair-move` (3) **He Made A Fair Move** | Your card makes an opponent lose 2 or more cards from hand at once. | [Monnok](https://swccg.com/wiki/Monnok), [Grimtaash](https://swccg.com/wiki/Grimtaash) | **Reworded, code needs to change** (Bill): any of your cards that makes an opponent lose 2 or more cards from hand at once, including Force lost from hand ([Fear](https://swccg.com/wiki/Fear) 4_141). Mirror of Hhhhrrrrr-ghh!: same games and tests, from the other seat. |
| 12 | `hhhhrrrrr-ghh` (1) **Hhhhrrrrr-ghh!** | An opponent's card makes you lose 2 or more cards from hand at once. | [Monnok](https://swccg.com/wiki/Monnok), [Grimtaash](https://swccg.com/wiki/Grimtaash) | **Reworded, code needs to change** (Bill): any opponent's card that makes you lose **2 or more cards from your hand at once**. Two kinds count, and detection must catch both: cards *lost from hand* (Monnok, Grimtaash, M'iiyoom Onith, Radar Scanner, Episode I cards that need 3+ copies; `LoseCardsFromHandEffect`), and *Force lost from hand* ([Fear](https://swccg.com/wiki/Fear), 4_141: "Opponent must choose to lose either 2 Force from hand or 1 Force from top of Reserve Deck"; `LoseForceFromHandEffect`). It counts even when you chose the hand option yourself. Tests: Monnok losing 2 (earns); Fear with the hand option, 2 cards (earns); near misses: Monnok losing 1, Fear with only 1 card in hand, Fear with the Reserve Deck option. |
| 13 | `lucky` (3) **Lucky** | You win a hand of sabacc. |  | Counts in a Star Wars CCG game **and** at the Sabacc game-mode tables (Bill). Test one of each. |
| 14 | `gamblers-luck` (5) **Gambler's Luck** | You win with perfect sabacc. |  | Counts in both places (Bill). |
| 15 | `wild-card` (3) **Wild Card** | You win sabacc with a clone card in your hand. |  | Counts in both places (Bill). |
| 16 | `cheater` (3) **Cheater** | You win sabacc after your Lando adds 1 to or subtracts 1 from your total. | [Lando Calrissian](https://swccg.com/wiki/Lando_Calrissian) | Counts in both places (Bill). Lando adds or subtracts 1, then you win. |
| 17 | `bad-luck` (1) **Bad Luck** | You lose a hand of sabacc. |  | Counts in both places (Bill). |
| 18 | `gamblers-folly` (1) **Gambler's Folly** | You lose to perfect sabacc. |  | Counts in both places (Bill). |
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
| 32 | `vul-tazaene-superstar` (5) **Vul Tazaene: Superstar** | You add 4 to a destiny of 4 with Vul Tazaene while Kiffex is on table. | [Vul Tazaene](https://swccg.com/wiki/Vul_Tazaene), [Kiffex](https://swccg.com/wiki/Kiffex) |  |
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
| 46 | `this-deal-is-getting-worse-all-the-time` (1) **We Had No Choice** | An opponent deploys Dark Deal on Bespin: Cloud City. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) | **Renamed "We Had No Choice"** (Bill): "An opponent deploys Dark Deal on Bespin: Cloud City." The id stays `this-deal-is-getting-worse-all-the-time`. |
| 47 | `here-goes-nothing` (5) **Here Goes Nothing** | You occupy four Bespin locations and Dark Deal is canceled. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) |  |
| 48 | `pray-i-dont-alter-it-any-further` (5) **Pray I Don't Alter It Any Further** | You deploy Dark Deal on Bespin: Cloud City. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) |  |
| 49 | `bring-my-shuttle` (1) **Bring My Shuttle** | Your Dark Deal is canceled. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) |  |

## Bill's answers (14 Dec 2026)

4. **Sabacc:** the six rows were meant to be harder inside a regular Star Wars CCG game, but since the Sabacc game mode
   uses the same terms, "it probably has to count for Sabacc Game mode in all fairness." **Both count**, as the code
   already does. Campaign achievements are a separate story.
5. **Agreed:** the Plays row is now **We Had No Choice**: "An opponent deploys Dark Deal on Bespin: Cloud City." The
   objective row keeps This Deal Is Getting Worse All The Time.
6. **Hhhhrrrrr-ghh! / He Made A Fair Move are opened up** to any card that makes 2 or more cards lost from hand at
   once: Monnok and Grimtaash, Episode I cards that need 3+ copies, M'iiyoom Onith, Radar Scanner, and
   [Fear](https://swccg.com/wiki/Fear) (Dagobah, 4_141: "Opponent must choose to lose either 2 Force from hand or 1 Force
   from top of Reserve Deck"; the hand option is 2 cards lost, unless only 1 card was in hand). "We're trying to be
   flexible and give multiple ways to get achievements."
   Wording: "An opponent's card makes you lose 2 or more cards from hand at once." / "Your card makes an opponent lose
   2 or more cards from hand at once." **Code change needed** (rows 11–12).
