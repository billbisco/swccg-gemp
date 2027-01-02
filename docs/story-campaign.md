# The story campaigns

*SWCCG: The Greater Cause*, the Light Side's campaign, is the first; its prologue is *Biggs's Recruit*. A player picks a species, a
profession and a name, reads scenes, walks Tatooine and plays
SWCCG games against the bot. The page is `story-campaign.html`; the Hall's "SWCCG: The Greater Cause" button opens it.

## Who can see it

Until `"ready": true` is set in `light-prologue.json`, the campaign is open only on the Test server (and on a local one started with
`GEMP_WATCH_SCENARIOS=true`). On Play the server answers "not found" to everybody but administrators, also by the page's address: no button
in the Hall, and no campaign achievements on the achievements board. Its formats have `"listed": false`, so they are in no list of formats
on any server. The campaign's cards (set 502) have no text outside its games.

When it opens: give `502_1` and `502_2` their wiki articles and take their exception out of `tools/wiki-links/check.mjs`, and add the
seven achievements to the wiki's Achievements page.

## Where things are

| What | Where |
|---|---|
| The story: scenes, choices, games, places, jobs, decks, achievements | `gemp-swccg-server/src/main/resources/story/light-prologue.json` |
| The overworld: size, places, roads, tiles, token, patrols | `gemp-swccg-server/src/main/resources/story/tatooine-map.json` |
| Every picture by name | `gemp-swccg-async/src/main/web/js/gemp-016/storyArt.js` |
| The page; the map; the helper inside a game | `storyCampaign.js`, `storyMap.js`, `storyGame.js` beside it |
| The service that moves a campaign on | `com.gempukku.swccgo.story.StoryCampaigns` |
| What a story game does differently (start, rescue, taking the ship) | `com.gempukku.swccgo.logic.story` |
| The two campaign cards | set 502: Fixer `502_1`, Captain Kosh `502_2` |
| Formats (hidden from the Hall) | `story_patrol`, `story_entry`, `story_alarm`, `story_heist` in `swccgFormats.json` |
| Achievement rows | `achievements/catalog-b91.json` |

## Replacing pictures

No code changes. Browsers keep pictures for months, so **a new picture always gets a new file name**, never the old one.

- **Scenes, portraits, the town, the token:** put the file under `images/story/` and change its line in `storyArt.js`. Lines with
  `placeholder: true` stand in until the real picture is painted; `wanted` says what it should show. Take both off when it is done.
- **Overworld tiles:** the world is 20 columns by 10 rows of 1280 × 720 tiles (25600 × 7200). A tile's key is `r{row}c{col}`, from
  `r0c0` at the top left. Name the finished ones in `tatooine-map.json`:
  `"overrides": { "r5c11": "images/story/tatooine/painted/r5c11-v1.webp" }`. Every tile that is not named there comes from
  `images/story/tatooine/tiles/`. Seven of those are painted (around Mos Eisley); the others are plain sand with the roads drawn in.
  A tile may be any resolution with the shape 16:9; the page draws it at 1280 × 720. Edges must meet: the map draws no seams over them.
- **The overview** (`art.overview`) is the whole world in one picture, 32:9. Make it again from the tiles when many have changed.
- **The token** is 4 rows (down, up, left, right) of 4 steps, 48 × 68 each.
- **Card pictures** for `502_1` and `502_2` are in `js/gemp-016/cards/CardImages.js`. The two there now are working versions.

A place's `x`/`y` in `tatooine-map.json` is where the building stands, `exitPoint` where the token comes out. If a painting moves a building,
change them there.

## The words of the book

A **step** says where a campaign stands, and is what every `next` holds: `scene:id`, `choose:id`, `game:id`, `brief:id` (a game with a
briefing), `map`, `sneak`, `terminal` or `galaxy`.

An **effect** is one string in a `do` list:

| Effect | What it does |
|---|---|
| `flag:x`, `unflag:x` | remembers or forgets something; `flags` has the words for it in the Galactic State |
| `grant:card*2` | gives cards |
| `keep:card` | gives a card unless the campaign has one |
| `fill:L1` | brings the cards up to a whole deck of the book |
| `pool` | gives one card of the `pool` |
| `reveal:place` | shows a hidden place on the map |
| `at:place` | puts the player there |
| `safe` | no patrols until the player has been somewhere |
| `rank:x` | changes the rank |

`if` and `unless` are lists of flags, on lines of a scene, actions, objectives and achievements. In a line `{name}` is the character's
name, and the portrait `me` their picture.

An **achievement** is earned when the campaign has all flags of its `if` and none of its `unless`. A game in which the rescue came gives
the flag `<game>_rescued`. Two planned ones have no row yet, because nothing can earn them before chapter 1: *Every Name On The List*
(the flags `warned_…` keep count) and *Just A Ride* (`heist_b` with `reluctant`).

## Who the player is

`species` and `professions` in the book: a name, a line of text, and `cards`, the pack of five that the choice gives (`"7_13*2"`). Species
have a `group` they are shown in and a `home`, if the campaign goes there. Each Operative is in the pack of one species. In games with the
book's deck the two packs take the place of its last cards. A campaign has the flags `is:<species>` and `is:<profession>`, so a line of a
scene, an action or an objective can be for one of them only (`"if": ["is:smuggler"]`).

A scene may open with a `crawl` (`title` and `lines`), which rolls up over the stars before its first line.

When steps of the book are taken out or renamed, a campaign that stood at one of them begins again at `start`, with its cards.

## A story game

`scenario` in a game of the book sets the table: `sites` in order, `start` (who stands where, `with` a weapon or passenger), `hands`,
`rescue`, `reinforcement`, `ship` and `lines`. Everything else is the normal rules. SWCCG puts Mos Eisley at the end of the Tatooine exterior
sites, whatever the order in `sites`.

The games have no clock. They are saved like other games against the bot, under the owner `story:…`, and the 15-day cleanup leaves them
alone. Losing the connection, closing the page or "Save and leave" is never a loss.

## Checking a change

`mvn test -pl gemp-swccg-server -Dtest='Story*Tests'`: the book is whole, the decks are legal, both branches can be played to the end, and
every game is played on the real Hall by bots, stopped, and brought back.
