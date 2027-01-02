package com.gempukku.swccgo.looks;

import com.gempukku.swccgo.db.CollectionTxn;
import com.gempukku.swccgo.db.DbAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * {@link LookDAO} on the tables {@code player_look} and {@code player_look_choice} (db-scripts/update_add_player_looks.sql),
 * which it creates when missing. Rollback is DROP TABLE for both; what players bought is then gone, and not paid back.
 */
public class DbLookDAO implements LookDAO {
    static final String[] CREATE = {"CREATE TABLE IF NOT EXISTS player_look ("
            + "player_id INT(11) NOT NULL,"
            + "item VARCHAR(50) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "credits INT(11) NOT NULL,"
            + "bought_at DECIMAL(20,0) NOT NULL,"
            + "PRIMARY KEY (player_id, item)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin",
            "CREATE TABLE IF NOT EXISTS player_look_choice ("
            + "player_id INT(11) NOT NULL,"
            + "kind VARCHAR(20) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "item VARCHAR(50) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "PRIMARY KEY (player_id, kind)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin"};

    private final DbAccess _dbAccess;
    private volatile boolean _tablesReady;

    public DbLookDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    private interface Work<T> {
        T with(PreparedStatement statement) throws SQLException;
    }

    /** With the transaction's connection if there is one, else with one of its own. */
    private <T> T run(String sql, Work<T> work) {
        try {
            Connection connection = CollectionTxn.currentOrNew(_dbAccess);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                return work.with(statement);
            } finally {
                if (!CollectionTxn.isCurrent(connection))
                    connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("The looks of players can't be read or saved", exp);
        }
    }

    @Override
    public void prepare() {
        if (_tablesReady)
            return;
        // A connection of its own: creating a table ends the transaction of the connection that does it
        try (Connection connection = _dbAccess.getDataSource().getConnection(); Statement statement = connection.createStatement()) {
            for (String create : CREATE)
                statement.execute(create);
            _tablesReady = true;
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to create the tables of the looks", exp);
        }
    }

    @Override
    public boolean add(int playerId, String item, int credits, long now) {
        return run("INSERT IGNORE INTO player_look (player_id, item, credits, bought_at) VALUES (?,?,?,?)", statement -> {
            statement.setInt(1, playerId);
            statement.setString(2, item);
            statement.setInt(3, credits);
            statement.setLong(4, now);
            return statement.executeUpdate() == 1;
        });
    }

    @Override
    public Set<String> owned(int playerId) {
        prepare();
        return run("SELECT item FROM player_look WHERE player_id=?", statement -> {
            statement.setInt(1, playerId);
            Set<String> items = new HashSet<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    items.add(rs.getString(1));
            }
            return items;
        });
    }

    @Override
    public Map<String, String> worn(int playerId) {
        prepare();
        return run("SELECT kind, item FROM player_look_choice WHERE player_id=?", statement -> {
            statement.setInt(1, playerId);
            Map<String, String> worn = new HashMap<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    worn.put(rs.getString(1), rs.getString(2));
            }
            return worn;
        });
    }

    @Override
    public void wear(int playerId, String kind, String item) {
        prepare();
        run(item == null ? "DELETE FROM player_look_choice WHERE player_id=? AND kind=?"
                : "INSERT INTO player_look_choice (player_id, kind, item) VALUES (?,?,?) ON DUPLICATE KEY UPDATE item=VALUES(item)", statement -> {
            statement.setInt(1, playerId);
            statement.setString(2, kind);
            if (item != null)
                statement.setString(3, item);
            return statement.executeUpdate();
        });
    }

    private static boolean hasTables(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN ('player_look', 'player_look_choice')");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 2;
        }
    }

    /** An account is closed: what it bought and wore goes with its cards and credits. */
    public static void erase(Connection connection, int playerId) throws SQLException {
        if (!hasTables(connection))
            return;
        for (String table : new String[]{"player_look", "player_look_choice"})
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM " + table + " WHERE player_id=?")) {
                statement.setInt(1, playerId);
                statement.executeUpdate();
            }
    }

    /** Two accounts become one, which has what either bought. Where both wore something, the account that stays keeps its choice. */
    public static void merge(Connection connection, int fromId, int toId) throws SQLException {
        if (!hasTables(connection))
            return;
        for (String table : new String[]{"player_look", "player_look_choice"})
            try (PreparedStatement statement = connection.prepareStatement("UPDATE IGNORE " + table + " SET player_id=? WHERE player_id=?")) {
                statement.setInt(1, toId);
                statement.setInt(2, fromId);
                statement.executeUpdate();
            }
    }
}
