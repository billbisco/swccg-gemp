package com.gempukku.swccgo.game.save;

import com.gempukku.swccgo.game.SwccgGame;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Decision records as files under {@code records/} in the replay folder: one header and one gzipped log per game.
 * Nothing here deletes them. A resume that no longer matches leaves the files alone.
 */
public final class KeptDecisions implements DecisionRecords {
    private static final Logger LOG = LogManager.getLogger(KeptDecisions.class);

    private final Supplier<File> _replayRoot;
    private final ConcurrentHashMap<String, Open> _open = new ConcurrentHashMap<>();

    public KeptDecisions(Supplier<File> replayRoot) {
        _replayRoot = replayRoot;
    }

    @Override
    public void begin(GameSaveHeader header) {
        if (header == null || header.gameId == null)
            return;
        Open open = new Open(header, new DecisionLog());
        _open.put(header.gameId, open);
        write(open);
    }

    @Override
    public void continueFrom(GameSaveHeader header, DecisionLog log) {
        if (header == null || header.gameId == null || log == null)
            return;
        Open open = new Open(header, DecisionLog.fromBytes(log.toBytes()));
        _open.put(header.gameId, open);
        write(open);
    }

    @Override
    public void answered(String gameId, SwccgGame game, String player, String answer) {
        Open open = _open.get(gameId);
        if (open == null)
            return;
        synchronized (open) {
            String hash = null;
            if (open.log.isNextHashed() && game != null && game.getGameState() != null)
                hash = GameStateHash.of(game);
            open.log.add(player, answer, hash);
            write(open);
        }
    }

    @Override
    public void finish(String gameId, SwccgGame game) {
        Open open = _open.remove(gameId);
        if (open == null)
            return;
        synchronized (open) {
            if (game != null && game.getGameState() != null && open.log.size() > 0)
                open.log.markLast(GameStateHash.of(game));
            write(open);
        }
    }

    @Override
    public DecisionLog read(String gameId) {
        Open open = _open.get(gameId);
        if (open != null)
            synchronized (open) {
                return DecisionLog.fromBytes(open.log.toBytes());
            }
        File file = logFile(gameId);
        if (file == null || !file.isFile())
            return null;
        try {
            return DecisionLog.fromBytes(Files.readAllBytes(file.toPath()));
        } catch (IOException | IllegalArgumentException e) {
            LOG.warn("The decision record of game " + gameId + " can't be read", e);
            return null;
        }
    }

    /** Bytes of the gzipped log on disk, or 0 when there is none. */
    public long logBytes(String gameId) {
        File file = logFile(gameId);
        return file != null && file.isFile() ? file.length() : 0;
    }

    private void write(Open open) {
        try {
            File dir = new File(_replayRoot.get(), "records");
            dir.mkdirs();
            String name = fileName(open.header.gameId);
            replace(new File(dir, name + ".header.json"), open.header.toJson().getBytes(StandardCharsets.UTF_8));
            replace(new File(dir, name + ".log.gz"), open.log.toBytes());
        } catch (IOException | RuntimeException e) {
            LOG.error("The decision record of game " + open.header.gameId + " was not written", e);
        }
    }

    private static void replace(File dest, byte[] bytes) throws IOException {
        File tmp = new File(dest.getParentFile(), dest.getName() + ".tmp");
        Files.write(tmp.toPath(), bytes);
        try {
            Files.move(tmp.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomic) {
            Files.move(tmp.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private File logFile(String gameId) {
        if (gameId == null)
            return null;
        return new File(new File(_replayRoot.get(), "records"), fileName(gameId) + ".log.gz");
    }

    static String fileName(String gameId) {
        return gameId.replaceAll("[^A-Za-z0-9._~-]", "_");
    }

    private static final class Open {
        final GameSaveHeader header;
        final DecisionLog log;

        Open(GameSaveHeader header, DecisionLog log) {
            this.header = header;
            this.log = log;
        }
    }
}
