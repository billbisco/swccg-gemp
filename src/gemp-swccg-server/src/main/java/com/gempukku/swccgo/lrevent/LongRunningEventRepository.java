package com.gempukku.swccgo.lrevent;

import java.util.List;

/** Persistence for a long-running event. Nothing here deletes a row. */
public interface LongRunningEventRepository {
    int insertEvent(LongRunningEvent event);

    List<LongRunningEvent> listEvents();

    int insertLeg(EventLeg leg);

    List<EventLeg> listLegs(int eventId);

    /** A leg's settings or dates. The id and event stay. */
    void updateLeg(EventLeg leg);

    int insertParticipant(EventParticipant participant);

    void updateParticipant(EventParticipant participant);

    List<EventParticipant> listParticipants(int eventId);

    int insertEntry(FormatEntry entry);

    void updateEntry(FormatEntry entry);

    List<FormatEntry> listEntries(int eventId);

    int insertPairing(EventPairing pairing);

    void updatePairing(EventPairing pairing);

    List<EventPairing> listPairings(int eventId);

    int insertAudit(EventAudit audit);

    List<EventAudit> listAudit(int eventId);

    int insertToken(ExtensionToken token);

    List<ExtensionToken> listTokens(int eventId);
}
