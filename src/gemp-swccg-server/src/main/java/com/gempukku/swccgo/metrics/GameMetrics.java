package com.gempukku.swccgo.metrics;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.GameResultListener;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/**
 * Counts games in which at least one person plays: starts, a few turns, ends, games left unfinished, and returns
 * (docs/statistics.md). The hall tells it about games; a look once a minute, on a thread of its own, sees the turns and
 * whether people are still there, so a running game does nothing for it. Games of bots alone, sabacc tables,
 * Podraces, lightsaber matches and Senate Politics are not counted; look checks, Try a card and replays never come through the hall.
 * <p>
 * A game is known in the rows by a random number made for them, which is found nowhere else.
 */
public class GameMetrics {
    /** The turns that are counted when a game gets to them. */
    static final int[] MILESTONES = {3, 5, 10};
    /** A game is left unfinished when no person was there for this long, or when it is put away before its end. */
    static final int MINUTES_AWAY = 30;
    private static final int MOST_GUESTS_REMEMBERED = 5000;
    private static final long MINUTE_MS = 60_000L;

    private final MetricsRecorder _recorder;
    private final LongSupplier _clock;
    private final Map<String, Watched> _watched = new ConcurrentHashMap<>();
    /** Guest game ids and their guests, between sitting down and the start. */
    private final Map<String, String> _guestOf = new ConcurrentHashMap<>();
    /** Guests whose browser does not ask to be left alone, the latest ones. In memory only. */
    private final Map<String, Boolean> _mayHaveId = Collections.synchronizedMap(new LinkedHashMap<String, Boolean>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > MOST_GUESTS_REMEMBERED;
        }
    });
    private ScheduledExecutorService _looks;

    private static final class Watched {
        final SwccgGameMediator game;
        final String number = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        final List<String> people = new ArrayList<>();
        final long since;
        volatile String guestId;
        volatile boolean member;
        // The rest is only touched under the lock of this object
        int lastTurn;
        int activeMinutes;
        int minutesAway;
        boolean leftCounted;
        boolean over;

        Watched(SwccgGameMediator game, long since) {
            this.game = game;
            this.since = since;
        }
    }

    public GameMetrics(MetricsRecorder recorder) {
        this(recorder, System::currentTimeMillis);
    }

    GameMetrics(MetricsRecorder recorder, LongSupplier clock) {
        _recorder = recorder;
        _clock = clock;
    }

    public synchronized void startLooking() {
        if (_looks != null)
            return;
        _looks = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "metrics-games");
            thread.setDaemon(true);
            return thread;
        });
        _looks.scheduleWithFixedDelay(this::look, 1, 1, TimeUnit.MINUTES);
    }

    /** The server stops. Games that run now go on after the restart or are lost with it: neither is counted. */
    public synchronized void stop() {
        if (_looks != null)
            _looks.shutdownNow();
        _watched.clear();
    }

    /** The anonymous id of a guest in the statistics: made from their guest id, but not the same. */
    public static String anonymousId(String guestId) {
        if (guestId == null)
            return null;
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(("statistics:" + guestId).getBytes(StandardCharsets.UTF_8));
            return "v" + HexFormat.of().formatHex(hash, 0, 8);
        } catch (NoSuchAlgorithmException exp) {
            throw new IllegalStateException(exp);
        }
    }

    /** What the guest's browser says about being followed, from the request that starts or resumes a game. */
    public void guestAsked(String guestId, boolean doNotTrack) {
        if (guestId == null)
            return;
        if (doNotTrack)
            _mayHaveId.remove(guestId);
        else
            _mayHaveId.put(guestId, Boolean.TRUE);
    }

    /** A guest is about to play this game. Call before {@link #started}. */
    public void guestSits(String gameId, String guestId) {
        _guestOf.put(gameId, guestId);
    }

    /** A new game has started. */
    public void started(SwccgGameMediator game, String guestId) {
        safely(() -> {
            String sitting = _guestOf.remove(game.getGameId());
            Watched watched = watch(game, guestId != null ? guestId : sitting);
            if (watched == null)
                return;
            count(MetricsEventType.GAME_START, watched, Map.of("side", side(watched), "bot", bot(game)));
        });
    }

    /** A person came back to their saved game. */
    public void resumed(SwccgGameMediator game, String guestId, long lastPlayed) {
        safely(() -> {
            Watched watched = watch(game, guestId);
            if (watched == null)
                return;
            long days = lastPlayed <= 0 ? 0 : (_clock.getAsLong() - lastPlayed) / (24 * 60 * MINUTE_MS);
            count(MetricsEventType.GAME_RESUME, watched, Map.of("days_since_last_visit", number(days)));
        });
    }

    /** The server put a game back in play by itself: its end is counted, but nobody "came back". */
    public void wentOnAfterRestart(SwccgGameMediator game) {
        safely(() -> watch(game, null));
    }

    /** A guest signed up, having played up to this turn. */
    public void guestSignedUp(int turnsPlayed) {
        _recorder.record(MetricsEventType.SIGNUP_AFTER_GUEST, null, null, true, false, Map.of("turns_played", number(turnsPlayed)));
    }

    /** The guest in this game has an account now. */
    public void becameMember(String gameId) {
        Watched watched = _watched.get(gameId);
        if (watched != null) {
            watched.member = true;
            watched.guestId = null;
        }
    }

    private Watched watch(SwccgGameMediator game, String guestId) {
        if (game.getSabaccTable() != null || game.getPodraceTable() != null || game.getLightsaberTable() != null || game.getSenateTable() != null
                || game.getSenateBattleTable() != null || game.getAsteroidTable() != null || game.getOddsTable() != null)
            return null;
        Watched watched = new Watched(game, _clock.getAsLong());
        for (SwccgGameParticipant participant : game.getPlayersPlaying()) {
            if (!Player.isBot(participant.getPlayerId()))
                watched.people.add(participant.getPlayerId());
        }
        if (watched.people.isEmpty())
            return null;
        watched.member = guestId == null;
        watched.guestId = guestId != null && _mayHaveId.containsKey(guestId) ? anonymousId(guestId) : null;
        watched.lastTurn = turnOf(game);
        Watched before = _watched.put(game.getGameId(), watched);
        if (before != null) {
            // Put away and taken up again within the same minute
            synchronized (before) {
                if (!before.over)
                    left(before);
                before.over = true;
            }
        }
        game.addGameResultListener(new EndListener(watched));
        return watched;
    }

    /** Once a minute: turns, and whether people are still there. */
    void look() {
        for (Watched watched : _watched.values())
            safely(() -> look(watched));
    }

    private void look(Watched watched) {
        SwccgGameMediator game = watched.game;
        synchronized (watched) {
            if (watched.over)
                return;
            // Its listener tells how a finished game ended; this is only the net below it
            if (game.isFinished()) {
                over(watched, "finished");
                return;
            }
            countTurns(watched);
            if (game.isDestroyed()) {
                left(watched);
                watched.over = true;
                _watched.remove(game.getGameId(), watched);
                return;
            }
            if (watched.people.stream().anyMatch(game::hasLiveClientConnection)) {
                watched.activeMinutes++;
                watched.minutesAway = 0;
            } else if (++watched.minutesAway >= MINUTES_AWAY) {
                left(watched);
            }
        }
    }

    private void countTurns(Watched watched) {
        int turn = turnOf(watched.game);
        for (int milestone : MILESTONES) {
            if (watched.lastTurn < milestone && turn >= milestone)
                count(MetricsEventType.TURN_REACHED, watched, Map.of("turn", number(milestone), "phase", phaseOf(watched.game)));
        }
        watched.lastTurn = Math.max(watched.lastTurn, turn);
    }

    /** Counted once for a game, however often people come and go. */
    private void left(Watched watched) {
        if (watched.leftCounted)
            return;
        watched.leftCounted = true;
        count(MetricsEventType.GAME_ABANDONED, watched, Map.of(
                "last_turn", number(watched.lastTurn), "last_phase", phaseOf(watched.game), "waiting_for", waitingFor(watched),
                "active_minutes", number(watched.activeMinutes), "total_minutes", minutes(watched)));
    }

    private void over(Watched watched, String result) {
        synchronized (watched) {
            if (watched.over)
                return;
            watched.over = true;
            _watched.remove(watched.game.getGameId(), watched);
            countTurns(watched);
            count(MetricsEventType.GAME_END, watched, Map.of("result", result, "turns", number(watched.lastTurn),
                    "active_minutes", number(watched.activeMinutes), "total_minutes", minutes(watched)));
        }
    }

    private class EndListener implements GameResultListener {
        private final Watched _game;

        EndListener(Watched game) {
            _game = game;
        }

        @Override
        public void gameFinished(String winnerPlayerId, String winReason, Map<String, String> loserPlayerIdsWithReasons, String winnerSide, String loserSide) {
            won(Collections.singletonList(winnerPlayerId));
        }

        @Override
        public void gameFinishedForSeats(SeatPlan seatPlan, List<String> winners, String winReason, Map<String, String> losersWithReasons) {
            won(winners);
        }

        private void won(Collection<String> winners) {
            safely(() -> over(_game, _game.people.size() > 1 ? "finished"
                    : winners.contains(_game.people.get(0)) ? "person_won" : "bot_won"));
        }

        @Override
        public void gameCancelled() {
            safely(() -> over(_game, "cancelled"));
        }
    }

    private void count(MetricsEventType event, Watched watched, Map<String, String> details) {
        _recorder.record(event, watched.guestId, watched.number, watched.member, watched.guestId == null, details);
    }

    /** Nothing that goes wrong here may reach the game or the hall. */
    private void safely(Runnable counting) {
        try {
            counting.run();
        } catch (RuntimeException exp) {
            _recorder.failed("a game could not be counted", exp);
        }
    }

    /** The one tap after a game: did it run fine, or was something off? Not tied to the game or to who answers. */
    public void answered(SwccgGameMediator game, boolean fine, boolean member) {
        safely(() -> _recorder.record(MetricsEventType.GAME_FEEDBACK, null, null, member, true,
                Map.of("answer", fine ? "fine" : "off", "bot", bot(game), "format", game.getFormat().getCode().toLowerCase(java.util.Locale.ROOT))));
    }

    /** The turn a game is in: the highest of its players' turn numbers. */
    public static int turnOf(SwccgGameMediator game) {
        GameState state = game.getGameState();
        int turn = 0;
        if (state != null) {
            for (SwccgGameParticipant participant : game.getPlayersPlaying())
                turn = Math.max(turn, state.getPlayersLatestTurnNumber(participant.getPlayerId()));
        }
        return turn;
    }

    private static String phaseOf(SwccgGameMediator game) {
        Phase phase = game.getGameState() == null ? null : game.getGameState().getCurrentPhase();
        return (phase == null ? Phase.BETWEEN_TURNS : phase).name();
    }

    /** The side of the one person in a game, else both. */
    private static String side(Watched watched) {
        GameState state = watched.game.getGameState();
        if (watched.people.size() != 1 || state == null)
            return "both";
        return state.getSide(watched.people.get(0)) == Side.DARK ? "dark" : "light";
    }

    private static String bot(SwccgGameMediator game) {
        List<SwccgGameParticipant> players = game.getPlayersPlaying();
        if (players.size() > 2)
            return "several";
        for (SwccgGameParticipant player : players) {
            String name = player.getPlayerId();
            if (Player.isBot(name))
                return name.startsWith(Player.AI_BEGINNER_ID) ? "ozzel" : name.startsWith(Player.AI_ADVANCED_ID) ? "yoda" : "rando";
        }
        return "none";
    }

    private static String waitingFor(Watched watched) {
        String waiting = "nobody";
        for (SwccgGameParticipant participant : watched.game.getPlayersPlaying()) {
            if (watched.game.getAwaitingDecision(participant.getPlayerId()) != null) {
                if (watched.people.contains(participant.getPlayerId()))
                    return "person";
                waiting = "bot";
            }
        }
        return waiting;
    }

    private String minutes(Watched watched) {
        return number((_clock.getAsLong() - watched.since) / MINUTE_MS);
    }

    private static String number(long value) {
        return String.valueOf(Math.max(0, Math.min(999_999, value)));
    }
}
