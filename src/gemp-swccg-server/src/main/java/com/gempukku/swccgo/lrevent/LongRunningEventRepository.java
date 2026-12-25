package com.gempukku.swccgo.lrevent;

import java.util.List;

/** Persistence for a long-running event. Nothing here deletes a row. */
public interface LongRunningEventRepository {
    int insertEvent(LongRunningEvent event);

    List<LongRunningEvent> listEvents();

    /** An event's name, description, status, settings or director list. The id stays. */
    void updateEvent(LongRunningEvent event);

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

    /** When this account last opened its league notices (#1437), or 0. */
    long noticesSeen(int accountId);

    void markNoticesSeen(int accountId, long at);
}
