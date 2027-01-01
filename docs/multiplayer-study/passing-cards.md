# Passing in advance, card by card

For [passing.md](../passing.md). [passing-cards.csv](passing-cards.csv) lists what a player may do on other players' turns: 7,359 options on 4,455 cards. `passing_cards.py` makes it from the source of the cards; it can be run again when cards change. Nothing here was played in a game. The script judges by the names of the conditions in the code, so a single row can be wrong; the hints on cards from the test decks, except NEW, were also looked through one by one.

**Columns:** `decks` is how many of the 185 test decks (library and Worlds 2026) hold the card; the list starts with the most played. `kind` is standing, about me, about others, or depends (the engine sees it each time). `simple_rule` is what "When it concerns me" does without help. `goes_wrong` is "yes" where that is not what the player wants.

## Where the simple rule goes wrong
| Hint | Cards (in test decks) | Meaning | Most played |
|---|---|---|---|
| ONCE_A_ROUND | 21 (8) | Force you activate in an opponent's turn. Asked at the first chance; after "no", silent until your own next turn | [Wipe Them Out, All Of Them](https://wiki.swccg.com/Wipe_Them_Out,_All_Of_Them), [Power Of The Hutt](https://wiki.swccg.com/Power_Of_The_Hutt) (V), [Another Pathetic Lifeform](https://wiki.swccg.com/Another_Pathetic_Lifeform) |
| MOMENT | 95 (14) | Can only be done in an opponent's turn or phase, or as it ends. Asked once each time | [Thrown Back](https://wiki.swccg.com/Thrown_Back), [Drop!](https://wiki.swccg.com/Drop!), [Antilles Maneuver](https://wiki.swccg.com/Antilles_Maneuver) (V) |
| GAIN | 52 (14) | You profit from something between others. Seldom offered, so asked | [Do They Have A Code Clearance?](https://wiki.swccg.com/Do_They_Have_A_Code_Clearance%3F), Imbalance & Kintan Strider (200_122), Local Defense & Put That Down (218_24) |
| NEAR_ME | 38 (10) | An opponent deploys or moves to a place where you have cards. No target shows that | [Imperial Barrier](https://wiki.swccg.com/Imperial_Barrier), [Rebel Barrier](https://wiki.swccg.com/Rebel_Barrier), [None Shall Pass](https://wiki.swccg.com/None_Shall_Pass) |
| EVERYBODY | 24 (6) | An opponent plays an Interrupt that works on every opponent or every player. Answers to it are about you | [Sense & Recoil In Fear](https://wiki.swccg.com/Sense_%26_Recoil_In_Fear), A New Hope (227_4) |
| NEW | 273 (79) | Cancels a card on table, so it is offered only while that card is there. Asked once when it first appears | [Ghhhk & Those Rebels Won't Escape Us](https://wiki.swccg.com/Ghhhk_%26_Those_Rebels_Won%27t_Escape_Us) |

Two more hints mark cards where the simple rule is right but worth knowing:
- **GRABBER** (39 cards, 11 in test decks), such as [Allegations Of Corruption](https://wiki.swccg.com/Allegations_Of_Corruption) and [A Tragedy Has Occurred](https://wiki.swccg.com/A_Tragedy_Has_Occurred): offered at every Interrupt anybody plays until it is used. Asked only when that Interrupt is about you.
- **ABOUT_ME** (10 cards): it is about your hand. The chosen opponent shows that; a target does not.

**Set in the code:** GAIN stands on the cards. ONCE_A_ROUND comes from the effect these cards share. MOMENT comes from the conditions that name the opponent's turn or phase, and stands on the cards that ask for it in another way (Thrown Back, Drop!, the race destiny of a Podrace). NEAR_ME, EVERYBODY and NEW are rules of the engine.

## Where passing is safe although it looks otherwise
- **"Make opponent lose Force" once in a phase** ([Legendary Starfighter](https://wiki.swccg.com/Legendary_Starfighter), [Search And Destroy](https://wiki.swccg.com/Search_And_Destroy)): happens by itself when the phase ends.
- **"During either player's phase"** ([Point Man](https://wiki.swccg.com/Point_Man), [Lateral Damage](https://wiki.swccg.com/Lateral_Damage)): can be done in your own turn as well.
- **Defensive Shields** from [Knowledge And Defense](https://wiki.swccg.com/Knowledge_And_Defense) and [Anger, Fear, Aggression](https://wiki.swccg.com/Anger,_Fear,_Aggression): played as an ordinary action, never as an answer. "Ask me next" covers the rest.
- **"Suspend a Political Effect" at the start of every turn** ([Vote Of No Confidence](https://wiki.swccg.com/Vote_Of_No_Confidence) (V)): can be done at any other time of the turn.

## What no hint can solve
Some standing options help only just before something happens: "prevent Force loss until end of turn" (204_18), "may not move or battle" ([Clash Of Sabers](https://wiki.swccg.com/Clash_Of_Sabers)). The game cannot know that the player sees it coming. For these there is "Ask me next" and "Always ask me about this".
