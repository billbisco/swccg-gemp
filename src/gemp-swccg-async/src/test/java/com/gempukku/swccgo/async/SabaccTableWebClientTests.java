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

/** The sabacc table page: the scripted bet, the room for the cards, the staged showdown (sabaccTableTests.js). */
public class SabaccTableWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void theTablePage() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process process = new ProcessBuilder("node", "src/test/js/sabaccTableTests.js", WEB.resolve("js/gemp-016").toString())
                .redirectErrorStream(true).start();
        String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor(60, TimeUnit.SECONDS), "node timed out");
        assertEquals(0, process.exitValue(), out);
    }

    @Test
    public void thePageLoadsTheLargeCardAndTheShowdownInOrder() throws IOException {
        String html = Files.readString(WEB.resolve("sabacc.html"), StandardCharsets.UTF_8);
        int last = 0;
        for (String script : new String[]{"jquery/jquery.touchSwipe.js", "cards/Card.js", "cards/CardAccess.js", "cards/CardDisplay.js",
                "cards/CardInfoDialog.js", "viewMode.js", "sabaccTable.js", "sabaccShowdown.js", "sabaccCampaignTable.js", "sabaccPrologueTable.js"}) {
            int at = html.indexOf("/" + script + "\"");
            assertTrue(at > last, script);
            last = at;
        }
    }

    @Test
    public void viewportUsesSafeAreaAndNeverBlocksPinchZoom() throws IOException {
        String html = Files.readString(WEB.resolve("sabacc.html"), StandardCharsets.UTF_8);
        assertTrue(html.contains("viewport-fit=cover"), "sabacc.html should set viewport-fit=cover");
        assertTrue(!html.contains("user-scalable=no") && !html.contains("maximum-scale=1"),
                "sabacc.html must never block pinch-zoom");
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
