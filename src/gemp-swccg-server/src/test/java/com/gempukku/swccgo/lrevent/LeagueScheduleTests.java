package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class LeagueScheduleTests {
    @Test
    public void twentyPlayersMeetOnceAcrossNineteenWeeks() {
        List<ChampionshipSchedule.Game> games = ChampionshipSchedule.schedule(players(20));

        assertEquals(190, games.size());
        assertEquals(4, ChampionshipSchedule.formatWeeks(20)[0]);
        assertEquals(3, ChampionshipSchedule.formatWeeks(20)[4]);
        assertTrue(ChampionshipSchedule.hasOpenWeek(20));
        assertEquals(190, uniquePairs(games));
        for (int round = 0; round < 19; round++)
            assertEquals(20, playersInRound(games, round).size());
        for (int player = 1; player <= 20; player++) {
            int light = 0;
            for (ChampionshipSchedule.Game game : games) {
                if (game.lightPlayerId() == player)
                    light++;
            }
            assertTrue("player " + player + " light " + light, light == 9 || light == 10);
        }
    }

    @Test
    public void aShorterFieldDropsWeeksFromSeriesFive() {
        // Round-robin weeks per Series; an even field keeps the season's last week for the final week.
        assertSeries(18, 4, 4, 4, 3, 2);
        assertSeries(16, 4, 3, 3, 3, 2);
        assertSeries(10, 2, 2, 2, 2, 1);
        assertTrue(ChampionshipSchedule.hasOpenWeek(18));
        assertFalse(ChampionshipSchedule.hasOpenWeek(19));
        assertLightSplit(18, 8, 9);
        try {
            ChampionshipSchedule.schedule(players(21));
            fail("21 players");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("20"));
        }
    }

    @Test
    public void weekTwentySlidesWhenTheTopTwoNeedTheSameSide() {
        List<Week20Pairing.Seed> seeds = List.of(
                seed(1, 9, 10),
                seed(2, 9, 10),
                seed(3, 10, 9),
                seed(4, 10, 9));

        List<Week20Pairing.Paired> paired = Week20Pairing.pair(seeds);

        assertEquals(2, paired.size());
        assertEquals(1, paired.get(0).playerA());
        assertEquals(3, paired.get(0).playerB());
        assertEquals(1, paired.get(0).lightPlayerId());
        assertEquals(2, paired.get(1).playerA());
        assertEquals(4, paired.get(1).playerB());
        assertEquals(2, paired.get(1).lightPlayerId());
    }

    @Test
    public void challengerOddFieldGivesOneByeAndNoRematch() {
        List<List<ChallengerSchedule.Game>> weeks = ChallengerSchedule.weeks(players(5));

        assertEquals(4, weeks.size());
        Set<String> pairs = new HashSet<>();
        for (List<ChallengerSchedule.Game> week : weeks) {
            assertEquals(2, week.size());
            Set<Integer> playing = new HashSet<>();
            for (ChallengerSchedule.Game game : week) {
                assertTrue(playing.add(game.playerA()));
                assertTrue(playing.add(game.playerB()));
                String key = Math.min(game.playerA(), game.playerB()) + "-" + Math.max(game.playerA(), game.playerB());
                assertTrue(pairs.add(key));
            }
        }
        assertEquals(1, ChallengerSchedule.weeks(players(2)).get(0).size());
        assertEquals(0, ChallengerSchedule.weeks(players(2)).get(3).size());
    }

    @Test
    public void championshipPublishesAndAPromotedPlayerInheritsTheRecord() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int championship = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int player = 1; player <= 4; player++)
            service.addParticipant(championship, player, null);
        service.publishChampionship(championship, 1_000L);

        assertEquals(6, service.pairings(championship).size());
        assertEquals("four players: Series 5 is cut (#1430)", 4, service.legs(championship).size());
        assertEquals("classic_no_virtual", service.legs(championship).get(3).formatCode());
        int played = service.pairings(championship).get(0).id();
        int winner = service.pairings(championship).get(0).playerA();
        service.recordResult(played, winner, PairingState.PLAYED, RecordedBy.AUTO, "GEMP");

        int challenger = service.openChallenger("Challenger League", "", "[]", 1_000L);
        service.addParticipant(challenger, 99, null);
        service.takeChampionshipSeat(championship, challenger, winner, 99, "WormTime");

        LongRunningEventService restarted = new LongRunningEventService(repository);
        assertEquals(PairingState.PLAYED, restarted.pairing(played).state());
        assertEquals(Integer.valueOf(winner), restarted.pairing(played).winnerId());
        assertEquals(1, restarted.standings(championship).get(0).wins());
        assertEquals(winner, restarted.standings(championship).get(0).playerId());
        assertEquals(ParticipantStatus.WITHDRAWN, status(restarted, challenger, 99));
        assertEquals(ParticipantStatus.ACTIVE, status(restarted, championship, 99));
    }

    @Test
    public void challengerFormatSchedulesOnlyWhoEntered() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.openChallenger("Challenger League", "", "[]", 5_000L);
        for (int player = 1; player <= 4; player++)
            service.addParticipant(eventId, player, null);
        int legId = service.legs(eventId).get(0).id();
        service.enterFormat(eventId, legId, 1);
        service.enterFormat(eventId, legId, 2);
        service.enterFormat(eventId, legId, 3);
        service.leaveFormat(eventId, legId, 3);
        service.publishChallengerFormat(eventId, legId);

        assertEquals(1, service.pairings(eventId).size());
        assertEquals(seatId(service, eventId, 1), service.pairings(eventId).get(0).playerA());
        assertEquals(seatId(service, eventId, 2), service.pairings(eventId).get(0).playerB());
    }

    @Test
    public void aFinishedGameRecordsTheWinnerOnce() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int player = 101; player <= 104; player++)
            service.addParticipant(eventId, player, null);
        service.publishChampionship(eventId, 0L);
        EventPairing pairing = service.pairings(eventId).get(0);
        int accountA = service.seatById(eventId, pairing.playerA()).playerId();
        int accountB = service.seatById(eventId, pairing.playerB()).playerId();

        service.recordFinishedGame(pairing.id(), accountA, accountB, "88");
        service.recordFinishedGame(pairing.id(), accountA, accountB, "88");

        LongRunningEventService restarted = new LongRunningEventService(repository);
        assertEquals(PairingState.PLAYED, restarted.pairing(pairing.id()).state());
        assertEquals(Integer.valueOf(pairing.playerA()), restarted.pairing(pairing.id()).winnerId());
        assertEquals("88", restarted.pairing(pairing.id()).gameId());
        assertEquals(1, restarted.standings(eventId).get(0).wins());
        int results = 0;
        for (EventAudit audit : restarted.audit(eventId)) {
            if ("game-result".equals(audit.action()))
                results++;
        }
        assertEquals(1, results);
        try {
            service.recordFinishedGame(pairing.id(), accountB, accountA, "89");
            fail("second result");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("PLAYED"));
        }
    }

    @Test
    public void weekTwentyFillsTheBlankWeekOnce() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        for (int player = 1; player <= 20; player++)
            service.addParticipant(eventId, player, null);
        service.publishChampionship(eventId, 0L);
        try {
            service.publishWeek20(eventId);
            fail("week 20 before the round robin is played");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("190 earlier games"));
        }
        for (EventPairing game : service.pairings(eventId))
            service.recordResult(game.id(), game.playerA(), PairingState.PLAYED, RecordedBy.TD, "WormTime");
        service.publishWeek20(eventId);

        int week20 = 0;
        for (EventPairing pairing : service.pairings(eventId)) {
            if ("week-20".equals(pairing.reason()))
                week20++;
        }
        assertEquals(10, week20);
        assertEquals(200, service.pairings(eventId).size());
        try {
            service.publishWeek20(eventId);
            fail("second week 20");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already published"));
        }
    }

    @Test
    public void openingASeasonSchedulesTheChampionshipAndRostersTheRest() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        List<Integer> tooMany = new ArrayList<>();
        for (int player = 1; player <= 21; player++)
            tooMany.add(player);
        try {
            service.openSeason("Players Championship", "Challenger League", "[\"WormTime\"]",
                    LongRunningEventService.monday("2027-02-01"), LongRunningEventService.monday("2027-01-25"),
                    names(tooMany), List.of());
            fail("21 players");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("20"));
        }
        assertEquals(0, service.events().size());
        try {
            LongRunningEventService.monday("2027-02-02");
            fail("Tuesday");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Monday"));
        }

        int[] ids = service.openSeason("Players Championship", "Challenger League", "[\"WormTime\"]",
                LongRunningEventService.monday("2027-02-01"), LongRunningEventService.monday("2027-01-25"),
                names(1, 2, 3, 4), names(5, 6));

        assertEquals(6, service.pairings(ids[0]).size());
        assertEquals("four players play four weeks: Series 5 is cut", 4, service.legs(ids[0]).size());
        assertEquals(4, service.participants(ids[0]).size());
        assertEquals("the Challenger follows the Championship's Series (#1430)", 4, service.legs(ids[1]).size());
        assertEquals(2, service.participants(ids[1]).size());
        assertEquals(0, service.pairings(ids[1]).size());
        assertTrue(service.isDirector(ids[0], "WormTime"));
        assertTrue(service.isDirector(ids[1], "WormTime"));

        LongRunningEventService restarted = new LongRunningEventService(repository);
        assertEquals("Players Championship", restarted.event(ids[0]).name());
        assertEquals(6, restarted.pairings(ids[0]).size());
        assertEquals(2, restarted.participants(ids[1]).size());
    }

    @Test
    public void aGameOpensTwoMondaysEarlyAndClosesAtTheEndOfItsWeek() {
        long start = 21 * PlayWindow.WEEK_MS;
        long end = start + PlayWindow.WEEK_MS - 1;
        assertTrue(PlayWindow.allows(start, end, PlayWindow.opens(start)));
        assertFalse(PlayWindow.allows(start, end, PlayWindow.opens(start) - 1));
        assertTrue(PlayWindow.allows(start, end, end));
        assertFalse(PlayWindow.allows(start, end, end + 1));
    }

    @Test
    public void theRunningRecordGrowsAfterEachFinishedGame() {
        EventPairing first = new EventPairing(1, 1, 1, 10, 11, 0L, 1L, PairingState.PLAYED, "1", 10, null, null, null);
        EventPairing second = new EventPairing(2, 1, 1, 12, 10, 2L, 3L, PairingState.FORFEIT, "2", 12, null, null, null);
        EventPairing later = new EventPairing(3, 1, 1, 10, 13, 4L, 5L, PairingState.PUBLISHED, null, null, null, null, null);
        java.util.Map<Integer, String> record = RunningRecord.afterEachGame(10, java.util.List.of(later, second, first));
        assertEquals("1-0", record.get(1));
        assertEquals("1-1", record.get(2));
        assertEquals(null, record.get(3));
    }

    @Test
    public void aPlaceholderKeepsTheScheduleWhenAnAccountIsAttached() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int[] ids = service.openSeason("Players Championship", "Challenger League", "[\"Admin\"]",
                LongRunningEventService.monday("2027-02-01"), LongRunningEventService.monday("2027-01-25"),
                List.of(new RosterName(null, "Alpha"), new RosterName(null, "Beta")),
                List.of(new RosterName(null, "Gamma")));
        EventParticipant alpha = service.participants(ids[0]).get(0);
        assertEquals(null, alpha.playerId());
        int seat = service.pairings(ids[0]).get(0).playerA();
        service.bindAccount(ids[0], alpha.id(), 50, "Admin");
        LongRunningEventService restarted = new LongRunningEventService(repository);
        assertEquals(Integer.valueOf(50), restarted.participants(ids[0]).get(0).playerId());
        assertEquals(seat, restarted.pairings(ids[0]).get(0).playerA());
        try {
            service.recordFinishedGame(restarted.pairings(ids[0]).get(0).id(), 50, 51, "9");
            fail("unbound opponent");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("not in this game"));
        }
    }

    @Test
    public void directorCanExtendSwapWithdrawAndOnlyOneTableOpens() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "", "[\"WormTime\"]", LeagueKind.CHAMPIONSHIP);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", "{}", 0L, 20 * LongRunningEventService.WEEK_MS - 1);
        int seat1 = service.addParticipant(eventId, 201, null);
        int seat2 = service.addParticipant(eventId, 202, null);
        int pairingId = service.addPublishedPairing(eventId, legId, seat1, seat2, 0L, LongRunningEventService.WEEK_MS - 1);

        assertTrue(service.isDirector(eventId, "WormTime"));
        assertFalse(service.isDirector(eventId, "Bill"));
        for (int token = 0; token < 3; token++)
            service.grantExtension(pairingId, seat1, "WormTime", "player asked", true);
        assertEquals(0, service.extensionsLeft(eventId, seat1));
        assertEquals(3, service.extensionsLeft(eventId, seat2));
        assertEquals(0L, service.pairing(pairingId).windowStart());
        assertEquals(4 * LongRunningEventService.WEEK_MS - 1, service.pairing(pairingId).windowEnd());
        try {
            service.grantExtension(pairingId, seat1, "WormTime", "player asked", true);
            fail("fourth token");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("tokens"));
        }

        int lastWeek = service.addLeg(eventId, 2, "premiere_ds2", "{}", 0L, LongRunningEventService.WEEK_MS - 1);
        int late = service.addPublishedPairing(eventId, lastWeek, seat1, seat2, 0L, LongRunningEventService.WEEK_MS - 1);
        try {
            service.grantExtension(late, seat2, "WormTime");
            fail("last week");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("last week"));
        }

        service.claimTable(pairingId);
        try {
            service.claimTable(pairingId);
            fail("second table");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already open"));
        }
        service.releaseTable(pairingId, "WormTime");
        service.claimTable(pairingId);
        service.recordFinishedGame(pairingId, 201, 202, "50");
        assertEquals(PairingState.PLAYED, service.pairing(pairingId).state());
        assertEquals(Integer.valueOf(seat1), service.pairing(pairingId).winnerId());

        service.withdraw(eventId, seat2, "WormTime", "dropped");
        assertEquals("a withdrawn player stays in the table", 2, service.standings(eventId).size());
        assertEquals(ParticipantStatus.WITHDRAWN, status(service, eventId, 202));
    }

    private static void assertLightSplit(int players, int low, int high) {
        int[] light = new int[players + 1];
        for (ChampionshipSchedule.Game game : ChampionshipSchedule.schedule(players(players))) {
            if (game.lightPlayerId() >= 1 && game.lightPlayerId() <= players)
                light[game.lightPlayerId()]++;
        }
        for (int player = 1; player <= players; player++)
            assertTrue("player " + player + " light " + light[player], light[player] == low || light[player] == high);
    }

    private static void assertSeries(int players, int... expected) {
        int[] weeks = ChampionshipSchedule.formatWeeks(players);
        assertEquals(expected.length, weeks.length);
        for (int i = 0; i < expected.length; i++)
            assertEquals(expected[i], weeks[i]);
    }

    private static Week20Pairing.Seed seed(int playerId, int light, int dark) {
        return new Week20Pairing.Seed(playerId, 0, 0, light, dark);
    }

    private static List<RosterName> names(int... ids) {
        List<RosterName> names = new ArrayList<>();
        for (int id : ids)
            names.add(new RosterName(id, String.valueOf(id)));
        return names;
    }

    private static List<RosterName> names(List<Integer> ids) {
        List<RosterName> names = new ArrayList<>();
        for (int id : ids)
            names.add(new RosterName(id, String.valueOf(id)));
        return names;
    }

    private static int seatId(LongRunningEventService service, int eventId, int accountId) {
        for (EventParticipant participant : service.participants(eventId)) {
            if (participant.playerId() != null && participant.playerId() == accountId)
                return participant.id();
        }
        throw new AssertionError("no seat for " + accountId);
    }

    private static List<Integer> players(int count) {
        List<Integer> ids = new ArrayList<>();
        for (int player = 1; player <= count; player++)
            ids.add(player);
        return ids;
    }

    private static int uniquePairs(List<ChampionshipSchedule.Game> games) {
        Set<String> pairs = new HashSet<>();
        for (ChampionshipSchedule.Game game : games) {
            pairs.add(Math.min(game.playerA(), game.playerB()) + "-" + Math.max(game.playerA(), game.playerB()));
        }
        return pairs.size();
    }

    private static Set<Integer> playersInRound(List<ChampionshipSchedule.Game> games, int round) {
        Set<Integer> playing = new HashSet<>();
        for (ChampionshipSchedule.Game game : games) {
            if (game.roundIndex() != round)
                continue;
            assertTrue(playing.add(game.playerA()));
            assertTrue(playing.add(game.playerB()));
        }
        return playing;
    }

    private static ParticipantStatus status(LongRunningEventService service, int eventId, int playerId) {
        for (EventParticipant participant : service.participants(eventId)) {
            if (participant.playerId() != null && participant.playerId() == playerId)
                return participant.status();
        }
        return null;
    }
}
