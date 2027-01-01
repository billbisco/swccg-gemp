package com.gempukku.swccgo.events;

import com.gempukku.swccgo.db.DbAccess;
import com.gempukku.swccgo.db.DbPlayerTournamentDAO;
import com.gempukku.swccgo.db.DbTournamentDAO;
import com.gempukku.swccgo.db.DbTournamentMatchDAO;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** The page of an event in a real MariaDB with all tables. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. It leaves nothing behind. */
public class DbEventPageDAOTests {
    private static final String CUP = "event-page-test", NAME = "Event page test";
    private BasicDataSource _ds;
    private DbEventPageDAO _dao;

    @BeforeEach
    public void connect() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        assumeTrue(url != null && !url.isEmpty());
        _ds = new BasicDataSource();
        _ds.setUrl(url);
        _ds.setUsername(System.getProperty("gemp.test.dbUser", "root"));
        _ds.setPassword(System.getProperty("gemp.test.dbPassword", ""));
        _dao = new DbEventPageDAO(new DbAccess(_ds));
        // twice: it can be run again
        for (int i = 0; i < 2; i++)
            for (String sql : Files.readString(Path.of("../db-scripts/update_event_page_indexes.sql")).replaceAll("(?m)^--.*$", "").split(";"))
                if (!sql.isBlank())
                    run(sql);
        clean();
    }

    @AfterEach
    public void clean() throws Exception {
        if (_ds == null)
            return;
        run("DELETE FROM tournament WHERE tournament_id LIKE '" + CUP + "%'");
        run("DELETE FROM tournament_match WHERE tournament_id = '" + CUP + "'");
        run("DELETE FROM tournament_player WHERE tournament_id = '" + CUP + "'");
        run("DELETE FROM game_history WHERE tournament LIKE '" + NAME + "%'");
        run("DELETE FROM player_tournament WHERE tournament_id LIKE '%" + CUP + "%'");
        run("DELETE FROM player WHERE name = 'EventPageNew'");
    }

    private void run(String sql) throws Exception {
        try (Connection connection = _ds.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private int game(String winner, String loser, String winnerId, String reason, String tournament, String league, long start) throws Exception {
        try (Connection connection = _ds.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("INSERT INTO game_history (winner, loser, win_reason, lose_reason, win_recording_id, lose_recording_id, start_date, end_date, tournament, league_type, sealed_league_type, winner_side, winner_id)"
                    + " VALUES ('" + winner + "', '" + loser + "', '" + reason + "', 'x', 'w1', 'l1', " + start + ", " + (start + 5) + ", '" + tournament + "', '" + league + "', '', 'Dark', " + winnerId + ")", Statement.RETURN_GENERATED_KEYS);
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    @Test
    public void ItReadsTheGamesOfOneEvent() throws Exception {
        run("INSERT INTO player (name, password, type) VALUES ('EventPageNew', 'x', 'u')");
        int first = game("OldName", "Luke", "(SELECT id FROM player WHERE name = 'EventPageNew')", "Opponent conceded", NAME, "", 1000);
        game("Luke", "Han", "NULL", "Game cancelled due to error", NAME, "", 1001);
        game("Luke", "Han", "NULL", "Opponent conceded", NAME, "", 99_000);
        game("Luke", "Han", "NULL", "Opponent conceded", NAME + " 2", "", 1002);
        game("Luke", "Han", "NULL", "Opponent conceded", NAME, "event-page-league", 1003);
        List<EventPageDAO.Game> games = _dao.tournamentGames(NAME, 500, 50_000);
        assertEquals(1, games.size(), games.toString());
        assertEquals("EventPageNew", games.get(0).winner()); // the name of today
        assertEquals("Luke", games.get(0).loser());
        assertEquals(1005, games.get(0).end());
        assertEquals(1, _dao.leagueGames("event-page-league").size());
        assertEquals(0, _dao.leagueGames("").size()); // not every game without a league
        List<EventPageDAO.LeagueGame> byId = _dao.gamesById(List.of(first));
        assertEquals("w1", byId.get(0).winnerRecording());
        assertEquals(0, _dao.gamesById(List.of()).size());
    }

    @Test
    public void AResultIsOnlyThatOfItsRound() throws Exception {
        run("INSERT INTO tournament_match (tournament_id, round, player_one, player_two) VALUES ('" + CUP + "', 1, 'Leia', 'Luke'), ('" + CUP + "', 2, 'Leia', 'Han'), ('" + CUP + "', 2, 'Luke', 'bye')");
        run("INSERT INTO tournament_player (tournament_id, player, deck_name, deck, dropped) VALUES ('" + CUP + "', 'Leia', 'd', 'x', '0'), ('" + CUP + "', 'Han', '', '', '1')");
        DbTournamentMatchDAO matches = new DbTournamentMatchDAO(new DbAccess(_ds));
        matches.setMatchResult(CUP, 1, "Luke");
        matches.setMatchResult(CUP, 2, "Leia");
        List<EventPageDAO.Match> found = _dao.matches(CUP);
        assertEquals(List.of("Luke", "Leia"), List.of(found.get(0).winner(), found.get(1).winner()));
        assertNull(found.get(2).playerTwo());
        List<EventPageDAO.Entrant> entrants = _dao.entrants(CUP);
        assertTrue(entrants.get(0).deck() && !entrants.get(0).dropped());
        assertTrue(!entrants.get(1).deck() && entrants.get(1).dropped());
    }

    /** A server reads these when it starts. */
    @Test
    public void ARunningAndAFinishedTournamentCanBeRead() throws Exception {
        for (String stage : List.of("PLAYING_GAMES", "FINISHED"))
            run("INSERT INTO tournament (tournament_id, start, name, format, collection, stage, pairing, round, prizes) VALUES ('" + CUP + "-" + stage + "', 5000, 'x', 'open', 'default:All cards', '" + stage + "', 'swiss', 1, 'none')");
        DbTournamentDAO dao = new DbTournamentDAO(new DbAccess(_ds));
        assertTrue(dao.getUnfinishedTournaments().stream().anyMatch(one -> one.getTournamentId().equals(CUP + "-PLAYING_GAMES") && one.getStartTime() == 5000));
        assertTrue(dao.getFinishedTournamentsSince(4000).stream().anyMatch(one -> one.getTournamentId().equals(CUP + "-FINISHED") && one.getStartTime() == 5000));
    }

    @Test
    public void ResultsOfPlayerMadeTournamentsStandApart() {
        DbPlayerTournamentDAO dao = new DbPlayerTournamentDAO(new DbAccess(_ds));
        dao.save(CUP, "running");
        dao.save("done:" + CUP, "over");
        assertEquals("running", dao.loadAll().get(CUP));
        assertFalse(dao.loadAll().containsKey("done:" + CUP));
        assertEquals("over", dao.result(CUP));
        assertNull(dao.result(CUP + "-other"));
        long now = System.currentTimeMillis();
        assertTrue(dao.resultsBetween(now - 60_000, now + 60_000).contains("over"));
        assertFalse(dao.resultsBetween(now + 60_000, now + 120_000).contains("over"));
        assertTrue(dao.resultDays().contains(now / 86_400_000));
    }

    /** The whole of game_history is never read. */
    @Test
    public void EveryQueryGoesByAnIndex() throws Exception {
        for (int i = 0; i < 300; i++)
            game("A", "B", "NULL", "x", NAME + (i % 60), i % 2 == 0 ? "" : "event-page-" + i % 50, 1000 + i);
        run("ANALYZE TABLE game_history");
        assertEquals("game_history_tournament", index(DbEventPageDAO.TOURNAMENT_GAMES, NAME + "1", 0L, 5000L));
        assertEquals("game_history_league", index(DbEventPageDAO.LEAGUE_GAMES, "event-page-1"));
    }

    private String index(String sql, Object... values) throws Exception {
        try (Connection connection = _ds.getConnection(); PreparedStatement statement = connection.prepareStatement("EXPLAIN " + sql)) {
            for (int i = 0; i < values.length; i++)
                statement.setObject(i + 1, values[i]);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next())
                    if ("g".equals(rs.getString("table")))
                        return rs.getString("key");
            }
        }
        return null;
    }
}
