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
import com.gempukku.swccgo.lightsaber.Duelists;
import com.gempukku.swccgo.lightsaber.LightsaberTableView;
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
 * Lightsaber Combat Dueling. A match is a GEMP game against one duelist of the computer; others may watch and chat unless
 * it is private. This handler lists the duelists, starts a match and shows it to its page.
 *
 * <ul>
 *   <li>GET /lightsaber/setup: the duelists with their decks, and the player's credits</li>
 *   <li>POST /lightsaber/duel: duelist, opponent (a duelist of the other side or "random"), quick, stakes ("credits" or "fun"), isPrivate; answers {gameId} or {error}</li>
 *   <li>GET /lightsaber/view/{gameId}: the match as this viewer sees it</li>
 * </ul>
 */
public class LightsaberRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final HallServer _hallServer;
    private final SwccgoServer _swccgoServer;
    private final CollectionsManager _collections;
    private final SwccgCardBlueprintLibrary _library;

    public LightsaberRequestHandler(Map<Type, Object> context) {
        super(context);
        _hallServer = extractObject(context, HallServer.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _collections = extractObject(context, CollectionsManager.class);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (("/setup".equals(uri) || "".equals(uri)) && request.method() == HttpMethod.GET)
            setup(request, responseWriter);
        else if ("/duel".equals(uri) && request.method() == HttpMethod.POST)
            startDuel(request, responseWriter, remoteIp);
        else if (uri.startsWith("/view/") && request.method() == HttpMethod.GET)
            view(request, uri.substring("/view/".length()), responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void setup(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player player = playerOrGuest(request, null);
        List<Map<String, Object>> duelists = new ArrayList<>();
        for (Duelists.Entry duelist : Duelists.get().all()) {
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("id", duelist.getId());
            d.put("name", duelist.getName());
            d.put("side", duelist.getSide());
            d.put("character", duelist.getCharacter());
            d.put("lightsaber", duelist.getLightsaber());
            d.put("power", duelist.getPower());
            d.put("ability", duelist.getAbility());
            d.put("defense", duelist.getDefense());
            d.put("perk", duelist.getPerkText());
            d.put("blurb", duelist.getBlurb());
            d.put("portrait", duelist.getPortrait());
            d.put("sprite", duelist.getSprite());
            d.put("deck", duelist.shownDeck(_library));
            duelists.add(d);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("credits", (GuestSeatPlayer.isGuest(player) ? 0 : new CreditPurse(_collections, player, "Lightsaber combat").balance()));
        body.put("duelists", duelists);
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.DisableCircularReferenceDetect));
    }

    private void view(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
        if (mediator == null || mediator.getLightsaberTable() == null)
            throw new HttpProcessingException(404);
        Player player = playerOrGuestAt(request, mediator);
        if (!mediator.canWatch(player))
            throw new HttpProcessingException(403);
        responseWriter.writeJsonResponse(JSON.toJSONString(LightsaberTableView.build(mediator, player.getName()),
                SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue));
    }

    private void startDuel(HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            String duelist = getFormParameterSafely(post, "duelist");
            String opponent = getFormParameterSafely(post, "opponent");
            boolean quick = Boolean.parseBoolean(getFormParameterSafely(post, "quick"));
            boolean forFun = !"credits".equalsIgnoreCase(getFormParameterSafely(post, "stakes"));
            boolean isPrivate = Boolean.parseBoolean(getFormParameterSafely(post, "isPrivate"));
            Map<String, Object> body = new LinkedHashMap<>();
            try {
                checkGuestStart(player, remoteIp);
                boolean guest = GuestSeatPlayer.isGuest(player);
                body.put("gameId", minigameStarted(request, player, remoteIp, "lightsaber", _hallServer.createLightsaberCombat(player, duelist, opponent, quick, forFun || guest, isPrivate || guest)));
            } catch (HallException e) {
                body.put("error", e.getMessage());
            }
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
        } finally {
            post.destroy();
        }
    }
}
