package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Batch 1 of the league rebuild: the faults in section A of the 12 Dec 2026 review
 * (swccg-guild/work#1426, #1428, #1430, #1434).
 */
public class LeagueCorrectnessTests {

    private static LongRunningEventService service() {
        return new LongRunningEventService(new MemoryLongRunningEventRepository());
    }

    /** A1: the final week's games count toward the winner's record. */
    @Test
    public void theFinalWeekCountsInTheStandings() {
        LongRunningEventService service = service();
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int account = 501; account <= 520; account++)
            service.addParticipant(eventId, account, null);
        service.publishChampionship(eventId, 0L);
        for (EventPairing game : service.pairings(eventId))
            service.recordResult(game.id(), game.playerA(), PairingState.PLAYED, RecordedBy.TD, "TD");
        int before = totalWins(service, eventId);
        service.publishWeek20(eventId);

        for (EventPairing game : service.pairings(eventId)) {
            if (SeasonStandings.isFinalWeek(game))
                service.recordResult(game.id(), game.playerB(), PairingState.PLAYED, RecordedBy.TD, "TD");
        }

        assertEquals(190, before);
        assertEquals("ten final-week wins are added", 200, totalWins(service, eventId));
    }

    /** A2: an account whose ID equals another player's seat ID is credited to its own seat. */
    @Test
    public void anAccountIdThatEqualsASeatIdIsNotConfused() {
        LongRunningEventService service = service();
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", "{}", 0L, 4 * LongRunningEventService.WEEK_MS - 1);
        // Seats are numbered from the repository. Choose accounts that collide with the other seat's ID.
        int seatX = service.addParticipant(eventId, 9_000, null);
        int seatY = service.addParticipant(eventId, seatX, null);
        service.bindAccount(eventId, seatX, seatY, "TD");
        // Now seat X holds account <seatY> and seat Y holds account <seatX>.
        int pairingId = service.addPublishedPairing(eventId, legId, seatX, seatY, 0L, LongRunningEventService.WEEK_MS - 1);

        // The account sitting in seat X wins.
        service.recordFinishedGame(pairingId, seatY, seatX, "77");

        assertEquals(Integer.valueOf(seatX), service.pairing(pairingId).winnerId());
        assertEquals(1, record(service, eventId, seatX)[0]);
        assertEquals(0, record(service, eventId, seatY)[0]);
    }

    /** A2: tokens are counted per seat from the ledger, and they survive a restart. */
    @Test
    public void tokensComeFromTheLedgerAndSurviveARestart() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", "{}", 0L, 4 * LongRunningEventService.WEEK_MS - 1);
        int seatA = service.addParticipant(eventId, 31, null);
        int seatB = service.addParticipant(eventId, 32, null);
        int pairingId = service.addPublishedPairing(eventId, legId, seatA, seatB, 0L, LongRunningEventService.WEEK_MS - 1);

        service.grantExtension(pairingId, seatA, "TD", "player asked", true);

        LongRunningEventService restarted = new LongRunningEventService(repository);
        assertEquals(2, restarted.extensionsLeft(eventId, seatA));
        assertEquals(3, restarted.extensionsLeft(eventId, seatB));
        try {
            restarted.grantExtension(pairingId, 999, "TD");
            fail("a seat outside the game");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("not in this game"));
        }
    }

    /** A5: a withdrawn player stays in the table with the results they earned. */
    @Test
    public void aWithdrawnPlayerKeepsTheirRowAndResults() {
        LongRunningEventService service = service();
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", "{}", 0L, 4 * LongRunningEventService.WEEK_MS - 1);
        int seatA = service.addParticipant(eventId, 41, null);
        int seatB = service.addParticipant(eventId, 42, null);
        int pairingId = service.addPublishedPairing(eventId, legId, seatA, seatB, 0L, LongRunningEventService.WEEK_MS - 1);
        service.recordResult(pairingId, seatB, PairingState.PLAYED, RecordedBy.TD, "TD");

        service.withdraw(eventId, seatB, "TD", "moved away");

        assertEquals(2, service.standings(eventId).size());
        assertEquals(1, record(service, eventId, seatB)[0]);
        assertEquals(1, record(service, eventId, seatA)[1]);
        assertEquals(ParticipantStatus.WITHDRAWN, service.seatById(eventId, seatB).status());
    }

    /** A6: tied records are ordered by the event's stored random seed, not by seat number. */
    @Test
    public void tiesAreOrderedByTheStoredSeed() {
        List<Integer> seats = new ArrayList<>();
        for (int seat = 1; seat <= 12; seat++)
            seats.add(seat);
        List<Integer> first = order(SeasonStandings.rank(seats, List.of(), 123L));
        List<Integer> again = order(SeasonStandings.rank(seats, List.of(), 123L));
        List<Integer> other = order(SeasonStandings.rank(seats, List.of(), 456L));

        assertEquals("the same seed gives the same order", first, again);
        assertNotEquals("a different seed gives a different order", first, other);
        assertNotEquals("not seat order", seats, first);
    }

    /** A6: a new event stores a seed, so its tie order survives a restart. */
    @Test
    public void aNewEventStoresItsSeed() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);

        assertTrue(service.event(eventId).scoringConfig().contains("\"seed\":"));
        assertEquals(service.seed(eventId), new LongRunningEventService(repository).seed(eventId));
    }

    /** A7: readers never fail while results are being written. */
    @Test
    public void readersAndWritersCanRunTogether() throws Exception {
        LongRunningEventService service = service();
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int account = 601; account <= 620; account++)
            service.addParticipant(eventId, account, null);
        service.publishChampionship(eventId, 0L);
        List<EventPairing> games = service.pairings(eventId);

        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> work = new ArrayList<>();
        for (int reader = 0; reader < 6; reader++) {
            work.add(pool.submit(() -> {
                start.await();
                for (int i = 0; i < 300; i++) {
                    List<Week20Pairing.Seed> table = service.standings(eventId);
                    if (table.size() != 20)
                        throw new AssertionError("table had " + table.size() + " rows");
                    service.pairings(eventId).size();
                }
                return null;
            }));
        }
        work.add(pool.submit(() -> {
            start.await();
            for (EventPairing game : games)
                service.recordResult(game.id(), game.playerA(), PairingState.PLAYED, RecordedBy.TD, "TD");
            return null;
        }));
        start.countDown();
        for (Future<?> future : work)
            future.get(60, TimeUnit.SECONDS);
        pool.shutdown();

        assertEquals(190, totalWins(service, eventId));
    }

    /** A4: a voided earlier game does not block the final week; an unplayed one does. */
    @Test
    public void onlyUnplayedGamesBlockTheFinalWeek() {
        LongRunningEventService service = service();
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int account = 701; account <= 720; account++)
            service.addParticipant(eventId, account, null);
        service.publishChampionship(eventId, 0L);
        List<EventPairing> games = service.pairings(eventId);
        for (int i = 1; i < games.size(); i++)
            service.recordResult(games.get(i).id(), games.get(i).playerA(), PairingState.PLAYED, RecordedBy.TD, "TD");
        try {
            service.publishWeek20(eventId);
            fail("one game unplayed");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("1 earlier game is"));
        }

        service.voidPairing(games.get(0).id(), "TD", "both players agreed");
        service.publishWeek20(eventId);

        int finalWeek = 0;
        for (EventPairing game : service.pairings(eventId)) {
            if (SeasonStandings.isFinalWeek(game))
                finalWeek++;
        }
        assertEquals(10, finalWeek);
        assertFalse(service.pairings(eventId).isEmpty());
    }

    private static int totalWins(LongRunningEventService service, int eventId) {
        int wins = 0;
        for (Week20Pairing.Seed seed : service.standings(eventId))
            wins += seed.wins();
        return wins;
    }

    private static int[] record(LongRunningEventService service, int eventId, int seatId) {
        for (Week20Pairing.Seed seed : service.standings(eventId)) {
            if (seed.playerId() == seatId)
                return new int[]{seed.wins(), seed.losses()};
        }
        throw new AssertionError("no row for seat " + seatId);
    }

    private static List<Integer> order(List<Week20Pairing.Seed> seeds) {
        List<Integer> order = new ArrayList<>();
        for (Week20Pairing.Seed seed : seeds)
            order.add(seed.playerId());
        return order;
    }
}
