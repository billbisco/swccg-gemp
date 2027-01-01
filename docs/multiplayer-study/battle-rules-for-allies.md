# Battle rules for allies: what the ordinary rules say

**PC** = [Players Committee Advanced Rulebook](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook) (2023, in force for PC play). **Decipher** = [Decipher Comprehensive Rules](https://swccg.com/wiki/Decipher_Comprehensive_Rules) (Glossary 2.0 plus the 2002 Supplement). Links go to the exact section. **Engine** = `/home/claude/wt-int`, two-player path, read on 24 December 2026; nothing was run. "Same" means both rulebooks agree.

## 1. May a player target their own cards?

**With weapons: no, in both rulebooks. With anything else: there is no general ban; the card's own words decide.** So if an ally's cards count like your own, allies cannot shoot each other, but a card that names no owner can hit an ally.

| Way | PC | Decipher | Engine | Agree? |
|---|---|---|---|---|
| Weapons | Only an opponent's card present with the weapon: [Firing](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Weapons_-_Firing) | "You may not fire weapons at your own characters, vehicles or starships", even captured ones; yes at cards the opponent took over: [firing](https://swccg.com/wiki/Decipher_Comprehensive_Rules#weapons_%E2%80%94_firing) | Target must be an opponent's card or a creature: FireWeaponActionBuilder 782 and the 8 similar methods. Partners are already not "opponents": Filters 451, GameState 939 | Yes |
| Exceptions | Your own creature, in an attack: [attacks](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#segment). Seekers hit either side: [seekers](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Weapons_-_Seekers). Infantry and Vehicle Mines too: [mines](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Infantry_And_Vehicle_Mines) | Seekers, same: [seekers](https://swccg.com/wiki/Decipher_Comprehensive_Rules#seekers) | Creatures: same lines. Seekers have no owner check: AbstractSeeker 85 | Yes |
| Interrupts, Effects, game text without an owner | "Target" is any card chosen for the purpose; no owner is mentioned: [targeting](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Targeting). "All cards" hits both sides: [all cards](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#All_Cards/All_Characters) | Same: [target](https://swccg.com/wiki/Decipher_Comprehensive_Rules#target), [all cards](https://swccg.com/wiki/Decipher_Comprehensive_Rules#all_cards) (no owner mentioned) | Only the card's filter counts. Own cards can be chosen for [Force Lightning](https://swccg.com/wiki/Force_Lightning) (Card9_136, 56), [Overload](https://swccg.com/wiki/Overload) (Card1_263, 47), [Look Sir, Droids](https://swccg.com/wiki/Look_Sir,_Droids) (Card1_259, 86) | Yes |
| Cancel | No owner rule: [canceling](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Canceling_And_Suspending) | Same: [cancel](https://swccg.com/wiki/Decipher_Comprehensive_Rules#cancel) | By title, no owner check; a few cards are safe from their owner's Alter: Targeting 48 | Yes |
| Exclude from battle | Target must be in the battle; no owner rule: [excluded](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Participating_In_Battle_-_Excluded_From_Battle) | Same: [excluded](https://swccg.com/wiki/Decipher_Comprehensive_Rules#excluded_from_battle) | By card: [Blast The Door, Kid!](https://swccg.com/wiki/Blast_The_Door,_Kid!) both sides (Card2_045, 47); [Barrier](https://swccg.com/wiki/Imperial_Barrier) opponent only (Card1_249, 46) | Yes |
| Capture | Dark captures, and only Light Side cards: [capturing](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Capturing). A Dark ally can never be captured | Same: [capturing](https://swccg.com/wiki/Decipher_Comprehensive_Rules#capturing_characters) | General side check not looked for | Not checked |

**For an ally's card:** "opponent's" or a weapon = safe. No owner named = can be hit. "All" or "both sides" = is hit. "Your" = the rules do not say; suggestion: an ally's card is *not* "yours". "Alone" also counts only the owner's own cards: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Alone/Lone), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#alone).

## 2. Damage segment

| Question | Rule | Engine (BattleDamageSegmentAction) | Agree? |
|---|---|---|---|
| First, and order | The player who started the battle, then in turns; any order of cards. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Damage_Segment), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_%E2%80%94_summary) | 61, 356; free choice unless a card says otherwise, 229 | Yes |
| What counts for both | Each forfeited card (hit ones too) counts for attrition *and* battle damage, up to its forfeit value. Lost Force counts for damage only. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Damage_Segment_-_Battle_Damage), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_damage) | ForfeitCardsFromTable 157-207; Force 243-263 | Yes |
| More than needed | The last card may be worth too much, but a card that is not hit can be forfeited only for something still owed. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Damage_Segment_-_Forfeit), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#forfeit) | 90-110 | Yes |
| Passing | PC: not with a hit card, unpaid damage, or attrition above a card's immunity: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Damage_Segment). Decipher has no such list, but all of it must be paid | Asked only if something is due; must then choose, 361 | Yes |
| Only immune cards left | The rest of the attrition may be ignored; an immune card may still be forfeited for it. Immunity is fixed at the start. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Damage_Segment_-_Attrition), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#immune_to_attrition) | Optional, 311-322; fixed, 49 | Yes |
| Nothing to forfeit | The rest of the attrition is ignored; battle damage must still be paid with Force. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Damage_Segment_-_Attrition), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#Attrition) | 103-110 | Yes |
| [Captive Fury](https://swccg.com/wiki/Captive_Fury) | The rulings do not discuss forfeiting; the card text does (not voluntarily): [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#Captive_Fury) | Left out of the choice unless hit: Card5_036, 188-198 | Yes |

## 3. Battle destiny

| Question | PC | Decipher | Engine (BattleDestiny) | Agree? |
|---|---|---|---|---|
| Ability | 4 or more: one draw. Passengers do not count: [draw](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Power_Segment_-_Draw_Battle_Destinies) | Same: [battle destiny](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_destiny) | 34, 76; LocationControl 99-104 | Yes |
| Optional | Yes, **all or none** (same section) | Optional; "all or none" is not stated | One yes/no: BattlePowerSegmentAction 227-238 | PC |
| Order | The starter draws all, then the other player | Same: [summary](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_%E2%80%94_summary) | 58-63 | Yes |
| "Add X" | Counted with your other draws. Interrupts are fixed when played; automatic ones are checked just before drawing: [modifying](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Battle_Destiny_-_Modifying_The_Number_Of_Destinies) | Same: [automatic](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_destiny_modifiers_-_automatic), [optional](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_destiny_modifiers_-_optional) | Goes to the player who acts: AddBattleDestinyEffect 22 | Yes |
| "If unable to otherwise" | Larger of X (all else) or Y (this card), never both: [rule](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Otherwise) | Written for one draw: only if **no** other draw is possible: [rule](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_destiny_%E2%80%93_draws_one_battle_destiny_if_not_able_to_otherwise) | Larger of the two, 161-163 | PC |
| Limit | No general maximum; only cards limit: [in brief](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Battle_Destiny_-_In_Brief) | None found | 99-139 | Yes |

## 4. Weapons segment and responses

| Question | Rule | Engine | Agree? |
|---|---|---|---|
| First action, end | The starter acts first; ends when both pass in a row. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Weapons_Segment), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle_%E2%80%94_weapons_segment) | Battle 332-350 (cards can change it); BattleCheckIfWeaponsSegmentFinishedEffect 23 | Yes |
| A side loses all presence | PC: the battle ends if this happens before the **damage** segment: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Battle). Decipher: before the **power** segment: [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle) | Checked through the power segment: BattleState 501-533 | PC |
| First response | Automatic actions, then the opponent of whoever acted, then in turns: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#How_The_Stack_Works). Decipher: your own "just" response comes first if the opponent has none: [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#actions_%E2%80%94_%E2%80%98just%E2%80%99) (same result) | TurnProcedure 223-228; PlayOutEffectResults 52-60 | Yes |

