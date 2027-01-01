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
import com.gempukku.swccgo.guest.PlayNowGames;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Look checks as real games on the Test server. A person has one seat; the computer has the other, where it plays the
 * moves the look check gives it and passes on everything else. Nothing is recorded and no achievement is given.
 * The person is a signed-in player under their own name, or a guest sitting as "Light Side" or "Dark Side".
 */
public final class LookGames {
    public static final String FORMAT_CODE = "open";
    static final String COMPUTER = "Look Check Computer";
    /** A person who wanders off leaves the game open; it is dropped when somebody opens one after this long. */
    private static final long KEEP_MILLIS = 6L * 60 * 60 * 1000;
    /** Guests' look checks from one address; the oldest makes room for a new one. */
    static final int MOST_PER_IP = 6;
    /** Guests' look checks on the whole server; a new one is refused while they are all less than an hour old. */
    static final int MOST_GUEST_GAMES = 24;
    private static final long GUEST_MILLIS = 60L * 60 * 1000;

    private final SwccgoServer _server;
    private final SwccgoFormatLibrary _formats;
    private final PlayNowGames _guestSeats;
    private final Map<String, Seat> _games = new ConcurrentHashMap<>();

    /**
     * @param owner who opened it: a username, or a guest id
     * @param human the name of their seat in the game: the username, or "Light Side"/"Dark Side" for a guest
     * @param ip a guest's address (in memory only, for the limit), or null for a signed-in player
     */
    private record Seat(LookCheck check, String owner, String human, String ip, Side side, LookTable table,
                        SwccgGameMediator mediator, long openedAt) {
    }

    public LookGames(SwccgoServer server, SwccgoFormatLibrary formats, PlayNowGames guestSeats) {
        _server = server;
        _formats = formats;
        _guestSeats = guestSeats;
    }

    /** Opens the look check for a signed-in player and returns the game id. An earlier one of theirs is closed. */
    public String open(LookCheck check, String player, Side side) {
        closeOld(player);
        return open(check, player, player, null, side);
    }

    /**
     * Opens the look check for a guest, who can reach this game and no other. An earlier one of theirs is closed.
     * @return the game id, or null when guests have too many look checks open
     */
    public synchronized String openForGuest(LookCheck check, String guestId, String ip, Side side) {
        closeOld(guestId);
        if (!makeRoomForGuest(ip))
            return null;
        String seatId = (side == Side.DARK ? PlayNowSide.DARK : PlayNowSide.LIGHT).getSeatName();
        String gameId = open(check, guestId, seatId, String.valueOf(ip), side);
        _guestSeats.addLookSeat(gameId, guestId, seatId);
        return gameId;
    }

    private boolean makeRoomForGuest(String ip) {
        long now = System.currentTimeMillis();
        List<Map.Entry<String, Seat>> guests = _games.entrySet().stream()
                .filter(game -> game.getValue().ip() != null)
                .sorted(Comparator.comparingLong(game -> game.getValue().openedAt()))
                .toList();
        List<Map.Entry<String, Seat>> sameIp = guests.stream().filter(game -> game.getValue().ip().equals(String.valueOf(ip))).toList();
        if (sameIp.size() >= MOST_PER_IP) {
            close(sameIp.get(0).getKey());
            return true;
        }
        if (guests.size() < MOST_GUEST_GAMES)
            return true;
        if (now - guests.get(0).getValue().openedAt() < GUEST_MILLIS)
            return false;
        close(guests.get(0).getKey());
        return true;
    }

    private String open(LookCheck check, String owner, String human, String ip, Side side) {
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
            _games.put(gameId, new Seat(check, owner, human, ip, side, table, mediator, System.currentTimeMillis()));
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

    private void closeOld(String owner) {
        long now = System.currentTimeMillis();
        for (Map.Entry<String, Seat> game : _games.entrySet()) {
            if (game.getValue().owner().equals(owner) || now - game.getValue().openedAt() > KEEP_MILLIS)
                close(game.getKey());
        }
    }

    private void close(String gameId) {
        _games.remove(gameId);
        _guestSeats.removeLookSeat(gameId);
        _server.removeGame(gameId);
    }

    /** The look check this person (a username or a guest id) is playing in this game, or null. */
    public LookCheck check(String gameId, String owner) {
        return withSeat(gameId, owner, Seat::check);
    }

    public Side side(String gameId, String owner) {
        return withSeat(gameId, owner, Seat::side);
    }

    /** The step this person is on, counted from 0; the number of steps when all are done. */
    public int currentStep(String gameId, String owner) {
        return withSeat(gameId, owner, seat -> seat.table().currentStep(seat.side()));
    }

    /**
     * What to answer to this person's pending decision to carry on with the written steps, or null.
     * @param step the step being played; when this person is past it, no new move is played, only what the last one
     *             began is finished
     */
    public LookTable.Reply next(String gameId, String owner, int step) {
        return withSeat(gameId, owner, seat -> {
            if (seat.table().currentStep(seat.side()) > step && seat.table().isSettled(seat.human()))
                return null;
            LookTable.Reply reply = seat.table().nextReply(seat.human());
            if (reply != null)
                seat.table().played(reply);
            return reply;
        });
    }

    /** This person is about to give this answer by hand: ticks off the move it carries out, if it is one. */
    public void answering(String gameId, String owner, String answer) {
        withSeat(gameId, owner, seat -> {
            LookTable.Reply reply = seat.table().nextReply(seat.human());
            if (reply != null && reply.move() != null && answer != null
                    && Set.of(reply.answer().split(",")).equals(new HashSet<>(Arrays.asList(answer.split(",")))))
                seat.table().played(reply);
            return null;
        });
    }

    private <T> T withSeat(String gameId, String owner, Function<Seat, T> work) {
        Seat seat = gameId == null ? null : _games.get(gameId);
        if (seat == null || !seat.owner().equals(owner))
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
