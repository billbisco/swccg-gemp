package com.gempukku.swccgo.async;

import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.senatebattle.SenateBattleLeaders;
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

/** Senate Politics in the Hall: the panel's choices, the page's rules, and the pictures. */
public class SenateBattleWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void everyFileOfThePageIsThere() throws Exception {
        java.util.regex.Matcher files = java.util.regex.Pattern.compile("(?:src|href)=\"((?:js|css)/[^\"?]+)").matcher(Files.readString(WEB.resolve("senate-battle.html")));
        int found = 0;
        for (; files.find(); found++)
            assertTrue(Files.exists(WEB.resolve(files.group(1))), files.group(1));
        assertTrue(found > 10);
    }

    @Test
    public void theChoices() throws Exception {
        runNodeTests("senateBattleSetupTests.js", "senateBattleSetup.js");
    }

    @Test
    public void theBattlePage() throws Exception {
        runNodeTests("senateBattleTableTests.js", "senateBattleLogic.js");
    }

    @Test
    public void theTutorial() throws Exception {
        runNodeTests("senateBattleCoachTests.js", "senateBattleCoach.js");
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
            assertTrue(Files.exists(WEB.resolve(SenateBattleLeaders.portrait(politician))), SenateBattleLeaders.portrait(politician));
        for (String picture : new String[]{"rancor", "chamber-light", "chamber-dark"})
            assertTrue(Files.exists(WEB.resolve("images/senate/" + picture + ".webp")), picture);
    }

    /** The licence of the music asks for the credit. */
    @Test
    public void theMusicIsThereWithItsCredit() throws IOException {
        java.util.regex.Matcher music = java.util.regex.Pattern.compile("new SenateMusic\\(\"([^\"]+)\"\\)")
                .matcher(Files.readString(WEB.resolve("js/gemp-016/senateBattleTable.js"), StandardCharsets.UTF_8));
        assertTrue(music.find());
        assertTrue(Files.exists(WEB.resolve(music.group(1))), music.group(1));
        String page = Files.readString(WEB.resolve("senate-battle.html"), StandardCharsets.UTF_8);
        assertTrue(page.contains("Alexandr Zhelanov") && page.contains("https://creativecommons.org/licenses/by/4.0/"));
    }

    @Test
    public void theHallLoadsThePanelBeforeItself() throws IOException {
        String html = Files.readString(WEB.resolve("hall.html"), StandardCharsets.UTF_8);
        assertTrue(html.indexOf("js/gemp-016/senateBattleSetup.js") > 0
                && html.indexOf("js/gemp-016/senateBattleSetup.js") < html.indexOf("js/gemp-016/hallUi.js"));
    }

    /** The first version's panel would stand in the Hall twice. */
    @Test
    public void theHallOffersOnlyTheBattle() throws IOException {
        assertFalse(Files.readString(WEB.resolve("hall.html"), StandardCharsets.UTF_8).contains("js/gemp-016/senateSetup.js"));
        String hall = Files.readString(WEB.resolve("js/gemp-016/hallUi.js"), StandardCharsets.UTF_8);
        assertTrue(hall.contains("=== \"senatebattle\"") && hall.contains("senate-battle.html"));
        assertTrue(Files.readString(WEB.resolve("js/gemp-016/gameUi.js"), StandardCharsets.UTF_8).contains("senate-battle.html"));
    }

    @Test
    public void aRunningBattleHasOneTab() throws IOException {
        assertTrue(Files.readString(WEB.resolve("senate-battle.html"), StandardCharsets.UTF_8).contains("js/gemp-016/gameTab.js"));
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
