package com.gempukku.swccgo.game.capture;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * The captured games of this server, one JSON file each, in a folder that outlives a deploy. Only admins and developers read
 * them. Nothing here ever throws at the game that calls it.
 */
public final class GameCaptures {
    private static final Logger LOG = LogManager.getLogger(GameCaptures.class);
    private static final String ID = "[a-z]+-[0-9A-Za-z-]{1,80}";
    /** Of one fault a few games tell as much as a hundred. */
    static final int MOST_PER_GROUP = 5;
    static final int MOST = 300;
    static final long KEEP_MILLIS = 90L * 24 * 60 * 60 * 1000;

    private final Path _folder;
    private final LongSupplier _clock;
    private long _lastTime;

    /** One fault, with how often it was captured. */
    public record Group(String cause, String kind, int count, long first, long last, String message, List<String> ids) {
    }

    public GameCaptures(Path folder) {
        this(folder, System::currentTimeMillis);
    }

    public GameCaptures(Path folder, LongSupplier clock) {
        _folder = folder;
        _clock = clock;
    }

    /**
     * Keeps the game as it is now.
     * @param tape null for a game that has none (sabacc, look checks): then nothing is kept
     * @return the capture's id, or null
     */
    public String keep(GameTape tape, String kind, Throwable failure) {
        return keep(tape, null, kind, failure);
    }

    /** @param id the id to keep it under (kind-something), or null for a new one */
    public String keep(GameTape tape, String id, String kind, Throwable failure) {
        return keep(tape, id, kind, failure, null);
    }

    /** @param moment the place in the log that a report is about (BugReports.moment), or null */
    public synchronized String keep(GameTape tape, String id, String kind, Throwable failure, String moment) {
        if (tape == null)
            return null;
        try {
            long time = _clock.getAsLong();
            _lastTime = Math.max(time, _lastTime + 1);
            GameCapture capture = tape.capture(id != null ? id : kind + "-" + _lastTime, kind, time, failure, moment);
            return store(capture) ? capture.id() : null;
        } catch (IOException | RuntimeException exp) {
            LOG.error("A game was not captured", exp);
            return null;
        }
    }

    private boolean store(GameCapture capture) throws IOException {
        List<GameCapture> kept = all();
        if (capture.error() != null) {
            int same = 0;
            for (GameCapture other : kept)
                if (other.error() != null && other.group().equals(capture.group()) && other.kind().equals(capture.kind()))
                    same++;
            if (same >= MOST_PER_GROUP) {
                LOG.info("Not captured again, there are " + same + " of it: " + capture.group());
                return false;
            }
        }
        Files.createDirectories(_folder);
        for (int i = 0; i < kept.size(); i++)
            if (kept.size() - i >= MOST || kept.get(i).time() < capture.time() - KEEP_MILLIS)
                Files.deleteIfExists(file(kept.get(i).id()));
        Path half = _folder.resolve(capture.id() + ".tmp");
        Files.writeString(half, capture.toJson(), StandardCharsets.UTF_8);
        Files.move(half, file(capture.id()), StandardCopyOption.REPLACE_EXISTING);
        LOG.info("Game " + capture.gameId() + " captured as " + capture.id());
        return true;
    }

    private Path file(String id) {
        return _folder.resolve(id + ".json");
    }

    public boolean has(String id) {
        return id != null && id.matches(ID) && Files.isRegularFile(file(id));
    }

    /** The capture's file as text, or null when there is none. */
    public String read(String id) throws IOException {
        if (!has(id))
            return null;
        return Files.readString(file(id), StandardCharsets.UTF_8);
    }

    /** For the capture of a report that is deleted. */
    public synchronized void delete(String id) {
        try {
            if (has(id))
                Files.delete(file(id));
        } catch (IOException exp) {
            LOG.warn("Capture " + id + " was not deleted", exp);
        }
    }

    /** Oldest first. */
    public synchronized List<GameCapture> all() throws IOException {
        List<GameCapture> captures = new ArrayList<>();
        if (!Files.isDirectory(_folder))
            return captures;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(_folder, "*.json")) {
            for (Path file : files) {
                try {
                    captures.add(GameCapture.fromJson(Files.readString(file, StandardCharsets.UTF_8)));
                } catch (RuntimeException exp) {
                    LOG.warn("Unreadable capture " + file.getFileName());
                }
            }
        }
        captures.sort(Comparator.comparingLong(GameCapture::time).thenComparing(GameCapture::id));
        return captures;
    }

    /** The captured errors by cause, the latest first. Players' reports are not among them. */
    public List<Group> groups() throws IOException {
        Map<String, Group> groups = new LinkedHashMap<>();
        for (GameCapture capture : all()) {
            if (capture.error() == null)
                continue;
            String key = capture.kind() + " " + capture.group();
            Group before = groups.get(key);
            List<String> ids = new ArrayList<>(before == null ? List.of() : before.ids());
            ids.add(capture.id());
            groups.put(key, new Group(capture.group(), capture.kind(), ids.size(), before == null ? capture.time() : before.first(), capture.time(),
                    capture.error().message(), ids));
        }
        List<Group> latestFirst = new ArrayList<>(groups.values());
        latestFirst.sort(Comparator.comparingLong(Group::last).reversed());
        return latestFirst;
    }
}
