package com.gempukku.swccgo.db;

import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/** The games for more than two players in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbBigGameDAOTests {
    private static final int BILL = 1900000001, LEIA = 1900000002;

    private static BigGameDAO.Game game(String id, long end) {
        return new BigGameDAO.Game(id, "ffa3", "Open Card Pool", "Casual", new Date(end - 5000), new Date(end), "{\"a\":1}", List.of(
                new BigGameDAO.Seat(0, "Bill", BILL, 0, 2, "Dark", "My deck", false, "Conceded", id + "b"),
                new BigGameDAO.Seat(1, "Leia", LEIA, 1, 3, "Light", null, false, "Life Force depleted", id + "l"),
                new BigGameDAO.Seat(2, "~OzzelBot", null, 2, 1, "Dark", "Bot deck", true, null, null)));
    }

    @Test
    public void GamesComeBackAsTheyWereStored() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            //test1: the script may run on a database that has the tables
            Path script = Path.of("db-scripts/update_add_big_games.sql");
            if (!Files.exists(script))
                script = Path.of("..").resolve(script);
            StringBuilder sql = new StringBuilder();
            for (String line : Files.readAllLines(script))
                if (!line.startsWith("--"))
                    sql.append(line).append('\n');
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                for (String part : sql.toString().split(";"))
                    if (!part.isBlank())
                        statement.execute(part);
            }
            DbBigGameDAO games = new DbBigGameDAO(new DbAccess(source));
            assertTrue(games.isAvailable());
            BigGameDAO.Game older = game("big-test-1", 1_000_000), newer = game("big-test-2", 2_000_000);
            try {
                games.add(older);
                games.add(newer);
                //test2: newest first, page by page, with every seat
                assertEquals(List.of(newer, older), new ArrayList<>(games.gamesOf(BILL, 0, 10)));
                assertEquals(List.of(older), games.gamesOf(LEIA, 1, 1));
                assertEquals(2, games.countOf(LEIA));
                assertEquals(0, games.countOf(1900000003));
                //test3: whose replay it is
                assertEquals(Integer.valueOf(LEIA), games.getRecordingOwnerId("Leia", "big-test-1l"));
                assertNull(games.getRecordingOwnerId("Bill", "big-test-1l"));
                //test4: closing or merging an account finds these games and everybody's replays of them
                DbPlayerDAO players = new DbPlayerDAO(new DbAccess(source));
                assertEquals(2, players.gamesOf(BILL));
                assertEquals(4, players.replaysOf(BILL).size());
            } finally {
                try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                    statement.execute("DELETE FROM big_game_player WHERE game_id LIKE 'big-test-%'");
                    statement.execute("DELETE FROM big_game WHERE game_id LIKE 'big-test-%'");
                }
            }
        }
    }
}
