package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.guest.GuestSeatPlayer;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.sabacc.SabaccBank;
import com.gempukku.swccgo.sabacc.SabaccDealers;
import com.gempukku.swccgo.sabacc.SabaccTableView;
import com.gempukku.swccgo.ai.sabacc.SabaccAi;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.*;

/**
 * Sabacc tables (ticket 89). A table is a GEMP game: the AI dealer deals hands of sabacc on the game engine
 * (the cards are shown being drawn and revealed), the punter bets each hand, and others may watch and chat unless the
 * table is private. This handler only lists what a table can be set up with and opens one.
 *
 * <ul>
 *   <li>GET /sabacc/setup: the dealers, the player's decks and their credits</li>
 *   <li>POST /sabacc/table: dealer, deckChoice ("sabacc", "own" or "library") with sabaccDeck, deckName or libraryDeck, stakes ("credits" or "fun"), fairDecks, isPrivate, bestValuesAid;
 *   answers {gameId}</li>
 *   <li>GET /sabacc/view/{gameId}: the table as this viewer sees it, for the sabacc table page</li>
 *   <li>POST /sabacc/view/{gameId}/best: the sabacc AI sets the player's wild and clone values ("Best values")</li>
 *   <li>The campaign (ticket 1802): GET /sabacc/campaign; POST /sabacc/campaign/start (restart=true to start
 *   over), /sabacc/campaign/seen (pageId), /sabacc/campaign/rewards/seen (what it paid was shown), /sabacc/campaign/sit (dealerId, answers {gameId}); the playable prologue:
 *   /sabacc/campaign/prologue/next (step), /prologue/sit (answers {gameId}), /prologue/skip, /prologue/replay; /sabacc/campaign/leave ends a match when the player clicks Return to Hall</li>
 * </ul>
 */
