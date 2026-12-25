package com.gempukku.swccgo.async;

import com.gempukku.swccgo.bugreport.BugReports;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** The pages of "Report a problem": the button in the game, the admin list, and "How to test" in the hall. */
public class BugReportPageTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void ThePagesAreLinked() throws IOException {
        String game = read("game.html");
        assertTrue(game.contains("js/gemp-016/bugReport.js\""));
        assertTrue(game.contains("BugReport.addButton("));
        assertTrue(read("js/gemp-016/bugReport.js").contains("js/gemp-016/reportPlayer.js\""), "loaded when the form is opened");
        String hall = read("hall.html");
        assertTrue(hall.contains("href=\"howtotest.html\""));
        assertTrue(hall.contains("js/gemp-016/bugReportsAdmin.js\""));
        assertTrue(read("includes/admin.html").contains("includes/admin/bugReports.html"));
        assertTrue(read("js/gemp-016/hallLinks.js").contains("match: [\"bugReports\"]"));
    }

    @Test
    public void WhatPlayersTypedIsNeverPutIntoAPageAsHtml() throws IOException {
        for (String script : new String[]{"bugReport.js", "reportPlayer.js", "bugReportsAdmin.js", "howToTest.js"})
            assertFalse(read("js/gemp-016/" + script).contains(".html("), script);
    }

    @Test
    public void TheScriptsPassTheirNodeTests() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "bugReportTests.js").toString(),
                WEB.resolve("js/gemp-016").toAbsolutePath().toString(), String.join(",", BugReports.REASONS)).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        assertTrue(out.contains("bugReport ok"), out);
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
