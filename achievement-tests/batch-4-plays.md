# Batch 4 — Plays

Standard: [README](README.md) (section 5: write the game out step by step). Team skill: `shared/gemp-achievement-tests`
in billbisco/ai-team-skills. This plan can run **in parallel** with the other batch 4 plans; follow
"Working in parallel" in the README.

Already decided by Bill (don't re-ask): any game of any format earns; counts are **at least** (drawing 5 earns the 3
and 4 rows too); numbers are totals **after modifiers**. Award code: [`PlaysGroupAwards`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/PlaysGroupAwards.java), wired in
[`BattleAchievementWatcher`](../src/gemp-swccg-server/src/main/java/com/gempukku/swccgo/achievements/BattleAchievementWatcher.java).

**Status: done. All 49 rows have real-card tests in `achievements/plays` (15 Dec 2026).**

49 achievements. Each row gets its own `Achievement_<id>_Tests.java` in `achievements/plays`.

| # | Achievement id | Wording | Cards | Notes |
|---|---|---|---|---|
| 1 | `keep-firing` (3) **Keep Firing** | You play the same Interrupt 3 times in one turn. |  | Done. Three Scanning Crews in one Dark turn. Code fix: Interrupts never produced a play result, so the count was always 0; PlayInterruptAction now reports each Interrupt played. |
| 2 | `i-sense-something` (3) **I Sense Something** | Your Sense cancels an opponent's Interrupt. | [Sense](https://swccg.com/wiki/Sense) | Done. Light Sense cancels Dark Scanning Crew (destiny 2 vs Obi-Wan 5). Code fix: the Sense/Alter fact was sent as a card fact but only read as a plain fact, so none of rows 2-6 could be earned. |
| 3 | `strong-influence` (3) **Strong Influence** | Your Alter cancels an opponent's Effect. | [Alter](https://swccg.com/wiki/Alter) | Done. Light Alter cancels Presence Of The Force on table. Code fix: Alter canceling an Effect already on table is now detected (was only Effects being deployed). |
| 4 | `the-weak-minded` (1) **The Weak-Minded** | An opponent's Sense or Alter cancels your Interrupt or your Effect. | [Sense](https://swccg.com/wiki/Sense), [Alter](https://swccg.com/wiki/Alter) | Done. Sense on Dark Interrupt and Alter on Dark Effect; own-Effect Alter is the near miss. |
| 5 | `a-presence-ive-not-felt-since` (1) **A Presence I've Not Felt Since** | Your Sense cancels an Interrupt you played. | [Sense](https://swccg.com/wiki/Sense) | Done. Light Senses its own Bith Shuffle. |
| 6 | `i-am-altering-the-deal` (1) **I Am Altering The Deal** | Your Alter cancels your Effect. | [Alter](https://swccg.com/wiki/Alter) | Done. Light Alters its own Yarna d'al' Gargan. |
| 7 | `loyal-beast` (3) **Loyal Beast** | Your Houjix or your Ghhhk cancels 10 or more battle damage. | [Houjix](https://swccg.com/wiki/Houjix), [Ghhhk](https://swccg.com/wiki/Ghhhk) | Done. Houjix cancels 11 (near miss 9). Ghhhk cancels 10 (near miss 9) and the Reflections II combo Ghhhk & Those Rebels Won't Escape Us cancels 10 (#1671). Code: new fact from SatisfyAllBattleDamageEffect (amount canceled); no detector existed before. #1671: the combo cards (Ghhhk & Those Rebels Won't Escape Us, Houjix & Out Of Nowhere) carry the combined title, so the watcher now matches on the card's combo titles (`PlaysGroupAwards.beastTitle`). |
| 8 | `spared` (1) **Spared** | An opponent's Houjix or Ghhhk cancels 10 or more of your battle damage. | [Houjix](https://swccg.com/wiki/Houjix), [Ghhhk](https://swccg.com/wiki/Ghhhk) | Done. Mirror of Loyal Beast, tested with Houjix (Dark earns), Ghhhk and the Ghhhk combo card (Light earns) (#1671). |
| 9 | `i-have-a-bad-feeling-about-this` (3) **I Have A Bad Feeling About This** | You retarget a card. |  | Done. I Have A Bad Feeling About This retargets Physical Choke. Code: retarget detector added (RetargetCardBeingPlayedEffect fact + RetargetedEffectResult); none existed before. |
| 10 | `deflected` (1) **Deflected** | An opponent retargets your card. |  | Done. Mirror of row 9. |
| 11 | `he-made-a-fair-move` (3) **He Made A Fair Move** | Your card makes an opponent lose 2 or more cards from hand at once. | [Monnok](https://swccg.com/wiki/Monnok), [Grimtaash](https://swccg.com/wiki/Grimtaash) | Done. Code changed (Bill's rewording): LoseCardsFromHandEffect and hand-only Force loss (Fear) report 2+ cards at once. Monnok 2 and Fear hand option earn; near misses Monnok with no duplicates (Monnok can't make exactly 1 lost: both copies go), M'iiyoom Onith losing 1, Fear with 1 card, Fear Reserve option. **Reworded, code changed (Plays batch)** (Bill): any of your cards that makes an opponent lose 2 or more cards from hand at once, including Force lost from hand ([Fear](https://swccg.com/wiki/Fear) 4_141). Mirror of Hhhhrrrrr-ghh!: same games and tests, from the other seat. |
| 12 | `hhhhrrrrr-ghh` (1) **Hhhhrrrrr-ghh!** | An opponent's card makes you lose 2 or more cards from hand at once. | [Monnok](https://swccg.com/wiki/Monnok), [Grimtaash](https://swccg.com/wiki/Grimtaash) | Done. Mirror of row 11, same games. **Reworded, code changed (Plays batch)** (Bill): any opponent's card that makes you lose **2 or more cards from your hand at once**. Two kinds count, and detection must catch both: cards *lost from hand* (Monnok, Grimtaash, M'iiyoom Onith, Radar Scanner, Episode I cards that need 3+ copies; `LoseCardsFromHandEffect`), and *Force lost from hand* ([Fear](https://swccg.com/wiki/Fear), 4_141: "Opponent must choose to lose either 2 Force from hand or 1 Force from top of Reserve Deck"; `LoseForceFromHandEffect`). It counts even when you chose the hand option yourself. Tests: Monnok losing 2 (earns); Fear with the hand option, 2 cards (earns); near misses: Monnok losing 1, Fear with only 1 card in hand, Fear with the Reserve Deck option. |
| 13 | `lucky` (3) **Lucky** | You win a hand of sabacc. |  | Done (in-game sabacc: Jabba's Palace Sabacc). Sabacc game-mode table not tested here, see report. |
| 14 | `gamblers-luck` (5) **Gambler's Luck** | You win with perfect sabacc. |  | Done. Opening 4 + 7 = 11. |
| 15 | `wild-card` (3) **Wild Card** | You win sabacc with a clone card in your hand. |  | Done. Wolfman clones the A-wing; using the clone as a 4 is the near miss. |
| 16 | `cheater` (3) **Cheater** | You win sabacc after your Lando adds 1 to or subtracts 1 from your total. | [Lando Calrissian](https://swccg.com/wiki/Lando_Calrissian) | Done. Lando adds 1 and wins; Lando adds 1 and loses is the near miss. Code fix: Lando's flag is cleared after each sabacc win (it used to carry into later hands). |
| 17 | `bad-luck` (1) **Bad Luck** | You lose a hand of sabacc. |  | Done. Tie is the near miss. |
| 18 | `gamblers-folly` (1) **Gambler's Folly** | You lose to perfect sabacc. |  | Done. |
| 19 | `the-wager` (3) **The Wager** | You win a wager. |  | Done. Figrin D'an's wager; tie is the near miss. |
| 20 | `the-house` (1) **The House** | You lose a wager. |  | Done. |
| 21 | `incoming` (3) **Incoming** | You react to a battle, or away from a battle. |  | Done. Shistavanen Wolfman reacts from Mos Eisley. |
| 22 | `they-reacted` (1) **They Reacted** | An opponent reacts to a battle with you, or away from a battle with you. |  | Done. |
| 23 | `full-response` (5) **Full Response** | You react to one battle with 3 or more cards. |  | Done. Three Wolfmen react to one battle (near miss 2). |
| 24 | `grabbed` (1) **Grabbed** | You grab a card. |  | Done. There'll Be Hell To Pay grabs The Bith Shuffle. |
| 25 | `grabbed-from-you` (1) **Grabbed From You** | An opponent grabs one of your cards. |  | Done. Code fix: the grab fact now carries the grabbed card, so Grabbed From You goes to the card's owner (it went to the grabber's opponent even when Dark grabbed its own Interrupt). |
| 26 | `three-grabs` (3) **Grabber** | You grab 3 or more cards in one game. (renamed from Three Grabs, Bill 17 Dec) |  | Done. First grab by deploying Hell To Pay, next two stacked by its required trigger. |
| 27 | `stolen` (3) **Stolen** | You take a card from the other side of the Force. |  | Done. Weapon Levitation: Vader steals Han's Blaster. |
| 28 | `taken` (1) **Taken** | An opponent takes one of your cards to their side. |  | Done. |
| 29 | `three-down` (3) **Three Down** | You have 3 or more face-down cards on characters and/or sites at once. |  | Done. Hem Dazon, one card per Dark deploy phase. Code fix: stacked cards are not in the in-play list, so the face-down count was always 0; it now counts the cards stacked on each character and location. |
| 30 | `no-one-on-board` (3) **No One On Board** | Your Scanning Crew moves a Rebel from an opponent's hand to that player's Used Pile. | [Scanning Crew](https://swccg.com/wiki/Scanning_Crew) | Done. Code: Scanning Crew now reports moving a Rebel to the Used Pile; no detector existed before. |
| 31 | `vul-tazaene` (3) **Vul Tazaene** | You add 2 to a destiny of 2 with Vul Tazaene. | [Vul Tazaene](https://swccg.com/wiki/Vul_Tazaene) | Done. Kiffex with three starships (not doubled), destiny 2. |
| 32 | `vul-tazaene-superstar` (5) **Vul Tazaene: Superstar** | You add 4 to a destiny of 4 with Vul Tazaene while Kiffex is on table. | [Vul Tazaene](https://swccg.com/wiki/Vul_Tazaene), [Kiffex](https://swccg.com/wiki/Kiffex) | Done. Setup from the brief (Kiffex, Gold 5 + Red 3, Vul on Gold 5). |
| 33 | `rennek` (3) **Rennek** | Your Rennek's power is 6 or more. | [Rennek](https://swccg.com/wiki/Rennek) | Done. Rennek is power 1: Remote +1, Sai'torr Kal Fas +1, his own +3. Card fix: Rennek's +1 was not cumulative (text says cumulatively), so it could never pass 2. |
| 34 | `that-power` (1) **That Power** | An opponent's Rennek's power is 6 or more. | [Rennek](https://swccg.com/wiki/Rennek) | **Retired** (Bill, 18 Dec 2026, dropped: inverse row with no signature card). No longer earned; the catalog row stays flagged `"retired": true` so awards stored before then still show. Tests now prove the moment earns nothing. |
| 35 | `celebration` (3) **Celebration** | You deploy a celebration. |  | Done. Naboo Celebration. |
| 36 | `their-party` (1) **Their Party** | An opponent deploys a celebration. |  | **Retired** (Bill, 18 Dec 2026, dropped: inverse row with no signature card). No longer earned; the catalog row stays flagged `"retired": true` so awards stored before then still show. Tests now prove the moment earns nothing. |
| 37 | `occupation` (3) **Occupation** | You deploy an occupation. |  | Done. Tatooine Occupation (Naboo Occupation is lost at once without battle droids). |
| 38 | `occupied` (1) **Occupied** | An opponent deploys an occupation. |  | **Retired** (Bill, 18 Dec 2026, dropped: inverse row with no signature card). No longer earned; the catalog row stays flagged `"retired": true` so awards stored before then still show. Tests now prove the moment earns nothing. |
| 39 | `im-with-you-too` (5) **I'm With You Too** | You have That's One, Count Me In, and I'm With You Too all on table. | [That's One](https://swccg.com/wiki/That's_One), [Count Me In](https://swccg.com/wiki/Count_Me_In), [I'm With You Too](https://swccg.com/wiki/I'm_With_You_Too) | Done. I'm With You Too deployed on Luke. |
| 40 | `their-chain` (1) **Their Chain** | An opponent has That's One, Count Me In, and I'm With You Too all on table. | [That's One](https://swccg.com/wiki/That's_One), [Count Me In](https://swccg.com/wiki/Count_Me_In), [I'm With You Too](https://swccg.com/wiki/I'm_With_You_Too) | Done. |
| 41 | `shields-up` (1) **Shields Up** | You play a defensive shield. |  | Done. Shield played from An Unusual Amount Of Fear. |
| 42 | `majority` (3) **Majority** | You are in a senate majority. |  | Done. Senator Leia Organa at the Galactic Senate; outvoted by Orn Free Taa gives Dark the majority instead. |
| 43 | `their-majority` (1) **Their Majority** | An opponent is in a senate majority. |  | **Retired** (Bill, 18 Dec 2026, dropped: inverse row with no signature card). No longer earned; the catalog row stays flagged `"retired": true` so awards stored before then still show. Tests now prove the moment earns nothing. |
| 44 | `the-council` (5) **The Council** | You have 6 or more Jedi Knights and/or Jedi Masters on table (any mix). |  | Done. Ki-Adi-Mundi as the sixth Jedi; a Rebel Trooper next to five is the near miss. |
| 45 | `their-council` (1) **Their Council** | An opponent has 6 or more Jedi Knights and/or Jedi Masters on table (any mix). |  | Done. |
| 46 | `this-deal-is-getting-worse-all-the-time` (1) **We Had No Choice** | An opponent deploys Dark Deal on Bespin: Cloud City. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) | Done. Code fix: Dark Deal deploys attached, and the detector only looked at the location fields, so the deploy rows (46, 48) never fired; it now uses the card it attached to. |
| 47 | `here-goes-nothing` (5) **Here Goes Nothing** | You occupy 4 Bespin locations and Dark Deal is canceled. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) | Done. Fourth Bespin location makes Dark Deal cancel itself. |
| 48 | `pray-i-dont-alter-it-any-further` (5) **Pray I Don't Alter It Any Further** | You deploy Dark Deal on Bespin: Cloud City. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) | Done (same fix as row 46). |
| 49 | `bring-my-shuttle` (1) **Bring My Shuttle** | Your Dark Deal is canceled. | [Dark Deal](https://swccg.com/wiki/Dark_Deal) | Done. |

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

Changed by Bill 21 Dec: wording only. The Council / Their Council say "6 or more Jedi Knights and/or Jedi Masters on table (any mix)" (the count was already any mix: the test uses five Jedi Masters and Ki-Adi-Mundi, a Jedi Knight). Three Down says "3 or more face-down cards on characters and/or sites at once" (still 3; Bill asked whether it should be 4, the main session asks him).
