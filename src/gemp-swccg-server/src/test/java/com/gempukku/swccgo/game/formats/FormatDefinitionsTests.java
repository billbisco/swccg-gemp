package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.CardDetails;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.*;

/** The data of Help > Format Definitions: it must say what the formats themselves say. */
public class FormatDefinitionsTests {
    private static final SwccgoFormatLibrary FORMATS = VirtualTableScenario._formatLibrary;
    private static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;
    private static final FormatDefinitions DEFINITIONS = new FormatDefinitions(LIBRARY, FORMATS);

    private static List<String> texts(JsonArray array) {
        List<String> result = new ArrayList<>();
        for (JsonElement element : array)
            result.add(element.getAsString());
        return result;
    }

    @Test
    public void EveryFormatIsThereWithTheListsOfTheLibrary() {
        JsonObject all = DEFINITIONS.all(true);
        assertEquals(FORMATS.getAllFormats().size(), all.getAsJsonArray("formats").size());
        for (JsonElement element : all.getAsJsonArray("formats")) {
            JsonObject json = element.getAsJsonObject();
            SwccgFormat format = FORMATS.getFormat(json.get("code").getAsString());
            assertEquals(format.getName(), json.get("name").getAsString());
            assertEquals(format.getBannedCards().stream().filter(id -> LIBRARY.getSwccgoCardBlueprint(id) != null).toList(), texts(json.getAsJsonArray("banned")));
            assertEquals(format.getValidCards(), texts(json.getAsJsonArray("alsoValid")));
            assertEquals(format.getRestrictedCards(), texts(json.getAsJsonArray("restricted")));
            assertEquals(format.getMinimumDeckSize(), json.get("minDeckSize").getAsInt());
            for (String id : texts(json.getAsJsonArray("banned")))
                assertTrue(id, all.getAsJsonObject("cards").has(id));
        }
    }

    @Test
    public void PlaytestingFormatsAndCardsAreOnlyForPlaytesters() {
        JsonObject all = DEFINITIONS.all(false);
        for (JsonElement element : all.getAsJsonArray("formats"))
            assertFalse(FORMATS.getFormat(element.getAsJsonObject().get("code").getAsString()).isPlaytesting());
        assertTrue(all.getAsJsonObject("cards").keySet().stream().noneMatch(id -> id.startsWith("501_")));
    }

    @Test
    public void TheAnswerAboutACardIsThatOfTheDeckCheck() {
        // a card banned by name, a Defensive Shield (banned icon), a card of a late set, a Legacy card
        for (List<String> ids : List.of(List.of(FORMATS.getFormat("ewok").getBannedCards().get(0)), List.of("13_54"), List.of("204_1"), List.of("1210_1"), List.of("1_168", "204_1"))) {
            for (JsonElement element : DEFINITIONS.verdicts("x", ids, true).getAsJsonArray("formats")) {
                JsonObject answer = element.getAsJsonObject();
                SwccgFormat format = FORMATS.getFormat(answer.get("code").getAsString());
                String status = answer.get("status").getAsString();
                assertEquals(ids + " in " + format.getCode(), ids.stream().anyMatch(id -> CardDetails.allows(format, id)),
                        status.equals("allowed") || status.equals("restricted"));
                assertEquals(status.equals("banned") || status.equals("sets"), answer.has("reason"));
            }
        }
        assertEquals("banned", status("ewok", FORMATS.getFormat("ewok").getBannedCards().get(0)));
        assertEquals("banned", status("classic", "13_54"));
        assertEquals("sets", status("premiere", "3_1"));
        assertEquals("allowed", status("open", "3_1"));
    }

    private static String status(String format, String id) {
        for (JsonElement element : DEFINITIONS.verdicts("x", List.of(id), true).getAsJsonArray("formats"))
            if (element.getAsJsonObject().get("code").getAsString().equals(format))
                return element.getAsJsonObject().get("status").getAsString();
        return null;
    }

    @Test
    public void TheShortNotesSayWhatTheFormatDoes() {
        assertEquals(List.of(), notes("premiere"));
        assertTrue(notes("anything_goes").contains("Decks of 40 to 60 cards."));
        assertTrue(notes("anything_goes").contains("Older texts of a card may be played beside its current one."));
        assertTrue(notes("anything_goes").contains("A deck may have more than one Objective."));
        assertTrue(notes("premiere_ds2").contains("An older text is used for: Projective Telepathy."));
        assertTrue(notes("reflections_gold_original").toString(), notes("reflections_gold_original").stream().anyMatch(note -> note.matches("\\d+ cards of Reflections Gold have an older text\\.")));
        assertTrue(notes("sealed").contains("Decks of 40 cards."));
        for (Map.Entry<String, SwccgFormat> entry : FORMATS.getAllFormats().entrySet()) {
            SwccgFormat format = entry.getValue();
            String said = String.join(" ", notes(entry.getKey()));
            assertEquals(entry.getKey(), format.getBannedCards().stream().anyMatch(id -> !id.startsWith("501_") && LIBRARY.getSwccgoCardBlueprint(id) != null), said.contains("banned."));
            assertEquals(entry.getKey(), !format.getBannedIcons().isEmpty(), said.contains("No cards with: "));
            assertEquals(entry.getKey(), !format.getBannedRarities().isEmpty(), said.contains("rarities"));
            assertEquals(entry.getKey(), format.hasLoreHeroicRule(), said.contains("Heroic"));
            assertEquals(entry.getKey(), format.hasPackRule(), said.contains("as one pack"));
            assertEquals(entry.getKey(), format.supportsStartingCredits(), said.contains("starting credits"));
            assertEquals(entry.getKey(), format.getMinimumDeckSize() != 60 || format.getMaximumDeckSize() != 60, said.contains("Decks of"));
        }
    }

    private static List<String> notes(String code) {
        return DEFINITIONS.notes(FORMATS.getFormat(code));
    }

    @Test
    public void AnOldCodeBelongsToTheFormatItNowMeans() {
        assertEquals(List.of("open40card", "open_100_card", "open_45_card", "open_no_shields"), FORMATS.getRetiredCodes("open"));
        for (String code : FORMATS.getAllFormats().keySet())
            for (String old : FORMATS.getRetiredCodes(code))
                assertTrue(old, FORMATS.isRetiredCode(old) && !FORMATS.getAllFormats().containsKey(old));
        assertEquals(List.of(), FORMATS.getRetiredCodes("jawa"));
    }

    @Test
    public void ACardIsFoundByTheBeginningOfItsWords() {
        Map<String, List<String>> names = new TreeMap<>();
        for (String name : List.of("Jabba's Palace", "Jabba's Palace (V)", "Palace Raider", "Jabba The Hutt"))
            names.put(name, List.of("1_1"));
        assertEquals(List.of("Jabba's Palace", "Jabba's Palace (V)"), FormatDefinitions.search(names, "jabbas pal"));
        assertEquals(List.of("Palace Raider", "Jabba's Palace", "Jabba's Palace (V)"), FormatDefinitions.search(names, "PALACE"));
        assertEquals(List.of(), FormatDefinitions.search(names, "abba"));
        assertEquals(List.of(), FormatDefinitions.search(names, " j "));
    }
}
