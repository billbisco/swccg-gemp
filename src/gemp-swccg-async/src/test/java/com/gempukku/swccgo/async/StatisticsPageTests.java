package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** The browser's part of the statistics (docs/statistics.md): what is counted, and Admin, Statistics. */
public class StatisticsPageTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void ThePagesAreLinked() throws IOException {
        for (String page : new String[]{"hall.html", "index.html", "guest.html", "game.html"})
            assertTrue(read(page).contains("js/gemp-016/visitStats.js\""), page);
        assertTrue(read("hall.html").contains("js/gemp-016/statisticsAdmin.js\""));
        String admin = read("includes/admin.html");
        assertTrue(admin.contains("includes/admin/statistics.html"));
        assertTrue(admin.contains("$(\"#statisticsTab\").parent().hide()"));
        assertTrue(read("js/gemp-016/hallLinks.js").contains("match: [\"admin/statistics\"]"));
        assertFalse(read("js/gemp-016/statisticsAdmin.js").contains(".html("));
    }

    @Test
    public void TheScriptsPassTheirNodeTests() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "visitStatsTests.js").toString(),
                WEB.resolve("js/gemp-016").toAbsolutePath().toString()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        assertTrue(out.contains("visitStats ok"), out);
    }

    private static boolean nodeAvailable() {
        try {
            Process p = new ProcessBuilder("node", "--version").redirectErrorStream(true).start();
            return p.waitFor(10, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }
}
