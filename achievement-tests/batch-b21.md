# Batch b21: Epic Events and signature Effects, second half (swccg-guild/work#1698, part of #1673)

Proposal: [proposals/strategy-and-card-types.md](proposals/strategy-and-card-types.md), section "8. Epic Events and
signature Effects", second half.

**Row split.** Section 8 has 24 achiever rows in table order. Batch b20 builds rows 1-12 (Your Focus Determines Your
Reality ... Sent To The Spice Mines, with their inverse rows); this batch builds rows 13-24 (Apology Accepted, Captain
Needa ... Single File, To Hide Their Numbers): 12 achiever rows and 7 inverse rows, all built: 19 rows. No id here is
the kebab-case of a b20 row name, and none is used in `catalog.json` or another `catalog-b*.json`.

- Catalog: `src/gemp-swccg-server/src/main/resources/achievements/catalog-b21.json`
- Detection: `com.gempukku.swccgo.achievements.modules.Batch21Module` (each row at most once per player per game)
- Tests: `src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/achievements/b21/` (68 tests in 19 files, harnesses
  `NeedaTable`, `LukeTable`, `SarlaccTable`, `NecklaceTable`, `LuuuukeTable`, `RescueTable`, `SaberTable`, `CaveTable`,
  `TrapTable`, `GoodAsNewTable`, `HerdTable`); `achaudit.py`: every row meets standard.
- Inverse rows take the victim's side (Dark Side / Light Side) as in earlier batches.

## Built

| Id | Name | Points | Side | How it is detected | Tests |
|---|---|---|---|---|---|
| apology-accepted-captain-needa | Apology Accepted, Captain Needa | 3 | Generic | `LostCardFromTableResult` of an Imperial character whose source card is Report To Lord Vader (earned by its owner), or Apology Accepted / the card titled "Vader" (Premiere Introductory Two-Player Game) losing its owner's own Imperial | Report destiny 3 makes the Stormtrooper lost (Light); Apology Accepted at the end of the battle phase (Dark); Vader's choke destiny 5 (Dark); Report destiny 2 and choke destiny 4 (near misses) |
| i-take-full-responsibility | I Take Full Responsibility | 1 | Dark Side | same Report To Lord Vader loss, earned by the Imperial's owner | Report destiny 3; destiny 2; Imperial lost to your own Apology Accepted (not earned) |
| the-emperors-prize | The Emperor's Prize | 5 | Dark Side | `PlayCardResult` of The Emperor's Prize whose Utinni target 1 is an opponent's Luke | Luke frozen by Carbon-Freezing, Prize deployed on the Emperor; Han frozen instead (Prize not playable) |
| a-prize-for-the-emperor | A Prize For The Emperor | 1 | Light Side | same, earned by Luke's owner | same two |
| now-young-skywalker-you-will-die | Now, Young Skywalker, You Will Die | 5 | Dark Side | `PlacedCardOutOfPlayFromTableResult` / `...FromOffTableResult` of a Luke owned by the opponent of the actor (cause card's owner, else performing player, else the owner of the creature that just ate the card: a creature's attack has no performing player, so `EatenResult` is remembered, as the main watcher does for Gone) | Sarlacc eats Luke (ferocity 6 vs 3); Sarlacc eats a Rebel Trooper |
| spoils-of-yavin | Spoils Of Yavin | 3 | Dark Side | `AttachedCardFromTableResult` of Organa's Ceremonial Necklace to an Imperial of the necklace's owner | Stormtrooper moves to the Jungle and steals it; Stormtrooper stays put |
| coming-aunt-beru | Coming, Aunt Beru | 3 | Dark Side | `LostCardFromTableResult` of a Rebel character whose source card is Luke? Luuuuke!, Rebel owned by the opponent | Rebel Guard (forfeit 1 - 1 = 0) lost; Rebel Trooper (2 - 1 = 1) stays |
| answering-the-call | Answering The Call | 1 | Light Side | same, earned by the Rebel's owner | same two |
| im-here-to-rescue-you | I'm Here To Rescue You | 3 | Light Side | `ReleaseCaptiveResult` whose captive is then at a Death Star (or Death Star II) site; earned by the captive's owner | I'm Here To Rescue You releases a Rebel Trooper at Dark's Detention Block Corridor; at Light's own Detention Block Corridor (also earned); failed attempt captures the spy |
| prisoner-transfer-from-cell-block-1138 | Prisoner Transfer From Cell Block 1138 | 1 | Dark Side | same release at any Death Star (or Death Star II) site, whoever owns the site card; earned by the captive owner's opponent | release at Dark's corridor; release at Light's own corridor (also earns it); failed rescue |
| search-your-feelings | Search Your Feelings | 5 | Dark Side | `PlayCardResult` of I Am Your Father attached to an opponent's Luke | Vader beats Luke, I Am Your Father on Luke; Vader beats Han (not offered) |
| thats-not-true-thats-impossible | That's Not True! That's Impossible! | 1 | Light Side | same, earned by Luke's owner | same two |
| he-will-be-a-jedi-i-promise | He Will Be A Jedi, I Promise | 3 | Generic | `PlayCardResult` of Weapon Of A Fallen Mentor; `PlayCardResult` of a lightsaber deployed from the Lost Pile on its owner's character (Qui-Gon Jinn, Jedi Master); `StolenResult` of a lightsaber taken out of a pile (no `stolenFrom`) onto a character (Aurra Sing) | Qui-Gon deploys his lightsaber from the Lost Pile (Light); Aurra Sing steals Luke's Lightsaber after Luke is forfeited (Dark); lightsaber deployed from hand; Aurra declines (near misses). Weapon Of A Fallen Mentor is detected but has no test of its own |
| failure-at-the-cave | Failure At The Cave | 3 | Dark Side | `PlayCardResult` of Failure At The Cave whose target apprentice is the apprentice of an opponent's Jedi Test on table; new fact `jedi-test-failed` (Jedi Tests #1-#4) while the failer's opponent has Broken Concentration on table | Failure At The Cave on Luke under Great Warrior; Luke fails Great Warrior under Broken Concentration (1 + 4 - 3); fails without Broken Concentration (near miss) |
| whats-in-there | What's In There? | 1 | Light Side | same two moments, earned by the Jedi Test's owner / the failer | same three |
| rigged-to-blow | Rigged To Blow | 3 | Dark Side | `LostCardFromTableResult` of a character whose source card is Program Trap, character owned by the opponent of the trap's owner | Septoid's trap explodes on battle destiny 2 + 1 = 3 characters, Luke lost; destiny 3 + 1 = 4, no explosion, Luke forfeited instead |
| booby-trapped | Booby-Trapped | 1 | Light Side | same, earned by the character's owner | same two |
| good-as-new | Good As New | 3 | Light Side | `PutCardToHandFromOffTableResult` whose action source is the player's Bacta Tank and whose card is a character (Bill, 18 Dec 2026) | Rebel Guard lost to Luke? Luuuuke!, placed on Bacta Tank, taken to hand (Light); near misses: TIE Fighter from Return To Base (earns Patch Her Up only), X-wing from the Lost Pile with It's A Hit! |
| single-file-to-hide-their-numbers | Single File, To Hide Their Numbers | 3 | Dark Side | existing fact `battle-destiny-added` (from `AddBattleDestinyEffect`) whose card is the player's Bantha Herd | Herd adds a battle destiny with a Tusken Raider in the battle (0 -> 1 destiny); only a Stormtrooper there (action not offered) |

