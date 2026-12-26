package com.gempukku.swccgo.db;

import com.gempukku.swccgo.db.vo.GameHistoryEntry;
import com.gempukku.swccgo.db.vo.StoredLeagueGame;
import com.gempukku.swccgo.game.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class DbGameHistoryDAO implements GameHistoryDAO {
    private DbAccess _dbAccess;

    public DbGameHistoryDAO(DbAccess dbAccess) {
        _dbAccess = dbAccess;
    }

    public void addGameHistory(String winner, String loser, String winReason, String loseReason, String winRecordingId, String loseRecordingId, String formatName, String tournament, String winnerDeckName, String loserDeckName, String winnerDeckArchetype, String loserDeckArchetype, String winnerSide, String darkDeckString, String lightDeckString, String leagueType, String sealedLeagueType, Date startDate, Date endDate) {
        addGameHistory(winner, loser, winReason, loseReason, winRecordingId, loseRecordingId, formatName, tournament, winnerDeckName, loserDeckName, winnerDeckArchetype, loserDeckArchetype, winnerSide, darkDeckString, lightDeckString, leagueType, sealedLeagueType, startDate, endDate, null);
    }

    private volatile boolean _setupColumnReady;
    private volatile boolean _playerIdColumnsReady;
    private final ThreadLocal<Integer> _lastGameId = new ThreadLocal<>();

    /** Adds game_history.game_setup (#116, approved by Bill in swccg-guild/work#114 Q2). Idempotent. */
    private void ensureSetupColumn(Connection connection) throws SQLException {
        if (_setupColumnReady)
            return;
        try (java.sql.Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE game_history ADD COLUMN IF NOT EXISTS game_setup TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL");
        }
        _setupColumnReady = true;
    }

    /**
     * swccg-guild/work#264: game_history.winner_id / loser_id, the player id beside the name shown at the table, so a
     * player's games follow the account after a rename while each row keeps the name that was at the table. When the
     * columns are first added, existing rows are backfilled from the current player names (same as
     * db-scripts/update_history_player_id.sql). Rows of bots and guests have no player row and keep a null id.
     * The backfill runs only once, when the columns are created, so a name freed later never adopts old rows.
     */
    static final String[] PLAYER_ID_MIGRATION = {
            "ALTER TABLE game_history ADD COLUMN IF NOT EXISTS winner_id INT(11) NULL, ADD COLUMN IF NOT EXISTS loser_id INT(11) NULL",
            "ALTER TABLE game_history ADD INDEX IF NOT EXISTS game_history_winner_id (winner_id), ADD INDEX IF NOT EXISTS game_history_loser_id (loser_id)",
            "UPDATE game_history h JOIN player p ON p.name = h.winner SET h.winner_id = p.id WHERE h.winner_id IS NULL",
            "UPDATE game_history h JOIN player p ON p.name = h.loser SET h.loser_id = p.id WHERE h.loser_id IS NULL"
    };

    private void ensurePlayerIdColumns(Connection connection) throws SQLException {
        if (_playerIdColumnsReady)
            return;
        synchronized (this) {
            if (_playerIdColumnsReady)
                return;
            boolean present;
            try (PreparedStatement check = connection.prepareStatement("SELECT COUNT(*) FROM information_schema.COLUMNS"
                    + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'game_history' AND COLUMN_NAME = 'winner_id'");
                 ResultSet rs = check.executeQuery()) {
                present = rs.next() && rs.getInt(1) > 0;
            }
            if (!present) {
                try (java.sql.Statement statement = connection.createStatement()) {
                    for (String sql : PLAYER_ID_MIGRATION)
                        statement.execute(sql);
                }
            }
            _playerIdColumnsReady = true;
        }
    }

    /** A connection with the game_history columns this DAO reads in place. */
    private Connection open() throws SQLException {
        Connection connection = _dbAccess.getDataSource().getConnection();
        try {
            ensurePlayerIdColumns(connection);
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
        return connection;
    }

    @Override
    public void addGameHistory(String winner, String loser, String winReason, String loseReason, String winRecordingId, String loseRecordingId, String formatName, String tournament, String winnerDeckName, String loserDeckName, String winnerDeckArchetype, String loserDeckArchetype, String winnerSide, String darkDeckString, String lightDeckString, String leagueType, String sealedLeagueType, Date startDate, Date endDate, String gameSetup) {
        try {
            Connection connection = open();
            try {
                ensureSetupColumn(connection);
                PreparedStatement statement = connection.prepareStatement("insert into game_history (winner, loser, win_reason, lose_reason, win_recording_id, lose_recording_id, format_name, tournament, winner_deck_name, loser_deck_name, winner_deck_archetype, loser_deck_archetype, winner_side, dark_deck_string, light_deck_string, league_type, sealed_league_type, start_date, end_date, game_setup, winner_id, loser_id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,"
                        + " (SELECT id FROM player WHERE name = ?), (SELECT id FROM player WHERE name = ?))", java.sql.Statement.RETURN_GENERATED_KEYS);
                try {
                    statement.setString(1, winner);
                    statement.setString(2, loser);
                    statement.setString(3, winReason);
                    statement.setString(4, loseReason);
                    statement.setString(5, winRecordingId);
                    statement.setString(6, loseRecordingId);
                    statement.setString(7, formatName);
                    statement.setString(8, tournament);
                    statement.setString(9, winnerDeckName);
                    statement.setString(10, loserDeckName);
                    statement.setString(11, (winnerDeckArchetype==null?"":winnerDeckArchetype));
                    statement.setString(12, (loserDeckArchetype==null?"":loserDeckArchetype));
                    statement.setString(13, winnerSide);
                    statement.setString(14, darkDeckString);
                    statement.setString(15, lightDeckString);
                    statement.setString(16, leagueType);
                    statement.setString(17, sealedLeagueType);
                    statement.setLong(18, startDate.getTime());
                    statement.setLong(19, endDate.getTime());
                    statement.setString(20, gameSetup == null || gameSetup.isEmpty() ? null : gameSetup);
                    statement.setString(21, winner);
                    statement.setString(22, loser);

                    statement.execute();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (keys.next())
                            _lastGameId.set(keys.getInt(1));
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to store game history", exp);
        }
    }

    @Override
    public int takeLastInsertedGameId() {
        Integer id = _lastGameId.get();
        _lastGameId.remove();
        return id == null ? 0 : id;
    }

    public List<GameHistoryEntry> getGameHistoryForPlayer(Player player, int start, int count) {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement("select winner, loser, win_reason, lose_reason, win_recording_id, lose_recording_id, format_name, tournament, winner_deck_name, winner_deck_archetype, loser_deck_name, loser_deck_archetype, start_date, end_date from game_history where winner_id=? or loser_id=? order by end_date desc limit ?, ?");
                try {
                    statement.setInt(1, player.getId());
                    statement.setInt(2, player.getId());
                    statement.setInt(3, start);
                    statement.setInt(4, count);
                    ResultSet rs = statement.executeQuery();
                    try {
                        List<GameHistoryEntry> result = new LinkedList<GameHistoryEntry>();
                        while (rs.next()) {
                            String winner = rs.getString(1);
                            String loser = rs.getString(2);
                            String winReason = rs.getString(3);
                            String loseReason = rs.getString(4);
                            String winRecordingId = rs.getString(5);
                            String loseRecordingId = rs.getString(6);
                            String formatName = rs.getString(7);
                            String tournament = rs.getString(8);
                            String winnerDeckName = rs.getString(9);
                            String winnerDeckArchetype = rs.getString(10);
                            String loserDeckName = rs.getString(11);
                            String loserDeckArchetype = rs.getString(12);
                            Date startDate = new Date(rs.getLong(13));
                            Date endDate = new Date(rs.getLong(14));

                            GameHistoryEntry entry = new GameHistoryEntry(winner, winReason, winRecordingId, loser, loseReason, loseRecordingId, formatName, tournament, winnerDeckName, winnerDeckArchetype, loserDeckName, loserDeckArchetype, startDate, endDate);
                            result.add(entry);
                        }
                        return result;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get game history", exp);
        }
    }

    @Override
    public Integer getRecordingOwnerId(String tableName, String recordingId) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT winner_id FROM game_history WHERE winner = ? AND win_recording_id = ? AND winner_id IS NOT NULL"
                             + " UNION ALL SELECT loser_id FROM game_history WHERE loser = ? AND lose_recording_id = ? AND loser_id IS NOT NULL"
                             + " LIMIT 1")) {
            statement.setString(1, tableName);
            statement.setString(2, recordingId);
            statement.setString(3, tableName);
            statement.setString(4, recordingId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to find the replay owner", exp);
        }
    }

    public int getGameHistoryForPlayerCount(Player player) {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement("select count(*) from game_history where winner_id=? or loser_id=?");
                try {
                    statement.setInt(1, player.getId());
                    statement.setInt(2, player.getId());
                    ResultSet rs = statement.executeQuery();
                    try {
                        if (rs.next())
                            return rs.getInt(1);
                        else
                            return -1;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of player games", exp);
        }
    }

    @Override
    public Map<Integer, SortedSet<Long>> getDaysPlayed() {
        Map<Integer, SortedSet<Long>> days = new HashMap<>();
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                     "select winner_id, end_date div 86400000 from game_history where winner_id is not null and end_date > 0"
                             + " union select loser_id, end_date div 86400000 from game_history where loser_id is not null and end_date > 0");
             ResultSet rs = statement.executeQuery()) {
            while (rs.next())
                days.computeIfAbsent(rs.getInt(1), id -> new TreeSet<>()).add(rs.getLong(2));
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get the days on which players played", exp);
        }
        return days;
    }

    public int getActivePlayersCount() {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement(
                        "select count(*) from (SELECT winner FROM game_history union select loser from game_history) as u");
                try {
                    ResultSet rs = statement.executeQuery();
                    try {
                        if (rs.next())
                            return rs.getInt(1);
                        else
                            return -1;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of active players", exp);
        }
    }

    public int getActivePlayersCount(long from, long duration) {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement(
                        "select count(*) from (SELECT winner FROM game_history where end_date>=? and end_date<? union select loser from game_history where end_date>=? and end_date<?) as u");
                try {
                    statement.setLong(1, from);
                    statement.setLong(2, from + duration);
                    statement.setLong(3, from);
                    statement.setLong(4, from + duration);
                    ResultSet rs = statement.executeQuery();
                    try {
                        if (rs.next())
                            return rs.getInt(1);
                        else
                            return -1;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of active players", exp);
        }
    }

    public int getGamesPlayedCount() {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement("select count(*) from game_history");
                try {
                    ResultSet rs = statement.executeQuery();
                    try {
                        if (rs.next())
                            return rs.getInt(1);
                        else
                            return -1;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of games played", exp);
        }
    }

    public int getGamesPlayedCount(long from, long duration) {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement("select count(*) from game_history where end_date>=? and end_date<?");
                try {
                    statement.setLong(1, from);
                    statement.setLong(2, from + duration);
                    ResultSet rs = statement.executeQuery();
                    try {
                        if (rs.next())
                            return rs.getInt(1);
                        else
                            return -1;
                    } finally {
                        rs.close();
                    }
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of games played", exp);
        }
    }

    public Map<String, Integer> getCasualGamesPlayedPerFormat(long from, long duration) {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement("select count(*), format_name from game_history where (tournament is null or tournament = 'Casual') and end_date>=? and end_date<? group by format_name");
                try {
                    statement.setLong(1, from);
                    statement.setLong(2, from + duration);
                    ResultSet rs = statement.executeQuery();
                    Map<String, Integer> result = new HashMap<String, Integer>();
                    try {
                        while (rs.next()) {
                            result.put(rs.getString(2), rs.getInt(1));
                        }
                    } finally {
                        rs.close();
                    }
                    return result;
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of games played", exp);
        }
    }

    public List<PlayerStatistic> getCasualPlayerStatistics(Player player) {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement(
                        "select deck_name, format_name, sum(win), sum(lose) from" +
                                " (select winner_deck_name as deck_name, format_name, 1 as win, 0 as lose from game_history where winner_id=? and (tournament is null or tournament = 'Casual') and (win_reason <> 'Game cancelled due to error')" +
                                " union all select loser_deck_name as deck_name, format_name, 0 as win, 1 as lose from game_history where loser_id=? and (tournament is null or tournament = 'Casual') and (win_reason <> 'Game cancelled due to error')) as u" +
                                " group by deck_name, format_name order by format_name, deck_name");
                try {
                    statement.setInt(1, player.getId());
                    statement.setInt(2, player.getId());
                    ResultSet rs = statement.executeQuery();
                    List<PlayerStatistic> result = new LinkedList<PlayerStatistic>();
                    try {
                        while (rs.next())
                            result.add(new PlayerStatistic(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4)));
                    } finally {
                        rs.close();
                    }
                    return result;
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of games played", exp);
        }
    }

    public List<PlayerStatistic> getCompetitivePlayerStatistics(Player player) {
        try {
            Connection connection = open();
            try {
                PreparedStatement statement = connection.prepareStatement(
                        "select deck_name, format_name, sum(win), sum(lose) from" +
                                " (select winner_deck_name as deck_name, format_name, 1 as win, 0 as lose from game_history where winner_id=? and (tournament is not null and tournament <> 'Casual') and (win_reason <> 'Game cancelled due to error')" +
                                " union all select loser_deck_name as deck_name, format_name, 0 as win, 1 as lose from game_history where loser_id=? and (tournament is not null and tournament <> 'Casual') and (win_reason <> 'Game cancelled due to error')) as u" +
                                " group by deck_name, format_name order by format_name, deck_name");
                try {
                    statement.setInt(1, player.getId());
                    statement.setInt(2, player.getId());
                    ResultSet rs = statement.executeQuery();
                    List<PlayerStatistic> result = new LinkedList<PlayerStatistic>();
                    try {
                        while (rs.next())
                            result.add(new PlayerStatistic(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4)));
                    } finally {
                        rs.close();
                    }
                    return result;
                } finally {
                    statement.close();
                }
            } finally {
                connection.close();
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get count of games played", exp);
        }
    }

    private static Integer intOrNull(ResultSet rs, int column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    @Override
    public List<GameHistoryEntry> getGameHistoryForPlayer(Player player, GameHistoryFilter filter, int start, int count) {
        GameHistoryQuery query = GameHistoryQuery.forPlayer(player.getId(), filter);
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(query.selectSql())) {
            int index = bind(statement, query.parameters());
            statement.setInt(index++, start);
            statement.setInt(index, count);
            try (ResultSet rs = statement.executeQuery()) {
                List<GameHistoryEntry> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(new GameHistoryEntry(rs.getString(1), rs.getString(3), rs.getString(5), rs.getString(2),
                            rs.getString(4), rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9),
                            rs.getString(10), rs.getString(11), rs.getString(12), new Date(rs.getLong(13)),
                            new Date(rs.getLong(14)), rs.getString(15), rs.getString(16))
                            .withPlayerIds(intOrNull(rs, 17), intOrNull(rs, 18)));
                }
                return result;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get filtered game history", exp);
        }
    }

    @Override
    public int getGameHistoryForPlayerCount(Player player, GameHistoryFilter filter) {
        GameHistoryQuery query = GameHistoryQuery.forPlayer(player.getId(), filter);
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(query.countSql())) {
            bind(statement, query.parameters());
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to count filtered game history", exp);
        }
    }

    @Override
    public List<String> getGameHistoryFormats(Player player) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(GameHistoryQuery.formatsSql())) {
            statement.setInt(1, player.getId());
            statement.setInt(2, player.getId());
            return readStrings(statement);
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get game history formats", exp);
        }
    }

    @Override
    public List<String> getGameHistoryEvents(Player player, int limit) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(GameHistoryQuery.eventsSql())) {
            statement.setInt(1, player.getId());
            statement.setInt(2, player.getId());
            statement.setInt(3, limit);
            return readStrings(statement);
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get game history events", exp);
        }
    }

    private static int bind(PreparedStatement statement, List<Object> parameters) throws SQLException {
        int index = 1;
        for (Object parameter : parameters) {
            if (parameter instanceof Long)
                statement.setLong(index++, (Long) parameter);
            else if (parameter instanceof Integer)
                statement.setInt(index++, (Integer) parameter);
            else
                statement.setString(index++, String.valueOf(parameter));
        }
        return index;
    }

    private static List<String> readStrings(PreparedStatement statement) throws SQLException {
        try (ResultSet rs = statement.executeQuery()) {
            List<String> result = new ArrayList<>();
            while (rs.next())
                result.add(rs.getString(1));
            return result;
        }
    }

    public List<LeagueDecklistEntry> getLeagueDecklists(String leagueId) {
        try {
            try (Connection connection = open()) {
                try (PreparedStatement statement = connection.prepareStatement(
                        "select tournament, start_date, case when winner_side = 'Dark' then winner when winner_side = 'Light' then loser else 'ERROR (game somehow ended without a winner)' end as Player " +
                                ",'Dark' as Side,dark_deck_string as DeckPlayed " +
                                "from game_history " +
                                "where lower(win_reason) not like '%cancel%' and league_type = ? " +
                                "union all " +
                                "select tournament, start_date, case when winner_side = 'Light' then winner when winner_side = 'Dark' then loser else 'ERROR (game somehow ended without a winner)' end as Player " +
                                ",'Light' as Side,light_deck_string as DeckPlayed " +
                                "from game_history " +
                                "where lower(win_reason) not like '%cancel%' and league_type = ? ")) {
                    statement.setString(1, leagueId);
                    statement.setString(2, leagueId);
                    try (ResultSet rs = statement.executeQuery()) {
                        List<LeagueDecklistEntry> result = new LinkedList<>();
                        while (rs.next()) {
                            String leagueName = rs.getString(1);
                            Date startDate = new Date(rs.getLong(2));
                            String player = rs.getString(3);
                            String side = rs.getString(4);
                            String deck = rs.getString(5);

                            LeagueDecklistEntry entry = new LeagueDecklistEntry(leagueName, startDate, player, side,
                                    deck);
                            result.add(entry);
                        }
                        return result;
                    }
                }
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to get league decklists", exp);
        }
    }

    @Override
    public StoredLeagueGame getStoredGame(int id) {
        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, winner, loser, winner_id, loser_id, win_recording_id, lose_recording_id, "
                             + "winner_deck_name, loser_deck_name, dark_deck_string, light_deck_string, winner_side "
                             + "FROM game_history WHERE id=?")) {
            statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next())
                    return null;
                int winnerId = results.getInt("winner_id");
                Integer winner = results.wasNull() ? null : winnerId;
                int loserId = results.getInt("loser_id");
                Integer loser = results.wasNull() ? null : loserId;
                return new StoredLeagueGame(
                        results.getInt("id"),
                        results.getString("winner"),
                        results.getString("loser"),
                        winner,
                        loser,
                        results.getString("win_recording_id"),
                        results.getString("lose_recording_id"),
                        results.getString("winner_deck_name"),
                        results.getString("loser_deck_name"),
                        results.getString("dark_deck_string"),
                        results.getString("light_deck_string"),
                        results.getString("winner_side"));
            }
        } catch (SQLException exp) {
            throw new RuntimeException("Unable to read game " + id, exp);
        }
    }
}
