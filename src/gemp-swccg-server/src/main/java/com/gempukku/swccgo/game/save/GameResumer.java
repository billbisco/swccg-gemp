package com.gempukku.swccgo.game.save;

import com.esotericsoftware.kryo.KryoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Objects;

/**
 * Loads a {@link GameSave}.
 * <ul>
 * <li>Same build (fingerprint matches): read the snapshot and replay the answers logged after it.</li>
 * <li>Different build, no snapshot, or an unreadable snapshot: rebuild from the header and replay the whole log.</li>
 * </ul>
 * Either way every logged hash is checked; a mismatch means the game can't continue on this build.
 */
public final class GameResumer {
    private static final Logger LOG = LogManager.getLogger(GameResumer.class);

    /** Builds a fresh, started game from a header: same format, decks, seed, players and bots. */
    public interface GameFactory {
        SaveRoot newGame(GameSaveHeader header);

        /** Reapply header setup omitted by snapshot service-reference serializers, before replaying any answers. */
        default void restoreSetup(SaveRoot root, GameSaveHeader header) {
        }
    }

    /** How the game was loaded. */
    public enum Method { SNAPSHOT, MOVE_LOG }

    /**
     * A loaded game.
     * @param root the game
     * @param method how it was loaded
     */
    public record Resumed(SaveRoot root, Method method) {
    }

    private final GameSaveCodec _codec;
    private final GameFactory _factory;

    public GameResumer(GameSaveCodec codec, GameFactory factory) {
        _codec = codec;
        _factory = factory;
    }

    public Resumed resume(GameSave save) throws GameSaveIncompatibleException {
        List<DecisionLog.Entry> entries = save.getLog().getEntries();
        if (save.getSnapshot() != null && !Objects.equals(save.getHeader().kryoClassList, _codec.getBuild().getClassListFingerprint())) {
            LOG.info("Snapshot of game " + save.getHeader().gameId + " was written with another class list, replaying the move log");
        } else if (save.getSnapshot() != null && Objects.equals(save.getSnapshotFingerprint(), _codec.getBuild().getClassFingerprint())) {
            SaveRoot root = null;
            try {
                root = _codec.read(save.getSnapshot());
            } catch (KryoException | ClassCastException e) {
                LOG.warn("Snapshot of game " + save.getHeader().gameId + " is unreadable, replaying the move log", e);
            }
            if (root != null) {
                _factory.restoreSetup(root, save.getHeader());
                try {
                    replay(root, entries, save.getSnapshotLogSize());
                    return new Resumed(root, Method.SNAPSHOT);
                } catch (GameSaveIncompatibleException | RuntimeException e) {
                    // for example a revert to a point from before the snapshot, which only the whole log can repeat
                    LOG.warn("Game " + save.getHeader().gameId + " could not go on from its snapshot, replaying the whole move log: " + e);
                }
            }
        }
        SaveRoot root = _factory.newGame(save.getHeader());
        try {
            replay(root, entries, 0);
        } catch (RuntimeException | StackOverflowError e) {
            // On another course an answer can meet a question it makes no sense for: the same as any other game that can't go on
            throw new GameSaveIncompatibleException(entries.size(), e);
        }
        return new Resumed(root, Method.MOVE_LOG);
    }

    /** Gives the answers from this one on, and checks the logged hashes. */
    public static void replay(SaveRoot root, List<DecisionLog.Entry> entries, int from) throws GameSaveIncompatibleException {
        for (int i = from; i < entries.size(); i++) {
            DecisionLog.Entry e = entries.get(i);
            if (root.game().isFinished())
                throw new GameSaveIncompatibleException(i, "the game is over before " + e.player() + "'s answer");
            if (DecisionLog.Mark.in(e.player()) == null && !root.feedback().getUsersPendingDecision().contains(e.player())) {
                throw new GameSaveIncompatibleException(i, e.player() + " has no decision pending");
            }
            DecisionApplier.replay(root.game(), root.feedback(), e);
            if (e.hash() != null) {
                String now = GameStateHash.of(root.game());
                if (!now.equals(e.hash())) {
                    throw new GameSaveIncompatibleException(i, "position hash " + now + ", logged " + e.hash());
                }
            }
        }
    }
}
