package com.gempukku.swccgo.game.save;

import com.gempukku.swccgo.game.SwccgGame;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Decision records as files under {@code records/} in the replay folder: one header and one gzipped log per game.
 * Nothing here deletes them. A resume that no longer matches leaves the files alone.
 */
public final class KeptDecisions implements DecisionRecords {
    private static final Logger LOG = LogManager.getLogger(KeptDecisions.class);

    /** A long game has over 15,000 answers, and the whole log would take longer to write with each. */
    private static final int WHOLE_EVERY = 50;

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
        answered(gameId, player, answer, hashOf(game));
    }

    /** A step of a game that is not one of the card engine. @param hash says where the game is now, if it is asked */
    public void answered(String gameId, String player, String answer, Supplier<String> hash) {
        Open open = _open.get(gameId);
        if (open == null)
            return;
        synchronized (open) {
            open.log.add(player, answer, open.log.isNextHashed() ? hash.get() : null);
            if (open.log.size() % WHOLE_EVERY == 0)
                write(open);
            else
                add(open);
        }
    }

    @Override
    public void finish(String gameId, SwccgGame game) {
        finish(gameId, hashOf(game));
    }

    public void finish(String gameId, Supplier<String> hash) {
        Open open = _open.remove(gameId);
        if (open == null)
            return;
        synchronized (open) {
            String last = open.log.size() > 0 ? hash.get() : null;
            if (last != null)
                open.log.markLast(last);
            write(open);
        }
    }

    private static Supplier<String> hashOf(SwccgGame game) {
        return () -> game == null || game.getGameState() == null ? null : GameStateHash.of(game);
    }

    /** The header as last written, or null when this game has none. */
    public GameSaveHeader readHeader(String gameId) {
        File file = new File(new File(_replayRoot.get(), "records"), fileName(gameId) + ".header.json");
        try {
            return file.isFile() ? GameSaveHeader.fromJson(Files.readString(file.toPath(), StandardCharsets.UTF_8)) : null;
        } catch (IOException | RuntimeException e) {
            LOG.warn("The header of game " + gameId + " can't be read", e);
            return null;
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
            writeHeader(open, dir, name);
            replace(new File(dir, name + ".log.gz"), open.log.toBytes());
        } catch (IOException | RuntimeException e) {
            LOG.error("The decision record of game " + open.header.gameId + " was not written", e);
        }
    }

    /** Puts the last answer behind the log on disk. */
    private void add(Open open) {
        String name = fileName(open.header.gameId);
        File dir = new File(_replayRoot.get(), "records"), log = new File(dir, name + ".log.gz");
        if (!log.isFile()) {
            write(open);
            return;
        }
        try {
            writeHeader(open, dir, name);
            Files.write(log.toPath(), open.log.toBytes(open.log.size() - 1), StandardOpenOption.APPEND);
        } catch (IOException | RuntimeException e) {
            LOG.error("The decision record of game " + open.header.gameId + " was not written", e);
        }
    }

    /** The header of a sabacc table grows with the game; any other is written once. */
    private static void writeHeader(Open open, File dir, String name) throws IOException {
        String header = open.header.toJson();
        if (header.equals(open.written))
            return;
        replace(new File(dir, name + ".header.json"), header.getBytes(StandardCharsets.UTF_8));
        open.written = header;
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
        String written;

        Open(GameSaveHeader header, DecisionLog log) {
            this.header = header;
            this.log = log;
        }
    }
}
