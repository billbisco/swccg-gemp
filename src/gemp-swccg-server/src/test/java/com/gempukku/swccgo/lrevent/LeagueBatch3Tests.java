package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * League batch 3 (swccg-guild/work#1426): a game is played in its own week and a token moves it a week early or
 * late inside its format (TimeWorm, 19 Dec 2026); the Challenger League follows the Championship's Series (#1430);
 * differential tie-breaks, pre-play concedes, problem reports and review flags (#1433 R1, R3, R4, R5).
 */
public class LeagueBatch3Tests {
    private static final long WEEK = LongRunningEventService.WEEK_MS;

    /** One format of four weeks starting at week 0; a game in week 1 (the second week). */
    private static final class League {
        final LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        final int eventId;
        final int legId;
        final int seatA;
        final int seatB;
        final int pairingId;

        League() {
            this(WEEK);
        }

        League(long gameStart) {
            eventId = service.createEvent("Challenger League", "", "[\"TD\"]", LeagueKind.CHALLENGER);
            legId = service.addLeg(eventId, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, 4 * WEEK - 1);
            seatA = service.addParticipant(eventId, 41, null);
            seatB = service.addParticipant(eventId, 42, null);
            pairingId = service.addPublishedPairing(eventId, legId, seatA, seatB, gameStart, gameStart + WEEK - 1);
        }

        EventPairing game() {
            return service.pairing(pairingId);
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
    public void aGameOpensOnlyInItsOwnWeek() {
        League l = new League();
        refused(() -> l.service.assertPlayable(l.pairingId, WEEK - 1), "Monday of its week");
        l.service.assertPlayable(l.pairingId, WEEK);
        l.service.assertPlayable(l.pairingId, 2 * WEEK - 1);
        refused(() -> l.service.assertPlayable(l.pairingId, 2 * WEEK), "week has ended");
        assertEquals(WEEK, PlayWindow.opens(WEEK));
    }

    @Test
    public void aTokenPlaysTheGameAWeekEarly() {
        League l = new League();
        assertTrue(l.service.canMoveEarly(l.pairingId, 0L));
        l.service.useExtension(l.pairingId, 41, "ann", 0L, true);
        assertEquals(0L, l.game().windowStart());
        assertEquals(2 * WEEK - 1, l.game().windowEnd());
        assertEquals(2, l.service.extensionsLeft(l.eventId, l.seatA));
        assertTrue(l.service.movedEarly(l.pairingId));
        l.service.assertPlayable(l.pairingId, 1L);
        EventAudit row = l.service.pairingHistory(l.pairingId).get(0);
        assertEquals("early", LongRunningEventService.field(row.afterJson(), "move"));
        assertTrue(row.note(), row.note().contains("a week early"));
    }

    @Test
    public void anEarlyTokenStaysInsideTheFormatAndIsUsedOnce() {
        League first = new League(0L);
        assertFalse(first.service.canMoveEarly(first.pairingId, -1L));
        refused(() -> first.service.useExtension(first.pairingId, 41, "ann", -1L, true), "first week of its format");

        League twice = new League(2 * WEEK);
        twice.service.useExtension(twice.pairingId, 41, "ann", 0L, true);
        refused(() -> twice.service.useExtension(twice.pairingId, 42, "ben", 0L, true), "already been moved");
        assertEquals(3, twice.service.extensionsLeft(twice.eventId, twice.seatB));
    }

    @Test
    public void anEarlyTokenIsRefusedOnceTheWeekHasStarted() {
        League l = new League();
        assertFalse(l.service.canMoveEarly(l.pairingId, WEEK));
        refused(() -> l.service.useExtension(l.pairingId, 41, "ann", WEEK, true), "already started");
        assertEquals(3, l.service.extensionsLeft(l.eventId, l.seatA));
    }

    @Test
    public void aLateTokenStillMovesTheDeadlineAndStopsAtTheFormatsEnd() {
        League l = new League();
        assertTrue(l.service.canMoveLate(l.pairingId));
        l.service.useExtension(l.pairingId, 41, "ann", WEEK, false);
        assertEquals(WEEK, l.game().windowStart());
        assertEquals(3 * WEEK - 1, l.game().windowEnd());
        l.service.useExtension(l.pairingId, 41, "ann", WEEK, false);
        assertEquals(4 * WEEK - 1, l.game().windowEnd());
        assertFalse(l.service.canMoveLate(l.pairingId));
        refused(() -> l.service.useExtension(l.pairingId, 41, "ann", WEEK, false), "past the last week");
    }

    @Test
    public void aDirectorCanMoveAGameEarlyWithoutAToken() {
        League l = new League();
        l.service.grantExtension(l.pairingId, l.seatA, "TD", "both asked", false, true);
        assertEquals(0L, l.game().windowStart());
        assertEquals(3, l.service.extensionsLeft(l.eventId, l.seatA));
    }

    @Test
    public void theChallengerPlaysTheChampionshipsSeries() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        List<RosterName> championship = new ArrayList<>();
        for (int i = 0; i < 10; i++)
            championship.add(new RosterName(null, "Player " + i));
        List<RosterName> challenger = List.of(new RosterName(null, "Newcomer"));
        int[] ids = service.openSeason("Players Championship", "Challenger League", "[\"TD\"]",
                0L, 5 * WEEK, championship, challenger);
        List<EventLeg> champ = service.legs(ids[0]);
        List<EventLeg> chall = service.legs(ids[1]);
        assertEquals(champ.size(), chall.size());
        for (int i = 0; i < champ.size(); i++) {
            assertEquals(champ.get(i).formatCode(), chall.get(i).formatCode());
            assertEquals(champ.get(i).order(), chall.get(i).order());
            assertEquals(champ.get(i).windowStart(), chall.get(i).windowStart());
            assertEquals(champ.get(i).windowEnd(), chall.get(i).windowEnd());
        }
    }

    @Test
    public void anOlderChallengerCanBeAlignedUntilAFormatHasGames() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        List<RosterName> championship = new ArrayList<>();
        for (int i = 0; i < 10; i++)
            championship.add(new RosterName(null, "Player " + i));
        int[] ids = service.openSeason("Players Championship", "Challenger League", "[\"TD\"]",
                0L, 0L, championship, List.of());
        int challengerId = service.openChallenger("Old Challenger", "", "[\"TD\"]", 7 * WEEK);
        refused(() -> service.alignChallenger(challengerId, ids[0], "TD", ""), "reason");
        int moved = service.alignChallenger(challengerId, ids[0], "TD", "TimeWorm: same 5 format schedule");
        assertTrue(moved > 0);
        Map<String, EventLeg> champ = new java.util.HashMap<>();
        for (EventLeg leg : service.legs(ids[0]))
            champ.put(leg.formatCode(), leg);
        for (EventLeg leg : service.legs(challengerId)) {
            EventLeg target = champ.get(leg.formatCode());
            if (target != null)
                assertEquals(target.windowStart(), leg.windowStart());
        }

        int withGames = service.openChallenger("Busy Challenger", "", "[\"TD\"]", 7 * WEEK);
        EventLeg first = service.legs(withGames).get(0);
        int a = service.addParticipant(withGames, 1, null);
        int b = service.addParticipant(withGames, 2, null);
        service.addPublishedPairing(withGames, first.id(), a, b, first.windowStart(), first.windowStart() + WEEK - 1);
        int movedAround = service.alignChallenger(withGames, ids[0], "TD", "align");
        assertTrue(movedAround > 0);
        assertEquals("a format with games keeps its dates", 7 * WEEK, service.legs(withGames).get(0).windowStart());
        refused(() -> service.alignChallenger(withGames, ids[0], "TD", "again"), "already has games");
    }

    @Test
    public void aChallengerFormatPlaysOneGameAWeekForItsWholeSeries() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int eventId = service.createEvent("Challenger League", "", "[\"TD\"]", LeagueKind.CHALLENGER);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, 2 * WEEK - 1);
        for (int account = 1; account <= 4; account++) {
            service.addParticipant(eventId, account, null);
            service.enterFormat(eventId, legId, account);
        }
        service.publishChallengerFormat(eventId, legId);
        long last = 0;
        for (EventPairing pairing : service.pairings(eventId))
            last = Math.max(last, pairing.windowEnd());
        assertEquals(2 * WEEK - 1, last);
    }

    @Test
    public void aFinishedGameStoresItsDifferentialAndTiesBreakOnIt() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int eventId = service.createEvent("Players Championship", "", "[\"TD\"]", LeagueKind.CHAMPIONSHIP);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, 4 * WEEK - 1);
        int a = service.addParticipant(eventId, 1, null);
        int b = service.addParticipant(eventId, 2, null);
        int c = service.addParticipant(eventId, 3, null);
        int d = service.addParticipant(eventId, 4, null);
        int ab = service.addPublishedPairing(eventId, legId, a, b, 0L, WEEK - 1);
        int cd = service.addPublishedPairing(eventId, legId, c, d, 0L, WEEK - 1);
        service.recordFinishedGame(ab, 1, 2, "100", new LongRunningEventService.GameScore(5, 2, "Depleted opponent's Life Force"));
        service.recordFinishedGame(cd, 3, 4, "101", new LongRunningEventService.GameScore(20, -1, "Depleted opponent's Life Force"));
        Map<Integer, int[]> scores = service.scores(eventId);
        assertEquals(5, scores.get(a)[0]);
        assertEquals(2, scores.get(a)[1]);
        assertEquals(-2, scores.get(b)[1]);
        assertEquals(20, scores.get(c)[0]);
        List<Week20Pairing.Seed> table = service.standings(eventId);
        assertEquals(c, table.get(0).playerId());
        assertEquals(a, table.get(1).playerId());
        assertNotNull(service.scoreRow(service.pairing(ab)));
    }

    @Test
    public void aDirectorResultCarriesNoScore() {
        League l = new League();
        l.service.recordFinishedGame(l.pairingId, 41, 42, "200", new LongRunningEventService.GameScore(9, 1, "Depleted opponent's Life Force"));
        l.service.recordResult(l.pairingId, l.seatB, PairingState.PLAYED, RecordedBy.TD, "TD", "wrong winner");
        assertNull(l.service.scoreRow(l.game()));
        assertTrue(l.service.scores(l.eventId).isEmpty());
    }

    @Test
    public void aWinOnTimeIsFlaggedForReviewUntilTheDirectorAnswers() {
        League l = new League();
        l.service.recordFinishedGame(l.pairingId, 41, 42, "300", new LongRunningEventService.GameScore(12, 0, "Opponent decision timeout"));
        assertNotNull(l.service.openReview(l.pairingId));
        l.service.closeProblem(l.pairingId, "TD", "checked the replay, fair win", true);
        assertNull(l.service.openReview(l.pairingId));

        League depleted = new League();
        depleted.service.recordFinishedGame(depleted.pairingId, 41, 42, "301", new LongRunningEventService.GameScore(3, 0, "Depleted opponent's Life Force"));
        assertNull(depleted.service.openReview(depleted.pairingId));
    }

    @Test
    public void aPlayerConcedesBeforePlayAndTheDirectorIsAlertedPastThree() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int eventId = service.createEvent("Challenger League", "", "[\"TD\"]", LeagueKind.CHALLENGER);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, 4 * WEEK - 1);
        int quitter = service.addParticipant(eventId, 50, null);
        List<Integer> games = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            int opponent = service.addParticipant(eventId, 60 + i, null);
            games.add(service.addPublishedPairing(eventId, legId, quitter, opponent, 0L, WEEK - 1));
        }
        service.concedeBeforePlay(games.get(0), 50, "quitter");
        EventPairing conceded = service.pairing(games.get(0));
        assertEquals(PairingState.FORFEIT, conceded.state());
        assertEquals(Integer.valueOf(conceded.playerB()), conceded.winnerId());
        assertTrue(service.concededBeforePlay(games.get(0)));
        refused(() -> service.concedeBeforePlay(games.get(0), 50, "quitter"), "already has a result");
        refused(() -> service.concedeBeforePlay(games.get(1), 99, "stranger"), "not your game");
        for (int i = 1; i < 4; i++)
            service.concedeBeforePlay(games.get(i), 50, "quitter");
        assertEquals(4, service.concedes(eventId, quitter));
        assertTrue(service.concedes(eventId, quitter) > LongRunningEventService.CONCEDE_ALERT);
        assertEquals(4, service.standings(eventId).get(service.standings(eventId).size() - 1).losses());
        service.replayPairing(games.get(3), "TD", "conceded by mistake", 0L);
        assertEquals("a replayed concede no longer counts", 3, service.concedes(eventId, quitter));
        assertFalse(service.concededBeforePlay(games.get(3)));
    }

    @Test
    public void aConcedeIsRefusedWhileATableIsOpen() {
        League l = new League();
        l.service.claimTable(l.pairingId);
        refused(() -> l.service.concedeBeforePlay(l.pairingId, 41, "ann"), "Concede inside the game");
    }

    @Test
    public void aProblemReportWaitsForTheDirector() {
        League l = new League();
        l.service.recordFinishedGame(l.pairingId, 41, 42, "400", new LongRunningEventService.GameScore(4, 0, "Depleted opponent's Life Force"));
        refused(() -> l.service.reportProblem(l.pairingId, 99, "stranger", "help"), "Only the two players");
        refused(() -> l.service.reportProblem(l.pairingId, 42, "ben", "  "), "what went wrong");
        l.service.reportProblem(l.pairingId, 42, "ben", "GEMP froze on my turn");
        l.service.reportProblem(l.pairingId, 41, "ann", "Yes, it froze");
        assertEquals(2, l.service.openProblems(l.pairingId).size());
        l.service.replayPairing(l.pairingId, "TD", "GEMP error: replay", 0L);
        assertTrue(l.service.openProblems(l.pairingId).isEmpty());

        League closed = new League();
        closed.service.reportProblem(closed.pairingId, 41, "ann", "opponent did not show");
        refused(() -> closed.service.closeProblem(closed.pairingId, "TD", " ", false), "reason");
        closed.service.closeProblem(closed.pairingId, "TD", "talked to both players", false);
        assertTrue(closed.service.openProblems(closed.pairingId).isEmpty());
        refused(() -> closed.service.closeProblem(closed.pairingId, "TD", "again", false), "No open problem");
    }
}