public class SabaccRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final CollectionsManager _collections;
    private final HallServer _hallServer;
    private final SwccgoServer _swccgoServer;
    private final com.gempukku.swccgo.sabacc.campaign.SabaccCampaign _campaign;

    public SabaccRequestHandler(Map<Type, Object> context) {
        super(context);
        _collections = extractObject(context, CollectionsManager.class);
        _hallServer = extractObject(context, HallServer.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        Object campaign = context.get(com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.class);
        _campaign = campaign instanceof com.gempukku.swccgo.sabacc.campaign.SabaccCampaign
                ? (com.gempukku.swccgo.sabacc.campaign.SabaccCampaign) campaign : null;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (uri.equals("/campaign") || uri.startsWith("/campaign/"))
            campaign(uri.substring("/campaign".length()), request, responseWriter, remoteIp);
        else if (("/setup".equals(uri) || "".equals(uri)) && request.method() == HttpMethod.GET)
            setup(playerOrGuest(request, null), responseWriter);
        else if ("/table".equals(uri) && request.method() == HttpMethod.POST)
            openTable(request, responseWriter, remoteIp);
        else if (uri.startsWith("/view/") && uri.endsWith("/best") && request.method() == HttpMethod.POST)
            bestValues(request, uri.substring("/view/".length(), uri.length() - "/best".length()), responseWriter);
        else if (uri.startsWith("/view/") && request.method() == HttpMethod.GET)
            view(request, uri.substring("/view/".length()), responseWriter);
        else
            throw new HttpProcessingException(404);
    }

    private void setup(Player player, ResponseWriter responseWriter) {
        boolean guest = GuestSeatPlayer.isGuest(player);
        int credits = guest ? 0 : new SabaccBank(_collections, player, false).balance(player.getName());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("credits", credits);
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
        if (!guest)
            for (SwccgDeck deck : _deckDao.getAllDecksForPlayer(player))
                decks.add(deck.getDeckName());
        Collections.sort(decks, String.CASE_INSENSITIVE_ORDER);
        body.put("decks", decks);
        // GEMP's library decks (the Librarian's), for "Library Deck"
        List<String> libraryDecks = new ArrayList<>();
        try {
            libraryDecks.addAll(_deckDao.getPlayerDeckNames(getLibrarian()));
        } catch (HttpProcessingException e) {
            // no Librarian on this server: no library decks
        }
        Collections.sort(libraryDecks, String.CASE_INSENSITIVE_ORDER);
        body.put("libraryDecks", libraryDecks);
        responseWriter.writeJsonResponse(JSON.toJSONString(body));
    }

    private SwccgGameMediator mediator(String gameId) throws HttpProcessingException {
        SwccgGameMediator mediator = _swccgoServer.getGameById(gameId);
        if (mediator == null || mediator.getSabaccTable() == null)
            throw new HttpProcessingException(404);
        return mediator;
    }

    private void view(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        SwccgGameMediator mediator = mediator(gameId);
        Player player = playerOrGuestAt(request, mediator);
        if (!mediator.canWatch(player))
            throw new HttpProcessingException(403);
        Map<String, Object> table = SabaccTableView.build(mediator, player.getName());
        if (_campaign != null) {
            Map<String, Object> campaign = _campaign.tableView(gameId);
            if (campaign != null)
                table.put("campaign", campaign);
            Map<String, Object> prologue = _campaign.prologueView(gameId);
            if (prologue != null)
                table.put("prologue", prologue);
        }
        responseWriter.writeJsonResponse(JSON.toJSONString(table,
                com.alibaba.fastjson.serializer.SerializerFeature.DisableCircularReferenceDetect,
                com.alibaba.fastjson.serializer.SerializerFeature.WriteMapNullValue));
    }

    private void campaign(String action, HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (_campaign == null)
            throw new HttpProcessingException(404);
        if (request.method() == HttpMethod.GET && action.isEmpty()) {
            Player player = playerOrGuest(request, null);
            responseWriter.writeJsonResponse(JSON.toJSONString(_campaign.view(player.getName())));
            return;
        }
        if (request.method() != HttpMethod.POST)
            throw new HttpProcessingException(404);
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            Object answer;
            try {
                switch (action) {
                    case "/start":
                        answer = _campaign.start(player.getName(), "true".equals(getFormParameterSafely(post, "restart")));
                        break;
                    case "/seen":
                        answer = _campaign.seen(player.getName(), getFormParameterSafely(post, "pageId"));
                        break;
                    case "/rewards/seen":
                        answer = _campaign.rewardsSeen(player.getName());
                        break;
                    case "/sit":
                        checkGuestStart(player, remoteIp);
                        answer = Map.of("gameId", minigameStarted(request, player, remoteIp, "sabacc", _campaign.sit(player.getName(), getFormParameterSafely(post, "dealerId"))));
                        break;
                    case "/prologue/next": {
                        String step = getFormParameterSafely(post, "step");
                        answer = _campaign.prologueNext(player.getName(), step == null ? -1 : Integer.parseInt(step.trim()));
                        break;
                    }
                    case "/prologue/sit":
                        checkGuestStart(player, remoteIp);
                        answer = Map.of("gameId", minigameStarted(request, player, remoteIp, "sabacc", _campaign.prologueSit(player.getName())));
                        break;
                    case "/prologue/skip":
                        answer = _campaign.prologueSkip(player.getName());
                        break;
                    case "/leave":
                        answer = _campaign.leave(player.getName());
                        break;
                    case "/prologue/replay":
                        answer = _campaign.prologueReplay(player.getName());
                        break;
                    default:
                        throw new HttpProcessingException(404);
                }
            } catch (com.gempukku.swccgo.sabacc.campaign.SabaccCampaign.CampaignException | HallException e) {
                responseWriter.writeJsonResponse(JSON.toJSONString(Map.of("error", e.getMessage())));
                return;
            }
            responseWriter.writeJsonResponse(JSON.toJSONString(answer));
        } finally {
            post.destroy();
        }
    }

    private static final String[] VALUE_PROMPTS = {"Choose card to set sabacc value", "Choose wild card value",
            "Choose card to clone value", "Do you want use"};

    private void bestValues(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            SwccgGameMediator mediator = mediator(gameId);
            Player player = resolveGameParticipant(request, getFormParameterSafely(post, "participantId"), gameId);
            if (!mediator.isPlayerPlaying(player.getName()))
                throw new HttpProcessingException(403);
            // "Aid: Best values" is a table option, off unless chosen when the table was made
            if (!com.gempukku.swccgo.sabacc.SabaccTableView.bestValuesAid(mediator.getSabaccTableInfo()))
                throw new HttpProcessingException(403);
            int answered = mediator.answerWithAi(player, new SabaccAi(), decision -> {
                String text = decision.getText() == null ? "" : decision.getText();
                for (String prompt : VALUE_PROMPTS)
                    if (text.startsWith(prompt))
                        return true;
                return false;
            });
            responseWriter.writeJsonResponse(JSON.toJSONString(Map.of("answered", answered)));
        } finally {
            post.destroy();
        }
    }

    private void openTable(HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
        try {
            Player player = playerOrGuest(request, getFormParameterSafely(post, "participantId"));
            String dealer = getFormParameterSafely(post, "dealer");
            String deckChoice = getFormParameterSafely(post, "deckChoice");
            String sabaccDeck = getFormParameterSafely(post, "sabaccDeck");
            String deckName = getFormParameterSafely(post, "deckName");
            String libraryDeck = getFormParameterSafely(post, "libraryDeck");
            boolean forFun = !"credits".equalsIgnoreCase(getFormParameterSafely(post, "stakes"));
            boolean fairDecks = Boolean.parseBoolean(getFormParameterSafely(post, "fairDecks"));
            boolean isPrivate = Boolean.parseBoolean(getFormParameterSafely(post, "isPrivate"));
            boolean bestValuesAid = Boolean.parseBoolean(getFormParameterSafely(post, "bestValuesAid"));
            Map<String, Object> body = new LinkedHashMap<>();
            try {
                checkGuestStart(player, remoteIp);
                if (GuestSeatPlayer.isGuest(player)) {   // no decks or credits of their own, and nobody watches
                    forFun = true;
                    isPrivate = true;
                    if ("own".equalsIgnoreCase(deckChoice))
                        deckChoice = null;
                }
                body.put("gameId", minigameStarted(request, player, remoteIp, "sabacc", _hallServer.createSabaccTable(player, dealer, deckChoice, sabaccDeck, deckName, libraryDeck,
                        "library".equalsIgnoreCase(deckChoice) ? getLibrarian() : null, forFun, fairDecks, isPrivate, bestValuesAid)));
            } catch (HallException e) {
                body.put("error", e.getMessage());
            }
            responseWriter.writeJsonResponse(JSON.toJSONString(body));
        } finally {
            post.destroy();
        }
    }
}
