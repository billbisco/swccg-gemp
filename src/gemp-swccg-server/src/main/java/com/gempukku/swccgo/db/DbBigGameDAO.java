package com.gempukku.swccgo.db;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BigGameDAO on the tables big_game and big_game_player (db-scripts/update_add_big_games.sql). It never makes them: until
 * the script has run, it says that it is not available, and looks again at the next game.
 */
public class DbBigGameDAO implements BigGameDAO {
    private static final Logger LOG = LogManager.getLogger(DbBigGameDAO.class);

    private final DbAccess _dbAccess;
    private volatile boolean _available;

    public DbBigGameDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    /** Whether the tables are there. */
    static boolean hasTables(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.TABLES"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME IN ('big_game', 'big_game_player')");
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
            LOG.warn("Unable to look for the tables of the games for more than two players", exp);
        }
        return _available;
    }

    @Override
    public void add(Game game) {
        try (Connection connection = _dbAccess.getDataSource().getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO big_game (game_id, mode, format_name, event, start_date, end_date, game_setup) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    statement.setString(1, game.gameId());
                    statement.setString(2, game.mode());
                    statement.setString(3, cut(game.formatName(), 255));
                    statement.setString(4, cut(game.event(), 255));
                    statement.setLong(5, game.start().getTime());
                    statement.setLong(6, game.end().getTime());
                    statement.setString(7, game.gameSetup());
                    statement.execute();
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO big_game_player (game_id, seat, player_name, player_id, team, place, side, deck_name, bot, out_because, recording_id)"
                                + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    for (Seat seat : game.seats()) {
                        statement.setString(1, game.gameId());
                        statement.setInt(2, seat.seat());
                        statement.setString(3, seat.player());
                        statement.setObject(4, seat.playerId());
                        statement.setInt(5, seat.team());
                        statement.setInt(6, seat.place());
                        statement.setString(7, seat.side());
                        statement.setString(8, cut(seat.deckName(), 255));
                        statement.setBoolean(9, seat.bot());
                        statement.setString(10, cut(seat.outBecause(), 255));
                        statement.setString(11, seat.recordingId());
                        statement.addBatch();
                    }
                    statement.executeBatch();
                }
                connection.commit();
            } catch (SQLException exp) {
                connection.rollback();
                throw exp;
            } finally {
                connection.setAutoCommit(autoCommit);
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to store the finished game " + game.gameId(), exp);
        }
    }

    private static String cut(String text, int length) {
        return text == null || text.length() <= length ? text : text.substring(0, length);
    }

    @Override
    public List<Game> gamesOf(int playerId, int start, int count) {
        if (!isAvailable())
            return List.of();
        String page = "SELECT DISTINCT g.game_id, g.end_date FROM big_game g JOIN big_game_player m ON m.game_id = g.game_id"
                + " WHERE m.player_id = ? ORDER BY g.end_date DESC, g.game_id LIMIT ?, ?";
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT g.game_id, g.mode, g.format_name, g.event, g.start_date, g.end_date, g.game_setup,"
                             + " p.seat, p.player_name, p.player_id, p.team, p.place, p.side, p.deck_name, p.bot, p.out_because, p.recording_id"
                             + " FROM (" + page + ") mine JOIN big_game g ON g.game_id = mine.game_id JOIN big_game_player p ON p.game_id = g.game_id"
                             + " ORDER BY g.end_date DESC, g.game_id, p.seat")) {
            statement.setInt(1, playerId);
            statement.setInt(2, start);
            statement.setInt(3, count);
            try (ResultSet rs = statement.executeQuery()) {
                Map<String, Game> games = new LinkedHashMap<>();
                while (rs.next()) {
                    String gameId = rs.getString(1);
                    Game game = games.get(gameId);
                    if (game == null) {
                        game = new Game(gameId, rs.getString(2), rs.getString(3), rs.getString(4), new Date(rs.getLong(5)),
                                new Date(rs.getLong(6)), rs.getString(7), new ArrayList<>());
                        games.put(gameId, game);
                    }
                    int account = rs.getInt(10);
                    Integer accountOrNone = rs.wasNull() ? null : account;
                    game.seats().add(new Seat(rs.getInt(8), rs.getString(9), accountOrNone, rs.getInt(11), rs.getInt(12),
                            rs.getString(13), rs.getString(14), rs.getBoolean(15), rs.getString(16), rs.getString(17)));
                }
                return new ArrayList<>(games.values());
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read the games for more than two players of player " + playerId, exp);
        }
    }

    @Override
    public int countOf(int playerId) {
        if (!isAvailable())
            return 0;
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(DISTINCT game_id) FROM big_game_player WHERE player_id = ?")) {
            statement.setInt(1, playerId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to count the games for more than two players of player " + playerId, exp);
        }
    }

    @Override
    public Integer getRecordingOwnerId(String player, String recordingId) {
        if (!isAvailable())
            return null;
        try (Connection connection = _dbAccess.getDataSource().getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT player_id FROM big_game_player WHERE player_name = ? AND recording_id = ? AND player_id IS NOT NULL")) {
            statement.setString(1, player);
            statement.setString(2, recordingId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read whose replay " + recordingId + " is", exp);
        }
    }
}
