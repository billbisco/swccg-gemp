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
import static org.junit.jupiter.api.Assertions.assertTrue;

/** work#1713: a deck builder sign-in reload must not throw away the unsaved deck. */
public class DeckBuilderSessionRestoreTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void DeckBuildPageLoadsTheStashBeforeTheUi() throws IOException {
        String html = read("deckBuild.html");
        int stash = html.indexOf("js/gemp-016/deckSessionRestore.js");
        int ui = html.indexOf("js/gemp-016/deckBuildingUi.js");
        assertTrue(stash > 0 && ui > stash, "deckSessionRestore.js loads before deckBuildingUi.js");
        assertTrue(html.contains("communication.js?v=20261219-session"));
        // Other pages keep the full-page silent sign-in and do not load the stash.
        assertTrue(read("hall.html").indexOf("deckSessionRestore.js") < 0);
        assertTrue(read("game.html").indexOf("deckSessionRestore.js") < 0);
    }

    @Test
    public void SilentSignInStashesOnlyTheDeckBuilder() throws IOException {
        String comm = read("js/gemp-016/communication.js");
        // The regex escapes its slashes, so the source text is \/play\/(hall|...).
        assertTrue(comm.contains("\\/play\\/(hall|deckBuild|game|merchant|draft|soloDraft)"));
        int gate = comm.indexOf("pathname.indexOf(\"/deckBuild.html\")");
        int hook = comm.indexOf("swccgDeckBuilderBeforeSessionRestore()");
        assertTrue(gate > 0 && hook > gate, "the stash hook runs only on the deck builder");
        String ui = read("js/gemp-016/deckBuildingUi.js");
        assertTrue(ui.contains("sessionStorage.setItem(SwccgDeckSessionRestore.KEY"));
        assertTrue(!ui.contains("localStorage"), "the stash stays in this tab");
        // 4 minutes is inside the 10-minute Play session idle time, and a refused touch does not loop.
        assertTrue(ui.contains("4 * 60 * 1000"));
        assertTrue(ui.contains("_keepaliveGaveUp = true"));
        assertTrue(ui.contains("!== \"401\""));
    }

    @Test
    public void StashRulesPassTheirNodeTests() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "deckSessionRestoreTests.js").toString(),
                WEB.resolve("js/gemp-016/deckSessionRestore.js").toAbsolutePath().toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        assertTrue(out.contains("deckSessionRestore ok"), out);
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
