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
 * League batch 4 (swccg-guild/work#1426): one standings table with tie-break playoffs (#1434), a short "How scoring
 * works" (#1434 R3), and in-GEMP notices (#1437 R1).
 */
public class LeagueBatch4Tests {
    private static final long WEEK = LongRunningEventService.WEEK_MS;

    /** A league of n seats (accounts 101..100+n) with one format of {@code weeks} weeks starting at week 0. */
    private static final class League {
        final MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        final LongRunningEventService service = new LongRunningEventService(repository);
        final int eventId;
        final int legId;
        final List<Integer> seats = new ArrayList<>();
        int game = 9000;

        League(LeagueKind kind, int n, int weeks) {
            eventId = service.createEvent(kind == LeagueKind.CHAMPIONSHIP ? "Players Championship" : "Challenger League",
                    "", "[\"TD\"]", kind);
            legId = service.addLeg(eventId, 1, "premiere_cc_m", LegSettings.DEFAULT.toJson(), 0L, weeks * WEEK - 1);
            for (int i = 1; i <= n; i++)
                seats.add(service.addParticipant(eventId, 100 + i, null));
        }

        int seat(int player) {
            return seats.get(player - 1);
        }

        /** Player a beats player b (1-based), a director result in week {@code week}. */
        int win(int a, int b, int week) {
            return win(a, b, week, null);
        }

        int win(int a, int b, int week, String reason) {
            int id = repository.insertPairing(new EventPairing(0, eventId, legId, seat(a), seat(b), week * WEEK,
                    week * WEEK + WEEK - 1, PairingState.PUBLISHED, null, null, null, reason, seat(a)));
            service.reload();
            service.recordResult(id, seat(a), PairingState.PLAYED, RecordedBy.TD, "TD", "result");
            return id;
        }

        /** The players (1-based) in standings order. */
        List<Integer> order() {
            List<Integer> out = new ArrayList<>();
            for (Week20Pairing.Seed seed : service.standings(eventId))
                out.add(seats.indexOf(seed.playerId()) + 1);
            return out;
        }

        List<EventPairing> playoffGames() {
            List<EventPairing> out = new ArrayList<>();
            for (EventPairing pairing : service.pairings(eventId))
                if (SeasonStandings.isPlayoff(pairing))
                    out.add(pairing);
            return out;
        }

        /** Plays a playoff game in GEMP: the winner gets the given differential. */
        void playoff(EventPairing pairing, int winnerPlayer, int differential) {
            int winnerSeat = seat(winnerPlayer);
            int loserSeat = winnerSeat == pairing.playerA() ? pairing.playerB() : pairing.playerA();
            int winnerAccount = service.seatById(eventId, winnerSeat).playerId();
            int loserAccount = service.seatById(eventId, loserSeat).playerId();
            service.recordFinishedGame(pairing.id(), winnerAccount, loserAccount, String.valueOf(++game),
                    new LongRunningEventService.GameScore(differential, 0, "Life Force depleted"));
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

    /**
     * AC1, worked by hand: six players, a five-week round robin plus a final week, 18 games.
     * P1 5-1 (loses the final week to P2), P2 5-1, P3 3-3, P4 2-4, P5 2-4, P6 1-5.
     */
    @Test
    public void aSixPlayerSeasonMatchesTheHandWorkedTable() {
        League l = new League(LeagueKind.CHAMPIONSHIP, 6, 6);
        // Round robin (15 games).
        l.win(1, 2, 0); l.win(1, 3, 0); l.win(1, 4, 1); l.win(1, 5, 1); l.win(1, 6, 2);
        l.win(2, 3, 2); l.win(2, 4, 3); l.win(2, 5, 3); l.win(2, 6, 4);
        l.win(3, 4, 4); l.win(3, 5, 0); l.win(6, 3, 1);
        l.win(4, 5, 2); l.win(4, 6, 3);
        l.win(5, 6, 4);
        // Final week (counts): P2 beats P1, P3 beats P4, P5 beats P6.
        l.win(2, 1, 5, SeasonStandings.WEEK_20);
        l.win(3, 4, 5, SeasonStandings.WEEK_20);
        l.win(5, 6, 5, SeasonStandings.WEEK_20);
        List<Week20Pairing.Seed> table = l.service.standings(l.eventId);
        // By hand: P1 5-0 then loses the final week -> 5-1; P2 4-1 then beats P1 -> 5-1; P3 beat 4 and 5, lost to
        // 1, 2 and 6, then beats P4 -> 3-3; P4 beat 5 and 6 -> 2-4; P5 beat 6, then beats P6 -> 2-4; P6 beat 3 -> 1-5.
        int[][] byHand = {{5, 1}, {5, 1}, {3, 3}, {2, 4}, {2, 4}, {1, 5}};
        for (int player = 1; player <= 6; player++) {
            Week20Pairing.Seed row = null;
            for (Week20Pairing.Seed seed : table)
                if (seed.playerId() == l.seat(player))
                    row = seed;
            assertNotNull(row);
            assertEquals("wins of P" + player, byHand[player - 1][0], row.wins());
            assertEquals("losses of P" + player, byHand[player - 1][1], row.losses());
        }
        assertEquals(6, table.size());
        List<Integer> order = l.order();
        assertEquals(3, (int) order.get(2));
        assertEquals(6, (int) order.get(5));
        assertTrue(order.subList(0, 2).contains(1) && order.subList(0, 2).contains(2));
        // The tie for first needs a playoff; P4 and P5 share places 4-5, both among the bottom 3, so theirs does not.
        Map<Integer, List<Integer>> ties = l.service.playoffTies(l.eventId);
        assertEquals(ties.toString(), 1, ties.size());
        assertTrue(ties.containsKey(1));
    }

    @Test
    public void aTwoWayTieForFirstPlaysTwoGamesOneOnEachSide() {
        League l = new League(LeagueKind.CHALLENGER, 3, 2);
        l.win(1, 3, 0);
        l.win(2, 3, 0);
        Map<Integer, List<Integer>> ties = l.service.playoffTies(l.eventId);
        assertEquals(1, ties.size());
        assertEquals(new java.util.HashSet<>(List.of(l.seat(1), l.seat(2))), new java.util.HashSet<>(ties.get(1)));
        assertNull(l.service.playoffBlocker(l.eventId));
        refused(() -> l.service.publishPlayoffs(l.eventId, "TD", ""), "reason");
        assertEquals(2, l.service.publishPlayoffs(l.eventId, "TD", "season over"));
        List<EventPairing> games = l.playoffGames();
        assertEquals(2, games.size());
        assertTrue(games.get(0).lightPlayerId().intValue() != games.get(1).lightPlayerId().intValue());
        for (EventPairing game : games) {
            assertEquals(1, SeasonStandings.playoffPlace(game));
            assertEquals(2 * WEEK, game.windowStart());
        }
        assertEquals("The playoffs are already published", l.service.playoffBlocker(l.eventId));
        // Playoff games stay out of the season record.
        l.playoff(games.get(0), 1, 10);
        l.playoff(games.get(1), 2, 4);
        for (Week20Pairing.Seed seed : l.service.standings(l.eventId))
            if (seed.playerId() != l.seat(3))
                assertEquals(1, seed.wins());
        // 1-1: differential decides; P1 won by 10, P2 by 4.
        assertEquals(List.of(1, 2, 3), l.order());
    }

    @Test
    public void aThreeWayTieIsADoubleRoundRobinThenDifferential() {
        League l = new League(LeagueKind.CHALLENGER, 4, 3);
        l.win(1, 4, 0);
        l.win(2, 4, 1);
        l.win(3, 4, 2);
        l.win(1, 2, 0);
        l.win(2, 3, 1);
        l.win(3, 1, 2);
        Map<Integer, List<Integer>> ties = l.service.playoffTies(l.eventId);
        assertEquals(1, ties.size());
        assertEquals(3, ties.get(1).size());
        l.service.publishPlayoffs(l.eventId, "TD", "season over");
        List<EventPairing> games = l.playoffGames();
        assertEquals(6, games.size());
        assertEquals(3 * WEEK + 2 * WEEK - 1, games.get(0).windowEnd());
        // Each pair meets twice, once with each player on Light.
        for (EventPairing a : games) {
            int meetings = 0;
            for (EventPairing b : games)
                if (Math.min(a.playerA(), a.playerB()) == Math.min(b.playerA(), b.playerB())
                        && Math.max(a.playerA(), a.playerB()) == Math.max(b.playerA(), b.playerB()))
                    meetings++;
            assertEquals(2, meetings);
        }
        // Until every playoff game is played, the season order stands.
        List<Integer> before = l.order();
        l.playoff(games.get(0), seatsIndex(l, games.get(0).playerA()), 5);
        assertEquals(before, l.order());
    }

    private static int seatsIndex(League l, int seatId) {
        return l.seats.indexOf(seatId) + 1;
    }

    @Test
    public void fourOrMoreTiedPlayARoundRobinWithTheSidesShared() {
        List<int[]> games = LongRunningEventService.playoffGames(List.of(1, 2, 3, 4, 5), 7L);
        assertEquals(10, games.size());
        for (int seat = 1; seat <= 5; seat++) {
            int light = 0;
            int dark = 0;
            for (int[] game : games) {
                if (game[0] == seat || game[1] == seat) {
                    if (game[2] == seat)
                        light++;
                    else
                        dark++;
                }
            }
            assertEquals("seat " + seat, 2, light);
            assertEquals("seat " + seat, 2, dark);
        }
        List<int[]> four = LongRunningEventService.playoffGames(List.of(1, 2, 3, 4), 7L);
        assertEquals(6, four.size());
        for (int seat = 1; seat <= 4; seat++) {
            int light = 0;
            for (int[] game : four)
                if (game[2] == seat)
                    light++;
            assertTrue("seat " + seat + " light " + light, light == 1 || light == 2);
        }
    }

    @Test
    public void aTieAcrossTheRelegationLineNeedsAPlayoffButOneInMidTableDoesNot() {
        // Seven players: a clear order except a tie for places 4-5 (above the line, 4 is the last safe place
        // with 3 relegated) and a tie for places 6-7 (both relegated: no playoff).
        League l = new League(LeagueKind.CHAMPIONSHIP, 7, 7);
        int week = 0;
        int[][] results = {{1, 2}, {1, 3}, {1, 4}, {1, 5}, {1, 6}, {1, 7}, {2, 3}, {2, 4}, {2, 5}, {2, 6}, {2, 7},
                {3, 4}, {3, 5}, {3, 6}, {3, 7}, {4, 6}, {4, 7}, {5, 4}, {5, 6}, {6, 7}, {7, 5}};
        for (int[] r : results)
            l.win(r[0], r[1], (week++) % 7);
        // Records: P1 6-0, P2 5-1, P3 4-2, P4 2-4, P5 2-4, P6 1-5, P7 1-5.
        Map<Integer, List<Integer>> ties = l.service.playoffTies(l.eventId);
        assertEquals(ties.toString(), 1, ties.size());
        assertTrue(ties.containsKey(4));
        assertEquals(2, ties.get(4).size());
    }

    @Test
    public void aWithdrawnPlayerStaysInTheTableButPlaysNoPlayoff() {
        League l = new League(LeagueKind.CHALLENGER, 3, 2);
        l.win(1, 3, 0);
        l.win(2, 3, 0);
        l.service.withdraw(l.eventId, l.seat(2), "TD", "moved away", LongRunningEventService.DropMode.HOLD_FOR_REPLACEMENT);
        assertEquals(3, l.service.standings(l.eventId).size());
        assertTrue(l.service.playoffTies(l.eventId).isEmpty());
        assertEquals("No tie needs a playoff", l.service.playoffBlocker(l.eventId));
    }

    @Test
    public void unplayedSeasonGamesBlockThePlayoffs() {
        League l = new League(LeagueKind.CHALLENGER, 3, 2);
        l.win(1, 3, 0);
        l.service.addPublishedPairing(l.eventId, l.legId, l.seat(2), l.seat(3), WEEK, 2 * WEEK - 1);
        assertEquals("1 season game is not played yet", l.service.playoffBlocker(l.eventId));
        refused(() -> l.service.publishPlayoffs(l.eventId, "TD", "go"), "not played yet");
    }

    @Test
    public void tokensAreNotUsedOnPlayoffGames() {
        League l = new League(LeagueKind.CHALLENGER, 3, 2);
        l.win(1, 3, 0);
        l.win(2, 3, 0);
        l.service.publishPlayoffs(l.eventId, "TD", "season over");
        EventPairing game = l.playoffGames().get(0);
        assertFalse(l.service.canMoveLate(game.id()));
        assertFalse(l.service.canMoveEarly(game.id(), 0L));
        refused(() -> l.service.useExtension(game.id(), 101, "p1", 2 * WEEK, false), "playoff");
        // A director can still give a playoff game more time.
        l.service.grantExtension(game.id(), l.seat(1), "TD", "both away", false, false);
        assertEquals(3 * WEEK + WEEK - 1, l.service.pairing(game.id()).windowEnd());
    }

    @Test
    public void theScoringBoxIsShortAndFollowsTheLeague() {
        League championship = new League(LeagueKind.CHAMPIONSHIP, 8, 2);
        List<String> lines = championship.service.scoringLines(championship.eventId);
        assertEquals(3, lines.size());
        assertTrue(lines.get(0).contains("final week counts"));
        assertTrue(lines.get(1).contains("bottom 3"));
        League challenger = new League(LeagueKind.CHALLENGER, 8, 2);
        List<String> other = challenger.service.scoringLines(challenger.eventId);
        assertFalse(other.get(0).contains("final week"));
        assertFalse(other.get(1).contains("bottom"));
    }

    @Test
    public void aPlayerIsToldOfResultsChangesAndTokensButNotOfTheirOwnActions() {
        League l = new League(LeagueKind.CHALLENGER, 2, 4);
        int pairing = l.service.addPublishedPairing(l.eventId, l.legId, l.seat(1), l.seat(2), WEEK, 2 * WEEK - 1);
        l.service.useExtension(pairing, 102, "p2", 0L, false);
        l.service.grantExtension(pairing, l.seat(1), "TD", "both busy", false, false);
        List<LongRunningEventService.Notice> forOne = l.service.notices(101, "p1", 0L);
        List<String> kinds = new ArrayList<>();
        for (LongRunningEventService.Notice notice : forOne)
            kinds.add(notice.kind());
        assertTrue(kinds.toString(), kinds.contains("token"));
        assertTrue(kinds.toString(), kinds.contains("changed"));
        // p2 used the token: p2 is not told about it.
        for (LongRunningEventService.Notice notice : l.service.notices(102, "p2", 0L))
            assertFalse("token".equals(notice.kind()));
        int unseen = l.service.unseenNotices(101, "p1", 0L);
        assertEquals(forOne.size(), unseen);
        l.service.markNoticesSeen(101, System.currentTimeMillis() + 1);
        assertEquals(0, l.service.unseenNotices(101, "p1", 0L));
        l.service.recordResult(pairing, l.seat(2), PairingState.PLAYED, RecordedBy.TD, "TD", "set by the director");
        boolean result = false;
        for (LongRunningEventService.Notice notice : l.service.notices(101, "p1", 0L))
            if ("result".equals(notice.kind()))
                result = true;
        assertTrue(result);
        // Someone not in the league gets nothing.
        assertTrue(l.service.notices(999, "nobody", 0L).isEmpty());
    }

    @Test
    public void aGameDueWithin48HoursIsAReminder() {
        League l = new League(LeagueKind.CHALLENGER, 2, 4);
        int pairing = l.service.addPublishedPairing(l.eventId, l.legId, l.seat(1), l.seat(2), WEEK, 2 * WEEK - 1);
        long early = WEEK + 1000;
        long late = 2 * WEEK - 1 - LongRunningEventService.DEADLINE_NOTICE_MS + 1000;
        assertFalse(hasDeadline(l.service.notices(101, "p1", early)));
        assertTrue(hasDeadline(l.service.notices(101, "p1", late)));
        assertEquals(Integer.valueOf(pairing), deadline(l.service.notices(101, "p1", late)).pairingId());
    }

    @Test
    public void aDirectorEditsTheDirectorListWithAReason() {
        League l = new League(LeagueKind.CHALLENGER, 2, 2);
        assertEquals(List.of("TD"), l.service.directors(l.eventId));
        refused(() -> l.service.setDirectors(l.eventId, List.of("TD", "WormTime"), "TD", " "), "reason");
        refused(() -> l.service.setDirectors(l.eventId, List.of(" "), "TD", "empty"), "at least one director");
        refused(() -> l.service.setDirectors(l.eventId, List.of("WormTime"), "TD", "hand over"), "cannot remove yourself");
        l.service.setDirectors(l.eventId, List.of("TD", " WormTime ", "TD"), "TD", "co-director");
        assertEquals(List.of("TD", "WormTime"), l.service.directors(l.eventId));
        assertTrue(l.service.isDirector(l.eventId, "WormTime"));
        EventAudit row = l.service.audit(l.eventId).get(l.service.audit(l.eventId).size() - 1);
        assertEquals("directors", row.action());
        assertEquals("co-director", row.note());
        l.service.reload();
        assertTrue(l.service.isDirector(l.eventId, "WormTime"));
    }

    private static boolean hasDeadline(List<LongRunningEventService.Notice> notices) {
        return deadline(notices) != null;
    }

    private static LongRunningEventService.Notice deadline(List<LongRunningEventService.Notice> notices) {
        for (LongRunningEventService.Notice notice : notices)
            if ("deadline".equals(notice.kind()))
                return notice;
        return null;
    }
}
