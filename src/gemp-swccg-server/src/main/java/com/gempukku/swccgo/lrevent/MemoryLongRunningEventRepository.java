package com.gempukku.swccgo.lrevent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** In-memory store used by tests and as the shape the database store must match. */
public class MemoryLongRunningEventRepository implements LongRunningEventRepository {
    private final AtomicInteger ids = new AtomicInteger(1);
    private final List<LongRunningEvent> events = new ArrayList<>();
    private final List<EventLeg> legs = new ArrayList<>();
    private final List<EventParticipant> participants = new ArrayList<>();
    private final List<FormatEntry> entries = new ArrayList<>();
    private final List<EventPairing> pairings = new ArrayList<>();
    private final List<EventAudit> audits = new ArrayList<>();
    private final List<ExtensionToken> tokens = new ArrayList<>();

    @Override
    public synchronized int insertEvent(LongRunningEvent event) {
        int id = ids.getAndIncrement();
        events.add(new LongRunningEvent(id, event.name(), event.description(), event.status(), event.scoringConfig(), event.tdList()));
        return id;
    }

    @Override
    public synchronized List<LongRunningEvent> listEvents() {
        return List.copyOf(events);
    }

    @Override
    public synchronized void updateEvent(LongRunningEvent event) {
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).id() == event.id())
                events.set(i, event);
        }
    }

    @Override
    public synchronized int insertLeg(EventLeg leg) {
        int id = ids.getAndIncrement();
        legs.add(new EventLeg(id, leg.eventId(), leg.order(), leg.formatCode(), leg.gameSetup(), leg.windowStart(), leg.windowEnd()));
        return id;
    }

    @Override
    public synchronized List<EventLeg> listLegs(int eventId) {
        List<EventLeg> found = new ArrayList<>();
        for (EventLeg leg : legs)
            if (leg.eventId() == eventId)
                found.add(leg);
        return found;
    }

    @Override
    public synchronized void updateLeg(EventLeg leg) {
        for (int i = 0; i < legs.size(); i++) {
            if (legs.get(i).id() == leg.id()) {
                legs.set(i, leg);
                return;
            }
        }
        throw new IllegalArgumentException("No leg " + leg.id());
    }

    @Override
    public synchronized int insertParticipant(EventParticipant participant) {
        int id = ids.getAndIncrement();
        participants.add(new EventParticipant(id, participant.eventId(), participant.playerId(), participant.label(),
                participant.status(), participant.tier(), participant.joinedAt(), participant.withdrawnAt(), participant.notes()));
        return id;
    }

    @Override
    public synchronized List<EventParticipant> listParticipants(int eventId) {
        List<EventParticipant> found = new ArrayList<>();
        for (EventParticipant participant : participants)
            if (participant.eventId() == eventId)
                found.add(participant);
        return found;
    }

    @Override
    public synchronized void updateParticipant(EventParticipant participant) {
        for (int i = 0; i < participants.size(); i++) {
            if (participants.get(i).id() == participant.id()) {
                participants.set(i, participant);
                return;
            }
        }
        throw new IllegalArgumentException("No participant " + participant.id());
    }

    @Override
    public synchronized int insertEntry(FormatEntry entry) {
        int id = ids.getAndIncrement();
        entries.add(new FormatEntry(id, entry.eventId(), entry.legId(), entry.playerId(), entry.status()));
        return id;
    }

    @Override
    public synchronized void updateEntry(FormatEntry entry) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id() == entry.id()) {
                entries.set(i, entry);
                return;
            }
        }
        throw new IllegalArgumentException("No format entry " + entry.id());
    }

    @Override
    public synchronized List<FormatEntry> listEntries(int eventId) {
        List<FormatEntry> found = new ArrayList<>();
        for (FormatEntry entry : entries)
            if (entry.eventId() == eventId)
                found.add(entry);
        return found;
    }

    @Override
    public synchronized int insertPairing(EventPairing pairing) {
        int id = ids.getAndIncrement();
        pairings.add(copy(id, pairing));
        return id;
    }

    @Override
    public synchronized void updatePairing(EventPairing pairing) {
        for (int i = 0; i < pairings.size(); i++) {
            if (pairings.get(i).id() == pairing.id()) {
                pairings.set(i, pairing);
                return;
            }
        }
        throw new IllegalArgumentException("No pairing " + pairing.id());
    }

    @Override
    public synchronized List<EventPairing> listPairings(int eventId) {
        List<EventPairing> found = new ArrayList<>();
        for (EventPairing pairing : pairings)
            if (pairing.eventId() == eventId)
                found.add(pairing);
        return found;
    }

    @Override
    public synchronized int insertAudit(EventAudit audit) {
        int id = ids.getAndIncrement();
        audits.add(new EventAudit(id, audit.eventId(), audit.actor(), audit.at(), audit.action(), audit.beforeJson(), audit.afterJson(), audit.seatId(), audit.note(), audit.pairingId()));
        return id;
    }

    @Override
    public synchronized List<EventAudit> listAudit(int eventId) {
        List<EventAudit> found = new ArrayList<>();
        for (EventAudit audit : audits)
            if (audit.eventId() == eventId)
                found.add(audit);
        return found;
    }

    @Override
    public synchronized int insertToken(ExtensionToken token) {
        int id = ids.getAndIncrement();
        tokens.add(new ExtensionToken(id, token.eventId(), token.seatId(), token.pairingId(), token.at(), token.actor()));
        return id;
    }

    @Override
    public synchronized List<ExtensionToken> listTokens(int eventId) {
        List<ExtensionToken> found = new ArrayList<>();
        for (ExtensionToken token : tokens)
            if (token.eventId() == eventId)
                found.add(token);
        return found;
    }

    private final java.util.Map<Integer, Long> seen = new java.util.HashMap<>();

    @Override
    public synchronized long noticesSeen(int accountId) {
        return seen.getOrDefault(accountId, 0L);
    }

    @Override
    public synchronized void markNoticesSeen(int accountId, long at) {
        seen.put(accountId, at);
    }

    private static EventPairing copy(int id, EventPairing pairing) {
        return new EventPairing(id, pairing.eventId(), pairing.legId(), pairing.playerA(), pairing.playerB(),
                pairing.windowStart(), pairing.windowEnd(), pairing.state(), pairing.gameId(), pairing.winnerId(),
                pairing.recordedBy(), pairing.reason(), pairing.lightPlayerId());
    }
}
