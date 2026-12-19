package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.db.vo.StoredLeagueGame;
import com.gempukku.swccgo.game.GameHistoryService;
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

/**
 * GET /lr-event and GET /lr-event/{id} are the schedule and the win table.
 * POST /lr-event/pairing/{id}/table opens that game for the logged-in player.
 */
public class LongRunningEventRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final LongRunningEventService _events;
    private final HallServer _hall;
    private final GameHistoryService _history;

    public LongRunningEventRequestHandler(Map<Type, Object> context) {
        super(context);
        _events = extractObject(context, LongRunningEventService.class);
        _hall = extractObject(context, HallServer.class);
        _history = extractObject(context, GameHistoryService.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (("".equals(uri) || "/".equals(uri)) && request.method() == HttpMethod.GET)
            list(responseWriter);
        else if ("/direct".equals(uri) && request.method() == HttpMethod.POST)
            direct(request, responseWriter);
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
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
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
        List<Map<String, Object>> formats = new ArrayList<>();
        for (EventLeg format : _events.legs(eventId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", format.id());
            row.put("code", format.formatCode());
            int scheduled = 0;
            for (EventPairing pairing : _events.pairings(eventId)) {
                if (pairing.legId() == format.id() && pairing.state() != com.gempukku.swccgo.lrevent.PairingState.VOID)
                    scheduled++;
            }
            row.put("scheduled", scheduled);
            formats.add(row);
        }
        body.put("formats", formats);
        List<Map<String, Object>> standings = new ArrayList<>();
        for (Week20Pairing.Seed seed : _events.standings(eventId)) {
            Map<String, Object> row = new LinkedHashMap<>();
            EventParticipant standing = seat(eventId, seed.playerId());
            row.put("player", seatName(eventId, seed.playerId(), names));
            row.put("wins", seed.wins());
            row.put("losses", seed.losses());
            row.put("extensions", _events.extensionsLeft(eventId, seed.playerId()));
            row.put("withdrawn", standing != null && standing.status() == com.gempukku.swccgo.lrevent.ParticipantStatus.WITHDRAWN);
            row.put("seatOpen", _events.isHeld(eventId, seed.playerId()));
            standings.add(row);
        }
        body.put("standings", standings);
        Map<Integer, EventLeg> legs = new LinkedHashMap<>();
        for (EventLeg leg : _events.legs(eventId))
            legs.put(leg.id(), leg);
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
            row.put("tableOpen", LongRunningEventService.TABLE_OPEN.equals(pairing.gameId()));
            boolean seatOpen = pairing.state() == com.gempukku.swccgo.lrevent.PairingState.PUBLISHED
                    && (_events.isHeld(eventId, pairing.playerA()) || _events.isHeld(eventId, pairing.playerB()));
            row.put("seatOpen", seatOpen);
            List<String> tokenUses = new ArrayList<>();
            for (com.gempukku.swccgo.lrevent.ExtensionToken token : _events.tokensOn(pairing.id()))
                tokenUses.add(seatName(eventId, token.seatId(), names));
            row.put("tokens", tokenUses);
            row.put("tokenWeek", leg != null && pairing.windowStart() + PlayWindow.WEEK_MS <= leg.windowEnd()
                    && pairing.windowEnd() + PlayWindow.WEEK_MS <= leg.windowEnd());
            StoredLeagueGame finished = stored(pairing.gameId());
            row.put("aReplay", replayFor(sideA, finished));
            row.put("bReplay", replayFor(sideB, finished));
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
        body.put("roster", roster(eventId, names, viewer != null && _events.isDirector(eventId, viewer.getName())));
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
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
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
            boolean ownFormat = "join".equals(action) || "leave".equals(action) || "token".equals(action);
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
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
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
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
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

    private void run(String action, int eventId, Player actor, HttpPostRequestDecoder post) throws Exception {
        int pairingId = integer(getFormParameterSafely(post, "pairingId"));
        if ("week20".equals(action))
            _events.publishWeek20(eventId);
        else if ("void".equals(action))
            _events.voidPairing(integer(getFormParameterSafely(post, "pairingId")), actor.getName(), text(post, "reason"));
        else if ("swap".equals(action))
            _events.swapSides(pairingId, actor.getName());
        else if ("release".equals(action))
            _events.releaseTable(pairingId, actor.getName());
        else if ("extend".equals(action))
            _events.grantExtension(pairingId, seatId(eventId, text(post, "player")), actor.getName());
        else if ("result".equals(action) || "forfeit".equals(action)) {
            com.gempukku.swccgo.lrevent.PairingState state = "forfeit".equals(action)
                    ? com.gempukku.swccgo.lrevent.PairingState.FORFEIT
                    : com.gempukku.swccgo.lrevent.PairingState.PLAYED;
            _events.recordResult(pairingId, seatId(eventId, text(post, "winner")), state,
                    com.gempukku.swccgo.lrevent.RecordedBy.TD, actor.getName());
        } else if ("withdraw".equals(action)) {
            String mode = text(post, "mode");
            if (mode == null || mode.isBlank())
                throw new IllegalArgumentException("Choose what happens to the remaining games");
            _events.withdraw(eventId, seatId(eventId, text(post, "player")), actor.getName(), text(post, "reason"),
                    "wins".equals(mode) ? LongRunningEventService.DropMode.OPPONENTS_WIN
                            : LongRunningEventService.DropMode.HOLD_FOR_REPLACEMENT);
        } else if ("token".equals(action)) {
            _events.useExtension(pairingId, actor.getId(), System.currentTimeMillis());
        } else if ("reinstate".equals(action)) {
            _events.reinstate(eventId, integer(getFormParameterSafely(post, "seatId")), actor.getName());
        } else if ("claim-seat".equals(action)) {
            int seatId = integer(getFormParameterSafely(post, "seatId"));
            String accountName = text(post, "account");
            String placeholder = text(post, "placeholder");
            String fromName = seatName(eventId, seatId, names(eventId));
            if (accountName != null && !accountName.isBlank()) {
                Player account = _playerDao.getPlayer(accountName.trim());
                if (account == null)
                    throw new IllegalArgumentException("No GEMP account is called " + accountName.trim());
                _events.claimSeat(eventId, seatId, account.getId(), null, actor.getName(), fromName, account.getName(), text(post, "note"));
            } else {
                _events.claimSeat(eventId, seatId, null, placeholder, actor.getName(), fromName,
                        placeholder == null ? "" : placeholder.trim(), text(post, "note"));
            }
        }
        else if ("seat".equals(action))
            _events.takeChampionshipSeat(eventId, integer(getFormParameterSafely(post, "challengerId")),
                    seatId(eventId, text(post, "outgoing")), playerId(text(post, "incoming")), actor.getName());
        else if ("assign".equals(action)) {
            int playerA = seatId(eventId, text(post, "playerA"));
            int playerB = seatId(eventId, text(post, "playerB"));
            int light = seatId(eventId, text(post, "light"));
            _events.assignPairing(eventId, integer(getFormParameterSafely(post, "legId")), playerA, playerB, light, actor.getName());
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
                _events.changeSeat(eventId, seatId, account.getId(), null, actor.getName(), fromName, account.getName(), text(post, "note"));
            } else {
                _events.changeSeat(eventId, seatId, null, placeholder, actor.getName(), fromName,
                        placeholder == null ? "" : placeholder.trim(), text(post, "note"));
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
        responseWriter.writeJsonResponse(JSON.toJSONString(error));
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
        body.put("week", pairing.windowStart());
        body.put("result", pairing.winnerId() == null ? "" : seatName(pairing.eventId(), pairing.winnerId(), names));
        StoredLeagueGame game = stored(pairing.gameId());
        List<Map<String, Object>> seats = new ArrayList<>();
        seats.add(seatRecord(pairing.eventId(), pairing.playerA(), pairing.lightPlayerId(), game, names));
        seats.add(seatRecord(pairing.eventId(), pairing.playerB(), pairing.lightPlayerId(), game, names));
        body.put("seats", seats);
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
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
                replay = participant.playerId() + "$" + recording;
        }
        row.put("deckName", deckName);
        row.put("deck", deck);
        row.put("replay", replay);
        return row;
    }

    private static String replayFor(EventParticipant participant, StoredLeagueGame game) {
        if (game == null || participant == null || participant.playerId() == null)
            return "";
        boolean winner = game.winnerId() != null && game.winnerId().equals(participant.playerId());
        String recording = winner ? game.winnerRecording() : game.loserRecording();
        if (recording == null || recording.isBlank())
            return "";
        return participant.playerId() + "$" + recording;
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
                _hall.openLeaguePairing(player, leg.formatCode(), deckName, opponent.getName(), event.name(), pairing.id());
            } catch (HallException ex) {
                _events.releaseTable(pairing.id(), player.getName());
                refused(responseWriter, ex.getMessage());
                return;
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("opened", true);
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
        } finally {
            post.destroy();
        }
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
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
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
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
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
