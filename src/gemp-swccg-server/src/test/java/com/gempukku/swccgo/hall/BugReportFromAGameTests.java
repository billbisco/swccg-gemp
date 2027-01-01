package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.bugreport.BugReports;
import com.gempukku.swccgo.bugreport.InMemoryBugReportDAO;
import com.gempukku.swccgo.db.BugReportDAO;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.Assert.*;

/** A problem reported from a real running game. */
public class BugReportFromAGameTests extends SeatsHallGame {
    @Test
    public void TheLastLinesOfTheLogAreInTheReport() throws Exception {
        InMemoryBugReportDAO stored = new InMemoryBugReportDAO();
        BugReports reports = new BugReports(stored, _server.playerDAO, VirtualTableScenario._cardLibrary);
        start("ffa3", "Bill:dark", "Leia:light", "BEGINNER:light");
        playUntil(() -> turns() >= 4);
        //test1: the newest lines, in order, and every seat's deck
        assertEquals(BugReports.Answer.SAVED, reports.report(_game, 1, null, "Something is off", null));
        BugReportDAO.Report report = stored.reports.get(0);
        List<String> log = _game.getGameState().getLastMessages();
        assertTrue(log.size() > 80);
        assertEquals(_gameId, report.gameId());
        assertEquals(80, report.log().split("\n").length);
        assertTrue(report.log().endsWith(log.get(log.size() - 1).strip()));
        for (String name : List.of("Bill", "Leia", "~OzzelBot"))
            assertTrue(name, report.decks().contains("\"player\":\"" + name + "\""));
        //test2: a game that is busy is not waited for longer than asked
        CountDownLatch busy = new CountDownLatch(1), done = new CountDownLatch(1);
        Thread engine = new Thread(() -> {
            _game.getWriteLock().lock();
            try {
                busy.countDown();
                done.await();
            } catch (InterruptedException ignored) {
            } finally {
                _game.getWriteLock().unlock();
            }
        });
        engine.start();
        busy.await();
        assertNull(_game.getLastMessages(5, 50));
        done.countDown();
        engine.join();
        assertEquals(5, _game.getLastMessages(5, 50).size());
    }
}
