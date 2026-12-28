package com.gempukku.swccgo.game.save;

import com.gempukku.swccgo.game.SwccgGame;

/**
 * The deterministic record of a game ({@link GameSaveHeader} plus {@link DecisionLog}), kept on the server
 * for as long as the files stay. It is never sent to a player: it holds decks and the seed.
 */
public interface DecisionRecords {
    /** Starts a record. A record already open for this game is replaced. */
    void begin(GameSaveHeader header);

    /** A game loaded from a save: the record continues from that log, which is copied. */
    void continueFrom(GameSaveHeader header, DecisionLog log);

    /** An answer that was just applied. A failure here must not stop the game. */
    void answered(String gameId, SwccgGame game, String player, String answer);

    /**
     * The game is over or was called off. The file stays. A later failed resume does not call this and does not
     * delete the file.
     */
    void finish(String gameId, SwccgGame game);

    /** The log as last written, or null when this game has none. */
    DecisionLog read(String gameId);
}
