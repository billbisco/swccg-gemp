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
import com.gempukku.swccgo.senatebattle.PrintedRules;
import com.gempukku.swccgo.senatebattle.SenateBattleLeaders;
import com.gempukku.swccgo.senatebattle.SenateBattleView;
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
 * Senate Politics, played as battles of politics. A game is a GEMP game against one leader of the computer; others may watch and chat unless it is
 * private. This handler lists the leaders, starts a game and shows it to its page.
 *
 * <ul>
 *   <li>GET /senatebattle/setup: the leaders and the player's credits</li>
 *   <li>POST /senatebattle/start: leader, opponent (a leader of the other side or "random"), quick (2 motions, not 4), stakes ("credits" or "fun"), isPrivate, tutorial (a first game: 2 motions for fun, with a prepared hand); answers {gameId} or {error}</li>
 *   <li>GET /senatebattle/view/{gameId}: the game as this viewer sees it</li>
 * </ul>
 */
public class SenateBattleRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final HallServer _hallServer;
    private final SwccgoServer _swccgoServer;
    private final CollectionsManager _collections;
    private final SwccgCardBlueprintLibrary _library;

    public SenateBattleRequestHandler(Map<Type, Object> context) {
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
        else if ("/start".equals(uri) && request.method() == HttpMethod.POST)
            start(request, responseWriter, remoteIp);
        else if (uri.startsWith("/view/") && request.method() == HttpMethod.GET)
            view(request, uri.substring("/view/".length()), responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void setup(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player player = playerOrGuest(request, null);
        List<Map<String, Object>> leaders = new ArrayList<>();
        for (SenateBattleLeaders.Entry leader : SenateBattleLeaders.get().all()) {
            Map<String, Object> l = new LinkedHashMap<>();
            l.put("id", leader.getId());
            l.put("name", leader.getName());
            l.put("side", leader.getSide().name());
            l.put("world", leader.getWorld());
            l.put("card", leader.getPolitician().getBlueprintId());
            l.put("politics", leader.getPolitician().getPolitics());
            l.put("about", SenateBattleLeaders.about(leader.getPolitician()));
            l.put("blurb", leader.getBlurb());
            l.put("portrait", leader.getPortrait());
            l.put("deck", leader.shownDeck(_library, false));
            if (PrintedRules.enabled()) {
                l.put("printedDeck", leader.shownDeck(_library, true));
                l.put("printedAbout", SenateBattleLeaders.about(leader.getPolitician(), true));
            }
            leaders.add(l);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("credits", (GuestSeatPlayer.isGuest(player) ? 0 : new CreditPurse(_collections, player, "Senate Politics").balance()));
        body.put("leaders", leaders);
        body.put("printed", PrintedRules.enabled());
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.DisableCircularReferenceDetect));
    }

    private void view(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
        if (mediator == null || mediator.getSenateBattleTable() == null)
            throw new HttpProcessingException(404);
        Player player = playerOrGuestAt(request, mediator);
        if (!mediator.canWatch(player))
            throw new HttpProcessingException(403);
        responseWriter.writeJsonResponse(JSON.toJSONString(SenateBattleView.build(mediator, player.getName()),
                SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue));
    }

    private void start(HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            String leader = getFormParameterSafely(post, "leader");
            String opponent = getFormParameterSafely(post, "opponent");
            boolean quick = Boolean.parseBoolean(getFormParameterSafely(post, "quick"));
            boolean forFun = !"credits".equalsIgnoreCase(getFormParameterSafely(post, "stakes"));
            boolean isPrivate = Boolean.parseBoolean(getFormParameterSafely(post, "isPrivate"));
            boolean printed = Boolean.parseBoolean(getFormParameterSafely(post, "printed"));
            boolean tutorial = Boolean.parseBoolean(getFormParameterSafely(post, "tutorial"));
            Map<String, Object> body = new LinkedHashMap<>();
            try {
                checkGuestStart(player, remoteIp);
                boolean guest = GuestSeatPlayer.isGuest(player);
                body.put("gameId", minigameStarted(request, player, remoteIp, "senate", _hallServer.createSenateBattle(player, leader, opponent, quick, forFun || guest, isPrivate || guest, tutorial, printed)));
            } catch (HallException e) {
                body.put("error", e.getMessage());
            }
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
        } finally {
            post.destroy();
        }
    }
}
