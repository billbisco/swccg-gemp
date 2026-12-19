package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Batch 2b of the league rebuild (swccg-guild/work#1426 review B13–B16): replays, stuck and overdue games,
 * reasons in the audit, and the per-format clock (#1429, #1431, #1432, #1433).
 */
public class LeagueDirectorToolsTests {
    private static final long WEEK = LongRunningEventService.WEEK_MS;

    private static final class Game {
        final LongRunningEventService service;
        final MemoryLongRunningEventRepository repository;
        final int eventId;
        final int legId;
        final int seatA;
        final int seatB;
        final int pairingId;

        Game() {
            repository = new MemoryLongRunningEventRepository();
            service = new LongRunningEventService(repository);
            eventId = service.createEvent("Players Championship", "", "[\"TD\"]", LeagueKind.CHAMPIONSHIP);
            legId = service.addLeg(eventId, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, 4 * WEEK - 1);
            seatA = service.addParticipant(eventId, 41, null);
            seatB = service.addParticipant(eventId, 42, null);
            pairingId = service.addPublishedPairing(eventId, legId, seatA, seatB, 0L, WEEK - 1);
        }

        int wins(int seat) {
            for (Week20Pairing.Seed seed : service.standings(eventId)) {
                if (seed.playerId() == seat)
                    return seed.wins();
            }
            return -1;
        }

        EventAudit lastAudit() {
            List<EventAudit> rows = service.audit(eventId);
            return rows.get(rows.size() - 1);
        }
    }

    private static void refused(Runnable action, String expected) {
        try {
            action.run();
            fail("Expected: " + expected);
        } catch (IllegalArgumentException ex) {
            assertTrue(ex.getMessage(), ex.getMessage().contains(expected));
        }
    }

    // ---- B13 replay (#1431 R3, AC2; #1433 R4) ----

    @Test
    public void aReplayReopensAPlayedGameAndDropsItsResult() {
        Game g = new Game();
        g.service.recordFinishedGame(g.pairingId, 41, 42, "555");
        assertEquals(1, g.wins(g.seatA));

        g.service.replayPairing(g.pairingId, "TD", "GEMP froze on turn 3", WEEK / 2);

        EventPairing pairing = g.service.pairing(g.pairingId);
        assertEquals(PairingState.PUBLISHED, pairing.state());
        assertNull(pairing.winnerId());
        assertNull(pairing.gameId());
        assertEquals("the old result leaves the standings", 0, g.wins(g.seatA));
        assertEquals(List.of("555"), g.service.earlierGames(g.pairingId));
        EventAudit row = g.lastAudit();
        assertEquals("replay", row.action());
        assertEquals("GEMP froze on turn 3", row.note());
        assertEquals(Integer.valueOf(g.pairingId), row.pairingId());
        assertTrue(row.beforeJson().contains("\"game\":\"555\""));
        // It can be played again, and the new result counts.
        g.service.recordFinishedGame(g.pairingId, 42, 41, "556");
        assertEquals(1, g.wins(g.seatB));
        assertEquals(0, g.wins(g.seatA));
    }

    @Test
    public void aVoidedGameCanBeReplayed() {
        Game g = new Game();
        g.service.voidPairing(g.pairingId, "TD", "wrong opponent");
        g.service.replayPairing(g.pairingId, "TD", "it was the right opponent after all", 0L);
        assertEquals(PairingState.PUBLISHED, g.service.pairing(g.pairingId).state());
    }

    @Test
    public void aReplayAfterTheWeekGetsADeadlineAtTheEndOfThisWeek() {
        Game g = new Game();
        g.service.recordResult(g.pairingId, g.seatA, PairingState.PLAYED, RecordedBy.TD, "TD", "reported in Discord");
        long now = 2 * WEEK + 3 * 24 * 60 * 60 * 1000L;
        g.service.replayPairing(g.pairingId, "TD", "both decks were wrong", now);
        assertEquals(3 * WEEK - 1, g.service.pairing(g.pairingId).windowEnd());
        assertFalse(LongRunningEventService.isOverdue(g.service.pairing(g.pairingId), now));
    }

    @Test
    public void aReplayNeedsAReasonAndAFinishedGame() {
        Game g = new Game();
        refused(() -> g.service.replayPairing(g.pairingId, "TD", "x", 0L), "not been played");
        g.service.recordFinishedGame(g.pairingId, 41, 42, "9");
        refused(() -> g.service.replayPairing(g.pairingId, "TD", "  ", 0L), "reason");
        assertEquals(PairingState.PLAYED, g.service.pairing(g.pairingId).state());
    }

    // ---- B14 stuck and overdue games (#1432 R3, R4, AC3, AC4) ----

    @Test
    public void aGameThatEndsWithoutAResultCanBeStartedAgain() {
        Game g = new Game();
        g.service.claimTable(g.pairingId);
        assertTrue(LongRunningEventService.isTableOpen(g.service.pairing(g.pairingId).gameId()));
        refused(() -> g.service.claimTable(g.pairingId), "already open");

        g.service.releaseTable(g.pairingId, LongRunningEventService.SYSTEM, "The game ended without a result (cancelled)");

        g.service.claimTable(g.pairingId);
        EventAudit release = null;
        for (EventAudit row : g.service.pairingHistory(g.pairingId)) {
            if ("auto-release".equals(row.action()))
                release = row;
        }
        assertTrue("the director sees GEMP freed it", release != null && release.note().contains("without a result"));
    }

    @Test
    public void aClaimWithNothingBehindItIsFreedAfterTheGracePeriod() {
        Game g = new Game();
        g.service.claimTable(g.pairingId);
        long claimed = LongRunningEventService.tableOpenedAt(g.service.pairing(g.pairingId).gameId());
        assertTrue(claimed > 0);

        assertEquals("a live game keeps its claim", 0,
                g.service.releaseStaleTables(Set.of(g.pairingId), claimed + LongRunningEventService.STALE_TABLE_MS + 1));
        assertEquals("a fresh claim is left alone", 0,
                g.service.releaseStaleTables(Set.of(), claimed + 1000));
        assertEquals(1, g.service.releaseStaleTables(Set.of(), claimed + LongRunningEventService.STALE_TABLE_MS + 1));

        assertNull(g.service.pairing(g.pairingId).gameId());
        assertEquals("auto-release", g.lastAudit().action());
        assertEquals(LongRunningEventService.SYSTEM, g.lastAudit().actor());
    }

    @Test
    public void aClaimWrittenBeforeTimesWereStoredIsFreedToo() {
        Game g = new Game();
        EventPairing p = g.service.pairing(g.pairingId);
        g.repository.updatePairing(new EventPairing(p.id(), p.eventId(), p.legId(), p.playerA(), p.playerB(),
                p.windowStart(), p.windowEnd(), p.state(), LongRunningEventService.TABLE_OPEN, null, null, null, p.lightPlayerId()));
        LongRunningEventService restarted = new LongRunningEventService(g.repository);
        assertTrue(LongRunningEventService.isTableOpen(restarted.pairing(g.pairingId).gameId()));
        assertEquals(1, restarted.releaseStaleTables(Set.of(), System.currentTimeMillis()));
    }

    @Test
    public void anUnplayedGamePastItsDeadlineIsOverdue() {
        Game g = new Game();
        int later = g.service.addPublishedPairing(g.eventId, g.legId, g.seatA, g.seatB, WEEK, 2 * WEEK - 1);
        long now = WEEK + 10;

        assertTrue(LongRunningEventService.isOverdue(g.service.pairing(g.pairingId), now));
        assertFalse(LongRunningEventService.isOverdue(g.service.pairing(later), now));
        assertEquals(1, g.service.overdue(g.eventId, now).size());

        g.service.recordResult(g.pairingId, g.seatB, PairingState.FORFEIT, RecordedBy.TD, "TD", "A did not show");
        assertTrue("a decided game is not overdue", g.service.overdue(g.eventId, now).isEmpty());
    }

    // ---- B15 reasons and before/after in the audit (#1431 R2, AC3; #1433 R3) ----

    @Test
    public void directorChangesNeedAReason() {
        Game g = new Game();
        refused(() -> g.service.voidPairing(g.pairingId, "TD", ""), "reason");
        refused(() -> g.service.recordResult(g.pairingId, g.seatA, PairingState.PLAYED, RecordedBy.TD, "TD", null), "reason");
        refused(() -> g.service.swapSides(g.pairingId, "TD", " "), "reason");
        g.service.claimTable(g.pairingId);
        refused(() -> g.service.releaseTable(g.pairingId, "TD", ""), "reason");
        assertEquals(PairingState.PUBLISHED, g.service.pairing(g.pairingId).state());
    }

    @Test
    public void aCorrectedResultKeepsTheOldAndNewValuesAndTheReason() {
        Game g = new Game();
        g.service.recordFinishedGame(g.pairingId, 41, 42, "700");
        g.service.recordResult(g.pairingId, g.seatB, PairingState.PLAYED, RecordedBy.TD, "TD", "A conceded by mistake");

        EventAudit row = g.lastAudit();
        assertEquals("result", row.action());
        assertEquals(Integer.valueOf(g.pairingId), row.pairingId());
        assertEquals(String.valueOf(g.seatA), LongRunningEventService.field(row.beforeJson(), "winner"));
        assertEquals(String.valueOf(g.seatB), LongRunningEventService.field(row.afterJson(), "winner"));
        assertEquals("A conceded by mistake", row.note());
        assertEquals(1, g.wins(g.seatB));
        assertEquals(0, g.wins(g.seatA));
    }

    @Test
    public void theAuditKeepsThePairingAndReasonAfterARestart() {
        Game g = new Game();
        int assigned = g.service.assignPairing(g.eventId, g.legId, g.seatA, g.seatB, g.seatA, "TD", "make-up game");
        g.service.swapSides(assigned, "TD", "players asked to switch");
        LongRunningEventService restarted = new LongRunningEventService(g.repository);
        List<EventAudit> history = restarted.pairingHistory(assigned);
        assertEquals(2, history.size());
        assertEquals("make-up game", history.get(0).note());
        history = history.subList(1, 2);
        assertEquals(1, history.size());
        assertEquals("swap-sides", history.get(0).action());
        assertEquals("players asked to switch", history.get(0).note());
    }

    // ---- B16 per-format clock (#1429 R1, R2, AC1, AC2) ----

    @Test
    public void everyChampionshipFormatStartsWithTheLeagueClock() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int account = 601; account <= 620; account++)
            service.addParticipant(eventId, account, null);
        service.publishChampionship(eventId, 0L);
        for (EventLeg leg : service.legs(eventId))
            assertEquals(leg.formatCode(), new LegSettings(45, 5), service.legSettings(eventId, leg.id()));

        // AC1: a week-14 game is Classic (no v-cards) with 45/5 from its leg.
        EventPairing week14 = null;
        for (EventPairing pairing : service.pairings(eventId)) {
            if (pairing.windowStart() == 13 * WEEK)
                week14 = pairing;
        }
        assertTrue(week14 != null);
        EventLeg leg = null;
        for (EventLeg candidate : service.legs(eventId)) {
            if (candidate.id() == week14.legId())
                leg = candidate;
        }
        assertEquals("classic_no_virtual", leg.formatCode());
        assertEquals(2700, service.legSettings(eventId, leg.id()).gameSeconds());
        assertEquals(300, service.legSettings(eventId, leg.id()).decisionSeconds());
    }

    @Test
    public void aDirectorChangesAFormatsTimersBeforeItStarts() {
        Game g = new Game();
        g.service.updateLegSettings(g.eventId, g.legId, new LegSettings(45, 4), "TD", "WormTime wants a faster clock");

        assertEquals(new LegSettings(45, 4), g.service.legSettings(g.eventId, g.legId));
        assertEquals(240, LegSettings.parse(g.service.legs(g.eventId).get(0).gameSetup()).decisionSeconds());
        assertEquals("leg-settings", g.lastAudit().action());
        assertEquals("WormTime wants a faster clock", g.lastAudit().note());
        // Survives a restart.
        assertEquals(new LegSettings(45, 4), new LongRunningEventService(g.repository).legSettings(g.eventId, g.legId));
    }

    @Test
    public void aFormatsTimersAreFixedOnceAGameIsPlayed() {
        Game g = new Game();
        refused(() -> g.service.updateLegSettings(g.eventId, g.legId, new LegSettings(30, 5), "TD", ""), "reason");
        g.service.recordFinishedGame(g.pairingId, 41, 42, "800");
        refused(() -> g.service.updateLegSettings(g.eventId, g.legId, new LegSettings(30, 5), "TD", "too late"), "started");
        assertEquals(LegSettings.DEFAULT, g.service.legSettings(g.eventId, g.legId));
    }

    @Test
    public void legSettingsReadOldLegsAndRefuseSillyClocks() {
        assertEquals(LegSettings.DEFAULT, LegSettings.parse("{}"));
        assertEquals(LegSettings.DEFAULT, LegSettings.parse(null));
        assertEquals(new LegSettings(60, 10), LegSettings.parse(new LegSettings(60, 10).toJson()));
        try {
            new LegSettings(0, 5);
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
        try {
            new LegSettings(45, 99);
            fail();
        } catch (IllegalArgumentException expected) {
            // ok
        }
    }
}
