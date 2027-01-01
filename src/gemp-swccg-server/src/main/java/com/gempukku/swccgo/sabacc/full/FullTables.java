package com.gempukku.swccgo.sabacc.full;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/** The full sabacc tables of this server (#91). They live in memory: a restart ends them, and nothing but points is lost. */
public final class FullTables {
    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final Map<String, FullTable> _tables = new LinkedHashMap<>();
    private final SecureRandom _random = new SecureRandom();
    private final LongSupplier _clock;
    private final Consumer<FullTable> _closed;

    /** @param closed told when a table is taken away */
    public FullTables(LongSupplier clock, Consumer<FullTable> closed) {
        _clock = clock;
        _closed = closed;
    }

    /** A new table of this house with its host sitting at it, or null for a house without one. */
    public synchronized FullTable open(String host, String house, boolean open, int gamblers) {
        prune();
        SabaccValues values = SabaccValues.of(house);
        if (values == null)
            return null;
        String code;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++)
                sb.append(LETTERS.charAt(_random.nextInt(LETTERS.length())));
            code = sb.toString();
        } while (_tables.containsKey(code));
        FullTable table = new FullTable(code, values, host, open, Math.max(0, Math.min(FullTable.SEATS - 1, gamblers)), new Random(_random.nextLong()), _clock.getAsLong());
        _tables.put(code, table);
        return table;
    }

    public synchronized FullTable find(String code) {
        prune();
        return code == null ? null : _tables.get(code.toUpperCase(Locale.ROOT));
    }

    /** The open tables with room and somebody at them. */
    public synchronized List<FullTable> waiting() {
        prune();
        List<FullTable> waiting = new ArrayList<>();
        for (FullTable table : _tables.values())
            if (table.isOpen() && table.people() > 0 && table.hasRoom())
                waiting.add(table);
        return waiting;
    }

    private void prune() {
        long now = _clock.getAsLong();
        _tables.values().removeIf(table -> {
            table.tick(now);
            if (!table.isDeserted(now))
                return false;
            _closed.accept(table);
            return true;
        });
    }
}
