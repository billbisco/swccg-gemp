package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Review items B8–B12 on swccg-guild/work#1426: field size, shortening order, player tokens for the year,
 * and drops (opponents get wins, or the seat is held and claimed).
 */
public class LeagueBatch2aTests {
    private static final long WEEK = LongRunningEventService.WEEK_MS;

    /** B8, #1430 AC1: every field from 2 to 20 has an N-week season, each pair meets once, Light is balanced. */
    @Test
    public void everyFieldFromTwoToTwentyHasAnNWeekSeason() {
        for (int n = 2; n <= 20; n++) {
            int[] calendar = ChampionshipSchedule.calendarWeeks(n);
            assertEquals("season weeks for " + n, n, sum(calendar));
            List<ChampionshipSchedule.Game> games = ChampionshipSchedule.schedule(players(n), 42L);
            assertEquals("games for " + n, n * (n - 1) / 2, games.size());
            assertEquals("pairs for " + n, n * (n - 1) / 2, uniquePairs(games));
            int rounds = ChampionshipSchedule.roundRobinWeeks(n);
            assertEquals(n % 2 == 0 ? n - 1 : n, rounds);
            Map<Integer, Integer> light = new HashMap<>();
            Map<Integer, Integer> played = new HashMap<>();
            for (ChampionshipSchedule.Game game : games) {
                assertTrue(game.roundIndex() < rounds);
                light.merge(game.lightPlayerId(), 1, Integer::sum);
                played.merge(game.playerA(), 1, Integer::sum);
                played.merge(game.playerB(), 1, Integer::sum);
            }
            for (int round = 0; round < rounds; round++) {
                Set<Integer> seen = new HashSet<>();
                int sitting = n;
                for (ChampionshipSchedule.Game game : games) {
                    if (game.roundIndex() != round)
                        continue;
                    assertTrue("one game a week", seen.add(game.playerA()) && seen.add(game.playerB()));
                    sitting -= 2;
                }
                assertEquals("byes in week " + round + " for " + n, n % 2, sitting);
            }
            for (int player = 1; player <= n; player++) {
                assertEquals(n - 1, (int) played.get(player));
                int count = light.getOrDefault(player, 0);
                assertTrue(n + " players: player " + player + " light " + count,
                        count == (n - 1) / 2 || count == n / 2);
            }
        }
    }

    /** B9, #1430 AC2: weeks come off Series 5, then 4, 3, 2, 1, then 5 again. */
    @Test
    public void weeksComeOffSeriesFiveThenFourThreeTwoOne() {
        assertCalendar(20, 4, 4, 4, 4, 4);
        assertCalendar(19, 4, 4, 4, 4, 3);
        assertCalendar(18, 4, 4, 4, 3, 3);
        assertCalendar(16, 4, 3, 3, 3, 3);
        assertCalendar(15, 3, 3, 3, 3, 3);
        assertCalendar(14, 3, 3, 3, 3, 2);
        assertCalendar(2, 1, 1, 0, 0, 0);
    }

    /** #1430 R5: the order comes from the event's seed, so it is random but can be rebuilt. */
    @Test
    public void theRoundRobinOrderComesFromTheSeed() {
        List<ChampionshipSchedule.Game> first = ChampionshipSchedule.schedule(players(20), 7L);
        assertEquals(first, ChampionshipSchedule.schedule(players(20), 7L));
        assertNotEquals(first, ChampionshipSchedule.schedule(players(20), 8L));
    }

