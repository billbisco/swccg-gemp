# Credits

Credits are for betting and for cards. Every amount that is not a card's price is in one file,
`src/gemp-swccg-server/src/main/resources/credits.json`, read by `credits/CreditTable`. Change a number there and restart
the server: the payment and the pages follow (they ask `GET /credits`). A missing amount stops the server at its start.

## Everything that gives credits

| What | Credits | When | Where in the code |
|---|---|---|---|
| New account | `newAccount` 500 | The first visit to the Game Hall, once | `SwccgoServerRequestHandler.processLoginReward` |
| Weekly allowance | `weekly` 500 | The first visit to the Game Hall in a week (from Monday, GMT) | the same |
| Game between two people | `game.credits` 150 to each | When it ends; see below | `CreditRewards.gameFinished` |
| A minigame's tutorial | `firstTime.tutorial` 50 | The first time it is played to its end, each minigame | `CreditRewards`, `CampaignRewards.prologue` for sabacc |
| A Sabacc Campaign chapter | `firstTime.sabaccChapter` 200 | The first time | `CampaignRewards.chapter` |
| The whole Sabacc Campaign | `firstTime.sabaccCampaign` 1,000 more | The first time | `CampaignRewards.campaign` |
| Holocron tournament; won; a year of the boss rush | 500; 1,000; 100 | Nothing pays these yet: the modes don't exist | only in the table |
| Bets won | The bet times what the table pays | Sabacc; Podracing, Lightsaber Combat, Senate Politics, Asteroid Dogfight, Never Tell Me The Odds | `SabaccBank`, `CreditPurse` |
| Selling to the Merchant | A tenth of the card's price | At once | `MerchantService`, `CollectionsManager.sell…` |
| Leaving an event's queue before it starts | What joining cost | At once | `AbstractTournamentQueue` |
| An administrator | Up to 10,000 at a time | Admin page | `AdminRequestHandler.addCurrency` |

## Everything that takes credits

| What | Credits | Where in the code |
|---|---|---|
| Joining a league | The league's cost; `joinLeague` 0 is what the form for a new league starts with | `LeagueService.joinLeague`, `leagueAdmin.html` |
| Joining an event's queue | `scheduled_tournament.cost`, 0 unless given; events that players make are free | `AbstractTournamentQueue` |
| A foil | `foil` 500 and four copies of the card | `MerchantService.tradeForFoil` |
| A foil without any copies | `foilStraight` 2,000; every card on the Merchant's list | `MerchantService.buyFoil` |
| Titles, card backs, table mats, paints for Podracers, rooms, victory scenes | `price` in `looks.json`: 250, 500, 1,000, 500, 1,000 and 2,000 | `Looks.buy`; see "Looks" |
| A gift | The look's price; `giftsPerDay` 3 | `Looks.give`; see "Gifts" |
| Cards, packs, boxes | The Merchant's prices | `SimpleMerchant`, `ProductPrice` |
| Bets lost | The bet | as for bets won |

These give and take none: achievements, the Light Side story, games against bots, games for more than two players, the prizes
of leagues and tournaments (packs and cards), opening packs. The purse of the Sabacc Campaign is play money of its own; only
the rewards above go to the account.

## Games between people

Both players get the same, whoever won, also when one concedes or runs out of time. The game

- is between two people with accounts (a league or tournament game too), not a minigame, and was not cancelled;
- has had at least `game.minTurns` (4) turns, both players' together;
- is the first this week with that opponent, and that opponent is one of the first `game.opponentsPerWeek` (5) this week.
  The limits are each player's own: one may be paid and the other not.

The week is the weekly allowance's. "Game over" says what was paid, or why not.

## Paid once

Each payment is noted in the table `credit_reward` under a name, such as `game/20270104/3817` (the week's Monday and the
opponent), `tutorial/odds`, `sabacc-campaign/chapter/2` or `sabacc-campaign/finished`. An account has each name once, and
one row at most for a game. The note, the new balance and the line in the credit history (`transfer`) are saved in one
transaction. Never change a name: it would be paid again. The server creates the table on first use
(`src/db-scripts/update_add_credit_rewards.sql` does it by hand).

A chapter goes by its place, like its achievement. Somebody who finished chapters before there were rewards is paid at their
next visit to the campaign, also when they have started over since: their achievements tell. Visitors get nothing; what
they did in the campaign comes with them to a new account and is paid then. The other tutorials are not remembered for
visitors, so they can be played again with the account.

## Looks

