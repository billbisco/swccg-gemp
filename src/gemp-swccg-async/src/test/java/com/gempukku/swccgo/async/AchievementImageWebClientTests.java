package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Achievement pictures use direct wiki image URLs (swccg-guild/work#1943). */
public class AchievementImageWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void PagesLoadTheSharedPictureBuilder() throws IOException {
        for (String page : new String[]{"hall.html", "game.html", "index.html", "deckBuild.html", "merchant.html", "soloDraft.html"}) {
            String html = read(page);
            int files = html.indexOf("js/gemp-016/achievementWikiFiles.js");
            int images = html.indexOf("js/gemp-016/achievementImages.js");
            int gameUi = html.indexOf("js/gemp-016/gameUi.js");
            assertTrue(files > 0 && files < images && images < gameUi, page);
        }
        String hall = read("hall.html");
        assertTrue(hall.indexOf("js/gemp-016/achievementImages.js") < hall.indexOf("js/gemp-016/achievementsUi.js"));
        assertFalse(read("js/gemp-016/achievementsUi.js").contains("Special:FilePath"));
        assertFalse(read("js/gemp-016/gameUi.js").contains("Special:FilePath"));
        assertTrue(read("js/gemp-016/achievementImages.js").contains("/wiki/images/"));
    }

    @Test
    public void PictureAddressesPassTheirNodeTests() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Path js = WEB.resolve("js/gemp-016");
        Process process = new ProcessBuilder("node",
                Paths.get("src", "test", "js", "achievementImageTests.js").toString(),
                js.toAbsolutePath().toString(),
                Paths.get("src", "test", "resources", "achievement-files.txt").toAbsolutePath().toString(),
                Paths.get("..", "gemp-swccg-server", "src", "main", "resources", "achievements").toAbsolutePath().toString(),
                js.resolve("gameUi.js").toAbsolutePath().toString())
                .redirectErrorStream(true).start();
        try {
            assertTrue(process.waitFor(60, TimeUnit.SECONDS), "achievement image tests timed out");
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, process.exitValue(), output);
            assertTrue(output.contains("achievement image URLs passed"), output);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw e;
        } finally {
            if (process.isAlive())
                process.destroyForcibly();
        }
    }

    private static boolean nodeAvailable() {
        try {
            Process process = new ProcessBuilder("node", "--version").redirectErrorStream(true).start();
            try {
                return process.waitFor(10, TimeUnit.SECONDS) && process.exitValue() == 0;
            } finally {
                if (process.isAlive())
                    process.destroyForcibly();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (IOException e) {
            return false;
        }
    }
}
