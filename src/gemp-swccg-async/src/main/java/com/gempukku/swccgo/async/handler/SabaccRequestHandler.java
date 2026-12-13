package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.sabacc.SabaccCard;
import com.gempukku.swccgo.sabacc.SabaccDecks;
import com.gempukku.swccgo.sabacc.SabaccTable;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/** A sabacc hand against the dealer. Credits spend silver and gold. For fun does not. */
public class SabaccRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final CollectionsManager _collections;
    private final SwccgCardBlueprintLibrary _library;
    private final Map<String, Sitting> _sittings = new ConcurrentHashMap<>();

    public SabaccRequestHandler(Map<Type, Object> context) {
        super(context);
        _collections = extractObject(context, CollectionsManager.class);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        Player player = getResourceOwnerSafely(request, null);
        if ("".equals(uri) && request.method() == HttpMethod.GET)
            setup(player, responseWriter);
        else if ("/deal".equals(uri) && request.method() == HttpMethod.POST)
            deal(player, new QueryStringDecoder(request.uri()), responseWriter);
        else if ("/hit".equals(uri) && request.method() == HttpMethod.POST)
            act(player, true, responseWriter);
        else if ("/stand".equals(uri) && request.method() == HttpMethod.POST)
            act(player, false, responseWriter);
        else if ("/again".equals(uri) && request.method() == HttpMethod.POST)
            again(player, new QueryStringDecoder(request.uri()), responseWriter);
        else
            responseWriter.writeError(404);
    }

    private void setup(Player player, ResponseWriter responseWriter) {
        int currency = currency(player);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("silver", currency);
        body.put("gold", currency / 100);
        body.put("change", currency % 100);
        body.put("lightDecks", deckNames(player, Side.LIGHT));
        body.put("darkDecks", deckNames(player, Side.DARK));
        body.put("lightLibrary", SabaccDecks.libraryNames("Light"));
        body.put("darkLibrary", SabaccDecks.libraryNames("Dark"));
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
    }

    private void deal(Player player, QueryStringDecoder query, ResponseWriter responseWriter) {
        String sabacc = queryParam(query, "sabacc");
        String side = queryParam(query, "side");
        String stakes = queryParam(query, "stakes");
        boolean library = "1".equals(queryParam(query, "library"));
        String deckName = queryParam(query, "deck");
        int bet = parseBet(queryParam(query, "bet"));
        List<SabaccCard> yours = library
                ? SabaccDecks.copy(SabaccDecks.libraryLookup(deckName, side))
                : fromPlayerDeck(player, deckName);
        List<SabaccCard> dealer = SabaccDecks.copy(SabaccDecks.dealerKey(sabacc, side));
        if (yours.isEmpty() || dealer.isEmpty()) {
            responseWriter.writeJsonResponse("{\"error\":\"Choose a deck.\"}");
            return;
        }
        int balance = "For fun".equals(stakes) ? 100 : currency(player);
        String problem = SabaccTable.betProblem(balance, bet);
        if (problem != null) {
            responseWriter.writeJsonResponse("{\"error\":\"" + problem + "\"}");
            return;
        }
        Sitting sitting = new Sitting(stakes, yours, dealer, balance);
        sitting.table = new SabaccTable(yours, dealer, new Random());
        sitting.table.deal();
        sitting.bet = bet;
        _sittings.put(player.getName(), sitting);
        pay(player, sitting);
        responseWriter.writeJsonResponse(JSON.toJSONString(view(player, sitting)));
    }

    private void again(Player player, QueryStringDecoder query, ResponseWriter responseWriter) {
        Sitting sitting = _sittings.get(player.getName());
        if (sitting == null) {
            responseWriter.writeJsonResponse("{\"error\":\"Sit down first.\"}");
            return;
        }
        int bet = parseBet(queryParam(query, "bet"));
        int balance = balanceOf(player, sitting);
        String problem = SabaccTable.betProblem(balance, bet);
        if (problem != null) {
            responseWriter.writeJsonResponse("{\"error\":\"" + problem + "\"}");
            return;
        }
        sitting.table = new SabaccTable(sitting.playerDeck, sitting.dealerDeck, new Random());
        sitting.table.deal();
        sitting.bet = bet;
        sitting.paid = false;
        pay(player, sitting);
        responseWriter.writeJsonResponse(JSON.toJSONString(view(player, sitting)));
    }

    private void act(Player player, boolean hit, ResponseWriter responseWriter) {
        Sitting sitting = _sittings.get(player.getName());
        if (sitting == null || sitting.table == null) {
            responseWriter.writeJsonResponse("{\"error\":\"Sit down first.\"}");
            return;
        }
        if (hit)
            sitting.table.hit();
        else
            sitting.table.stand();
        pay(player, sitting);
        responseWriter.writeJsonResponse(JSON.toJSONString(view(player, sitting)));
    }

    private void pay(Player player, Sitting sitting) {
        if (!sitting.table.settled() || sitting.paid)
            return;
        int delta = SabaccTable.payout(sitting.table.outcome(), sitting.table.perfect(), sitting.bet);
        if ("For fun".equals(sitting.stakes))
            sitting.fun = Math.max(0, sitting.fun + delta);
        else if (delta > 0)
            _collections.addCurrencyToPlayerCollection(true, "Sabacc win", player, CollectionType.MY_CARDS, delta);
        else if (delta < 0)
            _collections.removeCurrencyFromPlayerCollection("Sabacc loss", player, CollectionType.MY_CARDS, -delta);
        sitting.paid = true;
    }

    private Map<String, Object> view(Player player, Sitting sitting) {
        SabaccTable table = sitting.table;
        boolean reveal = table.settled();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("player", cards(table.playerCards()));
        body.put("dealer", cards(table.dealerCards(reveal)));
        body.put("playerTotal", table.playerTotal());
        body.put("dealerTotal", table.dealerTotal(reveal));
        body.put("settled", reveal);
        body.put("perfect", table.perfect());
        body.put("outcome", table.outcome().name());
        int balance = balanceOf(player, sitting);
        body.put("balance", balance);
        body.put("gold", balance / 100);
        body.put("silver", balance % 100);
        body.put("stakes", sitting.stakes);
        body.put("bet", sitting.bet);
        if (reveal)
            body.put("result", resultText(table, sitting.bet));
        return body;
    }

    private static String resultText(SabaccTable table, int bet) {
        int delta = SabaccTable.payout(table.outcome(), table.perfect(), bet);
        if (table.perfect())
            return "Perfect sabacc. You win " + delta + " silver.";
        if (table.outcome() == SabaccTable.Outcome.PLAYER)
            return "You win " + delta + " silver.";
        if (table.outcome() == SabaccTable.Outcome.DRAW)
            return "Draw. Your bet stays.";
        return "Dealer wins. You lose " + bet + " silver.";
    }

    private int balanceOf(Player player, Sitting sitting) {
        return "For fun".equals(sitting.stakes) ? sitting.fun : currency(player);
    }

    private int currency(Player player) {
        var collection = _collections.getPlayerCollection(player, CollectionType.MY_CARDS.getCode());
        return collection == null ? 0 : collection.getCurrency();
    }

    private List<String> deckNames(Player player, Side side) {
        List<String> names = new ArrayList<>();
        for (SwccgDeck deck : _deckDao.getAllDecksForPlayer(player)) {
            if (matches(deck, side))
                names.add(deck.getDeckName());
        }
        return names;
    }

    private boolean matches(SwccgDeck deck, Side side) {
        boolean any = false;
        for (String id : deck.getCards()) {
            SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(id);
            if (blueprint == null || blueprint.getSide() == null)
                continue;
            any = true;
            if (blueprint.getSide() != side)
                return false;
        }
        return any;
    }

    private List<SabaccCard> fromPlayerDeck(Player player, String name) {
        SwccgDeck deck = _deckDao.getDeckForPlayer(player, name);
        if (deck == null)
            return List.of();
        List<SabaccCard> cards = new ArrayList<>();
        for (String id : deck.getCards()) {
            SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(id);
            if (blueprint == null || blueprint.getDestiny() == null || blueprint.getTitle() == null)
                continue;
            cards.add(new SabaccCard(blueprint.getTitle(), Math.round(blueprint.getDestiny())));
        }
        return cards;
    }

    private static List<Map<String, Object>> cards(List<SabaccCard> cards) {
        List<Map<String, Object>> json = new ArrayList<>();
        for (SabaccCard card : cards) {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("name", card.name());
            one.put("destiny", card.destiny());
            json.add(one);
        }
        return json;
    }

    private static int parseBet(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private static String queryParam(QueryStringDecoder query, String name) {
        List<String> values = query.parameters().get(name);
        return values == null || values.isEmpty() ? "" : values.get(0);
    }

    private static final class Sitting {
        private final String stakes;
        private final List<SabaccCard> playerDeck;
        private final List<SabaccCard> dealerDeck;
        private int fun;
        private int bet;
        private boolean paid;
        private SabaccTable table;

        private Sitting(String stakes, List<SabaccCard> playerDeck, List<SabaccCard> dealerDeck, int fun) {
            this.stakes = stakes;
            this.playerDeck = playerDeck;
            this.dealerDeck = dealerDeck;
            this.fun = fun;
        }
    }
}
