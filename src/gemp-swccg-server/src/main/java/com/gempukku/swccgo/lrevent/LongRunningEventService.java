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
    /**
     * Stored on the pairing until the game finishes, so a second table cannot be opened. Written as
     * {@code open@<millis>} with the time the table was opened; a bare {@code open} predates that.
     */
    public static final String TABLE_OPEN = "open";
    /**
     * How long a claimed table may have no awaiting table or running game behind it before it is
     * released on its own (#1432 R4). Covers a server restart or a table that vanished.
     */
    public static final long STALE_TABLE_MS = 10L * 60 * 1000;
    /** The actor GEMP writes for changes nobody made by hand. */
    public static final String SYSTEM = "GEMP";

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
     * Publishes the Championship round robin and creates a leg for each Series that still has weeks
     * (#1430). The season lasts N weeks; an even field leaves its last week empty for the final week.
     */
    public synchronized void publishChampionship(int eventId, long seasonStart) {
        LongRunningEvent event = requireEvent(eventId, LeagueKind.CHAMPIONSHIP);
        if (!legs(eventId).isEmpty() || !pairings(eventId).isEmpty())
            throw new IllegalArgumentException("Championship schedule already exists");
        List<Integer> players = activeSeatIds(eventId);
        List<ChampionshipSchedule.Game> games = ChampionshipSchedule.schedule(players, seed(eventId));
        int[] calendarWeeks = ChampionshipSchedule.calendarWeeks(players.size());
        int[] legIds = new int[ChampionshipSchedule.FORMATS.size()];
        int cursor = 0;
        for (int format = 0; format < legIds.length; format++) {
            int calendar = calendarWeeks[format];
            if (calendar == 0)
                continue;
            long start = seasonStart + cursor * WEEK_MS;
            long end = start + calendar * WEEK_MS - 1;
            legIds[format] = repository.insertLeg(new EventLeg(
                    0, event.id(), format + 1, ChampionshipSchedule.FORMATS.get(format), LegSettings.DEFAULT.toJson(), start, end));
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
        if (!ChampionshipSchedule.hasOpenWeek(Math.max(2, Math.min(ChampionshipSchedule.FULL_FIELD, allSeatIds(eventId).size()))))
            throw new IllegalArgumentException("An odd field plays a bye each week and has no final week.");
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
        List<Week20Pairing.Seed> seeds = SeasonStandings.rank(activeSeatIds(eventId), pairings(eventId), seed(eventId), false,
                scores(eventId));
        if (seeds.size() % 2 != 0)
            throw new IllegalArgumentException("The final week needs an even field. Fill the open seat first.");
        for (Week20Pairing.Paired paired : Week20Pairing.pair(seeds)) {
            repository.insertPairing(published(
                    eventId, last.id(), paired.playerA(), paired.playerB(),
                    window[0], window[1], paired.lightPlayerId(), SeasonStandings.WEEK_20));
        }
        audit(eventId, "schedule", "publish-week-20", seeds.size() + " players");
        reload();
    }

    /** The bottom places of the Championship that go down to the Challenger League each year (rules doc). */
    public static final int RELEGATED = 3;

    private boolean isChampionship(int eventId) {
        LongRunningEvent event = events.get(eventId);
        return event != null && event.scoringConfig() != null && event.scoringConfig().contains(LeagueKind.CHAMPIONSHIP.name());
    }

    private int relegatedPlaces(int eventId) {
        return isChampionship(eventId) && allSeatIds(eventId).size() > RELEGATED + 1 ? RELEGATED : 0;
    }

    /**
     * The tied groups whose order matters (#1434 R2): equal records sharing a top-three place, or straddling the
     * Championship's relegation line. Keyed by the first place each group covers.
     */
    public synchronized Map<Integer, List<Integer>> playoffTies(int eventId) {
        List<Week20Pairing.Seed> season = SeasonStandings.rank(allSeatIds(eventId), pairings(eventId), seed(eventId), true,
                scores(eventId));
        return SeasonStandings.tiesThatMatter(season, new java.util.HashSet<>(activeSeatIds(eventId)), relegatedPlaces(eventId));
    }

    /** Why playoffs can't be published yet, or null when they can. */
    public synchronized String playoffBlocker(int eventId) {
        boolean finalWeekNeeded = isChampionship(eventId)
                && ChampionshipSchedule.hasOpenWeek(Math.max(2, Math.min(ChampionshipSchedule.FULL_FIELD, allSeatIds(eventId).size())));
        boolean finalWeekSeen = false;
        int unplayed = 0;
        for (EventPairing pairing : pairings(eventId)) {
            if (SeasonStandings.isPlayoff(pairing) && pairing.state() != PairingState.VOID)
                return "The playoffs are already published";
            if (SeasonStandings.isFinalWeek(pairing) && pairing.state() != PairingState.VOID)
                finalWeekSeen = true;
            if (pairing.state() == PairingState.PUBLISHED)
                unplayed++;
        }
        if (pairings(eventId).isEmpty())
            return "The season has no games yet";
        if (unplayed > 0)
            return unplayed + " season game" + (unplayed == 1 ? " is" : "s are") + " not played yet";
        if (finalWeekNeeded && !finalWeekSeen)
            return "Publish and play the final week first";
        if (playoffTies(eventId).isEmpty())
            return "No tie needs a playoff";
        return null;
    }

    /**
     * Publishes the tie-break playoff games for every tie that matters (rules doc; #1434 R2), in a random format of
     * the league for each tie: 2 players play two games, one on each side; 3 players play a double round robin, one
     * game on each side against each other; 4 or more play a single round robin with the sides shared out as evenly
     * as possible. The games go in the week after the season's last game (two weeks for 3 or more players).
     */
    public synchronized int publishPlayoffs(int eventId, String actor, String reason) {
        String why = requireReason(reason);
        String blocker = playoffBlocker(eventId);
        if (blocker != null)
            throw new IllegalArgumentException(blocker);
        List<EventLeg> formats = new ArrayList<>(legs(eventId));
        if (formats.isEmpty())
            throw new IllegalArgumentException("Event has no formats");
        formats.sort(java.util.Comparator.comparingInt(EventLeg::order));
        long lastEnd = 0;
        for (EventPairing pairing : pairings(eventId))
            lastEnd = Math.max(lastEnd, pairing.windowEnd());
        for (EventLeg leg : formats)
            lastEnd = Math.max(lastEnd, leg.windowEnd());
        long start = lastEnd + 1;
        int games = 0;
        for (Map.Entry<Integer, List<Integer>> tie : playoffTies(eventId).entrySet()) {
            int place = tie.getKey();
            List<Integer> group = tie.getValue();
            EventLeg format = formats.get((int) Math.floorMod(SeasonStandings.tieKey(seed(eventId), 1000 + place), (long) formats.size()));
            long end = start + (group.size() == 2 ? 1 : 2) * WEEK_MS - 1;
            for (int[] game : playoffGames(group, seed(eventId))) {
                repository.insertPairing(published(eventId, format.id(), game[0], game[1], start, end, game[2],
                        SeasonStandings.PLAYOFF + place));
                games++;
            }
            repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "publish-playoffs", null,
                    "{\"place\":" + place + ",\"players\":" + group.size() + ",\"format\":\"" + format.formatCode() + "\"}",
                    null, why));
        }
        reload();
        return games;
    }

    /** The playoff games of one tie as {playerA, playerB, Light seat}. */
    static List<int[]> playoffGames(List<Integer> group, long seed) {
        List<int[]> games = new ArrayList<>();
        int n = group.size();
        if (n <= 3) {
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    int a = group.get(i);
                    int b = group.get(j);
                    games.add(new int[]{a, b, a});
                    games.add(new int[]{a, b, b});
                }
            }
            return games;
        }
        Map<Integer, Integer> light = new LinkedHashMap<>();
        Map<Integer, Integer> dark = new LinkedHashMap<>();
        for (Integer seat : group) {
            light.put(seat, 0);
            dark.put(seat, 0);
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                int a = group.get(i);
                int b = group.get(j);
                int aNeed = (dark.get(a) - light.get(a)) - (dark.get(b) - light.get(b));
                boolean aLight = aNeed != 0 ? aNeed > 0
                        : SeasonStandings.tieKey(seed, a * 31 + b) < 0;
                int lightSeat = aLight ? a : b;
                int darkSeat = aLight ? b : a;
                light.merge(lightSeat, 1, Integer::sum);
                dark.merge(darkSeat, 1, Integer::sum);
                games.add(new int[]{a, b, lightSeat});
            }
        }
        return games;
    }

    /** A short "How scoring works" for the league page (#1434 R3), from the event's settings. */
    public synchronized List<String> scoringLines(int eventId) {
        List<String> lines = new ArrayList<>();
        lines.add("A win is 1, a loss 0. Best record wins" + (isChampionship(eventId) ? "; the final week counts." : "."));
        int relegated = relegatedPlaces(eventId);
        lines.add("Ties for the top 3" + (relegated > 0 ? " or across the bottom " + relegated + " (relegated)" : "")
                + " play playoff games in a random league format.");
        lines.add("Other ties: differential, then lost-pile differential, then a randomizer.");
        return lines;
    }

    /** How long before a deadline a player is reminded of an unplayed game (#1437 R1). */
    public static final long DEADLINE_NOTICE_MS = 48L * 60 * 60 * 1000;

    /** One league notice for a player (#1437 R1). {@code kind}: schedule, changed, token, result, answered, deadline. */
    public record Notice(long at, int eventId, Integer pairingId, String kind, String actor, String note) {
    }

    /**
     * The league notices for an account, newest first (#1437 R1): schedules published, a director's change to one of
     * its games, an opponent's token, results recorded or corrected, an answered problem report, and a reminder in
     * the last 48 hours before an unplayed game's deadline. The account's own actions are left out.
     */
    public synchronized List<Notice> notices(int accountId, String accountName, long now) {
        List<Notice> found = new ArrayList<>();
        for (Integer eventId : events.keySet()) {
            EventParticipant seat = seatByAccount(eventId, accountId);
            if (seat == null)
                continue;
            int seatId = seat.id();
            Set<Integer> mine = new java.util.HashSet<>();
            boolean inPlayoff = false;
            for (EventPairing pairing : pairings.getOrDefault(eventId, List.of())) {
                if (pairing.playerA() == seatId || pairing.playerB() == seatId) {
                    mine.add(pairing.id());
                    if (SeasonStandings.isPlayoff(pairing) && pairing.state() != PairingState.VOID)
                        inPlayoff = true;
                    if (pairing.state() == PairingState.PUBLISHED && !isTableOpen(pairing.gameId())
                            && now >= pairing.windowStart() && now <= pairing.windowEnd()
                            && pairing.windowEnd() - now <= DEADLINE_NOTICE_MS)
                        found.add(new Notice(pairing.windowEnd() - DEADLINE_NOTICE_MS, eventId, pairing.id(), "deadline", null, null));
                }
            }
            for (EventAudit row : audits.getOrDefault(eventId, List.of())) {
                if (row.actor() != null && accountName != null && row.actor().equalsIgnoreCase(accountName))
                    continue;
                String kind = noticeKind(row, mine, inPlayoff);
                if (kind != null)
                    found.add(new Notice(row.at(), eventId, row.pairingId(), kind, row.actor(), row.note()));
            }
        }
        found.sort(java.util.Comparator.comparingLong(Notice::at).reversed());
        return found.size() > 30 ? new ArrayList<>(found.subList(0, 30)) : found;
    }

    private static String noticeKind(EventAudit row, Set<Integer> mine, boolean inPlayoff) {
        String action = row.action();
        if (action == null)
            return null;
        switch (action) {
            case "publish-championship":
            case "publish-format":
            case "publish-week-20":
                return "schedule";
            case "publish-playoffs":
                return inPlayoff ? "schedule" : null;
            default:
                break;
        }
        if (row.pairingId() == null || !mine.contains(row.pairingId()))
            return null;
        switch (action) {
            case "game-result":
            case "result":
            case "forfeit":
            case "concede":
                return "result";
            case "extension":
                // A player's own token: the note says so (older rows have no "token" field).
                return row.note() != null && row.note().startsWith("Player used") ? "token" : "changed";
            case "swap-sides":
            case "assign":
            case "void-pairing":
            case "replay":
                return "changed";
            case "problem-closed":
            case "reviewed":
                return "answered";
            default:
                return null;
        }
    }

    /** How many notices are newer than the account last looked (#1437 R1). */
    public synchronized int unseenNotices(int accountId, String accountName, long now) {
        long seen = repository.noticesSeen(accountId);
        int count = 0;
        for (Notice notice : notices(accountId, accountName, now)) {
            if (notice.at() > seen)
                count++;
        }
        return count;
    }

    public synchronized long noticesSeen(int accountId) {
        return repository.noticesSeen(accountId);
    }

    public synchronized void markNoticesSeen(int accountId, long at) {
        repository.markNoticesSeen(accountId, at);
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
        if (championshipPlayers.size() < 2)
            throw new IllegalArgumentException("The Championship needs at least 2 players");
        rejectDuplicates(championshipPlayers, challengerPlayers);
        int championshipId = createEvent(blank(championshipName, "Players Championship"), "", tdList, LeagueKind.CHAMPIONSHIP);
        for (RosterName name : championshipPlayers)
            addSeat(championshipId, name);
        publishChampionship(championshipId, championshipStart);
        // The Challenger League plays the same Series, in the same order and weeks, as the Championship
        // (TimeWorm, 19 Dec 2026: "it will follow the same 5 format schedule as the champions league"; #1430).
        int challengerId = openChallengerLike(blank(challengerName, "Challenger League"), "", tdList, legs(championshipId));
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
                    0, eventId, format + 1, ChampionshipSchedule.FORMATS.get(format), LegSettings.DEFAULT.toJson(), start, end));
        }
        reload();
        return eventId;
    }

    /** A Challenger League whose formats copy the given Championship legs: same formats, order and dates. */
    public synchronized int openChallengerLike(String name, String description, String tdList, List<EventLeg> championshipLegs) {
        if (championshipLegs == null || championshipLegs.isEmpty())
            throw new IllegalArgumentException("The Championship has no formats to follow");
        int eventId = createEvent(name, description, tdList, LeagueKind.CHALLENGER);
        for (EventLeg leg : championshipLegs) {
            repository.insertLeg(new EventLeg(0, eventId, leg.order(), leg.formatCode(), LegSettings.DEFAULT.toJson(),
                    leg.windowStart(), leg.windowEnd()));
        }
        reload();
        return eventId;
    }

    /**
     * Moves an existing Challenger League's formats onto the Championship's Series dates (#1430). A format
     * whose games are already published keeps its dates, so nothing scheduled or played moves; it is refused
     * only when no format could move.
     *
     * @return how many formats moved
     */
    public synchronized int alignChallenger(int challengerId, int championshipId, String actor, String reason) {
        String why = requireReason(reason);
        requireEvent(challengerId, LeagueKind.CHALLENGER);
        requireEvent(championshipId, LeagueKind.CHAMPIONSHIP);
        Map<String, EventLeg> byFormat = new LinkedHashMap<>();
        for (EventLeg leg : legs(championshipId))
            byFormat.put(leg.formatCode(), leg);
        int moved = 0;
        List<String> kept = new ArrayList<>();
        for (EventLeg leg : legs(challengerId)) {
            EventLeg target = byFormat.get(leg.formatCode());
            if (target == null || (target.windowStart() == leg.windowStart() && target.windowEnd() == leg.windowEnd()))
                continue;
            boolean hasGames = false;
            for (EventPairing pairing : pairings(challengerId)) {
                if (pairing.legId() == leg.id() && pairing.state() != PairingState.VOID)
                    hasGames = true;
            }
            if (hasGames) {
                kept.add(formatLabel(leg.formatCode()));
                continue;
            }
            repository.updateLeg(new EventLeg(leg.id(), leg.eventId(), target.order(), leg.formatCode(), leg.gameSetup(),
                    target.windowStart(), target.windowEnd()));
            repository.insertAudit(new EventAudit(0, challengerId, actor, System.currentTimeMillis(), "align-dates",
                    "{\"start\":" + leg.windowStart() + ",\"end\":" + leg.windowEnd() + "}",
                    "{\"start\":" + target.windowStart() + ",\"end\":" + target.windowEnd() + "}", null, why));
            moved++;
        }
        if (moved == 0 && !kept.isEmpty())
            throw new IllegalArgumentException(String.join(", ", kept)
                    + " already " + (kept.size() == 1 ? "has" : "have") + " games, so " + (kept.size() == 1 ? "its" : "their")
                    + " dates stay. Nothing else needed moving.");
        reload();
        return moved;
    }

    private static String formatLabel(String code) {
        return code == null ? "This format" : code;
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
        int legWeeks = (int) Math.max(1, (leg.windowEnd() - leg.windowStart() + 1 + WEEK_MS - 1) / WEEK_MS);
        List<List<ChallengerSchedule.Game>> weeks = ChallengerSchedule.weeks(players, legWeeks);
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
        takeChampionshipSeat(championshipId, challengerId, outgoingSeatId, incomingId, actor, null);
    }

    public synchronized void takeChampionshipSeat(int championshipId, int challengerId, int outgoingSeatId, int incomingId,
                                                  String actor, String reason) {
        requireEvent(championshipId, LeagueKind.CHAMPIONSHIP);
        requireEvent(challengerId, LeagueKind.CHALLENGER);
        EventParticipant outgoing = seat(championshipId, outgoingSeatId);
        if (outgoing == null || (outgoing.status() != ParticipantStatus.ACTIVE && !isHeld(championshipId, outgoingSeatId)))
            throw new IllegalArgumentException("Seat " + outgoingSeatId + " is not active or held in event " + championshipId);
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
        repository.insertAudit(new EventAudit(0, championshipId, actor, System.currentTimeMillis(), "take-seat",
                null, outgoingId + " -> " + incomingId, outgoingId, reason == null || reason.isBlank() ? null : reason.trim()));
        reload();
    }

    /**
     * A finished league game. The same game id and winner a second time changes nothing.
     * A cancelled game never calls this.
     */
    public synchronized void recordFinishedGame(int pairingId, int winnerAccountId, int loserAccountId, String gameId) {
        recordFinishedGame(pairingId, winnerAccountId, loserAccountId, gameId, null);
    }

    /**
     * As above, with the game's score: the winner's differential and the lost-pile differential (rules doc tie-breaks;
     * #1433 R1), and the win reason. A win by the opponent running out of time or a decision timeout (usually a
     * disconnect) is flagged for the director to review (#1433 R5).
     */
    public synchronized void recordFinishedGame(int pairingId, int winnerAccountId, int loserAccountId, String gameId,
                                                GameScore score) {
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
                current.windowStart(), deadlineAfterReplay(current), PairingState.PLAYED, gameId, winnerSeat,
                RecordedBy.AUTO, current.reason(), current.lightPlayerId()));
        StringBuilder after = new StringBuilder("{\"winner\":").append(winnerSeat)
                .append(",\"game\":\"").append(gameId == null ? "" : gameId.replace("\"", "")).append('"');
        if (score != null) {
            after.append(",\"diff\":").append(score.differential())
                    .append(",\"lostPile\":").append(score.lostPileDifferential())
                    .append(",\"review\":").append(score.needsReview() ? 1 : 0)
                    .append(",\"why\":\"").append(score.winReason() == null ? "" : score.winReason().replace("\"", "")).append('"');
        }
        after.append('}');
        repository.insertAudit(new EventAudit(0, current.eventId(), SYSTEM, System.currentTimeMillis(), "game-result",
                snapshot(current), after.toString(), null, null, current.id()));
        reload();
    }

    /** The score of a finished league game, as it is stored for tie-breaks. */
    public record GameScore(int differential, int lostPileDifferential, String winReason) {
        /** Wins by the opponent's game clock or decision timeout (usually a disconnect) go to the director. */
        public boolean needsReview() {
            if (winReason == null)
                return false;
            String lower = winReason.toLowerCase();
            return lower.contains("timeout") || lower.contains("ran out of time") || lower.contains("disconnect");
        }
    }

    /**
     * The scores that count for each seat: for every game played to a result in GEMP and still standing, the winner
     * adds the game's differential, and the lost-pile differential is added to the winner and taken from the loser
     * (rules doc: "Differential will be used to break a TIE. Lost pile differential will be further tiebreaker").
     * Games a director decided or forfeits carry no score.
     *
     * @return seat id to {differential, lost-pile differential}
     */
    public synchronized Map<Integer, int[]> scores(int eventId) {
        return scores(eventId, false);
    }

    /** The same sums over the tie-break playoff games only (#1434 R2), which order a tied group. */
    public synchronized Map<Integer, int[]> playoffScores(int eventId) {
        return scores(eventId, true);
    }

    private Map<Integer, int[]> scores(int eventId, boolean playoffs) {
        Map<Integer, int[]> totals = new LinkedHashMap<>();
        for (EventPairing pairing : pairings.getOrDefault(eventId, List.of())) {
            if (SeasonStandings.isPlayoff(pairing) != playoffs)
                continue;
            EventAudit row = scoreRow(pairing);
            if (row == null)
                continue;
            int winner = pairing.winnerId();
            int loser = winner == pairing.playerA() ? pairing.playerB() : pairing.playerA();
            int diff = intField(row.afterJson(), "diff");
            int lost = intField(row.afterJson(), "lostPile");
            totals.computeIfAbsent(winner, id -> new int[2])[0] += diff;
            totals.computeIfAbsent(winner, id -> new int[2])[1] += lost;
            totals.computeIfAbsent(loser, id -> new int[2])[1] -= lost;
        }
        return totals;
    }

    /** The stored score of a pairing's current result, or null when it has none (TD result, forfeit, not played). */
    public synchronized EventAudit scoreRow(EventPairing pairing) {
        if (pairing == null || pairing.state() != PairingState.PLAYED || pairing.recordedBy() != RecordedBy.AUTO
                || pairing.winnerId() == null || pairing.gameId() == null)
            return null;
        EventAudit found = null;
        for (EventAudit row : pairingHistory(pairing.id())) {
            if ("game-result".equals(row.action()) && pairing.gameId().equals(field(row.afterJson(), "game"))
                    && field(row.afterJson(), "diff") != null)
                found = row;
        }
        return found;
    }

    private static int intField(String json, String key) {
        String value = field(json, key);
        if (value == null)
            return 0;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** How many times past this a player's pre-play concedes alert the director (rules doc: "more than 3"). */
    public static final int CONCEDE_ALERT = 3;

    /**
     * A player concedes a scheduled game without playing it (rules doc; #1433 R3). The opponent gets the win, the
     * game is marked "conceded before play", and the concede is counted for the director.
     */
    public synchronized void concedeBeforePlay(int pairingId, int accountId, String accountName) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        EventParticipant seat = seatByAccount(current.eventId(), accountId);
        if (seat == null || (seat.id() != current.playerA() && seat.id() != current.playerB()))
            throw new IllegalArgumentException("This is not your game");
        if (current.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("This game already has a result");
        if (isTableOpen(current.gameId()))
            throw new IllegalArgumentException("A table is open for this game. Concede inside the game instead.");
        int opponent = seat.id() == current.playerA() ? current.playerB() : current.playerA();
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), PairingState.FORFEIT, null, opponent,
                RecordedBy.AUTO, current.reason(), current.lightPlayerId());
        repository.updatePairing(updated);
        String by = accountName == null || accountName.isBlank() ? seatLabel(current.eventId(), seat.id()) : accountName.trim();
        repository.insertAudit(new EventAudit(0, current.eventId(), by, System.currentTimeMillis(), "concede",
                snapshot(current), snapshot(updated), seat.id(), "Conceded before play", current.id()));
        reload();
    }

    /**
     * Pre-play concedes by this seat in the event that still stand. A concede the director has since replayed or
     * changed no longer counts toward the "more than 3" alert.
     */
    public synchronized int concedes(int eventId, int seatId) {
        Set<Integer> counted = new HashSet<>();
        for (EventAudit row : audits.getOrDefault(eventId, List.of())) {
            if ("concede".equals(row.action()) && row.seatId() != null && row.seatId() == seatId
                    && row.pairingId() != null && concededBeforePlay(row.pairingId()))
                counted.add(row.pairingId());
        }
        return counted.size();
    }

    /** True when this pairing's result is a pre-play concede that still stands. */
    public synchronized boolean concededBeforePlay(int pairingId) {
        EventPairing pairing = pairingById.get(pairingId);
        if (pairing == null || pairing.state() != PairingState.FORFEIT)
            return false;
        EventAudit last = null;
        for (EventAudit row : pairingHistory(pairingId)) {
            if (RESULT_ACTIONS.contains(row.action()))
                last = row;
        }
        return last != null && "concede".equals(last.action());
    }

    /** Actions that settle a game's result; any of them after a problem report or a review flag handles it. */
    private static final Set<String> RESULT_ACTIONS = Set.of(
            "concede", "result", "forfeit", "replay", "void-pairing", "game-result", "problem-closed", "reviewed");

    /**
     * A player reports a problem with a league game, for example a GEMP error (rules doc: "one of the players must
     * e-mail the tournament director, copy the opponent, and outline what took place"; #1433 R4). The note goes to
     * the director's Needs attention list with the game's replay; the director replays it, awards the win, or
     * closes the report.
     */
    public synchronized void reportProblem(int pairingId, int accountId, String accountName, String note) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        EventParticipant seat = seatByAccount(current.eventId(), accountId);
        if (seat == null || (seat.id() != current.playerA() && seat.id() != current.playerB()))
            throw new IllegalArgumentException("Only the two players can report a problem with this game");
        if (current.state() == PairingState.VOID)
            throw new IllegalArgumentException("This game was cancelled");
        if (note == null || note.isBlank())
            throw new IllegalArgumentException("Say what went wrong");
        String text = note.trim();
        if (text.length() > 255)
            text = text.substring(0, 255);
        String by = accountName == null || accountName.isBlank() ? seatLabel(current.eventId(), seat.id()) : accountName.trim();
        repository.insertAudit(new EventAudit(0, current.eventId(), by, System.currentTimeMillis(), "problem",
                snapshot(current), null, seat.id(), text, current.id()));
        reload();
    }

    /** A director closes the open problem reports and review flags on a game without changing its result. */
    public synchronized void closeProblem(int pairingId, String actor, String reason, boolean review) {
        String why = requireReason(reason);
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (review ? openReview(pairingId) == null : openProblems(pairingId).isEmpty())
            throw new IllegalArgumentException(review ? "Nothing to review on this game" : "No open problem report on this game");
        change(current, actor, review ? "reviewed" : "problem-closed", snapshot(current), snapshot(current), why);
        reload();
    }

    /** Problem reports on a game that nothing has answered yet (no result change, replay or closing since). */
    public synchronized List<EventAudit> openProblems(int pairingId) {
        List<EventAudit> open = new ArrayList<>();
        for (EventAudit row : pairingHistory(pairingId)) {
            if ("problem".equals(row.action()))
                open.add(row);
            else if (RESULT_ACTIONS.contains(row.action()) && !"game-result".equals(row.action()) && !"reviewed".equals(row.action()))
                open.clear();
        }
        return open;
    }

    /** The game's result flagged for review (timeout or disconnect) that no director action has answered, or null. */
    public synchronized EventAudit openReview(int pairingId) {
        EventAudit flagged = null;
        for (EventAudit row : pairingHistory(pairingId)) {
            if ("game-result".equals(row.action()))
                flagged = "1".equals(field(row.afterJson(), "review")) ? row : null;
            else if (RESULT_ACTIONS.contains(row.action()) && !"problem-closed".equals(row.action()))
                flagged = null;
        }
        EventPairing pairing = pairingById.get(pairingId);
        if (flagged == null || pairing == null || pairing.state() != PairingState.PLAYED)
            return null;
        return flagged;
    }

    /** @deprecated a director's result needs a reason; use the overload with one. */
    @Deprecated
    public synchronized void recordResult(int pairingId, int winnerSeatId, PairingState state, RecordedBy recordedBy, String actor) {
        recordResult(pairingId, winnerSeatId, state, recordedBy, actor, "(no reason recorded)");
    }

    /** A director sets or corrects a winner, or records a forfeit. The reason goes in the audit (#1433). */
    public synchronized void recordResult(int pairingId, int winnerSeatId, PairingState state, RecordedBy recordedBy,
                                          String actor, String reason) {
        String why = requireReason(reason);
        if (state != PairingState.PLAYED && state != PairingState.FORFEIT)
            throw new IllegalArgumentException("Result must be played or forfeit");
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        int winnerSeat = requireSeatIn(current, winnerSeatId);
        int winnerId = winnerSeatId;
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.state() == PairingState.PUBLISHED ? deadlineAfterReplay(current) : current.windowEnd(),
                state, current.gameId(), winnerSeat, recordedBy, current.reason(), current.lightPlayerId());
        repository.updatePairing(updated);
        change(current, actor, state == PairingState.FORFEIT ? "forfeit" : "result", snapshot(current), snapshot(updated), why);
        reload();
    }

    /**
     * After a replay moved a game's deadline, completing the game again puts the original deadline back,
     * unless the deadline has been changed since (an extension). Returns the deadline to store.
     */
    private long deadlineAfterReplay(EventPairing current) {
        EventAudit lastReplay = null;
        for (EventAudit row : audits.getOrDefault(current.eventId(), List.of())) {
            if (row.pairingId() != null && row.pairingId() == current.id() && "replay".equals(row.action()))
                lastReplay = row;
        }
        if (lastReplay == null)
            return current.windowEnd();
        String before = field(lastReplay.beforeJson(), "deadline");
        String after = field(lastReplay.afterJson(), "deadline");
        if (before == null || after == null || Long.parseLong(after) != current.windowEnd())
            return current.windowEnd();
        return Long.parseLong(before);
    }

    /** Refuses a league table outside the game's week (moved by a token, if one was used). */
    public synchronized void assertPlayable(int pairingId, long now) {
        EventPairing pairing = pairingById.get(pairingId);
        if (pairing == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (pairing.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("Pairing is " + pairing.state());
        if (now < PlayWindow.opens(pairing.windowStart()))
            throw new IllegalArgumentException("This game opens on the Monday of its week. A token can move it one week earlier.");
        if (now > pairing.windowEnd())
            throw new IllegalArgumentException("This game's week has ended");
        for (int seatId : new int[]{pairing.playerA(), pairing.playerB()}) {
            EventParticipant seat = seat(pairing.eventId(), seatId);
            if (seat != null && seat.status() != ParticipantStatus.ACTIVE)
                throw new IllegalArgumentException("This seat is open. It waits for the director to seat a replacement.");
        }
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
        repository.updatePairing(copyGameId(current, TABLE_OPEN + "@" + System.currentTimeMillis()));
        reload();
    }

    /** True while a table is claimed for the pairing and the game has not finished. */
    public static boolean isTableOpen(String gameId) {
        return gameId != null && (gameId.equals(TABLE_OPEN) || gameId.startsWith(TABLE_OPEN + "@"));
    }

    /** When the table was opened; 0 for a claim written before the time was stored. */
    static long tableOpenedAt(String gameId) {
        if (gameId == null || !gameId.startsWith(TABLE_OPEN + "@"))
            return 0L;
        try {
            return Long.parseLong(gameId.substring(TABLE_OPEN.length() + 1));
        } catch (NumberFormatException ex) {
            return 0L;
        }
    }

    /** @deprecated a director's release needs a reason; use the overload with one. */
    @Deprecated
    public synchronized void releaseTable(int pairingId, String actor) {
        releaseTable(pairingId, actor, SYSTEM.equals(actor) ? "The game ended without a result" : "(no reason recorded)");
    }

    /** Frees the pairing so it can be started again. GEMP does this itself when a game ends without a result. */
    public synchronized void releaseTable(int pairingId, String actor, String reason) {
        String why = requireReason(reason);
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() != PairingState.PUBLISHED || !isTableOpen(current.gameId()))
            throw new IllegalArgumentException("No open table");
        EventPairing updated = copyGameId(current, null);
        repository.updatePairing(updated);
        change(current, actor, SYSTEM.equals(actor) ? "auto-release" : "release-table", snapshot(current), snapshot(updated), why);
        reload();
    }

    /**
     * Releases every claimed table with nothing behind it: no awaiting table and no running game for the
     * pairing, and claimed more than {@link #STALE_TABLE_MS} ago (#1432 R4). The hall calls this every minute.
     *
     * @param live pairings that have an awaiting table or a running game right now
     * @return how many tables were released
     */
    public synchronized int releaseStaleTables(java.util.Collection<Integer> live, long now) {
        List<EventPairing> stale = new ArrayList<>();
        for (EventPairing pairing : pairingById.values()) {
            if (pairing.state() == PairingState.PUBLISHED && isTableOpen(pairing.gameId())
                    && (live == null || !live.contains(pairing.id()))
                    && now - tableOpenedAt(pairing.gameId()) > STALE_TABLE_MS)
                stale.add(pairing);
        }
        for (EventPairing pairing : stale) {
            EventPairing updated = copyGameId(pairing, null);
            repository.updatePairing(updated);
            change(pairing, SYSTEM, "auto-release", snapshot(pairing), snapshot(updated),
                    "No table or game was running for this pairing, so it can be started again");
        }
        if (!stale.isEmpty())
            reload();
        return stale.size();
    }

    /**
     * A director orders a replay after a GEMP error (rules doc; #1431 R3, review B13). The pairing is playable
     * again, its result leaves the standings, and the earlier game stays in the audit for reference. If the
     * game's week is over, the new deadline is the end of the current week.
     */
    public synchronized void replayPairing(int pairingId, String actor, String reason, long now) {
        String why = requireReason(reason);
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() == PairingState.PUBLISHED)
            throw new IllegalArgumentException("This game has not been played yet");
        long end = current.windowEnd();
        if (now > end) {
            long weeks = (now - current.windowStart()) / WEEK_MS + 1;
            end = current.windowStart() + weeks * WEEK_MS - 1;
        }
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), end, PairingState.PUBLISHED, null, null,
                RecordedBy.TD, current.reason(), current.lightPlayerId());
        repository.updatePairing(updated);
        change(current, actor, "replay", snapshot(current), snapshot(updated), why);
        reload();
    }

    /** Earlier games of a pairing that a director sent back for a replay, oldest first. */
    public synchronized List<String> earlierGames(int pairingId) {
        List<String> games = new ArrayList<>();
        EventPairing pairing = pairingById.get(pairingId);
        if (pairing == null)
            return games;
        for (EventAudit row : audits.getOrDefault(pairing.eventId(), List.of())) {
            if (row.pairingId() != null && row.pairingId() == pairingId && "replay".equals(row.action())) {
                String game = field(row.beforeJson(), "game");
                if (game != null && !isTableOpen(game))
                    games.add(game);
            }
        }
        return games;
    }

    /** Every audit row about one pairing, oldest first (#1431 R5). */
    public synchronized List<EventAudit> pairingHistory(int pairingId) {
        List<EventAudit> rows = new ArrayList<>();
        EventPairing pairing = pairingById.get(pairingId);
        if (pairing == null)
            return rows;
        for (EventAudit row : audits.getOrDefault(pairing.eventId(), List.of())) {
            if (row.pairingId() != null && row.pairingId() == pairingId)
                rows.add(row);
        }
        return rows;
    }

    /** An unplayed game whose deadline has passed. The director decides what happens (Bill 9 Dec). */
    public static boolean isOverdue(EventPairing pairing, long now) {
        return pairing.state() == PairingState.PUBLISHED && now > pairing.windowEnd();
    }

    /** Overdue games of the event, earliest deadline first. */
    public synchronized List<EventPairing> overdue(int eventId, long now) {
        List<EventPairing> late = new ArrayList<>();
        for (EventPairing pairing : pairings.getOrDefault(eventId, List.of())) {
            if (isOverdue(pairing, now))
                late.add(pairing);
        }
        late.sort(java.util.Comparator.comparingLong(EventPairing::windowEnd));
        return late;
    }

    /**
     * A director moves the whole season to start on another Monday, before any game has been played or started
     * (#1431 R4, Bill 12 Dec). Every format and game moves by the same number of weeks.
     */
    public synchronized void moveSeason(int eventId, long newStart, String actor, String reason) {
        String why = requireReason(reason);
        if (events.get(eventId) == null)
            throw new IllegalArgumentException("No event " + eventId);
        List<EventLeg> eventLegs = legs.getOrDefault(eventId, List.of());
        if (eventLegs.isEmpty())
            throw new IllegalArgumentException("This league has no formats yet");
        for (EventPairing pairing : pairings.getOrDefault(eventId, List.of())) {
            if (pairing.state() == PairingState.PLAYED || pairing.state() == PairingState.FORFEIT
                    || isTableOpen(pairing.gameId()))
                throw new IllegalArgumentException("Games have started. The season's dates are fixed now.");
        }
        long first = Long.MAX_VALUE;
        for (EventLeg leg : eventLegs)
            first = Math.min(first, leg.windowStart());
        long delta = newStart - first;
        if (delta == 0)
            throw new IllegalArgumentException("The season already starts then");
        for (EventLeg leg : eventLegs)
            repository.updateLeg(new EventLeg(leg.id(), leg.eventId(), leg.order(), leg.formatCode(), leg.gameSetup(),
                    leg.windowStart() + delta, leg.windowEnd() + delta));
        for (EventPairing p : pairings.getOrDefault(eventId, List.of()))
            repository.updatePairing(new EventPairing(p.id(), p.eventId(), p.legId(), p.playerA(), p.playerB(),
                    p.windowStart() + delta, p.windowEnd() + delta, p.state(), p.gameId(), p.winnerId(),
                    p.recordedBy(), p.reason(), p.lightPlayerId()));
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "season-dates",
                "{\"start\":" + first + "}", "{\"start\":" + newStart + "}", null, why, null));
        reload();
    }

    /** The leg's game settings. */
    public synchronized LegSettings legSettings(int eventId, int legId) {
        return LegSettings.parse(requireLeg(eventId, legId).gameSetup());
    }

    /** True once a game of this leg has a result: its settings are then fixed (#1429 R2). */
    public synchronized boolean legStarted(int eventId, int legId) {
        for (EventPairing pairing : pairings.getOrDefault(eventId, List.of())) {
            if (pairing.legId() == legId && (pairing.state() == PairingState.PLAYED || pairing.state() == PairingState.FORFEIT
                    || isTableOpen(pairing.gameId())))
                return true;
        }
        return false;
    }

    /** A director changes a format's timers before its first game (#1429 R2). New games use them. */
    public synchronized void updateLegSettings(int eventId, int legId, LegSettings settings, String actor, String reason) {
        String why = requireReason(reason);
        EventLeg leg = requireLeg(eventId, legId);
        if (legStarted(eventId, legId))
            throw new IllegalArgumentException("This format has started. Its settings are fixed now.");
        LegSettings before = LegSettings.parse(leg.gameSetup());
        if (before.equals(settings))
            throw new IllegalArgumentException("Those are the settings already");
        repository.updateLeg(new EventLeg(leg.id(), leg.eventId(), leg.order(), leg.formatCode(), settings.toJson(),
                leg.windowStart(), leg.windowEnd()));
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "leg-settings",
                "{\"leg\":" + legId + ",\"format\":\"" + leg.formatCode() + "\",\"settings\":" + before.toJson() + "}",
                "{\"leg\":" + legId + ",\"format\":\"" + leg.formatCode() + "\",\"settings\":" + settings.toJson() + "}",
                null, why, null));
        reload();
    }

    /**
     * A director moves a published game's deadline a week. By default it is a director extension and spends
     * none of the player's yearly tokens; see the overload to spend one. Directors may do it after the
     * deadline (TD discretion is final); the format's last-week limits still apply.
     */
    public synchronized void grantExtension(int pairingId, int seatId, String actor) {
        extend(pairingId, seatId, actor, null, null, false, false);
    }

    /** As above, with the director's reason in the audit (#1431 R2). No token is spent. */
    public synchronized void grantExtension(int pairingId, int seatId, String actor, String reason) {
        extend(pairingId, seatId, actor, null, reason, false, false);
    }

    /**
     * A director's extension. With {@code useToken} it spends one of that player's yearly tokens (the player
     * asked the director to use one); without, it is the director's own extension and costs the player nothing.
     */
    public synchronized void grantExtension(int pairingId, int seatId, String actor, String reason, boolean useToken) {
        extend(pairingId, seatId, actor, null, reason, useToken, false);
    }

    /** As above; with {@code early} the game opens a week sooner instead of closing a week later. */
    public synchronized void grantExtension(int pairingId, int seatId, String actor, String reason, boolean useToken,
                                            boolean early) {
        extend(pairingId, seatId, actor, null, reason, useToken, early);
    }

    /**
     * The player spends one of their own tokens on this game to play it a week late (rules doc: "Players using
     * a token will CC the Tournament Director ... prior to the week's deadline"; #1432 R1). The use is written to
     * the ledger and the audit, and shown on the game for everyone, the director included.
     */
    public synchronized void useExtension(int pairingId, int accountId, long now) {
        useExtension(pairingId, accountId, null, now, false);
    }

    /** As above; {@code accountName} is who the audit names (the logged-in account, not the seat's label). */
    public synchronized void useExtension(int pairingId, int accountId, String accountName, long now) {
        useExtension(pairingId, accountId, accountName, now, false);
    }

    /**
     * The player spends a token to play the game a week {@code early} (it opens on the Monday before its week)
     * or a week late (TimeWorm, 19 Dec 2026). Either way it stays inside its format's first and last weeks.
     */
    public synchronized void useExtension(int pairingId, int accountId, String accountName, long now, boolean early) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        EventParticipant seat = seatByAccount(current.eventId(), accountId);
        if (seat == null || (seat.id() != current.playerA() && seat.id() != current.playerB()))
            throw new IllegalArgumentException("This is not your game");
        if (seat.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Your seat is not active in this league");
        String by = accountName == null || accountName.isBlank() ? seatLabel(current.eventId(), seat.id()) : accountName.trim();
        extend(pairingId, seat.id(), by, now, null, true, early);
    }

    /** True when a token or director already moved this game a week earlier. */
    public synchronized boolean movedEarly(int pairingId) {
        for (EventAudit row : pairingHistory(pairingId)) {
            if ("extension".equals(row.action()) && "early".equals(field(row.afterJson(), "move")))
                return true;
        }
        return false;
    }

    /** Whether a token could move this game a week earlier right now (inside its format, not yet moved). */
    public synchronized boolean canMoveEarly(int pairingId, long now) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null || current.state() != PairingState.PUBLISHED || isTableOpen(current.gameId())
                || SeasonStandings.isPlayoff(current))
            return false;
        EventLeg leg = legById(current.eventId(), current.legId());
        return leg != null && current.windowStart() - WEEK_MS >= leg.windowStart()
                && now < current.windowStart() && !movedEarly(pairingId);
    }

    /** Whether a token could move this game a week later (its deadline stays inside its format). */
    public synchronized boolean canMoveLate(int pairingId) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null || current.state() != PairingState.PUBLISHED || isTableOpen(current.gameId())
                || SeasonStandings.isPlayoff(current))
            return false;
        EventLeg leg = legById(current.eventId(), current.legId());
        return leg != null && current.windowStart() + WEEK_MS <= leg.windowEnd()
                && current.windowEnd() + WEEK_MS <= leg.windowEnd();
    }

    private EventLeg legById(int eventId, int legId) {
        for (EventLeg leg : legs.getOrDefault(eventId, List.of())) {
            if (leg.id() == legId)
                return leg;
        }
        return null;
    }

    private void extend(int pairingId, int seatId, String actor, Long playerNow, String reason, boolean useToken,
                        boolean early) {
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() != PairingState.PUBLISHED)
            throw new IllegalArgumentException("Pairing is " + current.state());
        requireSeatIn(current, seatId);
        if (isTableOpen(current.gameId()))
            throw new IllegalArgumentException("Release the open table before moving the week");
        EventLeg leg = requireLeg(current.eventId(), current.legId());
        long start = current.windowStart();
        long end = current.windowEnd();
        if (SeasonStandings.isPlayoff(current)) {
            // Playoff games sit after the season, outside every format's weeks: no tokens, and only a director
            // gives them more time.
            if (useToken || playerNow != null)
                throw new IllegalArgumentException("Tokens are not used on playoff games");
            if (early)
                throw new IllegalArgumentException("A playoff game cannot be moved earlier");
            leg = new EventLeg(leg.id(), leg.eventId(), leg.order(), leg.formatCode(), leg.gameSetup(),
                    leg.windowStart(), Long.MAX_VALUE / 2);
        }
        if (early) {
            if (movedEarly(pairingId))
                throw new IllegalArgumentException("This game has already been moved a week earlier");
            if (start - WEEK_MS < leg.windowStart())
                throw new IllegalArgumentException("A token cannot move a game before the first week of its format");
            if (playerNow != null && playerNow >= start)
                throw new IllegalArgumentException("This game's week has already started, so it cannot be played earlier");
            start -= WEEK_MS;
        } else {
            if (start + WEEK_MS > leg.windowEnd())
                throw new IllegalArgumentException("No extension in the last week of a format");
            if (end + WEEK_MS > leg.windowEnd())
                throw new IllegalArgumentException("A token cannot move a game past the last week of its format");
            if (playerNow != null && playerNow > end)
                throw new IllegalArgumentException("A token must be used before the week's deadline. Ask the director.");
            end += WEEK_MS;
        }
        if (useToken && extensionsLeft(current.eventId(), seatId) <= 0)
            throw new IllegalArgumentException("No extension tokens left this year");
        String by = actor;
        repository.updatePairing(new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                start, end, current.state(),
                current.gameId(), current.winnerId(), current.recordedBy(), current.reason(), current.lightPlayerId()));
        if (useToken)
            repository.insertToken(new ExtensionToken(0, current.eventId(), seatId, pairingId, System.currentTimeMillis(), by));
        change(current, by, "extension", snapshot(current),
                "{\"seat\":" + seatId + ",\"deadline\":" + end + ",\"opens\":" + start
                        + ",\"move\":\"" + (early ? "early" : "late") + "\",\"token\":" + (useToken ? 1 : 0) + "}",
                playerNow != null ? "Player used a token to play " + (early ? "a week early" : "a week late") + " (director copied)"
                        : reason == null || reason.isBlank() ? "Granted by the director" : reason.trim());
        reload();
    }

    /**
     * Tokens this seat's player has left this year (#1432 R2). The rules give 3 "for the entire year", so the
     * ledger is counted across every league whose season starts in the same year, for the same account
     * (a placeholder seat only counts its own tokens).
     */
    public synchronized int extensionsLeft(int eventId, int seatId) {
        return Math.max(0, EXTENSIONS - tokensUsed(eventId, seatId));
    }

    /** The token uses on one game, oldest first, each as the name of who used it. */
    public synchronized List<ExtensionToken> tokensOn(int pairingId) {
        EventPairing pairing = pairingById.get(pairingId);
        List<ExtensionToken> found = new ArrayList<>();
        if (pairing == null)
            return found;
        for (ExtensionToken token : tokens.getOrDefault(pairing.eventId(), List.of())) {
            if (token.pairingId() == pairingId)
                found.add(token);
        }
        return found;
    }

    /** Director extensions on one game that spent no token, oldest first. */
    public synchronized int directorExtensionsOn(int pairingId) {
        int count = 0;
        for (EventAudit row : pairingHistory(pairingId)) {
            if ("extension".equals(row.action()) && "0".equals(field(row.afterJson(), "token")))
                count++;
        }
        return count;
    }

    private int tokensUsed(int eventId, int seatId) {
        EventParticipant seat = seat(eventId, seatId);
        Integer account = seat == null ? null : seat.playerId();
        Integer year = seasonYear(eventId);
        int used = 0;
        for (Map.Entry<Integer, List<ExtensionToken>> entry : tokens.entrySet()) {
            int otherEvent = entry.getKey();
            if (otherEvent != eventId && (account == null || year == null || !year.equals(seasonYear(otherEvent))))
                continue;
            for (ExtensionToken token : entry.getValue()) {
                if (otherEvent == eventId && token.seatId() == seatId) {
                    used++;
                    continue;
                }
                if (account == null)
                    continue;
                EventParticipant spender = seat(otherEvent, token.seatId());
                if (spender != null && account.equals(spender.playerId()))
                    used++;
            }
        }
        return used;
    }

    /** The calendar year (Eastern time) the event's first format starts in, or null with no formats. */
    private Integer seasonYear(int eventId) {
        Long first = null;
        for (EventLeg leg : legs.getOrDefault(eventId, List.of())) {
            if (first == null || leg.windowStart() < first)
                first = leg.windowStart();
        }
        if (first == null)
            return null;
        return java.time.Instant.ofEpochMilli(first).atZone(ZoneId.of("America/New_York")).getYear();
    }

    private String seatLabel(int eventId, int seatId) {
        EventParticipant seat = seat(eventId, seatId);
        if (seat == null)
            return "seat " + seatId;
        return seat.label() != null && !seat.label().isBlank() ? seat.label() : "seat " + seatId;
    }

    /** What the director chose for a drop's remaining games (rules doc; #1435 R1). */
    public enum DropMode {
        /** Every unplayed game becomes a forfeit win for the opponent. */
        OPPONENTS_WIN,
        /** The games wait, marked "seat open", for a player not in the league to claim the record. */
        HOLD_FOR_REPLACEMENT
    }

    /** Notes on a withdrawn seat that is waiting for a replacement. */
    public static final String HELD = "held for a replacement";

    /** Kept for callers that do not choose: the games wait for a replacement, nothing is decided for them. */
    public synchronized void withdraw(int eventId, int seatId, String actor, String reason) {
        withdraw(eventId, seatId, actor, reason, DropMode.HOLD_FOR_REPLACEMENT);
    }

    /**
     * A player drops. Played results never change. With {@link DropMode#OPPONENTS_WIN} every unplayed game
     * is a forfeit win for the opponent; with {@link DropMode#HOLD_FOR_REPLACEMENT} the games stay
     * published and cannot be started until someone claims the seat ({@link #claimSeat}).
     */
    public synchronized void withdraw(int eventId, int seatId, String actor, String reason, DropMode mode) {
        EventParticipant current = seat(eventId, seatId);
        if (current == null || current.status() != ParticipantStatus.ACTIVE)
            throw new IllegalArgumentException("Seat " + seatId + " is not active");
        String why = requireReason(reason);
        int forfeits = 0;
        if (mode == DropMode.OPPONENTS_WIN) {
            for (EventPairing pairing : pairings(eventId)) {
                if (pairing.state() != PairingState.PUBLISHED
                        || (pairing.playerA() != seatId && pairing.playerB() != seatId))
                    continue;
                int opponent = pairing.playerA() == seatId ? pairing.playerB() : pairing.playerA();
                EventPairing forfeited = new EventPairing(
                        pairing.id(), pairing.eventId(), pairing.legId(), pairing.playerA(), pairing.playerB(),
                        pairing.windowStart(), pairing.windowEnd(), PairingState.FORFEIT,
                        isTableOpen(pairing.gameId()) ? null : pairing.gameId(), opponent,
                        RecordedBy.TD, "dropped", pairing.lightPlayerId());
                repository.updatePairing(forfeited);
                change(pairing, actor, "forfeit", snapshot(pairing), snapshot(forfeited),
                        "Player dropped, opponent wins: " + why);
                forfeits++;
            }
        }
        String notes = mode == DropMode.HOLD_FOR_REPLACEMENT ? HELD + ": " + why : "opponents given wins: " + why;
        repository.updateParticipant(copySeat(current, current.playerId(), ParticipantStatus.WITHDRAWN,
                System.currentTimeMillis(), notes));
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "withdraw",
                "{\"seat\":" + seatId + "}",
                (mode == DropMode.OPPONENTS_WIN ? forfeits + " remaining games given to the opponents" : "seat held for a replacement")
                        + " (" + why + ")", seatId, why));
        reload();
    }

    /** True when the seat was dropped with its games held for a replacement. */
    public synchronized boolean isHeld(int eventId, int seatId) {
        EventParticipant seat = seat(eventId, seatId);
        return seat != null && seat.status() == ParticipantStatus.WITHDRAWN
                && seat.notes() != null && seat.notes().startsWith(HELD);
    }

    /**
     * Someone not in the league claims a held seat: its record and remaining schedule (rules doc). The seat is
     * active again under the new name; the handover is dated in the seat's history. A player who is active in
     * another league that year (a Challenger) leaves it, as a promotion does.
     *
     * @param accountId   the new player's account, or null for a placeholder name
     * @param placeholder the placeholder name when there is no account yet
     */
    public synchronized void claimSeat(int eventId, int seatId, Integer accountId, String placeholder,
                                       String actor, String fromName, String toName, String note) {
        if (!isHeld(eventId, seatId))
            throw new IllegalArgumentException("That seat is not open for a replacement");
        EventParticipant seat = seat(eventId, seatId);
        String label = seat.label();
        if (accountId != null) {
            EventParticipant taken = seatByAccount(eventId, accountId);
            if (taken != null && taken.status() == ParticipantStatus.ACTIVE)
                throw new IllegalArgumentException(toName + " is already in this league");
        } else {
            label = placeholder == null ? "" : placeholder.trim();
            if (label.isEmpty())
                throw new IllegalArgumentException("Type a GEMP name or a placeholder name");
        }
        repository.updateParticipant(new EventParticipant(seat.id(), eventId, accountId, label, ParticipantStatus.ACTIVE,
                seat.tier(), seat.joinedAt(), null, null));
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "seat-claimed",
                fromName, toName, seatId, note == null || note.isBlank() ? "claimed the record and remaining games" : note.trim()));
        if (accountId != null) {
            Integer year = seasonYear(eventId);
            for (LongRunningEvent other : events()) {
                if (other.id() == eventId || year == null || !year.equals(seasonYear(other.id())))
                    continue;
                EventParticipant elsewhere = seatByAccount(other.id(), accountId);
                if (elsewhere != null && elsewhere.status() == ParticipantStatus.ACTIVE) {
                    repository.updateParticipant(copySeat(elsewhere, elsewhere.playerId(), ParticipantStatus.WITHDRAWN,
                            System.currentTimeMillis(), "promoted"));
                    audit(other.id(), actor, "promoted", toName + " took a seat in " + events.get(eventId).name());
                }
            }
        }
        reload();
    }

    /** A director brings a withdrawn player back (#1435 R3). Games already given away stay given. */
    public synchronized void reinstate(int eventId, int seatId, String actor) {
        reinstate(eventId, seatId, actor, "(no reason recorded)");
    }

    /** A director brings a withdrawn player back, with the reason in the seat's history. */
    public synchronized void reinstate(int eventId, int seatId, String actor, String reason) {
        String why = requireReason(reason);
        EventParticipant seat = seat(eventId, seatId);
        if (seat == null || seat.status() != ParticipantStatus.WITHDRAWN)
            throw new IllegalArgumentException("That seat is not withdrawn");
        if (seat.playerId() != null) {
            EventParticipant other = seatByAccount(eventId, seat.playerId());
            if (other != null && other.id() != seatId && other.status() == ParticipantStatus.ACTIVE)
                throw new IllegalArgumentException("That player already has another seat in this league");
        }
        repository.updateParticipant(copySeat(seat, seat.playerId(), ParticipantStatus.ACTIVE, null, null));
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "reinstate",
                "withdrawn", "active", seatId, why));
        reload();
    }

    /** Light and Dark trade places. Only before the game is played. */
    public synchronized void swapSides(int pairingId, String actor) {
        swapSides(pairingId, actor, "(no reason recorded)");
    }

    public synchronized void swapSides(int pairingId, String actor, String reason) {
        String why = requireReason(reason);
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        if (current.state() != PairingState.PUBLISHED || current.lightPlayerId() == null)
            throw new IllegalArgumentException("Sides can be swapped before the game");
        int light = current.lightPlayerId() == current.playerA() ? current.playerB() : current.playerA();
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), current.state(), current.gameId(),
                current.winnerId(), RecordedBy.TD, current.reason(), light);
        repository.updatePairing(updated);
        change(current, actor, "swap-sides", snapshot(current), snapshot(updated), why);
        reload();
    }

    /** A director-assigned game. It does not have to be part of the generated schedule. */
    public synchronized int assignPairing(int eventId, int legId, int playerA, int playerB, int lightPlayerId, String actor) {
        return assignPairing(eventId, legId, playerA, playerB, lightPlayerId, actor, null);
    }

    public synchronized int assignPairing(int eventId, int legId, int playerA, int playerB, int lightPlayerId, String actor,
                                          String reason) {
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
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "assign", null,
                "{\"playerA\":" + playerA + ",\"playerB\":" + playerB + ",\"light\":" + lightPlayerId + "}",
                null, reason == null || reason.isBlank() ? null : reason.trim(), id));
        reload();
        return id;
    }

    /** The event's directors, in order. */
    public synchronized List<String> directors(int eventId) {
        List<String> names = new ArrayList<>();
        LongRunningEvent event = events.get(eventId);
        if (event == null || event.tdList() == null)
            return names;
        for (String part : event.tdList().replace("[", "").replace("]", "").replace("\"", "").split(",")) {
            if (!part.trim().isEmpty())
                names.add(part.trim());
        }
        return names;
    }

    /**
     * Replaces the director list (#1428 R4). At least one director stays, and a director cannot remove themselves
     * (so a league is never left without one by mistake).
     */
    public synchronized void setDirectors(int eventId, List<String> names, String actor, String reason) {
        String why = requireReason(reason);
        LongRunningEvent event = events.get(eventId);
        if (event == null)
            throw new IllegalArgumentException("No event " + eventId);
        List<String> clean = new ArrayList<>();
        for (String name : names == null ? List.<String>of() : names) {
            String trimmed = name == null ? "" : name.trim().replace("\"", "").replace(",", "");
            if (!trimmed.isEmpty() && !clean.contains(trimmed))
                clean.add(trimmed);
        }
        if (clean.isEmpty())
            throw new IllegalArgumentException("A league needs at least one director");
        if (actor != null && isDirector(eventId, actor) && !clean.contains(actor))
            throw new IllegalArgumentException("You cannot remove yourself; ask another director");
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < clean.size(); i++)
            json.append(i == 0 ? "" : ",").append('"').append(clean.get(i)).append('"');
        json.append(']');
        String before = event.tdList();
        repository.updateEvent(new LongRunningEvent(event.id(), event.name(), event.description(), event.status(),
                event.scoringConfig(), json.toString()));
        repository.insertAudit(new EventAudit(0, eventId, actor, System.currentTimeMillis(), "directors",
                before, json.toString(), null, why));
        reload();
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
        String why = requireReason(reason);
        EventPairing current = pairingById.get(pairingId);
        if (current == null)
            throw new IllegalArgumentException("No pairing " + pairingId);
        EventPairing updated = new EventPairing(
                current.id(), current.eventId(), current.legId(), current.playerA(), current.playerB(),
                current.windowStart(), current.windowEnd(), PairingState.VOID, current.gameId(),
                current.winnerId(), RecordedBy.TD, current.reason(), current.lightPlayerId());
        repository.updatePairing(updated);
        change(current, actor, "void-pairing", snapshot(current), snapshot(updated), why);
        reload();
    }

    /** Every seat, withdrawn ones included, with every week counted (#1434). */
    public synchronized List<Week20Pairing.Seed> standings(int eventId) {
        List<Week20Pairing.Seed> season = SeasonStandings.rank(allSeatIds(eventId), pairings(eventId), seed(eventId), true,
                scores(eventId));
        return SeasonStandings.applyPlayoffs(season, pairings(eventId), playoffScores(eventId), seed(eventId));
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

    /** A change to one game: typed action, the pairing, before and after values, and the reason. */
    private void change(EventPairing pairing, String actor, String action, String before, String after, String reason) {
        repository.insertAudit(new EventAudit(0, pairing.eventId(), actor, System.currentTimeMillis(), action,
                before, after, null, reason, pairing.id()));
    }

    /** The pairing as the audit stores it: state, winner seat, game, deadline and Light seat. */
    static String snapshot(EventPairing pairing) {
        StringBuilder json = new StringBuilder("{\"state\":\"").append(pairing.state().name()).append('"');
        if (pairing.winnerId() != null)
            json.append(",\"winner\":").append(pairing.winnerId());
        if (pairing.gameId() != null)
            json.append(",\"game\":\"").append(pairing.gameId().replace("\"", "")).append('"');
        json.append(",\"deadline\":").append(pairing.windowEnd());
        if (pairing.lightPlayerId() != null)
            json.append(",\"light\":").append(pairing.lightPlayerId());
        return json.append('}').toString();
    }

    /** One value from a flat audit JSON object, without quotes; null when absent. */
    static String field(String json, String key) {
        if (json == null)
            return null;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\"" + java.util.regex.Pattern.quote(key) + "\"\\s*:\\s*(\"([^\"]*)\"|(-?\\d+))").matcher(json);
        if (!m.find())
            return null;
        return m.group(2) != null ? m.group(2) : m.group(3);
    }

    /** Director actions need a reason (#1431 R2). */
    static String requireReason(String reason) {
        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("Give a reason for this change");
        String trimmed = reason.trim();
        return trimmed.length() > 255 ? trimmed.substring(0, 255) : trimmed;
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
