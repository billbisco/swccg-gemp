package com.gempukku.swccgo.events;

import com.gempukku.swccgo.db.DbAccess;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** Every query goes by an index (db-scripts/update_event_page_indexes.sql, update_event_browser_indexes.sql) and has a limit. */
public class DbEventPageDAO implements EventPageDAO {
    /** No event has more games. */
    static final int MOST = 5000;
    private static final int SECONDS = 15;
    static final String GAMES = "SELECT g.id, COALESCE(w.name, g.winner), COALESCE(l.name, g.loser), g.winner_id, g.loser_id, g.win_reason, g.winner_side, g.start_date, g.end_date%s"
            + " FROM game_history g LEFT JOIN player w ON w.id = g.winner_id LEFT JOIN player l ON l.id = g.loser_id WHERE g.win_reason <> 'Game cancelled due to error' AND ";
    static final String TOURNAMENT_GAMES = GAMES.formatted("") + "g.tournament = ? AND g.start_date >= ? AND g.start_date < ? AND g.league_type = '' ORDER BY g.start_date, g.id LIMIT " + MOST;
    static final String LEAGUE_GAMES = GAMES.formatted("") + "g.league_type = ? ORDER BY g.start_date, g.id LIMIT " + MOST;

    private final DbAccess _dbAccess;

    public DbEventPageDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    private interface Reader<T> {
        T read(ResultSet rs) throws SQLException;
    }

    private <T> List<T> query(String sql, Reader<T> reader, Object... values) {
        try (Connection connection = _dbAccess.getDataSource().getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(SECONDS);
            for (int i = 0; i < values.length; i++)
                statement.setObject(i + 1, values[i]);
            List<T> rows = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    rows.add(reader.read(rs));
            }
            return rows;
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read an event", exp);
        }
    }

    private static Integer number(ResultSet rs, int column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private static Game game(ResultSet rs) throws SQLException {
        return new Game(rs.getInt(1), rs.getString(2), rs.getString(3), number(rs, 4), number(rs, 5), rs.getString(6), rs.getString(7), rs.getLong(8), rs.getLong(9));
    }

    @Override
    public List<Entrant> entrants(String tournamentId) {
        return query("SELECT id, player, dropped = '1', deck <> '' FROM tournament_player WHERE tournament_id = ? ORDER BY id LIMIT " + MOST,
                rs -> new Entrant(rs.getInt(1), rs.getString(2), rs.getBoolean(3), rs.getBoolean(4)), tournamentId);
    }

    @Override
    public List<Match> matches(String tournamentId) {
        return query("SELECT id, round, player_one, NULLIF(player_two, 'bye'), winner FROM tournament_match WHERE tournament_id = ? ORDER BY round, id LIMIT " + MOST,
                rs -> new Match(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5)), tournamentId);
    }

    @Override
    public List<Game> tournamentGames(String tournamentName, long from, long to) {
        return query(TOURNAMENT_GAMES, DbEventPageDAO::game, tournamentName, from, to);
    }

    @Override
    public List<Game> leagueGames(String leagueType) {
        // Every other game has an empty one
        return leagueType == null || leagueType.isEmpty() ? List.of() : query(LEAGUE_GAMES, DbEventPageDAO::game, leagueType);
    }

    @Override
    public List<LeagueGame> gamesById(Collection<Integer> ids) {
        if (ids.isEmpty())
            return List.of();
        return query(GAMES.formatted(", g.win_recording_id, g.lose_recording_id") + "g.id IN (" + String.join(",", Collections.nCopies(ids.size(), "?")) + ")",
                rs -> new LeagueGame(game(rs), rs.getString(10), rs.getString(11)), ids.toArray());
    }
}
