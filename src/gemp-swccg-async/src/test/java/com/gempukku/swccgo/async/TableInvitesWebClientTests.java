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

/** The line that tells a player of an invitation to a table (swccg-guild/work#357). */
public class TableInvitesWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void WhatIsShownAndHeard() throws Exception {
        //test1: runs src/test/js/tableInvitesTests.js under node
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "tableInvitesTests.js").toString(),
                WEB.resolve("js/gemp-016/tableInvites.js").toAbsolutePath().toString()).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS), "node timed out");
        assertEquals(0, p.exitValue(), out);
    }

    @Test
    public void TheHallLoadsAndUsesIt() throws IOException {
        //test2: the hall page loads the script before hallUi.js, which tells it of every table and names its join buttons
        String html = read("hall.html"), hall = read("js/gemp-016/hallUi.js");
        assertTrue(html.indexOf("js/gemp-016/tableInvites.js") > 0
                && html.indexOf("js/gemp-016/tableInvites.js") < html.indexOf("js/gemp-016/hallUi.js"));
        assertTrue(hall.contains("this.invites.update(id, null);") && hall.contains("this.invites.ready();"));
        assertTrue(hall.contains("<button class='table-join'>Join table</button>") && hall.contains("class='seats-button table-join'"));
        //test3: names and descriptions from the server are set as text, never pasted into HTML
        assertFalse(read("js/gemp-016/tableInvites.js").contains(".html("));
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
