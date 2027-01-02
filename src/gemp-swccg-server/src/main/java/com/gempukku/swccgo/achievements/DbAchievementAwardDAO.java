package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.db.DbAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * JDBC awards on {@code achievement_award} (db-scripts/update_achievement_award.sql).
 * The table is created on first use. Rollback is {@code DROP TABLE achievement_award}.
 */
public class DbAchievementAwardDAO implements AchievementAwardDAO {
    public static final String CREATE = "CREATE TABLE IF NOT EXISTS achievement_award ("
            + "id INT(11) NOT NULL AUTO_INCREMENT,"
            + "player_id INT(11) NOT NULL,"
            + "achievement_id VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "game_id INT(11) NOT NULL,"
            + "event_key VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
            + "metal VARCHAR(8) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "detail VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,"
            + "earned_at DECIMAL(20,0) NOT NULL,"
            + "PRIMARY KEY (id),"
            + "UNIQUE KEY achievement_award_once (player_id, achievement_id, game_id),"
            + "INDEX achievement_award_player (player_id, achievement_id),"
            + "INDEX achievement_award_event (event_key, achievement_id)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin";

    private final DbAccess _dbAccess;
    private volatile boolean _tableReady;

    public DbAchievementAwardDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    @Override
    public void insertIgnore(List<AchievementAward> awards) {
        if (awards == null || awards.isEmpty())
            return;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT IGNORE INTO achievement_award (player_id, achievement_id, game_id, event_key, metal, detail, earned_at) VALUES (?,?,?,?,?,?,?)")) {
                for (AchievementAward award : awards) {
                    statement.setInt(1, award.playerId());
                    statement.setString(2, award.achievementId());
                    statement.setInt(3, award.gameId());
                    statement.setString(4, award.eventKey());
                    statement.setString(5, award.metal());
                    statement.setString(6, award.detail());
                    statement.setLong(7, award.earnedAt());
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to store achievement awards", e);
        }
    }

