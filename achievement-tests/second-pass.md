# Achievements: second pass (swccg-guild/work#1672)

Every catalog row was checked against [DESIGN.md](DESIGN.md): points (§2), "it happened to you" rows (§3) and wording (§4).
No id and no name changed. Award code changed only to give the 7 new rows and to limit the two one-Life-Force rows to
Life Force wins. Tests and plan files match the new points and text.
`python3 achievement-tests/tools/achaudit.py`: 270 of 270 rows meet the standard. Achievement tests: 1,102 pass.

| | Count |
|---|---|
| Rows checked | 263 |
| Points changed | 11 |
| Wording changed | 35 (2 of them change what counts: She'll Hold Together, That Is Why You Fail) |
| Rows changed in all | 44 |
| "It happened to you" rows added | 7 (catalog now 270 rows) |
| Inverse rows with the wrong points (§3: 1, or 3 when the achiever is 10) | Young Fool, fixed to 3 once I Am A Jedi became 10. NOOOOOOOOOOOO! and Tell Your Sister are already 3 (their achievers are 10). |

## 1. Every change to an existing row

Old → **new**. "(unchanged)" means only the points changed.

| Achievement | Points | Wording | Reason | Cards |
|---|---|---|---|---|
| `expendable` Expendable | 3 → **1** | (unchanged) | forfeiting a character to attrition happens in most games with battles; now matches Eject | — |
| `it-could-be-worse` It Could Be Worse | 3 → **1** | (unchanged) | one common card, no luck needed: any Force loss lets you play it | [It Could Be Worse](https://wiki.swccg.com/wiki/It_Could_Be_Worse) |
| `millions-of-voices` Millions Of Voices | 5 → **3** | (unchanged) | one insert card that resolves when it reaches the top: deck choice plus luck | [A Disturbance In The Force](https://wiki.swccg.com/wiki/A_Disturbance_In_The_Force), [A Tremor In The Force](https://wiki.swccg.com/wiki/A_Tremor_In_The_Force) |
| `never-for-attack` Never For Attack | 5 → **3** | (unchanged) | one insert card: deck choice plus luck | [Knowledge And Defense](https://wiki.swccg.com/wiki/Knowledge_And_Defense) |
| `the-dark-side-are-they` The Dark Side Are They | 5 → **3** | (unchanged) | one insert card: deck choice plus luck | [Anger, Fear, Aggression](https://wiki.swccg.com/wiki/Anger,_Fear,_Aggression) |
| `numbers` Numbers | 5 → **3** | Opponent loses Force to your Never Tell Me The Odds or your 3,720 To 1. → **An opponent loses Force to your Never Tell Me The Odds or your 3,720 To 1.** | one insert card plus a lower destiny total: deck choice plus luck; wording; "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Never Tell Me The Odds](https://wiki.swccg.com/wiki/Never_Tell_Me_The_Odds), [3,720 To 1](https://wiki.swccg.com/wiki/3,720_To_1) |
| `wookiee-strangle` Wookiee Strangle | 5 → **3** | (unchanged) | one card plus a Wookiee present plus a destiny contest: deck choice plus luck | [Wookiee Strangle](https://wiki.swccg.com/wiki/Wookiee_Strangle) |
| `maul-strikes` Maul Strikes | 5 → **3** | (unchanged) | Maul is the usual Dark lightsaber combat character, so this is barely harder than Higher Total (3) | [Darth Maul](https://wiki.swccg.com/wiki/Darth_Maul) |
| `super-trample` Super Trample | 3 → **5** | (unchanged) | needs Trample, a piloted AT-AT or AT-ST present, and a destiny higher than a Jedi's ability (usually 7): several conditions, rarely played | [Trample](https://wiki.swccg.com/wiki/Trample) |
| `it-soon-was` It Soon Was | 1 | Opponent's It's Worse cancels your It Could Be Worse, or raises Force you lose. → **An opponent's It's Worse cancels your It Could Be Worse or raises the Force you lose from a battle.** | "an opponent's"; "from a battle", as It's Worse and the achiever row say | [It's Worse](https://wiki.swccg.com/wiki/It's_Worse), [It Could Be Worse](https://wiki.swccg.com/wiki/It_Could_Be_Worse) |
| `consume-you-it-will` Consume You It Will | 1 | Opponent's Anger, Fear, Aggression resolves against you. → **An opponent's Anger, Fear, Aggression resolves against you.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Anger, Fear, Aggression](https://wiki.swccg.com/wiki/Anger,_Fear,_Aggression) |
| `there-will-be-no-bargain` There Will Be No Bargain | 1 | Your character is eaten by Opponent's Rancor. → **Your character is eaten by an opponent's Rancor.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Rancor](https://wiki.swccg.com/wiki/Rancor) |
| `oona-ah` Oona, ah! Oooh la toova! | 5 | Opponent's Rancor is lost. → **An opponent's Rancor is lost.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Rancor](https://wiki.swccg.com/wiki/Rancor) |
| `thousand-year-lunch` Thousand-Year Lunch | 1 | Your character is eaten by Opponent's Sarlacc. → **Your character is eaten by an opponent's Sarlacc.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Sarlacc](https://wiki.swccg.com/wiki/Sarlacc) |
| `strangle` Strangle | 3 | Your Strangle causes Opponent's escort to be lost. → **Your Strangle causes an opponent's escort to be lost.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Strangle](https://wiki.swccg.com/wiki/Strangle) |
| `you-were-right` You Were Right | 10 | Opponent's Vader crosses to the Light Side. → **An opponent's Vader crosses to the Light Side.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Darth Vader](https://wiki.swccg.com/wiki/Darth_Vader) |
| `it-is-your-destiny` It Is Your Destiny | 10 | Luke loses an Epic Duel and is crossed to your side. → **An opponent's Luke loses an Epic Duel and is crossed to the Dark Side.** | "an opponent's Luke"; "the Dark Side" for "your side" (Dark-only row) | [Epic Duel](https://wiki.swccg.com/wiki/Epic_Duel), [Luke Skywalker](https://wiki.swccg.com/wiki/Luke_Skywalker) |
| `boscka` Boscka! | 5 | Your Rancor eats Opponent's character. → **Your Rancor eats an opponent's character.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Rancor](https://wiki.swccg.com/wiki/Rancor) |
| `all-powerful-sarlacc` All-Powerful Sarlacc | 5 | Your Sarlacc eats Opponent's character. → **Your Sarlacc eats an opponent's character.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Sarlacc](https://wiki.swccg.com/wiki/Sarlacc) |
| `aacccck` Aacccck! | 1 | Your escort is lost to Opponent's Strangle. → **Your escort is lost to an opponent's Strangle.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Strangle](https://wiki.swccg.com/wiki/Strangle) |
| `the-shield-will-be-down-in-moments` The Shield Will Be Down in Moments | 5 | You blow away Hoth: Main Power Generators (1st Marker). (Blowing away the Hoth system does not count.) → **You blow away Hoth: Main Power Generators (1st Marker); blowing away the Hoth system does not count.** | one sentence; exact card title | [Hoth: Main Power Generators (1st Marker)](https://wiki.swccg.com/wiki/Hoth:_Main_Power_Generators_(1st_Marker)), [Hoth](https://wiki.swccg.com/wiki/Hoth) |
| `the-shield-is-down` The Shield Is Down | 1 | Opponent blows away the Bunker. → **An opponent's Deactivate The Shield Generator blows away your Endor: Bunker.** | exact card titles; names Deactivate The Shield Generator and "your" Bunker, as the code already required | [Deactivate The Shield Generator](https://wiki.swccg.com/wiki/Deactivate_The_Shield_Generator), [Endor: Bunker](https://wiki.swccg.com/wiki/Endor:_Bunker) |
| `move-move-move` Move! Move! Move! | 5 | Your Deactivate The Shield Generator blows away the Bunker. → **Your Deactivate The Shield Generator blows away Endor: Bunker.** | exact card title | [Deactivate The Shield Generator](https://wiki.swccg.com/wiki/Deactivate_The_Shield_Generator), [Endor: Bunker](https://wiki.swccg.com/wiki/Endor:_Bunker) |
| `fully-armed-and-operational` Fully Armed and Operational | 1 | Opponent blows away your Death Star II. → **An opponent blows away your Death Star II.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Death Star II](https://wiki.swccg.com/wiki/Death_Star_II) |
| `they-all-broke-ed` They All Broke-ed | 1 | Opponent blows away your Blockade Flagship. → **An opponent blows away your Blockade Flagship.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Blockade Flagship](https://wiki.swccg.com/wiki/Blockade_Flagship) |
| `base-one-is-gone` Base One Is Gone | 1 | Yavin 4 is blown away. → **Your Yavin 4 is blown away.** | says "Your": only the owner of Yavin 4 earns it (the code already worked this way) | [Yavin 4](https://wiki.swccg.com/wiki/Yavin_4) |
| `no-escape-this-time` No Escape This Time | 1 | The Hoth system is blown away. → **Your Hoth system is blown away.** | says "Your": only the owner of the Hoth system earns it (code unchanged) | [Hoth](https://wiki.swccg.com/wiki/Hoth) |
| `imperial-troops-have-entered-the-base` Imperial Troops Have Entered the Base | 1 | Your Main Power Generators are blown away. → **Your Hoth: Main Power Generators (1st Marker) is blown away.** | exact card title; "Your" kept | [Hoth: Main Power Generators (1st Marker)](https://wiki.swccg.com/wiki/Hoth:_Main_Power_Generators_(1st_Marker)) |
| `the-weak-minded` The Weak-Minded | 1 | Opponent's Sense or Alter cancels your Interrupt or your Effect. → **An opponent's Sense or Alter cancels your Interrupt or your Effect.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Sense](https://wiki.swccg.com/wiki/Sense), [Alter](https://wiki.swccg.com/wiki/Alter) |
| `spared` Spared | 1 | Opponent's Houjix or Ghhhk cancels 10 or more battle damage. → **An opponent's Houjix or Ghhhk cancels 10 or more of your battle damage.** | "an opponent's"; says whose damage is canceled | [Houjix](https://wiki.swccg.com/wiki/Houjix), [Ghhhk](https://wiki.swccg.com/wiki/Ghhhk) |
| `must-not-become-a-jedi` Must Not Become a Jedi | 1 | Your opponent completes Jedi Test #5. → **An opponent completes Jedi Test #5.** |  | [It Is The Future You See](https://wiki.swccg.com/wiki/It_Is_The_Future_You_See) |
| `young-fool` Young Fool | 1 → **3** | Opponent completes You Must Confront Vader. → **An opponent completes You Must Confront Vader.** | "an opponent"; points raised because its achiever I Am A Jedi is now 10 (§3) | [You Must Confront Vader](https://wiki.swccg.com/wiki/You_Must_Confront_Vader) |
| `right-behind-you` Right Behind You | 1 | Opponent's Tallon Roll is successful against you. → **An opponent's Tallon Roll is successful against you.** | "an opponent" / "an opponent's" in lower case (DESIGN §4) | [Tallon Roll](https://wiki.swccg.com/wiki/Tallon_Roll) |
| `i-find-your-lack-of-faith-disturbing` I Find Your Lack Of Faith Disturbing | 5 | Your Vader chokes a character. → **Your Darth Vader, Dark Lord Of The Sith chokes an opponent's character.** | exact card title (only this Vader chokes); "an opponent's character" as the card targets | [Darth Vader, Dark Lord Of The Sith](https://wiki.swccg.com/wiki/Darth_Vader,_Dark_Lord_Of_The_Sith) |
| `hkk` —Hkk! | 1 | Your character is choked by an opponent's Vader. → **Your character is choked by an opponent's Darth Vader, Dark Lord Of The Sith.** | exact card title | [Darth Vader, Dark Lord Of The Sith](https://wiki.swccg.com/wiki/Darth_Vader,_Dark_Lord_Of_The_Sith) |
| `only-a-master-of-evil` Only A Master Of Evil | 3 | Your Obi-Wan wins a Duel. → **Your Obi-Wan wins a duel.** | game term in lower case ("duel") | [Obi-Wan Kenobi](https://wiki.swccg.com/wiki/Obi-Wan_Kenobi) |
| `im-with-you-too` I'm With You Too | 5 | That's One, Count Me In, and I'm With You Too are all on table for you. → **You have That's One, Count Me In, and I'm With You Too all on table.** | starts with "You", like other rows | [That's One](https://wiki.swccg.com/wiki/That's_One), [Count Me In](https://wiki.swccg.com/wiki/Count_Me_In), [I'm With You Too](https://wiki.swccg.com/wiki/I'm_With_You_Too) |
| `here-goes-nothing` Here Goes Nothing | 5 | You occupy four Bespin locations and Dark Deal is canceled. → **You occupy 4 Bespin locations and Dark Deal is canceled.** | digits | [Dark Deal](https://wiki.swccg.com/wiki/Dark_Deal) |
| `break-cover` Break Cover | 3 | You break cover. → **Your spy breaks cover.** | says whose spy: only your own spy breaking cover counts (code unchanged) | [Undercover](https://wiki.swccg.com/wiki/Undercover) |
| `blown-cover` Blown Cover | 1 | Your spy's cover is broken. → **Your spy's cover is broken by an opponent.** | says who: earned when an opponent breaks your spy's cover (code unchanged) | [Undercover](https://wiki.swccg.com/wiki/Undercover) |
| `waiting-for-you` Waiting For You | 3 | Your Greedo threatens a smuggler. → **Your Greedo threatens an opponent's smuggler.** | says whose smuggler, as Greedo's text does | [Greedo](https://wiki.swccg.com/wiki/Greedo) |
| `i-am-a-jedi` I Am A Jedi | 5 → **10** | (unchanged) | needs Jedi Tests #1-#5 completed first, then You Must Confront Vader: a whole game of setup, legendary (§2) | [You Must Confront Vader](https://wiki.swccg.com/wiki/You_Must_Confront_Vader) |
| `shell-hold-together` She'll Hold Together | 5 | You win the game with only 1 Life Force. → **You win the game by depleting an opponent's Life Force while you have only 1 Life Force.** | **NOT applied, waiting for Bill** — proposed: meaning changed (coordinator request): only a win by depleting Life Force counts; a concession or timeout while you sit at 1 no longer earns it. Reverses Bill's 14 Dec answer 3 in batch-3-reach-game.md; code in GameAwards.oneLifeForce | — |
| `that-is-why-you-fail` That Is Why You Fail | 1 | You lose the game to an opponent with only 1 Life Force. → **An opponent with only 1 Life Force wins the game by depleting your Life Force.** | **NOT applied, waiting for Bill** — proposed: meaning changed with She'll Hold Together: conceding to an opponent at 1 no longer earns it | — |

Rows looked at closely and left as they are:

- **Seven** (5): one battle destiny of exactly 7 after modifiers. Few cards have destiny 7, so the deck has to be built
  around high destiny plus a +1. Kept.
- **The Chosen One** (5): [Darth Maul's Demise](https://wiki.swccg.com/wiki/Darth_Maul's_Demise) needs your Episode I Jedi to beat Maul in lightsaber combat first,
  then a destiny over 6. Several conditions, rarely played. Kept.
- **I Find Your Lack Of Faith Disturbing** (5): one card ([Darth Vader, Dark Lord Of The Sith](https://wiki.swccg.com/wiki/Darth_Vader,_Dark_Lord_Of_The_Sith)) and a destiny, but
  an iconic moment, which §2 allows at 5. Kept.
- **I Sense Something / Strong Influence** (3): [Sense](https://wiki.swccg.com/wiki/Sense) and [Alter](https://wiki.swccg.com/wiki/Alter) are common, but each needs a destiny draw
  and the right target: §2's "specific card and some luck". Kept.
- **Loyal Beast** (3): [Houjix](https://wiki.swccg.com/wiki/Houjix) and [Ghhhk](https://wiki.swccg.com/wiki/Ghhhk) are in many decks, but canceling 10 or more damage needs a big lost
  battle. Kept.
- **Undercover** (1), **Rennek** (3): both one card, no luck. Undercover is the first rung under Break Cover (3);
  [Rennek](https://wiki.swccg.com/wiki/Rennek) is rarely played, which §2 says raises points. Kept.

## 2. New "it happened to you" rows

Each is worth 1, sits right after its achiever row in the catalog, is given in the same award method to the opponent of
the player who earns the achiever row, and has its own real-card test file (25 new tests in all).

| New row | Description | Achiever row | Given in | Test | Cards |
|---|---|---|---|---|---|
| `its-not-my-fault` It's Not My Fault! | An opponent cancels 8 or more of your Force drains in one game. | Eight Drains (5) | `ReachAwards.drainsCanceled` | [its-not-my-fault](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/force/Achievement_its_not_my_fault_Tests.java) | [Entrenchment](https://wiki.swccg.com/wiki/Entrenchment), [Den Of Thieves](https://wiki.swccg.com/wiki/Den_Of_Thieves) |
| `let-the-wookiee-win` Let The Wookiee Win | Your character is lost to an opponent's Wookiee Strangle. | Wookiee Strangle (3) | `PeopleMoreAwards.strangle` | [let-the-wookiee-win](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/people/Achievement_let_the_wookiee_win_Tests.java) | [Wookiee Strangle](https://wiki.swccg.com/wiki/Wookiee_Strangle), [Chewbacca](https://wiki.swccg.com/wiki/Chewbacca) |
| `going-somewhere-solo` Going Somewhere, Solo? | Your smuggler is threatened by an opponent's Greedo. | Waiting For You (3) | `PeopleMoreAwards.greedo` | [going-somewhere-solo](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/people/Achievement_going_somewhere_solo_Tests.java) | [Greedo](https://wiki.swccg.com/wiki/Greedo), [Han Solo](https://wiki.swccg.com/wiki/Han_Solo) |
| `father-please` Father, Please! | Your character is lost to an opponent's Force Lightning. | You Will Be Destroyed (5) | `PeopleMoreAwards.lightningLost` | [father-please](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/people/Achievement_father_please_Tests.java) | [Force Lightning](https://wiki.swccg.com/wiki/Force_Lightning), [Emperor Palpatine](https://wiki.swccg.com/wiki/Emperor_Palpatine) |
| `here-they-come` Here They Come! | An opponent wins a battle against you at a Bombing Run. | Bombing Run (5) | `ShipsGroupAwards.bombingRun` | [here-they-come](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/ships/Achievement_here_they_come_Tests.java) | [Bombing Run](https://wiki.swccg.com/wiki/Bombing_Run) |
| `we-have-no-weapons` We Have No Weapons | An opponent blows away a planet system. | Fear Will Keep the Local Systems in Line (3) | `IconicAwards.planetBlownAway` | [we-have-no-weapons](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/ships/Achievement_we_have_no_weapons_Tests.java) | [Commence Primary Ignition](https://wiki.swccg.com/wiki/Commence_Primary_Ignition), [Alderaan](https://wiki.swccg.com/wiki/Alderaan), [Dantooine](https://wiki.swccg.com/wiki/Dantooine) |
| `imperial-walkers-on-the-north-ridge` Imperial Walkers On The North Ridge | Your Jedi is Trampled by an opponent. | Super Trample (5) | `ReachAwards.trample` | [imperial-walkers-on-the-north-ridge](../src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/reach/Achievement_imperial_walkers_on_the_north_ridge_Tests.java) | [Trample](https://wiki.swccg.com/wiki/Trample), [Obi-Wan Kenobi](https://wiki.swccg.com/wiki/Obi-Wan_Kenobi) |

Why these seven: each achiever row is worth 3 or more, is done to the other player's characters, drains or planets,
and is set up in plain sight first (the Emperor, a Wookiee or a walker present with your character, Greedo at your
smuggler's site, Bombing Run on the site, the Death Star in orbit, 7 drains already canceled). We Have No Weapons comes
together with the Yavin 4 and Hoth rows (Base One Is Gone, No Escape This Time), the same way Fear Will Keep comes
together with You May Fire When Ready.

Achiever rows worth 3+ judged **not** to need one:

| Row | Why not (§3) |
|---|---|
| Mindscan (3) | Nothing is taken: [Bane Malar](https://wiki.swccg.com/wiki/Bane_Malar) copies power and text for one battle. |
| Picked Up (3), Forfeit Zero (3), New Order (3) | Small table effects, nothing to concede before. |
| Collapsed (5) | Superseded 17 Dec 2026: Bill reworked it to "You collapse a site." and its inverse row Cave-In was added (§5, item 5). |
| They're Lost (3), Hidden Weapons (3), Operate (3) | Covered by the family rows Blasted, A Traitor and Eject. |
| The Chosen One (5) | Covered by No Longer On The Table. |
| The Difference Is 5 (5), Maul Strikes (3) | Covered by Lowest Total and No Match For A Sith. |
| Full Response (5), Cheater (3), Wild Card (3), Gambler's Luck (5), Three Grabs (3) | Covered by They Reacted, Bad Luck, Gambler's Folly, Grabbed From You. |
| Stay On Target (3) | Covered by Our Moment of Triumph when it succeeds; the run itself takes nothing. |
| Millions Of Voices, Never For Attack (3) | Insert cards are face down: nobody sees them coming. |
| Three Battles (3), Four Battles (5), the battle destiny rows | Your own battles and draws; nothing is taken. |
| Objective flips (5, I Am A Jedi 10) | Your own objective (rule 1). See open item 2. |
| Own-board rows (In Force, The Council, Majority, Celebration, Occupation, I'm With You Too, Squadron, Docking Bay, Vul Tazaene, Rennek, Twenty Power, Landspeed 3, Tourist, location rows, Kessel Run, Rycar's Run, It's Skywalker, Three Down, Keep Firing, Ten Games) | §3 "When it does not". |

## 3. Existing inverse rows that fail the §3 rule (kept, not deleted)

| Row | Points | Fails | Reason |
|---|---|---|---|
| `im-hit` I'm Hit! | 1 | rule 3 | Its achiever, Got Him!, is worth 1. |
| `curse-my-metal-body` Curse My Metal Body | 1 | rule 3 | Its achiever, Your Powers Are Weak, Old Man, is worth 1. |
| `drained-at-three` Drained At Three | 1 | rule 3 | Its achiever, Three Locations, is worth 1. |
| `eject` Eject | 1 | rule 3 | Its achiever, Expendable, is now worth 1 (this pass). |
| `grabbed-from-you` Grabbed From You | 1 | rule 3 | Its achiever, Grabbed, is worth 1. |
| `missed-me` Missed Me | 1 | rules 1, 3 | Nothing happens to you (the shot misses); its pair Bad Aim is worth 1. |
| `their-seven` Their Seven | 1 | rule 2 | A destiny draw can't be seen coming. |
| `they-slipped-away` They Slipped Away | 1 | rule 2 | Canceling or hiding from a battle is a response. **Dropped (Bill, 18 Dec 2026).** |
| `it-soon-was` It Soon Was | 1 | rule 2 | [It's Worse](https://wiki.swccg.com/wiki/It's_Worse) is a response Interrupt. |
| `consume-you-it-will` Consume You It Will | 1 | rule 2 | [Anger, Fear, Aggression](https://wiki.swccg.com/wiki/Anger,_Fear,_Aggression) is a face-down insert. |
| `the-possibility` The Possibility | 1 | rule 2 | [Never Tell Me The Odds](https://wiki.swccg.com/wiki/Never_Tell_Me_The_Odds) and [3,720 To 1](https://wiki.swccg.com/wiki/3,720_To_1) are face-down inserts. |
| `the-weak-minded` The Weak-Minded | 1 | rule 2 | [Sense](https://wiki.swccg.com/wiki/Sense) and [Alter](https://wiki.swccg.com/wiki/Alter) are responses. |
| `spared` Spared | 1 | rule 2 | [Houjix](https://wiki.swccg.com/wiki/Houjix) and [Ghhhk](https://wiki.swccg.com/wiki/Ghhhk) are played after the battle is lost. |
| `deflected` Deflected | 1 | rule 2 | Retargeting is a response. |
| `in-front` In Front | 1 | rule 2 | [Human Shield](https://wiki.swccg.com/wiki/Human_Shield) is a response Interrupt. |
| `right-behind-you` Right Behind You | 1 | rule 2 | [Tallon Roll](https://wiki.swccg.com/wiki/Tallon_Roll) is a response Interrupt. |
| `turned-around` Turned Around | 1 | rule 2 | [Revolution](https://wiki.swccg.com/wiki/Revolution) rotates the location as it deploys. |
| `they-reacted` They Reacted | 1 | rules 1, 2 | A react is a response, and nothing is taken from you. |
| `they-made-the-run` They Made The Run | 1 | rule 1 | Rycar's Run retrieves Force for the opponent; nothing is taken from you. |
| `they-built-it` They Built It | 1 | rule 1 | The opponent deploying locations. **Dropped (Bill, 18 Dec 2026).** |
| `that-power` That Power | 1 | rule 1 | The opponent's own [Rennek](https://wiki.swccg.com/wiki/Rennek). **Dropped (Bill, 18 Dec 2026).** |
| `their-party` Their Party | 1 | rule 1 | The opponent's own Effect. **Dropped (Bill, 18 Dec 2026).** |
| `occupied` Occupied | 1 | rule 1 | The opponent's own Effect. **Dropped (Bill, 18 Dec 2026).** |
| `their-chain` Their Chain | 1 | rule 1 | The opponent's own Effects. |
| `their-majority` Their Majority | 1 | rule 1 | The opponent's own Senate majority. **Dropped (Bill, 18 Dec 2026).** |
| `their-council` Their Council | 1 | rule 1 | The opponent's own Jedi. |
| `must-not-become-a-jedi` Must Not Become a Jedi | 1 | rule 1 | Nothing is done to the Dark player: it is the opponent's own [It Is The Future You See](https://wiki.swccg.com/wiki/It_Is_The_Future_You_See) (Jedi Test #5). |
| `young-fool` Young Fool | 3 | rule 1 | Nothing is done to the Dark player: it is the opponent's own [You Must Confront Vader](https://wiki.swccg.com/wiki/You_Must_Confront_Vader). Points set to 3 anyway, as §3 says for a 10-point achiever, while it exists. |
| `blown-cover` Blown Cover | 1 | no achiever | No row rewards breaking an opponent's spy's cover (Break Cover is your own spy). **Fixed (Bill, 18 Dec 2026):** achiever row Don't Act So Surprised added. |

Not inverse rows (your own bad luck, so §3 doesn't apply): Bad Aim, Pull Up, The Spice Mines, A Presence I've Not Felt
Since, I Am Altering The Deal, Unlimited Power!

## 4. Left for Bill

1. **Proposed, NOT applied: should She'll Hold Together / That Is Why You Fail need a Life Force win?** In
   [batch-3-reach-game.md](batch-3-reach-game.md) "Bill's answers (14 Dec)" item 3 you ruled that any win counts. This
   pass (on the coordinator's request, to stop a concession from handing out these rows) changed both to count only a
   win by depleting Life Force; a concession or timeout at 1 earns nothing. The change is held back (the 14 Dec rule is still live) until Bill decides. New wording: "You win the game by depleting an opponent's Life Force while you have only
   1 Life Force." / "An opponent with only 1 Life Force wins the game by depleting your Life Force."
2. **Objective flips.** All 36 are worth 5 (I Am A Jedi now 10) and the opponent usually sees them coming, but they are
   the player's own objective, so §3 rule 1 says no inverse row. If you want one, a single family row ("An opponent's
   objective flips.", 1 point) would cover them all. Must Not Become a Jedi and Young Fool would then be redundant.
3. **Proposed rename: Size Matters Not.** `size-matters-not` is given for completing Jedi Test #5,
   [It Is The Future You See](https://wiki.swccg.com/wiki/It_Is_The_Future_You_See), but [Size Matters Not](https://wiki.swccg.com/wiki/Size_Matters_Not) is the title of Jedi Test #4. Not renamed (the name drives
   the picture files). A fitting name would be "It Is The Future You See"; the rename needs new pictures and the wiki row.
4. **The rows in the §3 table above:** delete, keep, or keep as consolation rows? Kept for now.
5. **Side on one-side cards.** Wookiee Strangle, Super Trample, Waiting For You, You Will Be Destroyed and their new
   inverse rows are "Generic", but only one side has the card ([Wookiee Strangle](https://wiki.swccg.com/wiki/Wookiee_Strangle) is Light; [Trample](https://wiki.swccg.com/wiki/Trample),
   [Greedo](https://wiki.swccg.com/wiki/Greedo), [Force Lightning](https://wiki.swccg.com/wiki/Force_Lightning) are Dark). DESIGN §5 says "Generic unless only one side's cards can do it". Not
   changed (side was out of scope).
6. **Names that don't match their ids** (not renamed): `full-power-of-the-dark-side` is named Unlimited Power!;
   `this-deal-is-getting-worse-all-the-time` is named We Had No Choice (the Dark objective row has the `-ds` id).
7. **Wiki and pictures.** README §1: the 7 new rows need rows on [Achievements](https://wiki.swccg.com/wiki/Achievements),
   a bullet on [Talk:Achievements](https://wiki.swccg.com/wiki/Talk:Achievements) and pictures
   `File:Achievement <Name> <black|silver|gold>.png`; the 44 changed rows need their wiki rows updated. Not done here.
8. **Keeping inverse rows only for players who stay** (DESIGN §3 proposal) still needs your OK.
9. Three rows now say "Your" where the old text didn't (Base One Is Gone, No Escape This Time, The Shield Is Down): the
   code already gave them only to the card's owner, so what counts is unchanged.


## 5. Bill's answers (15 Dec 2026)

1. One-Life-Force rows: unchanged. Any win counts, a concession included (his 14 Dec rule stands). The held change is dropped.
2. No penalty for conceding: inverse rows are kept. Recorded in DESIGN.md §3 "Concessions".
3. The 29 inverse rows that fail §3: to be discussed one by one.
4. `size-matters-not` renamed **It Is The Future You See** (the Jedi Test #5 card it is earned for); id kept. Size Matters Not is free for a Jedi Test #4 row.
5. **Bill 18 Dec: dropped** They Slipped Away (`they-slipped-away`), Their Majority (`their-majority`), They Built It
   (`they-built-it`), That Power (`that-power`), Their Party (`their-party`) and Occupied (`occupied`): inverse rows with
   no signature card, or the opponent's own play. No longer awarded; the catalog keeps each row flagged `"retired": true`
   so awards already stored still show (board: only to players who earned it, marked retired; event pages and the
   tournament wall: unchanged, they list only earned rows). Their achiever rows are unchanged.
6. **Bill 18 Dec: Blown Cover gets its achiever row.** New row `dont-act-so-surprised` **Don't Act So Surprised**
   (3 points, People, Generic): "You break the cover of an opponent's Undercover spy." Earned by the breaker at the
   same moment the spy's owner earns Blown Cover; Blown Cover (unchanged) is now its inverse.
7. Bill, 17 Dec 2026 (swccg-guild/work#1673): **Collapsed** (`collapsed`) reworked from "Your Proton Bombs collapse an interior site." to "You collapse a site." (any card: [Proton Bombs](https://wiki.swccg.com/wiki/Proton_Bombs), [Collapsing Corridor](https://wiki.swccg.com/wiki/Collapsing_Corridor)); id, name and 5 points kept. Its §3 family inverse row **Cave-In** (`cave-in`, 1, "Your site is collapsed.") is added: the site's owner earns it when an opponent collapses it.
