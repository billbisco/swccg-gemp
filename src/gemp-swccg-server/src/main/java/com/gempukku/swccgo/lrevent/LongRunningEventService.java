package com.gempukku.swccgo.lrevent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The in-memory copy of every long-running event. A new instance loads the
 * repository again, which is what a server restart does.
 */
public class LongRunningEventService {
    private final LongRunningEventRepository repository;
    private final Map<Integer, LongRunningEvent> events = new LinkedHashMap<>();
    private final Map<Integer, List<EventLeg>> legs = new LinkedHashMap<>();
    private final Map<Integer, List<EventParticipant>> participants = new LinkedHashMap<>();
    private final Map<Integer, List<EventPairing>> pairings = new LinkedHashMap<>();
    private final Map<Integer, List<EventAudit>> audits = new LinkedHashMap<>();
    private final Map<Integer, EventPairing> pairingById = new LinkedHashMap<>();

    public LongRunningEventService(LongRunningEventRepository repository) {
        this.repository = repository;
        reload();
    }

    public void reload() {
        events.clear();
        legs.clear();
        participants.clear();
        pairings.clear();
        audits.clear();
        pairingById.clear();
        for (LongRunningEvent event : repository.listEvents()) {
            events.put(event.id(), event);
            legs.put(event.id(), new ArrayList<>(repository.listLegs(event.id())));
            participants.put(event.id(), new ArrayList<>(repository.listParticipants(event.id())));
            List<EventPairing> stored = new ArrayList<>(repository.listPairings(event.id()));
            pairings.put(event.id(), stored);
            for (EventPairing pairing : stored)
                pairingById.put(pairing.id(), pairing);
            audits.put(event.id(), new ArrayList<>(repository.listAudit(event.id())));
        }
    }

    public int createEvent(String name, String description, String tdList) {
        int id = repository.insertEvent(new LongRunningEvent(0, name, description, EventStatus.DRAFT, "{}", tdList));
        reload();
        return id;
    }

    public int addLeg(int eventId, int order, String formatCode, String gameSetup, long windowStart, long windowEnd) {
        int id = repository.insertLeg(new EventLeg(0, eventId, order, formatCode, gameSetup, windowStart, windowEnd));
        reload();
        return id;
    }

    public int addParticipant(int eventId, int playerId, String tier) {
        int id = repository.insertParticipant(new EventParticipant(
                0, eventId, playerId, ParticipantStatus.ACTIVE, tier, System.currentTimeMillis(), null, null));
        reload();
        return id;
    }

    public int addPublishedPairing(int eventId, int legId, int playerA, int playerB, long windowStart, long windowEnd) {
        int id = repository.insertPairing(new EventPairing(
                0, eventId, legId, playerA, playerB, windowStart, windowEnd,
                PairingState.PUBLISHED, null, null, null, null));
        reload();
        return id;
    }

    /** Keeps the pairing row and records who voided it. */
    public void voidPairing(int pairingId, String actor, String reason) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), PairingState.VOID, current.gameId(),
                current.winnerId(), RecordedBy.TD, reason);
        repository.updatePairing(updated);
        repository.insertAudit(new EventAudit(
                0, current.eventId(), actor, System.currentTimeMillis(), "void-pairing",
                current.state().name(), PairingState.VOID.name() + " " + reason));
        reload();
    }

    public LongRunningEvent event(int eventId) {
        return events.get(eventId);
    }

    public List<EventLeg> legs(int eventId) {
        return List.copyOf(legs.getOrDefault(eventId, List.of()));
    }

    public List<EventParticipant> participants(int eventId) {
        return List.copyOf(participants.getOrDefault(eventId, List.of()));
    }

    public List<EventPairing> pairings(int eventId) {
        return List.copyOf(pairings.getOrDefault(eventId, List.of()));
    }

    public EventPairing pairing(int pairingId) {
        return pairingById.get(pairingId);
    }

    public List<EventAudit> audit(int eventId) {
        return List.copyOf(audits.getOrDefault(eventId, List.of()));
    }
}
