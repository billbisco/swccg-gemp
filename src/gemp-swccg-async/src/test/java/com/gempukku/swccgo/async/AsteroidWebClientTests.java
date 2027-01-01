package com.gempukku.swccgo.async;

import com.gempukku.swccgo.asteroid.AsteroidShips;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The page of an Asteroid Dogfight and its panel in the Hall. */
public class AsteroidWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String file) throws IOException {
        return Files.readString(WEB.resolve(file), StandardCharsets.UTF_8);
    }

    @Test
    public void everyFileOfThePageIsThere() throws IOException {
        Matcher files = Pattern.compile("(?:src|href)=\"((?:js|css)/[^\"?]+)").matcher(read("asteroids.html"));
        int found = 0;
        for (; files.find(); found++)
            assertTrue(Files.exists(WEB.resolve(files.group(1))), files.group(1));
        assertTrue(found > 10);
        for (AsteroidShips.Entry ship : AsteroidShips.get().all())
            for (String picture : new String[]{"ship-", "pilot-"})
                assertTrue(Files.exists(WEB.resolve("images/asteroids/" + picture + ship.getId() + ".webp")), picture + ship.getId());
        for (String picture : new String[]{"field", "rock", "card"})
            assertTrue(Files.exists(WEB.resolve("images/asteroids/" + picture + ".webp")), picture);
    }

    /** Where the game differs from the card game, its page says so. */
    @Test
    public void thePageSaysWhatIsDifferent() throws IOException {
        String page = read("asteroids.html");
        for (String said : new String[]{"Every ship has 3 hull", "Nobody leaves the asteroids", "One shot a turn", "Concussion Missiles"})
            assertTrue(page.contains(said), said);
    }

    @Test
    public void theMusicIsThereWithItsCredit() throws IOException {
        Matcher music = Pattern.compile("new SenateMusic\\(\"([^\"]+)\"").matcher(read("js/gemp-016/asteroidTable.js"));
        assertTrue(music.find());
        assertTrue(Files.exists(WEB.resolve(music.group(1))), music.group(1));
        assertTrue(read("asteroids.html").contains("Emma_MA"));
    }

    @Test
    public void theHallOffersTheGameAndOpensItsPage() throws IOException {
        String html = read("hall.html"), hall = read("js/gemp-016/hallUi.js");
        assertTrue(html.indexOf("js/gemp-016/asteroidSetup.js") > 0 && html.indexOf("js/gemp-016/asteroidSetup.js") < html.indexOf("js/gemp-016/hallUi.js"));
        assertTrue(hall.contains("=== \"asteroids\"") && hall.contains("asteroids.html"));
        assertTrue(read("js/gemp-016/gameUi.js").contains("asteroids.html"));
        assertTrue(read("js/gemp-016/minigames.js").contains("asteroids.html"));
        assertTrue(read("asteroids.html").contains("js/gemp-016/gameTab.js"));
    }

    /** A Hall in a tab nobody looks at gives way to a newer one without an error, and no sound calls a player to a game they just started. */
    @Test
    public void aSecondHallIsNoError() throws IOException {
        String hall = read("js/gemp-016/hallUi.js");
        assertTrue(hall.contains("if (document.hidden) {\n                    $(document).one(\"visibilitychange\""));
        assertTrue(hall.contains("started = started || that.gamePage(gameId) === \"game.html\";"));
    }

    @Test
    public void theChoices() throws Exception {
        runNodeTests("asteroidSetupTests.js", "asteroidSetup.js");
    }

    @Test
    public void whatThePageWorksOut() throws Exception {
        runNodeTests("asteroidLogicTests.js", "asteroidLogic.js");
    }

    @Test
    public void theTutorial() throws Exception {
        runNodeTests("asteroidCoachTests.js", "asteroidCoach.js");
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
