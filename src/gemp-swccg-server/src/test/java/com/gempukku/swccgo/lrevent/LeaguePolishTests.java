package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Fixes from the end-to-end league test on Test (swccg-guild/work#1426, 19 Dec 2026): director extensions
 * without a token, the account named in the audit, drop forfeits in each game's history, a reason to
 * reinstate, the deadline put back after a replay, and moving the season's dates (#1431 R4).
 */
public class LeaguePolishTests {
    private static final long WEEK = LongRunningEventService.WEEK_MS;

    private static final class League {
        final LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        final int eventId;
        final int legId;
        final int seatA;
        final int seatB;
        final int pairingId;

        League() {
            eventId = service.createEvent("Challenger League", "", "[\"TD\"]", LeagueKind.CHALLENGER);
            legId = service.addLeg(eventId, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, 4 * WEEK - 1);
            seatA = service.addParticipant(eventId, 41, null);
            seatB = service.addParticipant(eventId, 42, null);
            pairingId = service.addPublishedPairing(eventId, legId, seatA, seatB, 0L, WEEK - 1);
        }

        EventAudit last() {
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

    @Test
    public void aDirectorExtensionCostsThePlayerNoToken() {
        League l = new League();
        l.service.grantExtension(l.pairingId, l.seatA, "TD", "GEMP was down");
        assertEquals(2 * WEEK - 1, l.service.pairing(l.pairingId).windowEnd());
        assertEquals(3, l.service.extensionsLeft(l.eventId, l.seatA));
        assertTrue(l.service.tokensOn(l.pairingId).isEmpty());
        assertEquals(1, l.service.directorExtensionsOn(l.pairingId));
        assertEquals("GEMP was down", l.last().note());
    }

    @Test
    public void aDirectorCanSpendThePlayersTokenWhenAsked() {
        League l = new League();
        l.service.grantExtension(l.pairingId, l.seatA, "TD", "player asked by email", true);
        assertEquals(2, l.service.extensionsLeft(l.eventId, l.seatA));
        assertEquals(1, l.service.tokensOn(l.pairingId).size());
        assertEquals(0, l.service.directorExtensionsOn(l.pairingId));
    }

    @Test
    public void thePlayersOwnTokenNamesTheirAccountInTheAudit() {
        League l = new League();
        l.service.useExtension(l.pairingId, 41, "claudesabacc3", 0L);
        assertEquals("claudesabacc3", l.last().actor());
        assertEquals("claudesabacc3", l.service.tokensOn(l.pairingId).get(0).actor());
    }

    @Test
    public void dropForfeitsGoInEachGamesHistory() {
        League l = new League();
        l.service.withdraw(l.eventId, l.seatB, "TD", "moved away", LongRunningEventService.DropMode.OPPONENTS_WIN);
        assertEquals(PairingState.FORFEIT, l.service.pairing(l.pairingId).state());
        List<EventAudit> history = l.service.pairingHistory(l.pairingId);
        assertEquals(1, history.size());
        assertEquals("forfeit", history.get(0).action());
        assertTrue(history.get(0).note(), history.get(0).note().contains("moved away"));
    }

    @Test
    public void aDropAndAReinstateNeedAReason() {
        League l = new League();
        refused(() -> l.service.withdraw(l.eventId, l.seatB, "TD", " ", LongRunningEventService.DropMode.HOLD_FOR_REPLACEMENT), "reason");
        l.service.withdraw(l.eventId, l.seatB, "TD", "ill", LongRunningEventService.DropMode.HOLD_FOR_REPLACEMENT);
        refused(() -> l.service.reinstate(l.eventId, l.seatB, "TD", ""), "reason");
        l.service.reinstate(l.eventId, l.seatB, "TD", "back from holiday");
        EventAudit row = l.last();
        assertEquals("reinstate", row.action());
        assertEquals("back from holiday", row.note());
    }

    @Test
    public void completingAReplayPutsTheOriginalDeadlineBack() {
        League l = new League();
        l.service.recordResult(l.pairingId, l.seatA, PairingState.PLAYED, RecordedBy.TD, "TD", "entered by hand");
        l.service.replayPairing(l.pairingId, "TD", "GEMP error", 2 * WEEK + 5);
        assertEquals(3 * WEEK - 1, l.service.pairing(l.pairingId).windowEnd());
        l.service.recordResult(l.pairingId, l.seatA, PairingState.PLAYED, RecordedBy.TD, "TD", "result stands");
        assertEquals("the original deadline is back", WEEK - 1, l.service.pairing(l.pairingId).windowEnd());
    }

    @Test
    public void aReplayedGamePlayedAgainAlsoGetsItsDeadlineBack() {
        League l = new League();
        l.service.recordFinishedGame(l.pairingId, 41, 42, "100");
        l.service.replayPairing(l.pairingId, "TD", "GEMP error", 2 * WEEK + 5);
        l.service.recordFinishedGame(l.pairingId, 42, 41, "101");
        assertEquals(WEEK - 1, l.service.pairing(l.pairingId).windowEnd());
    }

    @Test
    public void anExtensionAfterAReplayIsKept() {
        League l = new League();
        l.service.recordFinishedGame(l.pairingId, 41, 42, "100");
        l.service.replayPairing(l.pairingId, "TD", "GEMP error", WEEK / 2);
        l.service.grantExtension(l.pairingId, l.seatA, "TD", "travel");
        long extended = l.service.pairing(l.pairingId).windowEnd();
        l.service.recordFinishedGame(l.pairingId, 42, 41, "101");
        assertEquals(extended, l.service.pairing(l.pairingId).windowEnd());
    }

    @Test
    public void theSeasonMovesWholeUntilTheFirstGame() {
        League l = new League();
        l.service.moveSeason(l.eventId, 2 * WEEK, "TD", "start after the holidays");
        EventLeg leg = l.service.legs(l.eventId).get(0);
        assertEquals(2 * WEEK, leg.windowStart());
        assertEquals(6 * WEEK - 1, leg.windowEnd());
        EventPairing pairing = l.service.pairing(l.pairingId);
        assertEquals(2 * WEEK, pairing.windowStart());
        assertEquals(3 * WEEK - 1, pairing.windowEnd());
        assertEquals("season-dates", l.last().action());
        refused(() -> l.service.moveSeason(l.eventId, 3 * WEEK, "TD", ""), "reason");

        l.service.recordResult(l.pairingId, l.seatA, PairingState.PLAYED, RecordedBy.TD, "TD", "played");
        refused(() -> l.service.moveSeason(l.eventId, 3 * WEEK, "TD", "again"), "fixed");
    }
}