Titles, card backs, table mats, paints for Podracers, rooms, victory scenes and keepsakes (#2003, #2016, #2018), at the Merchant under "Looks". They are for the eye: nothing in a game depends on them, and
nothing that is earned is ever sold.

**The items** are `src/gemp-swccg-server/src/main/resources/looks.json`, in the shop's order. A mistake in it stops the server at
its start. Each has

- `id`: never change one, accounts own it by this name. A card back's starts with its side: `light-hoth`; a mat's with `mat-`, a paint's with `pod-`.
- `kind`: `back-light`, `back-dark`, `mat`, `pod`, `room`, `scene`, `shelf` or `title`; `name`; `line`, one short line for the shop.
- `price`, or instead `earned`: the achievement that gives it. Who has the achievement has the item; nothing is stored for it. Or `free`: everybody has it. A keepsake (`shelf`) is always earned.
- `picture`, for a back: always `images/backs/<side>cardback-<rest of the id>.webp`; for a mat `images/mats/<rest of the id>.webp`. Titles and paints have none. The game page makes the address from
  the id, and finds the side in it.

A title has at most 20 letters, and no comma. Take none that looks like staff ("Administrator", "Judge") and none that insults.

A new back: add a painter and its name to `tools/paint-card-backs.py`, run it (`--sheet FILE` draws all of them side by side, and
small), and add its entry. The medallion is the usual back's, toned, so that a back always says whether the card is Light or
Dark; Light ones have a bright rim, Dark ones a dark one. Stay under 30 KB.

A new table mat: the same in `tools/paint-table-mats.py`. It is a place from above, 7 to 3, and every mat ends with the same low
brightness, because white words and bright cards lie on it. Any part of it may be cut off: keep what matters near the middle. Stay under 60 KB.

A new paint: an entry in `PAINTS` in `podraceScene.js` with the same id: a main color, a second one, and where that goes. It is put on every
Podracer in the browser, with the canvas's blending: the picture loses its own color and takes the new one, so light, dirt and lines
stay. Pilots, plates, pennants and numbers keep their colors. The shop makes its pictures the same way.

**Who owns and wears what** is in `player_look` and `player_look_choice` (`src/db-scripts/update_add_player_looks.sql`; the server
makes them on first use). An account has an item once, and the item, the payment and the line in the credit history are saved in
one transaction, so a double click or a second tab pays nothing. One item of each kind is worn; no row means the usual back, or no
title. When accounts are merged the one that stays has the items of both and keeps its own choice; both may have paid for
the same one, which is not paid back. A closed account loses them.

**At the table.** `SwccgoServer.tellLooks` asks once as a game starts, also when one goes on after a restart. The looks go out
with the seats (`titles`, `backs` and `mats` in the P event, one place for each player, only when somebody wears something): to the players,
to who watches, and into the replays, which therefore show what was worn that day. Each seat is told only the back for the side it plays.
Something put on during a game shows from the next one. In the page, `Card.backUrl` is the one place that
chooses a back's picture, for the Classic, Art and 3D tables alike, and a player's title is in their strip. Where a strip is
narrow (five or more opponents on the Art table, three or more on a phone) the title shows when the strip is opened, or not.

**A table mat** lies on its player's side of the 3D table: with two players on their half, with more on each one's own place
(`rugs` in `Table3dLayout.plan`, `layRugs` in `table3dScene.js`). The Art table has it dark behind the player's strip (`TableView.mat`), so that
the numbers stay what one sees first. The Classic table has none: it has backgrounds of its own, and no side that is only one player's.
At the free table mats and backs show too. The server asks for them when a player opens the page (`FreeTable.wears`).

**A room** is only on its owner's own screen, so it is not told to the table: the 3D table asks `GET /looks/room` when it opens. At the table a room that is
not bought can be looked at; the shop has a picture of each (`tools/paint-room-pictures.py` makes them, also those of scenes and keepsakes).

**A keepsake** (`shelves` in the P event) stands at its owner's edge of the 3D table and the free table. One of them, chosen in the shop.

**A victory scene** (`scenes`) plays for everybody at the table, and for who watches, when the log names its owner as the winner (`GameViews.won`). `victoryScenes.js`
is loaded then, on the Classic, Art and 3D table alike. It takes four seconds, lies under every window and lets every press through: a press or a key ends it
and does what it always does. With "Simple graphics", or when the browser asks for less movement, it is one picture that stands still. Of partners who win together
the first who wears one is shown. Not in replays, and not at the free table, where nobody wins.

**In a Podrace** the paint is on whichever Podracer its owner races, for everybody in the race, who watches, and in the replay: `paint` in the
racer's part of the answer. The race for two takes it from `SeatLook`, like a table; at the race for up to eight `RaceTable.paint` notes it as a step
when its owner opens the page, and it goes along into the next race. The menu of both pages has the same switch as the tables.

"Show other players' looks" (Settings, or Display on the Art and 3D tables) is kept by the browser and on at first.
Off, a player sees only their own.

`GET /looks` is the shop for the signed-in player; `POST /looks/buy` (`item`, `price` as shown) and `POST /looks/wear` (`kind`, `item`)
answer with it too.

Titles are not shown in the Game Hall or the chat, nor at the minigames' tables. Racers of the house race unpainted.

### Gifts

"Give" at the Merchant buys a look for somebody else, by name, with one of six messages (`Looks.GIFT_WORDS`; the page has the
words). Nobody can write their own, so there is nothing to moderate. The credits, the item, the notice and a line in both credit histories are saved in one
transaction. The one who gets it reads it in the Game Hall ("You got a gift", a `player_notice` of the kind `gift`, which also counts
the gifts of a day, from midnight GMT) and has it under Looks; nothing is put on by itself.

It is refused, and nothing is paid, for what is earned, for what they have already, after `giftsPerDay` gifts, to oneself, to bots, visitors, and closed
or banned accounts, and when they don't want it: `player_gift_refusal` has whom a player has muted, and 0 for "nobody"
(the switch under "Gifts" in the shop). Muting is a list in the player's browser; `tellMutes` in `muted-user.functions.js` tells the server
of each change once. The sender reads the same words in both cases. The table follows merged and closed accounts.

`POST /looks/gift` (`item`, `price`, `to`, `words`) and `POST /looks/refuse` (`on`, `from`) answer with the shop.

## Open

- **Bets between people.** They only move credits, but somebody could open spare accounts and lose their allowance to one of
  them on purpose. There is no weekly limit yet on what a player can win from the same player. Today minigames between
  people are for fun only; a limit should come with the first bets between them.
- Two accounts of one person can play each other for 150 each, once a week. Nothing looks for it.
- Gifts move the allowance of a spare account to the main one as looks, three a day. They give no strength, but it makes them cheaper. Nothing looks for it.
- Look at the amounts again about two months after launch: credits held, foils made, no-shows.
