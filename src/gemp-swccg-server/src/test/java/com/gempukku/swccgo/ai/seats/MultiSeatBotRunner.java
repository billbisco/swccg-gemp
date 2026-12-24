package com.gempukku.swccgo.ai.seats;

import com.gempukku.swccgo.ai.HeadlessBotVsBotRunner;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.models.AdvancedAi;
import com.gempukku.swccgo.ai.models.BeginnerAi;
import com.gempukku.swccgo.ai.models.rando.RandoCalAi;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.communication.UserFeedback;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.game.BotIds;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.lang.management.ManagementFactory;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Plays whole games with a bot in every seat, for any {@link SeatPlan.Mode}, without a hall or a page (#25). See
 * docs/multiplayer-bots.md for how to run it.
 */
public final class MultiSeatBotRunner {
    /** What to play. */
    public static final class Config {
        public SeatPlan.Mode mode = SeatPlan.Mode.ONE_ON_ONE;
        /** One skill per seat, repeated when there are more seats than skills. */
        public List<String> skills = List.of(BotIds.BEGINNER);
        /** "open40" (40-card beginner decks, Open) or "wc96" (60-card 1996 championship decks, Premiere to A New Hope). */
        public String decks = HeadlessBotVsBotRunner.DECK_OPEN40;
        public long seed = 1;
        public int maxDecisions = 60_000;
        public long maxMillis = 300_000L;
        /** Stop when this many decisions pass in one phase of one turn: the bots go round in circles. */
        public int maxDecisionsInPhase = 1500;
        /** Measure the memory the game holds (runs the garbage collector, slow). */
        public boolean memory = false;
    }

    /** How a game went. */
    public static final class Result {
        public SeatPlan.Mode mode;
        public long seed;
        public String skills;
        public boolean finished;
        /** Why the game stopped: "finished", "cancelled", a limit, or "exception". */
        public String stopped;
        public String winner = "";
        public int turns;
        public String phase = "";
        public String turnOf = "";
        public int decisions;
        public int invalidAnswers;
        public String firstInvalid = "";
        public long millis;
        public long cpuMillis;
        public long slowestMillis;
        public String slowest = "";
        public int mostInOnePhase;
        public long heapBytes = -1;
        public Throwable error;
        public String lastDecision = "";
        public final Map<String, Integer> lifeForce = new LinkedHashMap<>();
        /** Fingerprint of every decision asked and every answer given, in order. */
        public String fingerprint = "";

        public static String csvHeader() {
            return "mode,seed,skills,stopped,winner,turns,decisions,ms,cpuMs,msPerDecision,slowestMs,slowest,"
                    + "mostInOnePhase,heapMb,invalid,lifeForce,error,fingerprint";
        }

        public String toCsv() {
            StringBuilder life = new StringBuilder();
            for (Map.Entry<String, Integer> entry : lifeForce.entrySet())
                life.append(life.length() > 0 ? " | " : "").append(entry.getKey()).append(' ').append(entry.getValue());
            return String.join(",", mode.getId(), String.valueOf(seed), quote(skills), quote(stopped), quote(winner),
                    String.valueOf(turns), String.valueOf(decisions), String.valueOf(millis), String.valueOf(cpuMillis),
                    decisions == 0 ? "" : String.format(java.util.Locale.ROOT, "%.2f", (double) millis / decisions),
                    String.valueOf(slowestMillis), quote(slowest), String.valueOf(mostInOnePhase),
                    heapBytes < 0 ? "" : String.format(java.util.Locale.ROOT, "%.1f", heapBytes / 1048576d),
                    String.valueOf(invalidAnswers), quote(life.toString()), quote(errorLine()), fingerprint);
        }

        /** The exception and the first line of our own code in its stack. */
        public String errorLine() {
            if (error == null)
                return "";
            for (StackTraceElement line : error.getStackTrace())
                if (line.getClassName().startsWith("com.gempukku"))
                    return error + " at " + line;
            return error.toString();
        }

        private static String quote(String text) {
            return "\"" + (text == null ? "" : text.replace("\"", "'").replace("\n", " ")) + "\"";
        }

        @Override
        public String toString() {
            return csvHeader() + "\n" + toCsv();
        }
    }

    private MultiSeatBotRunner() {
    }

    /** Whether the engine in this build can start a game with this many seats. */
    public static boolean canPlay(SeatPlan.Mode mode) {
        return mode == SeatPlan.Mode.ONE_ON_ONE || seatPlanConstructor() != null;
    }

    private static Constructor<?> seatPlanConstructor() {
        for (Constructor<?> constructor : DefaultSwccgGame.class.getConstructors())
            for (Class<?> type : constructor.getParameterTypes())
                if (type == SeatPlan.class)
                    return constructor;
        return null;
    }

    /** The players of a table with these bots, in seat order, named as the hall names them. */
    public static List<String> players(SeatPlan.Mode mode, List<String> skills) {
        List<String> players = new ArrayList<>();
        for (int seat = 0; seat < mode.getSeats(); seat++)
            players.add(BotIds.nextId(skills.get(seat % skills.size()), players));
        return players;
    }

    public static DefaultSwccgGame newGame(SeatPlan plan, Map<String, SwccgDeck> decks, UserFeedback feedback,
                                           SwccgFormat format, SwccgCardBlueprintLibrary library) throws Exception {
        Map<String, Integer> clocks = new HashMap<>();
        for (String player : plan.getPlayers())
            clocks.put(player, 0);
        if (plan.getMode() == SeatPlan.Mode.ONE_ON_ONE)
            return new DefaultSwccgGame(format, decks, feedback, library, clocks, false);
        // Looked up by name so this harness also compiles, and says so, with an engine that has no seats yet
        Constructor<?> constructor = seatPlanConstructor();
        List<Object> arguments = new ArrayList<>();
        boolean decksGiven = false;
        for (Class<?> type : constructor.getParameterTypes()) {
            if (type == SeatPlan.class)
                arguments.add(plan);
            else if (type == Map.class) {
                arguments.add(decksGiven ? clocks : decks);
                decksGiven = true;
            } else if (type == boolean.class)
                arguments.add(false);
            else if (type.isInstance(feedback))
                arguments.add(feedback);
            else if (type.isInstance(library))
                arguments.add(library);
            else if (type.isInstance(format))
                arguments.add(format);
            else
                throw new IllegalStateException("Unknown constructor parameter " + type);
        }
        try {
            return (DefaultSwccgGame) constructor.newInstance(arguments.toArray());
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof Exception)
                throw (Exception) e.getCause();
            throw e;
        }
    }

    public static SwccgAiController newBot(String skill) {
        switch (BotIds.normalizeSkill(skill)) {
            case BotIds.ADVANCED: return new AdvancedAi();
            case BotIds.RANDO: return new RandoCalAi();
            default: return new BeginnerAi();
        }
    }

    private static boolean isWc96(String decks) {
        return HeadlessBotVsBotRunner.DECK_WC96.equals(decks);
    }

    private static String contents(String decks, boolean dark) {
        if (isWc96(decks))
            return dark ? HeadlessBotVsBotRunner.WC96_ANH_DARK : HeadlessBotVsBotRunner.WC96_ANH_LIGHT;
        return dark ? HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK : HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT;
    }

    public static Result play(Config config, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) {
        Result result = new Result();
        result.mode = config.mode;
        result.seed = config.seed;
        List<String> players = players(config.mode, config.skills);
        result.skills = String.join(" ", players);
        Map<String, SwccgAiController> bots = new LinkedHashMap<>();
        Map<String, SwccgDeck> decks = new LinkedHashMap<>();
        List<Side> sides = new ArrayList<>();
        for (int seat = 0; seat < players.size(); seat++) {
            boolean dark = seat % 2 == 0;
            sides.add(dark ? Side.DARK : Side.LIGHT);
            decks.put(players.get(seat), DeckSerialization.buildDeckFromContents(config.decks + (dark ? " Dark" : " Light"),
                    contents(config.decks, dark), library));
            SwccgAiController bot = newBot(config.skills.get(seat % config.skills.size()));
            bots.put(players.get(seat), players.size() > 2 ? new MultiSeatAi(bot) : bot);
        }

        long heapBefore = config.memory ? usedHeap() : 0;
        long started = System.nanoTime();
        long cpuStarted = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
        DefaultSwccgGame game = null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            DefaultUserFeedback feedback = new DefaultUserFeedback();
            game = newGame(SeatPlan.of(config.mode, players, sides), decks, feedback, formats.getFormat(isWc96(config.decks) ? "premiere_anh" : "open"), library);
            feedback.setGame(game);
            game.getGameState().setRandomSeed(config.seed);
            game.startGame();
            loop(config, result, game, feedback, bots, digest, started);
            result.fingerprint = hex(digest.digest());
        } catch (Exception | StackOverflowError e) {
            result.error = e;
            result.stopped = "exception";
        }
        result.cpuMillis = (ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime() - cpuStarted) / 1_000_000;
        result.millis = (System.nanoTime() - started) / 1_000_000;
        if (game != null) {
            result.finished = game.isFinished() && !game.isCancelled();
            result.winner = game.getWinner() == null ? "" : game.getWinner();
            describe(result, game, players);
            if (config.memory)
                result.heapBytes = usedHeap() - heapBefore;
            game.isFinished();   // still in use, so the memory above is this game's
        }
        return result;
    }

    private static void loop(Config config, Result result, DefaultSwccgGame game, DefaultUserFeedback feedback,
                             Map<String, SwccgAiController> bots, MessageDigest digest, long started) throws Exception {
        String phaseKey = "";
        int inPhase = 0;
        int invalidInARow = 0;
        while (!game.isFinished() && !game.isCancelled()) {
            if (result.decisions >= config.maxDecisions) {
                result.stopped = "decision limit " + config.maxDecisions;
                return;
            }
            if ((System.nanoTime() - started) / 1_000_000 >= config.maxMillis) {
                result.stopped = "time limit " + config.maxMillis + " ms";
                return;
            }
            String asked = null;
            for (String player : bots.keySet())
                if (feedback.getAwaitingDecision(player) != null) {
                    asked = player;
                    break;
                }
            if (asked == null) {
                result.stopped = "nobody is asked anything and the game is not over";
                return;
            }

            GameState state = game.getGameState();
            String key = state.getCurrentPlayerId() + "/" + state.getPlayersLatestTurnNumber(state.getCurrentPlayerId()) + "/" + state.getCurrentPhase();
            inPhase = key.equals(phaseKey) ? inPhase + 1 : 1;
            phaseKey = key;
            result.mostInOnePhase = Math.max(result.mostInOnePhase, inPhase);
            if (inPhase > config.maxDecisionsInPhase) {
                result.stopped = "loop: " + inPhase + " decisions in " + key;
                return;
            }

            AwaitingDecision decision = feedback.getAwaitingDecision(asked);
            result.lastDecision = asked + ": " + decision.getDecisionType() + " " + decision.getText();
            long askedAt = System.nanoTime();
            SwccgAiController bot = bots.get(asked);
            bot.setGame(game);
            String answer = bot.decide(asked, decision, state);
            bot.getChatMessage();
            digest.update((asked + "|" + decision.getDecisionType() + "|" + decision.getText() + "|" + answer + "\n")
                    .getBytes(StandardCharsets.UTF_8));
            feedback.participantDecided(asked);
            try {
                decision.decisionMade(answer);
                game.carryOutPendingActionsUntilDecisionNeeded();
                invalidInARow = 0;
            } catch (DecisionResultInvalidException e) {
                result.invalidAnswers++;
                if (result.firstInvalid.isEmpty())
                    result.firstInvalid = result.lastDecision + " answer=" + answer;
                feedback.sendAwaitingDecision(asked, decision);
                if (++invalidInARow >= 20) {
                    result.stopped = "answer refused 20 times: " + result.lastDecision + " answer=" + answer;
                    return;
                }
            }
            result.decisions++;
            long took = (System.nanoTime() - askedAt) / 1_000_000;
            if (took > result.slowestMillis) {
                result.slowestMillis = took;
                result.slowest = key + " " + result.lastDecision;
            }
        }
        result.stopped = game.isCancelled() ? "cancelled" : "finished";
    }

    private static void describe(Result result, DefaultSwccgGame game, List<String> players) {
        try {
            GameState state = game.getGameState();
            result.phase = String.valueOf(state.getCurrentPhase());
            result.turnOf = state.getCurrentPlayerId();
            for (String player : players) {
                result.turns = Math.max(result.turns, state.getPlayersLatestTurnNumber(player));
                result.lifeForce.put(player, state.getPlayerLifeForce(player));
            }
        } catch (RuntimeException e) {
            if (result.error == null)
                result.error = e;
        }
    }

    private static long usedHeap() {
        Runtime runtime = Runtime.getRuntime();
        for (int i = 0; i < 3; i++)
            System.gc();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    private static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 8; i++)
            text.append(String.format("%02x", bytes[i]));
        return text.toString();
    }
}
