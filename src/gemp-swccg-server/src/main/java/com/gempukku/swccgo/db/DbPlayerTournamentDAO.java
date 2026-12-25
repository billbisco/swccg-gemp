package com.gempukku.swccgo.db;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * PlayerTournamentDAO on the table player_tournament (db-scripts/update_add_player_tournaments.sql). It never makes the
 * table: until the script has run, it says that it is not available, and looks again the next time.
 */
public class DbPlayerTournamentDAO implements PlayerTournamentDAO {
    private static final Logger LOG = LogManager.getLogger(DbPlayerTournamentDAO.class);

    private final DbAccess _dbAccess;
    private volatile boolean _available;

    public DbPlayerTournamentDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    @Override
    public boolean isAvailable() {
        if (_available)
            return true;
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                     + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'player_tournament'");
             ResultSet rs = statement.executeQuery()) {
            _available = rs.next() && rs.getInt(1) == 1;
        } catch (SQLException exp) {
            LOG.warn("Unable to look for the table of the player-made tournaments", exp);
        }
        return _available;
    }

    @Override
    public void save(String tournamentId, String state) {
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "REPLACE INTO player_tournament (tournament_id, state, updated_at) VALUES (?, ?, ?)")) {
            statement.setString(1, tournamentId);
            statement.setString(2, state);
            statement.setLong(3, System.currentTimeMillis());
            statement.executeUpdate();
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to store tournament " + tournamentId, exp);
        }
    }

    @Override
    public void delete(String tournamentId) {
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM player_tournament WHERE tournament_id = ?")) {
            statement.setString(1, tournamentId);
            statement.executeUpdate();
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to delete tournament " + tournamentId, exp);
        }
    }

    @Override
    public Map<String, String> loadAll() {
        Map<String, String> states = new LinkedHashMap<>();
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT tournament_id, state FROM player_tournament ORDER BY updated_at, tournament_id");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next())
                states.put(rs.getString(1), rs.getString(2));
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read the player-made tournaments", exp);
        }
        return states;
    }
}
