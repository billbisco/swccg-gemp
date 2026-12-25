package com.gempukku.swccgo.db;

import java.util.Map;

/** Player-made tournaments that wait for players or are being played: one JSON state for each, until it ends. */
public interface PlayerTournamentDAO {
    /** Whether tournaments can be stored: false until the table is there. */
    boolean isAvailable();

    /** Stores the tournament's state, in place of the one before. */
    void save(String tournamentId, String state);

    void delete(String tournamentId);

    /** The stored states by tournament id, the oldest change first. */
    Map<String, String> loadAll();
}
