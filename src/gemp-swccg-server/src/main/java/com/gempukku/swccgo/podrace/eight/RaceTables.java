package com.gempukku.swccgo.podrace.eight;

import com.gempukku.swccgo.crowd.TableCodes;
import com.gempukku.swccgo.game.save.GameSaveHeader;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/** The Podraces for up to eight of this server (#2021). With records they are there again after a restart. */
public final class RaceTables {
    private final Map<String, RaceTable> _tables = new LinkedHashMap<>();
    private final SecureRandom _random = new SecureRandom();
    private final LongSupplier _clock;
    private final Consumer<RaceTable> _closed;
    private final RaceRecords _records;

    /**
     * @param closed  told when a race is over and done with: nobody is left, or the next one has begun in its place
     * @param records where the races are kept; those that were there before a restart go on. Null keeps none.
     */
    public RaceTables(LongSupplier clock, Consumer<RaceTable> closed, RaceRecords records) {
        _clock = clock;
        _closed = closed;
        _records = records;
        if (records != null)
            for (RaceTable table : records.tablesToGoOn(clock.getAsLong()))
                _tables.put(table.code(), table);
    }

    /** The races there are, as after a restart. */
    public synchronized List<RaceTable> all() {
        return new ArrayList<>(_tables.values());
    }

    /** Whether this race still is the one at its link. */
    public synchronized boolean isOn(RaceTable table) {
        return _tables.get(table.code()) == table;
    }

    public synchronized RaceTable open(String host, String racer, boolean longRace, boolean open, int house) {
        prune();
        return open(TableCodes.next(_random, _tables::containsKey), host, racer, longRace, open, house, _clock.getAsLong());
    }

    private RaceTable open(String code, String host, String racer, boolean longRace, boolean open, int house, long now) {
        GameSaveHeader header = RaceRecords.header(code, host, racer, longRace, open, house, _random.nextLong(), now);
        RaceTable table = RaceRecords.table(header);
        if (_records != null)
            _records.begin(table, header);
        _tables.put(code, table);
        return table;
    }

    /** The next race at the same link, started at once: everybody who is still here, and who came to watch. Null when this person can't start it. */
    public synchronized RaceTable again(RaceTable over, String name) {
        long now = _clock.getAsLong();
        if (!isOn(over) || !over.mayGoAgain(name, now))
            return null;
        Map<String, String> racers = over.nextRacers();
        String host = over.host();
        // never the same moment: the id of a race is its code and when it began
        long begins = Math.max(now, over.race() + 1);
        RaceTable next = open(over.code(), host, racers.get(host), over.isNextLong(), over.isOpen(), Math.max(0, Math.max(over.size(), 2) - 1), begins);
        racers.forEach((person, racer) -> {
            if (!person.equals(host)) {
                next.sit(person, begins);
                next.racer(person, racer, begins);
            }
            next.paint(person, over.paintOf(person), begins);
        });
        next.start(host, begins);
        _closed.accept(over);
        return next;
    }

    public synchronized RaceTable find(String code) {
        prune();
        return code == null ? null : _tables.get(code.toUpperCase(Locale.ROOT));
    }

    /** The open ones with a free seat and somebody at them. */
    public synchronized List<RaceTable> waiting() {
        prune();
        List<RaceTable> waiting = new ArrayList<>();
        for (RaceTable table : _tables.values())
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
