package com.gempukku.swccgo.draft;

import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DraftCubeCardIdTests {
    private static final Path DRAFT_DIRECTORY = Path.of("src/main/resources/draft");
    private static final Pattern CARD_ID = Pattern.compile("\\d+_\\d+(_BACK)?");

    @Test
    public void EveryCardIdInTheWorlds2025CubeFilesResolvesToAPlayableCard() throws Exception {
        var library = new SwccgCardBlueprintLibrary();
        var filesChecked = 0;
        var unresolved = new TreeSet<String>();
        for (Path file : worlds2025Files()) {
            filesChecked++;
            var ids = new ArrayList<String>();
            collectCardIds(JsonParser.parseString(Files.readString(file)), ids);
            assertFalse(file + " lists no card ids", ids.isEmpty());
            for (String id : ids)
                if (library.getSwccgoCardBlueprint(id) == null)
                    unresolved.add(file.getFileName() + ": " + id);
        }
        assertTrue("Expected the live cube and the cube-building files, found " + filesChecked, filesChecked == 5);
        assertTrue("Draft card ids with no playable card: " + unresolved, unresolved.isEmpty());
    }

    @Test
    public void Worlds2025CubeUsesTheCardsLegalAtWorlds2025() throws Exception {
        var library = new SwccgCardBlueprintLibrary();
        var ids = new ArrayList<String>();
        collectCardIds(JsonParser.parseString(Files.readString(
                DRAFT_DIRECTORY.resolve("cube_building/worlds_2025/cubeWorlds2025.json"))), ids);
        for (String id : ids)
            assertFalse(id + " is a playtest slot; the cube lists released cards only", id.startsWith("501_"));
        // Worlds 2025 was 3-5 October 2025, before Set 26 (8 December 2025): the Decipher printings were the legal ones.
        assertTrue(ids.contains("5_164"));
        assertTrue(ids.contains("5_168"));
        assertTrue(ids.contains("209_23"));
        assertTrue(ids.contains("9_36"));
        assertNotNull(library.getSwccgoCardBlueprint("9_36"));
    }

    @Test
    public void EveryCardIdInTheCube7DraftFilesResolvesToAPlayableCard() throws Exception {
        var library = new SwccgCardBlueprintLibrary();
        var unresolved = new TreeSet<String>();
        for (String name : List.of("cube7Draft.json", "cube7RevisedDraft.json", "cubeObj7Draft.json")) {
            var ids = new ArrayList<String>();
            collectCardIds(JsonParser.parseString(Files.readString(DRAFT_DIRECTORY.resolve(name))), ids);
            assertFalse(name + " lists no card ids", ids.isEmpty());
            for (String id : ids)
                if (library.getSwccgoCardBlueprint(id) == null)
                    unresolved.add(name + ": " + id);
        }
        assertTrue("Draft card ids with no playable card: " + unresolved, unresolved.isEmpty());
    }

    @Test
    public void Cube7ObjectiveDraftKeepsTheCardsItWasBuiltWith() throws Exception {
        var ids = new ArrayList<String>();
        collectCardIds(JsonParser.parseString(Files.readString(DRAFT_DIRECTORY.resolve("cubeObj7Draft.json"))), ids);
        // Cards later blanked keep their old text under 702_ ids; Ralltiir Operations (V) is 702_210042.
        assertTrue(ids.contains("702_210042"));
        assertTrue(ids.contains("702_200027"));
        assertFalse(ids.contains("210_42"));
        assertFalse(ids.contains("203_16"));
        assertFalse(ids.contains("203_30"));
    }

    // The live draft definition and every file under the Worlds 2025 cube-building folder (the build log files hold names, not ids).
    private static List<Path> worlds2025Files() throws Exception {
        var files = new ArrayList<Path>();
        files.add(DRAFT_DIRECTORY.resolve("cubeWorlds2025.json"));
        try (Stream<Path> paths = Files.walk(DRAFT_DIRECTORY.resolve("cube_building/worlds_2025"))) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .filter(p -> !p.getFileName().toString().endsWith("_log.json"))
                    .sorted()
                    .forEach(files::add);
        }
        return files;
    }

    private static void collectCardIds(JsonElement element, List<String> ids) {
        if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray())
                collectCardIds(child, ids);
        } else if (element.isJsonObject()) {
            for (var entry : element.getAsJsonObject().entrySet())
                collectCardIds(entry.getValue(), ids);
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            String text = element.getAsString();
            if (CARD_ID.matcher(text).matches())
                ids.add(text);
        }
    }
}
