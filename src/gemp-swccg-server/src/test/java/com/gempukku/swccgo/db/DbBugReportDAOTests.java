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
    private static final int BILL = 1900000011, LEIA = 1900000012, MAIN = 1900000013;

    private static BugReportDAO.Report report(String game, Integer reporter, List<Integer> accounts) {
        return new BugReportDAO.Report(0, new Date(5000), true, reporter, null, game, "Open", "words", "log", "[]", List.of(), accounts);
    }

    @Test
    public void ReportsAreStoredChangedMergedAndErased() throws Exception {
        String url = System.getProperty("gemp.test.dbUrl");
        Assume.assumeTrue("no database given", url != null && !url.isEmpty());
        try (BasicDataSource source = new BasicDataSource()) {
            source.setUrl(url);
            source.setUsername(System.getProperty("gemp.test.dbUser", "root"));
            source.setPassword(System.getProperty("gemp.test.dbPassword", ""));
            Path script = Path.of("db-scripts/update_add_bug_reports.sql");
            if (!Files.exists(script))
                script = Path.of("..").resolve(script);
            StringBuilder sql = new StringBuilder();
            for (String line : Files.readAllLines(script))
                if (!line.startsWith("--"))
                    sql.append(line).append('\n');
            DbBugReportDAO reports = new DbBugReportDAO(new DbAccess(source));
            try (Connection connection = source.getConnection(); Statement statement = connection.createStatement()) {
                //test1: the script may run twice
                for (int i = 0; i < 2; i++)
                    statement.execute(sql.toString().replace(";", ""));
                assertTrue(reports.isAvailable());
                try {
                    //test2: newest first, as stored; a guest has no account
                    int before = reports.count(true);
                    long first = reports.add(report("bug-test-1", BILL, List.of(BILL, LEIA)));
                    long guest = reports.add(report("bug-test-1", null, List.of(LEIA)));
                    assertEquals(before + 2, reports.count(true));
                    List<BugReportDAO.Report> two = reports.list(true, 0, 2);
                    assertEquals(List.of(guest, first), two.stream().map(BugReportDAO.Report::id).toList());
                    assertNull(two.get(0).reporterId());
                    assertEquals(List.of(BILL, LEIA), two.get(1).accounts());
                    assertEquals(List.of(), two.get(1).replays());
                    //test3: the replays of the game, and done and open again
                    reports.setReplays("bug-test-1", List.of("1$a", "2$b"));
                    assertEquals(List.of("1$a", "2$b"), reports.list(true, 0, 1).get(0).replays());
                    assertTrue(reports.setOpen(first, false));
                    assertEquals(first, reports.list(false, 0, 1).get(0).id());
                    assertTrue(reports.setOpen(first, true));
                    //test4: a merged account's reports belong to the other one
                    DbBugReportDAO.merge(connection, BILL, MAIN);
                    assertEquals(Integer.valueOf(MAIN), reports.list(true, 1, 1).get(0).reporterId());
                    assertEquals(List.of(MAIN, LEIA), reports.list(true, 1, 1).get(0).accounts());
                    //test5: a closed account's own reports go; others' lose what shows the name
                    DbBugReportDAO.erase(connection, MAIN);
                    assertEquals(before + 1, reports.count(true));
                    DbBugReportDAO.erase(connection, LEIA);
                    BugReportDAO.Report left = reports.list(true, 0, 1).get(0);
                    assertEquals("words", left.note());
                    assertNull(left.log());
                    assertNull(left.decks());
                } finally {
                    statement.execute("DELETE FROM bug_report WHERE game_id LIKE 'bug-test-%'");
                }
            }
        }
    }
}
