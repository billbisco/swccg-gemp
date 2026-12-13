package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** The director's roster: placeholder names and GEMP accounts in seats (swccg-guild/work#1431, Bill 12 Dec 2026). */
public class LeagueRosterTests {

    private static int[] season(LongRunningEventService service) {
        return service.openSeason("Players Championship", "Challenger League", "[\"WormTime\"]", 0L, 0L,
                List.of(new RosterName(null, "Ben Bigham"), new RosterName(11, "WormTime"),
                        new RosterName(12, "mandar1n"), new RosterName(13, "dd44")),
                List.of());
    }

    private static int seatCalled(LongRunningEventService service, int eventId, String label) {
        for (EventParticipant seat : service.participants(eventId)) {
            if (label.equals(seat.label()))
                return seat.id();
        }
        throw new AssertionError("no seat " + label);
    }

    @Test
    public void linkingAnAccountKeepsTheSeatsGamesAndRecord() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int championship = season(service)[0];
        int ben = seatCalled(service, championship, "Ben Bigham");
        EventPairing game = null;
        for (EventPairing pairing : service.pairings(championship)) {
            if (pairing.playerA() == ben || pairing.playerB() == ben)
                game = pairing;
        }
        int opponent = game.playerA() == ben ? game.playerB() : game.playerA();
        service.recordResult(game.id(), opponent, PairingState.PLAYED, RecordedBy.TD, "WormTime");
        int gamesBefore = service.pairings(championship).size();

        service.changeSeat(championship, ben, 77, null, "WormTime", "Ben Bigham", "Ben Bighams", "his GEMP name has an s");

        LongRunningEventService restarted = new LongRunningEventService(repository);
        assertEquals(Integer.valueOf(77), restarted.seatById(championship, ben).playerId());
        assertEquals(Integer.valueOf(ben), restarted.seatOf(championship, 77));
        assertEquals(gamesBefore, restarted.pairings(championship).size());
        for (Week20Pairing.Seed seed : restarted.standings(championship)) {
            if (seed.playerId() == ben)
                assertEquals("the loss stays with the seat", 1, seed.losses());
        }
        List<EventAudit> history = restarted.seatHistory(championship, ben);
        assertEquals("seat-added", history.get(0).action());
        assertEquals("seat-change", history.get(1).action());
        assertEquals("Ben Bigham", history.get(1).beforeJson());
        assertEquals("Ben Bighams", history.get(1).afterJson());
        assertEquals("his GEMP name has an s", history.get(1).note());
        assertEquals("WormTime", history.get(1).actor());
    }

    @Test
    public void aSeatCanGoBackToAPlaceholderAndAnAccountHoldsOneSeat() {
        LongRunningEventService service = new LongRunningEventService(new MemoryLongRunningEventRepository());
        int championship = season(service)[0];
        int ben = seatCalled(service, championship, "Ben Bigham");
        int worm = seatCalled(service, championship, "WormTime");

        try {
            service.changeSeat(championship, ben, 11, null, "WormTime", "Ben Bigham", "WormTime", null);
            fail("account 11 already has a seat");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already has a seat"));
        }
        // WormTime can't make it: a placeholder holds the seat until the replacement has an account.
        service.changeSeat(championship, worm, null, "New player", "WormTime", "WormTime", "New player", "dropped out");
        assertNull(service.seatById(championship, worm).playerId());
        assertEquals("New player", service.seatById(championship, worm).label());
        try {
            service.changeSeat(championship, ben, null, "new PLAYER", "WormTime", "Ben Bigham", "new PLAYER", null);
            fail("two placeholders with one name");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already called"));
        }
        try {
            service.changeSeat(championship, ben, null, "Ben Bigham", "WormTime", "Ben Bigham", "Ben Bigham", null);
            fail("no change");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("already"));
        }
    }

    @Test
    public void closeNamesAreFound() {
        List<String> gemp = List.of("Ben Bighams", "BenB", "Benjamin", "WormTime", "Bob", "dd44");

        List<String> ben = NameMatch.close("Ben Bigham", gemp, 5);
        assertEquals("Ben Bighams", ben.get(0));
        assertFalse(ben.contains("Bob"));
        assertEquals("WormTime", NameMatch.close("Worm Time", gemp, 5).get(0));
        assertEquals("WormTime", NameMatch.close("wormtime", gemp, 5).get(0));
        assertTrue(NameMatch.close("Zzyzx", gemp, 5).isEmpty());
        assertTrue(NameMatch.sameName("Worm Time", "WormTime"));
        assertFalse(NameMatch.sameName("Ben Bigham", "Ben Bighams"));
    }
}
