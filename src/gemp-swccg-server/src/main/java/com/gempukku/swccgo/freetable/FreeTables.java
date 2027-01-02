package com.gempukku.swccgo.freetable;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * The free tables of this server (#2017). Each has a file ({@code ~freetable/<code>.json.gz} in the replays folder) that is
 * written anew right after every step, beside the game, so that the table is there again after a restart. A table that nobody
 * has looked at for a while is only in its file, until somebody comes back; after {@link #KEPT_MS} the file goes too.
 */
public final class FreeTables {
    private static final Logger LOG = LogManager.getLogger(FreeTables.class);
    /** In the replays folder. */
    public static final String FOLDER = "~freetable";
    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    static final long KEPT_MS = TimeUnit.DAYS.toMillis(30), REST_MS = TimeUnit.MINUTES.toMillis(30);
    /** How many tables one person may have a seat at, and all together in the memory. */
    static final int EACH = 10, MOST = 300;

    /** What is known of a table without reading it. */
    private record Known(String host, List<String> people, long last) {
    }

    /** The tables that this server plays on, by their folder: a name that changes has to change there too, not only in the file. */
    private static final Map<File, FreeTables> PLAYED = new ConcurrentHashMap<>();

    private final Map<String, FreeTable> _tables = new LinkedHashMap<>();
    private final Map<String, Known> _known = new LinkedHashMap<>();
    private final SecureRandom _random = new SecureRandom();
    private final CardKinds _kinds;
    private final LongSupplier _clock;
    private final File _folder;
    private final Consumer<String> _opened, _closed;
    private final Set<FreeTable> _toWrite = new LinkedHashSet<>();
    private final ExecutorService _writer = Executors.newSingleThreadExecutor(work -> {
        Thread thread = new Thread(work, "free-tables");
        thread.setDaemon(true);
        return thread;
    });

    /**
     * @param folder null keeps the tables only in the memory
     * @param opened told the code of a table that is in the memory now, and closed of one that is not any more
     */
    public FreeTables(CardKinds kinds, LongSupplier clock, File folder, Consumer<String> opened, Consumer<String> closed) {
        _kinds = kinds;
        _clock = clock;
        _folder = folder;
        _opened = opened;
        _closed = closed;
        File[] files = folder == null ? null : folder.listFiles((dir, name) -> name.endsWith(".json.gz"));
        for (File file : files == null ? new File[0] : files) {
            FreeTable table = read(file);
            if (table != null)
                _known.put(table.code(), known(table));
        }
        if (folder != null)
            PLAYED.put(folder.getAbsoluteFile(), this);
    }

    private static Known known(FreeTable table) {
        return new Known(table.host(), table.people(), table.lastPerson());
    }

    /** A new table with this person at it, or null when they have too many already. */
    public synchronized FreeTable open(String host, boolean open) {
        prune();
        if (of(host).size() >= EACH || _tables.size() >= MOST)
            return null;
        String code;
        do {
            StringBuilder letters = new StringBuilder();
            for (int i = 0; i < 6; i++)
                letters.append(LETTERS.charAt(_random.nextInt(LETTERS.length())));
            code = letters.toString();
        } while (_tables.containsKey(code) || _known.containsKey(code));
        FreeTable table = new FreeTable(code, host, open, _kinds, _random, _clock.getAsLong());
        take(table);
        write(table);
        return table;
    }

    private void take(FreeTable table) {
        _tables.put(table.code(), table);
        _known.put(table.code(), known(table));
        table.keepIn(this::write);
        _opened.accept(table.code());
    }

    /** The table of this code, read from its file when it must be; or null. */
    public synchronized FreeTable find(String code) {
        prune();
        if (code == null || !code.matches("[A-Za-z0-9]{6}"))
            return null;
        code = code.toUpperCase(Locale.ROOT);
        FreeTable table = _tables.get(code);
        if (table == null && _known.containsKey(code)) {
            table = read(file(code));
            if (table != null)
                take(table);
        }
        return table;
    }

    /** The tables where this person has a seat: code and who else has one. */
    public synchronized Map<String, List<String>> of(String name) {
        Map<String, List<String>> mine = new LinkedHashMap<>();
        _known.forEach((code, known) -> {
            List<String> people = _tables.containsKey(code) ? _tables.get(code).people() : known.people;
            if (people.contains(name))
                mine.put(code, people);
        });
        return mine;
    }

    /** The open tables with room and somebody at them. */
    public synchronized List<FreeTable> waiting() {
        prune();
        List<FreeTable> waiting = new ArrayList<>();
        for (FreeTable table : _tables.values())
            if (table.isOpen() && table.anybodyHere() && table.hasRoom())
                waiting.add(table);
        return waiting;
    }

    /** Takes away a table that nobody has a seat at any more. */
    public synchronized void leftEmpty(FreeTable table) {
        if (!table.isEmpty())
            return;
        table.keepIn(any -> {
        });
        _tables.remove(table.code());
        _known.remove(table.code());
        delete(table.code());
        _closed.accept(table.code());
    }

    private void prune() {
        long now = _clock.getAsLong();
        for (FreeTable table : new ArrayList<>(_tables.values()))
            if (now - table.lastPerson() > REST_MS) {
                _known.put(table.code(), known(table));
                _tables.remove(table.code());
                _closed.accept(table.code());
                if (_folder == null)
                    _known.remove(table.code());
            }
        _known.entrySet().removeIf(each -> {
            if (_tables.containsKey(each.getKey()) || now - each.getValue().last < KEPT_MS)
                return false;
            delete(each.getKey());
            return true;
        });
    }

    /** A player is called something else now, or has closed their account ({@code KeptGameNames}). */
    public static void rename(File folder, String oldName, String newName) {
        FreeTables played = PLAYED.get(folder.getAbsoluteFile());
        if (played == null && !folder.isDirectory())
            return;
        FreeTables tables = played != null ? played : new FreeTables(id -> new CardKinds.Kind("", false, false, false, false, false, ""), System::currentTimeMillis, folder, code -> {
        }, code -> {
        });
        tables.rename(oldName, newName);
        tables.flush();
        if (played == null) {
            PLAYED.remove(folder.getAbsoluteFile(), tables);
            tables._writer.shutdown();
        }
    }

    private synchronized void rename(String oldName, String newName) {
        for (String code : of(oldName).keySet()) {
            FreeTable table = find(code);
            if (table != null)
                table.rename(oldName, newName);
        }
    }

    // ---- files

    private File file(String code) {
        return new File(_folder, code + ".json.gz");
    }

    /** Soon, and once for all that happens until then. */
    private void write(FreeTable table) {
        synchronized (_toWrite) {
            if (!_toWrite.add(table))
                return;
        }
        _writer.execute(() -> {
            synchronized (_toWrite) {
                _toWrite.remove(table);
            }
            Known known = known(table);
            JSONObject state = table.save();
            synchronized (this) {
                if (_tables.get(table.code()) != table)
                    return; // it was closed meanwhile
                _known.put(table.code(), known);
            }
            if (_folder == null)
                return;
            try {
                _folder.mkdirs();
                File file = file(table.code()), fresh = new File(_folder, table.code() + ".tmp");
                try (OutputStream out = new GZIPOutputStream(new FileOutputStream(fresh))) {
                    out.write(JSON.toJSONBytes(state, SerializerFeature.DisableCircularReferenceDetect));
                }
                Files.move(fresh.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException | RuntimeException e) {
                LOG.error("The free table " + table.code() + " is not kept", e);
            }
        });
    }

    private void delete(String code) {
        if (_folder != null)
            _writer.execute(() -> file(code).delete());
    }

    /** Waits until everything is written. */
    public void flush() {
        try {
            _writer.submit(() -> {
            }).get(20, TimeUnit.SECONDS);
        } catch (Exception e) {
            LOG.warn("Free tables are still being written", e);
        }
    }

    private FreeTable read(File file) {
        try (InputStream in = new GZIPInputStream(new FileInputStream(file))) {
            return FreeTable.load(JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8)), _kinds, _random);
        } catch (IOException | RuntimeException e) {
            LOG.error("The free table " + file.getName() + " can't be read", e); // it stays there, to be looked at
            return null;
        }
    }

    /** The tables in the memory, for a server that stops. */
    public synchronized Collection<FreeTable> all() {
        return new ArrayList<>(_tables.values());
    }
}
