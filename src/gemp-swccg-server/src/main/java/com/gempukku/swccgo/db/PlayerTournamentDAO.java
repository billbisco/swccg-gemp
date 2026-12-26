package com.gempukku.swccgo.db;

import java.util.List;
import java.util.Map;

/** Player-made tournaments that wait for players or are being played: one JSON state for each, until it ends. */
public interface PlayerTournamentDAO {
    /** Whether tournaments can be stored: false until the table is there. */
    boolean isAvailable();

    /** Stores the tournament's state, in place of the one before. */
    void save(String tournamentId, String state);

    void delete(String tournamentId);

    /** The stored states by tournament id, the oldest change first; without those that are over. */
    Map<String, String> loadAll();

    /** What {@link com.gempukku.swccgo.tournament.MadeEventResult} has kept of a tournament that is over, or {@code null}. */
    default String result(String tournamentId) {
        return null;
    }

    /** The same for all that were over in this time. */
    default List<String> resultsBetween(long from, long to) {
        return List.of();
    }

    /** The days on which any was over, in days since 1970. */
    default List<Long> resultDays() {
        return List.of();
    }
}
