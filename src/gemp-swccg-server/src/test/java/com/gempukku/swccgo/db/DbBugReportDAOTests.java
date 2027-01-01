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

/** The reports in a real MariaDB. Only with -Dgemp.test.dbUrl, as DbGameSaveDAOTests. */
public class DbBugReportDAOTests {
    private static final int BILL = 1900000011, LEIA = 1900000012, MAIN = 1900000013, NOBODY = 0;

    private static BugReportDAO.Report report(String game, Integer reporter, List<Integer> accounts) {
        return new BugReportDAO.Report(0, new Date(5000), true, reporter, null, game, "Open", "words", "log", "[]", List.of(), accounts);
    }

    private static String script(String name) throws Exception {
        Path script = Path.of("db-scripts", name);
        if (!Files.exists(script))
            script = Path.of("..").resolve(script);
        StringBuilder sql = new StringBuilder();
        for (String line : Files.readAllLines(script))
            if (!line.startsWith("--"))
                sql.append(line).append('\n');
        return sql.toString();
    }

    @Test
    public void ReportsAreStoredChangedMergedAndErased() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            String sql = script("update_add_bug_reports.sql"), players = script("update_add_player_reports.sql");
            DbBugReportDAO reports = new DbBugReportDAO(new DbAccess(source));
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                //test1: the script may run twice
                for (int i = 0; i < 2; i++)
                    statement.execute(sql.replace(";", ""));
                assertTrue(reports.isAvailable());
                statement.execute("ALTER TABLE bug_report DROP COLUMN IF EXISTS reported_id, DROP COLUMN IF EXISTS reason, DROP COLUMN IF EXISTS games");
                statement.execute("DROP TABLE IF EXISTS report_blocked");
                statement.execute("ALTER TABLE bug_report DROP COLUMN IF EXISTS kind, DROP COLUMN IF EXISTS may_quote, DROP COLUMN IF EXISTS moment, DROP COLUMN IF EXISTS card_id");
                try {
                    //test2: newest first, as stored; a guest has no account
                    int before = reports.countOfKind("broken", true, null);
                    long first = reports.add(report("bug-test-1", BILL, List.of(BILL, LEIA)));
                    long guest = reports.add(report("bug-test-1", null, List.of(LEIA)));
                    assertEquals(before + 2, reports.countOfKind("broken", true, null));
                    List<BugReportDAO.Report> two = reports.ofKind("broken", true, null, 0, 2);
                    assertEquals(List.of(guest, first), two.stream().map(BugReportDAO.Report::id).toList());
                    assertNull(two.get(0).reporterId());
                    assertEquals(List.of(BILL, LEIA), two.get(1).accounts());
                    assertEquals(List.of(), two.get(1).replays());
                    //test3: the replays of the game, and done and open again
                    reports.setReplays("bug-test-1", List.of("1$a", "2$b"));
                    assertEquals(List.of("1$a", "2$b"), reports.ofKind("broken", true, null, 0, 1).get(0).replays());
                    // a guest's seat has a space in its name, which also separates replays
                    List<String> guests = List.of("Light Side$reported-a", "~OzzelBot$reported-b");
                    reports.setReplays("bug-test-1", guests);
                    assertEquals(guests, reports.ofKind("broken", true, null, 0, 1).get(0).replays());
                    assertEquals(guests, reports.replaysOf("bug-test-1"));
                    assertEquals(List.of(), reports.replaysOf("bug-test-none"));
                    assertTrue(reports.hasReplay("Light Side$reported-a") && reports.hasReplay("~OzzelBot$reported-b"));
                    assertFalse(reports.hasReplay("Light Side$reported-") || reports.hasReplay("Side$reported-a"));
                    assertEquals(1, reports.setOpen(List.of(first), false, NOBODY));
                    assertEquals(first, reports.ofKind("broken", false, null, 0, 1).get(0).id());
                    assertEquals(1, reports.setOpen(List.of(first), true, NOBODY));
                    //test4: a merged account's reports belong to the other one
                    DbBugReportDAO.merge(connection, BILL, MAIN);
                    assertEquals(Integer.valueOf(MAIN), reports.ofKind("broken", true, null, 1, 1).get(0).reporterId());
                    assertEquals(List.of(MAIN, LEIA), reports.ofKind("broken", true, null, 1, 1).get(0).accounts());
                    //test5: a closed account's own reports go; others' lose what shows the name
                    DbBugReportDAO.erase(connection, MAIN);
                    assertEquals(before + 1, reports.countOfKind("broken", true, null));
                    DbBugReportDAO.erase(connection, LEIA);
                    BugReportDAO.Report left = reports.ofKind("broken", true, null, 0, 1).get(0);
                    assertEquals("words", left.note());
                    assertNull(left.log());
                    assertNull(left.decks());
                    //test6: without the columns the above works and no player can be reported; they come without a restart, twice
                    assertFalse(reports.takesPlayerReports());
                    assertFalse(reports.isBlocked(BILL));
                    for (int i = 0; i < 2; i++)
                        for (String one : players.split(";"))
                            if (!one.isBlank())
                                statement.execute(one);
                    assertTrue(reports.takesPlayerReports());
                    statement.execute("INSERT INTO player (id, name, password, type) VALUES (" + BILL + ", 'rp-Bill', 'x', 'u'), (" + LEIA + ", 'rp-Leia', 'x', 'u'), ("
                            + MAIN + ", 'rp-Main', 'x', 'u')");
                    ReportsAboutPlayers(reports, connection);
                    Feedback(reports, connection, statement);
                } finally {
                    if (reports.takesPlayerReports()) {
                        statement.execute("DELETE FROM bug_report WHERE reported_id IN (" + LEIA + ", " + MAIN + ")");
                        statement.execute("DELETE FROM report_blocked WHERE player_id IN (" + BILL + ", " + LEIA + ", " + MAIN + ")");
                    }
                    statement.execute("DELETE FROM player WHERE id IN (" + BILL + ", " + LEIA + ", " + MAIN + ")");
                    statement.execute("DELETE FROM bug_report WHERE game_id LIKE 'bug-test-%'");
                }
            }
        }
    }

    private void Feedback(DbBugReportDAO reports, Connection connection, Statement statement) throws Exception {
        //test14: without its columns a moment is left out, and there are no other kinds; they come without a restart, twice
        assertFalse(reports.takesFeedback());
        assertEquals(0, reports.countOfKind("like", true, null));
        String moment = "{\"after\":2,\"line\":\"Leia hits\",\"turn\":\"Start of Leia's turn #1\"}";
        BugReportDAO.Report about = new BugReportDAO.Report(0, new Date(1), true, BILL, null, "bug-test-3", null, "off", null, null, List.of(), List.of(BILL, LEIA), moment, "7_12");
        long old = reports.add(about);
        for (int i = 0; i < 2; i++)
            for (String one : script("update_add_feedback.sql").split(";"))
                if (!one.isBlank())
                    statement.execute(one);
        assertTrue(reports.takesFeedback());
        //test15: each kind for itself
        int broken = reports.countOfKind("broken", true, null), likes = reports.countOfKind("like", true, null);
        long like = reports.add(BugReportDAO.Report.feedback(new Date(2), "like", BILL, "nice", true, null));
        long idea = reports.add(BugReportDAO.Report.feedback(new Date(3), "idea", null, "music", false, null));
        long outside = reports.add(BugReportDAO.Report.feedback(new Date(4), "broken", BILL, "the hall", false, null));
        long inGame = reports.add(about);
        assertEquals(broken + 2, reports.countOfKind("broken", true, null));
        assertEquals(likes + 1, reports.countOfKind("like", true, null));
        BugReportDAO.Report stored = reports.ofKind("like", true, "rp-bill", 0, 5).get(0);
        assertEquals(List.of(like, "nice", "like", true), List.of(stored.id(), stored.note(), stored.kind(), stored.mayQuote()));
        assertEquals(idea, reports.ofKind("idea", true, null, 0, 1).get(0).id());
        List<BugReportDAO.Report> latest = reports.ofKind("broken", true, null, 0, 3);
        assertEquals(List.of(inGame, outside, old), latest.stream().map(BugReportDAO.Report::id).toList());
        assertEquals(moment, latest.get(0).moment());
        assertNull(latest.get(2).moment());
        //test16: the moment is a line of the log, which can name a player: it goes with a closed account, the words stay
        DbBugReportDAO.erase(connection, LEIA);
        latest = reports.ofKind("broken", true, null, 0, 1);
        assertNull(latest.get(0).moment());
        assertEquals("off", latest.get(0).note());
        //test17: a card is known while a report about it is open; reports by their numbers, and all of a kind
        assertTrue(reports.isCardReported("7_12"));
        assertFalse(reports.isCardReported("7_1"));
        assertEquals("7_12", reports.find(List.of(inGame, 0L), NOBODY).get(0).cardId());
        assertNull(reports.find(List.of(outside), NOBODY).get(0).cardId());
        assertEquals(1, reports.setOpen(List.of(inGame), false, NOBODY));
        assertFalse(reports.isCardReported("7_12"));
        assertEquals(List.of(inGame, outside, old), reports.all("broken", 3, NOBODY).stream().map(BugReportDAO.Report::id).toList());
        assertEquals(like, reports.all("like", 1, NOBODY).get(0).id());
        long about2 = reports.add(BugReportDAO.Report.player(new Date(5), BILL, LEIA, "abuse", "rude", List.of()));
        assertEquals(about2, reports.all(null, 1, NOBODY).get(0).id());
        assertFalse(reports.all(null, 9, LEIA).stream().anyMatch(r -> r.id() == about2));
        assertEquals(List.of(), reports.find(List.of(about2), LEIA));
        assertEquals(List.of(about2), reports.delete(List.of(about2), NOBODY));
        //test18: done and deleted like the others
        assertEquals(1, reports.setOpen(List.of(idea), false, NOBODY));
        assertEquals(idea, reports.ofKind("idea", false, null, 0, 1).get(0).id());
        assertEquals(5, reports.delete(List.of(old, like, idea, outside, inGame), NOBODY).size());
    }

    private static List<Long> ids(DbBugReportDAO reports, int player, BugReportDAO.Filter filter, int reader) {
        return reports.aboutPlayer(player, true, filter, 100, reader).stream().map(BugReportDAO.Report::id).toList();
    }

    private void ReportsAboutPlayers(DbBugReportDAO reports, Connection connection) throws Exception {
        BugReportDAO.Filter all = BugReportDAO.Filter.ALL;
        int problems = reports.countOfKind("broken", true, null), players = reports.countReportedPlayers(true, all, NOBODY);
        long rude = reports.add(BugReportDAO.Report.player(new Date(5000), BILL, LEIA, "abuse", "rude", List.of("1")));
        long other = reports.add(BugReportDAO.Report.player(new Date(6000), LEIA, MAIN, "cheating", "cheats", List.of()));
        long slow = reports.add(BugReportDAO.Report.player(new Date(7000), MAIN, LEIA, "stalling", "slow", List.of("12")));
        long problem = reports.add(report("bug-test-2", BILL, List.of(BILL, LEIA)));
        //test7: by player, the newest first; a problem in a game is not among them, nor they among the problems
        assertEquals(problems + 1, reports.countOfKind("broken", true, null));
        assertEquals(problem, reports.ofKind("broken", true, "P-BILL", 0, 1).get(0).id());
        assertEquals(1, reports.countOfKind("broken", true, "rp-bill"));
        assertEquals(players + 2, reports.countReportedPlayers(true, all, NOBODY));
        assertEquals(List.of(LEIA, MAIN), reports.reportedPlayers(true, all, 0, 2, NOBODY));
        assertEquals(List.of(MAIN), reports.reportedPlayers(true, all, 1, 1, NOBODY));
        assertEquals(List.of(slow, rude), ids(reports, LEIA, all, NOBODY));
        BugReportDAO.Report stored = reports.aboutPlayer(LEIA, true, all, 100, NOBODY).get(1);
        assertEquals(List.of("rp-Leia", "rp-Bill", "rude", List.of("abuse"), List.of("1")),
                List.of(stored.reported(), stored.reporter(), stored.note(), stored.reasons(), stored.games()));
        //test8: the filters, alone and together; what an admin types is no pattern
        assertEquals(List.of(rude), ids(reports, LEIA, new BugReportDAO.Filter(null, "BILL", null), NOBODY));
        assertEquals(List.of(slow), ids(reports, LEIA, new BugReportDAO.Filter("rp-l", null, "stalling"), NOBODY));
        assertEquals(List.of(MAIN), reports.reportedPlayers(true, new BugReportDAO.Filter("rp-main", null, null), 0, 9, NOBODY));
        assertEquals(0, reports.countReportedPlayers(true, new BugReportDAO.Filter("rp%", null, null), NOBODY));
        //test9: an admin neither finds nor changes nor deletes a report about themselves
        assertEquals(List.of(MAIN), reports.reportedPlayers(true, all, 0, 1, LEIA));
        assertEquals(players + 1, reports.countReportedPlayers(true, all, LEIA));
        assertEquals(List.of(problem), reports.sentBy(BILL, LEIA));
        assertEquals(0, reports.setOpen(List.of(rude), false, LEIA));
        assertEquals(List.of(other), reports.delete(List.of(rude, other), LEIA));
        //test10: words are added and open it again; each game brings its replays, once
        assertNull(reports.findPlayerReport(BILL, LEIA, new Date(5000)));
        assertEquals(rude, reports.findPlayerReport(BILL, LEIA, new Date(4999)).id());
        assertEquals(1, reports.countPlayerReports(BILL, new Date(4999)));
        assertEquals(1, reports.setOpen(List.of(rude), false, NOBODY));
        assertEquals("one that is done already counts", 1, reports.setOpen(List.of(rude), false, NOBODY));
        assertTrue(reports.changePlayerReport(rude, "rude\n\nagain", List.of("abuse", "name"), List.of("1", "3")));
        assertFalse(reports.changePlayerReport(other, "x", List.of("abuse"), List.of()));
        for (int i = 0; i < 2; i++)
            reports.setReplays("1", List.of("5$a", "6$b"));
        reports.setReplays("3", List.of("5$c"));
        stored = reports.aboutPlayer(LEIA, true, new BugReportDAO.Filter(null, null, "name"), 100, NOBODY).get(0);
        assertEquals(List.of("5$a", "6$b", "5$c"), stored.replays());
        assertEquals("game 12 is not game 1", List.of(), reports.aboutPlayer(LEIA, true, all, 1, NOBODY).get(0).replays());
        //test11: stopped, twice, and merged: the other account is stopped too, and has the reports; the merged one is gone from the list
        reports.setBlocked(BILL, true, new Date(1));
        reports.setBlocked(BILL, true, new Date(2));
        assertTrue(reports.isBlocked(BILL));
        assertEquals("rp-Bill", reports.blocked().stream().filter(one -> one.id() == BILL).findFirst().orElseThrow().name());
        DbBugReportDAO.merge(connection, BILL, MAIN);
        assertFalse(reports.isBlocked(BILL));
        assertTrue(reports.isBlocked(MAIN));
        assertEquals(List.of(problem, slow, rude), reports.sentBy(MAIN, NOBODY));
        //test12: a stopped account into a stopped one; then allowed again
        reports.setBlocked(LEIA, true, new Date(3));
        DbBugReportDAO.merge(connection, LEIA, MAIN);
        assertTrue(reports.isBlocked(MAIN));
        assertFalse(reports.isBlocked(LEIA));
        assertEquals(List.of(slow, rude), ids(reports, MAIN, all, NOBODY));
        reports.setBlocked(MAIN, false, null);
        assertFalse(reports.isBlocked(MAIN));
        //test13: a deleted report is gone, and closing its sender does not mind; the closed account leaves the list of the stopped
        assertEquals(List.of(slow), reports.delete(List.of(slow), NOBODY));
        long left = reports.add(BugReportDAO.Report.player(new Date(8000), BILL, MAIN, "other", "stays", List.of()));
        reports.setBlocked(MAIN, true, new Date(4));
        DbBugReportDAO.erase(connection, MAIN);
        assertFalse(reports.isBlocked(MAIN));
        assertEquals(List.of(), reports.sentBy(MAIN, NOBODY));
        assertEquals("the words of others about it stay", List.of(left), ids(reports, MAIN, all, NOBODY));
        assertEquals(problems, reports.countOfKind("broken", true, null));
    }
}