## Engine changes (report only; nothing changes game behaviour)

- Jedi Tests #1-#4, `gemp-swccg-cards/.../set4/light/Card4_075.java` (A Jedi's Strength), `Card4_076.java` (Domain Of
  Evil), `Card4_077.java` (Great Warrior), `Card4_079.java` (Size Matters Not): after each "Result: Failed" message
  (failed total and failed destiny draw), `onCardFact(game, playerId, "jedi-test-failed", self)` with the usual
  null check. No result said that a training destiny failed to complete a test. Batch b22 (Jedi Tests #1 to #4) may
  touch the same files; the hook is two lines after each "Result: Failed" message.
- `gemp-swccg-logic/.../timing/results/AttachedCardFromTableResult.java`: two getters (`getAttachedCard()`,
  `getAttachedTo()`); the result had no way to read which card was attached where.

## Questions for Bill / notes

- **Good As New overlaps Patch Her Up** (batch b14, `catalog-b14.json`: "You bring a starship back to hand from
  Docking And Repair Facilities or Return To Base."). Good As New's starship half is the same moment; its new part is
  Bacta Tank. Ruled 18 Dec 2026 (Bill agreed): Good As New is now "You bring a character back to your hand from your
  Bacta Tank.", Light Side ([Bacta Tank](https://wiki.swccg.com/wiki/Bacta_Tank) is a Light card); starships from
  Return To Base / Docking And Repair Facilities earn only Patch Her Up.
- **Prisoner Transfer From Cell Block 1138**: (superseded 21 Dec 2026, see below) any Death Star site counts now.
- **I'm Here To Rescue You**: Death Star II sites count too (the proposal's "How GEMP sees it" says so); the row's
  wording says "a Death Star site".
- **Apology Accepted, Captain Needa**: the Vader 'choke' counts when the source card is titled exactly "Vader" (the
  Premiere Introductory Two-Player Game card and its Virtual reprints); no Darth Vader card chokes.
- **He Will Be A Jedi, I Promise**: any lightsaber deployed on your character from your Lost Pile counts (the
  Decipher card that does it is Qui-Gon Jinn, Jedi Master), and any lightsaber stolen out of a pile onto a character
  (Aurra Sing's text).

## Not built

None.

## Changed by Bill 21 Dec 2026

- Changed by Bill 21 Dec: Prisoner Transfer From Cell Block 1138 reads "An opponent releases a captive from a Death Star site.": any Death Star site, whoever owns the site card; the captive owner's opponent earns it.
