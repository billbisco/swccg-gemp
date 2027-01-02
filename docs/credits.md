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

## Open

- **Bets between people.** They only move credits, but somebody could open spare accounts and lose their allowance to one of
  them on purpose. There is no weekly limit yet on what a player can win from the same player. Today minigames between
  people are for fun only; a limit should come with the first bets between them.
- Two accounts of one person can play each other for 150 each, once a week. Nothing looks for it.
- Look at the amounts again about two months after launch: credits held, foils made, no-shows.
