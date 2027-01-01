package com.gempukku.swccgo.async;

import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.bugreport.PlayerNotices;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** The pages of the feedback: the button in the hall, the game and the Play now page, the admin list, and "How to test" in the hall. */
public class BugReportPageTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    private static String read(String path) throws IOException {
        return Files.readString(WEB.resolve(path), StandardCharsets.UTF_8);
    }

    @Test
    public void ThePagesAreLinked() throws IOException {
        String game = read("game.html");
        for (String page : new String[]{"game.html", "hall.html", "guest.html"})
            assertTrue(read(page).contains("js/gemp-016/feedbackButton.js\""), page);
        assertTrue(game.contains("Feedback.addButton("));
        assertFalse(game.contains("js/gemp-016/feedback.js") || game.contains("js/gemp-016/reportPlayer.js"), "loaded when the form is opened");
        String hall = read("hall.html");
        assertTrue(hall.contains("href=\"howtotest.html\""));
        assertTrue(hall.contains("js/gemp-016/bugReportsAdmin.js\""));
        assertTrue(read("includes/admin.html").contains("includes/admin/bugReports.html"));
        assertTrue(read("js/gemp-016/hallLinks.js").contains("match: [\"bugReports\"]"));
    }

    @Test
    public void WhatPlayersTypedIsNeverPutIntoAPageAsHtml() throws IOException {
        for (String script : new String[]{"feedbackButton.js", "feedback.js", "reportPlayer.js", "bugReportsAdmin.js", "howToTest.js"})
            assertFalse(read("js/gemp-016/" + script).contains(".html("), script);
    }

    @Test
    public void TheScriptsPassTheirNodeTests() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process p = new ProcessBuilder("node", Paths.get("src", "test", "js", "feedbackTests.js").toString(),
                WEB.resolve("js/gemp-016").toAbsolutePath().toString(), String.join(",", BugReports.REASONS), String.join(",", PlayerNotices.WORDS)).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        assertTrue(out.contains("feedback ok"), out);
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
