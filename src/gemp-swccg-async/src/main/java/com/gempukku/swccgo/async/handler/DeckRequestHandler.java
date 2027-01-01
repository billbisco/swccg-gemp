package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.db.DeckExtrasDAO;
import com.gempukku.swccgo.db.DeckSerialization;
import com.gempukku.swccgo.db.PublicDeckDAO;
import com.gempukku.swccgo.decks.DatedShields;
import com.gempukku.swccgo.decks.DeckCatalogDAO;
import com.gempukku.swccgo.decks.DeckFinder;
import com.gempukku.swccgo.decks.DeckMatch;
import com.gempukku.swccgo.decks.OwnDeckSearch;
import com.gempukku.swccgo.decks.WikiDeckFile;
import com.gempukku.swccgo.game.*;
import com.gempukku.swccgo.game.formats.DeckFormatIndex;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.setup.GameOption;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.hall.TableAccess;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import com.gempukku.swccgo.service.PlayerNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.*;
import java.io.StringWriter;

public class DeckRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private static final Logger LOG = LogManager.getLogger(DeckRequestHandler.class);
    private SortAndFilterCards _sortAndFilterCards;
    private SwccgCardBlueprintLibrary _library;
    private SwccgoFormatLibrary _formatLibrary;
    private SwccgoServer _swccgoServer;
    private HallServer _hallServer;
    private final WikiDeckFetcher _wikiDecks;
    /** Versions, Maybe piles and notes; {@code null} where the server has no place for them. */
    private final DeckExtrasDAO _extras;
    static final int MAYBE_CARDS = 100;
    /** The decks that events made public, and the sample decks; {@code null} where the server does not have them. */
    private final DeckFinder _finder;
    static final int FOUND_AT_ONCE = 60, PLAYED_CARDS = 60, CHOICES_AT_ONCE = 300, SIMILAR_DECKS = 10, OPPONENTS = 12;
    /** A save with this many characters of any script still fits into one request. */
    static final int NOTES_LENGTH = 2000;

    private String selectedTextSummary(SwccgFormat format, SwccgDeck deck) {
        SwccgDeck resolved = format.resolveDeck(deck);
        Set<String> names = new LinkedHashSet<>();
        for (List<String> cards : List.of(resolved.getCards(), resolved.getCardsOutsideDeck())) {
            for (String id : cards) {
                SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(id);
                if (card != null && card.getTextState() != null)
                    names.add(StringEscapeUtils.escapeHtml4(GameUtils.getFullName(card)));
            }
        }
        return names.isEmpty() ? "" : " <small class=\"deckstats-text-selection\">Card text: "
                + String.join(", ", names) + "</small>";
    }

    public DeckRequestHandler(Map<Type, Object> context) {
        this(context, WikiDeckFetcher.fromSettings());
    }

    DeckRequestHandler(Map<Type, Object> context, WikiDeckFetcher wikiDecks) {
        super(context);
        _wikiDecks = wikiDecks;
        _sortAndFilterCards = new SortAndFilterCards();
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
        _formatLibrary = extractObject(context, SwccgoFormatLibrary.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _hallServer = (HallServer) context.get(HallServer.class);
        _extras = (DeckExtrasDAO) context.get(DeckExtrasDAO.class);
        PublicDeckDAO publicDecks = (PublicDeckDAO) context.get(PublicDeckDAO.class);
        _finder = publicDecks == null ? null : new DeckFinder(publicDecks, _deckDao, _playerDao, _library, wikiDecks(context),
                () -> _collectionManager.getDefaultCollection(false).getAll().keySet(), DeckFinder.formatCodes(_formatLibrary),
                (DeckCatalogDAO) context.get(DeckCatalogDAO.class));
        if (_finder != null)
            _finder.start();
    }

    /** The wiki's index of its decklists (docs/find-a-deck.md), in the folder that outlives a deploy. */
    private static Path wikiDecks(Map<Type, Object> context) {
        Path given = (Path) context.get(Path.class);
        return given != null ? given : Path.of(ApplicationConfiguration.getProperty("application.root"), "replays", "wiki-decks", "decks.jsonl.gz");
    }

    /*
     * These are all calls to /gemp-swccg-server/deck/{} where {} is the uri below
     */
    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        /*
         * GET /gemp-swccg-server/deck/list
         */
        if (uri.equals("/list") && request.method() == HttpMethod.GET) {
            listDecks(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/libraryList
         */
        } else if (uri.equals("/libraryList") && request.method() == HttpMethod.GET) {
            listLibraryDecks(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck
         * returns an XML format deck list.
         */
        } else if (uri.equals("") && request.method() == HttpMethod.GET) {
            getDeck(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/library
         */
        } else if (uri.equals("/library") && request.method() == HttpMethod.GET) {
            getLibraryDeck(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/wiki?file=PANH TRM Sorgjerd LS 1996 Worlds.txt
         * a deck file from the wiki, as an XML format deck list; nothing is saved. From the deck catalogue when it is there.
         */
        } else if (uri.equals("/wiki") && request.method() == HttpMethod.GET) {
            getWikiDeck(request, responseWriter);
        /*
         * POST /gemp-swccg-server/deck
         */
        } else if (uri.equals("") && request.method() == HttpMethod.POST) {
            saveDeck(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/versions?deckName=X
         * GET /gemp-swccg-server/deck/version?deckName=X&id=5
         * what my deck was before each of the last saves: the list, and one of them as an XML format deck list.
         */
        } else if (uri.equals("/versions") && request.method() == HttpMethod.GET) {
            listVersions(request, responseWriter);
        } else if (uri.equals("/version") && request.method() == HttpMethod.GET) {
            getVersion(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/find?year=&event=&type=&player=&side=&start=&kind=&format=&card=&words=&from=0&mine=true&list=player
         * searches the sample decks and the decks that events made public; needs no sign-in. mine: also my own decks.
         * GET /gemp-swccg-server/deck/found?id=t12
         * one of the public ones, as an XML format deck list. open=true: to be opened in the deck builder, which needs a sign-in.
         * GET /gemp-swccg-server/deck/played?start=Hunt Down And Destroy The Jedi&year=2001
         * what the public decks with this Objective have in them, of all years or of those around one.
         */
        } else if (uri.equals("/find") && request.method() == HttpMethod.GET) {
            findDecks(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/about?id=wiki:12345
         * what a search says of one public deck, by any of its ids: for decks.html?deck=. Needs no sign-in.
         */
        } else if (uri.equals("/about") && request.method() == HttpMethod.GET) {
            aboutDeck(request, responseWriter);
        } else if (uri.equals("/found") && request.method() == HttpMethod.GET) {
            getFoundDeck(request, responseWriter);
        } else if (uri.equals("/played") && request.method() == HttpMethod.GET) {
            getPlayedCards(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/similar?id=c12
         * the public decks closest to a public one; needs no sign-in.
         * POST /gemp-swccg-server/deck/similar (deckContents)
         * the ones closest to the deck that the player is building, which is in no address and is not kept.
         */
        } else if (uri.equals("/similar") && (request.method() == HttpMethod.GET || request.method() == HttpMethod.POST)) {
            getSimilarDecks(request, responseWriter);
        /*
         * POST /gemp-swccg-server/deck/findInThis (filter, deckContents)
         * which cards of the deck that the player is building the search finds.
         * POST /gemp-swccg-server/deck/findInMine (filter, version)
         * which of my saved decks have a card, in any version or in one. filter, for both: words of the card search, "name:luke name:sky", "gametext:" or "lore:".
         * Both are sent in the body, so that they are in no log of addresses, and nothing is kept.
         */
        } else if ((uri.equals("/findInThis") || uri.equals("/findInMine")) && request.method() == HttpMethod.POST) {
            searchOwnDecks(request, uri.equals("/findInMine"), responseWriter);
        /*
         * POST /gemp-swccg-server/deck/shields (deckContents, format, date=2018-07-14 or 2001-07)
         * the Defensive Shields that this deck lacks and that were legal for its side in this format on this day. Nothing is changed or kept.
         */
        } else if (uri.equals("/shields") && request.method() == HttpMethod.POST) {
            getDatedShields(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/play?id=c12&words=
         * whether this public deck can be played, and decks of the other side to play it against.
         * POST /gemp-swccg-server/deck/play (id, other, against=bot|person, aiSkill, friend, shields=true)
         * starts that game, or opens a table where "other" is offered to whoever joins. Nothing is saved among the player's decks.
         */
        } else if (uri.equals("/play") && request.method() == HttpMethod.GET) {
            lookToPlay(request, responseWriter);
        } else if (uri.equals("/play") && request.method() == HttpMethod.POST) {
            playFoundDeck(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/html
         * returns an HTML format deck list.
         */
        } else if (uri.equals("/html") && request.method() == HttpMethod.GET) {
            getDeckInHtml(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/libraryHtml
         */
        } else if (uri.equals("/libraryHtml") && request.method() == HttpMethod.GET) {
            getLibraryDeckInHtml(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/rename
         */
        } else if (uri.equals("/rename") && request.method() == HttpMethod.POST) {
            renameDeck(request, responseWriter);
        /*
         * POST /gemp-swccg-server/deck/tags
         */
        } else if (uri.equals("/tags") && request.method() == HttpMethod.POST) {
            setDeckTags(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/delete
         */
        } else if (uri.equals("/delete") && request.method() == HttpMethod.POST) {
            deleteDeck(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/stats
         */
        } else if (uri.equals("/stats") && request.method() == HttpMethod.POST) {
            getDeckStats(request, responseWriter);
        /*
         * GET /gemp-swccg-server/deck/cardDetails?blueprintId=2_45&format=open
         * format: the format the deck is built for, if any; the answer says whether this card is legal there.
         */
        } else if (uri.equals("/cardDetails") && request.method() == HttpMethod.GET) {
            getCardDetails(request, responseWriter);
        /*
         * The requested URL and METHOD are unknown, return access denied.
         */
        } else {
            responseWriter.writeError(404);
        }
    }

    /** The text GEMP plays for a card, where the card is legal, and its other versions, for the Deck Builder's card details. */
    private void getCardDetails(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        // A link to a card (card.html) opens for anybody
        Player resourceOwner = visitorOrPlayer(request, getQueryParameterSafely(queryDecoder, "participantId"));
        boolean mayPlaytest = resourceOwner != null && (resourceOwner.hasType(Player.Type.ADMIN) || resourceOwner.hasType(Player.Type.PLAYTESTER));
        String id = getQueryParameterSafely(queryDecoder, "blueprintId");
        CardDetails details = resourceOwner == null ? CardDetails.forVisitor(_library, _formatLibrary.getAllFormats().values(), id)
                : CardDetails.of(_library, _formatLibrary.getAllFormats().values(), id, mayPlaytest);
        if (details == null || !mayPlaytest && CardDetails.isCampaignCard(details.id()))
            throw new HttpProcessingException(404);
        JSONObject json = cardDetailsJson(details);
        SwccgFormat chosen = _formatLibrary.getFormat(getQueryParameterSafely(queryDecoder, "format"));
        if (chosen != null && (mayPlaytest || !chosen.isPlaytesting())) {
            JSONObject deckFormat = new JSONObject(true);
            deckFormat.put("name", chosen.getName());
            deckFormat.put("legal", CardDetails.allows(chosen, details.id()));
            json.put("deckFormat", deckFormat);
        }
        responseWriter.writeJsonResponse(json.toString());
    }

    static JSONObject cardDetailsJson(CardDetails details) {
        JSONObject json = new JSONObject(true);
        json.put("id", details.id());
        json.put("title", details.title());
        json.put("version", cardVersionJson(details.version()));
        json.put("errata", details.errata());
        JSONArray texts = new JSONArray();
        for (CardDetails.Text text : details.texts()) {
            JSONObject part = new JSONObject(true);
            part.put("heading", text.heading());
            part.put("text", text.text());
            part.put("back", text.back());
            texts.add(part);
        }
        json.put("texts", texts);
        JSONArray formats = new JSONArray();
        for (CardDetails.Format format : details.formats()) {
            JSONObject entry = new JSONObject(true);
            entry.put("code", format.code());
            entry.put("name", format.name());
            entry.put("playedText", format.playedText());
            formats.add(entry);
        }
        json.put("formats", formats);
        JSONArray versions = new JSONArray();
        for (CardDetails.Version version : details.versions())
            versions.add(cardVersionJson(version));
        json.put("versions", versions);
        return json;
    }

    private static JSONObject cardVersionJson(CardDetails.Version version) {
        JSONObject json = new JSONObject(true);
        json.put("id", version.id());
        json.put("kind", version.kind());
        json.put("label", version.label());
        json.put("code", version.code());
        json.put("date", version.date() == null ? null : version.date().toString());
        json.put("source", version.source());
        json.put("title", version.title());
        json.put("horizontal", version.horizontal());
        json.put("testingText", version.testingText());
        json.put("backSideTestingText", version.backSideTestingText());
        return json;
    }

    /*
     * Returns data used on the Deck Validation in the Deck Builder.
     */
    private void getDeckStats(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String contents = getFormParameterSafely(postDecoder, "deckContents");
            
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            SwccgDeck deck = _swccgoServer.createDeckWithValidate("tempDeck", contents);
            if (deck == null)
                throw new HttpProcessingException(400);

            int lightCount = 0;
            int darkCount = 0;
            for (String card : deck.getCards()) {
                SwccgCardBlueprint bp = _library.getSwccgoCardBlueprint(card);
                if(bp == null)
                    continue;

                Side side = bp.getSide();
                if (side == Side.DARK)
                    darkCount++;
                else if (side == Side.LIGHT)
                    lightCount++;
            }

            String lightDarkCountBonusCss = "";
            if ((lightCount > 0) && (darkCount > 0)) {
                lightDarkCountBonusCss = "deckstats-card-count-light-and-dark-set";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("<div id=\"deckstats-card-count-container\">");
            sb.append("<div id=\"deckstats-light-container\" class=\""+lightDarkCountBonusCss+"\"><span id=\"deckstats-light\">Light Cards:</span> <span id=\"deckstats-light-content\">" + lightCount + "</span></div>");
            sb.append("<div id=\"deckstats-dark-container\"  class=\""+lightDarkCountBonusCss+"\"><span id=\"deckstats-dark\">Dark Cards:</span> <span id=\"deckstats-dark-content\">" + darkCount + "</span></div>");
            sb.append("</div>");
            /* Clear out the floats. Render all elements after inline */
            sb.append("<div style=\"clear:both; margin-bottom:1em;\"></div>");

            StringBuilder valid = new StringBuilder();
            StringBuilder invalid = new StringBuilder();
            for (SwccgFormat format : _formatLibrary.getAllFormats().values()) {
                if (!format.isPlaytesting() || resourceOwner.hasType(Player.Type.ADMIN) || resourceOwner.hasType(Player.Type.PLAYTESTER)) {
                    String formatCssId = format.getName().replace(" ", "-").replace("(", "").replace(")", "").replace("/", "").replace("'", "");
                    try {
                        format.validateDeck(deck);
                        valid.append("<div id=\"deckstats-format-" + formatCssId + "-container\" class=\"deckstats-format-container\"></span><span id=\"deckstats-format-" + formatCssId + "\" class=\"deckstats-format-name\">" + format.getName() + ":</span> <span id=\"deckstats-format-" + formatCssId + "-content\" class=\"deckstats-format-valid\">valid</span>" + selectedTextSummary(format, deck) + "</div>");
                    } catch (DeckInvalidException exp) {
                        invalid.append("<div id=\"deckstats-format-" + formatCssId + "-container\" class=\"deckstats-format-container\"></span><span id=\"deckstats-format-" + formatCssId + "\" class=\"deckstats-format-name\">" + format.getName() + ":</span> <span id=\"deckstats-format-" + formatCssId + "-content\" class=\"deckstats-format-invalid\">" + exp.getMessage() + "</span></div>");
                        // #90: a deck that only misses the format's default size may still be legal at a chosen size
                        SwccgFormat sized = sizedFormatForDeck(format, deck, exp);
                        if (sized != null) {
                            String sizedName = sized.getName() + " · " + sized.getRequiredDeckSize() + " cards";
                            String sizedCssId = formatCssId + "-" + sized.getRequiredDeckSize() + "-cards";
                            valid.append("<div id=\"deckstats-format-" + sizedCssId + "-container\" class=\"deckstats-format-container\"></span><span id=\"deckstats-format-" + sizedCssId + "\" class=\"deckstats-format-name\">" + sizedName + ":</span> <span id=\"deckstats-format-" + sizedCssId + "-content\" class=\"deckstats-format-valid\">valid (choose deck size " + sized.getRequiredDeckSize() + " at setup)</span>" + selectedTextSummary(sized, deck) + "</div>");
                        }
                    }
                }
            }
            sb.append(valid);
            sb.append(invalid);

            responseWriter.writeHtmlResponse(sb.toString());
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void getWikiDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        getResourceOwnerSafely(request, getQueryParameterSafely(queryDecoder, "participantId"));
        String fileName = getQueryParameterSafely(queryDecoder, "file");
        if (!WikiDeckFile.isValidName(fileName))
            throw new HttpProcessingException(400);

        WikiDeckFile known = _finder == null ? null : _finder.wikiFile(fileName);
        if (known != null) {
            responseWriter.writeXmlResponse(serializeWikiDeck(fileName, known));
            return;
        }
        // The answer is written when the wiki has answered; this thread serves other connections meanwhile.
        _wikiDecks.fetch(fileName).whenComplete((content, failure) -> {
            try {
                if (failure != null)
                    responseWriter.writeError(failure instanceof HttpProcessingException ? ((HttpProcessingException) failure).getStatus() : 502);
                else
                    responseWriter.writeXmlResponse(serializeWikiDeck(fileName, WikiDeckFile.read(content, this::isCard)));
            } catch (WikiDeckFile.UnreadableDeckException e) {
                responseWriter.writeError(422);
            } catch (Exception e) {
                LOG.error("Error opening a wiki deck", e);
                responseWriter.writeError(500);
            }
        });
    }

    private boolean isCard(String blueprintId) {
        return _library.getSwccgoCardBlueprint(blueprintId) != null;
    }

    /** The deck as {@link #serializeDeck} writes any deck, plus what the player has to know about it. */
    private Document serializeWikiDeck(String fileName, WikiDeckFile file) throws ParserConfigurationException {
        SwccgDeck deck = new SwccgDeck(file.name != null ? file.name : WikiDeckFile.deckNameOf(fileName));
        file.cards.forEach(deck::addCard);
        file.cardsOutsideDeck.forEach(deck::addCardOutsideDeck);
        Document doc = serializeDeck(deck);
        Element root = doc.getDocumentElement();
        root.setAttribute("name", deck.getDeckName());
        setDay(root, file.date, file.format);
        appendLeftOut(root, "missingCard", file.missing);
        appendLeftOut(root, "unreadCard", file.notIdentified);
        appendLeftOut(root, "otherSideCard", file.otherSide);
        file.newerTexts.forEach((blueprintId, listed) -> {
            Element newer = doc.createElement("newerText");
            newer.setAttribute("title", GameUtils.getFullName(_library.getSwccgoCardBlueprint(blueprintId)));
            newer.setAttribute("listed", listed);
            root.appendChild(newer);
        });
        file.standIns.forEach((blueprintId, playedCards) -> {
            for (String played : playedCards) {
                Element standIn = doc.createElement("standIn");
                standIn.setAttribute("title", GameUtils.getDisplayTitle(_library.getSwccgoCardBlueprint(blueprintId)));
                standIn.setAttribute("played", played);
                root.appendChild(standIn);
            }
        });
        return doc;
    }

    private static void appendLeftOut(Element root, String tag, Map<String, Integer> cards) {
        cards.forEach((title, count) -> {
            Element card = root.getOwnerDocument().createElement(tag);
            card.setAttribute("title", title);
            card.setAttribute("count", String.valueOf(count));
            root.appendChild(card);
        });
    }

    private void deleteDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String deckName = getFormParameterSafely(postDecoder, "deckName");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            if (_extras != null)
                _extras.forget(resourceOwner, deckName);
            _deckDao.deleteDeckForPlayer(resourceOwner, deckName);

            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    /** Sets the tags of one of the player's own decks and answers with the tags as they were stored. */
    private void setDeckTags(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player resourceOwner = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            String deckName = getFormParameterSafely(postDecoder, "deckName");
            if (deckName == null || _deckDao.getDeckForPlayer(resourceOwner, deckName) == null)
                throw new HttpProcessingException(404);
            String tags = com.gempukku.swccgo.db.DeckTags.normalize(getFormParameterSafely(postDecoder, "tags"));
            _deckDao.setDeckTags(resourceOwner, deckName, tags);
            com.google.gson.JsonObject result = new com.google.gson.JsonObject();
            result.addProperty("tags", tags);
            responseWriter.writeJsonResponse(result.toString());
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void renameDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String deckName = getFormParameterSafely(postDecoder, "deckName");
            String oldDeckName = getFormParameterSafely(postDecoder, "oldDeckName");

            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            // Renaming never replaces another deck of the player
            if (deckName != null && !deckName.equals(oldDeckName))
                DeckSaveGuard.check(_deckDao.getDeckForPlayer(resourceOwner, deckName), true, null);

            SwccgDeck deck = _deckDao.renameDeck(resourceOwner, oldDeckName, deckName);
            if (deck == null)
                throw new HttpProcessingException(404);

            responseWriter.writeXmlResponse(serializeDeck(deck));
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void saveDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String deckName = getFormParameterSafely(postDecoder, "deckName");
            String contents = getFormParameterSafely(postDecoder, "deckContents");
            String collectionType = getFormParameterSafely(postDecoder, "collectionType");
            if (collectionType == null || collectionType.isEmpty())
                collectionType = "default";

            // #221: the join screen's deck editor asks for "save as new" (never overwrite) or an overwrite checked
            // against the revision it started from; other callers send neither and save as before.
            boolean createOnly = "true".equals(getFormParameterSafely(postDecoder, "createOnly"));
            String expectedRevision = getFormParameterSafely(postDecoder, "expectedRevision");

            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            SwccgDeck swccgDeck = _swccgoServer.createDeckWithValidate(deckName, contents);
            if (swccgDeck == null)
                throw new HttpProcessingException(400);

            if (createOnly || (expectedRevision != null && !expectedRevision.isEmpty()))
                DeckSaveGuard.check(_deckDao.getDeckForPlayer(resourceOwner, deckName), createOnly, expectedRevision);

            // #145 / #1514: any number of Defensive Shields may sit outside the deck; the Starting Effect's number
            // is applied in game, when the player picks the shields to stack under it.
            swccgDeck.setSourceCollection(collectionType);
            swccgDeck.setFormatIndex("|");
            keepVersion(resourceOwner, deckName, swccgDeck);
            _deckDao.saveDeckForPlayer(resourceOwner, deckName, swccgDeck);
            boolean extrasStored = storeExtras(resourceOwner, deckName, getFormParameterSafely(postDecoder, "maybe"), getFormParameterSafely(postDecoder, "notes"));

            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

            Document doc = documentBuilder.newDocument();
            Element deckElem = doc.createElement("ok");
            deckElem.setAttribute("revision", DeckSaveGuard.revisionOf(_deckDao.getDeckForPlayer(resourceOwner, deckName)));
            if (!extrasStored)
                deckElem.setAttribute("extras", "false");
            doc.appendChild(deckElem);

            responseWriter.writeXmlResponse(doc);
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void getDeckInHtml(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        String deckName = getQueryParameterSafely(queryDecoder, "deckName");
        Player resourceOwner = getResourceOwnerSafely(request, participantId);

        SwccgDeck deck = _deckDao.getDeckForPlayer(resourceOwner, deckName);

        if (deck == null)
            throw new HttpProcessingException(404);

        StringBuilder result = new StringBuilder();
        result.append("<html><body>");
        result.append("<h1>" + StringEscapeUtils.escapeHtml3(deck.getDeckName()) + "</h1>");

        DefaultCardCollection deckCards = new DefaultCardCollection();
        for (String card : deck.getCards())
            deckCards.addItem(_library.getBaseBlueprintId(card), 1);

        result.append("<br/>");
        result.append("<b>Deck:</b>");
        String category = "";
        for (CardCollection.Item item : _sortAndFilterCards.process("sort:cardCategory,name", deckCards.getAll().values(), _library, _formatLibrary, null)) {
            if (!_library.getSwccgoCardBlueprint(item.getBlueprintId()).getCardCategory().getHumanReadable().equals(category)) {
                category = _library.getSwccgoCardBlueprint(item.getBlueprintId()).getCardCategory().getHumanReadable();
                result.append("<br/>").append(category.toUpperCase()).append("<br/>");
            }

            result.append(item.getCount() + "x " + GameUtils.getFullName(_library.getSwccgoCardBlueprint(item.getBlueprintId())) + "<br/>");
        }

        result.append("</body></html>");

        responseWriter.writeHtmlResponse(result.toString());
    }


    /**
     * Converts the given XML document into a pleasantly formatted string
     * @param doc   XML Document
     * @return string
     */
    private String documentToString(Document doc) {

        String outputString = "";
        try {
            StringWriter sw = new StringWriter();
            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

            transformer.transform(new DOMSource(doc), new StreamResult(sw));
            outputString = sw.toString();

            outputString = outputString.replaceAll("\n", "\r\n");
        } catch (Exception ex) {
            outputString = "Error converting to string";
        }
        return outputString;
    }


    private void getDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        String deckName = getQueryParameterSafely(queryDecoder, "deckName");

        Player resourceOwner = getResourceOwnerSafely(request, participantId);

        SwccgDeck deck = _deckDao.getDeckForPlayer(resourceOwner, deckName);

        if (deck == null) {
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
            Document doc = documentBuilder.newDocument();
            Element deckElem = doc.createElement("deck");
            doc.appendChild(deckElem);

            responseWriter.writeXmlResponse(doc);
        } else {

            Document serializedDeck = serializeDeck(deck);
            /*
             * "pretty" output is used by deck downloads in the deck builder.
             * /gemp-swccg-server/deck?deckName=X&cacheBreaker=968804&pretty=true
             */
            String pretty = getQueryParameterSafely(queryDecoder, "pretty");
            // The deck builder asks for the Maybe pile and the notes. A download gets the Maybe pile and not the notes.
            // The join screen's editor gets the deck alone.
            if ("true".equals(getQueryParameterSafely(queryDecoder, "extras")))
                appendExtras(serializedDeck, resourceOwner, deckName);
            else if (pretty != null)
                appendMaybe(serializedDeck, resourceOwner, deckName);
            if (pretty != null) {
                String documentAsString = documentToString(serializedDeck);
                responseWriter.writeHtmlResponse(documentAsString);
            } else {
                responseWriter.writeXmlResponse(serializedDeck);
            }

        }
    }

    /**
     * The format at the deck's own size, when the deck fails only the format's default deck size and that size is
     * supported (#90); otherwise {@code null}.
     */
    private SwccgFormat sizedFormatForDeck(SwccgFormat format, SwccgDeck deck, DeckInvalidException failure) {
        if (failure.getMessage() == null || !failure.getMessage().contains("validate-deck-size"))
            return null;
        int size = deck.getCards().size();
        if (!DeckSize.isSupported(format, size))
            return null;
        SwccgFormat sized = _formatLibrary.getFormat(DeckSize.code(format.getBaseCode(), size));
        if (sized == null || !sized.isDeckSizeChosen())
            return null;
        try {
            sized.validateDeck(deck);
            return sized;
        } catch (DeckInvalidException exp) {
            return null;
        }
    }

    private void listDecks(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        Player resourceOwner = getResourceOwnerSafely(request, participantId);
        String format = getQueryParameterSafely(queryDecoder, "format");
        String collection = getQueryParameterSafely(queryDecoder, "collection");
        boolean anySize = Boolean.parseBoolean(getQueryParameterSafely(queryDecoder, "anySize"))
                && getQueryParameterSafely(queryDecoder, "tableId") == null
                && getQueryParameterSafely(queryDecoder, "eventId") == null;
        writeFilteredDeckList(resourceOwner, format, collection, true, resourceOwner, anySize,
                deckPickerSetup(queryDecoder, format), "true".equals(getQueryParameterSafely(queryDecoder, "withIllegal")), responseWriter);
    }

    private void listLibraryDecks(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        Player requestingPlayer = null;
        try {
            requestingPlayer = getResourceOwnerSafely(request, participantId);
        } catch (HttpProcessingException ignored) {
        }
        String format = getQueryParameterSafely(queryDecoder, "format");
        String collection = getQueryParameterSafely(queryDecoder, "collection");
        boolean anySize = Boolean.parseBoolean(getQueryParameterSafely(queryDecoder, "anySize"))
                && getQueryParameterSafely(queryDecoder, "tableId") == null
                && getQueryParameterSafely(queryDecoder, "eventId") == null;
        writeFilteredDeckList(getLibrarian(), format, collection, false, requestingPlayer, anySize,
                deckPickerSetup(queryDecoder, format), false, responseWriter);
    }

    private GameSetup deckPickerSetup(QueryStringDecoder query, String formatCode) throws HttpProcessingException {
        String tableId = getQueryParameterSafely(query, "tableId");
        String eventId = getQueryParameterSafely(query, "eventId");
        if (tableId != null && eventId != null)
            throw new HttpProcessingException(400);
        if (tableId != null || eventId != null) {
            GameSetup authoritative = _hallServer != null ? _hallServer.getDeckPickerSetup(tableId, eventId) : null;
            if (authoritative == null)
                throw new HttpProcessingException(404);
            return authoritative;
        }
        Map<String, String> options = HallRequestHandler.parseGameOptions(getQueryParameterSafely(query, "gameOptions"));
        if (options.isEmpty())
            return null;
        SwccgFormat format = _formatLibrary.getFormat(formatCode);
        if (format == null)
            throw new HttpProcessingException(400);
        if (format.isDeckSizeChosen())
            options.putIfAbsent(GameOptions.DECK_SIZE, String.valueOf(format.getRequiredDeckSize()));
        try {
            return GameSetup.of(_formatLibrary.getFormat(format.getBaseCode()), options, GameOption.Scope.CASUAL);
        } catch (IllegalArgumentException e) {
            throw new HttpProcessingException(400);
        }
    }

    /**
     * @param anySize also list decks that are legal in the format only at another deck size it allows (#120); they
     *                carry a {@code deckSize} attribute so the setup form can pick that size
     * @param withIllegal also list the decks that can't be played here; they carry a {@code reason} attribute
     */
    private void writeFilteredDeckList(Player deckOwner, String format, String collection, boolean persistIndex,
            Player requestingPlayer, boolean anySize, GameSetup pickerSetup, boolean withIllegal, ResponseWriter responseWriter) throws Exception {
        List<ListedDeck> listed = new ArrayList<ListedDeck>();
        SwccgFormat listedFormat = pickerSetup != null ? _formatLibrary.effectiveFormat(pickerSetup)
                : format == null || format.isEmpty() ? null : _formatLibrary.getFormat(format);
        boolean listOtherSizes = anySize && listedFormat != null && !listedFormat.isDeckSizeChosen();

        boolean includePlaytesting = requestingPlayer != null
                && (requestingPlayer.hasType(Player.Type.ADMIN) || requestingPlayer.hasType(Player.Type.PLAYTESTER));
        if (listedFormat != null) {
            SwccgFormat requestedFormat = listedFormat;
            if (requestedFormat != null && requestedFormat.isPlaytesting() && !includePlaytesting) {
                writeDeckListXml(listed, responseWriter);
                return;
            }
        }

        boolean leagueCollection = !DeckFormatIndex.isConstructedCollection(collection);
        if (leagueCollection && !persistIndex) {
            writeDeckListXml(listed, responseWriter);
            return;
        }

        CardCollection leagueCards = null;
        if (leagueCollection) {
            leagueCards = _collectionManager.getPlayerCollection(deckOwner, collection);
        }

        List<SwccgDeck> decks = _deckDao.getAllDecksForPlayer(deckOwner);
        for (SwccgDeck deck : decks) {
            if (deck == null)
                continue;
            ListedDeck entry = new ListedDeck(deck, deck.getSide(_library));
            if (pickerSetup != null || (format != null && !format.isEmpty())) {
                if (pickerSetup != null) {
                    Integer matchingSize = pickerDeckSize(listedFormat, pickerSetup, deck, listOtherSizes);
                    if (matchingSize == null)
                        entry.reason = withIllegal ? notLegalReason(listedFormat, deck) : "";
                    else if (matchingSize > 0)
                        entry.otherSize = matchingSize;
                } else {
                    ensureDeckIndex(deckOwner, deck, true, format);
                    if (!DeckFormatIndex.isFreshPass(deck.getFormatIndex(), format, _formatLibrary.stampFor(format))) {
                        String sizedCode = listOtherSizes ? otherSizeCode(listedFormat, deck) : null;
                        if (sizedCode != null)
                            ensureDeckIndex(deckOwner, deck, true, sizedCode);
                        if (sizedCode != null && DeckFormatIndex.isFreshPass(deck.getFormatIndex(), sizedCode, _formatLibrary.stampFor(sizedCode)))
                            entry.otherSize = deck.getCards().size();
                        else
                            entry.reason = withIllegal ? notLegalReason(listedFormat, deck) : "";
                    }
                }
            }
            if (entry.reason == null
                    && !collectionAllowsDeck(deck, collection, leagueCards, persistIndex && pickerSetup == null, deckOwner))
                entry.reason = "Not all of its cards are among your cards for this event.";
            if (entry.reason == null || withIllegal)
                listed.add(entry);
        }

        writeDeckListXml(listed, responseWriter);
    }

    private static class ListedDeck {
        final SwccgDeck deck;
        final Side side;
        int otherSize;      // legal only at this deck size
        String reason;      // why it can't be played here

        ListedDeck(SwccgDeck deck, Side side) {
            this.deck = deck;
            this.side = side;
        }
    }

    /** The Deck Validation's own words for why a deck is not legal, without their markup. */
    private static String notLegalReason(SwccgFormat format, SwccgDeck deck) {
        try {
            if (format != null)
                format.validateDeck(deck);
        } catch (DeckInvalidException exp) {
            String reason = exp.getMessage() == null ? "" : StringEscapeUtils.unescapeHtml4(exp.getMessage().replaceAll("<[^>]*>", "")).trim();
            if (!reason.isEmpty())
                return reason.length() > 300 ? reason.substring(0, 299) + "…" : reason;
        }
        return "Not legal here.";
    }

    /** Zero means the selected setup; a positive number labels another legal casual deck size. No index is written. */
    private Integer pickerDeckSize(SwccgFormat format, GameSetup setup, SwccgDeck deck, boolean otherSizes) {
        try {
            format.validateDeck(deck);
            return 0;
        } catch (DeckInvalidException e) {
            if (!otherSizes || otherSizeCode(format, deck) == null)
                return null;
            try {
                _formatLibrary.effectiveFormat(setup.with(GameOptions.DECK_SIZE,
                        String.valueOf(deck.getCards().size()))).validateDeck(deck);
                return deck.getCards().size();
            } catch (DeckInvalidException invalid) {
                return null;
            }
        }
    }

    private String otherSizeCode(SwccgFormat format, SwccgDeck deck) {
        return _formatLibrary.otherSizeCode(format, deck.getCards().size());
    }

    private void ensureDeckIndex(Player owner, SwccgDeck deck, boolean persist, String formatCode) {
        SwccgFormat format = _formatLibrary.getFormat(formatCode);
        String stamp = _formatLibrary.stampFor(formatCode);
        if (format == null || stamp == null)
            return;
        if (!DeckFormatIndex.needsCheck(deck.getFormatIndex(), formatCode, stamp))
            return;
        DeckFormatIndex.evaluateAndIndex(deck, format, stamp);
        if (persist) {
            _deckDao.updateDeckIndex(owner, deck.getDeckName(), deck.getFormatIndex(), deck.getSourceCollection());
        }
    }

    private boolean collectionAllowsDeck(SwccgDeck deck, String collection, CardCollection leagueCards,
            boolean persistTag, Player owner) {
        if (DeckFormatIndex.isConstructedCollection(collection))
            return true;
        String source = deck.getSourceCollection();
        if (collection.equals(source))
            return true;
        if (!DeckFormatIndex.isConstructedCollection(source))
            return false;
        if (leagueCards == null || !DeckFormatIndex.deckOwnedInCollection(deck, leagueCards))
            return false;
        if (persistTag) {
            deck.setSourceCollection(collection);
            _deckDao.updateDeckIndex(owner, deck.getDeckName(), deck.getFormatIndex(), collection);
        }
        return true;
    }

    private void writeDeckListXml(List<ListedDeck> decks, ResponseWriter responseWriter) throws ParserConfigurationException {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element decksElem = doc.createElement("decks");
        decks.sort(Comparator.comparing((ListedDeck entry) -> entry.deck.getDeckName()));
        appendDeckElements(doc, decksElem, "darkDeck", decks, side -> side == Side.DARK);
        appendDeckElements(doc, decksElem, "lightDeck", decks, side -> side == Side.LIGHT);
        appendDeckElements(doc, decksElem, "otherDeck", decks, side -> side != Side.DARK && side != Side.LIGHT);
        doc.appendChild(decksElem);
        responseWriter.writeXmlResponse(doc);
    }

    private void appendDeckElements(Document doc, Element decksElem, String tag, List<ListedDeck> decks,
            java.util.function.Predicate<Side> onSide) {
        for (ListedDeck entry : decks) {
            if (!onSide.test(entry.side))
                continue;
            Element deckElem = doc.createElement(tag);
            if (entry.otherSize > 0)
                deckElem.setAttribute("deckSize", String.valueOf(entry.otherSize));
            if (entry.reason != null)
                deckElem.setAttribute("reason", entry.reason);
            if (entry.deck.getTags() != null && !entry.deck.getTags().isEmpty())
                deckElem.setAttribute("tags", entry.deck.getTags());
            if (entry.deck.getModified() > 0)
                deckElem.setAttribute("modified", String.valueOf(entry.deck.getModified()));
            deckElem.appendChild(doc.createTextNode(entry.deck.getDeckName()));
            decksElem.appendChild(deckElem);
        }
    }

    private void getLibraryDeckInHtml(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String deckName = getQueryParameterSafely(queryDecoder, "deckName");
        Player resourceOwner = getLibrarian();

        SwccgDeck deck = _deckDao.getDeckForPlayer(resourceOwner, deckName);

        if (deck == null)
            throw new HttpProcessingException(404);

        StringBuilder result = new StringBuilder();
        result.append("<html><body>");
        result.append("<h1>" + StringEscapeUtils.escapeHtml3(deck.getDeckName()) + "</h1>");

        DefaultCardCollection deckCards = new DefaultCardCollection();
        for (String card : deck.getCards())
            deckCards.addItem(_library.getBaseBlueprintId(card), 1);

        result.append("<br/>");
        result.append("<b>Deck:</b><br/>");
        for (CardCollection.Item item : _sortAndFilterCards.process("sort:cardCategory,name", deckCards.getAll().values(), _library, _formatLibrary, null))
            result.append(item.getCount() + "x " + GameUtils.getFullName(_library.getSwccgoCardBlueprint(item.getBlueprintId())) + "<br/>");

        result.append("</body></html>");

        responseWriter.writeHtmlResponse(result.toString());
    }

    private void getLibraryDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String deckName = getQueryParameterSafely(queryDecoder, "deckName");

        Player resourceOwner = getLibrarian();

        SwccgDeck deck = _deckDao.getDeckForPlayer(resourceOwner, deckName);

        if (deck == null) {
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
            Document doc = documentBuilder.newDocument();
            Element deckElem = doc.createElement("deck");
            doc.appendChild(deckElem);

            responseWriter.writeXmlResponse(doc);
        } else {
            responseWriter.writeXmlResponse(serializeDeck(deck));
        }
    }

    private Document serializeDeck(SwccgDeck deck) throws ParserConfigurationException {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

        Document doc = documentBuilder.newDocument();
        Element deckElem = doc.createElement("deck");
        deckElem.setAttribute("revision", DeckSaveGuard.revisionOf(deck));
        doc.appendChild(deckElem);

        appendCards(doc, "card", deck.getCards());
        appendCards(doc, "cardOutsideDeck", deck.getCardsOutsideDeck());

        return doc;
    }

    private void appendCards(Document doc, String tag, List<String> blueprintIds) {
        for (CardItem cardItem : _sortAndFilterCards.process("sort:cardCategory,name", createCardItems(blueprintIds), _library, _formatLibrary, null)) {
            Element card = doc.createElement(tag);
            card.setAttribute("blueprintId", cardItem.getBlueprintId());
            SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(cardItem.getBlueprintId());
            if (blueprint != null) {
                if (blueprint.getTitle() != null) {
                    card.setAttribute("title", GameUtils.getDisplayTitle(blueprint));
                }
                if (blueprint.getTestingText() != null) {
                    card.setAttribute("testingText", GameUtils.convertTestingText(blueprint.getTestingText()));
                }
                SwccgCardBlueprint backSideBlueprint = _library.getSwccgoCardBlueprintBack(cardItem.getBlueprintId());
                if (backSideBlueprint != null) {
                    if (backSideBlueprint.getTestingText() != null) {
                        card.setAttribute("backSideTestingText", GameUtils.convertTestingText(backSideBlueprint.getTestingText()));
                    }
                }
                // Add horizontal attribute
                card.setAttribute("horizontal", String.valueOf(blueprint.isHorizontal()));
            }
            doc.getDocumentElement().appendChild(card);
        }
    }

    /** The version before this save is a convenience: when it can't be kept, the deck is saved all the same. */
    private void keepVersion(Player owner, String deckName, SwccgDeck deck) {
        if (_extras == null)
            return;
        try {
            _extras.keepVersion(owner, deckName, DeckSerialization.buildContentsFromDeck(deck));
        } catch (RuntimeException exp) {
            LOG.error("Unable to keep the version of a deck before a save", exp);
        }
    }

    /** False when the deck builder sent a Maybe pile or notes that could not be stored; the deck itself is saved by then. */
    private boolean storeExtras(Player owner, String deckName, String maybe, String notes) {
        if (maybe == null && notes == null)
            return true;
        try {
            return _extras != null && _extras.store(owner, deckName, maybe == null ? null : knownCards(maybe), notes == null ? null : cleanNotes(notes));
        } catch (RuntimeException exp) {
            LOG.error("Unable to store the Maybe pile and notes of a deck", exp);
            return false;
        }
    }

    private String knownCards(String ids) {
        SwccgDeck pile = _swccgoServer.createDeckWithValidate("maybe", Arrays.stream(ids.split("[,|]"))
                .filter(id -> id.matches("\\d{1,5}_\\d{1,5}[A-Za-z]{0,4}[*^~]*")).collect(java.util.stream.Collectors.joining(",")));
        return pile == null ? "" : String.join(",", pile.getCards().subList(0, Math.min(MAYBE_CARDS, pile.getCards().size())));
    }

    /** Line ends as one character, no other control characters and no halves of a character (the answer is XML), and not too long. */
    static String cleanNotes(String notes) {
        String clean = notes.replace("\r\n", "\n").replace('\r', '\n').replaceAll("[\\p{Cc}&&[^\n\t]]|[\\x{FFFE}\\x{FFFF}]", "").stripTrailing();
        if (clean.length() > NOTES_LENGTH)
            clean = clean.substring(0, NOTES_LENGTH);
        return clean.replaceAll("\\p{Cs}", "");
    }

    private void appendExtras(Document doc, Player owner, String deckName) {
        if (_extras == null)
            return;
        DeckExtrasDAO.Extras extras = _extras.get(owner, deckName);
        appendMaybeCards(doc, extras);
        if (!extras.notes().isEmpty()) {
            Element notes = doc.createElement("notes");
            notes.setTextContent(extras.notes());
            doc.getDocumentElement().appendChild(notes);
        }
    }

    /** The Maybe pile of a download. Notes stay off the file. */
    private void appendMaybe(Document doc, Player owner, String deckName) {
        if (_extras == null)
            return;
        appendMaybeCards(doc, _extras.get(owner, deckName));
    }

    private void appendMaybeCards(Document doc, DeckExtrasDAO.Extras extras) {
        if (!extras.maybe().isEmpty())
            appendCards(doc, "maybeCard", _swccgoServer.createDeckWithValidate("maybe", extras.maybe()).getCards());
    }

    private static String asked(QueryStringDecoder query, String name) {
        List<String> values = query.parameters().get(name);
        String value = values == null || values.isEmpty() ? "" : values.get(0).strip();
        return value.isEmpty() ? null : value.length() <= 255 ? value : value.substring(0, 255);
    }

    /** For the previews of links; {@code null} where the server has none. */
    DeckFinder deckFinder() {
        return _finder;
    }

    private DeckFinder finder() throws HttpProcessingException {
        if (_finder == null)
            throw new HttpProcessingException(404);
        return _finder;
    }

    private void findDecks(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        DeckFinder finder = finder();
        Player player = getLoggedUser(request) == null && !"true".equals(asked(query, "mine")) ? null : getResourceOwnerSafely(request, asked(query, "participantId"));
        String side = asked(query, "side"), year = asked(query, "year"), from = asked(query, "from"), formatCode = asked(query, "format");
        if (side != null && !side.equals("DARK") && !side.equals("LIGHT") || year != null && !year.matches("\\d{4}") || from != null && !from.matches("\\d{1,6}"))
            throw new HttpProcessingException(400);
        SwccgFormat format = formatCode == null ? null : _formatLibrary.getFormat(formatCode);
        if (format != null && format.isPlaytesting() && ((player == null || !player.hasType(Player.Type.ADMIN) && !player.hasType(Player.Type.PLAYTESTER))))
            throw new HttpProcessingException(404);
        boolean mine = "true".equals(asked(query, "mine"));
        List<DeckFinder.Found> own = mine ? finder.own(_deckDao.getAllDecksForPlayer(player), DeckFinder.MINE) : List.of();
        Player librarian = format == null ? null : getLibrarian();
        DeckFinder.Answer answer = finder.find(new DeckFinder.Question(asked(query, "kind"), year == null ? null : Integer.valueOf(year), asked(query, "event"), asked(query, "player"),
                side == null ? null : Side.valueOf(side), asked(query, "start"), format == null ? formatCode : format.getCode(), asked(query, "card"), asked(query, "words"), asked(query, "type")), own,
                deck -> format != null && isLegal(deck.kind().equals(DeckFinder.MINE) ? player : librarian, deck.deck(), format.getCode()));

        JSONObject json = new JSONObject(true);
        // One list in full, for somebody who opens it
        String list = asked(query, "list");
        if (list != null && answer.choices().containsKey(list)) {
            json.put("choices", choicesJson(answer.choices().get(list), list.equals("player")));
            responseWriter.writeJsonResponse(json.toString());
            return;
        }
        json.put("count", answer.decks().size());
        // Only a player may have the server fetch a deck file of the wiki
        json.put("member", getLoggedUser(request) != null);
        JSONArray decks = new JSONArray();
        answer.decks().stream().skip(from == null ? 0 : Integer.parseInt(from)).limit(FOUND_AT_ONCE).forEach(deck -> decks.add(foundJson(deck)));
        json.put("decks", decks);
        JSONObject choices = new JSONObject(true), more = new JSONObject(true);
        answer.choices().forEach((name, all) -> {
            // Thousands of players are too much to send with every search: the ones with the most decks, until the list is opened
            choices.put(name, choicesJson(mostUsed(all), name.equals("player")));
            if (all.size() > CHOICES_AT_ONCE)
                more.put(name, all.size());
        });
        choices.put("card", choicesJson(answer.cards(), false));
        // Every format, without a number: for a deck that was not played in an event it means where it is legal now
        boolean playtester = player != null && (player.hasType(Player.Type.ADMIN) || player.hasType(Player.Type.PLAYTESTER));
        List<DeckFinder.Choice> formats = new ArrayList<>(_formatLibrary.getAllFormats().entrySet().stream().filter(one -> playtester || !one.getValue().isPlaytesting())
                .map(one -> new DeckFinder.Choice(one.getKey(), one.getValue().getName(), 0)).toList());
        finder.all().stream().map(DeckFinder.Found::format).filter(Objects::nonNull).distinct().filter(name -> _formatLibrary.getFormat(name) == null).sorted()
                .forEach(name -> formats.add(new DeckFinder.Choice(name, name, 0)));
        choices.put("format", choicesJson(formats, false));
        json.put("choices", choices);
        json.put("more", more);
        responseWriter.writeJsonResponse(json.toString());
    }

    private static List<DeckFinder.Choice> mostUsed(List<DeckFinder.Choice> all) {
        if (all.size() <= CHOICES_AT_ONCE)
            return all;
        Set<DeckFinder.Choice> most = new HashSet<>(all.stream().sorted(Comparator.comparingInt(DeckFinder.Choice::count).reversed()).limit(CHOICES_AT_ONCE).toList());
        return all.stream().filter(most::contains).toList();
    }

    private boolean isLegal(Player owner, SwccgDeck deck, String format) {
        ensureDeckIndex(owner, deck, true, format);
        return DeckFormatIndex.isFreshPass(deck.getFormatIndex(), format, _formatLibrary.stampFor(format));
    }

    private static JSONArray choicesJson(List<DeckFinder.Choice> choices, boolean players) {
        JSONArray list = new JSONArray();
        for (DeckFinder.Choice choice : choices) {
            JSONObject one = new JSONObject(true);
            one.put("value", choice.value());
            one.put("label", players ? PlayerNames.forDisplay(choice.label()) : choice.label());
            one.put("count", choice.count());
            list.add(one);
        }
        return list;
    }

    private JSONObject foundJson(DeckFinder.Found deck) {
        JSONObject json = new JSONObject(true);
        json.put("id", deck.id());
        json.put("link", deck.link());
        json.put("kind", deck.kind());
        json.put("name", deck.name());
        json.put("player", deck.player() == null ? null : PlayerNames.forDisplay(deck.player()));
        json.put("event", deck.event());
        // The number of an event on this server, which has a page (event.html); an event of the wiki has none
        json.put("eventId", deck.kind().equals(DeckFinder.TOURNAMENT) || deck.kind().equals(DeckFinder.LEAGUE) ? deck.eventId() : null);
        json.put("stage", deck.stage());
        SwccgFormat format = deck.format() == null ? null : _formatLibrary.getFormat(deck.format());
        json.put("format", deck.formatName() != null ? deck.formatName() : format == null ? deck.format() : format.getName());
        json.put("time", deck.time() == 0 ? null : deck.time());
        json.put("date", deck.date());
        json.put("wins", deck.wins());
        json.put("finish", deck.finish());
        json.put("whole", deck.whole());
        json.put("page", deck.source().page());
        // Its cards are here: it is opened as any other deck, also by a visitor
        json.put("ready", deck.source().ready());
        json.put("file", deck.source().file() != null && WikiDeckFile.isValidName(deck.source().file()) ? deck.source().file() : null);
        json.put("side", deck.side() == null ? null : deck.side().name());
        json.put("start", deck.start());
        json.put("cards", deck.size());
        return json;
    }

    private void aboutDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        String id = asked(new QueryStringDecoder(request.uri()), "id");
        DeckFinder.Found deck = id == null ? null : finder().byId(id);
        if (deck == null)
            throw new HttpProcessingException(404);
        JSONObject json = new JSONObject(true);
        json.put("member", getLoggedUser(request) != null);
        json.put("deck", foundJson(deck));
        responseWriter.writeJsonResponse(json.toString());
    }

    private void getFoundDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        if ("true".equals(asked(query, "open")))
            getResourceOwnerSafely(request, asked(query, "participantId"));
        String id = asked(query, "id");
        DeckFinder.Found deck = id == null ? null : finder().byId(id);
        if (deck == null || !deck.source().ready() && "true".equals(asked(query, "open")))
            throw new HttpProcessingException(404);
        WikiDeckFile known = deck.source().page() == null ? null : deck.source().opened();
        if (known != null) {
            Document cards = serializeWikiDeck(deck.name() + ".txt", known);
            cards.getDocumentElement().setAttribute("name", deck.name());
            responseWriter.writeXmlResponse(cards);
            return;
        }
        Document doc = serializeDeck(deck.source().page() == null ? deck.deck() : new SwccgDeck(deck.name()));
        Element root = doc.getDocumentElement();
        root.setAttribute("name", deck.name());
        if (!deck.kind().equals(DeckFinder.SAMPLE))
            setDay(root, DatedShields.dateOf(deck), deck.format());
        // A deck of the wiki that the catalogue has no cards of is opened from its file (/deck/wiki); here is what the page lists
        for (DeckFinder.Line line : deck.source().lines()) {
            Element listed = doc.createElement(line.outside() ? "listedOutside" : "listed");
            listed.setAttribute("title", line.title());
            listed.setAttribute("count", String.valueOf(line.count()));
            if (line.page() != null)
                listed.setAttribute("page", line.page());
            root.appendChild(listed);
        }
        responseWriter.writeXmlResponse(doc);
    }

    /** For a deck that was played or published once: when, and in which format, as far as it is known. */
    private static void setDay(Element deck, String date, String format) {
        deck.setAttribute("ofADay", "true");
        if (date != null)
            deck.setAttribute("date", date);
        if (format != null)
            deck.setAttribute("format", format);
    }

    private void getSimilarDecks(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        DeckFinder.Found deck;
        if (request.method() == HttpMethod.GET) {
            String id = asked(new QueryStringDecoder(request.uri()), "id");
            deck = id == null ? null : finder().byId(id);
            if (deck == null)
                throw new HttpProcessingException(404);
        } else {
            HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
            try {
                getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
                String contents = getFormParameterSafely(postDecoder, "deckContents");
                SwccgDeck cards = contents == null ? null : _swccgoServer.createDeckWithValidate("", contents);
                if (cards == null)
                    throw new HttpProcessingException(400);
                deck = finder().own(List.of(cards), DeckFinder.MINE).get(0);
            } finally {
                postDecoder.destroy();
            }
        }
        JSONObject json = new JSONObject(true);
        json.put("side", deck.side() == null ? null : deck.side().name());
        json.put("cards", deck.size());
        JSONArray decks = new JSONArray();
        for (DeckFinder.Similar similar : finder().similar(deck, SIMILAR_DECKS)) {
            JSONObject one = foundJson(similar.deck());
            one.put("shared", similar.shared());
            JSONArray more = new JSONArray();
            for (DeckFinder.Extra card : similar.more()) {
                JSONObject extra = new JSONObject(true);
                extra.put("title", card.title());
                extra.put("count", card.count());
                more.add(extra);
            }
            one.put("more", more);
            decks.add(one);
        }
        json.put("decks", decks);
        responseWriter.writeJsonResponse(json.toString());
    }

    private void searchOwnDecks(HttpRequest request, boolean saved, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            String filter = getFormParameterSafely(postDecoder, "filter");
            if (!OwnDeckSearch.isWords(filter))
                throw new HttpProcessingException(400);
            OwnDeckSearch search = new OwnDeckSearch(_library);
            JSONObject json = new JSONObject(true);
            if (saved) {
                String version = getFormParameterSafely(postDecoder, "version");
                OwnDeckSearch.Answer answer = search.find(filter, version == null || version.isEmpty() ? null : version, _deckDao.getAllDecksForPlayer(player));
                JSONArray decks = new JSONArray(), versions = new JSONArray();
                for (OwnDeckSearch.Hit hit : answer.decks()) {
                    JSONObject one = new JSONObject(true);
                    one.put("name", hit.deck());
                    one.put("inDeck", hit.inDeck());
                    one.put("outside", hit.outside());
                    one.put("cards", hit.cards());
                    decks.add(one);
                }
                for (OwnDeckSearch.Version choice : answer.versions()) {
                    JSONObject one = new JSONObject(true);
                    one.put("value", choice.value());
                    one.put("label", choice.label());
                    one.put("decks", choice.decks());
                    versions.add(one);
                }
                json.put("decks", decks);
                json.put("version", answer.version());
                json.put("versions", versions);
            } else {
                String contents = getFormParameterSafely(postDecoder, "deckContents");
                SwccgDeck deck = contents == null ? null : _swccgoServer.createDeckWithValidate("", contents);
                if (deck == null)
                    throw new HttpProcessingException(400);
                List<String> cards = new ArrayList<>(deck.getCards());
                cards.addAll(deck.getCardsOutsideDeck());
                json.put("cards", search.matching(filter, cards));
            }
            responseWriter.writeJsonResponse(json.toString());
        } finally {
            postDecoder.destroy();
        }
    }

    /** A format for this player, or {@code null}. */
    private SwccgFormat formatFor(Player player, String code) {
        SwccgFormat format = code == null ? null : _formatLibrary.getFormat(code);
        return format == null || format.isPlaytesting() && !player.hasType(Player.Type.ADMIN) && !player.hasType(Player.Type.PLAYTESTER) ? null : format;
    }

    private JSONObject shieldsJson(DatedShields.Answer answer) {
        JSONObject json = new JSONObject(true);
        json.put("problem", answer.problem());
        json.put("day", answer.day());
        JSONArray cards = new JSONArray();
        for (String id : answer.cards()) {
            JSONObject card = new JSONObject(true);
            card.put("id", id);
            card.put("title", GameUtils.getFullName(_library.getSwccgoCardBlueprint(id)));
            cards.add(card);
        }
        json.put("cards", cards);
        json.put("unsure", answer.unsure());
        return json;
    }

    private void getDatedShields(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            String contents = getFormParameterSafely(postDecoder, "deckContents"), date = getFormParameterSafely(postDecoder, "date");
            SwccgDeck deck = contents == null ? null : _swccgoServer.createDeckWithValidate("", contents);
            if (deck == null)
                throw new HttpProcessingException(400);
            SwccgFormat format = formatFor(player, getFormParameterSafely(postDecoder, "format"));
            JSONObject json = shieldsJson(DatedShields.of(_library, format, date == null || date.isBlank() ? null : date.strip(), deck.getSide(_library), allCards(deck)));
            json.put("format", format == null ? null : format.getName());
            responseWriter.writeJsonResponse(json.toString());
        } finally {
            postDecoder.destroy();
        }
    }

    private static List<String> allCards(SwccgDeck deck) {
        List<String> cards = new ArrayList<>(deck.getCards());
        cards.addAll(deck.getCardsOutsideDeck());
        return cards;
    }

    /** For a found deck, by its own day and format. */
    private DatedShields.Answer shieldsOf(Player player, DeckMatch.Playable deck) {
        return DatedShields.of(_library, formatFor(player, deck.deck().format()), DatedShields.dateOf(deck.deck()), deck.deck().side(), allCards(deck.cards()));
    }

    private void lookToPlay(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        Player player = getResourceOwnerSafely(request, asked(query, "participantId"));
        DeckMatch match = new DeckMatch(finder(), _formatLibrary);
        DeckMatch.Playable deck = match.look(asked(query, "id"));
        if (deck == null)
            throw new HttpProcessingException(404);
        JSONObject json = new JSONObject(true);
        json.put("problem", deck.problem());
        json.put("standIns", deck.standIns());
        // A sample deck is of no day
        if (deck.problem() == null && !deck.deck().kind().equals(DeckFinder.SAMPLE))
            json.put("shields", shieldsJson(shieldsOf(player, deck)));
        json.put("bots", _hallServer != null && _hallServer.aiTablesEnabled());
        JSONArray others = new JSONArray();
        if (deck.problem() == null)
            for (DeckMatch.Opponent opponent : match.opponents(deck, asked(query, "words"), OPPONENTS)) {
                JSONObject one = foundJson(opponent.deck().deck());
                one.put("same", opponent.same());
                one.put("standIns", opponent.deck().standIns());
                others.add(one);
            }
        json.put("others", others);
        responseWriter.writeJsonResponse(json.toString());
    }

    private void playFoundDeck(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            String against = getFormParameterSafely(postDecoder, "against"), friend = getFormParameterSafely(postDecoder, "friend"), aiSkill = getFormParameterSafely(postDecoder, "aiSkill");
            if (_hallServer == null || !"bot".equals(against) && !"person".equals(against))
                throw new HttpProcessingException(400);
            boolean bot = against.equals("bot"), invited = !bot && friend != null && !friend.isBlank();
            DeckMatch match = new DeckMatch(finder(), _formatLibrary);
            DeckMatch.Playable deck = match.look(getFormParameterSafely(postDecoder, "id")), other = match.look(getFormParameterSafely(postDecoder, "other"));
            if (deck == null || other == null)
                throw new HttpProcessingException(404);
            JSONObject json = new JSONObject(true);
            if ("true".equals(getFormParameterSafely(postDecoder, "shields"))) {
                if (deck.problem() == null)
                    deck = match.with(deck, shieldsOf(player, deck).cards());
                if (other.problem() == null)
                    other = match.with(other, shieldsOf(player, other).cards());
            }
            String format = deck.problem() != null || other.problem() != null ? null : match.format(deck, other);
            if (deck.problem() != null || other.problem() != null)
                json.put("problem", deck.problem() != null ? deck.problem() : "The other deck: " + other.problem());
            else if (deck.deck().side() == other.deck().side())
                json.put("problem", "Choose a deck of the other side.");
            else if (format == null)
                json.put("problem", "There is no format in which both decks may be played. Choose another deck for the other side.");
            else if (bot && !_hallServer.aiTablesEnabled())
                json.put("problem", "Games against the computer are switched off right now.");
            else
                try {
                    var table = _hallServer.createTableWithDecks(format, player, deck.cards(), other.cards(), !bot ? null : aiSkill == null ? "" : aiSkill,
                            invited ? new TableAccess(true, friend, TableAccess.Watch.ANYONE, null) : TableAccess.OPEN);
                    if (bot)
                        json.put("gameId", table.getStartedGameId());
                    json.put("format", table.getSwccgoFormat().getName());
                } catch (HallException exp) {
                    json.put("problem", exp.getMessage());
                }
            responseWriter.writeJsonResponse(json.toString());
        } finally {
            postDecoder.destroy();
        }
    }

    private void getPlayedCards(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        String start = asked(query, "start"), year = asked(query, "year");
        if (start == null || year != null && !year.matches("\\d{4}"))
            throw new HttpProcessingException(400);
        List<DeckFinder.Found> decks = finder().startingWith(start, year == null ? null : Integer.valueOf(year));
        JSONObject json = new JSONObject(true);
        json.put("decks", decks.size());
        List<Integer> years = decks.stream().map(DeckFinder.Found::year).filter(Objects::nonNull).sorted().toList();
        json.put("from", years.isEmpty() ? null : years.get(0));
        json.put("to", years.isEmpty() ? null : years.get(years.size() - 1));
        JSONArray cards = new JSONArray();
        for (DeckFinder.Played card : finder().played(decks, PLAYED_CARDS)) {
            JSONObject one = new JSONObject(true);
            one.put("title", card.title());
            one.put("id", card.id());
            one.put("decks", card.decks());
            one.put("horizontal", _library.getSwccgoCardBlueprint(card.id()).isHorizontal());
            cards.add(one);
        }
        json.put("cards", cards);
        responseWriter.writeJsonResponse(json.toString());
    }

    private void listVersions(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        Player owner = getResourceOwnerSafely(request, getQueryParameterSafely(query, "participantId"));
        String deckName = getQueryParameterSafely(query, "deckName");
        JSONArray versions = new JSONArray();
        boolean available = _extras != null && _extras.isAvailable();
        if (available && deckName != null)
            for (DeckExtrasDAO.Version version : _extras.versions(owner, deckName)) {
                JSONObject json = new JSONObject(true);
                json.put("id", version.id());
                json.put("saved", version.saved());
                json.put("replaced", version.replaced());
                json.put("contents", DeckSerialization.buildContentsFromDeck(_swccgoServer.createDeckWithValidate(deckName, version.contents())));
                versions.add(json);
            }
        JSONObject answer = new JSONObject(true);
        answer.put("available", available);
        answer.put("versions", versions);
        responseWriter.writeJsonResponse(answer.toString());
    }

    private void getVersion(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        Player owner = getResourceOwnerSafely(request, getQueryParameterSafely(query, "participantId"));
        String deckName = getQueryParameterSafely(query, "deckName"), id = getQueryParameterSafely(query, "id");
        if (_extras != null && deckName != null)
            for (DeckExtrasDAO.Version version : _extras.versions(owner, deckName))
                if (String.valueOf(version.id()).equals(id)) {
                    responseWriter.writeXmlResponse(serializeDeck(_swccgoServer.createDeckWithValidate(deckName, version.contents())));
                    return;
                }
        throw new HttpProcessingException(404);
    }

    private List<CardItem> createCardItems(List<String> blueprintIds) {
        List<CardItem> cardItems = new LinkedList<CardItem>();
        for (String blueprintId : blueprintIds)
            cardItems.add(new BasicCardItem(blueprintId));

        return cardItems;
    }

    private static class BasicCardItem implements CardItem {
        private String _blueprintId;

        private BasicCardItem(String blueprintId) {
            _blueprintId = blueprintId;
        }

        @Override
        public String getBlueprintId() {
            return _blueprintId;
        }
    }
}
