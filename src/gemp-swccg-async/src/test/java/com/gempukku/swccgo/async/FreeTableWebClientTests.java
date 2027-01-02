package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** The page of the free table (#2017). */
public class FreeTableWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void whatThePageKnowsAndWhereThingsLie() throws Exception {
        try {
            assertEquals(0, new ProcessBuilder("node", "--version").start().waitFor());
        } catch (java.io.IOException e) {
            Assumptions.abort("node not installed");
        }
        Process process = new ProcessBuilder("node", "src/test/js/freeTableTests.js", WEB.resolve("js/gemp-016/freetable/freeTableModel.js").toString()).redirectErrorStream(true).start();
        String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor(60, TimeUnit.SECONDS), "node timed out");
        assertEquals(0, process.exitValue(), out);
    }

    @Test
    public void thePageHasItsFilesAndTheGameHasNoneOfThem() throws Exception {
        String html = Files.readString(WEB.resolve("freetable.html"));
        Matcher files = Pattern.compile("(?:src|href)=\"((?:js|css)/[^\"]+)\"").matcher(html);
        int count = 0;
        for (; files.find(); count++)
            assertTrue(Files.exists(WEB.resolve(files.group(1))), files.group(1));
        assertTrue(count > 15);
        assertFalse(html.contains("three-r188"), "the picture is loaded at the table, not at the door");
        assertFalse(Files.readString(WEB.resolve("game.html")).toLowerCase().contains("freetable"));
        assertTrue(Files.readString(WEB.resolve("js/gemp-016/hallUi.js")).contains("freetable.html"));
        assertTrue(Files.readString(WEB.resolve("minigames.html")).contains("freetable.html"));
    }
}
