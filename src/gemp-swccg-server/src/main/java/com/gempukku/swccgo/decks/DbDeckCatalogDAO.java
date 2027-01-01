package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.db.DbAccess;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** DeckCatalogDAO on the tables deck_catalog, deck_catalog_title and deck_catalog_card. It never makes the tables. */
public class DbDeckCatalogDAO implements DeckCatalogDAO {
    private static final Logger LOG = LogManager.getLogger(DbDeckCatalogDAO.class);
    static final int AT_ONCE = 200, READ_AT_ONCE = 1000;
    /** No question to the tables takes longer. */
    private static final int SECONDS = 15;
    private static final String FIELDS = "source, source_key, alias, name, page, player, event_id, event, stage, format, format_name, played_at, `date`, year, side, finish, wins, start, archetype, size, complete";
    private static final int FIELD_COUNT = 24;

    private final DbAccess _dbAccess;
    private volatile boolean _available;

    public DbDeckCatalogDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    private static boolean hasTables(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN ('deck_catalog', 'deck_catalog_title', 'deck_catalog_card')");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 3;
        }
    }

    private static boolean hasEventTypes(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'deck_catalog' AND COLUMN_NAME = 'event_type'");
             ResultSet rs = statement.executeQuery()) {
            return rs.next();
        }
    }

    /** Asked each time: the script can be run while the server is. */
    @Override
    public boolean hasEventTypes() {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            return hasEventTypes(connection);
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read the deck catalogue", exp);
        }
    }

    /** A player has another name now, or a closed account: the copies of the event decks follow at once. A name on the wiki is no account. */
    public static void renamed(Connection connection, String before, String now) throws SQLException {
        if (!hasTables(connection))
            return;
        try (PreparedStatement statement = connection.prepareStatement("UPDATE deck_catalog SET player = ? WHERE player = ? AND source IN ('tournament', 'league')")) {
            statement.setString(1, now);
            statement.setString(2, before);
            statement.executeUpdate();
        }
    }

    @Override
    public boolean isAvailable() {
        if (!_available)
            try (Connection connection = _dbAccess.getDataSource().getConnection()) {
                _available = hasTables(connection);
            } catch (SQLException exp) {
                LOG.warn("Unable to look for the tables of the deck catalogue", exp);
            }
        return _available;
    }

    private interface Answer<T> {
        T read(ResultSet rs) throws SQLException;
    }

    private <T> T query(String sql, List<?> values, Answer<T> reader) {
        try (Connection connection = _dbAccess.getDataSource().getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(SECONDS);
            for (int i = 0; i < values.size(); i++)
                statement.setObject(i + 1, values.get(i));
            try (ResultSet rs = statement.executeQuery()) {
                return reader.read(rs);
            }
        } catch (SQLException exp) {
            _available = false; // perhaps the tables are gone: look again
            throw new RuntimeException("Unable to read the deck catalogue", exp);
        }
    }

    private static String marks(int count) {
        return String.join(",", Collections.nCopies(count, "?"));
    }

    private static boolean yes(ResultSet rs) throws SQLException {
        return rs.next();
    }

    @Override
    public boolean has(String source) {
        return query("SELECT 1 FROM deck_catalog WHERE source = ? LIMIT 1", List.of(source), DbDeckCatalogDAO::yes);
    }

    @Override
    public Map<String, State> states(String source) {
        return query("SELECT source_key, id, revision, cards <> '' FROM deck_catalog WHERE source = ?", List.of(source), rs -> {
            Map<String, State> states = new HashMap<>();
            while (rs.next())
                states.put(rs.getString(1), new State(rs.getInt(2), rs.getString(3), rs.getBoolean(4)));
            return states;
        });
    }

    // ---- writing ----

    @Override
    public void apply(String source, Collection<Row> put, Collection<String> removed) {
        if (put.isEmpty() && removed.isEmpty())
            return;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                List<String> gone = new ArrayList<>(removed);
                for (int i = 0; i < gone.size(); i += AT_ONCE) {
                    remove(connection, source, gone.subList(i, Math.min(gone.size(), i + AT_ONCE)));
                    connection.commit();
                }
                boolean eventTypes = hasEventTypes(connection);
                Map<String, Integer> titles = new HashMap<>();
                readTitles(connection, titles, "", List.of());
                List<Row> rows = new ArrayList<>(put);
                for (int i = 0; i < rows.size(); i += AT_ONCE) {
                    put(connection, source, rows.subList(i, Math.min(rows.size(), i + AT_ONCE)), titles, eventTypes);
                    connection.commit();
                }
            } catch (SQLException | RuntimeException exp) {
                connection.rollback();
                throw exp;
            } finally {
                connection.setAutoCommit(autoCommit);
            }
        } catch (SQLException exp) {
            _available = false;
            throw new RuntimeException("Unable to write the deck catalogue", exp);
        }
    }

    private static void update(Connection connection, String sql, List<?> values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.size(); i++)
                statement.setObject(i + 1, values.get(i));
            statement.executeUpdate();
        }
    }

    private static Map<String, Integer> ids(Connection connection, String source, List<String> keys) throws SQLException {
        Map<String, Integer> ids = new HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT source_key, id FROM deck_catalog WHERE source = ? AND source_key IN (" + marks(keys.size()) + ") FOR UPDATE")) {
            statement.setString(1, source);
            for (int i = 0; i < keys.size(); i++)
                statement.setString(i + 2, keys.get(i));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    ids.put(rs.getString(1), rs.getInt(2));
            }
        }
        return ids;
    }

    private static void remove(Connection connection, String source, List<String> keys) throws SQLException {
        List<Integer> ids = List.copyOf(ids(connection, source, keys).values());
        if (ids.isEmpty())
            return;
        update(connection, "DELETE FROM deck_catalog_card WHERE deck_id IN (" + marks(ids.size()) + ")", ids);
        update(connection, "DELETE FROM deck_catalog WHERE id IN (" + marks(ids.size()) + ")", ids);
    }

    private static void readTitles(Connection connection, Map<String, Integer> titles, String where, List<String> values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT title, id FROM deck_catalog_title" + where)) {
            for (int i = 0; i < values.size(); i++)
                statement.setString(i + 1, values.get(i));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    titles.put(rs.getString(1), rs.getInt(2));
            }
        }
    }

    private static void put(Connection connection, String source, List<Row> rows, Map<String, Integer> titles, boolean eventTypes) throws SQLException {
        Set<String> added = new HashSet<>();
        for (Row row : rows)
            for (String title : row.titles())
                if (!titles.containsKey(title))
                    added.add(title);
        if (!added.isEmpty()) {
            List<String> all = List.copyOf(added);
            // IGNORE: somebody else can have written the same title meanwhile
            update(connection, "INSERT IGNORE INTO deck_catalog_title (title) VALUES " + String.join(",", Collections.nCopies(all.size(), "(?)")), all);
            // A lock reads what is there now, and not what was there when this transaction began
            readTitles(connection, titles, " WHERE title IN (" + marks(all.size()) + ") LOCK IN SHARE MODE", all);
        }
        Map<String, Integer> ids = ids(connection, source, rows.stream().map(Row::key).toList());
        if (!ids.isEmpty())
            update(connection, "DELETE FROM deck_catalog_card WHERE deck_id IN (" + marks(ids.size()) + ")", List.copyOf(ids.values()));
        String columns = FIELDS + ", cards, notes, revision" + (eventTypes ? ", event_type" : "");
        List<int[]> cards = new ArrayList<>();
        try (PreparedStatement insert = connection.prepareStatement("INSERT INTO deck_catalog (" + columns + ") VALUES (" + marks(eventTypes ? FIELD_COUNT + 1 : FIELD_COUNT) + ")", Statement.RETURN_GENERATED_KEYS);
             PreparedStatement change = connection.prepareStatement("UPDATE deck_catalog SET " + columns.replace(",", " = ?,") + " = ? WHERE id = ?")) {
            for (Row row : rows) {
                Integer id = ids.get(row.key());
                PreparedStatement statement = id == null ? insert : change;
                List<Object> values = new ArrayList<>(Arrays.asList(source, row.key(), row.alias(), row.name(), row.page(), row.player(), row.eventId(), row.event(), row.stage(), row.format(), row.formatName(), row.playedAt(),
                        row.date(), row.year(), row.side(), row.finish(), row.wins(), row.start(), row.archetype(), row.size(), row.whole(), row.cards(), row.notes(), row.revision()));
                if (eventTypes)
                    values.add(row.eventType());
                for (int i = 0; i < values.size(); i++)
                    statement.setObject(i + 1, values.get(i));
                if (id != null)
                    statement.setInt(values.size() + 1, id);
                statement.executeUpdate();
                if (id == null)
                    try (ResultSet key = insert.getGeneratedKeys()) {
                        key.next();
                        id = key.getInt(1);
                    }
                for (String title : row.titles())
                    // Two titles can be one to the table, as "Rey" and "Rey " are
                    if (titles.get(title) != null)
                        cards.add(new int[]{titles.get(title), id});
            }
        }
        // In the order of the table
        cards.sort((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
        for (int i = 0; i < cards.size(); i += 1000) {
            List<Integer> values = new ArrayList<>();
            for (int[] card : cards.subList(i, Math.min(cards.size(), i + 1000))) {
                values.add(card[0]);
                values.add(card[1]);
            }
            update(connection, "INSERT INTO deck_catalog_card (title_id, deck_id) VALUES " + String.join(",", Collections.nCopies(values.size() / 2, "(?,?)")), values);
        }
    }

    // ---- reading ----

    private static Integer number(ResultSet rs, int column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private static List<Stored> rows(ResultSet rs) throws SQLException {
        List<Stored> rows = new ArrayList<>();
        while (rs.next())
            rows.add(new Stored(rs.getInt(24), new Row(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7), rs.getString(8),
                    rs.getString(9), rs.getString(10), rs.getString(11), rs.getLong(12), rs.getString(13), number(rs, 14), rs.getString(15), rs.getString(16), number(rs, 17), rs.getString(18),
                    rs.getString(19), rs.getInt(20), rs.getBoolean(21), rs.getString(22), rs.getString(23), List.of(), rs.getString(25))));
        return rows;
    }

    private static final String WHOLE = "SELECT " + FIELDS + ", cards, notes, id, NULL FROM deck_catalog WHERE ";

    private Stored one(String where, Object... values) {
        List<Stored> rows = query(WHOLE + where + " LIMIT 1", List.of(values), DbDeckCatalogDAO::rows);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public Stored byId(int id) {
        return one("id = ?", id);
    }

    @Override
    public Stored byKey(String source, String key) {
        return one("source = ? AND source_key = ?", source, key);
    }

    @Override
    public Stored byAlias(String source, String alias) {
        return one("alias = ? AND source = ? ORDER BY id", alias, source);
    }

    @Override
    public String stamp() {
        return query("SELECT COUNT(*), BIT_XOR(CRC32(CONCAT(id, ' ', revision))), SUM(CRC32(revision)) FROM deck_catalog", List.of(), rs -> {
            rs.next();
            return rs.getString(1) + " " + rs.getString(2) + " " + rs.getString(3);
        });
    }

    @Override
    public Map<Integer, String> titles() {
        return query("SELECT id, title FROM deck_catalog_title", List.of(), rs -> {
            Map<Integer, String> titles = new HashMap<>();
            while (rs.next())
                titles.put(rs.getInt(1), rs.getString(2));
            return titles;
        });
    }

    @Override
    public void read(Collection<String> sources, Reader reader) {
        String of = "source IN (" + marks(sources.size()) + ")";
        String type = hasEventTypes() ? "event_type" : "NULL";
        int last = 0;
        while (true) {
            List<Object> values = new ArrayList<>(sources);
            values.addAll(List.of(last, READ_AT_ONCE));
            List<Stored> decks = query("SELECT " + FIELDS + ", IF(cards = '', '', '?'), NULL, id, " + type + " FROM deck_catalog WHERE " + of + " AND id > ? ORDER BY id LIMIT ?", values, DbDeckCatalogDAO::rows);
            if (decks.isEmpty())
                return;
            int first = last + 1;
            last = decks.get(decks.size() - 1).id();
            Map<Integer, int[]> titles = query("SELECT deck_id, GROUP_CONCAT(title_id) FROM deck_catalog_card WHERE deck_id BETWEEN ? AND ? GROUP BY deck_id", List.of(first, last), rs -> {
                Map<Integer, int[]> all = new HashMap<>();
                while (rs.next())
                    all.put(rs.getInt(1), Arrays.stream(rs.getString(2).split(",")).mapToInt(Integer::parseInt).toArray());
                return all;
            });
            for (Stored deck : decks)
                reader.read(deck, titles.getOrDefault(deck.id(), new int[0]));
        }
    }

    @Override
    public Map<Integer, String> cards(Collection<Integer> ids) {
        Map<Integer, String> cards = new HashMap<>();
        List<Integer> all = List.copyOf(ids);
        for (int i = 0; i < all.size(); i += READ_AT_ONCE) {
            List<Integer> some = all.subList(i, Math.min(all.size(), i + READ_AT_ONCE));
            cards.putAll(query("SELECT id, cards FROM deck_catalog WHERE id IN (" + marks(some.size()) + ")", some, rs -> {
                Map<Integer, String> found = new HashMap<>();
                while (rs.next())
                    found.put(rs.getInt(1), rs.getString(2));
                return found;
            }));
        }
        return cards;
    }
}
