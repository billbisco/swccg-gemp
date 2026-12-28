package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.db.vo.StoredLeagueGame;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.events.EventPageDAO;
import com.gempukku.swccgo.events.EventPageService;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.lrevent.EventLeg;
import com.gempukku.swccgo.lrevent.EventPairing;
import com.gempukku.swccgo.lrevent.EventParticipant;
import com.gempukku.swccgo.lrevent.LongRunningEvent;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import com.gempukku.swccgo.lrevent.PlayWindow;
import com.gempukku.swccgo.lrevent.RunningRecord;
import com.gempukku.swccgo.lrevent.Week20Pairing;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * GET /lr-event and GET /lr-event/{id} are the schedule and the win table.
 * POST /lr-event/pairing/{id}/table opens that game for the logged-in player.
 */
public class LongRunningEventRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final LongRunningEventService _events;
    private final HallServer _hall;
    private final GameHistoryService _history;
    private final com.gempukku.swccgo.game.formats.SwccgoFormatLibrary _formats;

    private final com.gempukku.swccgo.game.SwccgCardBlueprintLibrary _library;
    /** {@code null} where the server has none: then it is not said how and when a game was won, and there are no replays. */
    private final EventPageDAO _games;

    public LongRunningEventRequestHandler(Map<Type, Object> context) {
        super(context);
        _events = extractObject(context, LongRunningEventService.class);
        _hall = extractObject(context, HallServer.class);
        _games = (EventPageDAO) context.get(EventPageDAO.class);
        _history = extractObject(context, GameHistoryService.class);
        Object library = context.get(com.gempukku.swccgo.game.SwccgCardBlueprintLibrary.class);
        _library = library instanceof com.gempukku.swccgo.game.SwccgCardBlueprintLibrary
                ? (com.gempukku.swccgo.game.SwccgCardBlueprintLibrary) library : null;
        Object formats = context.get(com.gempukku.swccgo.game.formats.SwccgoFormatLibrary.class);
        _formats = formats instanceof com.gempukku.swccgo.game.formats.SwccgoFormatLibrary
                ? (com.gempukku.swccgo.game.formats.SwccgoFormatLibrary) formats : null;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (("".equals(uri) || "/".equals(uri)) && request.method() == HttpMethod.GET)
            list(responseWriter);
        else if ("/direct".equals(uri) && request.method() == HttpMethod.POST)
            direct(request, responseWriter);
        else if ("/notices".equals(uri) && request.method() == HttpMethod.GET)
            notices(request, responseWriter);
        else if ("/notices/seen".equals(uri) && request.method() == HttpMethod.POST)
            noticesSeen(request, responseWriter);
        else if (uri.startsWith("/pairing/") && uri.endsWith("/table") && request.method() == HttpMethod.POST)
            openTable(uri, request, responseWriter);
        else if (barePairing(uri) != null && request.method() == HttpMethod.GET)
            gameRecord(barePairing(uri), responseWriter);
        else if (accountSearchEvent(uri) != null && request.method() == HttpMethod.GET)
            accountSearch(accountSearchEvent(uri), request, responseWriter);
        else if (eventId(uri) != null && request.method() == HttpMethod.GET)
            detail(eventId(uri), request, responseWriter);
        else
            responseWriter.writeError(404);
    }

    private void list(ResponseWriter responseWriter) {
        List<Map<String, Object>> events = new ArrayList<>();
        for (LongRunningEvent event : _events.events()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", event.id());
            row.put("name", event.name());
            row.put("league", leagueLabel(event.scoringConfig()));
            row.put("status", event.status().name());
            events.add(row);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("events", events);
        responseWriter.writeJsonResponse(toJson(body));
    }

    private void detail(int eventId, HttpRequest request, ResponseWriter responseWriter) throws HttpProcessingException {
        LongRunningEvent event = _events.event(eventId);
        if (event == null)
            throw new HttpProcessingException(404);
        Player viewer = viewerOrNull(request);
        Map<Integer, String> names = names(eventId);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", event.id());
        body.put("name", event.name());
        body.put("league", leagueLabel(event.scoringConfig()));
        body.put("status", event.status().name());
        body.put("you", viewer == null ? null : viewer.getName());
        body.put("director", viewer != null && _events.isDirector(eventId, viewer.getName()));
        body.put("championshipId", pairedChampionship(event));
        List<Map<String, Object>> formats = new ArrayList<>();
        for (EventLeg format : _events.legs(eventId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", format.id());
            row.put("code", format.formatCode());
            row.put("name", formatName(format.formatCode()));
            int scheduled = 0;
            for (EventPairing pairing : _events.pairings(eventId)) {
                if (pairing.legId() == format.id() && pairing.state() != com.gempukku.swccgo.lrevent.PairingState.VOID)
                    scheduled++;
            }
            row.put("scheduled", scheduled);
            com.gempukku.swccgo.lrevent.LegSettings settings = com.gempukku.swccgo.lrevent.LegSettings.parse(format.gameSetup());
            row.put("gameMinutes", settings.gameMinutes());
            row.put("decisionMinutes", settings.decisionMinutes());
            row.put("settings", settings.label());
            row.put("windowStart", format.windowStart());
            row.put("windowEnd", format.windowEnd());
            row.put("started", _events.legStarted(eventId, format.id()));
            formats.add(row);
        }
        body.put("formats", formats);
        Map<String, String> formatNames = new LinkedHashMap<>();
        for (EventLeg format : _events.legs(eventId))
            formatNames.put(format.formatCode(), formatName(format.formatCode()));
        body.put("formatNames", formatNames);
        List<Map<String, Object>> standings = new ArrayList<>();
        Map<Integer, int[]> scores = _events.scores(eventId);
        for (Week20Pairing.Seed seed : _events.standings(eventId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            EventParticipant standing = seat(eventId, seed.playerId());
            row.put("player", seatName(eventId, seed.playerId(), names));
            row.put("wins", seed.wins());
            row.put("losses", seed.losses());
            row.put("extensions", _events.extensionsLeft(eventId, seed.playerId()));
            int[] score = scores.get(seed.playerId());
            row.put("differential", score == null ? 0 : score[0]);
            row.put("lostPile", score == null ? 0 : score[1]);
            row.put("concedes", _events.concedes(eventId, seed.playerId()));
            row.put("withdrawn", standing != null && standing.status() == com.gempukku.swccgo.lrevent.ParticipantStatus.WITHDRAWN);
            row.put("seatOpen", _events.isHeld(eventId, seed.playerId()));
            standings.add(row);
        }
        body.put("standings", standings);
        body.put("scoring", _events.scoringLines(eventId));
        Map<Integer, EventLeg> legs = new LinkedHashMap<>();
        for (EventLeg leg : _events.legs(eventId))
            legs.put(leg.id(), leg);
        boolean director = viewer != null && _events.isDirector(eventId, viewer.getName());
        long now = System.currentTimeMillis();
        Map<String, EventPageDAO.LeagueGame> stored = stored(_events.pairings(eventId));
        List<Map<String, Object>> games = new ArrayList<>();
        for (EventPairing pairing : _events.pairings(eventId)) {
            EventLeg leg = legs.get(pairing.legId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", pairing.id());
            row.put("format", leg == null ? "" : leg.formatCode());
            row.put("playerA", seatName(eventId, pairing.playerA(), names));
            row.put("playerB", seatName(eventId, pairing.playerB(), names));
            row.put("light", pairing.lightPlayerId() == null ? "" : seatName(eventId, pairing.lightPlayerId(), names));
            EventParticipant sideA = seat(eventId, pairing.playerA());
            EventParticipant sideB = seat(eventId, pairing.playerB());
            row.put("ready", sideA != null && sideA.playerId() != null && sideB != null && sideB.playerId() != null);
            row.put("windowStart", pairing.windowStart());
            row.put("windowEnd", pairing.windowEnd());
            row.put("opens", PlayWindow.opens(pairing.windowStart()));
            row.put("closes", pairing.windowEnd());
            row.put("state", pairing.state().name());
            row.put("winner", pairing.winnerId() == null ? "" : seatName(eventId, pairing.winnerId(), names));
            row.put("week20", "week-20".equals(pairing.reason()));
            int playoffPlace = com.gempukku.swccgo.lrevent.SeasonStandings.playoffPlace(pairing);
            if (playoffPlace > 0)
                row.put("playoff", playoffPlace);
            row.put("tableOpen", LongRunningEventService.isTableOpen(pairing.gameId()));
            row.put("overdue", LongRunningEventService.isOverdue(pairing, now));
            boolean seatOpen = pairing.state() == com.gempukku.swccgo.lrevent.PairingState.PUBLISHED
                    && (_events.isHeld(eventId, pairing.playerA()) || _events.isHeld(eventId, pairing.playerB()));
            row.put("seatOpen", seatOpen);
            List<String> tokenUses = new ArrayList<>();
            for (com.gempukku.swccgo.lrevent.ExtensionToken token : _events.tokensOn(pairing.id()))
                tokenUses.add(seatName(eventId, token.seatId(), names));
            row.put("tokens", tokenUses);
            row.put("directorExtensions", _events.directorExtensionsOn(pairing.id()));
            row.put("tokenWeek", _events.canMoveLate(pairing.id()));
            row.put("tokenEarly", _events.canMoveEarly(pairing.id(), now));
            boolean early = _events.movedEarly(pairing.id());
            row.put("movedEarly", early);
            row.put("scheduledStart", early ? pairing.windowStart() + PlayWindow.WEEK_MS : pairing.windowStart());
            row.put("conceded", _events.concededBeforePlay(pairing.id()));
            com.gempukku.swccgo.lrevent.EventAudit scoreRow = _events.scoreRow(pairing);
            if (scoreRow != null) {
                row.put("differential", fieldInt(scoreRow.afterJson(), "diff"));
                row.put("lostPile", fieldInt(scoreRow.afterJson(), "lostPile"));
            }
            List<Map<String, Object>> problems = new ArrayList<>();
            for (com.gempukku.swccgo.lrevent.EventAudit problem : _events.openProblems(pairing.id())) {
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("by", problem.actor());
                line.put("at", problem.at());
                line.put("note", problem.note());
                problems.add(line);
            }
            row.put("problems", problems);
            row.put("review", _events.openReview(pairing.id()) != null);
            EventPageDAO.LeagueGame finished = stored.get(pairing.gameId());
            putHow(row, eventId, pairing, finished, names);
            row.put("aReplay", replayFor(sideA, finished));
            row.put("bReplay", replayFor(sideB, finished));
            List<Map<String, Object>> earlier = new ArrayList<>();
            for (String gameId : _events.earlierGames(pairing.id())) {
                EventPageDAO.LeagueGame old = stored.get(gameId);
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("game", gameId);
                line.put("aReplay", replayFor(sideA, old));
                line.put("bReplay", replayFor(sideB, old));
                earlier.add(line);
            }
            row.put("earlier", earlier);
            List<com.gempukku.swccgo.lrevent.EventAudit> history = _events.pairingHistory(pairing.id());
            row.put("lastChange", lastChange(pairing, names));
            if (director) {
                List<Map<String, Object>> log = new ArrayList<>();
                for (com.gempukku.swccgo.lrevent.EventAudit audit : history)
                    log.add(auditRow(audit, eventId, names, null));
                row.put("log", log);
            }
            games.add(row);
        }
        List<Map<String, Object>> players = new ArrayList<>();
        for (EventParticipant participant : _events.participants(eventId)) {
            if (participant.status() != com.gempukku.swccgo.lrevent.ParticipantStatus.ACTIVE)
                continue;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", participant.id());
            row.put("name", seatName(eventId, participant.id(), names));
            players.add(row);
        }
        body.put("players", players);
        Integer yourTokens = null;
        if (viewer != null) {
            Integer yourSeat = _events.seatOf(eventId, viewer.getId());
            if (yourSeat != null)
                yourTokens = _events.extensionsLeft(eventId, yourSeat);
        }
        body.put("yourTokens", yourTokens);
                body.put("roster", roster(eventId, names, director));
        if (director) {
            body.put("directors", _events.directors(eventId));
            body.put("playoffBlocker", _events.playoffBlocker(eventId));
            List<Map<String, Object>> ties = new ArrayList<>();
            for (Map.Entry<Integer, List<Integer>> tie : _events.playoffTies(eventId).entrySet()) {
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("place", tie.getKey());
                List<String> who = new ArrayList<>();
                for (Integer seatId : tie.getValue())
                    who.add(seatName(eventId, seatId, names));
                line.put("players", who);
                ties.add(line);
            }
            body.put("playoffTies", ties);
        }
        if (director) {
            Map<Integer, EventPairing> byId = new LinkedHashMap<>();
            for (EventPairing pairing : _events.pairings(eventId))
                byId.put(pairing.id(), pairing);
            List<Map<String, Object>> attention = new ArrayList<>();
            for (EventPairing late : _events.overdue(eventId, now)) {
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("kind", "overdue");
                line.put("pairingId", late.id());
                line.put("game", gameLabel(eventId, late, legs, names));
                line.put("deadline", late.windowEnd());
                attention.add(line);
            }
            for (EventPairing pairing : _events.pairings(eventId)) {
                List<com.gempukku.swccgo.lrevent.EventAudit> open = _events.openProblems(pairing.id());
                if (!open.isEmpty()) {
                    Map<String, Object> line = new LinkedHashMap<>();
                    line.put("kind", "problem");
                    line.put("pairingId", pairing.id());
                    line.put("game", gameLabel(eventId, pairing, legs, names));
                    List<String> notes = new ArrayList<>();
                    for (com.gempukku.swccgo.lrevent.EventAudit problem : open)
                        notes.add(problem.actor() + ": " + problem.note());
                    line.put("notes", notes);
                    line.put("at", open.get(open.size() - 1).at());
                    EventPageDAO.LeagueGame finished = stored.get(pairing.gameId());
                    line.put("aReplay", replayFor(seat(eventId, pairing.playerA()), finished));
                    line.put("bReplay", replayFor(seat(eventId, pairing.playerB()), finished));
                    line.put("state", pairing.state().name());
                    line.put("playerA", seatName(eventId, pairing.playerA(), names));
                    line.put("playerB", seatName(eventId, pairing.playerB(), names));
                    attention.add(line);
                }
                com.gempukku.swccgo.lrevent.EventAudit flagged = _events.openReview(pairing.id());
                if (flagged != null) {
                    Map<String, Object> line = new LinkedHashMap<>();
                    line.put("kind", "review");
                    line.put("pairingId", pairing.id());
                    line.put("game", gameLabel(eventId, pairing, legs, names));
                    line.put("reason", fieldText(flagged.afterJson(), "why"));
                    line.put("winner", pairing.winnerId() == null ? "" : seatName(eventId, pairing.winnerId(), names));
                    line.put("at", flagged.at());
                    line.put("state", pairing.state().name());
                    line.put("playerA", seatName(eventId, pairing.playerA(), names));
                    line.put("playerB", seatName(eventId, pairing.playerB(), names));
                    EventPageDAO.LeagueGame finished = stored.get(pairing.gameId());
                    line.put("aReplay", replayFor(seat(eventId, pairing.playerA()), finished));
                    line.put("bReplay", replayFor(seat(eventId, pairing.playerB()), finished));
                    attention.add(line);
                }
            }
            for (EventParticipant participant : _events.participants(eventId)) {
                int conceded = _events.concedes(eventId, participant.id());
                if (conceded > com.gempukku.swccgo.lrevent.LongRunningEventService.CONCEDE_ALERT) {
                    Map<String, Object> line = new LinkedHashMap<>();
                    line.put("kind", "concedes");
                    line.put("player", seatName(eventId, participant.id(), names));
                    line.put("count", conceded);
                    attention.add(line);
                }
            }
            List<Map<String, Object>> audit = new ArrayList<>();
            List<com.gempukku.swccgo.lrevent.EventAudit> rows = _events.audit(eventId);
            for (int i = rows.size() - 1; i >= 0 && audit.size() < 300; i--) {
                com.gempukku.swccgo.lrevent.EventAudit row = rows.get(i);
                EventPairing about = row.pairingId() == null ? null : byId.get(row.pairingId());
                Map<String, Object> line = auditRow(row, eventId, names, about == null ? null : gameLabel(eventId, about, legs, names));
                audit.add(line);
                if ("auto-release".equals(row.action()) && now - row.at() < 14L * 24 * 60 * 60 * 1000) {
                    Map<String, Object> notice = new LinkedHashMap<>();
                    notice.put("kind", "released");
                    notice.put("pairingId", row.pairingId());
                    notice.put("game", line.get("game"));
                    notice.put("at", row.at());
                    notice.put("reason", row.note());
                    attention.add(notice);
                }
            }
            body.put("attention", attention);
            body.put("audit", audit);
        }
        String requested = query(request, "player");
        Integer filterSeat = null;
        String filter = "all";
        if (requested == null || requested.isBlank()) {
            if (viewer != null) {
                for (EventParticipant participant : _events.participants(eventId)) {
                    if (participant.playerId() != null && participant.playerId() == viewer.getId()
                            && participant.status() == com.gempukku.swccgo.lrevent.ParticipantStatus.ACTIVE) {
                        filterSeat = participant.id();
                        filter = seatName(eventId, participant.id(), names);
                    }
                }
            }
        } else if (!"all".equalsIgnoreCase(requested)) {
            EventParticipant match = seatByName(eventId, requested);
            filterSeat = match.id();
            filter = seatName(eventId, match.id(), names);
        }
        body.put("filter", filter);
        if (filterSeat != null) {
            Map<Integer, String> records = RunningRecord.afterEachGame(filterSeat, _events.pairings(eventId));
            List<Map<String, Object>> mine = new ArrayList<>();
            for (int i = 0; i < games.size(); i++) {
                EventPairing pairing = _events.pairings(eventId).get(i);
                if (pairing.playerA() != filterSeat && pairing.playerB() != filterSeat)
                    continue;
                Map<String, Object> row = games.get(i);
                int opponent = pairing.playerA() == filterSeat ? pairing.playerB() : pairing.playerA();
                row.put("opponent", seatName(eventId, opponent, names));
                row.put("side", pairing.lightPlayerId() != null && pairing.lightPlayerId() == filterSeat ? "Light" : "Dark");
                row.put("record", records.get(pairing.id()));
                row.put("result", pairing.winnerId() == null ? "" : seatName(eventId, pairing.winnerId(), names));
                mine.add(row);
            }
            games = mine;
        }
        body.put("games", games);
        responseWriter.writeJsonResponse(toJson(body));
    }

    /** The last thing that somebody has changed about this game, with the reason, or {@code null}. */
    private Map<String, Object> lastChange(EventPairing pairing, Map<Integer, String> names) {
        Map<String, Object> lastChange = null;
        for (com.gempukku.swccgo.lrevent.EventAudit audit : _events.pairingHistory(pairing.id())) {
            // A problem report shows under the game (problems) until answered; it is not a change.
            if (audit.note() != null && !"problem".equals(audit.action()))
                lastChange = auditRow(audit, pairing.eventId(), names, null);
        }
        return lastChange;
    }

    private void direct(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player actor = getResourceOwnerSafely(request, getFormParameterSafely(post, "participantId"));
            String action = getFormParameterSafely(post, "action");
            if ("season".equals(action)) {
                if (!actor.hasType(Player.Type.ADMIN))
                    throw new HttpProcessingException(403);
                openSeason(actor, post, responseWriter);
                return;
            }
            int eventId = integer(getFormParameterSafely(post, "eventId"));
            LongRunningEvent event = _events.event(eventId);
            if (event == null)
                throw new HttpProcessingException(404);
            boolean ownFormat = "join".equals(action) || "leave".equals(action) || "token".equals(action)
                    || "concede".equals(action) || "problem".equals(action);
            if (!ownFormat && !_events.isDirector(eventId, actor.getName()))
                throw new HttpProcessingException(403);
            try {
                run(action, eventId, actor, post);
            } catch (IllegalArgumentException ex) {
                refused(responseWriter, ex.getMessage());
                return;
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", true);
            responseWriter.writeJsonResponse(toJson(body));
        } finally {
            post.destroy();
        }
    }

    private void openSeason(Player actor, HttpPostRequestDecoder post, ResponseWriter responseWriter) throws Exception {
        try {
            String directors = directorList(text(post, "directors"), actor.getName());
            List<com.gempukku.swccgo.lrevent.RosterName> championship = roster(text(post, "championship"));
            List<com.gempukku.swccgo.lrevent.RosterName> challenger = roster(text(post, "challenger"));
            int[] ids = _events.openSeason(
                    text(post, "championshipName"), text(post, "challengerName"), directors,
                    LongRunningEventService.monday(text(post, "championshipStart")),
                    LongRunningEventService.monday(text(post, "challengerStart")),
                    championship, challenger);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", true);
            body.put("championshipId", ids[0]);
            body.put("challengerId", ids[1]);
            responseWriter.writeJsonResponse(toJson(body));
        } catch (IllegalArgumentException ex) {
            refused(responseWriter, ex.getMessage());
        }
    }

    private String directorList(String raw, String actor) {
        java.util.LinkedHashSet<String> names = new java.util.LinkedHashSet<>();
        for (String part : raw.split("[\\n,]")) {
            String name = part.trim();
            if (name.isEmpty())
                continue;
            if (name.indexOf('"') >= 0 || name.indexOf('\\') >= 0)
                throw new IllegalArgumentException("Director names cannot contain quotes");
            names.add(name);
        }
        if (!names.contains(actor))
            throw new IllegalArgumentException("Add your own name to the directors");
        StringBuilder json = new StringBuilder("[");
        boolean first = true;
        for (String name : names) {
            if (!first)
                json.append(',');
            first = false;
            json.append('"').append(name).append('"');
        }
        json.append(']');
        return json.toString();
    }

    private List<com.gempukku.swccgo.lrevent.RosterName> roster(String raw) {
        List<com.gempukku.swccgo.lrevent.RosterName> names = new ArrayList<>();
        if (raw == null || raw.isBlank())
            return names;
        for (String part : raw.split("[\\n,]")) {
            String name = part.trim();
            if (name.isEmpty())
                continue;
            Player player = _playerDao.getPlayer(name);
            names.add(new com.gempukku.swccgo.lrevent.RosterName(player == null ? null : player.getId(), name));
        }
        return names;
    }

    /** Director changes that must carry a reason (swccg-guild/work#1431 R2, #1433 R3). */
    static final java.util.Set<String> NEEDS_REASON = java.util.Set.of(
            "void", "swap", "release", "extend", "result", "forfeit", "withdraw", "seat", "assign", "replay",
            "leg-settings", "change-seat", "claim-seat", "reinstate", "season-dates", "close-problem", "reviewed",
            "align-dates", "playoffs", "directors");

    private void run(String action, int eventId, Player actor, HttpPostRequestDecoder post) throws Exception {
        int pairingId = integer(getFormParameterSafely(post, "pairingId"));
        String reason = text(post, "reason");
        if (("change-seat".equals(action) || "claim-seat".equals(action)) && reason.isEmpty())
            reason = text(post, "note");
        if (NEEDS_REASON.contains(action) && reason.isEmpty())
            throw new IllegalArgumentException("Give a reason for this change");
        if ("week20".equals(action))
            _events.publishWeek20(eventId);
        else if ("playoffs".equals(action))
            _events.publishPlayoffs(eventId, actor.getName(), reason);
        else if ("directors".equals(action))
            _events.setDirectors(eventId, java.util.Arrays.asList(text(post, "names").split("[\\n,]")), actor.getName(), reason);
        else if ("void".equals(action))
            _events.voidPairing(pairingId, actor.getName(), reason);
        else if ("replay".equals(action))
            _events.replayPairing(pairingId, actor.getName(), reason, System.currentTimeMillis());
        else if ("swap".equals(action))
            _events.swapSides(pairingId, actor.getName(), reason);
        else if ("release".equals(action))
            _events.releaseTable(pairingId, actor.getName(), reason);
        else if ("extend".equals(action))
            _events.grantExtension(pairingId, seatId(eventId, text(post, "player")), actor.getName(), reason,
                    "token".equals(text(post, "kind")), "early".equals(text(post, "move")));
        else if ("result".equals(action) || "forfeit".equals(action)) {
            com.gempukku.swccgo.lrevent.PairingState state = "forfeit".equals(action)
                    ? com.gempukku.swccgo.lrevent.PairingState.FORFEIT
                    : com.gempukku.swccgo.lrevent.PairingState.PLAYED;
            _events.recordResult(pairingId, seatId(eventId, text(post, "winner")), state,
                    com.gempukku.swccgo.lrevent.RecordedBy.TD, actor.getName(), reason);
        } else if ("withdraw".equals(action)) {
            String mode = text(post, "mode");
            if (mode == null || mode.isBlank())
                throw new IllegalArgumentException("Choose what happens to the remaining games");
            _events.withdraw(eventId, seatId(eventId, text(post, "player")), actor.getName(), reason,
                    "wins".equals(mode) ? LongRunningEventService.DropMode.OPPONENTS_WIN
                            : LongRunningEventService.DropMode.HOLD_FOR_REPLACEMENT);
        } else if ("token".equals(action)) {
            _events.useExtension(pairingId, actor.getId(), actor.getName(), System.currentTimeMillis(),
                    "early".equals(text(post, "move")));
        } else if ("concede".equals(action)) {
            _events.concedeBeforePlay(pairingId, actor.getId(), actor.getName());
        } else if ("problem".equals(action)) {
            _events.reportProblem(pairingId, actor.getId(), actor.getName(), text(post, "note"));
        } else if ("close-problem".equals(action) || "reviewed".equals(action)) {
            _events.closeProblem(pairingId, actor.getName(), reason, "reviewed".equals(action));
        } else if ("align-dates".equals(action)) {
            _events.alignChallenger(eventId, integer(getFormParameterSafely(post, "championshipId")), actor.getName(), reason);
        } else if ("reinstate".equals(action)) {
            _events.reinstate(eventId, integer(getFormParameterSafely(post, "seatId")), actor.getName(), reason);
        } else if ("claim-seat".equals(action)) {
            int seatId = integer(getFormParameterSafely(post, "seatId"));
            String accountName = text(post, "account");
            String placeholder = text(post, "placeholder");
            String fromName = seatName(eventId, seatId, names(eventId));
            if (accountName != null && !accountName.isBlank()) {
                Player account = _playerDao.getPlayer(accountName.trim());
                if (account == null)
                    throw new IllegalArgumentException("No GEMP account is called " + accountName.trim());
                _events.claimSeat(eventId, seatId, account.getId(), null, actor.getName(), fromName, account.getName(), reason);
            } else {
                _events.claimSeat(eventId, seatId, null, placeholder, actor.getName(), fromName,
                        placeholder == null ? "" : placeholder.trim(), reason);
            }
        }
        else if ("seat".equals(action))
            _events.takeChampionshipSeat(eventId, integer(getFormParameterSafely(post, "challengerId")),
                    seatId(eventId, text(post, "outgoing")), playerId(text(post, "incoming")), actor.getName(), reason);
        else if ("assign".equals(action)) {
            int playerA = seatId(eventId, text(post, "playerA"));
            int playerB = seatId(eventId, text(post, "playerB"));
            int light = seatId(eventId, text(post, "light"));
            _events.assignPairing(eventId, integer(getFormParameterSafely(post, "legId")), playerA, playerB, light, actor.getName(), reason);
        } else if ("leg-settings".equals(action)) {
            _events.updateLegSettings(eventId, integer(getFormParameterSafely(post, "legId")),
                    new com.gempukku.swccgo.lrevent.LegSettings(
                            integer(getFormParameterSafely(post, "gameMinutes")),
                            integer(getFormParameterSafely(post, "decisionMinutes"))),
                    actor.getName(), reason);
        } else if ("season-dates".equals(action)) {
            _events.moveSeason(eventId, LongRunningEventService.monday(text(post, "start")), actor.getName(), reason);
        } else if ("publish-format".equals(action))
            _events.publishChallengerFormat(eventId, integer(getFormParameterSafely(post, "legId")));
        else if ("change-seat".equals(action)) {
            int seatId = integer(getFormParameterSafely(post, "seatId"));
            String accountName = text(post, "account");
            String placeholder = text(post, "placeholder");
            Map<Integer, String> names = names(eventId);
            String fromName = seatName(eventId, seatId, names);
            if (accountName != null && !accountName.isBlank()) {
                Player account = _playerDao.getPlayer(accountName.trim());
                if (account == null)
                    throw new IllegalArgumentException("No GEMP account is called " + accountName.trim());
                _events.changeSeat(eventId, seatId, account.getId(), null, actor.getName(), fromName, account.getName(), reason);
            } else {
                _events.changeSeat(eventId, seatId, null, placeholder, actor.getName(), fromName,
                        placeholder == null ? "" : placeholder.trim(), reason);
            }
        }
        else if ("bind".equals(action))
            _events.bindAccount(eventId, seatByName(eventId, text(post, "seat")).id(), playerId(text(post, "player")), actor.getName());
        else if ("add-player".equals(action)) {
            String added = text(post, "player");
            Player existing = _playerDao.getPlayer(added);
            if (existing == null)
                _events.addRosterLine(eventId, new com.gempukku.swccgo.lrevent.RosterName(null, added));
            else
                _events.addChallengerPlayer(eventId, existing.getId());
        }
        else if ("join".equals(action))
            _events.enterFormat(eventId, integer(getFormParameterSafely(post, "legId")), actor.getId());
        else if ("leave".equals(action))
            _events.leaveFormat(eventId, integer(getFormParameterSafely(post, "legId")), actor.getId());
        else
            throw new IllegalArgumentException("Unknown action");
    }

    /** The seat in this event for a name: a placeholder label or the name of the account sitting there. */
    private int seatId(int eventId, String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name the player");
        EventParticipant seat = seatByName(eventId, name.trim());
        if (seat == null)
            throw new IllegalArgumentException(name.trim() + " has no seat in this league");
        return seat.id();
    }

    private int playerId(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name the player");
        Player player = _playerDao.getPlayer(name);
        if (player == null)
            throw new IllegalArgumentException("No player named " + name);
        return player.getId();
    }

    private static void refused(ResponseWriter responseWriter, String message) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", message);
        responseWriter.writeJsonResponse(toJson(error));
    }

    private void gameRecord(int pairingId, ResponseWriter responseWriter) throws HttpProcessingException {
        EventPairing pairing = _events.pairing(pairingId);
        if (pairing == null)
            throw new HttpProcessingException(404);
        LongRunningEvent event = _events.event(pairing.eventId());
        Map<Integer, String> names = names(pairing.eventId());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("eventName", event == null ? "" : event.name());
        EventLeg format = leg(pairing.eventId(), pairing.legId());
        body.put("format", format == null ? "" : format.formatCode());
        if (format != null)
            body.put("formatNames", Map.of(format.formatCode(), formatName(format.formatCode())));
        body.put("week", pairing.windowStart());
        body.put("result", pairing.winnerId() == null ? "" : seatName(pairing.eventId(), pairing.winnerId(), names));
        body.put("eventId", pairing.eventId());
        body.put("id", pairing.id());
        body.put("state", pairing.state().name());
        body.put("conceded", _events.concededBeforePlay(pairing.id()));
        putHow(body, pairing.eventId(), pairing, stored(List.of(pairing)).get(pairing.gameId()), names);
        body.put("lastChange", lastChange(pairing, names));
        StoredLeagueGame game = stored(pairing.gameId());
        List<Map<String, Object>> seats = new ArrayList<>();
        seats.add(seatRecord(pairing.eventId(), pairing.playerA(), pairing.lightPlayerId(), game, names));
        seats.add(seatRecord(pairing.eventId(), pairing.playerB(), pairing.lightPlayerId(), game, names));
        body.put("seats", seats);
        responseWriter.writeJsonResponse(toJson(body));
    }

    private Map<String, Object> seatRecord(int eventId, int seatId, Integer lightSeat, StoredLeagueGame game, Map<Integer, String> names) {
        EventParticipant participant = seat(eventId, seatId);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", seatName(eventId, seatId, names));
        String deckName = "";
        String deck = "";
        String replay = "";
        if (game != null && participant != null && participant.playerId() != null) {
            boolean winner = game.winnerId() != null && game.winnerId().equals(participant.playerId());
            deckName = winner ? blank(game.winnerDeckName()) : blank(game.loserDeckName());
            boolean light = lightSeat != null && lightSeat == seatId;
            deck = light ? blank(game.lightDeck()) : blank(game.darkDeck());
            String recording = winner ? game.winnerRecording() : game.loserRecording();
            if (recording != null && !recording.isBlank())
                replay = gameLink(participant, recording);
        }
        row.put("deckName", deckName);
        row.put("deck", deck);
        row.put("cards", deckGroups(_library, deck));
        row.put("replay", replay);
        return row;
    }

    /**
     * A saved deck string ("6_171,6_162,...") as a readable list for the public game page (rules doc § Promotion:
     * "all decks and replays will be made public following the completion of each game"): card types in the
     * order they first appear, each card with its count.
     */
    static List<Map<String, Object>> deckGroups(com.gempukku.swccgo.game.SwccgCardBlueprintLibrary _library, String deck) {
        List<Map<String, Object>> groups = new ArrayList<>();
        if (deck == null || deck.isBlank())
            return groups;
        Map<String, Map<String, Integer>> byType = new LinkedHashMap<>();
        for (String raw : deck.split(",")) {
            String id = raw.trim();
            if (id.isEmpty())
                continue;
            String type = "Cards";
            String title = id;
            if (_library != null) {
                try {
                    com.gempukku.swccgo.game.SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(id);
                    if (blueprint != null) {
                        title = blueprint.getTitle();
                        if (blueprint.getCardCategory() != null)
                            type = typeLabel(blueprint.getCardCategory().name());
                    }
                } catch (RuntimeException unknown) {
                    // an unknown card keeps its id
                }
            }
            byType.computeIfAbsent(type, t -> new LinkedHashMap<>()).merge(title, 1, Integer::sum);
        }
        for (Map.Entry<String, Map<String, Integer>> type : byType.entrySet()) {
            Map<String, Object> group = new LinkedHashMap<>();
            group.put("type", type.getKey());
            List<Map<String, Object>> cards = new ArrayList<>();
            int total = 0;
            for (Map.Entry<String, Integer> card : type.getValue().entrySet()) {
                Map<String, Object> line = new LinkedHashMap<>();
                line.put("count", card.getValue());
                line.put("title", card.getKey());
                cards.add(line);
                total += card.getValue();
            }
            group.put("total", total);
            group.put("cards", cards);
            groups.add(group);
        }
        return groups;
    }

    private static String typeLabel(String category) {
        String lower = category.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1) + "s";
    }

    /** The viewer's league notices (#1437 R1): newest first, with how many are new since they last looked. */
    private void notices(HttpRequest request, ResponseWriter responseWriter) throws HttpProcessingException {
        Player viewer = viewerOrNull(request);
        Map<String, Object> body = new LinkedHashMap<>();
        List<Map<String, Object>> list = new ArrayList<>();
        int unseen = 0;
        if (viewer != null) {
            long now = System.currentTimeMillis();
            long seen = _events.noticesSeen(viewer.getId());
            for (LongRunningEventService.Notice notice : _events.notices(viewer.getId(), viewer.getName(), now)) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("at", notice.at());
                row.put("eventId", notice.eventId());
                row.put("pairingId", notice.pairingId());
                row.put("kind", notice.kind());
                row.put("text", noticeText(notice));
                boolean fresh = notice.at() > seen;
                row.put("new", fresh);
                if (fresh)
                    unseen++;
                list.add(row);
            }
        }
        body.put("unseen", unseen);
        body.put("notices", list);
        responseWriter.writeJsonResponse(toJson(body));
    }

    private void noticesSeen(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player viewer = getResourceOwnerSafely(request, getFormParameterSafely(post, "participantId"));
            _events.markNoticesSeen(viewer.getId(), System.currentTimeMillis());
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("ok", true);
            responseWriter.writeJsonResponse(toJson(body));
        } finally {
            post.destroy();
        }
    }

    private String noticeText(LongRunningEventService.Notice notice) {
        LongRunningEvent event = _events.event(notice.eventId());
        String league = event == null ? "League" : event.name();
        String game = "";
        if (notice.pairingId() != null) {
            EventPairing pairing = _events.pairing(notice.pairingId());
            if (pairing != null) {
                Map<Integer, EventLeg> legs = new LinkedHashMap<>();
                for (EventLeg leg : _events.legs(notice.eventId()))
                    legs.put(leg.id(), leg);
                game = gameLabel(notice.eventId(), pairing, legs, names(notice.eventId()));
            }
        }
        String who = notice.actor() == null ? "" : notice.actor();
        String why = notice.note() == null || notice.note().isBlank() ? "" : " (" + notice.note() + ")";
        switch (notice.kind()) {
            case "schedule":
                return league + ": the schedule is published.";
            case "deadline":
                return league + ": " + game + " is due within 48 hours.";
            case "result":
                return league + ": a result was recorded for " + game + (who.isEmpty() || "GEMP".equals(who) ? "." : " by " + who + why + ".");
            case "token":
                return league + ": " + who + " used a token on " + game + ".";
            case "answered":
                return league + ": the director answered the problem report on " + game + why + ".";
            default:
                return league + ": " + who + " changed " + game + why + ".";
        }
    }

    /** All games of these pairings at once, also those that were replayed later, by their ids as the pairings have them. */
    private Map<String, EventPageDAO.LeagueGame> stored(List<EventPairing> pairings) {
        Set<Integer> ids = new java.util.TreeSet<>();
        for (EventPairing pairing : pairings) {
            List<String> all = new ArrayList<>(_events.earlierGames(pairing.id()));
            all.add(pairing.gameId());
            for (String id : all)
                if (id != null && id.matches("\\d{1,9}"))
                    ids.add(Integer.valueOf(id));
        }
        Map<String, EventPageDAO.LeagueGame> games = new LinkedHashMap<>();
        if (_games != null)
            _games.gamesById(ids).forEach(game -> games.put(String.valueOf(game.game().id()), game));
        return games;
    }

    /** When the game was over, and how it was won. A director can have given it to the other player: then only the time is right. */
    private void putHow(Map<String, Object> row, int eventId, EventPairing pairing, EventPageDAO.LeagueGame game, Map<Integer, String> names) {
        if (game == null || pairing.state() != com.gempukku.swccgo.lrevent.PairingState.PLAYED)
            return;
        row.put("playedAt", game.game().end());
        EventParticipant winner = pairing.winnerId() == null ? null : seat(eventId, pairing.winnerId());
        if (winner != null && winner.playerId() != null && winner.playerId().equals(game.game().winnerId()))
            row.put("how", EventPageService.why(seatName(eventId, pairing.winnerId() == pairing.playerA() ? pairing.playerB() : pairing.playerA(), names), game.game().winReason()));
    }

    private static String replayFor(EventParticipant participant, EventPageDAO.LeagueGame game) {
        if (game == null || participant == null || participant.playerId() == null)
            return "";
        boolean winner = game.game().winnerId() != null && game.game().winnerId().equals(participant.playerId());
        String recording = winner ? game.winnerRecording() : game.loserRecording();
        if (recording == null || recording.isBlank())
            return "";
        return gameLink(participant, recording);
    }

    /**
     * The game link of a league game. A recording is named by its game. It opens on the public view; the page's View
     * list reaches each seat.
     */
    private static String gameLink(EventParticipant participant, String recording) {
        String link = com.gempukku.swccgo.game.GameRecorder.GAME_LINK + "$" + recording;
        return link;
    }

    private StoredLeagueGame stored(String gameId) {
        if (gameId == null || gameId.isBlank())
            return null;
        try {
            return _history.getStoredGame(Integer.parseInt(gameId));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String blank(String value) {
        return value == null ? "" : value;
    }

    private static String query(HttpRequest request, String key) {
        List<String> values = new QueryStringDecoder(request.getUri()).parameters().get(key);
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    private static Integer barePairing(String uri) {
        if (uri == null || !uri.startsWith("/pairing/") || uri.endsWith("/table") || uri.indexOf('/', "/pairing/".length()) >= 0)
            return null;
        try {
            return Integer.valueOf(uri.substring("/pairing/".length()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void openTable(String uri, HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Integer pairingId = pairingId(uri);
        if (pairingId == null)
            throw new HttpProcessingException(404);
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(post, "participantId");
            String deckName = getFormParameterSafely(post, "deckName");
            Player player = getResourceOwnerSafely(request, participantId);
            EventPairing pairing = _events.pairing(pairingId);
            if (pairing == null || pairing.state() != com.gempukku.swccgo.lrevent.PairingState.PUBLISHED)
                throw new HttpProcessingException(404);
            try {
                _events.assertPlayable(pairing.id(), System.currentTimeMillis());
            } catch (IllegalArgumentException ex) {
                refused(responseWriter, ex.getMessage());
                return;
            }
            EventParticipant sideA = seat(pairing.eventId(), pairing.playerA());
            EventParticipant sideB = seat(pairing.eventId(), pairing.playerB());
            if (sideA == null || sideB == null || sideA.playerId() == null || sideB.playerId() == null) {
                refused(responseWriter, "That seat has no account yet");
                return;
            }
            if (player.getId() != sideA.playerId() && player.getId() != sideB.playerId())
                throw new HttpProcessingException(403);
            int opponentId = player.getId() == sideA.playerId() ? sideB.playerId() : sideA.playerId();
            Player opponent = _playerDao.getPlayer(opponentId);
            if (opponent == null)
                throw new HttpProcessingException(404);
            EventLeg leg = leg(pairing.eventId(), pairing.legId());
            LongRunningEvent event = _events.event(pairing.eventId());
            if (leg == null || event == null)
                throw new HttpProcessingException(404);
            try {
                _events.claimTable(pairing.id());
            } catch (IllegalArgumentException ex) {
                refused(responseWriter, ex.getMessage());
                return;
            }
            try {
                _hall.openLeaguePairing(player, leg.formatCode(), deckName, opponent.getName(), event.name(), pairing.id(),
                        com.gempukku.swccgo.lrevent.LegSettings.parse(leg.gameSetup()));
            } catch (HallException ex) {
                _events.releaseTable(pairing.id(), LongRunningEventService.SYSTEM, "The table could not be opened: " + ex.getMessage());
                refused(responseWriter, ex.getMessage());
                return;
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("opened", true);
            responseWriter.writeJsonResponse(toJson(body));
        } finally {
            post.destroy();
        }
    }

    /**
     * For a Challenger League, the Championship it follows: the newest Championship opened before it (a season
     * opens the two together). Null for a Championship or when there is none.
     */
    private Integer pairedChampionship(LongRunningEvent event) {
        if (!"Challenger League".equals(leagueLabel(event.scoringConfig())))
            return null;
        Integer best = null;
        for (LongRunningEvent other : _events.events()) {
            if (other.id() < event.id() && "Players Championship".equals(leagueLabel(other.scoringConfig()))
                    && (best == null || other.id() > best))
                best = other.id();
        }
        return best;
    }

    /**
     * The same name in two lists (one player's tokens on two games, say) must come out as the name, not as
     * fastjson's {"$ref": ...} to the first occurrence, which the pages showed as "[object Object]".
     */
    static String toJson(Object body) {
        return JSON.toJSONString(body, com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect);
    }

    private static int fieldInt(String json, String key) {
        String value = fieldText(json, key);
        if (value == null)
            return 0;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** One value from a flat audit JSON object, without quotes; null when absent. */
    private static String fieldText(String json, String key) {
        if (json == null)
            return null;
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("\"" + java.util.regex.Pattern.quote(key) + "\"\\s*:\\s*(\"([^\"]*)\"|(-?\\d+))").matcher(json);
        if (!m.find())
            return null;
        return m.group(2) != null ? m.group(2) : m.group(3);
    }

    /** "Week 2027-02-01 · Cloud City (Modified) · Ann vs Ben", for the audit and the attention list. */
    private String gameLabel(int eventId, EventPairing pairing, Map<Integer, EventLeg> legs, Map<Integer, String> names) {
        EventLeg leg = legs.get(pairing.legId());
        java.text.SimpleDateFormat day = new java.text.SimpleDateFormat("yyyy-MM-dd");
        day.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        return "Week " + day.format(new java.util.Date(pairing.windowStart()))
                + " · " + (leg == null ? "" : formatName(leg.formatCode()))
                + " · " + seatName(eventId, pairing.playerA(), names) + " vs " + seatName(eventId, pairing.playerB(), names);
    }

    /** A format's display name, e.g. "Cloud City (Modified)"; the code when the library does not know it. */
    private String formatName(String code) {
        if (code == null)
            return "";
        try {
            com.gempukku.swccgo.game.SwccgFormat format = _formats == null ? null : _formats.getFormat(code);
            if (format != null && format.getName() != null && !format.getName().isBlank()) {
                // League formats are all "Premiere to X": the league pages name them by X.
                String name = format.getName().trim();
                return name.startsWith("Premiere - ") ? name.substring("Premiere - ".length()) : name;
            }
        } catch (RuntimeException ignored) {
            // Fall back to the code.
        }
        return code;
    }

    /** One audit row for people: seats are shown by name, and the reason travels with it. */
    private Map<String, Object> auditRow(com.gempukku.swccgo.lrevent.EventAudit audit, int eventId,
                                         Map<Integer, String> names, String game) {
        Map<String, Object> line = new LinkedHashMap<>();
        line.put("at", audit.at());
        line.put("actor", audit.actor());
        line.put("action", audit.action());
        line.put("before", readable(audit.beforeJson(), eventId, names));
        line.put("after", readable(audit.afterJson(), eventId, names));
        line.put("reason", audit.note());
        line.put("pairingId", audit.pairingId());
        if (game != null)
            line.put("game", game);
        return line;
    }

    /** Turns a stored pairing snapshot into words; other audit text is shown as it is. */
    private String readable(String json, int eventId, Map<Integer, String> names) {
        if (json == null || json.isEmpty())
            return "";
        if (!json.startsWith("{"))
            return json;
        List<String> parts = new ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"(\\w+)\":(\"[^\"]*\"|-?\\d+|\\{[^}]*\\})").matcher(json);
        java.text.SimpleDateFormat day = new java.text.SimpleDateFormat("yyyy-MM-dd");
        day.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        while (m.find()) {
            String key = m.group(1);
            String value = m.group(2).replace("\"", "");
            if ("winner".equals(key) || "light".equals(key) || "seat".equals(key) || "playerA".equals(key) || "playerB".equals(key)) {
                try {
                    value = seatName(eventId, Integer.parseInt(value), names);
                } catch (NumberFormatException ignored) {
                    // Leave as written.
                }
            } else if ("deadline".equals(key)) {
                try {
                    // A deadline is the end of Sunday, Eastern: show that Sunday, as the pages do.
                    value = day.format(new java.util.Date(Long.parseLong(value) - 12L * 60 * 60 * 1000));
                } catch (NumberFormatException ignored) {
                    // Leave as written.
                }
            } else if ("game".equals(key) && LongRunningEventService.isTableOpen(value)) {
                value = "table open";
            } else if ("format".equals(key)) {
                value = formatName(value);
            } else if ("start".equals(key)) {
                try {
                    value = day.format(new java.util.Date(Long.parseLong(value)));
                } catch (NumberFormatException ignored) {
                    // Leave as written.
                }
            } else if ("token".equals(key)) {
                value = "1".equals(value) ? "player's token" : "director extension";
            } else if ("settings".equals(key)) {
                value = com.gempukku.swccgo.lrevent.LegSettings.parse(m.group(2)).label();
            } else if ("state".equals(key)) {
                value = value.toLowerCase();
            }
            parts.add(key + " " + value);
        }
        return parts.isEmpty() ? json : String.join(", ", parts);
    }

    private EventParticipant seat(int eventId, int seatId) {
        for (EventParticipant participant : _events.participants(eventId)) {
            if (participant.id() == seatId)
                return participant;
        }
        return null;
    }

    private EventParticipant seatByName(int eventId, String name) {
        for (EventParticipant participant : _events.participants(eventId)) {
            if (name.equals(participant.label()))
                return participant;
            if (participant.playerId() != null) {
                Player account = _playerDao.getPlayer(participant.playerId());
                if (account != null && name.equals(account.getName()))
                    return participant;
            }
        }
        throw new IllegalArgumentException("No seat named " + name);
    }

    private String seatName(int eventId, int seatId, Map<Integer, String> accounts) {
        EventParticipant participant = seat(eventId, seatId);
        if (participant == null)
            return accounts.getOrDefault(seatId, String.valueOf(seatId));
        if (participant.playerId() != null)
            return accounts.getOrDefault(participant.playerId(), participant.label() == null ? String.valueOf(participant.playerId()) : participant.label());
        return participant.label() == null ? "Seat " + seatId : participant.label();
    }

    private EventLeg leg(int eventId, int legId) {
        for (EventLeg leg : _events.legs(eventId)) {
            if (leg.id() == legId)
                return leg;
        }
        return null;
    }

    private Map<Integer, String> names(int eventId) {
        Map<Integer, String> names = new LinkedHashMap<>();
        for (EventParticipant participant : _events.participants(eventId)) {
            if (participant.playerId() == null)
                continue; // a placeholder seat has no account yet
            Player player = _playerDao.getPlayer(participant.playerId().intValue());
            names.put(participant.playerId(), player == null ? String.valueOf(participant.playerId()) : player.getName());
        }
        return names;
    }

    private static String leagueLabel(String scoring) {
        if (scoring != null && scoring.contains("CHAMPIONSHIP"))
            return "Players Championship";
        if (scoring != null && scoring.contains("CHALLENGER"))
            return "Challenger League";
        return "";
    }

    private String text(HttpPostRequestDecoder post, String name) throws Exception {
        String value = getFormParameterSafely(post, name);
        return value == null ? "" : value.trim();
    }

    private static int integer(String value) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** The roster: every seat with who is in it, its record and, for directors, its history (#1431). */
    private List<Map<String, Object>> roster(int eventId, Map<Integer, String> names, boolean director) {
        Map<Integer, int[]> records = new LinkedHashMap<>();
        for (Week20Pairing.Seed seed : _events.standings(eventId))
            records.put(seed.playerId(), new int[]{seed.wins(), seed.losses()});
        List<Map<String, Object>> rows = new ArrayList<>();
        int number = 0;
        for (EventParticipant participant : _events.participants(eventId)) {
            number++;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("seatId", participant.id());
            row.put("number", number);
            row.put("name", seatName(eventId, participant.id(), names));
            row.put("account", participant.playerId() == null ? null : names.get(participant.playerId()));
            row.put("placeholder", participant.playerId() == null);
            row.put("withdrawn", participant.status() == com.gempukku.swccgo.lrevent.ParticipantStatus.WITHDRAWN);
            row.put("held", _events.isHeld(eventId, participant.id()));
            int[] record = records.getOrDefault(participant.id(), new int[2]);
            row.put("wins", record[0]);
            row.put("losses", record[1]);
            int left = 0;
            for (EventPairing pairing : _events.pairings(eventId)) {
                if (pairing.state() == com.gempukku.swccgo.lrevent.PairingState.PUBLISHED
                        && (pairing.playerA() == participant.id() || pairing.playerB() == participant.id()))
                    left++;
            }
            row.put("gamesLeft", left);
            if (director) {
                List<Map<String, Object>> history = new ArrayList<>();
                for (com.gempukku.swccgo.lrevent.EventAudit audit : _events.seatHistory(eventId, participant.id())) {
                    Map<String, Object> line = new LinkedHashMap<>();
                    line.put("at", audit.at());
                    line.put("actor", audit.actor());
                    line.put("action", audit.action());
                    line.put("from", audit.beforeJson());
                    line.put("to", audit.afterJson() != null ? audit.afterJson()
                            : participant.playerId() != null ? names.get(participant.playerId()) : "");
                    line.put("note", audit.note());
                    history.add(line);
                }
                row.put("history", history);
            }
            rows.add(row);
        }
        return rows;
    }

    /** GET /lr-event/{id}/accounts?q=name: the exact GEMP account, if any, and close matches. Directors only. */
    private void accountSearch(int eventId, HttpRequest request, ResponseWriter responseWriter) throws HttpProcessingException {
        Player viewer = viewerOrNull(request);
        if (viewer == null || !_events.isDirector(eventId, viewer.getName()))
            throw new HttpProcessingException(403);
        String q = query(request, "q");
        Map<String, Object> body = new LinkedHashMap<>();
        if (q == null || q.trim().length() < 2) {
            body.put("exact", null);
            body.put("matches", new ArrayList<>());
            responseWriter.writeJsonResponse(toJson(body));
            return;
        }
        q = q.trim();
        Player exact = _playerDao.getPlayer(q);
        body.put("exact", exact == null ? null : accountRow(exact.getName(), exact.getId()));
        List<Map<String, Object>> matches = new ArrayList<>();
        for (String candidate : com.gempukku.swccgo.lrevent.NameMatch.close(q, prefixCandidates(q), 5)) {
            if (exact != null && candidate.equals(exact.getName()))
                continue;
            Player player = _playerDao.getPlayer(candidate);
            if (player != null)
                matches.add(accountRow(player.getName(), player.getId()));
        }
        body.put("matches", matches);
        responseWriter.writeJsonResponse(toJson(body));
    }

    private java.util.Set<String> prefixCandidates(String q) {
        java.util.Set<String> found = new java.util.LinkedHashSet<>();
        java.util.Set<String> prefixes = new java.util.LinkedHashSet<>();
        for (String word : q.split("[\\s_.-]+")) {
            if (word.length() >= 2)
                prefixes.add(word.substring(0, Math.min(3, word.length())));
        }
        String squashed = q.replaceAll("[^A-Za-z0-9]", "");
        if (squashed.length() >= 2)
            prefixes.add(squashed.substring(0, Math.min(3, squashed.length())));
        for (String prefix : prefixes)
            found.addAll(_playerDao.findPlayerNamesByPrefix(prefix, 300));
        return found;
    }

    /** One account in a search result, and the league it already plays in, if any. */
    private Map<String, Object> accountRow(String name, int accountId) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("name", name);
        String league = null;
        for (LongRunningEvent event : _events.events()) {
            Integer seat = _events.seatOf(event.id(), accountId);
            if (seat != null && _events.seatById(event.id(), seat).status() == com.gempukku.swccgo.lrevent.ParticipantStatus.ACTIVE)
                league = event.name();
        }
        row.put("league", league);
        return row;
    }

    private static Integer accountSearchEvent(String uri) {
        if (uri == null || !uri.startsWith("/") || !uri.endsWith("/accounts"))
            return null;
        try {
            return Integer.valueOf(uri.substring(1, uri.length() - "/accounts".length()));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Integer eventId(String uri) {
        if (uri == null || !uri.startsWith("/") || uri.indexOf('/', 1) >= 0)
            return null;
        try {
            return Integer.valueOf(uri.substring(1));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static Integer pairingId(String uri) {
        String prefix = "/pairing/";
        String suffix = "/table";
        if (uri == null || !uri.startsWith(prefix) || !uri.endsWith(suffix))
            return null;
        String middle = uri.substring(prefix.length(), uri.length() - suffix.length());
        try {
            return Integer.valueOf(middle);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Player viewerOrNull(HttpRequest request) {
        try {
            return getResourceOwnerSafely(request, null);
        } catch (HttpProcessingException ex) {
            return null;
        }
    }
}
