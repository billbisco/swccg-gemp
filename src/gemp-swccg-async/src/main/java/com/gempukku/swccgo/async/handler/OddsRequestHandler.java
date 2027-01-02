package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.odds.OddsDecks;
import com.gempukku.swccgo.odds.OddsView;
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
 * Never Tell Me The Odds. A game is a GEMP game against the computer; others may watch and chat unless it is private.
 * This handler lists the two sides, starts a game and shows it to its page.
 *
 * <ul>
 *   <li>GET /odds/setup: the two sides with their decks, and the player's credits</li>
 *   <li>POST /odds/start: side ("light" or "dark"), stakes ("credits" or "fun"), isPrivate, tutorial (a first game, for fun, with cards to learn from); answers {gameId} or {error}</li>
 *   <li>GET /odds/view/{gameId}: the game as this viewer sees it</li>
 * </ul>
 */
public class OddsRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final HallServer _hallServer;
    private final SwccgoServer _swccgoServer;
    private final CollectionsManager _collections;
    private final com.gempukku.swccgo.credits.CreditRewards _credits;
    private final SwccgCardBlueprintLibrary _library;

    public OddsRequestHandler(Map<Type, Object> context) {
        super(context);
        _hallServer = extractObject(context, HallServer.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _collections = extractObject(context, CollectionsManager.class);
        _credits = extractObject(context, com.gempukku.swccgo.credits.CreditRewards.class);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (("/setup".equals(uri) || "".equals(uri)) && request.method() == HttpMethod.GET)
            setup(request, responseWriter);
        else if ("/start".equals(uri) && request.method() == HttpMethod.POST)
            start(request, responseWriter, remoteIp);
        else if (uri.startsWith("/view/") && request.method() == HttpMethod.GET)
            view(request, uri.substring("/view/".length()), responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void setup(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        // anybody may read the choices (the minigames page asks before a visitor has a seat); credits are the player's own
        Player player;
        try {
            player = playerOrGuest(request, null);
        } catch (HttpProcessingException nobody) {
            player = null;
        }
        List<Map<String, Object>> sides = new ArrayList<>();
        for (OddsDecks.Entry side : OddsDecks.get().all()) {
            Map<String, Object> s = new LinkedHashMap<>();
            s.put("id", side.getId());
            s.put("side", side.getSide().name());
            s.put("name", side.getName());
            s.put("deck", side.shownDeck(_library));
            sides.add(s);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("credits", (player == null || GuestSeatPlayer.isGuest(player) ? 0 : new CreditPurse(_collections, player, "Never Tell Me The Odds").balance()));
        body.put("tutorialPays", _credits == null || player == null ? 0 : _credits.tutorialStillPays(player.getName(), "odds"));
        body.put("pays", OddsDecks.get().pays());
        body.put("sides", sides);
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.DisableCircularReferenceDetect));
    }

    private void view(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
        if (mediator == null || mediator.getOddsTable() == null)
            throw new HttpProcessingException(404);
        Player player = playerOrGuestAt(request, mediator);
        if (!mediator.canWatch(player))
            throw new HttpProcessingException(403);
        responseWriter.writeJsonResponse(JSON.toJSONString(OddsView.build(mediator, player.getName()),
                SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue));
    }

    private void start(HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            String side = getFormParameterSafely(post, "side");
            boolean forFun = !"credits".equalsIgnoreCase(getFormParameterSafely(post, "stakes"));
            boolean isPrivate = Boolean.parseBoolean(getFormParameterSafely(post, "isPrivate"));
            boolean tutorial = Boolean.parseBoolean(getFormParameterSafely(post, "tutorial"));
            Map<String, Object> body = new LinkedHashMap<>();
            try {
                checkGuestStart(player, remoteIp);
                boolean guest = GuestSeatPlayer.isGuest(player);
                body.put("gameId", minigameStarted(request, player, remoteIp, "odds", _hallServer.createOddsGame(player, side, forFun || guest, isPrivate || guest, tutorial)));
            } catch (HallException e) {
                body.put("error", e.getMessage());
            }
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
        } finally {
            post.destroy();
        }
    }
}
