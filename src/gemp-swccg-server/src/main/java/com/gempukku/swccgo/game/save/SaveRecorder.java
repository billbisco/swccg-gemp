package com.gempukku.swccgo.game.save;

import com.esotericsoftware.kryo.KryoException;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Keeps one game's save up to date: logs every answer and takes a snapshot when asked at a quiet point.
 * Not thread-safe; call it from the thread that runs the game.
 */
public final class SaveRecorder {
    private static final Logger LOG = LogManager.getLogger(SaveRecorder.class);

    private final GameSaveHeader _header;
    private final GameSaveCodec _codec;
    private final DecisionLog _log;
    private byte[] _snapshot;
    private int _snapshotLogSize;
    private String _snapshotFingerprint;

    public SaveRecorder(GameSaveHeader header, GameSaveCodec codec) {
        this(header, codec, new DecisionLog());
    }

    /** Continues recording a resumed game. */
    public SaveRecorder(GameSaveHeader header, GameSaveCodec codec, DecisionLog log) {
        _header = header;
        _codec = codec;
        _log = log;
    }

    /** Records an answer that was just applied (see {@link DecisionApplier}). */
    public void answered(SaveRoot root, String player, String answer) {
        _log.add(player, answer, _log.isNextHashed() ? GameStateHash.of(root.game()) : null);
    }

    /**
     * Snapshots the game if it is at a quiet point.
     * @return true if a snapshot was taken
     */
    public boolean snapshotIfQuiet(SaveRoot root) {
        // A mini-game is short and always made again from its log
        if (_header.table != null || !QuietPoint.isQuiet(root.game(), root.feedback())) {
            return false;
        }
        try {
            _snapshot = _codec.write(root);
            _snapshotLogSize = _log.size();
            _snapshotFingerprint = _codec.getBuild().getClassFingerprint();
            _header.kryoClassList = _codec.getBuild().getClassListFingerprint();
            return true;
        } catch (KryoException e) {
            // The move log alone can still rebuild the game.
            LOG.warn("Snapshot of game " + _header.gameId + " failed; keeping the previous snapshot", e);
            return false;
        }
    }

    /** The save as of now. */
    public GameSave toSave(SaveRoot root, long now) {
        _log.markLast(GameStateHash.of(root.game()));
        _header.updatedAt = now;
        _header.turn = turnsPlayed(root.game());
        SeatsInPlay seats = root.game().getGameState().getSeatsInPlay();
        java.util.Map<String, String> passing = new java.util.TreeMap<>();
        String nothingSet = new com.gempukku.swccgo.game.asking.AskingSettings().toText();
        for (GameSaveHeader.Seat seat : _header.seats) {
            String text = seat.bot != null ? nothingSet : root.feedback().getAsking(seat.playerId).toText();
            if (!text.equals(nothingSet) || seats != null && seat.bot == null)
                passing.put(seat.playerId, text);
        }
        _header.passing = passing.isEmpty() ? null : passing;
        _header.clocks = new java.util.TreeMap<>(root.game().getPlayerClocks());
        if (seats != null) {
            // the move log can't rebuild these
            _header.extendedMinutes = root.game().getGameTimerExtendedInMinutes();
            _header.actionTimerOff = root.game().isActionTimerDisabled();
            _header.out = new java.util.ArrayList<>(seats.getPlan().getPlayers());
            _header.out.removeAll(seats.getPlayersIn());
        }
        return new GameSave(_header, _log, _snapshot, _snapshotLogSize, _snapshotFingerprint);
    }

    /** The turns of everyone at the table together. */
    static int turnsPlayed(DefaultSwccgGame game) {
        int turns = 0;
        for (String player : GameStateHash.players(game))
            turns += game.getGameState().getPlayersLatestTurnNumber(player);
        return turns;
    }

    public DecisionLog getLog() {
        return _log;
    }
}