    @Override
    public List<PlayerEarn> listForPlayer(int playerId) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT a.achievement_id, a.metal, a.earned_at, a.event_key, "
                            + "CASE WHEN h.winner_id = a.player_id THEN h.win_recording_id "
                            + "WHEN h.loser_id = a.player_id THEN h.lose_recording_id ELSE NULL END AS recording_id "
                            + "FROM achievement_award a LEFT JOIN game_history h ON h.id = a.game_id "
                            + "WHERE a.player_id = ?")) {
                statement.setInt(1, playerId);
                try (ResultSet results = statement.executeQuery()) {
                    List<PlayerEarn> earns = new ArrayList<>();
                    while (results.next()) {
                        earns.add(new PlayerEarn(
                                results.getString("achievement_id"),
                                results.getString("metal"),
                                results.getLong("earned_at"),
                                results.getString("event_key"),
                                results.getString("recording_id")));
                    }
                    return earns;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read achievement awards", e);
        }
    }

    @Override
    public List<EventEarn> listForEvent(String eventKey) {
        if (eventKey == null || eventKey.isBlank())
            return List.of();
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT player_id, achievement_id, metal, earned_at FROM achievement_award WHERE event_key = ?")) {
                statement.setString(1, eventKey);
                try (ResultSet results = statement.executeQuery()) {
                    List<EventEarn> earns = new ArrayList<>();
                    while (results.next()) {
                        earns.add(new EventEarn(
                                results.getInt("player_id"),
                                results.getString("achievement_id"),
                                results.getString("metal"),
                                results.getLong("earned_at")));
                    }
                    return earns;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read achievement awards", e);
        }
    }

    @Override
    public List<TournamentEarn> listForEvents(Collection<String> eventKeys) {
        if (eventKeys == null || eventKeys.isEmpty())
            return List.of();
        List<String> keys = new ArrayList<>();
        for (String key : eventKeys) {
            if (key != null && !key.isBlank())
                keys.add(key);
        }
        if (keys.isEmpty())
            return List.of();
        StringBuilder sql = new StringBuilder(
                "SELECT a.player_id, a.achievement_id, a.metal, a.earned_at, a.game_id, a.event_key, "
                        + "CASE WHEN h.winner_id = a.player_id THEN h.win_recording_id "
                        + "WHEN h.loser_id = a.player_id THEN h.lose_recording_id ELSE NULL END AS recording_id "
                        + "FROM achievement_award a LEFT JOIN game_history h ON h.id = a.game_id WHERE a.event_key IN (");
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0)
                sql.append(',');
            sql.append('?');
        }
        sql.append(')');
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(sql.toString())) {
                for (int i = 0; i < keys.size(); i++)
                    statement.setString(i + 1, keys.get(i));
                try (ResultSet results = statement.executeQuery()) {
                    List<TournamentEarn> earns = new ArrayList<>();
                    while (results.next()) {
                        earns.add(new TournamentEarn(
                                results.getInt("player_id"),
                                results.getString("achievement_id"),
                                results.getString("metal"),
                                results.getLong("earned_at"),
                                results.getInt("game_id"),
                                results.getString("recording_id"),
                                results.getString("event_key")));
                    }
                    return earns;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read achievement awards", e);
        }
    }

    @Override
    public Set<String> ownedAchievementIds(int playerId) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT DISTINCT achievement_id FROM achievement_award WHERE player_id = ?")) {
                statement.setInt(1, playerId);
                try (ResultSet results = statement.executeQuery()) {
                    Set<String> ids = new HashSet<>();
                    while (results.next())
                        ids.add(results.getString(1));
                    return ids;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read achievement awards", e);
        }
    }

    private void ensureTable(Connection connection) throws SQLException {
        if (_tableReady)
            return;
        synchronized (this) {
            if (_tableReady)
                return;
            try (java.sql.Statement statement = connection.createStatement()) {
                statement.execute(CREATE);
            }
            _tableReady = true;
        }
    }

    private static final String CREATE_GUEST = "CREATE TABLE IF NOT EXISTS guest_achievement ("
            + "guest_id VARCHAR(32) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "achievement_id VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,"
            + "earned_at DECIMAL(20,0) NOT NULL,"
            + "PRIMARY KEY (guest_id, achievement_id)"
            + ") ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin";
    private volatile boolean _guestTableReady;

    /** The table of visitors' achievements; rollback is {@code DROP TABLE guest_achievement}. */
    private void ensureGuestTable(Connection connection) throws SQLException {
        if (_guestTableReady)
            return;
        try (java.sql.Statement statement = connection.createStatement()) {
            statement.execute(CREATE_GUEST);
        }
        _guestTableReady = true;
    }

    @Override
    public void keepForGuest(String guestId, Collection<String> achievementIds, long now) {
        if (guestId == null || achievementIds.isEmpty())
            return;
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureGuestTable(connection);
            // A visitor's cookie lasts this long, and what waits for them no longer
            try (PreparedStatement old = connection.prepareStatement("DELETE FROM guest_achievement WHERE earned_at < ?")) {
                old.setLong(1, now - (com.gempukku.swccgo.guest.GuestIdentity.COOKIE_DAYS + 1) * 24L * 60 * 60 * 1000);
                old.execute();
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT IGNORE INTO guest_achievement (guest_id, achievement_id, earned_at) VALUES (?,?,?)")) {
                for (String id : achievementIds) {
                    statement.setString(1, guestId);
                    statement.setString(2, id);
                    statement.setLong(3, now);
                    statement.addBatch();
                }
                statement.executeBatch();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to keep a visitor's achievements", e);
        }
    }

    @Override
    public List<String> waitingForGuest(String guestId) {
        List<String> ids = new ArrayList<>();
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureGuestTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT achievement_id FROM guest_achievement WHERE guest_id=? ORDER BY earned_at, achievement_id")) {
                statement.setString(1, guestId);
                try (ResultSet rs = statement.executeQuery()) {
                    while (rs.next())
                        ids.add(rs.getString(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to read a visitor's achievements", e);
        }
        return ids;
    }

    @Override
    public void adoptGuest(String guestId, int playerId) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            ensureGuestTable(connection);
            // Game 0: earned before there was an account to keep the game for
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT IGNORE INTO achievement_award (player_id, achievement_id, game_id, event_key, metal, detail, earned_at) "
                            + "SELECT ?, achievement_id, 0, NULL, ?, NULL, earned_at FROM guest_achievement WHERE guest_id=?")) {
                statement.setInt(1, playerId);
                statement.setString(2, AchievementGrants.metal(null, null));
                statement.setString(3, guestId);
                statement.execute();
            }
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM guest_achievement WHERE guest_id=?")) {
                statement.setString(1, guestId);
                statement.execute();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to hand over a visitor's achievements", e);
        }
    }

    /** Two accounts become one, which has what either earned. Part of the caller's transaction. */
    public static void merge(Connection connection, int fromId, int toId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE IGNORE achievement_award SET player_id=? WHERE player_id=?")) {
            statement.setInt(1, toId);
            statement.setInt(2, fromId);
            statement.executeUpdate();
        } catch (SQLException e) {
            if (!"42S02".equals(e.getSQLState())) // nobody has earned anything yet, so there is no table
                throw e;
        }
    }
}
