package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.podrace.PodraceTableView;
import com.gempukku.swccgo.stakes.CreditPurse;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Podraces. A race is a GEMP game against one racer of the computer; others may watch and chat unless it is private.
 * This handler lists the racers, starts a race and shows it to the race page.
 *
 * <ul>
 *   <li>GET /podrace/setup: the racers and the player's credits</li>
 *   <li>POST /podrace/race: racer, opponent (a racer or "random"), longRace, stakes ("credits" or "fun"), isPrivate; answers {gameId} or {error}</li>
 *   <li>GET /podrace/view/{gameId}: the race as this viewer sees it</li>
 * </ul>
 */
public class PodraceRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final HallServer _hallServer;
    private final SwccgoServer _swccgoServer;
    private final CollectionsManager _collections;

    public PodraceRequestHandler(Map<Type, Object> context) {
        super(context);
        _hallServer = extractObject(context, HallServer.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _collections = extractObject(context, CollectionsManager.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (("/setup".equals(uri) || "".equals(uri)) && request.method() == HttpMethod.GET)
            setup(request, responseWriter);
        else if ("/race".equals(uri) && request.method() == HttpMethod.POST)
            startRace(request, responseWriter, remoteIp);
        else if (uri.startsWith("/view/") && request.method() == HttpMethod.GET)
            view(request, uri.substring("/view/".length()), responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void setup(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player player = playerOrGuest(request, null);
        List<Map<String, Object>> racers = new ArrayList<>();
        for (PodraceRacers.Racer racer : PodraceRacers.get().all()) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("id", racer.getId());
            r.put("name", racer.getName());
            r.put("side", racer.getSide());
            r.put("podracer", racer.getPodracer());
            r.put("bonusText", racer.getBonusText());
            r.put("blurb", racer.getBlurb());
            r.putAll(racer.pictures());
            racers.add(r);
        }
        responseWriter.writeJsonResponse(JSON.toJSONString(Map.of("racers", racers, "credits", (GuestSeatPlayer.isGuest(player) ? 0 : new CreditPurse(_collections, player, "Podrace").balance()))));
    }

    private void view(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
        if (mediator == null || mediator.getPodraceTable() == null)
            throw new HttpProcessingException(404);
        Player player = playerOrGuestAt(request, mediator);
        if (!mediator.canWatch(player))
            throw new HttpProcessingException(403);
        responseWriter.writeJsonResponse(JSON.toJSONString(PodraceTableView.build(mediator, player.getName()),
                SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue));
    }

    private void startRace(HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            String racer = getFormParameterSafely(post, "racer");
            String opponent = getFormParameterSafely(post, "opponent");
            boolean longRace = Boolean.parseBoolean(getFormParameterSafely(post, "longRace"));
            boolean forFun = !"credits".equalsIgnoreCase(getFormParameterSafely(post, "stakes"));
            boolean isPrivate = Boolean.parseBoolean(getFormParameterSafely(post, "isPrivate"));
            Map<String, Object> body = new LinkedHashMap<>();
            try {
                checkGuestStart(player, remoteIp);
                boolean guest = GuestSeatPlayer.isGuest(player);
                body.put("gameId", minigameStarted(request, player, remoteIp, "podrace", _hallServer.createPodrace(player, racer, opponent, longRace, forFun || guest, isPrivate || guest)));
            } catch (HallException e) {
                body.put("error", e.getMessage());
            }
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
        } finally {
            post.destroy();
        }
    }
}
