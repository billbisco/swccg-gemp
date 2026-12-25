package com.gempukku.swccgo.game.capture;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

/**
 * Turns a captured game into a test (tools/game-to-test.sh, docs/errors.md). It plays the game again, says whether the same thing
 * goes wrong, describes the table just before, and writes a JUnit test that fails until the fault is fixed.
 */
public final class GameToTest {
    private static final long MOST_SECONDS = Long.getLong("capture.seconds", 120);

    /** What came of playing it again. */
    public enum Result {
        /** The same fault in the same place. */
        SAME,
        /** Another fault. */
        OTHER,
        /** Nothing goes wrong any more, or nothing is known to have gone wrong. */
        NONE,
        /** The last answer does not come to an end. */
        HANGS,
        /** The game takes another course before it gets there. */
        DIVERGED
    }

    /**
     * @param table   the table just before the last answer
     * @param failure what came out now, or null
     */
    public record Outcome(Result result, String table, Throwable failure) {
    }

    private GameToTest() {
    }

    public static Outcome play(GameCapture capture, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) throws InterruptedException {
        CapturedGame game;
        String table;
        try {
            game = CapturedGame.start(capture, library, formats);
            try {
                game.playToTheLastAnswer();
            } finally {
                table = table(game);
            }
        } catch (RuntimeException | StackOverflowError | LinkageError exp) {
            // A game can also fail at its very start
            boolean same = capture.error() != null && capture.moves().isEmpty() && capture.last() == null
                    && GameCapture.Failure.of(exp).group().equals(capture.error().group());
            return new Outcome(same ? Result.SAME : Result.DIVERGED, "", exp);
        }
        Throwable[] failure = new Throwable[1];
        Thread last = new Thread(null, () -> {
            try {
                game.giveTheLastAnswer();
            } catch (RuntimeException | Error exp) {
                failure[0] = exp;
            }
        }, "last-answer", 1 << 20);
        last.setDaemon(true);
        last.start();
        last.join(TimeUnit.SECONDS.toMillis(MOST_SECONDS));
        if (last.isAlive()) {
            Throwable where = new IllegalStateException("Still busy after " + MOST_SECONDS + " seconds");
            where.setStackTrace(last.getStackTrace());
            return new Outcome(Result.HANGS, table, where);
        }
        if (failure[0] == null)
            return new Outcome(Result.NONE, table, null);
        boolean same = capture.error() != null && GameCapture.Failure.of(failure[0]).group().equals(capture.error().group());
        return new Outcome(same ? Result.SAME : Result.OTHER, table, failure[0]);
    }

    // ---- the table in words ----

    static String table(CapturedGame captured) {
        DefaultSwccgGame game = captured.game();
        GameState state = game.getGameState();
        StringBuilder text = new StringBuilder();
        text.append("Turn of ").append(state.getCurrentPlayerId()).append(", ").append(state.getCurrentPhase()).append('\n');
        Map<String, List<String>> zones = new TreeMap<>();
        for (PhysicalCard card : state.getAllPermanentCards()) {
            Zone zone = card.getZone();
            if (zone == null || zone == Zone.RESERVE_DECK || zone == Zone.TOP_OF_RESERVE_DECK || zone == Zone.OUTSIDE_OF_DECK)
                continue;
            PhysicalCard holder = card.getAttachedTo() != null ? card.getAttachedTo() : card.getStackedOn() != null ? card.getStackedOn() : card.getAtLocation();
            zones.computeIfAbsent(card.getOwner() + " " + zone, key -> new ArrayList<>())
                    .add(name(card) + (holder == null || holder == card ? "" : " (with " + name(holder) + ")"));
        }
        zones.forEach((zone, cards) -> text.append(zone).append(": ").append(String.join(", ", cards)).append('\n'));
        for (String player : captured.root().feedback().getUsersPendingDecision()) {
            AwaitingDecision decision = captured.root().feedback().getAwaitingDecision(player);
            text.append(player).append(" is asked: ").append(decision.getText()).append('\n');
        }
        GameCapture capture = captured.capture();
        if (capture.last() != null)
            text.append("The last answer, by ").append(capture.last().player()).append(": \"").append(capture.last().answer()).append("\"")
                    .append(chosen(captured)).append('\n');
        return text.toString();
    }

    private static String name(PhysicalCard card) {
        return card.getBlueprintId(true) + " " + card.getTitle();
    }

