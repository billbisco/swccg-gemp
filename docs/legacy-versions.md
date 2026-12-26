# Pre-errata Legacy versions

Older (pre-errata) texts of Players Committee Virtual Block ("Legacy") cards, playable in **Anything Goes only**.
The **Legacy** format always uses the latest text of every card.

## Id scheme

| | Current card | Pre-errata version |
|---|---|---|
| Set | published sheet set 1200–1292 (e.g. 1261 = Block 6.1) | sheet set **+ 1000** (2200–2292, e.g. 2261) |
| Number | sheet number `n` | `n` for the first older version, `n + 1000` for the next, `n + 2000` … |
| Example | `1261_33` Dark Waters & Krayt Dragon Bones | `2261_33` (Sep 2009 slip text) |
| Class | `cards/set1261/dark/Card1261_033.java` | `cards/set2261/dark/Card2261_033.java` |

- `LegacyVersion.currentPrintingIdOf("2261_33")` → `"1261_33"`; `LegacyVersion.versionIdOf("1261_33", 0)` → `"2261_33"`.
- Always mirror the **published sheet id** (12xx), even when the current card's class lives in set 601
  (blueprintMapping alias), e.g. a version of `1240_8` is `2240_8`.
- **k = 0 is the first older version added** for a card; a later addition takes the next free k (+1000).
  The date order is in the metadata (`printedOn`), not the id.
- The card pool looks at k = 0 .. 5 (`LegacyVersion.MAX_VERSIONS_PER_CARD`; raised from 5 to 6 in batch B41 for Dark Waters, which has six older versions).

- A version may differ from its current card only in a printed stat or icon (Bill: "a change is a change is a change"),
  e.g. Dewback (V) `2210_80` printed MANEUVER 4 where the errata'd card has ARMOR 4. A rename alone is a version too:
  Ice-Heart `2271_5` has the current Ysanne Isard text and differs only in its display title.
- **No change, no errata (Bill, 2026-11-08):** a text that differs only in icon notation (the 2012–13 PC website card
  list spells out or drops icons: "[Pilot] 2", ▼/▲, Immune to Alter) is not a version. The 54 ids that existed only
  because of such texts are aliased in `blueprintMapping.txt` (`RemovedLegacyVersionIdsIconLossTests`).
- **Every publication is a version (Bill, 2026-11-11):** a text that a later document printed again word for word is still a
  version of its own, in date order. E.g. Katana: original `2240_60` (2009 release sheet), PC-E1 `2240_1060` (2012 card
  list), PC-E2 = the 2013 Master List, which repeats the original words, = the current card `1240_60`. So a version may
  have the current card's exact text when another version of the card differs (`LegacyVersionsTests.republishedLater`).
- **Retired version ids:** if a version id that was already released stops being a version (its text became the
  current card's), keep it as an alias of the current card in `blueprintMapping.txt` (after `# END legacy`) so saved
  decks still load, e.g. `2220_161,1220_161`. The version pool skips aliased ids.

## Ids without a class (24 December 2026)

A printing whose words and stats repeat a coded version gets an id of its own but no class: an alias line in
`blueprintMapping.txt` and an image in `CardImages.js`. A deck that names the id loads the coded version. The deck
builder does not list it.

- **PC card images of Virtual Blocks 1-4** (wiki pages "(PC 2013 card)"): the next free 22xx id of the card, for example
  `2210_1,601_179`. Before adding one, compare the title, dot, destiny and stats on the image with the version it plays as.
- **Virtual Shields:** `1200_19` to `1200_30` are the V slips of the May 2013 sheet, in sheet order (Dark, then Light). They
  are classes, because the slip goes on the Effect and so has the Effect's destiny. `2200_19` to `2200_30` are the same
  shields on the PC shield lists of 2007-2009. `2200_31` is Ultimatum (V), which has no slip; `1200_31` stays unused.
- `2200_2`, `2200_4` and `2200_12` are printed without the uniqueness dot, unlike their current cards
  (`LegacyVersionsTests.PRINTED_WITHOUT_A_DOT`).
- A PC card image with another destiny than the Master List slip is a class of its own: `2200_1001` Firepower (V),
  `2200_6` Affect Mind (V) (`2200_1006` is the same card image), `2200_16` After Her! (V). The slip is the current card.
- Do, Or Do Not and Come Here You Big Coward (`1100_4`, `1100_11`, `1200_29`, `1200_21` and their `2200_x` aliases) are not
  unique: their Effects print no dot. `LegacyShieldFacesTests` checks the destiny and dot of every shield picture.

## Previews

A Players Committee preview with its own wording is a version with the label `Preview`: `2261_47`, `2261_59`, `2261_3067`,
`2261_3071`, `2261_3082`, `2261_4040` (30 May 2009) and `2283_9`, `2283_25` (December 2012). Only their text survives, so
each shows a CardMaker image of its text (`2261_47`: the closest published picture).

## AI printings (Bill, 2026-11-08)

An alternate-image (AI) printing that had its own published text gets its own version cards ("Why wouldn't they?
They are a different image"). An AI printing is the same card as its base printing (title, uniqueness, persona,
deck counts, bans).

- **Version id:** the AI printing's id through the same scheme, keeping the suffix: `1250_45ai` → `2250_45ai`
  (k = 0), `2250_1045ai` (k = 1); class `cards/set2250/light/Card2250_045ai.java` (the class loader pads the number
  and keeps `ai`). An AI printing with a plain numeric id uses the plain scheme: `1240_3` (Juno Eclipse AI) → `2240_3`.
- `currentPrintingId` is the AI printing (`1250_45ai`); `LegacyVersion.currentPrintingIdOf("2250_45ai")` → `1250_45ai`.
- **Class:** extend the base printing's version (`Card2250_045ai extends Card2250_045`) and call `setLegacyVersion`
  with the AI printing's id and source; the text, behaviour and dates are the base version's (errata apply to the card,
  not to one printing). The card pool lists AI versions next to the others (it tries `n` and `nai` for every sheet number).
- **Image:** the AI image that shows that text. If none shows it, reuse the current AI image and list the card as
  needing a CardMaker image.
- **Own current class (only when needed):** an AI printing whose latest text differs from its base card's gets a class
  `cards/set12xx/<side>/Card12xx_NNNai.java`; remove its `12xx_NNai,…` alias from `blueprintMapping.txt`. Deck counts and
  bans still count it as the base printing (`LegacyIds.withoutAlternateImageSuffix` in
  `DefaultSwccgFormat.sameCardBlueprintId`). None needed so far (2026-11-08): every AI printing's latest text is its base
  card's latest text.
- **Virtual Modern ALT printings (deck id `NNN_N^`):** they play as the base card, except when the current ALT
  image words the game text differently: then the ALT printing gets a class `cards/setNNN/<side>/CardNNN_NNNai.java`
  extending the base class with the image's words, and the library loads it for `NNN_N^`
  (`SwccgCardBlueprintLibrary.alternateImageClassId`; ids with a `blueprintMapping.txt` alias are left alone). Done:
  `200_20ai` Luke Skywalker (V) (ALT) (wording only, 13 Nov 2026).
- Done: `2240_3` (Juno Eclipse AI), `2240_8ai` (Galen Marek AI; retired in batch B39 — one AI version, aliased to `1240_8ai`), `2250_2ai` (Aurra Sing AI), `2250_44ai`
  (Master Qui-Gon AI), `2250_45ai` (Mace Windu AI), `2281_30ai` (Supreme Chancellor Valorum AI).

## Formats

- `swccgFormats.json`: Anything Goes lists sets 2200, 2210, … 2292 (all 18 sheets, so new versions need no format
  change). Legacy does not list them, so a version is "from set banned in this format" there.
- Deck builder: versions are in the default collection and in Anything Goes format searches; the Set filter has
  "Legacy (pre-errata versions)" (`set:legacy_versions`).

## Same card

A version keeps the current card's title (a different printed name is its Display Title, display only, see "Display Title"), uniqueness, persona, side, type and `ExpansionSet` (the sheet it was printed
on), so uniqueness, persona and "title" rules see one card. Deck counts (restricted list, bans) count a version as its
current printing (`DefaultSwccgFormat.sameCardBlueprintId`), and banning the current card bans its versions.

