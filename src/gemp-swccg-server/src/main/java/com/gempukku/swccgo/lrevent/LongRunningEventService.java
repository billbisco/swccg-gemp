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
    static final long WEEK_MS = 7L * 24 * 60 * 60 * 1000;

    private final LongRunningEventRepository repository;
    private final Map<Integer, LongRunningEvent> events = new LinkedHashMap<>();
    private final Map<Integer, List<EventLeg>> legs = new LinkedHashMap<>();
    private final Map<Integer, List<EventParticipant>> participants = new LinkedHashMap<>();
    private final Map<Integer, List<FormatEntry>> entries = new LinkedHashMap<>();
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
        entries.clear();
        pairings.clear();
        audits.clear();
        pairingById.clear();
        for (LongRunningEvent event : repository.listEvents()) {
            events.put(event.id(), event);
            legs.put(event.id(), new ArrayList<>(repository.listLegs(event.id())));
            participants.put(event.id(), new ArrayList<>(repository.listParticipants(event.id())));
            entries.put(event.id(), new ArrayList<>(repository.listEntries(event.id())));
            List<EventPairing> stored = new ArrayList<>(repository.listPairings(event.id()));
            pairings.put(event.id(), stored);
            for (EventPairing pairing : stored)
                pairingById.put(pairing.id(), pairing);
            audits.put(event.id(), new ArrayList<>(repository.listAudit(event.id())));
        }
    }

    public int createEvent(String name, String description, String tdList, LeagueKind league) {
        int id = repository.insertEvent(new LongRunningEvent(
                0, name, description, EventStatus.DRAFT, league.scoringConfig(), tdList));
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
                PairingState.PUBLISHED, null, null, null, null, null));
        reload();
        return id;
    }

    /**
     * Publishes the Championship round robin and creates the five format legs.
     * Twenty players leave the last week of Reflections Gold empty.
     */
    public void publishChampionship(int eventId, long seasonStart) {
        LongRunningEvent event = requireEvent(eventId, LeagueKind.CHAMPIONSHIP);
        if (!legs(eventId).isEmpty() || !pairings(eventId).isEmpty())
            throw new IllegalArgumentException("Championship schedule already exists");
        List<Integer> players = activePlayerIds(eventId);
        List<ChampionshipSchedule.Game> games = ChampionshipSchedule.schedule(players);
        int[] weeks = ChampionshipSchedule.formatWeeks(players.size());
        boolean open = ChampionshipSchedule.hasOpenWeek(players.size());
        int[] legIds = new int[ChampionshipSchedule.FORMATS.size()];
        int cursor = 0;
        for (int format = 0; format < legIds.length; format++) {
            int calendar = weeks[format] + (open && format == legIds.length - 1 ? 1 : 0);
            long start = seasonStart + cursor * WEEK_MS;
            long end = start + calendar * WEEK_MS - 1;
            legIds[format] = repository.insertLeg(new EventLeg(
                    0, event.id(), format + 1, ChampionshipSchedule.FORMATS.get(format), "{}", start, end));
            cursor += calendar;
        }
        int round = -1;
        long roundStart = 0;
        for (ChampionshipSchedule.Game game : games) {
            if (game.roundIndex() != round) {
                round = game.roundIndex();
                roundStart = seasonStart + round * WEEK_MS;
            }
            repository.insertPairing(published(
                    event.id(), legIds[game.formatIndex()], game.playerA(), game.playerB(),
                    roundStart, roundStart + WEEK_MS - 1, game.lightPlayerId(), null));
        }
        audit(event.id(), "schedule", "publish-championship", players.size() + " players");
        reload();
    }

    /** The blank week. Refuses when that week already has a game. */
    public void publishWeek20(int eventId) {
        requireEvent(eventId, LeagueKind.CHAMPIONSHIP);
        EventLeg last = lastLeg(eventId);
        long[] window = openWindow(eventId, last);
        List<Week20Pairing.Seed> seeds = SeasonStandings.rank(activePlayerIds(eventId), pairings(eventId));
        for (Week20Pairing.Paired paired : Week20Pairing.pair(seeds)) {
            repository.insertPairing(published(
                    eventId, last.id(), paired.playerA(), paired.playerB(),
                    window[0], window[1], paired.lightPlayerId(), SeasonStandings.WEEK_20));
        }
        audit(eventId, "schedule", "publish-week-20", seeds.size() + " players");
        reload();
    }

    /** Creates the five Challenger formats, four weeks each. */
    public int openChallenger(String name, String description, String tdList, long seasonStart) {
        int eventId = createEvent(name, description, tdList, LeagueKind.CHALLENGER);
        for (int format = 0; format < ChampionshipSchedule.FORMATS.size(); format++) {
            long start = seasonStart + format * ChallengerSchedule.WEEKS * WEEK_MS;
            long end = start + ChallengerSchedule.WEEKS * WEEK_MS - 1;
            repository.insertLeg(new EventLeg(
                    0, eventId, format + 1, ChampionshipSchedule.FORMATS.get(format), "{}", start, end));
        }
        reload();
        return eventId;
    }

    public void enterFormat(int eventId, int legId, int playerId) {
        requireEvent(eventId, LeagueKind.CHALLENGER);
        requireActive(eventId, playerId);
        requireLeg(eventId, legId);
        for (FormatEntry entry : entries(eventId)) {
            if (entry.legId() == legId && entry.playerId() == playerId) {
                if (entry.status() != ParticipantStatus.ACTIVE)
                    repository.updateEntry(new FormatEntry(entry.id(), eventId, legId, playerId, ParticipantStatus.ACTIVE));
                reload();
                return;
            }
        }
        repository.insertEntry(new FormatEntry(0, eventId, legId, playerId, ParticipantStatus.ACTIVE));
        reload();
    }

    public void leaveFormat(int eventId, int legId, int playerId) {
        requireEvent(eventId, LeagueKind.CHALLENGER);
        for (FormatEntry entry : entries(eventId)) {
            if (entry.legId() == legId && entry.playerId() == playerId && entry.status() == ParticipantStatus.ACTIVE) {
                repository.updateEntry(new FormatEntry(entry.id(), eventId, legId, playerId, ParticipantStatus.WITHDRAWN));
                reload();
                return;
            }
        }
        throw new IllegalArgumentException("Player " + playerId + " is not in this format");
    }

    /** One game a week for the players who entered this format. */
    public void publishChallengerFormat(int eventId, int legId) {
        requireEvent(eventId, LeagueKind.CHALLENGER);
        EventLeg leg = requireLeg(eventId, legId);
        for (EventPairing pairing : pairings(eventId)) {
            if (pairing.legId() == legId && pairing.state() != PairingState.VOID)
                throw new IllegalArgumentException("Format schedule already exists");
        }
        List<Integer> players = new ArrayList<>();
        for (FormatEntry entry : entries(eventId)) {
            if (entry.legId() == legId && entry.status() == ParticipantStatus.ACTIVE)
                players.add(entry.playerId());
        }
        List<List<ChallengerSchedule.Game>> weeks = ChallengerSchedule.weeks(players);
        for (int week = 0; week < weeks.size(); week++) {
            long start = leg.windowStart() + week * WEEK_MS;
            long end = start + WEEK_MS - 1;
            for (ChallengerSchedule.Game game : weeks.get(week)) {
                repository.insertPairing(published(
                        eventId, legId, game.playerA(), game.playerB(), start, end, game.lightPlayerId(), null));
            }
        }
        audit(eventId, "schedule", "publish-format", leg.formatCode() + " " + players.size());
        reload();
    }

    /**
     * The incoming player takes the outgoing player's record and remaining games.
     * A Challenger who takes the seat is withdrawn from that league.
     */
    public void takeChampionshipSeat(int championshipId, int challengerId, int outgoingId, int incomingId, String actor) {
        requireEvent(championshipId, LeagueKind.CHAMPIONSHIP);
        requireEvent(challengerId, LeagueKind.CHALLENGER);
        if (outgoingId == incomingId)
            throw new IllegalArgumentException("A player cannot replace themselves");
        EventParticipant outgoing = requireParticipant(championshipId, outgoingId);
        if (participant(championshipId, incomingId) != null)
            throw new IllegalArgumentException("Player " + incomingId + " is already in the Championship");
        for (EventPairing pairing : pairings(championshipId)) {
            if (pairing.state() == PairingState.VOID)
                continue;
            if (pairing.playerA() != outgoingId && pairing.playerB() != outgoingId)
                continue;
            repository.updatePairing(rewrite(pairing, outgoingId, incomingId));
        }
        repository.updateParticipant(new EventParticipant(
                outgoing.id(), championshipId, outgoingId, ParticipantStatus.WITHDRAWN, outgoing.tier(),
                outgoing.joinedAt(), System.currentTimeMillis(), "replaced by " + incomingId));
        repository.insertParticipant(new EventParticipant(
                0, championshipId, incomingId, ParticipantStatus.ACTIVE, null, System.currentTimeMillis(), null, null));
        EventParticipant challenger = participant(challengerId, incomingId);
        if (challenger != null && challenger.status() == ParticipantStatus.ACTIVE) {
            repository.updateParticipant(new EventParticipant(
                    challenger.id(), challengerId, incomingId, ParticipantStatus.WITHDRAWN, challenger.tier(),
                    challenger.joinedAt(), System.currentTimeMillis(), "promoted"));
            audit(challengerId, actor, "promoted", String.valueOf(incomingId));
        }
        audit(championshipId, actor, "take-seat", outgoingId + " -> " + incomingId);
        reload();
    }

    /**
     * A finished league game. The same game id and winner a second time changes nothing.
     * A cancelled game never calls this.
     */
    public void recordFinishedGame(int pairingId, int winnerId, int loserId, String gameId) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() == PairingState.PLAYED
                && current.winnerId() != null && current.winnerId() == winnerId
                && gameId != null && gameId.equals(current.gameId()))
            return;
        if (current.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("Pairing is " + current.state());
        if (winnerId != current.playerA() && winnerId != current.playerB())
            throw new IllegalArgumentException("Winner is not in this game");
        int expectedLoser = winnerId == current.playerA() ? current.playerB() : current.playerA();
        if (loserId != expectedLoser)
            throw new IllegalArgumentException("Loser is not in this game");
        repository.updatePairing(new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), PairingState.PLAYED, gameId, winnerId,
                RecordedBy.AUTO, current.reason(), current.lightPlayerId()));
        audit(current.eventId(), "GEMP", "result", "played " + winnerId);
        reload();
    }

    public void recordResult(int pairingId, int winnerId, PairingState state, RecordedBy recordedBy, String actor) {
        if (state != PairingState.PLAYED && state != PairingState.FORFEIT)
            throw new IllegalArgumentException("Result must be played or forfeit");
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (winnerId != current.playerA() && winnerId != current.playerB())
            throw new IllegalArgumentException("Winner is not in this game");
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), state, current.gameId(), winnerId,
                recordedBy, current.reason(), current.lightPlayerId());
        repository.updatePairing(updated);
        audit(current.eventId(), actor, "result", current.state().name() + " -> " + state.name() + " " + winnerId);
        reload();
    }

    /** Keeps the pairing row and records who voided it. */
    public void voidPairing(int pairingId, String actor, String reason) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), PairingState.VOID, current.gameId(),
                current.winnerId(), RecordedBy.TD, reason, current.lightPlayerId());
        repository.updatePairing(updated);
        repository.insertAudit(new EventAudit(
                0, current.eventId(), actor, System.currentTimeMillis(), "void-pairing",
                current.state().name(), PairingState.VOID.name() + " " + reason));
        reload();
    }

    public List<Week20Pairing.Seed> standings(int eventId) {
        return SeasonStandings.rank(activePlayerIds(eventId), pairings(eventId));
    }

    public LongRunningEvent event(int eventId) {
        return events.get(eventId);
    }

    public List<LongRunningEvent> events() {
        return List.copyOf(events.values());
    }

    public List<EventLeg> legs(int eventId) {
        return List.copyOf(legs.getOrDefault(eventId, List.of()));
    }

    public List<EventParticipant> participants(int eventId) {
        return List.copyOf(participants.getOrDefault(eventId, List.of()));
    }

    public List<FormatEntry> entries(int eventId) {
        return List.copyOf(entries.getOrDefault(eventId, List.of()));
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

    private LongRunningEvent requireEvent(int eventId, LeagueKind league) {
        LongRunningEvent event = events.get(eventId);
        if (event == null)
            throw new IllegalArgumentException("No event " + eventId);
        if (event.scoringConfig() == null || !event.scoringConfig().contains(league.name()))
            throw new IllegalArgumentException("Event " + eventId + " is not " + league.name());
        return event;
    }

    private EventParticipant requireActive(int eventId, int playerId) {
        EventParticipant participant = requireParticipant(eventId, playerId);
        if (participant.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Player " + playerId + " is not active");
        return participant;
    }

    private EventParticipant requireParticipant(int eventId, int playerId) {
        EventParticipant participant = participant(eventId, playerId);
        if (participant == null)
            throw new IllegalArgumentException("Player " + playerId + " is not in event " + eventId);
        return participant;
    }

    private EventParticipant participant(int eventId, int playerId) {
        for (EventParticipant participant : participants.getOrDefault(eventId, List.of())) {
            if (participant.playerId() == playerId)
                return participant;
        }
        return null;
    }

    private EventLeg requireLeg(int eventId, int legId) {
        for (EventLeg leg : legs(eventId)) {
            if (leg.id() == legId)
                return leg;
        }
        throw new IllegalArgumentException("No leg " + legId);
    }

    private EventLeg lastLeg(int eventId) {
        EventLeg last = null;
        for (EventLeg leg : legs(eventId)) {
            if (last == null || leg.order() > last.order())
                last = leg;
        }
        if (last == null)
            throw new IllegalArgumentException("Event has no formats");
        return last;
    }

    private long[] openWindow(int eventId, EventLeg last) {
        int slots = (int) ((last.windowEnd() - last.windowStart() + 1) / WEEK_MS);
        for (int slot = slots - 1; slot >= 0; slot--) {
            long start = last.windowStart() + slot * WEEK_MS;
            long end = start + WEEK_MS - 1;
            boolean taken = false;
            for (EventPairing pairing : pairings(eventId)) {
                if (pairing.legId() == last.id() && pairing.state() != PairingState.VOID
                        && pairing.windowStart() == start)
                    taken = true;
            }
            if (!taken)
                return new long[]{start, end};
        }
        throw new IllegalArgumentException("No open week");
    }

    private List<Integer> activePlayerIds(int eventId) {
        List<Integer> ids = new ArrayList<>();
        for (EventParticipant participant : participants.getOrDefault(eventId, List.of())) {
            if (participant.status() == ParticipantStatus.ACTIVE)
                ids.add(participant.playerId());
        }
        return ids;
    }

    private void audit(int eventId, String actor, String action, String after) {
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), action, null, after));
    }

    private static EventPairing published(int eventId, int legId, int playerA, int playerB,
                                           long windowStart, long windowEnd, int lightPlayerId, String reason) {
        return new EventPairing(0, eventId, legId, playerA, playerB, windowStart, windowEnd,
                PairingState.PUBLISHED, null, null, null, reason, lightPlayerId);
    }

    private static EventPairing rewrite(EventPairing pairing, int outgoingId, int incomingId) {
        int playerA = pairing.playerA() == outgoingId ? incomingId : pairing.playerA();
        int playerB = pairing.playerB() == outgoingId ? incomingId : pairing.playerB();
        Integer winner = pairing.winnerId();
        if (winner != null && winner == outgoingId)
            winner = incomingId;
        Integer light = pairing.lightPlayerId();
        if (light != null && light == outgoingId)
            light = incomingId;
        return new EventPairing(
                pairing.id(), pairing.eventId(), pairing.legId(), playerA, playerB,
                pairing.windowStart(), pairing.windowEnd(), pairing.state(), pairing.gameId(),
                winner, pairing.recordedBy(), pairing.reason(), light);
    }
}
