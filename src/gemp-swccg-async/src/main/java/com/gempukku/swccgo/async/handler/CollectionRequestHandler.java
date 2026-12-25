package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.cards.packs.RarityReader;
import com.gempukku.swccgo.cards.packs.SetRarity;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.CardCounts;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.game.*;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.league.LeagueSeriesData;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.packagedProduct.PackagedProductStorage;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class CollectionRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private static final Logger _log = LogManager.getLogger(CollectionRequestHandler.class);
    private static final ExecutorService OPEN_ALL_EXECUTOR = createOpenAllExecutor();

    private static ExecutorService createOpenAllExecutor() {
        ThreadFactory threadFactory = new ThreadFactory() {
            private final AtomicInteger _n = new AtomicInteger(1);
            @Override
            public Thread newThread(Runnable runnable) {
                Thread thread = new Thread(runnable, "open-all-" + _n.getAndIncrement());
                thread.setDaemon(true);
                return thread;
            }
        };
        return new ThreadPoolExecutor(1, 4, 60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(32), threadFactory, new ThreadPoolExecutor.AbortPolicy());
    }

    private HashMap<String, SetRarity> _rarities;
    private LeagueService _leagueService;
    private CollectionsManager _collectionsManager;
    private PackagedProductStorage _packStorage;
    private SwccgCardBlueprintLibrary _library;
    private SwccgoFormatLibrary _formatLibrary;
    private SortAndFilterCards _sortAndFilterCards;
    private HallServer _hallServer;

    public CollectionRequestHandler(Map<Type, Object> context) {
        super(context);
        _rarities = new HashMap<String, SetRarity>();
        RarityReader reader = new RarityReader();

        for (int i = 1; i < (1 + CardCounts.FULL_SETS_CARD_COUNTS.length); i++) {
            _rarities.put(String.valueOf(i), reader.getSetRarity(String.valueOf(i)));
        }
        for (int i = 101; i < (101 + CardCounts.PREMIUM_SETS_CARD_COUNTS.length); i++) {
            _rarities.put(String.valueOf(i), reader.getSetRarity(String.valueOf(i)));
        }
        for (int i = 200; i < (200 + CardCounts.VIRTUAL_SETS_CARD_COUNTS.length); i++) {
            _rarities.put(String.valueOf(i), reader.getSetRarity(String.valueOf(i)));
        }
        for (int i = 301; i < (301 + CardCounts.VIRTUAL_PREMIUM_SETS_CARD_COUNTS.length); i++) {
            _rarities.put(String.valueOf(i), reader.getSetRarity(String.valueOf(i)));
        }

        _leagueService = extractObject(context, LeagueService.class);
        _collectionsManager = extractObject(context, CollectionsManager.class);
        _packStorage = extractObject(context, PackagedProductStorage.class);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
        _formatLibrary = extractObject(context, SwccgoFormatLibrary.class);
        _sortAndFilterCards = new SortAndFilterCards();
        _hallServer = extractObject(context, HallServer.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
            if (uri.equals("") && request.method() == HttpMethod.GET) {
                getCollectionTypes(request, responseWriter);
            } else if (uri.startsWith("/") && uri.endsWith("/openAll") && request.method() == HttpMethod.POST) {
                openAllPacks(request, uri.substring(1, uri.length() - 8), responseWriter);
            } else if (uri.startsWith("/") && request.method() == HttpMethod.POST) {
                openPack(request, uri.substring(1), responseWriter);
            } else if (uri.startsWith("playerCollectionStats") && request.method() == HttpMethod.GET) {
                playerCollectionStats(request, uri.substring(21), responseWriter);
            } else if (uri.startsWith("/") && request.method() == HttpMethod.GET) {
                getCollection(request, uri.substring(1), responseWriter);
            } else {
                responseWriter.writeError(404);
            }
    }

    private static int number(String text) throws HttpProcessingException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exp) {
            throw new HttpProcessingException(400);
        }
    }

    private void getCollection(HttpRequest request, String collectionType, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        String filter = getQueryParameterSafely(queryDecoder, "filter");
        int start = number(getQueryParameterSafely(queryDecoder, "start"));
        int count = number(getQueryParameterSafely(queryDecoder, "count"));
        
        Player resourceOwner = getResourceOwnerSafely(request, participantId);

        CardCollection collection = constructCollection(resourceOwner, collectionType);

        if (collection == null)
            throw new HttpProcessingException(404);

        Collection<CardCollection.Item> items = collection.getAll().values();
        List<CardCollection.Item> filteredResult = _sortAndFilterCards.process(filter, items, _library, _formatLibrary, _rarities);

        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

        Document doc = documentBuilder.newDocument();

        Element collectionElem = doc.createElement("collection");
        collectionElem.setAttribute("count", String.valueOf(filteredResult.size()));
        int openablePacks = 0;
        for (CardCollection.Item item : items) {
            if (item.getType() != CardCollection.Item.Type.PACK)
                continue;
            String packId = item.getBlueprintId();
            if (packId != null && packId.startsWith("(S)"))
                continue;
            openablePacks += item.getCount();
        }
        collectionElem.setAttribute("openablePacks", String.valueOf(openablePacks));
        doc.appendChild(collectionElem);

        for (int i = start; i < start + count; i++) {
            if (i >= 0 && i < filteredResult.size()) {
                CardCollection.Item item = filteredResult.get(i);
                String blueprintId = item.getBlueprintId();
                if (item.getType() == CardCollection.Item.Type.CARD) {
                    Element card = doc.createElement("card");
                    card.setAttribute("count", String.valueOf(item.getCount()));
                    card.setAttribute("blueprintId", blueprintId);
                    SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(blueprintId);
                    appendCardSide(card, blueprint);
                    appendCardGroup(card, blueprint);
                    appendCardHorizontal(card, blueprint);
                    appendCardTestingText(card, blueprint);
                    appendCardTitle(card, blueprint);
                    appendCardBackSideTestingText(card, _library.getSwccgoCardBlueprintBack(blueprintId));
                    collectionElem.appendChild(card);
                } else {
                    Element pack = doc.createElement("pack");
                    pack.setAttribute("count", String.valueOf(item.getCount()));
                    pack.setAttribute("blueprintId", blueprintId);
                    if (item.getType() == CardCollection.Item.Type.SELECTION) {
                        List<CardCollection.Item> contents = _packStorage.openPackagedProduct(blueprintId);
                        StringBuilder contentsStr = new StringBuilder();
                        for (CardCollection.Item content : contents)
                            contentsStr.append(content.getBlueprintId()).append("|");
                        contentsStr.delete(contentsStr.length() - 1, contentsStr.length());
                        pack.setAttribute("contents", contentsStr.toString());
                    }
                    collectionElem.appendChild(pack);
                }
            }
        }

        Map<String, String> headers = new HashMap<String, String>();
        processDeliveryServiceNotification(request, headers);
        
        responseWriter.writeXmlResponse(doc, headers);
    }

    private CardCollection constructCollection(Player player, String collectionType) {
        return _collectionsManager.getPlayerCollection(player, collectionType);
    }

    private void openPack(HttpRequest request, String collectionType, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String selection = getFormParameterSafely(postDecoder, "selection");
            String packId = getFormParameterSafely(postDecoder, "pack");

            // Players are not allowed to open selection packs without specifying a choice, or they get all packs
            if (packId.startsWith("(S)") && selection == null) {
                throw new HttpProcessingException(500);
            }

            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            CollectionType collectionTypeObj = createCollectionType(collectionType);
            CardCollection packContents = _collectionsManager.openPackInPlayerCollection(resourceOwner, collectionTypeObj, selection, _packStorage, packId);

            if (packContents == null)
                throw new HttpProcessingException(404);

            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

            Document doc = documentBuilder.newDocument();

            Element collectionElem = doc.createElement("pack");
            doc.appendChild(collectionElem);

            for (CardCollection.Item item : packContents.getAll().values()) {
                String blueprintId = item.getBlueprintId();
                if (item.getType() == CardCollection.Item.Type.CARD) {
                    Element card = doc.createElement("card");
                    card.setAttribute("count", String.valueOf(item.getCount()));
                    card.setAttribute("blueprintId", blueprintId);
                    SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(blueprintId);
                    appendCardSide(card, blueprint);
                    appendCardHorizontal(card, blueprint);
                    appendCardTestingText(card, blueprint);
                    appendCardTitle(card, blueprint);
                    appendCardBackSideTestingText(card, _library.getSwccgoCardBlueprintBack(blueprintId));
                    collectionElem.appendChild(card);
                } else {
                    Element pack = doc.createElement("pack");
                    pack.setAttribute("count", String.valueOf(item.getCount()));
                    pack.setAttribute("blueprintId", blueprintId);
                    collectionElem.appendChild(pack);
                }
            }

            responseWriter.writeXmlResponse(doc);
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void getCollectionTypes(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");

        Player resourceOwner = getResourceOwnerSafely(request, participantId);

        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

        Document doc = documentBuilder.newDocument();

        Element collectionsElem = doc.createElement("collections");

        for (League league : _leagueService.getActiveLeagues()) {
            LeagueSeriesData serie = _leagueService.getCurrentLeagueSeries(league);
            if (serie != null && serie.isLimited() && _leagueService.isPlayerInLeague(league, resourceOwner)) {
                CollectionType collectionType = serie.getCollectionType();
                Element collectionElem = doc.createElement("collection");
                collectionElem.setAttribute("type", collectionType.getCode());
                collectionElem.setAttribute("name", collectionType.getFullName());
                collectionsElem.appendChild(collectionElem);
            }
        }
        if (_hallServer != null) {
            for (CollectionType collectionType : _hallServer.getTournamentCollectionsForPlayer(resourceOwner.getName())) {
                Element collectionElem = doc.createElement("collection");
                collectionElem.setAttribute("type", collectionType.getCode());
                collectionElem.setAttribute("name", collectionType.getFullName());
                collectionsElem.appendChild(collectionElem);
            }
        }

        doc.appendChild(collectionsElem);

        responseWriter.writeXmlResponse(doc);
    }

    private void openAllPacks(HttpRequest request, String collectionType, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        final Player resourceOwner;
        final CollectionType collectionTypeObj;
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            resourceOwner = getResourceOwnerSafely(request, participantId);
            collectionTypeObj = createCollectionType(collectionType);
            if (collectionTypeObj == null || "default".equals(collectionTypeObj.getCode()))
                throw new HttpProcessingException(404);
        } finally {
            postDecoder.destroy();
        }

        try {
            OPEN_ALL_EXECUTOR.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        com.gempukku.swccgo.collection.OpenAllPacks.Result opened =
                                _collectionsManager.openAllOpenablePacks(resourceOwner, collectionTypeObj, _packStorage);
                        if (opened == null) {
                            responseWriter.writeError(404);
                            return;
                        }
                        _log.info("Open all packs player=" + resourceOwner.getName()
                                + " collection=" + collectionTypeObj.getCode()
                                + " opened=" + opened.opened + " remaining=" + opened.remaining);
                        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
                        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
                        Document doc = documentBuilder.newDocument();
                        Element result = doc.createElement("openAll");
                        result.setAttribute("opened", String.valueOf(opened.opened));
                        result.setAttribute("remaining", String.valueOf(opened.remaining));
                        result.setAttribute("cap", String.valueOf(com.gempukku.swccgo.collection.OpenAllPacks.DEFAULT_CAP));
                        doc.appendChild(result);
                        Map<String, String> headers = new HashMap<String, String>();
                        processDeliveryServiceNotificationForPlayer(resourceOwner.getName(), headers);
                        responseWriter.writeXmlResponse(doc, headers);
                    } catch (Exception exp) {
                        _log.error("Open all packs failed", exp);
                        responseWriter.writeError(500);
                    }
                }
            });
        } catch (RejectedExecutionException exp) {
            _log.warn("Open all packs rejected, queue full", exp);
            responseWriter.writeError(503);
        }
    }

    private CollectionType createCollectionType(String collectionType) {
        if (collectionType.equals("permanent"))
            return CollectionType.MY_CARDS;
        CollectionType leagueType = _leagueService.getCollectionTypeByCode(collectionType);
        if (leagueType != null)
            return leagueType;
        if (_hallServer != null)
            return _hallServer.getTournamentCollectionType(collectionType);
        return null;
    }

    private void appendCardSide(Element card, SwccgCardBlueprint blueprint) {
        Side side = blueprint.getSide();
        if (side != null)
            card.setAttribute("side", side.toString());
    }

    private void appendCardGroup(Element card, SwccgCardBlueprint blueprint) {
        String group = "card";
        // if (blueprint.getCardType() == CardType.OBJECTIVE)
        //    group="objective";
        //
        card.setAttribute("group", group);
    }

    private void appendCardHorizontal(Element card, SwccgCardBlueprint blueprint) {
        boolean horizontal = blueprint.isHorizontal();
        card.setAttribute("horizontal", String.valueOf(horizontal));
    }

    private void appendCardTitle(Element card, SwccgCardBlueprint blueprint) {
        if (blueprint != null && blueprint.getTitle() != null) {
            card.setAttribute("title", blueprint.getTitle());
        }
    }

    private void appendCardTestingText(Element card, SwccgCardBlueprint blueprint) {
        String testingText = blueprint.getTestingText();
        if (testingText != null) {
            card.setAttribute("testingText", GameUtils.convertTestingText(testingText));
        }
    }

    private void appendCardBackSideTestingText(Element card, SwccgCardBlueprint blueprint) {
        if (blueprint != null) {
            String testingText = blueprint.getTestingText();
            if (testingText != null) {
                card.setAttribute("backSideTestingText", GameUtils.convertTestingText(testingText));
            }
        }
    }

    public void playerCollectionStats(HttpRequest request, String playerId, ResponseWriter responseWriter) throws Exception {
        Player resourceOwner = getResourceOwnerSafely(request, null);
        CardCollection collection = constructCollection(resourceOwner, "permanent");

        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        Document doc = documentBuilder.newDocument();

        Element allCards = doc.createElement("all");

        for(ExpansionSet set: ExpansionSet.values()) {
            if (set.getSetNumber() < 400  //excludes Dream Cards, Playtesting, Legacy, etc.
                    && _rarities.get(String.valueOf(set.getSetNumber())) != null) {
                int available = 0;
                int allCollected = 0;
                int foilsCollected = 0;

                for(String blueprintId: _rarities.get(String.valueOf(set.getSetNumber())).getAllCards()) {
                    String nonfoilId = _library.stripBlueprintModifiers(blueprintId);
                    if (_library.getSwccgoCardBlueprint(nonfoilId) != null) { //card exists
                        int nonfoil = collection.getItemCount(nonfoilId);
                        int foil = collection.getItemCount(nonfoilId + "*") + collection.getItemCount(nonfoilId + "*~");
                        int large = collection.getItemCount(nonfoilId + "~");
                        int ai = collection.getItemCount(nonfoilId + "^");

                        available++;
                        if(nonfoil+foil+ai+large>0)
                            allCollected++;
                        if(foil>0)
                            foilsCollected++;
                    }
                }

                Element allEntry = doc.createElement("entry");
                allEntry.setAttribute("set", set.getHumanReadable());
                allEntry.setAttribute("available", String.valueOf(available));
                allEntry.setAttribute("collected", String.valueOf(allCollected));
                allEntry.setAttribute("missing", String.valueOf(available-allCollected));
                allEntry.setAttribute("foil", String.valueOf(foilsCollected));
                allCards.appendChild(allEntry);
            }
        }

        Element stats = doc.createElement("playerCollectionStats");

        stats.appendChild(allCards);

        doc.appendChild(stats);

        responseWriter.writeXmlResponse(doc);

    }
}
