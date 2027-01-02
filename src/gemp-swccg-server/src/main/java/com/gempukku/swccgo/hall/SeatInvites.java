package com.gempukku.swccgo.hall;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Empty seats at minigame tables that wait for a person (ticket 1989). Whoever has the code may sit down; an
 * open one is also listed for everybody. A seat waits as long as its host's page keeps asking about it, and a while
 * longer. Kept in memory: a restart forgets those that still wait. One that was taken is also kept with its game, as long as
 * that is played ({@link #keep}, {@link #putBack}).
 */
public class SeatInvites {
    /** The host's page asks every few seconds (once a minute from a tab in the background); after this long without it the host is not at the table. */
    static final long AWAY_MS = 100_000;
    /** A link still works this long after the host was last there. */
    static final long KEEP_MS = 30 * 60_000;
    /** A seat that was taken is kept this long, so that the two can play again. */
    static final long KEEP_PLAYED_MS = 4 * 60 * 60_000;
    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;

    /** One empty seat. */
    public static final class Seat {
        public final String code;
        public final String host;
        /** Which minigame: the id of a {@link FriendGame}. */
        public final String game;
        /** What the host chose there: the sabacc dealer whose table it is, the racer and the length of the race. */
        public final String table;
        public final boolean open;
        /** For another game with the same person: who is expected. Else null. */
        public final String expects;
        private long _seen;
        private String _gameId;
        private String _guest;
        private String _guestsTable;
        private Seat _next;

        private Seat(String code, String host, String game, String table, boolean open, String expects, long now) {
            this.code = code;
            this.host = host;
            this.game = game;
            this.table = table;
            this.open = open;
            this.expects = expects;
            _seen = now;
        }

        public String gameId() {
            return _gameId;
        }

        public String guest() {
            return _guest;
        }
    }

    /** Opens the game when somebody sits down. */
    public interface Starter {
        String start(Seat seat) throws HallException;
    }

    private final Map<String, Seat> _seats = new LinkedHashMap<>();
    private final SecureRandom _random = new SecureRandom();
    private final LongSupplier _clock;

    public SeatInvites(LongSupplier clock) {
        _clock = clock;
    }

    /** A new empty seat for this host; an older one of theirs that still waits is taken away. */
    public synchronized Seat open(String host, String game, String table, boolean open) {
        return open(host, game, table, open, null);
    }

    private Seat open(String host, String game, String table, boolean open, String expects) {
        prune();
        _seats.values().removeIf(seat -> seat.host.equals(host) && seat._gameId == null);
        String code;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++)
                sb.append(LETTERS.charAt(_random.nextInt(LETTERS.length())));
            code = sb.toString();
        } while (_seats.containsKey(code));
        Seat seat = new Seat(code, host, game, table, open, expects, _clock.getAsLong());
        _seats.put(code, seat);
        return seat;
    }

    /** The seat with this code, or null. {@code viewer} (may be null) is noted when it is the host. */
    public synchronized Seat find(String code, String viewer) {
        prune();
        Seat seat = code == null ? null : _seats.get(code.toUpperCase(java.util.Locale.ROOT));
        if (seat != null && seat.host.equals(viewer))
            seat._seen = _clock.getAsLong();
        return seat;
    }

    public synchronized boolean isHostThere(Seat seat) {
        return _clock.getAsLong() - seat._seen < AWAY_MS;
    }

    /** The open seats whose host is there, the longest wait first. */
    public synchronized List<Seat> waiting() {
        prune();
        List<Seat> waiting = new ArrayList<>();
        for (Seat seat : _seats.values())
            if (seat.open && seat._gameId == null && isHostThere(seat))
                waiting.add(seat);
        return waiting;
    }

    /** Sits this player down: once only, and only while the host is there. Returns the game's id. */
    public String sit(Seat seat, String guest, Starter starter) throws HallException {
        return sit(seat, guest, seat.table, starter);
    }

    /** As above; {@code guestsTable} is what the guest would open themselves with what they chose, for another game. */
    public synchronized String sit(Seat seat, String guest, String guestsTable, Starter starter) throws HallException {
        if (seat._gameId != null) {
            if (guest.equals(seat._guest) || guest.equals(seat.host))
                return seat._gameId;
            throw new HallException("Somebody else sat down first.");
        }
        if (guest.equals(seat.host))
            throw new HallException("This is your own table. Send the link to somebody else.");
        if (!isHostThere(seat))
            throw new HallException(seat.host + " is not at the table right now.");
        seat._gameId = starter.start(seat);
        seat._guest = guest;
        seat._guestsTable = guestsTable;
        seat._seen = _clock.getAsLong();
        return seat._gameId;
    }

    /**
     * Another game for the two who played this one: whoever asks first opens the seat, and the other one is led to it.
     * @return the seat, or null when this player was not in that game or it is too long ago
     */
    public synchronized Seat again(String gameId, String player) {
        prune();
        for (Seat seat : _seats.values()) {
            if (gameId == null || !gameId.equals(seat._gameId) || !(seat.host.equals(player) || player.equals(seat._guest)))
                continue;
            if (seat._next == null || _seats.get(seat._next.code) != seat._next || (!seat._next.host.equals(player) && !isHostThere(seat._next)))
                seat._next = seat.host.equals(player) ? open(player, seat.game, seat.table, false, seat._guest)
                        : open(player, seat.game, seat._guestsTable, false, seat.host);
            return seat._next;
        }
        return null;
    }

    /** A seat that was taken, to be kept with its game. */
    public synchronized Map<String, String> keep(Seat seat) {
        Map<String, String> kept = new LinkedHashMap<>();
        kept.put("code", seat.code);
        kept.put("host", seat.host);
        kept.put("game", seat.game);
        kept.put("table", seat.table);
        kept.put("open", String.valueOf(seat.open));
        kept.put("guest", seat._guest);
        kept.put("guestsTable", seat._guestsTable);
        return kept;
    }

    /** After a restart: the seat of a game that goes on. */
    public synchronized void putBack(String gameId, Map<String, String> kept) {
        Seat seat = new Seat(kept.get("code"), kept.get("host"), kept.get("game"), kept.get("table"), "true".equals(kept.get("open")), null, _clock.getAsLong());
        seat._gameId = gameId;
        seat._guest = kept.get("guest");
        seat._guestsTable = kept.get("guestsTable");
        _seats.putIfAbsent(seat.code, seat);
    }

    public synchronized void close(Seat seat) {
        _seats.remove(seat.code);
    }

    private void prune() {
        long now = _clock.getAsLong();
        _seats.values().removeIf(seat -> now - seat._seen > (seat._gameId == null ? KEEP_MS : KEEP_PLAYED_MS));
    }
}
