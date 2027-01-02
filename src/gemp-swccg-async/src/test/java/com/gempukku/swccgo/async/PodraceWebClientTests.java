package com.gempukku.swccgo.async;

import com.gempukku.swccgo.podrace.PodraceRacers;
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

/** Podracing in the Hall: the panel's choices, and the pictures it shows. */
public class PodraceWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void theChoices() throws Exception {
        runNodeTests("podraceSetupTests.js", "podraceSetup.js");
    }

    @Test
    public void theRacePage() throws Exception {
        runNodeTests("podraceTableTests.js", "podraceLogic.js");
        runNodeTests("lastBetTests.js", "lastBet.js");
        runNodeTests("podraceSoundTests.js", "podraceSound.js");
    }

    @Test
    public void theMinigamesPage() throws Exception {
        runNodeTests("minigamesTests.js", "minigames.js");
    }

    @Test
    public void theRaceForUpToEight() throws Exception {
        runNodeTests("podraceEightTests.js", "podraceEight.js");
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
        for (PodraceRacers.Racer racer : PodraceRacers.get().all())
            for (Object picture : racer.pictures().values())
                assertTrue(Files.exists(WEB.resolve((String) picture)), (String) picture);
        for (Map<String, Object> sector : PodraceRacers.get().getCourse())
            assertTrue(Files.exists(WEB.resolve((String) sector.get("image"))), (String) sector.get("image"));
    }

    @Test
    public void theHallLoadsThePanelBeforeItself() throws IOException {
        String html = Files.readString(WEB.resolve("hall.html"), StandardCharsets.UTF_8);
        assertTrue(html.indexOf("js/gemp-016/podraceSetup.js") > 0
                && html.indexOf("js/gemp-016/podraceSetup.js") < html.indexOf("js/gemp-016/hallUi.js"));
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
