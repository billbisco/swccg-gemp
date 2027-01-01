package com.gempukku.swccgo.db;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.Player;
import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import static org.junit.Assert.*;

/** Versions, Maybe piles and notes in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbDeckExtrasDAOTests {
    private static final int BILL = 1900000031, LEIA = 1900000032, MAIN = 1900000033;
    private static final String PEOPLE = "(" + BILL + "," + LEIA + "," + MAIN + ")";

    private static String script() throws Exception {
        Path script = Path.of("db-scripts", "update_add_deck_extras.sql");
        if (!Files.exists(script))
            script = Path.of("..").resolve(script);
        StringBuilder sql = new StringBuilder();
        for (String line : Files.readAllLines(script))
            if (!line.startsWith("--"))
                sql.append(line).append('\n');
        return sql.toString();
    }

    private static void run(BasicDataSource source, String... all) throws Exception {
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
            for (String sql : all)
                if (!sql.isBlank())
                    statement.execute(sql);
        }
    }

    private static int count(BasicDataSource source, String table) throws Exception {
        try (Connection connection = source.getConnection(); Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static Player player(int id, String name) {
        return new Player(id, name, "x", "u", null, null, null, null);
    }

    @Test
    public void EachSaveKeepsTheVersionBeforeAndEverythingFollowsTheDeck() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            DbAccess access = new DbAccess(source);
            DbDeckDAO decks = new DbDeckDAO(access, VirtualTableScenario._cardLibrary);
            DbDeckExtrasDAO extras = new DbDeckExtrasDAO(access);
            DbPlayerDAO players = new DbPlayerDAO(access);
            Player bill = player(BILL, "DxBill"), leia = player(LEIA, "DxLeia"), main = player(MAIN, "DxMain");
            new DbPlayerGameSettingsDAO(access).load(BILL);
            run(source, "DROP TABLE IF EXISTS deck_version", "DROP TABLE IF EXISTS deck_extra", "DELETE FROM deck WHERE player_id IN " + PEOPLE, "DELETE FROM player WHERE id IN " + PEOPLE,
                    "ALTER TABLE game_history ADD COLUMN IF NOT EXISTS game_setup TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL",
                    "INSERT INTO player (id, name, password, type) VALUES (" + BILL + ",'DxBill','x','u'),(" + LEIA + ",'DxLeia','x','u'),(" + MAIN + ",'DxMain','x','u')");
            try {
                //test1: without the tables decks are saved as before, and nothing is kept
                assertFalse(extras.isAvailable());
                save(decks, extras, bill, "Mine", "1_2|");
                assertFalse(extras.store(bill, "Mine", "1_5", "x"));
                assertEquals(DeckExtrasDAO.Extras.NONE, extras.get(bill, "Mine"));
                assertEquals(List.of(), extras.versions(bill, "Mine"));
                for (int i = 0; i < 2; i++)
                    run(source, script().split(";"));
                assertTrue(extras.isAvailable());
                //test2: a new deck has no version; the same cards in another order make none; the latest is first
                save(decks, extras, bill, "Mine", "1_2,1_3,1_2|1_4");
                save(decks, extras, bill, "Mine", "1_2,1_2,1_3|1_4");
                save(decks, extras, bill, "Mine", "1_2|1_4");
                List<DeckExtrasDAO.Version> versions = extras.versions(bill, "Mine");
                assertEquals(List.of("1_2,1_2,1_3|1_4", "1_2|"), versions.stream().map(DeckExtrasDAO.Version::contents).toList());
                assertTrue(versions.get(0).saved() <= versions.get(0).replaced() && versions.get(0).id() > versions.get(1).id());
                save(decks, extras, leia, "Mine", "1_3|");
                assertEquals(List.of(), extras.versions(leia, "Mine"));
                //test3: a part that is not sent stays; characters of every kind; a deck that isn't there takes nothing
                assertTrue(extras.store(bill, "Mine", "1_5,1_6", null));
                assertTrue(extras.store(bill, "Mine", null, "vs \ud83d\ude00 'x'"));
                assertEquals(new DeckExtrasDAO.Extras("1_5,1_6", "vs \ud83d\ude00 'x'"), extras.get(bill, "Mine"));
                assertTrue(extras.store(bill, "Mine", "", null));
                assertEquals("", extras.get(bill, "Mine").maybe());
                assertFalse(extras.store(bill, "Not there", "1_5", null));
                assertEquals(DeckExtrasDAO.Extras.NONE, extras.get(leia, "Mine"));
                //test4: they follow a new name, and an account that becomes part of another one
                decks.renameDeck(bill, "Mine", "Better");
                assertEquals(2, extras.versions(bill, "Better").size());
                save(decks, extras, main, "Better", "1_9|");
                assertNull(players.mergePlayer(BILL, MAIN));
                assertEquals(List.of(), extras.versions(main, "Better"));
                String merged = "Better (from #" + BILL + ")";
                assertEquals(2, extras.versions(main, merged).size());
                assertEquals("vs \ud83d\ude00 'x'", extras.get(main, merged).notes());
                //test5: the last ones stay
                for (int i = 0; i < DeckExtrasDAO.VERSIONS + 5; i++)
                    save(decks, extras, main, merged, "1_2" + ",1_3".repeat(i + 1) + "|");
                versions = extras.versions(main, merged);
                assertEquals(DeckExtrasDAO.VERSIONS, versions.size());
                assertEquals("1_2" + ",1_3".repeat(DeckExtrasDAO.VERSIONS + 4) + "|", versions.get(0).contents());
                //test6: a deleted deck and a closed account leave nothing, and nobody else loses anything
                extras.store(leia, "Mine", "1_5", "hers");
                extras.forget(main, merged);
                assertEquals(List.of(), extras.versions(main, merged));
                assertEquals(DeckExtrasDAO.Extras.NONE, extras.get(main, merged));
                extras.store(main, "Better", "1_5", "mine");
                save(decks, extras, main, "Better", "1_3|");
                assertNull(players.erasePlayer(MAIN, "DxClosed"));
                assertEquals("hers", extras.get(leia, "Mine").notes());
                assertEquals(1, count(source, "deck_extra"));
                assertEquals(0, count(source, "deck_version"));
            } finally {
                run(source, "DROP TABLE IF EXISTS deck_version", "DROP TABLE IF EXISTS deck_extra", "DELETE FROM deck WHERE player_id IN " + PEOPLE, "DELETE FROM player WHERE id IN " + PEOPLE);
                run(source, script().split(";"));
            }
        }
    }

    private static void save(DbDeckDAO decks, DbDeckExtrasDAO extras, Player player, String name, String contents) {
        extras.keepVersion(player, name, contents);
        decks.saveDeckForPlayer(player, name, decks.buildDeckFromContents(name, contents));
    }
}
