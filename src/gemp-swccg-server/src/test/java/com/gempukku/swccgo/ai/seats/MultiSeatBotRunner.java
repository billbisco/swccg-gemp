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
        /** A deck for every seat instead of {@link #decks}; the game is played as Open. */
        public List<SwccgDeck> seatDecks;
        /** A {@link ScriptedPerson} called Ann sits in this seat, counted from 0; -1 for nobody. */
        public int personSeat = -1;
        /** The bots battle as many players at once as they can, and join most battles, on either side ({@link EagerToFight}). */
        public boolean eager = false;
        /** 0: all bots mind their Life Force when they draw. 1: those in odd seats draw freely, 2: those in even seats (counted from 0), 3: all. */
        public int freeDrawers = 0;
        /** Everybody keeps what they could use at any time: {@link PatientPlayer}. */
        public boolean patient = false;
        /** Looks at the game while it is played, or null. */
        public Watcher watcher;
        public long seed = 1;
        public int maxDecisions = 60_000;
        public long maxMillis = 300_000L;
        /** Stop when this many decisions pass in one phase of one turn: the bots go round in circles. */
        public int maxDecisionsInPhase = 3000;
        /** Measure the memory the game holds (runs the garbage collector, slow). */
        public boolean memory = false;
    }

    /** Looks at a game while it is played. */
    public interface Watcher {
        void start(DefaultSwccgGame game);

        void atQuestion(String asked, AwaitingDecision decision) throws Exception;

        void answered(String player, AwaitingDecision decision, String answer);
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
        /** Earlier states kept for a revert, and the memory held without them. */
        public int snapshots;
        public long heapWithoutSnapshots = -1;
        public Throwable error;
        public String lastDecision = "";
        /** The last decisions with their answers, oldest first. */
        public final java.util.ArrayDeque<String> latest = new java.util.ArrayDeque<>();
        public final Map<String, Integer> lifeForce = new LinkedHashMap<>();
        /** Fingerprint of every decision asked and every answer given, in order. */
        public String fingerprint = "";

        public static String csvHeader() {
            return "mode,seed,skills,stopped,winner,turns,decisions,ms,cpuMs,msPerDecision,slowestMs,slowest,"
                    + "mostInOnePhase,heapMb,snapshots,heapWithoutSnapshotsMb,invalid,lifeForce,error,fingerprint";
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
                    String.valueOf(snapshots),
                    heapWithoutSnapshots < 0 ? "" : String.format(java.util.Locale.ROOT, "%.1f", heapWithoutSnapshots / 1048576d),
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

    /** The players of a table with these bots, in seat order, named as the hall names them. */
    public static List<String> players(SeatPlan.Mode mode, List<String> skills) {
        List<String> players = new ArrayList<>();
        for (int seat = 0; seat < mode.getSeats(); seat++)
            players.add(BotIds.nextId(skills.get(seat % skills.size()), players));
        return players;
    }

    public static DefaultSwccgGame newGame(SeatPlan plan, Map<String, SwccgDeck> decks, UserFeedback feedback,
                                           SwccgFormat format, SwccgCardBlueprintLibrary library) {
        Map<String, Integer> clocks = new HashMap<>();
        for (String player : plan.getPlayers())
            clocks.put(player, 0);
        return new DefaultSwccgGame(format, plan, decks, feedback, library, clocks, false);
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

    static String contents(String decks, boolean dark) {
        if (isWc96(decks))
            return dark ? HeadlessBotVsBotRunner.WC96_ANH_DARK : HeadlessBotVsBotRunner.WC96_ANH_LIGHT;
        return dark ? HeadlessBotVsBotRunner.OPEN40_BEGINNER_DARK : HeadlessBotVsBotRunner.OPEN40_BEGINNER_LIGHT;
    }

    public static Result play(Config config, SwccgCardBlueprintLibrary library, SwccgoFormatLibrary formats) {
        Result result = new Result();
        result.mode = config.mode;
        result.seed = config.seed;
        List<String> players = players(config.mode, config.skills);
        if (config.personSeat >= 0)
            players.set(config.personSeat, "Ann");
        result.skills = String.join(" ", players);
        Map<String, SwccgAiController> bots = new LinkedHashMap<>();
        Map<String, SwccgDeck> decks = new LinkedHashMap<>();
        List<Side> sides = new ArrayList<>();
        for (int seat = 0; seat < players.size(); seat++) {
            boolean dark = seat % 2 == 0;
            SwccgDeck deck = config.seatDecks != null ? config.seatDecks.get(seat) : DeckSerialization.buildDeckFromContents(
                    config.decks + (dark ? " Dark" : " Light"), contents(config.decks, dark), library);
            sides.add(deck.getSide(library));
            decks.put(players.get(seat), deck);
            SwccgAiController bot = newBot(config.skills.get(seat % config.skills.size()));
            bots.put(players.get(seat), seat == config.personSeat ? new ScriptedPerson(config.seed) : players.size() > 2 ? config.eager ? new MultiSeatAi(bot, new EagerToFight(config.seed + seat)) : new MultiSeatAi(bot) : bot);
        }

        int place = 0;
        for (SwccgAiController bot : bots.values()) {
            if (bot instanceof MultiSeatAi && (config.freeDrawers & (place % 2 == 1 ? 1 : 2)) != 0)
                ((MultiSeatAi) bot).drawFreely();
            place++;
        }

        if (config.patient)
            bots.replaceAll((player, bot) -> new PatientPlayer(bot));

        long heapBefore = config.memory ? usedHeap() : 0;
        long started = System.nanoTime();
        long cpuStarted = ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
        DefaultSwccgGame game = null;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            DefaultUserFeedback feedback = new DefaultUserFeedback();
            game = newGame(SeatPlan.of(config.mode, players, sides), decks, feedback, formats.getFormat(config.seatDecks == null && isWc96(config.decks) ? "premiere_anh" : "open"), library);
            feedback.setGame(game);
            game.getGameState().setRandomSeed(config.seed);
            if (config.watcher != null)
                config.watcher.start(game);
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
            result.winner = String.join(" and ", game.getWinners());
            describe(result, game, players);
            result.snapshots = snapshots(game).size();
            if (config.memory) {
                result.heapBytes = usedHeap() - heapBefore;
                snapshots(game).clear();
                result.heapWithoutSnapshots = usedHeap() - heapBefore;
            }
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
            if (config.watcher != null)
                config.watcher.atQuestion(asked, decision);
            long askedAt = System.nanoTime();
            SwccgAiController bot = bots.get(asked);
            bot.setGame(game);
            String answer = bot.decide(asked, decision, state);
            bot.getChatMessage();
            digest.update((asked + "|" + decision.getDecisionType() + "|" + decision.getText() + "|" + answer + "\n")
                    .getBytes(StandardCharsets.UTF_8));
            result.latest.add(result.lastDecision + " -> " + answer + chosenText(decision, answer));
            if (result.latest.size() > 40)
                result.latest.remove();
            if (config.watcher != null)
                config.watcher.answered(asked, decision, answer);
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

    private static String chosenText(AwaitingDecision decision, String answer) {
        String[] texts = decision.getDecisionParameters().get("actionText");
        String[] cards = decision.getDecisionParameters().get("cardId");
        if (texts == null || answer == null || !answer.matches("\\d+") || Integer.parseInt(answer) >= texts.length)
            return "";
        int index = Integer.parseInt(answer);
        return " (" + texts[index] + (cards == null ? "" : ", card " + cards[index]) + ", of " + texts.length + ")";
    }

    private static void describe(Result result, DefaultSwccgGame game, List<String> players) {
        try {
            GameState state = game.getGameState();
            if (!result.finished)
                for (com.gempukku.swccgo.logic.timing.Action action : game.getActionsEnvironment().getActionsInProgress())
                    result.latest.add("in progress: " + action.getClass().getName() + " \"" + action.getText() + "\" by " + action.getPerformingPlayer()
                            + " card " + (action.getActionSource() == null ? null : action.getActionSource().getTitle())
                            + " against " + action.getChosenOpponent());
            if (!result.finished) {
                result.latest.add("still in: " + (state.getSeatsInPlay() == null ? players : state.getSeatsInPlay().getPlayersIn()));
                result.latest.addAll(state.getLastMessages());
            }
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

    /** The game's own list, which it does not hand out. */
    private static List<?> snapshots(DefaultSwccgGame game) {
        try {
            java.lang.reflect.Field field = DefaultSwccgGame.class.getDeclaredField("_snapshots");
            field.setAccessible(true);
            return (List<?>) field.get(game);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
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
