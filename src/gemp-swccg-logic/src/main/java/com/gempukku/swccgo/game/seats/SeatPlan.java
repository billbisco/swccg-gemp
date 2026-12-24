package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.common.Side;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Who sits where in a game: the seats in turn order, each with a player, a team and a deck side (docs/multiplayer.md,
 * swccg-guild/work#18 and #25). The hall fills it, the engine plays it and the game page draws it. It never changes
 * during a game; who is still playing is game state.
 */
public final class SeatPlan implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int MOST_SEATS = 8;

    /** How many seats a table has and how they are teamed. The id is the value of the "players" setup option. */
    public enum Mode {
        ONE_ON_ONE("1v1", 2, 2, "1 against 1"),
        TWO_ON_TWO("2v2", 4, 2, "2 against 2"),
        THREE_ON_THREE("3v3", 6, 2, "3 against 3"),
        FOUR_ON_FOUR("4v4", 8, 2, "4 against 4"),
        THREE_TEAMS_OF_TWO("2v2v2", 6, 3, "2 against 2 against 2"),
        FREE_FOR_ALL_3("ffa3", 3, 3, "3 players, every player alone"),
        FREE_FOR_ALL_4("ffa4", 4, 4, "4 players, every player alone"),
        FREE_FOR_ALL_5("ffa5", 5, 5, "5 players, every player alone"),
        FREE_FOR_ALL_6("ffa6", 6, 6, "6 players, every player alone"),
        FREE_FOR_ALL_7("ffa7", 7, 7, "7 players, every player alone"),
        FREE_FOR_ALL_8("ffa8", 8, 8, "8 players, every player alone");

        private final String _id;
        private final int _seats;
        private final int _teams;
        private final String _label;

        Mode(String id, int seats, int teams, String label) {
            _id = id;
            _seats = seats;
            _teams = teams;
            _label = label;
        }

        public String getId() { return _id; }
        public int getSeats() { return _seats; }
        public int getTeams() { return _teams; }
        public String getLabel() { return _label; }
        public boolean isTeams() { return _teams < _seats; }

        /** The team of a seat. Teams alternate, so teammates never take turns one after the other. */
        public int teamOf(int seat) { return seat % _teams; }

        /** The mode with this id, or null. */
        public static Mode of(String id) {
            for (Mode mode : values())
                if (mode._id.equalsIgnoreCase(id))
                    return mode;
            return null;
        }
    }

    /** One seat. */
    public static final class Seat implements Serializable {
        private static final long serialVersionUID = 1L;
        private final int _index;
        private final String _playerId;
        private final int _team;
        private final Side _deckSide;

        private Seat(int index, String playerId, int team, Side deckSide) {
            _index = index;
            _playerId = playerId;
            _team = team;
            _deckSide = deckSide;
        }

        public int getIndex() { return _index; }
        public String getPlayerId() { return _playerId; }
        public int getTeam() { return _team; }
        public Side getDeckSide() { return _deckSide; }
    }

    private final Mode _mode;
    private final List<Seat> _seats;

    private SeatPlan(Mode mode, List<Seat> seats) {
        _mode = mode;
        _seats = Collections.unmodifiableList(new ArrayList<>(seats));
    }

    /**
     * A plan with these players in turn order.
     * @param playerIds one per seat, all different
     * @param deckSides the side of each player's deck, in the same order
     */
    public static SeatPlan of(Mode mode, List<String> playerIds, List<Side> deckSides) {
        if (playerIds.size() != mode.getSeats() || deckSides.size() != mode.getSeats())
            throw new IllegalArgumentException(mode.getId() + " needs " + mode.getSeats() + " players, got " + playerIds.size());
        Set<String> different = new HashSet<>(playerIds);
        if (different.size() != playerIds.size() || different.contains(null))
            throw new IllegalArgumentException("Every seat needs its own player: " + playerIds);
        List<Seat> seats = new ArrayList<>();
        for (int i = 0; i < playerIds.size(); i++)
            seats.add(new Seat(i, playerIds.get(i), mode.teamOf(i), deckSides.get(i)));
        return new SeatPlan(mode, seats);
    }

    public Mode getMode() { return _mode; }

    /** The seats in turn order. */
    public List<Seat> getSeats() { return _seats; }

    public List<String> getPlayers() {
        List<String> players = new ArrayList<>();
        for (Seat seat : _seats)
            players.add(seat.getPlayerId());
        return players;
    }

    public Seat getSeat(String playerId) {
        for (Seat seat : _seats)
            if (seat.getPlayerId().equals(playerId))
                return seat;
        throw new IllegalArgumentException(playerId + " has no seat");
    }

    /** Everyone on another team, starting with the next player in turn order after this one. */
    public List<String> getOpponents(String playerId) {
        Seat own = getSeat(playerId);
        List<String> opponents = new ArrayList<>();
        for (int step = 1; step < _seats.size(); step++) {
            Seat other = _seats.get((own.getIndex() + step) % _seats.size());
            if (other.getTeam() != own.getTeam())
                opponents.add(other.getPlayerId());
        }
        return opponents;
    }

    /** Everyone else on this player's team. */
    public List<String> getTeammates(String playerId) {
        Seat own = getSeat(playerId);
        List<String> teammates = new ArrayList<>();
        for (Seat other : _seats)
            if (other.getTeam() == own.getTeam() && other.getIndex() != own.getIndex())
                teammates.add(other.getPlayerId());
        return teammates;
    }
}
