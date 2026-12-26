package com.gempukku.swccgo.async;

import com.gempukku.swccgo.lightsaber.Duelists;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lightsaber Combat Dueling in the Hall: the panel's choices, the match page's rules, and the pictures. */
public class LightsaberWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void theChoices() throws Exception {
        runNodeTests("lightsaberSetupTests.js", "lightsaberSetup.js");
    }

    @Test
    public void theMatchPage() throws Exception {
        runNodeTests("lightsaberTableTests.js", "lightsaberLogic.js");
    }

    /** The Hall opened a match a second time whenever it was refreshed or opened again. */
    @Test
    public void aRunningGameHasOneTab() throws Exception {
        runNodeTests("gameTabTests.js", "gameTab.js");
        for (String page : new String[]{"hall.html", "game.html", "sabacc.html", "podrace.html", "lightsaber.html"})
            assertTrue(Files.readString(WEB.resolve(page), StandardCharsets.UTF_8).contains("js/gemp-016/gameTab.js"), page);
    }

    private static void runNodeTests(String tests, String script) throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process process = new ProcessBuilder("node", "src/test/js/" + tests,
                WEB.resolve("js/gemp-016/" + script).toString()).redirectErrorStream(true).start();
        String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor(60, TimeUnit.SECONDS), "node timed out");
        assertEquals(0, process.exitValue(), out);
    }

    @Test
    public void everyPictureIsThere() {
        for (Duelists.Entry duelist : Duelists.get().all()) {
            assertTrue(Files.exists(WEB.resolve(duelist.getPortrait())), duelist.getPortrait());
            assertTrue(Files.exists(WEB.resolve(duelist.getSprite())), duelist.getSprite());
        }
        for (Map<String, Object> site : Duelists.get().getSites())
            assertTrue(Files.exists(WEB.resolve((String) site.get("image"))), (String) site.get("image"));
    }

    @Test
    public void theHallLoadsThePanelBeforeItself() throws IOException {
        String html = Files.readString(WEB.resolve("hall.html"), StandardCharsets.UTF_8);
        assertTrue(html.indexOf("js/gemp-016/lightsaberSetup.js") > 0
                && html.indexOf("js/gemp-016/lightsaberSetup.js") < html.indexOf("js/gemp-016/hallUi.js"));
    }

    private static boolean nodeAvailable() {
        try {
            return new ProcessBuilder("node", "--version").start().waitFor() == 0;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
