package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.womphunt.WompHuntMatch;
import com.gempukku.swccgo.womphunt.WompHuntOffice;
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
 * Womp Hunt tables. A hunt is its own match, not a card-game table: players share one screen and shoot.
 */
public class WompHuntRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final WompHuntOffice office = WompHuntOffice.get();

    public WompHuntRequestHandler(Map<Type, Object> context) {
        super(context);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if ("/open".equals(uri) && request.method() == HttpMethod.GET)
            list(request, responseWriter);
        else if ("/open".equals(uri) && request.method() == HttpMethod.POST)
            open(request, responseWriter, remoteIp);
        else if ("/join".equals(uri) && request.method() == HttpMethod.POST)
            join(request, responseWriter);
        else if ("/start".equals(uri) && request.method() == HttpMethod.POST)
            start(request, responseWriter);
        else if ("/state".equals(uri) && request.method() == HttpMethod.POST)
            state(request, responseWriter);
        else if ("/state".equals(uri) && request.method() == HttpMethod.GET)
            stateGet(request, responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void list(HttpRequest request, ResponseWriter responseWriter) throws HttpProcessingException {
        playerOrGuest(request, null);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (WompHuntMatch match : office.lobby()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("matchId", match.id());
            row.put("host", match.host());
            row.put("seats", match.seats());
            row.put("filled", match.filled());
            row.put("started", match.started());
            rows.add(row);
        }
        responseWriter.writeJsonResponse(JSON.toJSONString(Map.of("matches", rows)));
    }

    private void open(HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            int seats = parseInt(getFormParameterSafely(post, "seats"), 1);
            try {
                checkGuestStart(player, remoteIp);
            } catch (com.gempukku.swccgo.hall.HallException e) {
                responseWriter.writeJsonResponse(JSON.toJSONString(Map.of("error", e.getMessage())));
                return;
            }
            // A visitor hunts alone: hunting together is for accounts
            WompHuntMatch match = office.open(player.getName(), GuestSeatPlayer.isGuest(player) ? 1 : seats);
            minigameStarted(request, player, remoteIp, "womphunt", match.id());
            responseWriter.writeJsonResponse(JSON.toJSONString(Map.of("matchId", match.id(), "seats", match.seats())));
        } finally {
            post.destroy();
        }
    }

    private void join(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            WompHuntMatch match = need(getFormParameterSafely(post, "matchId"));
            if (GuestSeatPlayer.isGuest(player) && match.hunter(player.getName()) == null)
                throw new HttpProcessingException(403);
            int seat = match.join(player.getName());
            if (seat < 0)
                throw new HttpProcessingException(409);
            responseWriter.writeJsonResponse(JSON.toJSONString(Map.of("matchId", match.id(), "seat", seat)));
        } finally {
            post.destroy();
        }
    }

    private void start(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            WompHuntMatch match = need(getFormParameterSafely(post, "matchId"));
            if (!match.host().equals(player.getName()))
                throw new HttpProcessingException(403);
            match.start(System.currentTimeMillis());
            responseWriter.writeJsonResponse(JSON.toJSONString(match.snapshot(player.getName(), System.currentTimeMillis())));
        } finally {
            post.destroy();
        }
    }

    private void state(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            WompHuntMatch match = need(getFormParameterSafely(post, "matchId"));
            if (match.hunter(player.getName()) == null)
                throw new HttpProcessingException(403);
            double x = parseDouble(getFormParameterSafely(post, "x"), WompHuntMatch.WIDTH / 2.0);
            double y = parseDouble(getFormParameterSafely(post, "y"), WompHuntMatch.HEIGHT / 2.0);
            boolean shot = "true".equalsIgnoreCase(getFormParameterSafely(post, "shot"));
            long now = System.currentTimeMillis();
            match.aim(player.getName(), x, y, shot, now);
            responseWriter.writeJsonResponse(JSON.toJSONString(match.snapshot(player.getName(), now)));
        } finally {
            post.destroy();
        }
    }

    private void stateGet(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player player = playerOrGuest(request, null);
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        WompHuntMatch match = need(getQueryParameterSafely(query, "matchId"));
        if (match.hunter(player.getName()) == null)
            throw new HttpProcessingException(403);
        long now = System.currentTimeMillis();
        responseWriter.writeJsonResponse(JSON.toJSONString(match.snapshot(player.getName(), now)));
    }

    private WompHuntMatch need(String id) throws HttpProcessingException {
        WompHuntMatch match = office.find(id);
        if (match == null)
            throw new HttpProcessingException(404);
        return match;
    }

    private static int parseInt(String text, int fallback) {
        if (text == null || text.isBlank())
            return fallback;
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double parseDouble(String text, double fallback) {
        if (text == null || text.isBlank())
            return fallback;
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
