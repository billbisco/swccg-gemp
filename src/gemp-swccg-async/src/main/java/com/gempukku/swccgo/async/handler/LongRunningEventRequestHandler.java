package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.lrevent.EventLeg;
import com.gempukku.swccgo.lrevent.EventPairing;
import com.gempukku.swccgo.lrevent.EventParticipant;
import com.gempukku.swccgo.lrevent.LongRunningEvent;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import com.gempukku.swccgo.lrevent.Week20Pairing;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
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

    public LongRunningEventRequestHandler(Map<Type, Object> context) {
        super(context);
        _events = extractObject(context, LongRunningEventService.class);
        _hall = extractObject(context, HallServer.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (("".equals(uri) || "/".equals(uri)) && request.method() == HttpMethod.GET)
            list(responseWriter);
        else if ("/direct".equals(uri) && request.method() == HttpMethod.POST)
            direct(request, responseWriter);
        else if (uri.startsWith("/pairing/") && uri.endsWith("/table") && request.method() == HttpMethod.POST)
            openTable(uri, request, responseWriter);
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
            row.put("player", names.getOrDefault(seed.playerId(), String.valueOf(seed.playerId())));
            row.put("wins", seed.wins());
            row.put("losses", seed.losses());
            row.put("extensions", _events.extensionsLeft(eventId, seed.playerId()));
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
            row.put("playerA", names.getOrDefault(pairing.playerA(), String.valueOf(pairing.playerA())));
            row.put("playerB", names.getOrDefault(pairing.playerB(), String.valueOf(pairing.playerB())));
            row.put("light", pairing.lightPlayerId() == null ? "" : names.getOrDefault(pairing.lightPlayerId(), ""));
            row.put("windowStart", pairing.windowStart());
            row.put("windowEnd", pairing.windowEnd());
            row.put("state", pairing.state().name());
            row.put("winner", pairing.winnerId() == null ? "" : names.getOrDefault(pairing.winnerId(), ""));
            row.put("week20", "week-20".equals(pairing.reason()));
            row.put("tableOpen", LongRunningEventService.TABLE_OPEN.equals(pairing.gameId()));
            games.add(row);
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
                openSeason(actor, post, responseWriter);
                return;
            }
            int eventId = integer(getFormParameterSafely(post, "eventId"));
            LongRunningEvent event = _events.event(eventId);
            if (event == null)
                throw new HttpProcessingException(404);
            boolean ownFormat = "join".equals(action) || "leave".equals(action);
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
            List<Integer> championship = playerIds(text(post, "championship"));
            List<Integer> challenger = playerIds(text(post, "challenger"));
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

    private List<Integer> playerIds(String raw) {
        List<Integer> ids = new ArrayList<>();
        if (raw == null || raw.isBlank())
            return ids;
        for (String part : raw.split("[\\n,]")) {
            String name = part.trim();
            if (!name.isEmpty())
                ids.add(playerId(name));
        }
        return ids;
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
            _events.grantExtension(pairingId, playerId(text(post, "player")), actor.getName());
        else if ("result".equals(action) || "forfeit".equals(action)) {
            com.gempukku.swccgo.lrevent.PairingState state = "forfeit".equals(action)
                    ? com.gempukku.swccgo.lrevent.PairingState.FORFEIT
                    : com.gempukku.swccgo.lrevent.PairingState.PLAYED;
            _events.recordResult(pairingId, playerId(text(post, "winner")), state,
                    com.gempukku.swccgo.lrevent.RecordedBy.TD, actor.getName());
        } else if ("withdraw".equals(action))
            _events.withdraw(eventId, playerId(text(post, "player")), actor.getName(), text(post, "reason"));
        else if ("seat".equals(action))
            _events.takeChampionshipSeat(eventId, integer(getFormParameterSafely(post, "challengerId")),
                    playerId(text(post, "outgoing")), playerId(text(post, "incoming")), actor.getName());
        else if ("assign".equals(action)) {
            int playerA = playerId(text(post, "playerA"));
            int playerB = playerId(text(post, "playerB"));
            int light = playerId(text(post, "light"));
            _events.assignPairing(eventId, integer(getFormParameterSafely(post, "legId")), playerA, playerB, light, actor.getName());
        } else if ("publish-format".equals(action))
            _events.publishChallengerFormat(eventId, integer(getFormParameterSafely(post, "legId")));
        else if ("add-player".equals(action))
            _events.addChallengerPlayer(eventId, playerId(text(post, "player")));
        else if ("join".equals(action))
            _events.enterFormat(eventId, integer(getFormParameterSafely(post, "legId")), actor.getId());
        else if ("leave".equals(action))
            _events.leaveFormat(eventId, integer(getFormParameterSafely(post, "legId")), actor.getId());
        else
            throw new IllegalArgumentException("Unknown action");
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
            if (player.getId() != pairing.playerA() && player.getId() != pairing.playerB())
                throw new HttpProcessingException(403);
            int opponentId = player.getId() == pairing.playerA() ? pairing.playerB() : pairing.playerA();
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
            Player player = _playerDao.getPlayer(participant.playerId());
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
