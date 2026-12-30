package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Womp Hunt mission state machine and 3D/2D poll separation tests (swccg-guild/work#1959). */
public class WompHuntWebClientTests {
    private static final Path WEB = Paths.get("src", "main", "web");

    @Test
    public void missionStateAndPollSeparation() throws Exception {
        runNodeTests("wompHuntMissionTests.js");
    }

    private void runNodeTests(String testFile) throws Exception {
        Process process;
        try {
            process = new ProcessBuilder("node",
                    Paths.get("src", "test", "js", testFile).toString(),
                    WEB.resolve("js").resolve("gemp-016").toString())
                    .redirectErrorStream(true)
                    .start();
        } catch (IOException notInstalled) {
            Assumptions.assumeTrue(false, "node is not on PATH: " + notInstalled.getMessage());
            return;
        }
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        process.waitFor(30, TimeUnit.SECONDS);
        assertEquals(0, process.exitValue(), output);
    }
}
