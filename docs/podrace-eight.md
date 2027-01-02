# Podracing for up to eight

`podrace-eight.html?code=...` (#2021). Two to eight Podracers in one race: people, and racers of the house in the seats that are
free. For fun only. The race for two is a game of the card engine and has not changed.

## How a race goes

1. **The grid.** The host opens it under "Race your friends", "Up to eight". Seven racers of the house line up at once, so one
   press starts a full race; whoever opens the link takes the place of one of them. Everybody picks a Podracer, the host the length
   (over 24, or over 49) and how many line up.
2. **A leg.** All draw race destiny at the same time. Then the pits are open for 20 seconds: one choice in secret, a pit card, the
   Podracer's ability, repairs, or no pit stop. They close as soon as everybody has chosen. The choices are shown one by one, last
   place first.
3. **The finish.** The first race total over the target that is also the highest wins. The others are placed by race total. The host
   starts the next race with everybody still there; after 30 seconds anybody may.

Nobody waits for eight turns, nor twice for somebody who sleeps: after two legs without an answer a person is no longer waited for,
until they choose something again. Who leaves hands the Podracer to the house. Who comes while a race is on watches it, and is in
the next one. Visitors need an account, as at sabacc for eight.

Two seats may have the same Podracer. Every seat has a color and a number, on the pennant, the plate, the rail and the map. When a
Podracer's own pilot is in the race already, somebody else drives it for the house: Graxol Kelvyyn, Dengar, Griff Mirtong, BoShek or
Yade M'rak, whom the cards know as pilots or from the races and the betting around them. GEMP has no cards of the other pilots of the film.

A paint that somebody bought for their Podracer ([credits.md](credits.md), "Looks") changes its picture and nothing else.

## What is not as in the full game

- "Opponent" on a card is one Podracer that the player picks. One choice a leg: a pit card or an ability, not both.
- **Only the first hit on each Podracer counts in a leg.** Who comes too late keeps card and Force. So nobody is buried under seven
  cards, and last place has the first try.
- Anakin draws 3 and keeps the best 2 when at least half of the others are ahead of him; among eight, somebody always is.
- He places two race destinies a leg, so Podracer Collision, Tusken Raider and A Step Backward take two from him, as they take one
  leg's worth from everybody else.
- Ben Quadinaros exchanges top race destinies with who is right ahead of him or right behind.
- Hit Racer (within 4), Neck And Neck (less than 4 apart) and Sebulba's flame emitter (equal) compare the two race totals concerned.
- A Step Backward goes for every Podracer, as printed.
- What would stop everybody for one answer plays itself: Too Close For Comfort cancels the next Hit Racer or Podracer Collision,
  Start Your Engines keeps the highest card, Either Way, You Win takes the lowest race destiny and is only for who plays it.
- Podrace Prep and repairs are chosen in the pits, for the next leg.
- A few cards of the race decks are others than in a race for two (`resources/podrace/eight-decks.json`), so that nobody is hopeless.

## The code

| | |
|---|---|
| `podrace/eight/RaceField` | the rules, without people or a clock |
| `podrace/eight/RaceTable`, `RaceTables` | seats, clock, what each person may see; the next race is a new table with the same code |
| `podrace/eight/HouseRacer` | what the house does in the pits |
| `podrace/eight/RaceRecords` | record, replay and history, by `crowd/CrowdRecords`, which sabacc for eight uses too ([replays.md](replays.md)) |
| `RaceTableRequestHandler` | `/raceTable`; the page asks it every second and gets only the events it does not have |
| `podraceEight.js` | the page: it builds on `podraceTable.js`, and the picture is `podraceScene.js` |

`resources/podrace/card-destinies.json` has the destiny numbers and titles of all cards in the race decks; `RaceFieldTests` compares
them with the cards.

## Who wins

The house against itself, 4,000 races a line (`RaceFieldOdds`, in the tests). Podracers are dealt out so that as few as possible are
there twice. `RaceFieldTests` fails when one wins less than 0.45 or more than twice its part.

**Over 24**, wins in percent:

| Seats | Anakin | Ben | Dud | Sebulba | Teemto | Should be | Seats from first to last | Legs | Pit cards in a leg | Came too late | Hits on the leader | Leader halfway wins |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 2 | 37.3 | 50.8 | 61.8 | 56.0 | 43.7 | 50.0 | 50 50 | 5.6 | 1.1 | 1% | 58% | 74% |
| 3 | 35.8 | 31.1 | 33.3 | 34.0 | 32.4 | 33.3 | 32 32 36 | 5.6 | 1.8 | 6% | 45% | 60% |
| 4 | 29.3 | 24.3 | 24.8 | 22.2 | 24.3 | 25.0 | 23 24 25 28 | 5.6 | 2.5 | 8% | 39% | 49% |
| 5 | 27.9 | 19.4 | 17.4 | 18.6 | 16.8 | 20.0 | 19 19 20 20 22 | 5.7 | 3.2 | 11% | 35% | 41% |
| 6 | 23.7 | 18.4 | 12.2 | 14.8 | 14.3 | 16.7 | 16 16 17 16 17 18 | 5.8 | 4.0 | 13% | 32% | 36% |
| 7 | 20.3 | 16.2 | 10.3 | 12.9 | 11.8 | 14.3 | 13 13 14 14 14 15 17 | 5.8 | 4.7 | 15% | 29% | 30% |
| 8 | 18.8 | 14.0 | 9.1 | 10.3 | 10.4 | 12.5 | 12 12 12 13 12 13 12 13 | 5.8 | 5.4 | 16% | 26% | 26% |

**Over 49**, wins in percent:

| Seats | Anakin | Ben | Dud | Sebulba | Teemto | Should be | Seats from first to last | Legs | Pit cards in a leg | Came too late | Hits on the leader | Leader halfway wins |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 2 | 27.4 | 57.0 | 60.0 | 56.5 | 49.9 | 50.0 | 51 49 | 10.3 | 0.8 | 0% | 59% | 75% |
| 3 | 26.2 | 33.6 | 35.1 | 37.8 | 34.2 | 33.3 | 32 32 36 | 10.3 | 1.3 | 4% | 43% | 62% |
| 4 | 16.1 | 25.0 | 25.7 | 31.8 | 26.4 | 25.0 | 22 24 26 28 | 10.5 | 1.8 | 6% | 37% | 49% |
| 5 | 15.6 | 21.7 | 17.9 | 23.3 | 21.6 | 20.0 | 19 19 19 21 23 | 10.6 | 2.3 | 8% | 34% | 41% |
| 6 | 12.1 | 19.4 | 15.3 | 19.2 | 17.4 | 16.7 | 15 16 17 17 17 18 | 10.6 | 2.8 | 9% | 30% | 37% |
| 7 | 10.7 | 17.4 | 12.4 | 15.8 | 15.2 | 14.3 | 13 14 14 14 15 14 16 | 10.7 | 3.3 | 10% | 28% | 30% |
| 8 | 9.5 | 15.9 | 10.4 | 13.5 | 13.2 | 12.5 | 12 11 12 13 13 12 12 14 | 10.8 | 3.9 | 11% | 26% | 27% |
