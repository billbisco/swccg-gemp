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

/** The seats of a hall table for more than two players (swccg-guild/work#18, #25, #36; docs/multiplayer.md). */
public class TableSeatsWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void SeatRules() throws Exception {
        //test1: runs src/test/js/tableSeatsTests.js under node
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "tableSeatsTests.js").toString(),
                WEB.resolve("js/gemp-016/tableSeats.js").toAbsolutePath().toString()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), "node timed out");
        assertEquals(0, p.exitValue(), out);
    }

    @Test
    public void TheHallLoadsAndUsesIt() throws IOException {
        //test2: the hall page loads the seats script before hallUi.js, which draws a table for two as before
        String html = read("hall.html"), hall = read("js/gemp-016/hallUi.js");
        assertTrue(html.indexOf("js/gemp-016/tableSeats.js") > 0
                && html.indexOf("js/gemp-016/tableSeats.js") < html.indexOf("js/gemp-016/hallUi.js"));
        assertTrue(hall.contains("row.append(this.playersCell(players, tablePlayerIds));"));
        assertTrue(hall.contains("that.comm.joinTable(pending.id, deck, sampleDeck, handleXml, errorMap);"));
        //test3: names from the server are set as text, never pasted into HTML
        assertFalse(read("js/gemp-016/tableSeats.js").contains(".html("));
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
