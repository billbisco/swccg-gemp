package com.gempukku.swccgo.story;

import com.gempukku.swccgo.db.DbAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** {@link StoryCampaignDAO} on the {@code story_campaign} table, which it creates when missing. Rollback is DROP TABLE story_campaign. */
public class DbStoryCampaignDAO implements StoryCampaignDAO {
    private final DbAccess _dbAccess;
    private volatile boolean _tableReady;

    public DbStoryCampaignDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    private Connection connect() throws SQLException {
        Connection connection = _dbAccess.getDataSource().getConnection();
        if (!_tableReady) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("CREATE TABLE IF NOT EXISTS story_campaign ("
                        + "player_name VARCHAR(100) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL, "
                        + "campaign_id VARCHAR(40) CHARACTER SET ascii NOT NULL, "
                        + "state MEDIUMTEXT CHARACTER SET utf8mb4 NOT NULL, "
                        + "updated TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3), "
                        + "PRIMARY KEY (player_name, campaign_id))");
                _tableReady = true;
            } catch (SQLException exp) {
                connection.close();
                throw exp;
            }
        }
        return connection;
    }

    private List<String> read(String sql, String... values) {
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++)
                statement.setString(i + 1, values[i]);
            List<String> states = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    states.add(rs.getString(1));
            }
            return states;
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to load a story campaign", exp);
        }
    }

    private void write(String sql, String... values) {
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++)
                statement.setString(i + 1, values[i]);
            statement.execute();
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to save a story campaign", exp);
        }
    }

    @Override
    public List<String> loadAll(String playerName) {
        return read("SELECT state FROM story_campaign WHERE player_name=? ORDER BY updated DESC", playerName);
    }

    @Override
    public String load(String playerName, String campaignId) {
        List<String> found = read("SELECT state FROM story_campaign WHERE player_name=? AND campaign_id=?", playerName, campaignId);
        return found.isEmpty() ? null : found.get(0);
    }

    @Override
    public void save(String playerName, String campaignId, String stateJson) {
        write("INSERT INTO story_campaign (player_name, campaign_id, state) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE state=VALUES(state)",
                playerName, campaignId, stateJson);
    }

    @Override
    public void delete(String playerName, String campaignId) {
        write("DELETE FROM story_campaign WHERE player_name=? AND campaign_id=?", playerName, campaignId);
    }
}
