package com.gempukku.swccgo.lrevent;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class LongRunningEventServiceTests {
    @Test
    public void aRestartReloadsTheEventUnchanged() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "WormTime", "[\"td\"]", LeagueKind.CHAMPIONSHIP);
        service.addLeg(eventId, 1, "premiere_cc_m", "{}", 1L, 2L);
        service.addLeg(eventId, 2, "premiere_ds2", "{}", 3L, 4L);
        for (int playerId = 1; playerId <= 6; playerId++)
            service.addParticipant(eventId, playerId, "tier1");
        int legId = service.legs(eventId).get(0).id();
        service.addPublishedPairing(eventId, legId, 1, 2, 1L, 2L);
        service.addPublishedPairing(eventId, legId, 3, 4, 1L, 2L);
        service.addPublishedPairing(eventId, legId, 5, 6, 1L, 2L);

        LongRunningEventService restarted = new LongRunningEventService(repository);

        assertEquals("Players Championship", restarted.event(eventId).name());
        assertEquals(EventStatus.DRAFT, restarted.event(eventId).status());
        assertEquals(2, restarted.legs(eventId).size());
        assertEquals("premiere_ds2", restarted.legs(eventId).get(1).formatCode());
        assertEquals(6, restarted.participants(eventId).size());
        assertEquals(3, restarted.pairings(eventId).size());
        assertEquals(PairingState.PUBLISHED, restarted.pairings(eventId).get(0).state());
    }

    @Test
    public void voidingAPairingKeepsTheRowAndWritesAnAudit() {
        MemoryLongRunningEventRepository repository = new MemoryLongRunningEventRepository();
        LongRunningEventService service = new LongRunningEventService(repository);
        int eventId = service.createEvent("Players Championship", "", "[]", LeagueKind.CHAMPIONSHIP);
        int legId = service.addLeg(eventId, 1, "premiere_cc_m", "{}", 1L, 2L);
        int pairingId = service.addPublishedPairing(eventId, legId, 1, 2, 1L, 2L);

        service.voidPairing(pairingId, "WormTime", "player withdrew");

        EventPairing pairing = service.pairing(pairingId);
        assertNotNull(pairing);
        assertEquals(PairingState.VOID, pairing.state());
        // The pairing keeps its own marker (week 20, assigned); the reason goes in the audit (#1431 R2).
        assertEquals(null, pairing.reason());
        assertEquals(RecordedBy.TD, pairing.recordedBy());
        List<EventAudit> audit = service.audit(eventId);
        assertEquals(1, audit.size());
        assertEquals("WormTime", audit.get(0).actor());
        assertEquals("void-pairing", audit.get(0).action());
        assertEquals("PUBLISHED", LongRunningEventService.field(audit.get(0).beforeJson(), "state"));
        assertEquals("VOID", LongRunningEventService.field(audit.get(0).afterJson(), "state"));
        assertEquals("player withdrew", audit.get(0).note());
        assertEquals(Integer.valueOf(pairingId), audit.get(0).pairingId());

        LongRunningEventService restarted = new LongRunningEventService(repository);
        assertEquals(PairingState.VOID, restarted.pairing(pairingId).state());
        assertEquals(1, restarted.audit(eventId).size());
    }
}