    /** B8: an 18-player season runs 18 weeks; its last week is the final week, which counts. */
    @Test
    public void anEighteenPlayerSeasonEndsWithItsFinalWeek() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int account = 1; account <= 18; account++)
            service.addParticipant(eventId, account, null);
        service.publishChampionship(eventId, 0L);
        List<EventLeg> legs = service.legs(eventId);
        assertEquals(5, legs.size());
        assertEquals(18 * WEEK - 1, legs.get(legs.size() - 1).windowEnd());
        assertEquals(153, service.pairings(eventId).size());
        long lastRound = 0;
        for (EventPairing game : service.pairings(eventId))
            lastRound = Math.max(lastRound, game.windowStart());
        assertEquals("round robin ends in week 17", 16 * WEEK, lastRound);
        for (EventPairing game : service.pairings(eventId))
            service.recordResult(game.id(), game.playerA(), PairingState.PLAYED, RecordedBy.TD, "TD");
        service.publishWeek20(eventId);
        int finals = 0;
        for (EventPairing game : service.pairings(eventId)) {
            if (SeasonStandings.isFinalWeek(game)) {
                finals++;
                assertEquals(17 * WEEK, game.windowStart());
            }
        }
        assertEquals(9, finals);
    }

    /** B8: a 19-player season has a bye each week and no final week. */
    @Test
    public void anOddFieldHasByesAndNoFinalWeek() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int[] ids = service.openSeason("Players Championship", "Challenger League", "[]",
                LongRunningEventService.monday("2027-02-01"), LongRunningEventService.monday("2027-02-01"),
                names(19), List.of());
        assertEquals(171, service.pairings(ids[0]).size());
        for (EventPairing game : service.pairings(ids[0]))
            service.recordResult(game.id(), game.playerA(), PairingState.PLAYED, RecordedBy.TD, "TD");
        try {
            service.publishWeek20(ids[0]);
            fail("odd field");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("no final week"));
        }
    }

    /** B10, #1432 AC1: a player spends a token; the deadline moves and both leagues show 2 left. */
    @Test
    public void aPlayerUsesATokenAndTheYearCountsAcrossBothLeagues() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        long start = LongRunningEventService.monday("2027-02-01");
        int[] ids = service.openSeason("Players Championship", "Challenger League", "[\"TD\"]",
                start, start, names(8), List.of());
        int champion = ids[0];
        int challenger = ids[1];
        EventPairing game = firstGameOf(service, champion, 1);
        int seat = service.seatOf(champion, 1);
        long before = game.windowEnd();

        service.useExtension(game.id(), 1, game.windowStart());

        assertEquals(before + WEEK, service.pairing(game.id()).windowEnd());
        assertEquals(2, service.extensionsLeft(champion, seat));
        assertEquals(1, service.tokensOn(game.id()).size());
        boolean audited = false;
        for (EventAudit row : service.audit(champion))
            audited |= "extension".equals(row.action()) && (row.afterJson() + " " + row.note()).contains("director copied");
        assertTrue("the director sees the use", audited);

        // The same account in the Challenger League that year has the same tokens left.
        int legId = service.legs(challenger).get(0).id();
        int other = service.addParticipant(challenger, 50, null);
        int late = service.addParticipant(challenger, 1, null);
        assertEquals(2, service.extensionsLeft(challenger, late));
        int pairing = service.addPublishedPairing(challenger, legId, late, other, start, start + WEEK - 1);
        service.useExtension(pairing, 1, start);
        assertEquals(1, service.extensionsLeft(champion, seat));
        assertEquals(1, service.extensionsLeft(challenger, late));
        assertEquals(3, service.extensionsLeft(challenger, other));
    }

    /** B11, #1432 AC2: no token after the deadline, in a format's final week, or past the format's end. */
    @Test
    public void tokensAreRefusedAfterTheDeadlineAndInAFormatsLastWeek() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", "{}", 0L, 4 * WEEK - 1);
        int seatA = service.addParticipant(eventId, 61, null);
        int seatB = service.addParticipant(eventId, 62, null);
        int early = service.addPublishedPairing(eventId, legId, seatA, seatB, 0L, WEEK - 1);
        int third = service.addPublishedPairing(eventId, legId, seatA, seatB, 2 * WEEK, 3 * WEEK - 1);
        int last = service.addPublishedPairing(eventId, legId, seatA, seatB, 3 * WEEK, 4 * WEEK - 1);

        refused(() -> service.useExtension(early, 61, WEEK), "deadline");
        refused(() -> service.useExtension(last, 61, 3 * WEEK), "last week");
        refused(() -> service.useExtension(early, 99, 0L), "not your game");
        service.useExtension(third, 61, 2 * WEEK);
        refused(() -> service.useExtension(third, 62, 2 * WEEK), "past the last week");
        // A director may still grant one after the deadline (TD discretion is final).
        service.grantExtension(early, seatB, "TD", "player asked", true);
        assertEquals(2 * WEEK - 1, service.pairing(early).windowEnd());
        assertEquals(2, service.extensionsLeft(eventId, seatA));
        assertEquals(2, service.extensionsLeft(eventId, seatB));
    }

    /** B11: tokens are for one year; a league whose season starts the next year starts with 3. */
    @Test
    public void aNewYearBringsThreeNewTokens() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        long thisYear = LongRunningEventService.monday("2027-02-01");
        long nextYear = LongRunningEventService.monday("2028-01-31");
        int old = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        int oldLeg = service.addLeg(old, 1, "premiere_cc_m", "{}", thisYear, thisYear + 4 * WEEK - 1);
        int a = service.addParticipant(old, 71, null);
        int b = service.addParticipant(old, 72, null);
        int game = service.addPublishedPairing(old, oldLeg, a, b, thisYear, thisYear + WEEK - 1);
        service.useExtension(game, 71, thisYear);
        int fresh = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        service.addLeg(fresh, 1, "premiere_cc_m", "{}", nextYear, nextYear + 4 * WEEK - 1);
        int again = service.addParticipant(fresh, 71, null);
        assertEquals(2, service.extensionsLeft(old, a));
        assertEquals(3, service.extensionsLeft(fresh, again));
    }

    /** B12, #1435 AC1: "opponents get wins" turns every unplayed game into a forfeit win; played games stay. */
    @Test
    public void droppingWithOpponentsGetWinsForfeitsTheRemainingGames() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int account = 1; account <= 4; account++)
            service.addParticipant(eventId, account, null);
        service.publishChampionship(eventId, 0L);
        int leaving = service.seatOf(eventId, 1);
        EventPairing played = firstGameOf(service, eventId, 1);
        int opponent = played.playerA() == leaving ? played.playerB() : played.playerA();
        service.recordResult(played.id(), leaving, PairingState.PLAYED, RecordedBy.TD, "TD");

        service.withdraw(eventId, leaving, "TD", "moved away", LongRunningEventService.DropMode.OPPONENTS_WIN);

        assertEquals(PairingState.PLAYED, service.pairing(played.id()).state());
        assertEquals(Integer.valueOf(leaving), service.pairing(played.id()).winnerId());
        int forfeits = 0;
        for (EventPairing game : service.pairings(eventId)) {
            if (game.id() == played.id() || (game.playerA() != leaving && game.playerB() != leaving))
                continue;
            assertEquals(PairingState.FORFEIT, game.state());
            assertNotEquals(Integer.valueOf(leaving), game.winnerId());
            forfeits++;
        }
        assertEquals(2, forfeits);
        assertEquals(4, service.standings(eventId).size());
        assertEquals(ParticipantStatus.WITHDRAWN, service.seatById(eventId, leaving).status());
        assertFalse(service.seatHistory(eventId, leaving).isEmpty());
        assertEquals("the opponent who lost keeps the loss", 1, record(service, eventId, opponent)[1]);
    }

    /** B12, #1435 AC2: a held seat cannot be played until someone not in the league claims it. */
    @Test
    public void aHeldSeatIsClaimedWithItsRecordAndRemainingGames() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        long start = LongRunningEventService.monday("2027-02-01");
        int[] ids = service.openSeason("Players Championship", "Challenger League", "[\"TD\"]",
                start, start, names(4), List.of(new RosterName(9, null)));
        int champion = ids[0];
        int leaving = service.seatOf(champion, 1);
        EventPairing won = firstGameOf(service, champion, 1);
        service.recordResult(won.id(), leaving, PairingState.PLAYED, RecordedBy.TD, "TD");
        EventPairing next = null;
        for (EventPairing game : service.pairings(champion)) {
            if (game.state() == PairingState.PUBLISHED && (game.playerA() == leaving || game.playerB() == leaving))
                next = game;
        }

        service.withdraw(champion, leaving, "TD", "work", LongRunningEventService.DropMode.HOLD_FOR_REPLACEMENT);
        assertTrue(service.isHeld(champion, leaving));
        EventPairing waiting = next;
        refused(() -> service.assertPlayable(waiting.id(), waiting.windowStart()), "seat is open");
        assertEquals(PairingState.PUBLISHED, service.pairing(next.id()).state());

        // Player 9 is a Challenger: claiming the seat promotes them out of the Challenger League.
        service.claimSeat(champion, leaving, 9, null, "TD", "1", "9", null);
        assertEquals(Integer.valueOf(9), service.seatById(champion, leaving).playerId());
        assertEquals(ParticipantStatus.ACTIVE, service.seatById(champion, leaving).status());
        assertEquals(1, record(service, champion, leaving)[0]);
        service.assertPlayable(next.id(), next.windowStart());
        assertEquals(ParticipantStatus.WITHDRAWN, service.seatById(ids[1], service.seatOf(ids[1], 9)).status());
        refused(() -> service.claimSeat(champion, leaving, 10, null, "TD", "9", "10", null), "not open");
    }

    /** #1435 R3: a director brings a withdrawn player back; games given away stay given. */
    @Test
    public void aDirectorCanReinstateAWithdrawnPlayer() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int account = 1; account <= 4; account++)
            service.addParticipant(eventId, account, null);
        service.publishChampionship(eventId, 0L);
        int seat = service.seatOf(eventId, 2);
        service.withdraw(eventId, seat, "TD", "ill", LongRunningEventService.DropMode.HOLD_FOR_REPLACEMENT);
        service.reinstate(eventId, seat, "TD");
        assertEquals(ParticipantStatus.ACTIVE, service.seatById(eventId, seat).status());
        assertFalse(service.isHeld(eventId, seat));
        refused(() -> service.reinstate(eventId, seat, "TD"), "not withdrawn");
    }

    private interface Action {
        void run();
    }

    private static void refused(Action action, String words) {
        try {
            action.run();
            fail("expected a refusal containing \"" + words + "\"");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains(words));
        }
    }

    private static EventPairing firstGameOf(LongRunningEventService service, int eventId, int account) {
        int seat = service.seatOf(eventId, account);
        EventPairing first = null;
        for (EventPairing game : service.pairings(eventId)) {
            if ((game.playerA() == seat || game.playerB() == seat)
                    && (first == null || game.windowStart() < first.windowStart()))
                first = game;
        }
        return first;
    }

    private static int[] record(LongRunningEventService service, int eventId, int seatId) {
        for (Week20Pairing.Seed seed : service.standings(eventId)) {
            if (seed.playerId() == seatId)
                return new int[]{seed.wins(), seed.losses()};
        }
        throw new AssertionError("no seat " + seatId);
    }

    private static void assertCalendar(int players, int... expected) {
        int[] weeks = ChampionshipSchedule.calendarWeeks(players);
        for (int i = 0; i < expected.length; i++)
            assertEquals(players + " players, Series " + (i + 1), expected[i], weeks[i]);
    }

    private static int sum(int[] values) {
        int total = 0;
        for (int value : values)
            total += value;
        return total;
    }

    private static int uniquePairs(List<ChampionshipSchedule.Game> games) {
        Set<String> pairs = new HashSet<>();
        for (ChampionshipSchedule.Game game : games)
            pairs.add(Math.min(game.playerA(), game.playerB()) + "-" + Math.max(game.playerA(), game.playerB()));
        return pairs.size();
    }

    private static List<Integer> players(int n) {
        List<Integer> players = new ArrayList<>();
        for (int i = 1; i <= n; i++)
            players.add(i);
        return players;
    }

    private static List<RosterName> names(int n) {
        List<RosterName> names = new ArrayList<>();
        for (int i = 1; i <= n; i++)
            names.add(new RosterName(i, null));
        return names;
    }
}
