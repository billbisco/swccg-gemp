package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.*;
import com.gempukku.swccgo.game.formats.DeckFormatIndex;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.setup.GameOption;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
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
         * a deck file from the wiki, as an XML format deck list; nothing is saved.
         */
        } else if (uri.equals("/wiki") && request.method() == HttpMethod.GET) {
            getWikiDeck(request, responseWriter);
        /*
         * POST /gemp-swccg-server/deck
         */
        } else if (uri.equals("") && request.method() == HttpMethod.POST) {
            saveDeck(request, responseWriter);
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
        Player resourceOwner = getResourceOwnerSafely(request, getQueryParameterSafely(queryDecoder, "participantId"));
        boolean mayPlaytest = resourceOwner.hasType(Player.Type.ADMIN) || resourceOwner.hasType(Player.Type.PLAYTESTER);
        CardDetails details = CardDetails.of(_library, _formatLibrary.getAllFormats().values(),
                getQueryParameterSafely(queryDecoder, "blueprintId"), mayPlaytest);
        if (details == null)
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
        appendLeftOut(root, "missingCard", file.missing);
        appendLeftOut(root, "unreadCard", file.notIdentified);
        appendLeftOut(root, "otherSideCard", file.otherSide);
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
            _deckDao.saveDeckForPlayer(resourceOwner, deckName, swccgDeck);

            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

            Document doc = documentBuilder.newDocument();
            Element deckElem = doc.createElement("ok");
            deckElem.setAttribute("revision", DeckSaveGuard.revisionOf(_deckDao.getDeckForPlayer(resourceOwner, deckName)));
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

        for (CardItem cardItem : _sortAndFilterCards.process("sort:cardCategory,name", createCardItems(deck.getCards()), _library, _formatLibrary, null)) {
            Element card = doc.createElement("card");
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
            deckElem.appendChild(card);
        }
        for (CardItem cardItem : _sortAndFilterCards.process("sort:cardCategory,name", createCardItems(deck.getCardsOutsideDeck()), _library, _formatLibrary, null)) {
            Element cardOutsideDeck = doc.createElement("cardOutsideDeck");
            cardOutsideDeck.setAttribute("blueprintId", cardItem.getBlueprintId());
            SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(cardItem.getBlueprintId());
            if (blueprint != null) {
                if (blueprint.getTitle() != null) {
                    cardOutsideDeck.setAttribute("title", GameUtils.getDisplayTitle(blueprint));
                }
                if (blueprint.getTestingText() != null) {
                    cardOutsideDeck.setAttribute("testingText", GameUtils.convertTestingText(blueprint.getTestingText()));
                }
                SwccgCardBlueprint backSideBlueprint = _library.getSwccgoCardBlueprintBack(cardItem.getBlueprintId());
                if (backSideBlueprint != null) {
                    if (backSideBlueprint.getTestingText() != null) {
                        cardOutsideDeck.setAttribute("backSideTestingText", GameUtils.convertTestingText(backSideBlueprint.getTestingText()));
                    }
                }
                // Add horizontal attribute
                cardOutsideDeck.setAttribute("horizontal", String.valueOf(blueprint.isHorizontal()));
            }
            deckElem.appendChild(cardOutsideDeck);
        }

        return doc;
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
