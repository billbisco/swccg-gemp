# Cards that name characters: whose are they?

Bill's rule for all games ([multiplayer-battles.md](../multiplayer-battles.md)): without "your" or "opponent's" a named card may be anybody's. Skywalkers works with a teammate's Luke and an opponent's Leia. The column `owner_words` of [battle-cards.csv](battle-cards.csv) says for each class what its text means and whether the code agrees.

**Both rulebooks say the same** (details in [battle-rules-for-allies.md](battle-rules-for-allies.md)): "together" means in the same battle and "with" at the same location; neither names an owner ([PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Battle_With/Involved_In_The_Same_Battle), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#in_a_battle_together)). What stays restricted:
- Weapons target only an opponent's card ([PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Weapons_-_Firing)); Seekers and mines are the exceptions.
- "Alone" looks at one player's own cards ([PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Alone/Lone)).
- Nobody forfeits or moves somebody else's cards. That is how the engine works; no rule was looked up for it.

Skywalkers and the other "in a battle together" cards were right already: `GameConditions.isDuringBattleWithParticipant` asks for no owner. It is the shared helper; the cards below added an owner to it.

## Changed
| Card | Text | Now | Dark against Light |
|---|---|---|---|
| [Quantum Storm](https://swccg.com/wiki/Quantum_Storm) 223_44 | "if a [Hoth] Cannon at a related site" | anybody's cannon | **Changes:** a Dark cannon counts, too |
| [This Is Even Better](https://swccg.com/wiki/This_Is_Even_Better) 5_73 | "If Han and Leia are together in a battle you just lost, forfeit one of them" | your own one, in that battle | **Changes:** a Han or Leia elsewhere can no longer be forfeited |
| [Dead Jawa](https://swccg.com/wiki/Dead_Jawa) 1_242 | "If two or more Stormtroopers are present" | anybody's | Only if the Light player has a stormtrooper |
| Reflection 222_26 | "2 if Leia and an Imperial participating" | anybody's | Only if the Light player has an Imperial |
| Allegiant General Pryde 212_6 | "While with a Resistance character" | anybody's | Only if the Dark player has one |
| I'm Here To Rescue You 1263_29 | "if Leia defending alone" | anybody's | Same |
| Rug Hug 1283_23 | "If Luke (or a Jedi) and your alien" | Luke or the Jedi: anybody's | Same |
| I Have You Now 1292_3 | "If Vader is in battle with an opponent's character", "if with Anakin or Luke" | Vader, Anakin, Luke: anybody's | Same |
| The Force Is Strong With This One 203_18 | "If Luke is in battle with an opponent's character" | Luke: anybody's | Same |
| This Is MY Ship! 207_15 | "If Hera is piloting Ghost in battle" | anybody's | Same |
| Master Kenobi 216_36 | "if a Rebel in battle", "5 if Luke" | anybody's | Same |
| The Greatest Of All The Jedi 227_25 | "While Jedi Anakin in battle alone" | anybody's | Same |
| Punch It! 5_64, 5_64o, 15_75 | "If Han or your Lando is piloting a starfighter" | Han and the starfighter: anybody's | Same |
| I Know 8_56, 15_150 | "initiated a battle against Han" | anybody's Han on the attacked side | Same |
| Courage Of A Skywalker 5_41 | "One of **your** Skywalkers" | only your own; the code took anybody's | Same |
| Lobot 5_6 | "where **your** Lando is present" | only your own; the code took anybody's | **Changes:** Dark's Lando no longer counts |

"Same": the named card exists on one side only, so nothing changes in practice.

## Left as they are
| Card | Why |
|---|---|
| Printed texts of Lone Pilot, Lone Warrior, Moment Of Triumph, Solo Han, Warrior's Courage, Narrow Escape, Black 4, Saber 4 ("any alien", "a TIE") | An earlier decision, written in Moment Of Triumph's file: "the player's own alien; the errata only says 'your'". Bill's new rule would make it anybody's |
| Zuckuss 4_107, Tallon Roll 1_270 and 10_35, Maul Strikes 12_153 (duel), Fallen Portal 6_66 | The code lets you target only an opponent's card; your own would only hurt you |
| Hunt Down And Destroy The Jedi 213_31 | "Luke, a Jedi, or a Padawan at a battleground site" counts only an opponent's. No battle, and it decides when an Objective flips |

**For Bill:** should "any alien" in the printed texts mean anybody's, too? *Default: no, as decided before.*

How it was found: a script compared each named type in the text with the owner asked for in the code, and the hits were read. It does not see types that the code describes in other words ("character of ability > 3"), so some cases can be missing.
