package com.gempukku.swccgo.db;

import com.gempukku.swccgo.game.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DeckExtrasDAO on the tables deck_version and deck_extra (db-scripts/update_add_deck_extras.sql). It never makes the
 * tables: until the script has run, it says that it is not available, and looks again the next time.
 */
public class DbDeckExtrasDAO implements DeckExtrasDAO {
    private static final Logger LOG = LogManager.getLogger(DbDeckExtrasDAO.class);

    private final DbAccess _dbAccess;
    private volatile boolean _available;

    public DbDeckExtrasDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    private static boolean hasTables(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN ('deck_version', 'deck_extra')");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 2;
        }
    }

    @Override
    public boolean isAvailable() {
        if (_available)
            return true;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            _available = hasTables(connection);
        } catch (SQLException exp) {
            LOG.warn("Unable to look for the tables of the deck versions", exp);
        }
        return _available;
    }

    private interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    private <T> T with(Work<T> work) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            return work.run(connection);
        } catch (SQLException exp) {
            throw new RuntimeException("The versions and notes of a deck", exp);
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++)
            statement.setObject(i + 1, values[i]);
        return statement;
    }

    private static void update(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = prepare(connection, sql, values)) {
            statement.executeUpdate();
        }
    }

    @Override
    public Extras get(Player player, String deckName) {
        if (!isAvailable())
            return Extras.NONE;
        return with(connection -> {
            try (PreparedStatement statement = prepare(connection, "SELECT e.maybe, e.notes FROM deck_extra e JOIN deck d ON d.id = e.deck_id"
                    + " WHERE d.player_id = ? AND d.name = ?", player.getId(), deckName);
                 ResultSet rs = statement.executeQuery()) {
                return rs.next() ? new Extras(rs.getString(1), rs.getString(2)) : Extras.NONE;
            }
        });
    }

    @Override
    public boolean store(Player player, String deckName, String maybe, String notes) {
        if (!isAvailable())
            return false;
        return with(connection -> {
            Integer deck = null;
            try (PreparedStatement statement = prepare(connection, "SELECT id FROM deck WHERE player_id = ? AND name = ?", player.getId(), deckName);
                 ResultSet rs = statement.executeQuery()) {
                if (rs.next())
                    deck = rs.getInt(1);
            }
            if (deck == null)
                return false;
            update(connection, "INSERT INTO deck_extra (deck_id, maybe, notes) VALUES (?, ?, ?)"
                            + " ON DUPLICATE KEY UPDATE maybe = COALESCE(?, maybe), notes = COALESCE(?, notes)",
                    deck, maybe == null ? "" : maybe, notes == null ? "" : notes, maybe, notes);
            return true;
        });
    }

    /** The same cards in another order are the same deck. */
    static boolean sameCards(String contents, String other) {
        String[] one = contents.split("\\|", -1), two = other.split("\\|", -1);
        for (int i = 0; i < 2; i++) {
            String[] cards = (i < one.length ? one[i] : "").split(","), others = (i < two.length ? two[i] : "").split(",");
            Arrays.sort(cards);
            Arrays.sort(others);
            if (!Arrays.equals(cards, others))
                return false;
        }
        return true;
    }

    @Override
    public void keepVersion(Player player, String deckName, String newContents) {
        if (!isAvailable())
            return;
        with(connection -> {
            int deck;
            try (PreparedStatement statement = prepare(connection, "SELECT id, contents FROM deck WHERE player_id = ? AND name = ?", player.getId(), deckName);
                 ResultSet rs = statement.executeQuery()) {
                if (!rs.next() || sameCards(rs.getString(2), newContents))
                    return null;
                deck = rs.getInt(1);
            }
            update(connection, "INSERT INTO deck_version (deck_id, saved_at, replaced_at, contents) SELECT id, modified, ?, contents FROM deck WHERE id = ?",
                    System.currentTimeMillis(), deck);
            update(connection, "DELETE FROM deck_version WHERE deck_id = ? AND id <= (SELECT id FROM (SELECT id FROM deck_version WHERE deck_id = ?"
                    + " ORDER BY id DESC LIMIT 1 OFFSET " + VERSIONS + ") oldest)", deck, deck);
            return null;
        });
    }

    @Override
    public List<Version> versions(Player player, String deckName) {
        if (!isAvailable())
            return List.of();
        return with(connection -> {
            List<Version> versions = new ArrayList<>();
            try (PreparedStatement statement = prepare(connection, "SELECT v.id, v.saved_at, v.replaced_at, v.contents FROM deck_version v JOIN deck d ON d.id = v.deck_id"
                    + " WHERE d.player_id = ? AND d.name = ? ORDER BY v.id DESC", player.getId(), deckName);
                 ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    long saved = rs.getLong(2);
                    versions.add(new Version(rs.getInt(1), saved == 0 ? null : saved, rs.getLong(3), rs.getString(4)));
                }
            }
            return versions;
        });
    }

    @Override
    public void forget(Player player, String deckName) {
        if (!isAvailable())
            return;
        with(connection -> {
            delete(connection, " WHERE d.player_id = ? AND d.name = ?", player.getId(), deckName);
            return null;
        });
    }

    private static void delete(Connection connection, String whichDecks, Object... values) throws SQLException {
        for (String table : List.of("deck_version", "deck_extra"))
            update(connection, "DELETE x FROM " + table + " x JOIN deck d ON d.id = x.deck_id" + whichDecks, values);
    }

    /** A closed account: before its decks go. Some of them stay for the leagues they were played in, without these. */
    static void erase(Connection connection, int playerId) throws SQLException {
        if (hasTables(connection))
            delete(connection, " WHERE d.player_id = ?", playerId);
    }
}
