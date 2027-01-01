package com.gempukku.swccgo.sabacc.campaign;

import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.guest.GuestIdentity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * {@link SabaccCampaignDAO} on the {@code sabacc_campaign} table, which it creates when missing (swccg-guild/work#1802).
 * Rollback is DROP TABLE sabacc_campaign.
 */
public class DbSabaccCampaignDAO implements SabaccCampaignDAO {
    private final DbAccess _dbAccess;
    private volatile boolean _tableReady;

    public DbSabaccCampaignDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    private void ensureTable(Connection connection) throws SQLException {
        if (_tableReady)
            return;
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS sabacc_campaign ("
                    + "player_name VARCHAR(100) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL, "
                    + "state MEDIUMTEXT CHARACTER SET utf8mb4 NOT NULL, "
                    + "updated TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, "
                    + "PRIMARY KEY (player_name))");
            // A visitor's campaign lasts as long as their cookie
            statement.execute("DELETE FROM sabacc_campaign WHERE player_name LIKE '" + GuestIdentity.ID_PREFIX + "%' AND updated < NOW() - INTERVAL "
                    + (GuestIdentity.COOKIE_DAYS + 1) + " DAY");
        }
        _tableReady = true;
    }

    @Override
    public String load(String playerName) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "select state from sabacc_campaign where player_name=?")) {
                statement.setString(1, playerName);
                try (ResultSet rs = statement.executeQuery()) {
                    return rs.next() ? rs.getString(1) : null;
                }
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to load the sabacc campaign", exp);
        }
    }

    @Override
    public void save(String playerName, String stateJson) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement(
                    "insert into sabacc_campaign (player_name, state) values (?, ?) on duplicate key update state=values(state)")) {
                statement.setString(1, playerName);
                statement.setString(2, stateJson);
                statement.execute();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to save the sabacc campaign", exp);
        }
    }

    @Override
    public void delete(String playerName) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            ensureTable(connection);
            try (PreparedStatement statement = connection.prepareStatement("delete from sabacc_campaign where player_name=?")) {
                statement.setString(1, playerName);
                statement.execute();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to delete the sabacc campaign", exp);
        }
    }
}
