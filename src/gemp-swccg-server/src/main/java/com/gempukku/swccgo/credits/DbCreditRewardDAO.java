package com.gempukku.swccgo.credits;

import com.gempukku.swccgo.db.CollectionTxn;
import com.gempukku.swccgo.db.DbAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Set;
import java.util.TreeSet;

/**
 * {@link CreditRewardDAO} on the {@code credit_reward} table (db-scripts/update_add_credit_rewards.sql), which it creates
 * when missing. Rollback is DROP TABLE credit_reward; everybody could then earn everything again.
 */
public class DbCreditRewardDAO implements CreditRewardDAO {
    static final String CREATE = "CREATE TABLE IF NOT EXISTS credit_reward ("
            + "player_id INT(11) NOT NULL,"
            + "reward VARCHAR(100) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "game_id VARCHAR(45) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
            + "credits INT(11) NOT NULL,"
            + "paid_at DECIMAL(20,0) NOT NULL,"
            + "PRIMARY KEY (player_id, reward),"
            + "UNIQUE KEY credit_reward_game (player_id, game_id)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin";

    private final DbAccess _dbAccess;
    private volatile boolean _tableReady;

    public DbCreditRewardDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    @Override
    public void prepare() {
        if (_tableReady)
            return;
        // A connection of its own: creating a table ends the transaction of the connection that does it
        try (Connection connection = _dbAccess.getDataSource().getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE);
            _tableReady = true;
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to create the table of the credit rewards", exp);
        }
    }

    @Override
    public boolean claim(int playerId, String reward, String gameId, int credits, long now) {
        try {
            Connection connection = CollectionTxn.currentOrNew(_dbAccess);
            boolean close = !CollectionTxn.isCurrent(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT IGNORE INTO credit_reward (player_id, reward, game_id, credits, paid_at) VALUES (?,?,?,?,?)")) {
                statement.setInt(1, playerId);
                statement.setString(2, reward);
                statement.setString(3, gameId);
                statement.setInt(4, credits);
                statement.setLong(5, now);
                return statement.executeUpdate() == 1;
            } finally {
                if (close)
                    connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to note a credit reward", exp);
        }
    }

    @Override
    public Set<String> paid(int playerId, String prefix) {
        prepare();
        Set<String> names = new TreeSet<>();
        try {
            Connection connection = CollectionTxn.currentOrNew(_dbAccess);
            boolean close = !CollectionTxn.isCurrent(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT reward FROM credit_reward WHERE player_id=? AND LEFT(reward, ?)=?")) {
                statement.setInt(1, playerId);
                statement.setInt(2, prefix.length());
                statement.setString(3, prefix);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next())
                        names.add(rs.getString(1));
                }
            } finally {
                if (close)
                    connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read the credit rewards", exp);
        }
        return names;
    }

    private static boolean hasTable(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'credit_reward'");
             ResultSet rs = statement.executeQuery()) {
            return rs.next() && rs.getInt(1) == 1;
        }
    }

    /** An account is closed: its rewards go with its cards and credits. */
    public static void erase(Connection connection, int playerId) throws SQLException {
        if (!hasTable(connection))
            return;
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM credit_reward WHERE player_id=?")) {
            statement.setInt(1, playerId);
            statement.executeUpdate();
        }
    }

    /** Two accounts become one: what either was paid, the one that stays is not paid again. */
    public static void merge(Connection connection, int fromId, int toId) throws SQLException {
        if (!hasTable(connection))
            return;
        try (PreparedStatement statement = connection.prepareStatement("UPDATE IGNORE credit_reward SET player_id=? WHERE player_id=?")) {
            statement.setInt(1, toId);
            statement.setInt(2, fromId);
            statement.executeUpdate();
        }
    }
}