## 5. Who takes part

| Card | Rule | Engine | Agree? |
|---|---|---|---|
| Everything there | Takes part automatically, "present" or aboard a ship; no choice to leave cards out was found. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#battle_2), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#participating_in_battle) | BattleState 391-428 | Yes |
| Undercover spy | Not in the battle. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Undercover_Spy_Rules), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#undercover_spy_rules) | Cards 71 | Yes |
| Captive | Not in the battle: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Captives) (inactive); Decipher: not "on table" for it: [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#capturing_characters) | Cards 57 | Yes |
| React, late arrival | In, if there before the power segment and not in a battle yet this turn: links above. Only the opponent of the starter reacts: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Initiate_The_Battle), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#react) | Arrival: BattleState 411-423. Who may react: not checked | Yes / not checked |

## 6-8. How often, "with", Force drain

| Question | Rule | Engine | Agree? |
|---|---|---|---|
| Battles in a turn | Each character, vehicle, starship and location once; a player may battle at several locations. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Battle), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#battle) | GameConditions 5146; ModifiersLogic 2243-2258 | Yes |
| "Together" | In the same battle; **no owner is mentioned**. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Battle_With/Involved_In_The_Same_Battle), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#in_a_battle_together) | [Skywalkers](https://swccg.com/wiki/Skywalkers) (Card1_110, 47-51), [Gift Of The Mentor](https://swccg.com/wiki/Gift_Of_The_Mentor) (Card1_082, 49-50): any owner | Yes, and fits Bill's ruling |
| "With" | At the same location, no owner: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Prepositions). Decipher adds: for battle destiny, all must be in the battle: [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#with) | Presence 100-109 | Yes |
| Drain: control | You have presence, the opponent has none. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Control_Of_A_Location), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#control_of_a_location) | LocationControl 348-361 | Yes |
| Drain: Undercover spy | An opponent's spy there stops it. Same: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Undercover_Spy_Rules), [Decipher](https://swccg.com/wiki/Decipher_Comprehensive_Rules#undercover_spy_rules) | Filters 3045-3047 | Yes |
| Drain: how often | Once in your control phase per location; each card in one drain a turn: [PC](https://swccg.com/wiki/Players_Committee_Advanced_Rulebook#Force_Drain). Decipher: the card limit is the same, "once" per location is not spelled out: [Force](https://swccg.com/wiki/Decipher_Comprehensive_Rules#Force), [Supplement](https://swccg.com/wiki/Decipher_Comprehensive_Rules#Force_drain) | GameConditions 4720-4722 | Yes |

## Possible faults, and what is open
- **[Courage Of A Skywalker](https://swccg.com/wiki/Courage_Of_A_Skywalker)** (Card5_041, 46): the text says "your" Skywalkers, the filter does not check the owner. It matters in same-side and team games. Read in the code, not tested.
- **Not read:** rulings after the 2023 rulebook. It points to a forum thread, and the forum could not be opened. "None found" means not found in the sections searched.
- **No rule for teams** was found in either rulebook, so what "your" means for an ally is Bill's decision.

Engine files: `src/gemp-swccg-logic/src/main/java/com/gempukku/swccgo/` (`logic/actions`, `logic/effects`, `logic/timing`, `logic/timing/actions/battle`, `logic/modifiers/querying`, `game/state`, `filters`); cards, `AbstractSeeker` and `GameConditions` in `src/gemp-swccg-cards/src/main/java/com/gempukku/swccgo/cards/`.
