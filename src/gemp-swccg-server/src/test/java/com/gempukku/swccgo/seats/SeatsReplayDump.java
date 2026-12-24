package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.ai.HeadlessReplayWriter;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.GameStats;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Plays one game with bots and writes what the server sends, exactly as the game page receives it, as replay files:
 * one for every player and one for somebody watching (swccg-guild/work#25). Not a test: run main.
 * <pre>SeatsReplayDump outDir mode [pack=wc96|open40] [seed=1] [maxDecisions=6000]</pre>
 * Files: outDir/mode-pack-seed-p1.xml.gz ... and -watcher.xml.gz. The same arguments give the same files.
 */
public final class SeatsReplayDump {
    private static final String WATCHER = "watcher";

    private SeatsReplayDump() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        SeatPlan.Mode mode = SeatPlan.Mode.of(args[1]);
        String pack = args.length > 2 ? args[2] : "wc96";
        int seed = args.length > 3 ? Integer.parseInt(args[3]) : 1;
        int maxDecisions = args.length > 4 ? Integer.parseInt(args[4]) : 6000;

        Side[] sides = new Side[mode.getSeats()];
        for (int i = 0; i < sides.length; i++)
            sides[i] = i % 2 == 0 ? Side.DARK : Side.LIGHT;
        SeatsTable table = SeatsTable.withStockDecks(mode, pack, sides);
        table.state().setRandomSeed(seed);
        table.seatBots();
        List<String> receivers = new ArrayList<>(table.plan.getPlayers());
        receivers.add(WATCHER);
        HeadlessReplayWriter writer = record(table.game, receivers);

        String name = mode.getId() + "-" + pack + "-" + seed;
        long start = System.nanoTime();
        String failure = null;
        try {
            table.game.startGame();
            table.playUntil(() -> false, maxDecisions);
        } catch (RuntimeException | StackOverflowError e) {
            StringWriter stack = new StringWriter();
            e.printStackTrace(new PrintWriter(stack));
            failure = stack.toString();
        }
        long played = (System.nanoTime() - start) / 1_000_000;

        save(writer, out, name);

        // What one refresh of the status bar costs on the last board
        double each = -1;
        if (failure == null) {
            for (int round = 0; round < 2; round++) { // the first round warms up
                long before = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
                for (int i = 0; i < 1000; i++)
                    new GameStats().updateGameStats(table.game);
                each = (ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() - before) / 1000 / 1000.0;
            }
        }
        System.out.println(name + ": " + table.decisions + " decisions, " + played + " ms, finished " + table.game.isFinished()
                + ", locations " + table.state().getTopLocations().size() + ", stats refresh " + each + " us of processor time, trouble " + table.trouble.size());
        if (failure != null) {
            System.out.println("FAILED " + name + " after " + table.decisions + " decisions\n" + failure);
            System.exit(1);
        }
    }

    /** Records what these receivers get from now on. */
    static HeadlessReplayWriter record(DefaultSwccgGame game, List<String> receivers) throws IOException {
        HeadlessReplayWriter writer = new HeadlessReplayWriter(Files.createTempDirectory("seats-replay"));
        writer.attach(game, receivers);
        return writer;
    }

    static void save(HeadlessReplayWriter writer, Path out, String name) throws IOException {
        Files.createDirectories(out);
        for (Map.Entry<String, Path> file : writer.finish(null, null, null, null, null).replayFiles.entrySet())
            Files.move(file.getValue(), out.resolve(name + "-" + file.getKey().replace(' ', '_') + ".xml.gz"), StandardCopyOption.REPLACE_EXISTING);
    }
}
