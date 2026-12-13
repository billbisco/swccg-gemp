package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.sabacc.SabaccBank;
import com.gempukku.swccgo.sabacc.SabaccDealers;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.*;

/**
 * Sabacc tables (swccg-guild/work#89). A table is a GEMP game: the AI dealer deals hands of sabacc on the game engine
 * (the cards are shown being drawn and revealed), the punter bets each hand, and others may watch and chat unless the
 * table is private. This handler only lists what a table can be set up with and opens one.
 *
 * <ul>
 *   <li>GET /sabacc/setup: the dealers, the player's decks and their silver</li>
 *   <li>POST /sabacc/table: dealer, deckName or libraryDeck, stakes ("credits" or "fun"), fairDecks, isPrivate;
 *   answers {gameId}</li>
 * </ul>
 */
public class SabaccRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final CollectionsManager _collections;
    private final HallServer _hallServer;

    public SabaccRequestHandler(Map<Type, Object> context) {
        super(context);
        _collections = extractObject(context, CollectionsManager.class);
        _hallServer = extractObject(context, HallServer.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (("/setup".equals(uri) || "".equals(uri)) && request.method() == HttpMethod.GET)
            setup(getResourceOwnerSafely(request, null), responseWriter);
        else if ("/table".equals(uri) && request.method() == HttpMethod.POST)
            openTable(request, responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void setup(Player player, ResponseWriter responseWriter) {
        int silver = new SabaccBank(_collections, player, false).balance(player.getName());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("silver", silver);
        body.put("gold", silver / 100);
        body.put("change", silver % 100);
        body.put("forFunPoints", SabaccBank.FOR_FUN_POINTS);
        List<Map<String, Object>> dealers = new ArrayList<>();
        for (SabaccDealers.Dealer dealer : SabaccDealers.get().all()) {
            Map<String, Object> d = new LinkedHashMap<>();
            d.put("id", dealer.getId());
            d.put("name", dealer.getName());
            d.put("side", dealer.getSide());
            d.put("variant", dealer.getVariant().getName());
            d.put("art", dealer.getArt());
            dealers.add(d);
        }
        body.put("dealers", dealers);
        List<String> decks = new ArrayList<>();
        for (SwccgDeck deck : _deckDao.getAllDecksForPlayer(player))
            decks.add(deck.getDeckName());
        Collections.sort(decks, String.CASE_INSENSITIVE_ORDER);
        body.put("decks", decks);
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
    }

    private void openTable(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, getFormParameterSafely(post, "participantId"));
            String dealer = getFormParameterSafely(post, "dealer");
            String deckName = getFormParameterSafely(post, "deckName");
            String libraryDeck = getFormParameterSafely(post, "libraryDeck");
            boolean forFun = !"credits".equalsIgnoreCase(getFormParameterSafely(post, "stakes"));
            boolean fairDecks = Boolean.parseBoolean(getFormParameterSafely(post, "fairDecks"));
            boolean isPrivate = Boolean.parseBoolean(getFormParameterSafely(post, "isPrivate"));
            Map<String, Object> body = new LinkedHashMap<>();
            try {
                body.put("gameId", _hallServer.createSabaccTable(player, dealer, deckName, libraryDeck, forFun, fairDecks, isPrivate));
            } catch (HallException e) {
                body.put("error", e.getMessage());
            }
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
        } finally {
            post.destroy();
        }
    }
}