## What a slip keeps of its host card (24 December 2026)

A Virtual slip covers only a part of the card that its margin line names. Everything that stays visible belongs to the
Virtual card, and the class must have it:

- **Set icon:** the host card's set icon and [Episode I] icon, not the icon of another version of the same character.
  A slip that covers the whole face prints its own icons; then the slip decides.
- **Lore**, with the characteristics that it gives (leader, spy, senator, species and so on), and those that the title or
  the picture gives (captain, female).
- **Uniqueness dots** of the uncovered title bar. `1108_27o` Bantha Herd (V) stays •• although the caption of its 2004
  slip has one dot: the Special Edition title bar has two, and so has the 2006 remaster.

Check the lore against a picture of the host card, because some base classes have typing errors.
`cards/VirtualHostCardTests.java` lists the cards that were corrected.

## Display Title

**Rule (Bill, 2026-11-11):** a card's title (`getTitle()`) is its label, "(V)" included for a Virtual card: "Bail
Organa (V)", "Admiral Ackbar (V)", even when the face prints something else ("Bail Organa", "Admiral Ackbar"). The
face's wording is the card's **Display Title**, set only on cards where it differs. "(V)" never changes the game title:
Virtual cards "are considered to have the same title as the original card (thus meaning they are identical cards for
game purposes)". Hunt Down and Hunt Down (V) are both Hunt Down; Luke Skywalker and Luke Skywalker (V) are both lost to
Monnok. So the Display Title is display only, and every rule (uniqueness, persona, title matching, deck limits) uses
`getTitle()`.

Some versions were printed under an older name (e.g. Grievous, Hunter Of Jedi was printed as Cyborg Commander, Hunter
Of Jedi). Keep the class title the current card's title and add one line after `setLegacyVersion(...)`:

```java
setDisplayTitle("Cyborg Commander, Hunter Of Jedi");
```

- Display only: the game log (card links and full names), deck lists, deck validation messages, the deck builder's
  name sort and the `title` attribute of deck/delivery XML show the Display Title (`GameUtils.getFullName`,
  `getCardLink`, `GameUtils.getDisplayTitle`). In-game card info adds "Printed as <display title>; the same card as <current
  title> for every rule".
- Rules never see it: `getTitle()`/`getTitles()` stay the current title, so uniqueness, persona, `Filters.title`,
  `titleContains`, `sameTitle`, deck limits and cards that name the current title all treat the version as the current
  card. `GameUtils.getRulesFullName` gives the current name.
- Deck builder name search finds the version by either name.
- Write it without uniqueness dots, as printed on the release sheet slip (`printed_title` in
  `ai-team-skills/shared/gemp-legacy-cards/versions/legacy-versions-v3.json`), including "(V)" when the slip has it.
  **"(V)" follows the face (Bill, 2026-11-10):** the sheet's heading over the slip says whether the title has
  "(V)" (the title bar never prints it): "Galen, Secret Apprentice (V)", "Booster's Star Destroyer (V)", but
  "Mara Jade With Lightsaber", "He Is Not Ready & Imperial Propaganda". The full name shows a Display Title exactly as
  given; no " (V)" suffix is added to it even when the current card has one (`isDisplayTitleComplete`). A current card
  whose Master List heading has no "(V)" does not call `setVirtualSuffix(true)` (e.g. Admiral Motti, Battlestation
  Coordinator). Checked by `LegacyVInTitleTests`.
  Only the versions printed before the rename get it (the Master List renames are 2013-04-27); a later version printed
  under the current name has none. On a version, call `setDisplayTitle` after `setLegacyVersion`.