    /** What the last answer picks, in words, where the question lists its choices. */
    private static String chosen(CapturedGame captured) {
        AwaitingDecision decision = captured.root().feedback().getAwaitingDecision(captured.capture().last().player());
        if (decision == null)
            return "";
        Map<String, String[]> choices = decision.getDecisionParameters();
        String[] texts = choices.get("actionText") != null ? choices.get("actionText") : choices.get("results");
        List<String> words = new ArrayList<>();
        for (String part : captured.capture().last().answer().split(",")) {
            try {
                int number = Integer.parseInt(part);
                PhysicalCard card = null;
                if (texts != null && number >= 0 && number < texts.length) {
                    words.add(texts[number].replaceAll("<[^>]*>", ""));
                    String[] cards = choices.get("cardId");
                    if (choices.get("actionText") != null && cards != null && number < cards.length && cards[number].matches("\\d+"))
                        card = captured.game().getGameState().findCardById(Integer.parseInt(cards[number]));
                } else if (texts == null && choices.get("cardId") != null)
                    card = captured.game().getGameState().findCardById(number);
                if (card != null)
                    words.add(name(card));
            } catch (NumberFormatException exp) {
                // "temp3" and its like name no card
            }
        }
        return words.isEmpty() ? "" : " (" + String.join(", ", words) + ")";
    }

    // ---- the test ----

    /** A test class that plays the capture; it goes to src/gemp-swccg-server/src/test/java/com/gempukku/swccgo/captured. */
    public static String testSource(String className, String resource, GameCapture capture, Outcome outcome) {
        StringBuilder text = new StringBuilder();
        text.append("package com.gempukku.swccgo.captured;\n\nimport org.junit.Test;\n\nimport static org.junit.Assert.assertFalse;\n\n/**\n");
        text.append(" * Captured on a server (docs/errors.md).");
        if (capture.error() != null)
            text.append(" The game failed with ").append(escape(capture.error().group())).append('.');
        text.append("\n * The table just before the last answer:\n * <pre>\n");
        for (String line : outcome.table().split("\n"))
            text.append(" * ").append(escape(line)).append('\n');
        text.append(" * </pre>\n */\npublic class ").append(className).append(" {\n    @Test\n    public void TheGameGoesOnAfterTheLastAnswer() throws Exception {\n");
        text.append("        CapturedGame game = Captures.start(\"").append(resource).append("\");\n");
        if (capture.moment() != null)
            text.append("        // For the moment that the player means, use game.playToTheMoment() instead of the next two lines\n");
        text.append("        game.playToTheLastAnswer();\n        game.giveTheLastAnswer();\n");
        text.append("        assertFalse(game.game().isCancelled());\n");
        if (capture.error() == null)
            text.append("        // TODO: say what should be true now; the problem was reported by a player\n");
        text.append("    }\n}\n");
        return text.toString().replace("import org.junit.Test;", "import com.gempukku.swccgo.game.capture.CapturedGame;\nimport org.junit.Test;");
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace("*/", "* /").replace("\\u", "\\ u").replace("@", "&#64;");
    }

    /** {@code capture.json [NameOfTheTest folder-of-the-server-module]}: plays it, and writes the test when a name is given. */
    public static void main(String[] args) throws Exception {
        if (args.length != 1 && args.length != 3) {
            System.err.println("capture.json [NameOfTheTest src/gemp-swccg-server]");
            System.exit(2);
        }
        GameCapture capture = GameCapture.fromJson(Files.readString(Path.of(args[0]), StandardCharsets.UTF_8));
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        Outcome outcome = play(capture, library, new SwccgoFormatLibrary(library));
        System.out.println(capture.id() + ", build " + capture.header().buildCommit + ", " + capture.moves().size() + " answers");
        System.out.println(capture.error() == null ? "No error was seen; a player reported a problem." : "Then: " + capture.error().group() + ": " + capture.error().message());
        System.out.println("Now:  " + outcome.result() + (outcome.failure() == null ? "" : ": " + GameCapture.Failure.of(outcome.failure()).group() + ": " + outcome.failure().getMessage()));
        System.out.println("\n" + outcome.table());
        if (capture.moment() != null) {
            System.out.println("The player means this line of the log: " + capture.moment());
            try {
                CapturedGame there = CapturedGame.start(capture, library, new SwccgoFormatLibrary(library));
                System.out.println(there.playToTheMoment() ? "The table then:\n\n" + table(there) : "It does not come when the game is played again.\n");
            } catch (RuntimeException | StackOverflowError | LinkageError exp) {
                System.out.println("The game takes another course before it: " + exp.getMessage() + "\n");
            }
        }
        if (outcome.failure() != null)
            GameCapture.Failure.of(outcome.failure()).stack().stream().limit(12).forEach(frame -> System.out.println("  at " + frame));
        if (args.length == 3 && outcome.result() != Result.DIVERGED) {
            String name = args[1].replaceAll("[^A-Za-z0-9_]", "");
            Path tests = Path.of(args[2], "src", "test");
            Path resource = tests.resolve("resources").resolve("captured").resolve(name + ".json");
            Path source = tests.resolve("java/com/gempukku/swccgo/captured").resolve(name + "Tests.java");
            Files.createDirectories(resource.getParent());
            Files.createDirectories(source.getParent());
            Files.writeString(resource, capture.toJson(), StandardCharsets.UTF_8);
            Files.writeString(source, testSource(name + "Tests", name, capture, outcome), StandardCharsets.UTF_8);
            System.out.println("\nWritten: " + source + "\n         " + resource);
        }
        System.exit(outcome.result() == Result.DIVERGED ? 1 : 0);
    }
}
