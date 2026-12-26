package com.gempukku.swccgo.async;

import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.senate.SenateLeaders;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Senate Politics in the Hall: the panel's choices, the page's rules, and the pictures. */
public class SenateWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void theChoices() throws Exception {
        runNodeTests("senateSetupTests.js", "senateSetup.js");
    }

    @Test
    public void theDebatePage() throws Exception {
        runNodeTests("senateTableTests.js", "senateLogic.js");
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
        for (Politician politician : Politician.values())
            assertTrue(Files.exists(WEB.resolve(SenateLeaders.portrait(politician))), SenateLeaders.portrait(politician));
        for (String picture : new String[]{"rancor", "hovercam", "chamber-light", "chamber-dark"})
            assertTrue(Files.exists(WEB.resolve("images/senate/" + picture + ".webp")), picture);
    }

    @Test
    public void theHallLoadsThePanelBeforeItself() throws IOException {
        String html = Files.readString(WEB.resolve("hall.html"), StandardCharsets.UTF_8);
        assertTrue(html.indexOf("js/gemp-016/senateSetup.js") > 0
                && html.indexOf("js/gemp-016/senateSetup.js") < html.indexOf("js/gemp-016/hallUi.js"));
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
