package com.gempukku.swccgo.db;

import org.apache.commons.dbcp2.BasicDataSource;
import org.junit.Assume;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/** The notices and who played with whom, in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbNoticeDAOTests {
    private static final int BILL = 1900000021, LEIA = 1900000022, HAN = 1900000023, MAIN = 1900000024;
    private static final String PEOPLE = "(" + BILL + "," + LEIA + "," + HAN + "," + MAIN + ")";

    private static String script() throws Exception {
        Path script = Path.of("db-scripts", "update_add_feedback.sql");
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

    private static String game(int winner, String winnersReplay, Integer loser, String losersReplay, int end) {
        return "INSERT INTO game_history (winner, loser, win_reason, lose_reason, win_recording_id, lose_recording_id, start_date, end_date, format_name, league_type,"
                + " sealed_league_type, winner_id, loser_id) VALUES ('w', 'l', 'x', 'nt-test', '" + winnersReplay + "', " + (losersReplay == null ? "NULL" : "'" + losersReplay + "'")
                + ", 1, " + end + ", 'Open', '', '', " + winner + ", " + loser + ")";
    }

    private static List<String> partners(DbNoticeDAO notices, int account) {
        return notices.partners(account, 20).stream().map(p -> p.game() + " " + p.player()).toList();
    }

    @Test
    public void ThanksAreForAGameThatBothFinishedAndFollowTheAccounts() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            DbAccess access = new DbAccess(source);
            DbNoticeDAO notices = new DbNoticeDAO(access);
            // what the running server adds to its database by itself
            new DbPlayerGameSettingsDAO(access).load(BILL);
            run(source, "ALTER TABLE game_history ADD COLUMN IF NOT EXISTS game_setup TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL");
            String[] clean = {"DELETE FROM big_game_player WHERE game_id = 'nt-big'", "DELETE FROM big_game WHERE game_id = 'nt-big'",
                    "DELETE FROM game_history WHERE lose_reason = 'nt-test'", "DELETE FROM player WHERE id IN " + PEOPLE};
            run(source, clean);
            run(source, "DROP TABLE IF EXISTS player_notice",
                    "INSERT INTO player (id, name, password, type) VALUES (" + BILL + ",'NtBill','x','u'),(" + LEIA + ",'NtLeia','x','u'),(" + HAN + ",'NtHan','x','u'),(" + MAIN + ",'NtMain','x','u')",
                    game(BILL, "b1", LEIA, "l1", 1000), game(LEIA, "l2", BILL, "b2", 2000), game(BILL, "b3", null, null, 4000), game(BILL, "b4", MAIN, "m4", 500));
            new DbBigGameDAO(access).add(new BigGameDAO.Game("nt-big", "ffa3", "Open", "Casual", new Date(1), new Date(3000), null, List.of(
                    new BigGameDAO.Seat(0, "NtBill", BILL, 0, 2, "Dark", "Deck", false, "Conceded", "b5"),
                    new BigGameDAO.Seat(1, "NtHan", HAN, 1, 1, "Light", "Deck", false, null, "h5"),
                    new BigGameDAO.Seat(2, "~OzzelBot", null, 2, 3, "Dark", null, true, "Conceded", null))));
            try {
                //test1: without the table there is no place for notices, and closing an account works; the script may run twice
                assertFalse(notices.isAvailable());
                DbPlayerDAO players = new DbPlayerDAO(access);
                for (int i = 0; i < 2; i++)
                    run(source, script().split(";"));
                assertTrue(notices.isAvailable());
                //test2: whom one played with, the latest first, by the own replay; no bots and no guests
                assertEquals(List.of("b5 NtHan", "b2 NtLeia", "b1 NtLeia", "b4 NtMain"), partners(notices, BILL));
                assertEquals(List.of("l2 NtBill", "l1 NtBill"), partners(notices, LEIA));
                assertEquals(1, notices.partners(BILL, 1).size());
                assertTrue(notices.playedTogether(BILL, "b1", LEIA));
                assertTrue(notices.playedTogether(BILL, "b5", HAN));
                assertFalse("another player's replay", notices.playedTogether(BILL, "l1", LEIA));
                assertFalse("somebody else", notices.playedTogether(BILL, "b1", HAN));
                assertFalse("nobody with an account", notices.playedTogether(BILL, "b3", LEIA));
                //test3: once for each game, and then not offered again
                assertTrue(notices.addThanks(BILL, LEIA, "b1", "sport", new Date(10)));
                assertFalse(notices.addThanks(BILL, LEIA, "b1", "deck", new Date(11)));
                assertTrue(notices.addThanks(BILL, LEIA, "b2", "deck", new Date(12)));
                assertTrue(notices.addThanks(BILL, HAN, "b5", "game", new Date(13)));
                assertTrue(notices.addThanks(BILL, MAIN, "b4", "game", new Date(14)));
                assertTrue(notices.addThanks(LEIA, BILL, "l1", "learn", new Date(15)));
                assertEquals(List.of(), partners(notices, BILL));
                //test4: read
                assertEquals(2, notices.countUnseen(LEIA));
                assertEquals(List.of("thanks NtBill deck false", "thanks NtBill sport false"), notices.to(LEIA, 9).stream().map(n -> n.kind() + " " + n.from() + " " + n.words() + " " + n.seen()).toList());
                notices.setSeen(LEIA);
                assertEquals(0, notices.countUnseen(LEIA));
                //test4b: that a report is fixed is told once; it has no sender
                assertTrue(notices.addFixed(HAN, 7, "Luke: too strong", new Date(20)));
                assertFalse(notices.addFixed(HAN, 7, "Luke: too strong", new Date(21)));
                assertTrue(notices.addFixed(LEIA, 7, "Luke: too strong", new Date(22)));
                assertEquals("fixed null Luke: too strong", notices.to(HAN, 1).stream().map(n -> n.kind() + " " + n.from() + " " + n.words()).findFirst().orElseThrow());
                assertEquals(2, notices.countUnseen(HAN));
                //test4c: gifts (#2003): once for each thing, and how many since; one that is not paid for after all is not told
                assertTrue(notices.addGift(BILL, HAN, "mat-hoth", "force mat-hoth", new Date(30)));
                assertFalse(notices.addGift(BILL, HAN, "mat-hoth", "game mat-hoth", new Date(31)));
                assertTrue(notices.addGift(BILL, LEIA, "mat-hoth", "game mat-hoth", new Date(40)));
                assertEquals(2, notices.giftsSince(BILL, new Date(30)));
                assertEquals(1, notices.giftsSince(BILL, new Date(31)));
                assertEquals(0, notices.giftsSince(HAN, new Date(0)));
                try {
                    new DbCollectionDAO(access, new com.gempukku.swccgo.collection.CollectionSerializer()).runInTransaction(() -> {
                        assertTrue(notices.addGift(BILL, HAN, "title-moff", "game title-moff", new Date(50)));
                        assertEquals(2, notices.giftsSince(BILL, new Date(31)));
                        throw new IllegalStateException("the collection could not be saved");
                    });
                    fail();
                } catch (IllegalStateException expected) {
                    assertEquals(1, notices.giftsSince(BILL, new Date(31)));
                }
                run(source, "DELETE FROM player_notice WHERE kind = 'gift'");
                notices.addFixed(BILL, 8, "the hall", new Date(23));
                run(source, "DELETE FROM player_notice WHERE kind = 'fixed' AND to_id <> " + BILL);
                //test5: a merged account takes its thanks along; what the two said to each other goes
                assertNull(players.mergePlayer(BILL, MAIN));
                assertEquals(List.of("NtMain", "NtMain"), notices.to(LEIA, 9).stream().map(NoticeDAO.Notice::from).toList());
                assertEquals(List.of("fixed the hall", "thanks learn"), notices.to(MAIN, 9).stream().map(n -> n.kind() + " " + n.words()).toList());
                assertEquals(List.of(), notices.to(BILL, 9));
                //test6: a closed account's thanks go, sent and got
                assertNull(players.erasePlayer(MAIN, "NtClosed"));
                assertEquals(List.of(), notices.to(LEIA, 9));
                assertEquals(List.of(), notices.to(HAN, 9));
                assertEquals(List.of(), notices.to(MAIN, 9));
            } finally {
                run(source, clean);
            }
        }
    }
}
