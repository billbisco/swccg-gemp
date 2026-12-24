package com.gempukku.swccgo.watch;

import com.gempukku.swccgo.ai.AiRegistry;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgGameParticipant;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Look checks as real games on the Test server. A person has one seat; the computer has the other, where it plays the
 * moves the look check gives it and passes on everything else. Nothing is recorded and no achievement is given.
 */
public final class LookGames {
    public static final String FORMAT_CODE = "open";
    static final String COMPUTER = "Look Check Computer";
    /** A person who wanders off leaves the game open; it is dropped when somebody opens one after this long. */
    private static final long KEEP_MILLIS = 6L * 60 * 60 * 1000;

    private final SwccgoServer _server;
    private final SwccgoFormatLibrary _formats;
    private final Map<String, Seat> _games = new ConcurrentHashMap<>();

    private record Seat(LookCheck check, String human, Side side, LookTable table, SwccgGameMediator mediator, long openedAt) {
    }

    public LookGames(SwccgoServer server, SwccgoFormatLibrary formats) {
        _server = server;
        _formats = formats;
    }

    /** Opens the look check for this person and returns the game id. An earlier one of theirs is closed. */
    public String open(LookCheck check, String human, Side side) {
        closeOld(human);
        SwccgFormat format = _formats.getFormat(FORMAT_CODE);
        SwccgGameParticipant[] seats = {
                new SwccgGameParticipant(human, LookTable.deck(check, side)),
                new SwccgGameParticipant(COMPUTER, LookTable.deck(check, side == Side.DARK ? Side.LIGHT : Side.DARK))
        };
        SwccgGameMediator mediator = _server.createNewGame(format, null, "Casual", seats,
                false, false, true, false, false, true,
                3600, 60, true, false, false, null, false);
        String gameId = mediator.getGameId();
        mediator.getWriteLock().lock();
        try {
            mediator.stopAtEveryPhase();
            mediator.getSwccgGame().setAchievementListener(null);
            LookTable table = new LookTable(mediator.getSwccgGame(), mediator.getSaveRoot().feedback(), check);
            // The whole board is laid out before the page connects, so the page draws it in one go
            table.setUp();
            _games.put(gameId, new Seat(check, human, side, table, mediator, System.currentTimeMillis()));
            AiRegistry.register(gameId, COMPUTER, new Computer(table));
        } catch (RuntimeException ex) {
            _games.remove(gameId);
            _server.removeGame(gameId);
            throw ex;
        } finally {
            mediator.getWriteLock().unlock();
        }
        playOnceConnected(mediator, human);
        return gameId;
    }

    /** The computer waits for the page to show the board, so its first move is seen too. */
    private static void playOnceConnected(SwccgGameMediator mediator, String human) {
        Thread thread = new Thread(() -> {
            try {
                for (int i = 0; i < 240 && !mediator.hasLiveClientConnection(human); i++)
                    Thread.sleep(250L);
                Thread.sleep(3000L);
                if (!mediator.isDestroyed())
                    mediator.resumeGame();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }, "look-check-start");
        thread.setDaemon(true);
        thread.start();
    }

    private void closeOld(String human) {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Seat> game : _games.entrySet()) {
            if (game.getValue().human().equals(human) || now - game.getValue().openedAt() > KEEP_MILLIS) {
                _games.remove(game.getKey());
                _server.removeGame(game.getKey());
            }
        }
    }

    /** The look check this person is playing in this game, or null. */
    public LookCheck check(String gameId, String human) {
        return withSeat(gameId, human, Seat::check);
    }

    public Side side(String gameId, String human) {
        return withSeat(gameId, human, Seat::side);
    }

    /** The step this person is on, counted from 0; the number of steps when all are done. */
    public int currentStep(String gameId, String human) {
        return withSeat(gameId, human, seat -> seat.table().currentStep(seat.side()));
    }

    /**
     * What to answer to this person's pending decision to carry on with the written steps, or null.
     * @param finishing true to play no new move, only finish what the last one began
     */
    public LookTable.Reply next(String gameId, String human, boolean finishing) {
        return withSeat(gameId, human, seat -> {
            if (finishing && seat.table().isSettled(seat.human()))
                return null;
            LookTable.Reply reply = seat.table().nextReply(seat.human());
            if (reply != null)
                seat.table().played(reply);
            return reply;
        });
    }

    /** This person is about to give this answer by hand: ticks off the move it carries out, if it is one. */
    public void answering(String gameId, String human, String answer) {
        withSeat(gameId, human, seat -> {
            LookTable.Reply reply = seat.table().nextReply(seat.human());
            if (reply != null && reply.move() != null && answer != null
                    && Set.of(reply.answer().split(",")).equals(new HashSet<>(Arrays.asList(answer.split(",")))))
                seat.table().played(reply);
            return null;
        });
    }

    private <T> T withSeat(String gameId, String human, Function<Seat, T> work) {
        Seat seat = gameId == null ? null : _games.get(gameId);
        if (seat == null || !seat.human().equals(human))
            return null;
        seat.mediator().getWriteLock().lock();
        try {
            return work.apply(seat);
        } finally {
            seat.mediator().getWriteLock().unlock();
        }
    }

    private record Computer(LookTable table) implements SwccgAiController {
        @Override
        public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
            LookTable.Reply reply = table.nextReply(playerId);
            if (reply == null)
                return LookTable.passAnswer(decision);
            table.played(reply);
            return reply.answer();
        }
    }
}