- Names inside game text (Black Leader, Fallen Jedi, Cyborg Commander in other cards' text) are text, not titles.
- Checked by `LegacyVersionDisplayTitleTests`.

### Accented printed titles (Bill, 2026-11-12)

Any card may have a Display Title, not only a Legacy version. Cards whose face prints accents keep the plain title for
every rule and show the printed spelling: `setDisplayTitle("Padmé Naberrie")` right after `super(...)`. Without
`setLegacyVersion` the Display Title is only the printed spelling of the title, so the full name still gets " (V)"
when the card has it ("•Padmé Naberrie (V)"). Cards: 11_8, 11_9, 203_10, 203_36, 1111_13, 601_55 (= 1250_48,
1250_48ai) Padmé Naberrie; 1116_4, 1250_52 Senator Padmé Amidala; 12_24 Ric Olié; 14_29 Ric Olié, Bravo Leader;
12_25 Sabé; 12_26 Saché; 12_33, 201_7 Yané; 200_11, 601_223 (= 1291_40) Dormé; 207_2 Chirrut Îmwe; 209_40 Vaneé.

Name search (deck builder `name:` filter, `SortAndFilterCards.nameContains`): case-insensitive; a word typed without
accents ignores accents in card names ("padme" finds Padmé), a word typed with an accent matches only that accent
("Padmé" finds Padmé, not a plain "Padme"). Checked by `AccentedDisplayTitleTests`.

## Display

- `setLegacyVersion(new LegacyVersion(currentId, label, source, printedOn, supersededOn))` in the constructor.
- **Label (Bill, 2026-11-08):** the original printing has **no label** (pass `""`). Every later version is `<Issuer>-E<n>`: `PC-E1`, `PC-E2`, … (`D-E1` for Decipher); n counts every published change to the card, rephrases included, in date order. Rephrase-only versions get their own card too ("a change is a change is a change").
- A non-empty label is appended to the full name everywhere (game log, deck validation): `Rogue Insertion [PC-E1]`; an original shows the plain title.
  In-game card info shows `Version: <label or Original printing> (<source>; Anything Goes only)`.
- Image: the wiki slip crop of the release sheet that printed that text (the wiki page's `image2` file), added to
  `CardImages.js` after `// END legacy`. Get the URL from the wiki API:
  `https://wiki.swccg.com/api.php?action=query&prop=imageinfo&iiprop=url&format=json&titles=File:<image2>`
  (reachable from Bill's PC shell). Check by eye that the slip shows the old text; if no published image shows it,
  make a CardMaker image of that text (ai-team-skills `shared/swccg-cardmaker/LEGACY-VERSION-IMAGES.md`), upload it to
  the wiki and use its URL (batch method, Bill 2026-11-08: every version shows its own text).
- `printedOn` / `supersededOn` are for the period-accurate formats epic (swccg-guild/work#225). When the exact errata
  date is unknown, use the Virtual Cards Master List date (2014-02-04) as an upper bound and say so in the source.

## Current card image (Bill, 2026-11-08)

The current card (12xx/601 id) must show the **latest** text. The generated `// BEGIN legacy … // END legacy` block in
`CardImages.js` takes the PC's card image, which often shows the original text. When it does, add an override line
for the current id in the "Current Legacy cards whose image … shows an older text" section right after `// END legacy`
(a later key in the object literal wins, and the generator only rewrites the block between the markers). The URL is
the published image of the latest text, or a CardMaker recreation uploaded to the wiki
(`shared/swccg-cardmaker/LEGACY-VERSION-IMAGES.md` in ai-team-skills). Example: `1210_124` Faithful Service (V),
PC-E1 → `VB1-123-Faithful_Service-PC-E1-cardmaker.png`; its original version `2210_124` keeps the release-sheet slip.

## Checklist: add a pre-errata version

1. Find the old text and its source (release sheet slip, date) — e.g. `ai-team-skills/shared/gemp-legacy-cards/SLIP-TEXT-AUDIT-2026-11-07.md`.
2. Pick the id: sheet set + 1000, same number (or + 1000 per extra older version). Check the id is free.
3. Copy the current class to `cards/set22xx/<side>/Card22xx_NNN.java` (or restore the old class from git history),
   rename the class, set the old game text/behaviour, keep title/uniqueness/persona/`ExpansionSet` the same, and call
   `setLegacyVersion(...)`. Reuse the current card's `GameTextActionId`s; add new ones only at the end of the enum.
   If the version was printed under an older name, add `setDisplayTitle("…")` (see "Display Title").
   "X is an Out Of Play Interrupt": `ChangeCardSubtypeModifier(self, <X>, CardSubtype.OUT_OF_PLAY)` alone places X out
   of play when completed (`getInterruptType` honours it); no `InterruptPlacedOutOfPlayWhenCompletedModifier` needed.
4. Add the image line to `CardImages.js` (after `// END legacy`).
5. Tests in `src/test/.../cards/set22xx/<side>/Card_22xx_NNN_Tests.java`: identity with the exact old text and version
   info, gameplay tests for each clause that differs from the current card, and a uniqueness test with the current
   card. `LegacyVersionsTests.EveryImplementedVersionIsTheSameCardAsItsCurrentPrinting` checks every version
   automatically (same title/uniqueness/persona/etc., differs in game text or printed stats/icons, label in full name); add the id to
   `PILOT_VERSIONS` there only if you want the explicit format/deck-builder checks.
6. Nothing else: formats, card pool and the set filter pick the new class up by id.

## Card details in the deck builder

Right-click a card (hold it on a phone, or press I on it) for its details: the text GEMP plays, the formats whose deck
check accepts it, and every version with its date and wiki page (`Card:<id>`). `CardDetails` (server) finds the versions
from the card pools, so a new text state or Legacy version is listed without further work.

# Text states of one printing (Decipher-era errata)

The same idea for any printing, not only Legacy sheets: an older **text state** of a card is its own blueprint, playable
in **Anything Goes only**. Id design: ai-team-skills `shared/swccg-card-identity/SKILL.md`, "Text states of one
printing (errata)".

## Ids

| Id | Text | Example |
|---|---|---|
| bare `<set>_<n>` | the card's current text (unchanged) | `2_45` Blast The Door, Kid! |
| `<set>_<n>o` | as first published (print) | `2_45o` (A New Hope, 1996) |
| `<set>_<n>d` | Decipher's last word (1998 Glossary / 2002 Supplement) | `2_45d` (Glossary 2.0, Nov 1998) |
| `<set>_<n>o1` … `o9` | intermediate revisions in date order, only when a printing has more than three states | |

- The state letter is part of the blueprint id. An AI printing keeps `ai` before it (`1250_45aio`); a back side keeps
  `_BACK` after it (`7_100d_BACK`).
- **Loader:** `SwccgCardBlueprintLibrary` resolves `2_45d` to class `cards/set2/light/Card2_045d.java`
  (`TextState.paddedCardNumber`). A state whose text equals another id may instead be an alias line in
  `blueprintMapping.txt` (`2_45o,2_45`); list the id in `textStates.txt` to offer it in the card pool with its own
  picture (as the Reflections Gold originals). An id with a state letter and no
  class or alias is an unknown card (it no longer crashes the loader).
- `TextState.currentIdOf("2_45d")` → `"2_45"`; `TextState.textStateIdOf("2_45", "o")` → `"2_45o"`.

## Same card

A text state keeps the bare card's title, uniqueness, persona, side, type, set and rarity, so uniqueness, persona and
title rules see one card. Deck counts (restricted list) and bans count it as the bare card
(`DefaultSwccgFormat.sameCardBlueprintId`), and banning the bare card bans its text states.

## Metadata and display

`setTextState(new TextState(currentId, label, source, printedOn, supersededOn))` in the constructor.

- **Label:** `Printed` for `o`; `<Issuer>-E<n>` for an errata (`D-E1` = Decipher's first errata, as for Legacy
  versions). The full name shows it: `Blast The Door, Kid! [D-E1]`. In-game card info adds
  `Text: D-E1 (<source>; Anything Goes only)`.
- `printedOn` / `supersededOn`: dates for the period-accurate formats (swccg-guild/work#225); use an upper bound and
  say so when the exact date is unknown.
- `setDisplayTitle(...)` works for a text state printed under another name, as for Legacy versions.

## Formats and deck builder

- A format allows text states with `"textStates": true` in `swccgFormats.json`. Only Anything Goes has it; every other
  format rejects a text state ("Deck contains an older text of a card …"), even when it lists the card's set.
- Card pool: the ids in `gemp-swccg-cards/src/main/resources/textStates.txt` (`TextStateCardPool`) are in the default
  collection and in Anything Goes format searches. Deck builder set filter: "Older card texts (printed / Decipher
  errata)" (`set:text_states`).
- Not built yet: a format **text era** that rewrites bare ids to the state in force on a date (identity skill,
  swccg-guild/work#11), and a deck-load rewrite of states to bare for "latest" formats.

## Checklist: add a text state

1. Find the text and its source on the wiki (the card's article and its `(Errata)` article: `card_uid`, game text,
   errata history, image).
2. Pick the id: bare id + `o`, `d` or `o<n>`.
3. Add `cards/set<N>/<side>/Card<N>_<NNN><state>.java`: copy (or extend) the bare class, set the state's game text and
   behaviour, keep title/uniqueness/persona/set/rarity, and call `setTextState(...)`. If the state plays exactly as
   another class, extend it and change only the text and the text state (e.g. `Card2_045d extends Card2_045`).
4. List the id in `textStates.txt` (`TextStatesTests.EveryTextStateClassIsListedForTheCardPool` checks it).
5. Image: add `"<id>":"<url>"` to `CardImages.js` after `// END legacy` (the wiki file that shows that text, from
   `https://wiki.swccg.com/api.php?action=query&prop=imageinfo&iiprop=url&format=json&titles=File:<file>`). Run
   `dupcheck.py` and `node src/test/js/cardImageUrlTests.js`.
6. Tests: a card test with the exact text, stats and text-state info, a gameplay test for each clause that plays
   differently from the bare card, and a check that the bare card is unchanged (e.g.
   `cards/set2/light/Card_2_045_TextStates_Tests.java`). `TextStatesTests` checks every listed state is the same card
   as its bare printing.

Done: `2_45o`, `2_45d` (Blast The Door, Kid!). As printed, `2_45o` excludes only the leaders and characters of
ability > 2 in the battle when it resolves; the 2002 Glossary Supplement added that ones introduced later are excluded
too, which `2_45d` and the bare `2_45` do.

A New Hope (tests `cards/set2/Card_2_ANH_TextStates*_Tests.java`): printed texts that play as the bare card
`2_5o 2_9o 2_35o 2_39o 2_58o 2_60o 2_61o 2_66o 2_70o 2_71o 2_73o 2_76o 2_93o 2_94o 2_95o 2_99o 2_109o 2_113o 2_125o
2_135o 2_136o 2_149o 2_152o 2_156o`; Decipher Glossary texts `2_35d 2_42d`. Printed behaviour that differs: pilots
that add power only to "any starship he pilots" (`2_3o 2_8o 2_21o 2_23o 2_85o 2_88o 2_98o 2_103o 2_104o`; the errata
says "anything", so vehicles too), Grabbers printed without the Grabber icon (`2_33o 2_41o 2_127o 2_128o`), Undercover
printed without "(Immune to Alter.)" (`2_40o 2_129o`, `removeImmuneToCardTitle`), and Stunning Leader excluding only
the characters in the battle when it resolves (`2_140o`, as `2_45o`).
Done (TS-LATE, Reflections II through Theed Palace and the premium sets; tests
`cards/set106/Card_106_TextStates_Tests.java`, `cards/textstates/LateSetsTextStatesTests.java`): printed (`o`) states
`106_1o` Arleil Schous and `106_11o` Chall Bekan (add 2 to power of starships they pilot only), `106_7o`, `106_10o`,
`106_13o`, `106_15o`, `110_7o`, `11_71o`, `11_88o`, `11_25o`, `14_66o`, `10_15o` (wording only),
`12_37o`, `12_128o`, `12_131o` (no Grabber icon), `13_29o` Leia, Rebel Princess (non-alien must be present),
`13_62o` Conduct Your Search (takes a 'door' card into hand once per turn) and `13_92o` Thok & Thug (any battle
opponent initiates; adds to his own power).

Done (Virtual Modern, PC card images; tests `cards/set201/dark/Card_201_030_Tests.java`): Imperial Enforcement
`201_30o` (original PC image, 12 July 2020; the E1-marked image of 3 October 2022 prints the same words) and `201_30o1`
(PC-E2 image, 12 December 2022: the redraw has no "during battle"); bare `201_30` = the 20 December 2022 image ("Once
per turn during battle"). Bill (12 Nov 2026): the wording on the PC card image takes precedence over the PC card data;
other Virtual Modern bare texts fixed to their current image are checked in `cards/VirtualImageWordingTests.java`.
Second pass (12 Nov 2026): every current version in ai-team-skills `versions/vm-versions.json` (405 families; title,
uniqueness, stats, icons and game text read from the current Holotable image). Behaviour changed only where the image
plays differently: Like My Father Before Me `202_5` (Lightsaber download "once during your turn", was once per turn in
either turn) and Jakku: Rey's Encampment `204_29` (all text on the Light Side, so its weapons immunity is Light Side
text). No older text state was added: the other changes are wording only.
Third pass (13 Nov 2026): the current versions in `vm-versions.json` recorded by vm-b2, vm-c2, vm-a4 (ALT) and vm-d2
(219 entries), read from the current Holotable image (OCR of every image, then each difference looked at). Wording fixed
on 29 cards (tests `cards/VirtualImageWordingTests.java`); Luke Skywalker (V) (ALT) has its own wording (`200_20ai`).
Behaviour: Luke Skywalker, The Emperor's Prize `205_14` follows its E1 images (16 Aug 2023): it plays at start of game
from outside your deck if Your Destiny is on table and suspended (the player chooses to reveal it; Bring Him Before Me
is no longer needed), is placed under your Starting Effect if not revealed (was: out of play), flips when Vader is here
(was: present), and may be placed in Reserve Deck (tests `cards/set205/dark/Card_205_014_Tests.java`). Cad Bane (ALT)
prints the regular card's text, so `203_24^` plays the regular class.
Fourth pass (13 Nov 2026): the current versions in `vm-versions.json` recorded by vm-b3, vm-b4, vm-c3, vm-d3 and vm-fix
(353 families, 362 current images including backs and ALT printings: Virtual Sets 7-10 and 12-20, Virtual Set 0 shields),
read from the latest Holotable image (OCR of every image, then each difference looked at). Wording fixed on 68 cards and
lore on 6 (tests `cards/VirtualImageWordingTests.java`). Behaviour: Ambush (V) `210_2` targets three related
battlegrounds occupied by your clones (system or sites); Steadfast `214_9` equalizes Force icons only at an [Episode VII]
system; Meditation `213_47` compares characters participating in the battle; Shadow Collective `213_32` downloads only
[Set 13] Maul; The Falcon, Junkyard Garbage back `204_35_BACK` has no Scomp link icon. Also Black 3 `210_28` (bottom-of-deck destiny draws during any battle while DS-61-3 pilots it), Death Star Reactor Terminal `210_43` (once during your turn, in any phase) and Lieutenant Venka `209_38` (your Imperial just won a battle at a related site). Every ALT printing in this pass
prints its base card's wording, so no new `CardNNN_NNNai` class was needed.

Done (Virtual Modern, Virtual Sets 1-8, 24 Dec 2026; tests `cards/set20N/*/Card_20N_NNN_TextStates_Tests.java`, helpers
`cards/textstates/TextStateScenarios.java`): first printings and older errata that play differently from the current card:
`201_31o 201_41o 203_11o 203_11o1 203_12o 203_13o 203_14o 203_18o 203_19o 203_19o1 203_19o2 203_26o 203_28o 204_10o 204_15o
204_18o 204_29o 204_32o 204_32o1 204_32o2 204_35o 204_40o 204_40o1 204_41o 204_47o 204_57o 204_57o1 205_14o 205_18o 205_23o
206_11o 206_14o 207_14o 207_15o 207_17o 207_23o 207_25o 208_23o 208_25o 208_25o1 208_25o2 208_32o 208_33o 208_33o1 208_34o
208_46o 208_49o`. Read this way: "Luke may not be captured by Bring Him Before Me unless there are 2 or more cards stacked on
Insignificant Rebellion during any move phase" (`208_25o`, `208_25o1`) = captured only in a move phase with two or more cards
stacked; "stack a card from hand" without "face down" = face up. `203_11o` is reconstructed (no copy of the first printing is
known): the 2016 errata notice says which two immunities it added. Hoth: Ice Plains (5th Marker) (V): the current image (E1,
30 August 2022) prints "Ice Storm is canceled at Hoth sites" on the Dark Side; bare `208_49` now follows it and `208_49o`
keeps it on the Light Side. No state for wording-only texts: `203_31` Coruscant, `204_34`, `205_13`, `207_13` (first titled
I Can Take Care Of Myself), `207_21` ("suspended" / "canceled"), `207_27`.
Done (Virtual Modern, first texts found by the check of all versions, 26 Dec 2026, swccg-guild/work#257; tests
`cards/textstates/VirtualModernFirstTextsTests.java`): `200_15o` Harc Seff (V) (your leaders deploy -2 to same site), `200_35o`
Anger, Fear, Aggression (V) and `200_110o` Knowledge And Defense (V) (at most 15 cards; only a Defensive Shield may be played
from there), `701_16o` Jabba's Prize (V) (takes one of those 15), `200_108o` Imperial Decree (V) (Light Side icons for 1 Force, no
battle destiny), `200_42o` K'lor'slug (V) (characters only; Bad Feeling Have I), `200_78o` Darth Vader (V) ("a" Black Squadron pilot,
also an opponent's), `200_127o` Black 2 (V) (the two cancels work without a battle), `208_37o` Vice Admiral Resdox (first name of
Captain Peavey: an admiral, no captain) and `214_7o` Ochi (not from Lost Pile). No state for wording only: the 2021 E card of Yoda,
Master Of The Force (V) ("as a regular move" without "(for free)": the relocation costs nothing with either text).
Done (24 Dec 2026, A New Hope 2_38 on and Hoth Light; one test class per card, `cards/set2|set3/*/Card_<set>_<nnn>_TextStates_Tests.java`):
Done (24 Dec 2026, A New Hope from 2_38 and Hoth Light; one test class per card, `cards/set2|set3/*/Card_<set>_<nnn>_TextStates_Tests.java`):
texts that play differently from the bare card. Interrupts and Effects: `2_38o 2_42o 2_44o 2_48o 2_50o 2_50d 2_53o 2_57o 2_117o 2_118o
2_132o 2_139o 3_42o 3_43o 3_44o 3_50o`; characters, starships and vehicles: `2_69o 2_82o 2_84o 2_92o 2_97o 2_100o 2_107o 2_154o 3_3o
3_4o 3_16o 3_17o 3_19o 3_24o 3_26o 3_67o`; devices and weapons: `2_80o 2_111o 2_112o 2_115o 2_160o 3_71o 3_75o 3_76o 3_77d`. What differs is
in each class comment. Readings used for all of them: "any" follows the rule under "Any" below;
"at same location / site" also covers cards aboard vehicles and starships there, "present" does not; a printed "during your control
phase, may" has no per-phase limit (as `2_126o`); a move not called a regular move is an additional move (`3_19o`); "must come from
Reserve Deck only" (`2_97o`) ends the loss when the Reserve Deck is empty (`ModifierFlag.FORCE_DRAIN_LOST_FROM_RESERVE_DECK_ONLY`).
Wording only, so no class: `2_49o 2_52o 2_76d 2_100d 2_101o 2_115d 2_116o 2_131o 2_133o 2_134o 2_136d 2_142o 2_157o 3_64o 3_70d
3_79o 3_81o 3_87o`.

### Printed weapons (o)

Decipher's printed weapons (1995–1998) say "Character hit if destiny > ability. Vehicle hit if destiny > maneuver or
armor" and "deploy on any warrior"; the Decipher Glossary 2.0 (November 1998) rewrote them to "Target hit if destiny >
defense value", added creature targets and "your warrior". Rules that decide how the printed text plays (Glossary 2.0):

- "any warrior" is still your own warrior: "You may not deploy weapons or devices on your opponent's characters
  (unless specifically allowed to by the card itself)" ("weapons — deploying and carrying").
- A character's defense value is its ability or armor, whichever is higher; a vehicle's or starship's is its armor or
  maneuver ("defense value"). So printed "ability" differs for armored characters (and droids), and printed "armor"
  / "maneuver" for a starship or vehicle is its defense value.

`FireWeaponActionBuilder` options for these states (the default is unchanged):

| Option | Printed text |
|---|---|
| `characterDefenseValueIsAbility()` | a character target is compared to its ability (every hit, capture, lost, forfeit and Jawa Ion Gun check in the builder) |
| `ionHitLosesAllWeaponsAboard()` | ion cannons: "all weapons aboard target are lost" (also weapons on cards aboard) |
| `hitsCardsAtSiteNotOnlyPresent()` | Concussion Grenade: cards "at that site" (also aboard vehicles and starships there) |
| `captureIsTargetOwnersChoice()` | Zuckuss' Snare Rifle: "Character may be immediately captured" (the target's owner chooses) |

A printed weapon that names no creature target targets no creatures; Bowcaster and the two hunting rifles fire at
characters (hit by ability) or creatures ("immediately lost") as two actions.

Done (tests `cards/PrintedWeaponTextStatesTests.java` one per state, `cards/PrintedWeaponTextStatesGameplayTests.java`):
- Play as the bare card (wording only): `1_158o 1_159o 1_313o 1_315o 1_323o 2_158o 2_161o 3_72o 6_90o 6_176o 6_180o`.
- Character compared to ability, no creatures: `1_152o 1_153o 1_154o 1_156o 1_311o 1_312o 1_317o 1_319o 1_320o`
  (`1_320o`: either player's power droid or fusion generator), `2_78o 2_159o 3_74o 3_77o` (exactly two characters),
  `3_80o 3_158o` (targets only at an adjacent site), `3_159o 3_161o 4_174o 4_176o 4_178o 5_89o 5_90o 5_179o 5_180o
  6_89o 6_174o 6_175o 6_177o 6_178o`.
- Creature lost, character hit by ability: `2_77o 2_79o 2_162o`. Ion cannons: `1_318o 2_81o 3_78o`. Concussion
  Grenade: `3_73o`.
- Built after Bill's ruling of 12 Nov 2026 (ai-team-skills RULINGS.md "printed-text readings"; tests
  `cards/textstates/RuledTextStates*Tests.java`): the four Premiere lightsabers `1_155o 1_157o 1_314o 1_324o`
  ("use as follows: … OR …" lists two separate abilities, as the bare cards play them; characters hit by ability, no
  creatures) and Zuckuss' Snare Rifle `4_180o` (may target any card, only a character or creature is affected;
  "may be immediately captured" is the target owner's choice, `captureIsTargetOwnersChoice()`; a vehicle target still
  counts as the rifle firing for Jabba's Through With You). Timer Mine (`1_162`, `1_322`) has no errata.

### Premiere and A New Hope, printed texts that play differently (24 Dec 2026)

Tests `cards/textstates/PremiereNewHopePrinted*Tests.java`. Texts read from the card scans.

- Light: `1_11o 1_33o 1_36o 1_37o 1_48o 1_49o 1_59o 1_75o 1_79o 1_88o 1_97o 1_117o 1_123o 1_160o 1_161o 2_16o 2_18o 2_25o
  2_27o 2_31o`. Dark: `1_164o 1_175o 1_187o 1_188o 1_195o 1_199o 1_203o 1_209o 1_211o 1_212o 1_214o 1_218o 1_243o 1_245o
  1_265o 1_270o 1_271o 1_282o 1_316o 1_321o`. Errata texts: `1_88d` (still cancels the battle), `1_199d` (Imperial Blaster
  or Blaster Rifle only), `1_199o1` (PC card marked E, 2018: any blaster, not 4-LOM's Concussion Rifle), `1_321d`.
- "at a system" excludes sectors; "at same site" / "at same location" includes characters aboard an enclosed vehicle,
  where the errata says "present".
- "any starship" / "any astromech" on a **device** is your own, as on weapons (see "Printed weapons"); "any character" on an
  **Effect** is either player's (as `1_221o`). "any just-lost capital starship" (Escape Pod, Evacuate?) is either player's.
- Seekers: move during your control phase and find targets at the same location (`AbstractSeeker.movesDuringYourControlPhase`,
  `getTargetProximityFilter`). "Han or alien of ability < 3": the limit applies to the alien only. Decipher's 1998 text of
  Leia Seeker says "Leia or a warrior of ability < 3", its 2002 text of Luke Seeker added a limit for Luke, and the
  printed Luke Seeker could not find the Premiere Luke (ability 4) otherwise.
- Immunity to weapon destiny < X (Plastoid Armor): `ImmuneToWeaponDestinyLessThanModifier`; a total weapon destiny below X has
  no result. A number the weapon adds in its own comparison ("hit if destiny +1 > ...") is not part of the weapon destiny.
  With several targets in one firing the weapon is stopped only if all of them are immune.
- Wording only, no state: `1_2 1_25 1_57 1_65 1_85 1_91 1_149 1_150 1_151 1_193 1_204 1_206 1_288 1_309 1_310 2_12 2_15
  2_32` as printed, and Decipher's `1_19 1_75 1_168`. "May carry N passengers" is the current 1 driver and N - 1
  passengers. "May relocate only to planet sites" equals "cannot move to mobile sites": every site is one or the other.

### Printed readings ruled by Bill (12 Nov 2026)

ai-team-skills RULINGS.md "printed-text readings"; tests `cards/textstates/RuledTextStatesTests.java` (text, dates,
same card) and `RuledTextStatesGameplayTests.java`.

- `102_1o` For Luck: printed "exclude X Jedi" includes Dark Jedi and works on either player's characters, your own
  included (`Card102_001.getExcludableFromHighestAbilityFilter`).
- `12_79o`, `12_170o` Naboo: Battle Plains ("tanks") and `11_18o` Great Shot, Kid!: wording only.
- Lightsabers and Zuckuss' Snare Rifle: see "Printed weapons" above.
- **Uniqueness-only errata.** The printed cards `1_72o` Beru Stew, `4_21o` Do, Or Do Not, `4_123o` He Is Not Ready,
  `5_53o` Innocent Scoundrel and `7_224o` Come Here You Big Coward (printed "…Coward!", `setDisplayTitle`) are
  **non-unique**; their errata (Decipher Glossary 2.0 / Glossary Supplement, or SWCCG 2023 Advanced Rulebook
  Appendix A) made them unique (•). This is the one exception to "a text state keeps the bare card's uniqueness"
  (`AbstractSwccgCardBlueprint.setUniqueness`; listed in `TextStatesTests.PRINTED_NON_UNIQUE_BY_ERRATA`). The bare
  Innocent Scoundrel `5_53` is now unique. They keep the bare card's title, so "same title" checks (Grimtaash, Monnok:
  `Filters.duplicatesOfInHand`) count a printed and a bare copy as two of the same card. The cumulative rule still
  applies: modifiers of the same title do not stack (ModifiersLogic), and two printed Do, Or Do Not make a player lose
  2 Force once (`Card4_021o`: only the first-deployed printed copy, and none while another copy is active).
  Their title components keep the bare card's uniqueness (`AbstractSwccgCardBlueprint.setUniqueness`), so title
  matching and the uniqueness rule see one title ("same card title for all game play purposes (e.g. uniqueness rules,
  Grimtaash, etc.)", 2023 Advanced Rulebook): a bare unique copy may not deploy while a printed copy is on table, but
  a printed copy is non-unique (`CardTraits.getComponentUniqueness` returns the printed uniqueness).
  The same holds for `7_68o` Legendary Starfighter, `7_236o` Pride Of The Empire and `7_216o` Floating Refinery (printed
  without a dot; the errata are • and ••), and the printed Sandcrawler sites `2_66o` and `2_149o` are unique (the later
  printings and errata are •••).
- **Lore.** The bare card has the printed lore, or the lore of the errata card where an errata changed it (Decipher took
  "hologram" out of the dejariks' lore); the printed text state (o) then has the printed lore.
  `BaseCardPrintTests` lists the cards that were corrected against pictures of the cards.

### Reflections Gold originals (2 Nov 2026 decision, done 24 Dec 2026)

Set 15's bare ids are the Reflections Gold Remastered text. All 310 original playtest cards (Decipher, December 2001; the
set was never released) have a `15_No` id with their own picture (`RG-C1-*-card.jpg` on the wiki, `CardImages.js`), listed in
`textStates.txt`. Every original's text, stats, credits and uniqueness dots were compared with the bare class.

The raw scans (`RG-C1-*.jpg`) are trimmed to the frame. The client stretches every card picture to full card size and paints
a black border over its outer 1/30, so a borderless picture loses its frame, icon and deploy/forfeit boxes. The `-card.jpg`
files are the same scans straightened onto a 745 x 1039 card with the border in place. **Any picture mapped in
`CardImages.js` must be a full card face, border included.**

- **301 play as the bare card:** alias lines in `blueprintMapping.txt` (`15_1o,15_1`). They have no text of their own in
  the game's card info; the picture is the original's. Differences in punctuation, lore wording, misprints ("Deploy of
  table", "cannot not fall below zero") and the ability label (Force-Sensitive printed beside ability 3 on `15_5`,
  `15_8`, `15_16`; the rules use the ability number) do not make a class.
- **9 have a class:** `15_2o` (power 3), `15_62o` (weapon from Reserve Deck only, not free, no participating character
  needed), `15_72o` and `15_133o` (Used Interrupt, so their LOST functions go to the Used Pile too), `15_82o` (no
  uniqueness dots), `15_136o` (1 credit), `15_150o` (Were You Looking For Me? without a dot),
  `15_162o` (Display Title "Governer Tarkin") and `15_309o` (landspeed 2, no hyperspeed).
- A combination printed with other dots than the bare card overrides `getPrintedComponentUniqueness(TitleComponent)`; its
  title components stay the bare card's.
- **Format** `reflections_gold_original` "Reflections Gold Original (2001 playtest)": the sets of Premiere - Reflections
  Gold with `"originalTextSets": [15]`, which selects the `o` state of every set 15 card. A deck saved with bare set 15
  ids plays the originals; the deck builder offers only the `o` ids there. An aliased text state is legal only where text
  states are, like any other state.
- Tests: `cards/set15/ReflectionsGoldOriginalsTests.java`, `game/formats/ReflectionsGoldOriginalFormatTests.java`.
### "Any" and "a", without "your"

- **Weapons and devices** deploy only on your own characters, vehicles and starships, also where the card says "any" or
  "a": "You may not deploy weapons or devices on your opponent's character, vehicle, or starship (unless specifically
  allowed to by the card itself)" (Decipher Rulebook 2.0 and Glossary 2.0, Advanced Rulebook). `AbstractWeapon`,
  `AbstractCharacterDevice` and `AbstractDevice` enforce it. Exceptions: Homing Beacon (`7_217`, "opponent's starship") and
  Restraining Bolt (`1_38`, `1_205`; Advanced Rulebook: "This device may deploy on an opponent's droid").
- **Effects of any kind** "deploy according to their game text" (Rulebook 2.0): without "your", either player's card. So the
  printed Effects "deploy on any non-..." (`1_49o 1_63o 1_64o 1_209o 1_221o 2_36o 2_38o 2_126o`, and `2_126d`) go on
  opponent's characters too. With `2_36o 2_126o 2_126d` you steal only by your own character.
- Tests: `AnyCardDeploysOnTests`.

## Markers after an id

`^` alternate image, `*` foil, `~` large (the oversized cards, drawn at twice the size). They combine, written in the
order `^*~` (`7_297*~`) and read in any order (`BlueprintModifiers`). A marked id is an entry of its own, with its own
count, in collections and decks; for deck legality, copy limits, bans and play it is the bare card. Large cards players
can use are listed in `LargeCardPool`: the box-topper Objectives of Reflections, 7_138 and 7_297.
### Printed texts of Cloud City to Coruscant (24 Dec 2026)

Tests `cards/textstates/PrintedRules*Tests.java`. Coded because a game can go differently from the current card:
`5_26o` Hindsight (end of every turn), `5_48o` Gambler's Luck (any gambler), `5_50o` Higher Ground (target of your weapon;
battle destiny canceled before it is drawn), `5_139o` End This Destructive Conflict (same LOST function), `5_65o` Put That
Down and `5_142o` Force Field (any targeting in battle), `5_91o` Boba Fett (starships only; aboard Slave I), `5_110o`
Ability, Ability, Ability (2 Force at any time of the deploy phase), `5_123o` Special Delivery (no limit per captive),
`6_1o` 8D8 (no once per turn), `6_10o 6_42o 6_125o` (power to starships only), `6_12o` Elom (only the armor he deploys),
`6_33o` Pucumir Thryss (related sites, not his own), `6_66o` Fallen Portal (total ability; not only present), `6_124o` Taym
Dren-garen (lifts the limit printed on `1_196o`), `6_132o` Weequay Marksman (any character still 'hit'), `7_4d` Ben Kenobi
(any battle just ended), `7_159o` Intruder Missile (YT-class freighters), `12_50o` We're Leaving and `12_136o` Mind Tricks
Don't Work On Me (just forfeited your last participant), `106_6o` Rebel Trooper Recruit and `106_16o` Stormtrooper Cadet
(+1 all the time to one warrior).

Added 25 Dec 2026 (tests `cards/textstates/PrintedFourTextStatesTests.java`): `3_90o` Probe Droid (no limit per control
phase, as `2_126o`; its action is not "singular" in the sense of the Glossary's entry "one"), `3_119o` ComScan Detection (an
additional move, as `3_19o`), `112_1o` Agents In The Court and `112_15o` My Kind Of Scum (the Rep's lore, or Decipher's
Glossary Supplement, names its species: not Gardulla The Hutt, Iasa or Thedit; `PrintedRep`). Informant `2_134o` stays
wording only: it names no battle, and a 'react' also answers a Force drain, but the opponent cannot Force drain where your
Undercover spy is (Glossary 2.0, "Undercover").

Readings taken from Decipher's own rulings (Glossary 2.0, 1998; Glossary Supplement, 2002), so no state was made:

- "May add 6 passengers" on a transport vehicle: one of them is the driver ("If more than one character is aboard a
  transport vehicle, you must designate which one is driving"), the same as "1 driver and 5 passengers" (`6_88 6_172 6_173`).
- "To move requires +2 Force" (Jabba The Hutt `6_109`) "applies only when Jabba is using his own landspeed".
- "Sumner" on Lieutenant Sheckil `5_101` "is a misprint and should read Sheckil"; the Dodge misprints "play the same".
- Lone Rogue `104_2`: "must be played on your own lone T-47".
- An action that deploys a card is used in your deploy phase unless it says otherwise (Atmospheric Assault `5_131`).
- Moving with landspeed because of game text is a regular move (Run Luke, Run! `101_3`).
- "During your control phase, may take one ..." is once during that phase (Artoo `6_3`): "the context indicates that the
  action is singular".
- The players re-circulate before GEMP's "end of turn" result, so "at the end of every turn" for the Used Pile is the end of
  the draw phase (`5_26o`).
Done (24 Dec 2026, printed and Decipher errata texts of Hoth, Dagobah and Cloud City that play differently from the
current card; tests `cards/textstates/HothDagobahCloudCityTextStatesTests.java` for texts and dates, and
`HothPrintedTextStatesGameplayTests`, `DagobahPrintedTextStatesGameplayTests`, `DagobahCreatureTextStatesGameplayTests`):
- Pilots of "any starship": `4_1o 4_92o 4_93o 5_1o`. "On" a named starship is played as piloting it.
- "At" instead of "present", and either player's cards where the errata says "opponent's": `3_102o 3_109o 3_120o 3_138o
  3_140o 3_141o`. A vehicle in a cargo bay is never piloted, so an AT-AT there still does not count.
- Parasites: Bog-wing `4_3o 4_3d 4_108o 4_108d` (habitat; carried two sites away if possible), Mynock `4_4o 4_4d 4_110o
  4_110d` (may attach again in the turn it detached), Vine Snake `4_7o 4_7d 4_113o 4_113d` (droids too).
- `3_44o` It Can Wait and `3_127o` I'd Just As Soon Kiss A Wookiee play alike (`ReturnToHandAndRedeploy`): any just
  deployed card (not a location) returns to hand, and must be deployed to the same location for free on opponent's next
  turn: free there, not elsewhere while it can deploy there, and deployed at the end of the deploy phase if still in
  hand. If it cannot deploy there it may deploy elsewhere, for its normal cost.
- "Must choose to deploy ... or lose Force" (`4_126o 5_20o`): the player may lose the Force at any time in the phase, and
  loses it at the end of the phase if they have done neither.
- "Here" on a character is the character's location: `4_1o`'s lightsaber may deploy on another character there.
- "Considered matching pilot ... adds at least 2 to maneuver" (`4_14o 4_14d`): raises what the pilot adds to 2, no limit.
- One rule each: `3_91o 3_130o 3_134o 3_160o 4_10o 4_15o 4_17o 4_20o 4_39o 4_49o 4_50o 4_57o 4_84o 4_93d 4_120o 4_127o
  4_142o 4_142d` (see each class).
### Decipher errata texts that play differently (24 Dec 2026)

Every Decipher errata page of the wiki (Glossary 1998, Supplement 2002) was compared with the coded texts. A text gets a state
when it plays differently from the current card, also if it plays as the printed text. Tests
`cards/textstates/DecipherErrataTextStatesTests.java`.

- Final Decipher texts: `1_165d 2_118d 2_132d 2_140d 2_160d 3_19d 3_42d 3_76d 3_160d`. Followed by a later Decipher text:
  `2_53o1 3_44o1 3_127o1`.
- `2_160d` Leia Seeker: finds Leia of any ability present with it; moves during your control phase.
- `3_44o1 3_127o1`: any card except an Immediate Effect; it must be redeployed "using same target" (the card it was on,
  otherwise the same location). Shared with `3_44o 3_127o` in `cards/ReturnJustDeployedCardToHand.java`.
- `1_165o 1_165d` Chief Bast: evacuates from a battle at any location where he is aboard a starship (sector, docking bay).
- `2_42d` Attack Run has the 2002 text ("TIE pilots present").
- No state, plays as the current card: the 1998 text of `3_138` (every vehicle has either armor or maneuver) and the other
  errata pages whose words differ.

### White-border reprints (24 Dec 2026)

Decipher's white-border sets repeat the black-border card numbers, some with a new text. A reprint gets a card only when
its text plays differently from every black-border state of the card; otherwise its id is an unknown card. Tests:
`WhiteBorderReprintsTests`, `WhiteBorderReprintsGameplayTests`.

- **Ids:** `51_` Premiere Unlimited, `52_` / `53_` / `54_` Revised A New Hope / Hoth / Dagobah, `61_` / `62_` / `63_`
  The Empire Strikes Back Two-Player, `71_` Premiere Two-Player, each with the black-border card number.
- **Registration:** `TextState` reads such an id as a text state of the black-border card (`53_44` is a state of `3_44`),
  so copy limits, bans, formats, the card pool and the "Older card texts" filter need nothing of their own. A format's
  sets and the deck builder's set filter count it with the set it reprints. No new `ExpansionSet`.
- **To add one:** class `cards/set53/light/Card53_044` with `setTextState(new TextState("3_44", "Revised", ...))`, the id
  in `textStates.txt`, its picture in `CardImages.js`, a line in both tests.
- **Coded:** `51_142 51_145 52_17 52_80 52_91 52_125 52_160 53_44 53_127
  54_57 54_69 54_123 54_125 54_127 54_132 54_143 54_159 54_172 54_178`.
- `51_142` and `51_145` (Gold 5, Red 3) are the exception: they play as `1_142o` and `1_145o`. Premiere Unlimited added
  "Must have pilot aboard to use power, maneuver or hyperspeed", which the rules say of every starship.
- `52_17` Rebel Commander and `52_91` Imperial Commander add to the forfeit of your own Rebels or Imperials; the
  black-border cards say "Other Rebels" / "Other Imperials" and so add to the opponent's too.
- `53_44` and `53_127`: "same target(s)" is the card it was attached to, otherwise its location.
- `3_28o` Artillery Remote: the artillery weapon fires by itself (`ArtilleryWeaponMayFireByItselfModifier`), so
  the warrior with the remote may also fire a weapon of his own, and several artillery weapons may fire in one battle. The Revised
  reprint plays the same, so it has no card.
- `52_125` Spice Mines Of Kessel: the captive is not released because the targeted trooper is lost, only by rule when its
  own escort leaves the table.
- `52_65` Ralltiir: no picture of the Light Side reprint is known (the files under that name show the Dark Side card), so
  it has no card.
- The anthology previews (`57_` to `59_`) stay aliases of `105_` and `107_` in `blueprintMapping.txt`.
Done (24 Dec 2026, bare Decipher cards checked against their latest errata: every wiki errata page of the Decipher era, the
Advanced Rulebook 2023 Appendix A and the D-E marked card images). The bare id follows the latest marked text; what it
played before is a text state: `1_55o` Mantellian Savrip (cards are forfeited from hand; bare: placed in Lost Pile),
`1_65o` Special Modifications (any starship; bare: yours), `1_142o 1_145o` Gold 5 and Red 3 (no Nav Computer icon; the white-border `51_142 51_145` also have no icon),
`3_24d` WED-1016 'Techie' Droid (any lost 'hit' starship or vehicle; bare: only when forfeited), `3_108o` Mournful Roar
(canceled when Han is deployed or found; bare: whenever he is on table), `4_10o 4_10d` Han's Toolkit (no exception; bare:
not those immune to Alter or Control), `4_19o` At Peace (relocates by itself; bare: at any time, by choice). The 2019
"disc" cards reprint older texts, so they do not outrank the 2018 E card or the rulebook. Not changed because the sources
disagree: Luke's Blaster Pistol `5_90` and Commence Recharging `2_31`. Bare cards without errata show Decipher's printed
wording. Tests: `cards/PcErrataBareCardsTests.java` and `cards/set1|set3|set4/*/Card_<set>_<nnn>_TextStates_Tests.java`.

Done (Original Virtual slips that decks name and that play differently from the 2006 card; tests
`cards/textstates/OriginalVirtualSlipTextsTests.java`): `1102_19o` Rebel Trooper and `1102_45o` Stormtrooper (armed is enough,
also aboard a vehicle), `1104_28o` Blizzard 1 (attrition after drawing battle destiny, not before it), `1104_11o2` Liberation
(erratum of June 2003: a speeder and a Rebel, not at the 1st Marker), `1105_18o2` Scrambled Transmission (Monnok excepted),
`1106_48o` Vader's Bounty (Boba Fett and Vader may not be forfeited either), `1107_7o` Mercenary Armor (+1 to destiny is a
choice for each draw), `1107_12o2` Bane Malar (only while he is at a battleground) and `1230_92o` Luke's Ultimatum (the text of
2008: applies by itself, Interrupts may not be canceled). `1105_21o2` Son Of Skywalker plays as `1105_21o`, and the 2006
erratum of Han's Toolkit as the bare `1111_6`, so neither has a state. Bare `1116_53`: the Laser Gate that is immune to
Sabotage is the one of Virtual Set 12, as on the slip.

Done (versions that real decklists name; tests `cards/textstates/PlayedVersionsTests.java`), each played against the
current card: `201_32o` Ng'ok War Beast (characters only), `1101_8o` Black 2 (two Interrupts may not be played),
`1102_12o` K'lor'slug and `1102_42o` Molator (the saved character is forfeited, and must be present), `1102_32o1` Fear
Will Keep Them In Line (one on each Death Star), `1102_46o` Sunsdown, `1103_20o` Scanner Techs and `1103_34o` Hyperwave
Scan (no card of yours goes to your Used Pile by opponent), `1103_32o` Greedo, `1103_33o` Hem Dazon, `1103_38o` Ket
Maliss (any Emperor of destiny > 5), `1106_46o1` The Emperor ("never": also with his game text canceled; `1106_46o` "may
not" only while it is active), `1107_11o2` Uh-oh! (no limit per deploy phase), `1108_6o1` Don't Forget The Droids
(cancels the draws), `1108_26o1` All Wrapped Up, `1108_28o` Boba Fett (captures when a battle was just initiated),
`1109_4o` Corellian Retort, `1109_11o1` I Wonder Who They Found, `1109_26o` A Bright Center To The Universe (free
retrieval), `1109_27o` Aratech Corporation (piloted vehicles), `1109_41o` Lieutenant Renz (adds to any of your Force
drains) and `1110_5o` Luke (immune to attrition < 3).

Dates (26 Dec 2026): the end of a text is the day the new words were in force by an errata sheet or a rules post, when there is one, not the day of
the card image. Errata of 27 July 2019, 9 September 2019, 8 December 2019, 22 March 2020 and 15 August 2022 corrected that way. `200_15o` Harc Seff
(your leaders deploy -2 to same site) and `200_120o` Force Push (wording only) are the texts of 2014; the Legacy cards `601_262` and `601_80` have the
same words but no dates. Tests: `cards/textstates/DatedVersionsTests.java`.
Also so: 15 October 2020 (errata sheet), 21 September 2021, 21 April 2022 (errata sheet), 15 August 2022 and 9 March 2026 (errata sheet and PC
card data). `221_27o` ends on 28 June 2023, the first card image with the new words. `207_15o1` This Is MY Ship! is the text of 3 June 2023 to
30 December 2024 (wording only). A date in a preview or spoiler post is not used: those texts went live later.
Decipher cards: a printed text ends on the day of the first source with the errata (each class names its source): Decipher Glossary 2.0 (November 1998)
and Supplement (29 January 2002), the Players Committee's Rules Supplement (27 January 2003), its Advanced Rulebooks 1.7.1 (6 July 2007), 2.0
(27 August 2012), 3.0 (released 18 January 2016) and 2022 (19 February 2022), its Decipher Errata sheets and its rules posts since 2014. A date from
a rulebook is the latest possible day; the errata can be older. Where the first rewording plays as the printed card, the text ends with the later errata
(`2_32o`, `14_115o`). A printed text starts on the release day of its set, where the wiki's set or card pages have a source for the day (Jabba's Palace
29 April 1998, Endor 30 June 1999, Enhanced Jabba's Palace 12 January 2000, Death Star II 19 July 2000, Tatooine 30 May 2001, Coruscant 8 August 2001,
Theed Palace 12 December 2001), else on the first day of its month. Dated by their own source: `12_79o` `12_170o` (Decipher Errata sheet, 16 April 2013), `9_143o` `9_144o` (the same, 31 May 2017), `112_1o`
`112_15o` (rules post, 11 April 2021), `1_119o` (rules post, 11 January 2022). Also `702_210042o` Ralltiir Operations (V): December 2019 Errata sheet.

All other dated texts were compared with the wiki's version pages, the rulebooks and the sheets in the same way (26 Dec 2026): 151 more texts end on
the day of their first errata, each class names the source. Reprints (Revised, Reflections Gold, the Defensive Shields of Reflections III) are not errata.
An errata sheet for Decipher cards counts from the day its PDF was made (16 April 2013, 31 May 2017), not from its "official text as of" date. Left as
they were, because no better source was found: `1_253o` (Glossary 2.0 has words of its own), `5_149o`, `11_18o`, `200_26o`, `200_45o`, `200_104o`,
`204_29o`, `219_41o`, `219_43o`, `225_32o1`, `226_12o1`, `226_14o`, `226_28o`; and those that end on 1 March or 1 June 2017 (`2_41o`, `2_128o`, `3_71d`,
`4_125d`, `7_136d`, `12_37o`, `12_131o`, `14_66o`), which differ in an icon, a reading or a rule, not in dated words. Tests: `DatedVersionsTests`.
