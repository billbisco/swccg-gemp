package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Large cards (~) in the web client: ids, pictures and places (largeCardTests.js). */
public class LargeCardWebClientTests {
    @Test
    public void LargeCardsAreReadAndLaidOutAtTwiceTheSize() throws Exception {
        Assumptions.assumeTrue(nodeAvailable(), "node not installed");
        Process process = new ProcessBuilder("node", "src/test/js/largeCardTests.js", "src/main/web/js/gemp-016")
                .redirectErrorStream(true).start();
        try {
            assertTrue(process.waitFor(60, TimeUnit.SECONDS), "Large card tests timed out");
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            assertEquals(0, process.exitValue(), output);
            assertTrue(output.contains("large cards: ok"), output);
        } finally {
            if (process.isAlive())
                process.destroyForcibly();
        }
    }

    private static boolean nodeAvailable() throws InterruptedException {
        try {
            Process process = new ProcessBuilder("node", "--version").redirectErrorStream(true).start();
            return process.waitFor(10, TimeUnit.SECONDS) && process.exitValue() == 0;
        } catch (IOException e) {
            return false;
        }
    }
}
