package com.gempukku.swccgo.db;

import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.Assert.*;

/** Stored tournaments in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbPlayerTournamentDAOTests {
    @Test
    public void StatesAreStoredReplacedAndDeleted() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            Path script = Path.of("db-scripts/update_add_player_tournaments.sql");
            if (!Files.exists(script))
                script = Path.of("..").resolve(script);
            StringBuilder sql = new StringBuilder();
            for (String line : Files.readAllLines(script))
                if (!line.startsWith("--"))
                    sql.append(line).append('\n');
            DbPlayerTournamentDAO dao = new DbPlayerTournamentDAO(new DbAccess(source));
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                for (int i = 0; i < 2; i++) // the script may run twice
                    statement.execute(sql.toString().replace(";", ""));
            }
            assertTrue(dao.isAvailable());
            String big = "{\"players\":\"" + "x".repeat(300_000) + "\"}"; // more than a TEXT column holds
            try {
                dao.save("test-ptq-1", "{}");
                dao.save("test-ptq-2", "{\"a\":1}");
                dao.save("test-ptq-1", big);
                assertEquals(big, dao.loadAll().get("test-ptq-1"));
                assertEquals("{\"a\":1}", dao.loadAll().get("test-ptq-2"));
            } finally {
                dao.delete("test-ptq-1");
                dao.delete("test-ptq-2");
            }
            assertFalse(dao.loadAll().containsKey("test-ptq-1"));
        }
    }
}
