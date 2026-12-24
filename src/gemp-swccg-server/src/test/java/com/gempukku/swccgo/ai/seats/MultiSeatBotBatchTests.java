package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Assume;
import org.junit.Test;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Whole games with a bot in every seat, written to a CSV file (docs/multiplayer-bots.md). Settings:
 * seats.modes, a list of mode[:skills[:decks[:games]]], for example "1v1,2v2:ADVANCED,ffa4:BEGINNER+ADVANCED:wc96:10"
 * (default 1v1); seats.games (default 1), seats.skills (one per seat, repeated; default BEGINNER) and seats.decks
 * (open40 or wc96) where a mode does not say; seats.seed (first seed, default 1), seats.csv, seats.memory,
 * seats.maxDecisions, seats.maxMillis, seats.fail (default true: the test fails when a game does not finish).
 */
public class MultiSeatBotBatchTests {
    @Test
    public void botsPlayWholeGames() throws Exception {
        //test1: every game of every mode ends with a winner, without an exception or an endless loop
        List<String[]> runs = new ArrayList<>();
        List<String> waiting = new ArrayList<>();
        for (String run : System.getProperty("seats.modes", "1v1").split(",")) {
            String[] parts = run.trim().split(":");
            SeatPlan.Mode mode = SeatPlan.Mode.of(parts[0]);
            assertTrue("unknown mode " + run, mode != null);
            if (MultiSeatBotRunner.canPlay(mode))
                runs.add(parts);
            else
                waiting.add(mode.getId());
        }
        if (!waiting.isEmpty())
            System.out.println("[seats] SKIPPED, this engine can't start a game with more than two seats yet: " + waiting);
        Assume.assumeFalse("The engine can't start " + waiting + " yet", runs.isEmpty());

        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
        Path csv = Paths.get(System.getProperty("seats.csv", "target/multi-seat-bots.csv")).toAbsolutePath();
        Files.createDirectories(csv.getParent());
        List<String> failures = new ArrayList<>();
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(csv))) {
            out.println(MultiSeatBotRunner.Result.csvHeader());
            for (String[] run : runs) {
                int games = run.length > 3 ? Integer.parseInt(run[3]) : Integer.getInteger("seats.games", 1);
                for (int game = 0; game < games; game++) {
                    MultiSeatBotRunner.Config config = new MultiSeatBotRunner.Config();
                    config.mode = SeatPlan.Mode.of(run[0]);
                    config.seed = Long.getLong("seats.seed", 1L) + game;
                    config.skills = Arrays.asList((run.length > 1 ? run[1] : System.getProperty("seats.skills", "BEGINNER")).split("[+]"));
                    config.decks = run.length > 2 ? run[2] : System.getProperty("seats.decks", config.decks);
                    config.memory = Boolean.getBoolean("seats.memory");
                    config.maxDecisions = Integer.getInteger("seats.maxDecisions", config.maxDecisions);
                    config.maxMillis = Long.getLong("seats.maxMillis", config.maxMillis);
                    MultiSeatBotRunner.Result result = MultiSeatBotRunner.play(config, library, formats);
                    out.println(result.toCsv());
                    out.flush();
                    System.out.println("[seats] " + result.toCsv());
                    if (!result.finished) {
                        failures.add(report(result));
                        System.out.println(failures.get(failures.size() - 1));
                    }
                }
            }
        }
        System.out.println("[seats] wrote " + csv);
        if (Boolean.parseBoolean(System.getProperty("seats.fail", "true")))
            assertTrue(failures.size() + " games did not finish:\n" + String.join("\n", failures), failures.isEmpty());
    }

    /** What someone needs to play the failing game again. */
    static String report(MultiSeatBotRunner.Result result) {
        StringBuilder text = new StringBuilder("### " + result.mode.getId() + " seed " + result.seed + " (" + result.skills + "): " + result.stopped + "\n"
                + "- turn " + result.turns + ", phase " + result.phase + ", turn of " + result.turnOf + ", decision " + result.decisions + "\n"
                + "- last asked: " + result.lastDecision + "\n");
        if (!result.firstInvalid.isEmpty())
            text.append("- first refused answer: ").append(result.firstInvalid).append("\n");
        for (Throwable error = result.error; error != null; error = error.getCause()) {
            text.append("- ").append(error).append("\n");
            StackTraceElement[] lines = error.getStackTrace();
            for (int i = 0; i < Math.min(lines.length, 14); i++)
                text.append("      at ").append(lines[i]).append("\n");
        }
        return text.toString();
    }
}
