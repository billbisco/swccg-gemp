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
    private static final String CREATE = "CREATE TABLE IF NOT EXISTS achievement_award ("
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
}
