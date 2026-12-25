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

/** Opening a wiki deck in the deck builder: deckBuild.html?wikideck=<file name>. */
public class WikiDeckWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void NamesNoticesAndSignInAddressPassTheirNodeTests() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "wikiDeckTests.js").toString(),
                WEB.resolve("js/gemp-016/wikiDeck.js").toAbsolutePath().toString())
                .redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        assertTrue(out.contains("wikiDeck ok"), out);
    }

    @Test
    public void TheDeckBuilderLoadsTheWikiDeckRulesBeforeTheUi() throws IOException {
        String html = read("deckBuild.html");
        int rules = html.indexOf("js/gemp-016/wikiDeck.js");
        assertTrue(rules > 0 && html.indexOf("js/gemp-016/deckBuildingUi.js") > rules);
    }

    @Test
    public void TheNoticeIsPlainTextAndTheFileComesFromOurServerOnly() throws IOException {
        String ui = read("js/gemp-016/deckBuildingUi.js");
        String notice = ui.substring(ui.indexOf("showWikiDeckNotice:function"), ui.indexOf("showSignInNotice:function"));
        assertTrue(notice.contains(".text(lines[i])"));
        assertFalse(notice.contains(".html("));
        assertTrue(read("js/gemp-016/communication.js").contains("url:this.url + \"/deck/wiki\""));
    }

    @Test
    public void AWikiDeckIsSavedAsANewDeckAndAsksBeforeItReplacesOne() throws IOException {
        String ui = read("js/gemp-016/deckBuildingUi.js");
        assertTrue(ui.contains("{createOnly: !overwrite}"));
        String show = ui.substring(ui.indexOf("showWikiDeck:function"), ui.indexOf("okToReplaceDeck:function"));
        assertTrue(show.indexOf("this._unsavedChanges && !confirm(") < show.indexOf("this.setupDeck(xml, null, false)"));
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
