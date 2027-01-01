package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The page of Never Tell Me The Odds, and where the Hall and the list of minigames lead to it. */
public class OddsWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String file) throws IOException {
        return Files.readString(WEB.resolve(file), StandardCharsets.UTF_8);
    }

    @Test
    public void everyFileOfThePageIsThere() throws IOException {
        Matcher files = Pattern.compile("(?:src|href)=\"((?:js|css)/[^\"?]+)").matcher(read("odds.html"));
        int found = 0;
        for (; files.find(); found++)
            assertTrue(Files.exists(WEB.resolve(files.group(1))), files.group(1));
        assertTrue(found > 10);
        assertTrue(Files.exists(WEB.resolve("images/odds/card.webp")));
    }

    /** Where the game differs from the card game, its page says so. */
    @Test
    public void thePageSaysWhatIsDifferent() throws IOException {
        String page = read("odds.html");
        for (String said : new String[]{"No battles", "fires once in your control phase", "from the start", "Missing characters stay missing", "20 turns each", "the higher of their two destiny numbers", "you keep count yourself"})
            assertTrue(page.contains(said), said);
    }

    @Test
    public void theMusicIsThereWithItsCredit() throws IOException {
        Matcher music = Pattern.compile("new SenateMusic\\(\"([^\"]+)\"\\)").matcher(read("js/gemp-016/oddsTable.js"));
        assertTrue(music.find());
        assertTrue(Files.exists(WEB.resolve(music.group(1))), music.group(1));
        assertTrue(read("odds.html").contains("Alexandr Zhelanov") && read("odds.html").contains("CC BY 4.0"));
    }

    @Test
    public void theHallOffersTheGameAndOpensItsPage() throws IOException {
        String hall = read("js/gemp-016/hallUi.js");
        assertTrue(hall.contains("create-odds-button") && hall.contains("=== \"odds\"") && hall.contains("odds.html"));
        assertTrue(read("js/gemp-016/gameUi.js").contains("odds.html"));
        assertTrue(read("js/gemp-016/minigames.js").contains("/odds/start"));
        // shown only where the server has the game open
        assertTrue(hall.contains("/odds/setup\", dataType") && hall.contains("oddsButton.show()"));
        assertTrue(read("js/gemp-016/minigames.js").contains("open: \"/odds/setup\""));
        assertTrue(read("odds.html").contains("js/gemp-016/gameTab.js"));
        assertTrue(read("js/gemp-016/gameTab.js").contains("|odds)"));
    }

    /** The page only plays music: no other sound is loaded. */
    @Test
    public void noSoundButTheMusic() throws IOException {
        String script = read("js/gemp-016/oddsTable.js");
        assertFalse(script.contains("new Audio("));
        assertEquals(1, script.split("\\.mp3", -1).length - 1);
    }

    @Test
    public void whatThePageWorksOut() throws Exception {
        runNodeTests("oddsLogicTests.js", "oddsLogic.js");
    }

    @Test
    public void theTutorial() throws Exception {
        runNodeTests("oddsCoachTests.js", "oddsCoach.js");
    }

    private static void runNodeTests(String tests, String script) throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process process = new ProcessBuilder("node", "src/test/js/" + tests,
                WEB.resolve("js/gemp-016/" + script).toString()).redirectErrorStream(true).start();
        String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor(60, TimeUnit.SECONDS), "node timed out");
        assertEquals(0, process.exitValue(), out);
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
