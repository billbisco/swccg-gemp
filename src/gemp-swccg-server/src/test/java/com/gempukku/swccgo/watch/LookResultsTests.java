package com.gempukku.swccgo.watch;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LookResultsTests {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void ResultsKeepEveryAnswerAndLatestGivesTheLastOne() throws IOException {
        LookResults results = new LookResults(folder.getRoot().toPath().resolve("lookchecks").resolve("results.jsonl"));
        assertTrue(results.all().isEmpty());
        results.add("besieged", "Han", "g1", false, " Two lines\nand \"quotes\" ", "2026-12-23T01:00:00Z");
        results.add("besieged", "Leia", "g2", true, null, "2026-12-23T02:00:00Z");

        assertEquals(2, results.all().size());
        assertEquals("Two lines\nand \"quotes\"", results.all().get(0).get("note"));
        assertEquals("Leia", results.latest().get("besieged").get("user"));
        assertEquals(true, results.latest().get("besieged").get("looksRight"));
    }

    @Test
    public void ResultsStillReadWhenOneLineWasCutOff() throws IOException {
        Path file = folder.getRoot().toPath().resolve("results.jsonl");
        LookResults results = new LookResults(file);
        results.add("besieged", "Han", "g1", true, "", "2026-12-23T01:00:00Z");
        Files.writeString(file, "{\"check\":\"bes\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        assertEquals(1, results.all().size());
    }
}
