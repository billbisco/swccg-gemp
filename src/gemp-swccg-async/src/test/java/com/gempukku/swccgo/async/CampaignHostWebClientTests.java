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

/** A campaign's page runs its games inside itself (campaignHost.js, swccg-guild/work#1849). */
public class CampaignHostWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void theHostAndItsGames() throws Exception {
        try {
            Assumptions.assumeTrue(new ProcessBuilder("node", "--version").start().waitFor() == 0, "node not installed");
        } catch (IOException e) {
            Assumptions.abort("node not installed");
        }
        Process process = new ProcessBuilder("node", "src/test/js/campaignHostTests.js", WEB.resolve("js/gemp-016/campaignHost.js").toString(),
                WEB.resolve("js/gemp-016/hallUi.js").toString()).redirectErrorStream(true).start();
        String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(process.waitFor(60, TimeUnit.SECONDS), "node timed out");
        assertEquals(0, process.exitValue(), out);
    }

    @Test
    public void bothPagesLoadTheHostBeforeTheyUseIt() throws IOException {
        String campaign = Files.readString(WEB.resolve("campaign.html"), StandardCharsets.UTF_8);
        String table = Files.readString(WEB.resolve("sabacc.html"), StandardCharsets.UTF_8);
        assertTrue(campaign.contains("css/gemp-001/campaign-host.css"));
        assertInOrder(campaign, "js/gemp-016/campaignHost.js", "js/gemp-016/sabaccCampaign.js");
        assertInOrder(table, "js/gemp-016/campaignHost.js", "js/gemp-016/sabaccCampaignTable.js");
        // the game table's budget of files is full: it gets its few lines elsewhere (see campaignHost.js)
        assertFalse(Files.readString(WEB.resolve("game.html"), StandardCharsets.UTF_8).contains("campaignHost.js"));
    }

    private static void assertInOrder(String html, String first, String second) {
        assertTrue(html.indexOf(first) > 0 && html.indexOf(first) < html.indexOf(second), first + " before " + second);
    }
}
