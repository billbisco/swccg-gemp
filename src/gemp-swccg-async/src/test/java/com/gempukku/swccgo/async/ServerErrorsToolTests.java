package com.gempukku.swccgo.async;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** tools/server-errors.py groups the exceptions in a log (docs/errors.md). */
public class ServerErrorsToolTests {
    private static final String FAULT = """
            2026-12-25 01:02:03,004 ERROR SwccgGameMediator - Error processing a decision in game 423a253ec17f-1e3b-02a1-8d99-08ff1f10
            java.lang.RuntimeException: Unable to play for 'Somebody'
            \tat com.gempukku.swccgo.game.Outer.run(Outer.java:5)
            Caused by: java.lang.NullPointerException: Cannot read \"x\" of somebody@example.org from 10.1.2.3
            \tat java.base/java.util.Objects.requireNonNull(Objects.java:1)
            \tat com.gempukku.swccgo.cards.set1.dark.Card1_001$1.lambda$play$0(Card1_001.java:9)
            \t... 18 more
            """;

    @TempDir
    Path _folder;

    private String run(String... arguments) throws Exception {
        java.util.List<String> command = new java.util.ArrayList<>(java.util.List.of("python3", Path.of("..", "..", "tools", "server-errors.py").toString()));
        command.addAll(java.util.List.of(arguments));
        Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertTrue(p.waitFor(60, TimeUnit.SECONDS));
        assertEquals(0, p.exitValue(), out);
        return out;
    }

    @Test
    public void OneFaultIsOneGroupAndNamesNobody() throws Exception {
        Assumptions.assumeTrue(pythonAvailable(), "python3 not installed");
        String log = _folder.resolve("log").toString();
        Files.writeString(Path.of(log), FAULT + "something else\n" + FAULT.replace("01:02", "05:06")
                + "com.gempukku.swccgo.async.HttpProcessingException: \n\tat com.gempukku.swccgo.async.A.b(A.java:1)\n");
        String out = run(log);
        assertTrue(out.contains("    2  NullPointerException at Card1_001.play"), out);
        assertTrue(out.contains("2026-12-25 01:02 to 2026-12-25 05:06"), out);
        assertTrue(out.contains("423a253ec17f-1e3b-02a1-8d99-08ff1f10"), out);
        assertFalse(out.toLowerCase().contains("somebody") || out.contains("10.1.2.3") || out.contains("HttpProcessing"), out);
        Path before = Files.writeString(_folder.resolve("before.json"), run("--json", log));
        assertEquals("Nothing new.", run("--since", before.toString(), log).trim());
    }

    private static boolean pythonAvailable() {
        try {
            Process p = new ProcessBuilder("python3", "--version").redirectErrorStream(true).start();
            return p.waitFor(10, TimeUnit.SECONDS) && p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }
}
