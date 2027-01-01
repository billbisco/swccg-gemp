# Batch b34: new rows from Bill's review of 21 Dec 2026

Source: Bill's review of the live achievement list on 21 Dec 2026 (items 2, 3 and 4): three siblings of No Match For
A Good Blaster, starship versions of Expendable / Eject, and a comeback row. Catalog rows:
`src/gemp-swccg-server/src/main/resources/achievements/catalog-b34.json`. Detection:
`com.gempukku.swccgo.achievements.modules.Batch34Module`. Tests: `achievements/b34/` (33 tests, all real-card games;
`achaudit.py`: every row meets standard). Every row is earned at most once per player per game.

The starship rows were planned for `catalog.json` next to Expendable / Eject; they are in this batch's file instead,
so this batch edits no existing row. Their group (Battle) is the same.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| your-mind-powers-will-not-work-on-me | Your Mind Powers Will Not Work On Me | 3 | Generic | `PlayCardResult` of an Effect notes its owner; at game end (`onGameFinished`) the winner is not noted | Dark wins with only a Stormtrooper deployed; Light wins with only a Rebel Trooper; Blaster Rack then Dark wins; K'lor'slug then Light wins; only the loser deployed an Effect |
| theres-no-one-aboard | There's No One Aboard | 5 | Generic | same, for a character | Dark wins with only Blaster Rack and a TIE Fighter; Light wins with only an X-wing; Stormtrooper then Dark wins; Rebel Trooper then Light wins; only the loser deployed one |
| im-never-gonna-get-out-of-here | I'm Never Gonna Get Out Of Here | 1 | Generic | same, for a starship | Dark wins with only a Stormtrooper; Light wins with only a Rebel Trooper; TIE Fighter then Dark wins; X-wing then Light wins; only the loser deployed one |
| scrap-metal | Scrap Metal | 1 | Generic | forfeit-from-table or `LostCardFromTableResult` of a starship that the battle state noted as forfeited to attrition; the owner's opponent earns it | four TIE Fighters (battle destiny 3) make Light's X-wing pay 3 attrition (Dark earns); four X-wings make Dark's TIE pay 1 attrition (Light earns); no destiny, X-wing forfeited for battle damage only; Leesub Sirln lost to attrition (Expendable still earned) |
| bail-out | Bail Out | 1 | Generic | same result, the starship's owner | the same battles (Light earns / Dark earns); battle damage only; a character lost to attrition (Eject still earned) |
| somehow-palpatine-returned | Somehow Palpatine Returned | 3 | Generic | `PlayCardResult` of a unique character, starship or vehicle is remembered; at each `EndOfTurnResult` the remembered cards out of play are marked "left" by persona (or title when the card has no persona), unless another card of that persona is on the table; a later `PlayCardResult` of the same owner's card with a marked persona or title earns it | Leesub Sirln lost in Dark's battle, second Leesub deployed in Light's next turn (Light); Commander Praji lost in Light's battle, second Praji deployed in Dark's next turn (Dark); non-unique Rebel Trooper lost and deployed again; Han Solo deployed after Leesub was lost; nothing while Leesub is in the Lost Pile |

## Engine hooks (report only, no game behaviour changed)

- `gemp-swccg-logic/.../logic/effects/ForfeitCardsFromTableSimultaneouslyEffect.java`: the battle state's note of a
  card forfeited while attrition was owed (`BattleState.noteForfeitedToAttrition`, used only by achievements) now
  covers starships as well as characters. The main watcher's Expendable / Eject still check for a character
  themselves, so they are unchanged.

## Notes for Bill

- **What counts as playing / deploying.** The three game rows count every Effect, character or starship a player
  deploys during the game, by any route: from hand, from Reserve Deck by another card's text, as a 'react', aboard
  another card, or at the start of the game (a Starting Effect deployed in the pregame counts as playing an Effect). Defensive Shields, Epic Events and Admiral's Orders are not Effects in
  GEMP, so they never spoil Your Mind Powers Will Not Work On Me. Any win counts (DESIGN.md § Concessions).
- **There's No One Aboard** needs a deck that wins without a character: a starship deck with permanent pilots (TIEs,
  X-wings) or a Force drain / Effect deck. A starship with a permanent pilot is not a character.
- **Somehow Palpatine Returned** counts the same card coming back (to hand, then deployed), another copy, or another
  version of the same persona (Darth Vader, then Darth Vader, Dark Lord Of The Sith). "Leaves play" is any way off the
  table (lost, forfeited, returned to hand or a pile, placed out of play). A captured character is still on the table,
  so capture alone is not leaving play. Leaving and coming back within one turn doesn't count; leaving in a turn and
  coming back from the next turn on does. (No Decipher-era route lets a unique card leave and come back in the same
  turn without a card's help, so that case is not tested.) Only cards that were deployed during the game are tracked (a card put on the
  table by other means, which GEMP doesn't report as a deploy, is not).
- **Names.** Film lines, none of them a card title or an existing row name: Jabba's "Your mind powers will not work on
  me" (Effects are the long-term tricks of the game); the Imperial officer's "There's no one aboard, sir" (Millennium
  Falcon, A New Hope); Luke's "I'm never gonna get out of here" (A New Hope, stuck on Tatooine); Scrap Metal and Bail
  Out pair with Expendable and Eject; Somehow Palpatine Returned (The Rise Of Skywalker), Bill's suggestion.

## Not built

None.
