package com.gempukku.swccgo.lrevent;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The in-memory copy of every long-running event. A new instance loads the
 * repository again, which is what a server restart does.
 * <p>
 * Every public method holds the service lock, so hall requests and game-end callbacks never
 * see a half-reloaded copy (swccg-guild/work#1428). Pairings, results and tokens always hold
 * seat IDs ({@code lr_participant.id}); an account is turned into its seat once, by
 * {@link #seatOf(int, int)}, and no method accepts "a seat or an account".
 */
public class LongRunningEventService {
    static final long WEEK_MS = 7L * 24 * 60 * 60 * 1000;
    /** One-week extensions a player can be granted in a season. Not usable in the last week of a format. */
    public static final int EXTENSIONS = 3;
    /** Stored on the pairing until the game finishes, so a second table cannot be opened. */
    public static final String TABLE_OPEN = "open";

    private final LongRunningEventRepository repository;
    private final Map<Integer, LongRunningEvent> events = new LinkedHashMap<>();
    private final Map<Integer, List<EventLeg>> legs = new LinkedHashMap<>();
    private final Map<Integer, List<EventParticipant>> participants = new LinkedHashMap<>();
    private final Map<Integer, List<FormatEntry>> entries = new LinkedHashMap<>();
    private final Map<Integer, List<EventPairing>> pairings = new LinkedHashMap<>();
    private final Map<Integer, List<EventAudit>> audits = new LinkedHashMap<>();
    private final Map<Integer, List<ExtensionToken>> tokens = new LinkedHashMap<>();
    private final Map<Integer, EventPairing> pairingById = new LinkedHashMap<>();

    public LongRunningEventService(LongRunningEventRepository repository) {
        this.repository = repository;
        reload();
    }

    public synchronized void reload() {
        events.clear();
        legs.clear();
        participants.clear();
        entries.clear();
        pairings.clear();
        audits.clear();
        tokens.clear();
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
            tokens.put(event.id(), new ArrayList<>(repository.listTokens(event.id())));
        }
    }

    public synchronized int createEvent(String name, String description, String tdList, LeagueKind league) {
        int id = repository.insertEvent(new LongRunningEvent(
                0, name, description, EventStatus.DRAFT, league.scoringConfig(new java.security.SecureRandom().nextLong()), tdList));
        reload();
        return id;
    }

    public synchronized int addLeg(int eventId, int order, String formatCode, String gameSetup, long windowStart, long windowEnd) {
        int id = repository.insertLeg(new EventLeg(0, eventId, order, formatCode, gameSetup, windowStart, windowEnd));
        reload();
        return id;
    }

    public synchronized int addParticipant(int eventId, int playerId, String tier) {
        int id = repository.insertParticipant(new EventParticipant(
                0, eventId, playerId, null, ParticipantStatus.ACTIVE, tier, System.currentTimeMillis(), null, null));
        reload();
        return id;
    }

    public synchronized int addPublishedPairing(int eventId, int legId, int playerA, int playerB, long windowStart, long windowEnd) {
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
    public synchronized void publishChampionship(int eventId, long seasonStart) {
        LongRunningEvent event = requireEvent(eventId, LeagueKind.CHAMPIONSHIP);
        if (!legs(eventId).isEmpty() || !pairings(eventId).isEmpty())
            throw new IllegalArgumentException("Championship schedule already exists");
        List<Integer> players = activeSeatIds(eventId);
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

    /**
     * The final week, paired from the standings. Refused until every earlier game is played,
     * forfeited or voided, and refused when the final week already has games.
     */
    public synchronized void publishWeek20(int eventId) {
        requireEvent(eventId, LeagueKind.CHAMPIONSHIP);
        for (EventPairing pairing : pairings(eventId)) {
            if (SeasonStandings.isFinalWeek(pairing) && pairing.state() != PairingState.VOID)
                throw new IllegalArgumentException("The final week is already published");
        }
        int unplayed = 0;
        for (EventPairing pairing : pairings(eventId)) {
            if (pairing.state() == PairingState.PUBLISHED)
                unplayed++;
        }
        if (unplayed > 0)
            throw new IllegalArgumentException("The final week is paired from the standings. "
                    + unplayed + " earlier game" + (unplayed == 1 ? " is" : "s are") + " not played yet.");
        EventLeg last = lastLeg(eventId);
        long[] window = openWindow(eventId, last);
        List<Week20Pairing.Seed> seeds = SeasonStandings.rank(activeSeatIds(eventId), pairings(eventId), seed(eventId), false);
        if (seeds.size() % 2 != 0)
            throw new IllegalArgumentException("Week 20 needs an even field. Fill the open seat first.");
        for (Week20Pairing.Paired paired : Week20Pairing.pair(seeds)) {
            repository.insertPairing(published(
                    eventId, last.id(), paired.playerA(), paired.playerB(),
                    window[0], window[1], paired.lightPlayerId(), SeasonStandings.WEEK_20));
        }
        audit(eventId, "schedule", "publish-week-20", seeds.size() + " players");
        reload();
    }

    /** Monday 00:00 in Eastern time. The season calendars are counted in those weeks. */
    public static long monday(String day) {
        LocalDate date;
        try {
            date = LocalDate.parse(day);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Use a Monday, written as YYYY-MM-DD");
        }
        if (date.getDayOfWeek() != DayOfWeek.MONDAY)
            throw new IllegalArgumentException("The season starts on a Monday");
        return date.atStartOfDay(ZoneId.of("America/New_York")).toInstant().toEpochMilli();
    }

    /**
     * Opens both leagues. The Championship list is scheduled at once.
     * Challenger players are on the roster and join the formats they want.
     * Returns the Championship id, then the Challenger id.
     */
    public synchronized int[] openSeason(String championshipName, String challengerName, String tdList,
                            long championshipStart, long challengerStart,
                            List<RosterName> championshipPlayers, List<RosterName> challengerPlayers) {
        if (championshipPlayers == null || championshipPlayers.isEmpty())
            throw new IllegalArgumentException("Name the Championship players");
        if (championshipPlayers.size() > ChampionshipSchedule.FULL_FIELD)
            throw new IllegalArgumentException("The Championship holds 20 players. Put the rest in the Challenger League.");
        if (championshipPlayers.size() < 2 || championshipPlayers.size() % 2 != 0)
            throw new IllegalArgumentException("Championship field must be an even number from 2 to 20");
        rejectDuplicates(championshipPlayers, challengerPlayers);
        int championshipId = createEvent(blank(championshipName, "Players Championship"), "", tdList, LeagueKind.CHAMPIONSHIP);
        for (RosterName name : championshipPlayers)
            addSeat(championshipId, name);
        publishChampionship(championshipId, championshipStart);
        int challengerId = openChallenger(blank(challengerName, "Challenger League"), "", tdList, challengerStart);
        if (challengerPlayers != null) {
            for (RosterName name : challengerPlayers)
                addSeat(challengerId, name);
        }
        return new int[]{championshipId, challengerId};
    }

    /** Puts an account on a placeholder seat. The schedule and the wins stay on the seat. */
    public synchronized void bindAccount(int eventId, int seatId, int accountId, String actor) {
        EventParticipant seat = seat(eventId, seatId);
        if (seat == null || seat.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("No seat " + seatId);
        EventParticipant taken = seatByAccount(eventId, accountId);
        if (taken != null && taken.id() != seatId && taken.status() == ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("That account is already in this league");
        repository.updateParticipant(copySeat(seat, accountId, seat.status(), seat.withdrawnAt(), seat.notes()));
        audit(eventId, actor, "bind", seatId + " -> " + accountId);
        reload();
    }

    /**
     * The director puts someone in a seat: a GEMP account, or a placeholder name for a player who has no
     * account yet. The seat keeps its games and record. Only directors do this (Bill, 12 Dec 2026, #1431).
     *
     * @param accountId   the GEMP account, or null for a placeholder
     * @param placeholder the placeholder name; ignored when an account is given
     * @param fromName    the name shown before the change, for the seat's history
     * @param toName      the name shown after it
     */
    public synchronized void changeSeat(int eventId, int seatId, Integer accountId, String placeholder,
                                        String actor, String fromName, String toName, String note) {
        EventParticipant seat = seat(eventId, seatId);
        if (seat == null || seat.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Seat " + seatId + " is not active in this league");
        String label = seat.label();
        if (accountId != null) {
            EventParticipant taken = seatByAccount(eventId, accountId);
            if (taken != null && taken.id() != seatId && taken.status() == ParticipantStatus.ACTIVE)
                throw new IllegalArgumentException(toName + " already has a seat in this league");
        } else {
            label = placeholder == null ? "" : placeholder.trim();
            if (label.isEmpty())
                throw new IllegalArgumentException("Type a GEMP name or a placeholder name");
            if (label.length() > 64)
                throw new IllegalArgumentException("A placeholder name can be at most 64 characters");
            for (EventParticipant other : participants.getOrDefault(eventId, List.of())) {
                if (other.id() != seatId && other.status() == ParticipantStatus.ACTIVE
                        && other.playerId() == null && label.equalsIgnoreCase(other.label()))
                    throw new IllegalArgumentException("Another seat is already called " + label);
            }
        }
        if (java.util.Objects.equals(accountId, seat.playerId()) && java.util.Objects.equals(label, seat.label()))
            throw new IllegalArgumentException("That is who is in the seat already");
        repository.updateParticipant(new EventParticipant(seat.id(), eventId, accountId, label, seat.status(),
                seat.tier(), seat.joinedAt(), seat.withdrawnAt(), seat.notes()));
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "seat-change",
                fromName, toName, seatId, note == null || note.isBlank() ? null : note.trim()));
        reload();
    }

    /** Who has sat in this seat, oldest first. */
    public synchronized List<EventAudit> seatHistory(int eventId, int seatId) {
        List<EventAudit> rows = new ArrayList<>();
        for (EventAudit row : audits.getOrDefault(eventId, List.of())) {
            if (row.seatId() != null && row.seatId() == seatId)
                rows.add(row);
        }
        return rows;
    }

    /** A late Challenger name. It can be a placeholder. */
    public synchronized void addRosterLine(int eventId, RosterName name) {
        requireEvent(eventId, LeagueKind.CHALLENGER);
        if (name.accountId() != null)
            addChallengerPlayer(eventId, name.accountId());
        else
            addSeat(eventId, name);
    }

    /** A late arrival joins the Challenger League, not the published Championship schedule. */
    public synchronized void addChallengerPlayer(int eventId, int playerId) {
        requireEvent(eventId, LeagueKind.CHALLENGER);
        for (LongRunningEvent other : events()) {
            if (other.id() == eventId)
                continue;
            EventParticipant existing = participant(other.id(), playerId);
            if (existing != null && existing.status() == ParticipantStatus.ACTIVE)
                throw new IllegalArgumentException("That player is already in " + other.name());
        }
        EventParticipant current = participant(eventId, playerId);
        if (current != null && current.status() == ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("That player is already in this league");
        if (current != null) {
            repository.updateParticipant(copySeat(current, playerId, ParticipantStatus.ACTIVE, null, null));
            reload();
            return;
        }
        addParticipant(eventId, playerId, null);
    }

    private static String blank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    /** Creates the five Challenger formats, four weeks each. */
    public synchronized int openChallenger(String name, String description, String tdList, long seasonStart) {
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

    public synchronized void enterFormat(int eventId, int legId, int playerId) {
        requireEvent(eventId, LeagueKind.CHALLENGER);
        EventParticipant seat = requireAccount(eventId, playerId);
        requireLeg(eventId, legId);
        for (FormatEntry entry : entries(eventId)) {
            if (entry.legId() == legId && entry.playerId() == seat.id()) {
                if (entry.status() != ParticipantStatus.ACTIVE)
                    repository.updateEntry(new FormatEntry(entry.id(), eventId, legId, seat.id(), ParticipantStatus.ACTIVE));
                reload();
                return;
            }
        }
        repository.insertEntry(new FormatEntry(0, eventId, legId, seat.id(), ParticipantStatus.ACTIVE));
        reload();
    }

    public synchronized void leaveFormat(int eventId, int legId, int playerId) {
        requireEvent(eventId, LeagueKind.CHALLENGER);
        EventParticipant seat = requireAccount(eventId, playerId);
        for (FormatEntry entry : entries(eventId)) {
            if (entry.legId() == legId && entry.playerId() == seat.id() && entry.status() == ParticipantStatus.ACTIVE) {
                repository.updateEntry(new FormatEntry(entry.id(), eventId, legId, seat.id(), ParticipantStatus.WITHDRAWN));
                reload();
                return;
            }
        }
        throw new IllegalArgumentException("Player " + playerId + " is not in this format");
    }

    /** One game a week for the players who entered this format. */
    public synchronized void publishChallengerFormat(int eventId, int legId) {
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
    public synchronized void takeChampionshipSeat(int championshipId, int challengerId, int outgoingSeatId, int incomingId, String actor) {
        requireEvent(championshipId, LeagueKind.CHAMPIONSHIP);
        requireEvent(challengerId, LeagueKind.CHALLENGER);
        EventParticipant outgoing = seat(championshipId, outgoingSeatId);
        if (outgoing == null || outgoing.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Seat " + outgoingSeatId + " is not active in event " + championshipId);
        int outgoingId = outgoing.id();
        if (outgoing.playerId() != null && outgoing.playerId() == incomingId)
            throw new IllegalArgumentException("A player cannot replace themselves");
        EventParticipant already = seatByAccount(championshipId, incomingId);
        if (already != null && already.id() != outgoing.id() && already.status() == ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Player " + incomingId + " is already in the Championship");
        repository.updateParticipant(copySeat(outgoing, incomingId, ParticipantStatus.ACTIVE, null, outgoing.notes()));
        EventParticipant challenger = seatByAccount(challengerId, incomingId);
        if (challenger != null && challenger.status() == ParticipantStatus.ACTIVE) {
            repository.updateParticipant(copySeat(challenger, challenger.playerId(), ParticipantStatus.WITHDRAWN,
                    System.currentTimeMillis(), "promoted"));
            audit(challengerId, actor, "promoted", String.valueOf(incomingId));
        }
        audit(championshipId, actor, "take-seat", outgoingId + " -> " + incomingId);
        reload();
    }

    /**
     * A finished league game. The same game id and winner a second time changes nothing.
     * A cancelled game never calls this.
     */
    public synchronized void recordFinishedGame(int pairingId, int winnerAccountId, int loserAccountId, String gameId) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        int winnerId = winnerAccountId;
        int winnerSeat = accountSeatIn(current, winnerAccountId);
        int loserSeat = accountSeatIn(current, loserAccountId);
        if (current.state() == PairingState.PLAYED
                && current.winnerId() != null && current.winnerId() == winnerSeat
                && gameId != null && gameId.equals(current.gameId()))
            return;
        if (current.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("Pairing is " + current.state());
        int expectedLoser = winnerSeat == current.playerA() ? current.playerB() : current.playerA();
        if (loserSeat != expectedLoser)
            throw new IllegalArgumentException("Loser is not in this game");
        repository.updatePairing(new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), PairingState.PLAYED, gameId, winnerSeat,
                RecordedBy.AUTO, current.reason(), current.lightPlayerId()));
        audit(current.eventId(), "GEMP", "result", "played " + winnerId);
        reload();
    }

    public synchronized void recordResult(int pairingId, int winnerSeatId, PairingState state, RecordedBy recordedBy, String actor) {
        if (state != PairingState.PLAYED && state != PairingState.FORFEIT)
            throw new IllegalArgumentException("Result must be played or forfeit");
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        int winnerSeat = requireSeatIn(current, winnerSeatId);
        int winnerId = winnerSeatId;
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), state, current.gameId(), winnerSeat,
                recordedBy, current.reason(), current.lightPlayerId());
        repository.updatePairing(updated);
        repository.insertAudit(new EventAudit(0, current.eventId(), actor, System.currentTimeMillis(), "result",
                current.state().name() + (current.winnerId() == null ? "" : " seat " + current.winnerId()),
                state.name() + " seat " + winnerId));
        reload();
    }

    /** Refuses a league table outside the early window and the scheduled week. */
    public synchronized void assertPlayable(int pairingId, long now) {
        EventPairing pairing = pairingById.get(pairingId);
        if (pairing == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (pairing.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("Pairing is " + pairing.state());
        if (now < PlayWindow.opens(pairing.windowStart()))
            throw new IllegalArgumentException("This game opens two weeks before its Monday");
        if (now > pairing.windowEnd())
            throw new IllegalArgumentException("This game's week has ended");
    }

    /** One open table per pairing. A second Play is refused until a director releases it. */
    public synchronized void claimTable(int pairingId) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("Pairing is " + current.state());
        if (current.gameId() != null)
            throw new IllegalArgumentException("A table is already open for this game");
        repository.updatePairing(copyGameId(current, TABLE_OPEN));
        reload();
    }

    public synchronized void releaseTable(int pairingId, String actor) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() != PairingState.PUBLISHED || !TABLE_OPEN.equals(current.gameId()))
            throw new IllegalArgumentException("No open table");
        repository.updatePairing(copyGameId(current, null));
        audit(current.eventId(), actor, "release-table", String.valueOf(pairingId));
        reload();
    }

    /** Moves one published game forward a week and spends one of that player's three tokens. */
    public synchronized void grantExtension(int pairingId, int seatId, String actor) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("Pairing is " + current.state());
        requireSeatIn(current, seatId);
        if (TABLE_OPEN.equals(current.gameId()))
            throw new IllegalArgumentException("Release the open table before moving the week");
        EventLeg leg = requireLeg(current.eventId(), current.legId());
        if (current.windowStart() + WEEK_MS > leg.windowEnd())
            throw new IllegalArgumentException("No extension in the last week of a format");
        if (extensionsLeft(current.eventId(), seatId) <= 0)
            throw new IllegalArgumentException("No extension tokens left");
        repository.updatePairing(new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd() + WEEK_MS, current.state(),
                current.gameId(), current.winnerId(), RecordedBy.TD, current.reason(), current.lightPlayerId()));
        repository.insertToken(new ExtensionToken(0, current.eventId(), seatId, pairingId, System.currentTimeMillis(), actor));
        audit(current.eventId(), actor, "extension", "seat " + seatId + " pairing " + pairingId);
        reload();
    }

    /** Tokens this seat has left, counted from the token ledger. */
    public synchronized int extensionsLeft(int eventId, int seatId) {
        int used = 0;
        for (ExtensionToken token : tokens.getOrDefault(eventId, List.of())) {
            if (token.seatId() == seatId)
                used++;
        }
        return Math.max(0, EXTENSIONS - used);
    }

    /** The seat stays empty and the remaining games stay published for a replacement. */
    public synchronized void withdraw(int eventId, int seatId, String actor, String reason) {
        EventParticipant current = seat(eventId, seatId);
        if (current == null || current.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Seat " + seatId + " is not active");
        int playerId = seatId;
        repository.updateParticipant(copySeat(current, current.playerId(), ParticipantStatus.WITHDRAWN,
                System.currentTimeMillis(), reason));
        audit(eventId, actor, "withdraw", playerId + " " + reason);
        reload();
    }

    /** Light and Dark trade places. Only before the game is played. */
    public synchronized void swapSides(int pairingId, String actor) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() != PairingState.PUBLISHED || current.lightPlayerId() == null)
            throw new IllegalArgumentException("Sides can be swapped before the game");
        int light = current.lightPlayerId() == current.playerA() ? current.playerB() : current.playerA();
        repository.updatePairing(new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), current.state(), current.gameId(),
                current.winnerId(), RecordedBy.TD, current.reason(), light));
        audit(current.eventId(), actor, "swap-sides", String.valueOf(pairingId));
        reload();
    }

    /** A director-assigned game. It does not have to be part of the generated schedule. */
    public synchronized int assignPairing(int eventId, int legId, int playerA, int playerB, int lightPlayerId, String actor) {
        if (playerA == playerB)
            throw new IllegalArgumentException("A player cannot face themselves");
        requireActiveSeat(eventId, playerA);
        requireActiveSeat(eventId, playerB);
        EventLeg leg = requireLeg(eventId, legId);
        if (lightPlayerId != playerA && lightPlayerId != playerB)
            throw new IllegalArgumentException("Light must be one of the two players");
        long start = leg.windowStart();
        long now = System.currentTimeMillis();
        if (now > start && now < leg.windowEnd())
            start = start + ((now - start) / WEEK_MS) * WEEK_MS;
        int id = repository.insertPairing(published(
                eventId, legId, playerA, playerB, start, start + WEEK_MS - 1, lightPlayerId, "assigned"));
        audit(eventId, actor, "assign", playerA + " vs " + playerB);
        reload();
        return id;
    }

    public synchronized boolean isDirector(int eventId, String name) {
        LongRunningEvent event = events.get(eventId);
        if (event == null || name == null || event.tdList() == null)
            return false;
        String body = event.tdList().replace("[", "").replace("]", "").replace("\"", "");
        for (String part : body.split(",")) {
            if (name.equals(part.trim()))
                return true;
        }
        return false;
    }

    /** Keeps the pairing row and records who voided it. */
    public synchronized void voidPairing(int pairingId, String actor, String reason) {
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

    /** Every seat, withdrawn ones included, with every week counted (#1434). */
    public synchronized List<Week20Pairing.Seed> standings(int eventId) {
        return SeasonStandings.rank(allSeatIds(eventId), pairings(eventId), seed(eventId));
    }

    /** The seat this account holds in the event, or null. */
    public synchronized Integer seatOf(int eventId, int accountId) {
        EventParticipant seat = seatByAccount(eventId, accountId);
        return seat == null ? null : seat.id();
    }

    public synchronized EventParticipant seatById(int eventId, int seatId) {
        return seat(eventId, seatId);
    }

    /** The event's stored tie-break seed. Events made before the seed existed use their ID. */
    long seed(int eventId) {
        LongRunningEvent event = events.get(eventId);
        if (event != null && event.scoringConfig() != null) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"seed\":(-?\\d+)").matcher(event.scoringConfig());
            if (m.find())
                return Long.parseLong(m.group(1));
        }
        return eventId;
    }

    public synchronized LongRunningEvent event(int eventId) {
        return events.get(eventId);
    }

    public synchronized List<LongRunningEvent> events() {
        return List.copyOf(events.values());
    }

    public synchronized List<EventLeg> legs(int eventId) {
        return List.copyOf(legs.getOrDefault(eventId, List.of()));
    }

    public synchronized List<EventParticipant> participants(int eventId) {
        return List.copyOf(participants.getOrDefault(eventId, List.of()));
    }

    public synchronized List<FormatEntry> entries(int eventId) {
        return List.copyOf(entries.getOrDefault(eventId, List.of()));
    }

    public synchronized List<EventPairing> pairings(int eventId) {
        return List.copyOf(pairings.getOrDefault(eventId, List.of()));
    }

    public synchronized EventPairing pairing(int pairingId) {
        return pairingById.get(pairingId);
    }

    /** Finished games this account's seat has in the pairing's season. A forfeit does not count. */
    public synchronized int playedGames(int pairingId, int accountId) {
        EventPairing pairing = pairingById.get(pairingId);
        if (pairing == null)
            return 0;
        EventParticipant seat = seatByAccount(pairing.eventId(), accountId);
        if (seat == null)
            return 0;
        return SeasonGames.played(seat.id(), pairings.getOrDefault(pairing.eventId(), List.of()));
    }

    public synchronized String eventName(int pairingId) {
        EventPairing pairing = pairingById.get(pairingId);
        if (pairing == null)
            return null;
        LongRunningEvent event = events.get(pairing.eventId());
        return event == null ? null : event.name();
    }

    public synchronized List<EventAudit> audit(int eventId) {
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

    private EventParticipant requireActiveSeat(int eventId, int seatId) {
        EventParticipant participant = seat(eventId, seatId);
        if (participant == null)
            throw new IllegalArgumentException("Seat " + seatId + " is not in event " + eventId);
        if (participant.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Seat " + seatId + " is not active");
        return participant;
    }

    private EventParticipant participant(int eventId, int accountId) {
        return seatByAccount(eventId, accountId);
    }

    private EventParticipant seatByAccount(int eventId, int accountId) {
        for (EventParticipant participant : participants.getOrDefault(eventId, List.of())) {
            if (participant.playerId() != null && participant.playerId() == accountId)
                return participant;
        }
        return null;
    }

    private EventParticipant seat(int eventId, int seatId) {
        for (EventParticipant participant : participants.getOrDefault(eventId, List.of())) {
            if (participant.id() == seatId)
                return participant;
        }
        return null;
    }

    private EventParticipant requireAccount(int eventId, int accountId) {
        EventParticipant seat = seatByAccount(eventId, accountId);
        if (seat == null || seat.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Player " + accountId + " is not in event " + eventId);
        return seat;
    }

    /** The seat, which must be one of the two in this pairing. */
    private static int requireSeatIn(EventPairing pairing, int seatId) {
        if (seatId != pairing.playerA() && seatId != pairing.playerB())
            throw new IllegalArgumentException("Seat " + seatId + " is not in this game");
        return seatId;
    }

    /** The seat this account holds in the pairing. Never matches a seat ID by accident. */
    private int accountSeatIn(EventPairing pairing, int accountId) {
        EventParticipant seat = seatByAccount(pairing.eventId(), accountId);
        if (seat == null || (seat.id() != pairing.playerA() && seat.id() != pairing.playerB()))
            throw new IllegalArgumentException("Account " + accountId + " is not in this game");
        return seat.id();
    }

    private void addSeat(int eventId, RosterName name) {
        int seatId = repository.insertParticipant(new EventParticipant(
                0, eventId, name.accountId(), name.label(), ParticipantStatus.ACTIVE, null,
                System.currentTimeMillis(), null, null));
        repository.insertAudit(new EventAudit(0, eventId, "roster", System.currentTimeMillis(), "seat-added",
                null, name.label(), seatId, name.accountId() == null ? "placeholder" : null));
        reload();
    }

    private void rejectDuplicates(List<RosterName> championship, List<RosterName> challenger) {
        Set<Integer> accounts = new HashSet<>();
        Set<String> labels = new HashSet<>();
        rejectDuplicates(championship, accounts, labels);
        if (challenger != null)
            rejectDuplicates(challenger, accounts, labels);
    }

    private static void rejectDuplicates(List<RosterName> names, Set<Integer> accounts, Set<String> labels) {
        for (RosterName name : names) {
            if (name.accountId() != null && !accounts.add(name.accountId()))
                throw new IllegalArgumentException("A player is listed twice");
            if (name.label() != null && !name.label().isEmpty() && !labels.add(name.label()))
                throw new IllegalArgumentException("A player is listed twice");
        }
    }

    private static EventParticipant copySeat(EventParticipant seat, Integer accountId, ParticipantStatus status,
                                             Long withdrawnAt, String notes) {
        return new EventParticipant(seat.id(), seat.eventId(), accountId, seat.label(), status, seat.tier(),
                seat.joinedAt(), withdrawnAt, notes);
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

    private List<Integer> allSeatIds(int eventId) {
        List<Integer> ids = new ArrayList<>();
        for (EventParticipant participant : participants.getOrDefault(eventId, List.of()))
            ids.add(participant.id());
        return ids;
    }

    private List<Integer> activeSeatIds(int eventId) {
        List<Integer> ids = new ArrayList<>();
        for (EventParticipant participant : participants.getOrDefault(eventId, List.of())) {
            if (participant.status() == ParticipantStatus.ACTIVE)
                ids.add(participant.id());
        }
        return ids;
    }

    private void audit(int eventId, String actor, String action, String after) {
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), action, null, after));
    }

    private static EventPairing copyGameId(EventPairing current, String gameId) {
        return new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), current.state(), gameId, current.winnerId(),
                current.recordedBy(), current.reason(), current.lightPlayerId());
    }

    private static EventPairing published(int eventId, int legId, int playerA, int playerB,
                                           long windowStart, long windowEnd, int lightPlayerId, String reason) {
        return new EventPairing(0, eventId, legId, playerA, playerB, windowStart, windowEnd,
                PairingState.PUBLISHED, null, null, null, reason, lightPlayerId);
    }
}
