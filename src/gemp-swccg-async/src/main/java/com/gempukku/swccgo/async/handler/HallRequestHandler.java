package com.gempukku.swccgo.async.handler;

import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import com.gempukku.polling.LongPollingResource;
import com.gempukku.polling.LongPollingSystem;
import com.gempukku.swccgo.SubscriptionConflictException;
import com.gempukku.swccgo.SubscriptionExpiredException;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.db.vo.League;
import com.gempukku.swccgo.draft.Draft;
import com.gempukku.swccgo.draft.DraftChannelVisitor;
import com.gempukku.swccgo.draft.DraftCommunicationChannel;
import com.gempukku.swccgo.draft.DraftFinishedException;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.DeckSize;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.FormatDefinitions;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.hall.Announcements;
import com.gempukku.swccgo.hall.HallChannelVisitor;
import com.gempukku.swccgo.hall.HallCommunicationChannel;
import com.gempukku.swccgo.hall.HallException;
import com.gempukku.swccgo.hall.HallServer;
import com.gempukku.swccgo.hall.TableAccess;
import com.gempukku.swccgo.league.LeagueSeriesData;
import com.gempukku.swccgo.league.LeagueService;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringEscapeUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public class HallRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private CollectionsManager _collectionManager;
    private SwccgoFormatLibrary _formatLibrary;
    /** Card names for Help: Format Definitions, with and without the playtesting cards; made when first asked for. */
    private final Map<Boolean, Map<String, List<String>>> _cardNames = new HashMap<>();
    private final Map<Boolean, com.gempukku.swccgo.game.SetCatalog> _setCatalogs = new HashMap<>();
    private Announcements _announcements;
    private com.gempukku.swccgo.bugreport.PlayerNotices _notices;
    private HallServer _hallServer;
    private LeagueService _leagueService;
    private SwccgCardBlueprintLibrary _library;
    private LongPollingSystem _longPollingSystem;
    private SwccgoServer _swccgoServer;
    private com.gempukku.swccgo.draft2.SoloDraftDefinitions _soloDraftDefinitions;

    public HallRequestHandler(Map<Type, Object> context, LongPollingSystem longPollingSystem) {
        super(context);
        _collectionManager = extractObject(context, CollectionsManager.class);
        _formatLibrary = extractObject(context, SwccgoFormatLibrary.class);
        _announcements = extractObject(context, Announcements.class);
        _notices = extractObject(context, com.gempukku.swccgo.bugreport.PlayerNotices.class);
        _hallServer = extractObject(context, HallServer.class);
        _leagueService = extractObject(context, LeagueService.class);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _soloDraftDefinitions = extractObject(context, com.gempukku.swccgo.draft2.SoloDraftDefinitions.class);
        _longPollingSystem = longPollingSystem;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if ("".equals(uri) && request.method() == HttpMethod.GET) {
            getHall(request, responseWriter);
        } else if ("".equals(uri) && request.method() == HttpMethod.POST) {
            createTable(request, responseWriter);
        } else if (uri.equals("/update") && request.method() == HttpMethod.POST) {
            updateHall(request, responseWriter);
        } else if (uri.startsWith("/draft/") && uri.endsWith("/update") && request.method() == HttpMethod.POST) {
            updateDraft(request, uri.substring(7, uri.length() - 7), responseWriter);
        } else if (uri.startsWith("/draft/") && uri.endsWith("/pick") && request.method() == HttpMethod.POST) {
            draftPick(request, uri.substring(7, uri.length() - 5), responseWriter);
        } else if (uri.startsWith("/draft/") && request.method() == HttpMethod.GET) {
            getDraft(request, uri.substring(7), responseWriter);
        } else if (uri.equals("/unfinished") && request.method() == HttpMethod.GET) {
            unfinishedGames(request, responseWriter);
        } else if (uri.equals("/unfinished/table") && request.method() == HttpMethod.POST) {
            putUpSavedGame(request, responseWriter);
        } else if (uri.equals("/unfinished/concede") && request.method() == HttpMethod.POST) {
            concedeSavedGame(request, responseWriter);
        } else if (uri.equals("/rules") && request.method() == HttpMethod.GET) {
            getRules(request, responseWriter);
        } else if (uri.equals("/formats/html") && request.method() == HttpMethod.GET) {
            getFormats(request, responseWriter);
        } else if (uri.equals("/formats/json") && request.method() == HttpMethod.GET) {
            getFormatCatalog(request, responseWriter);
        } else if (uri.equals("/sets/json") && request.method() == HttpMethod.GET) {
            getSetCatalog(request, responseWriter);
        } else if (uri.equals("/formats/cards") && request.method() == HttpMethod.GET) {
            getFormatsOfCard(request, responseWriter);
        } else if (uri.startsWith("/format/") && request.method() == HttpMethod.GET) {
            getFormat(request, uri.substring(8), responseWriter);
        } else if (uri.equals("/players") && request.method() == HttpMethod.GET) {
            searchHallPlayers(request, responseWriter);
        } else if (uri.startsWith("/queue/") && request.method() == HttpMethod.POST) {
            if (uri.endsWith("/leave")) {
                leaveQueue(request, uri.substring(7, uri.length() - 6), responseWriter);
            } else if (uri.endsWith("/start")) {
                startQueue(request, uri.substring(7, uri.length() - 6), responseWriter);
            } else if (uri.endsWith("/ready")) {
                readyQueue(request, uri.substring(7, uri.length() - 6), responseWriter);
            } else if (uri.endsWith("/cancel")) {
                cancelQueue(request, uri.substring(7, uri.length() - 7), responseWriter);
            } else {
                joinQueue(request, uri.substring(7), responseWriter);
            }
        } else if (uri.startsWith("/tournament/") && uri.endsWith("/lockDecks") && request.method() == HttpMethod.POST) {
            lockTournamentDecks(request, uri.substring(12, uri.length() - 10), responseWriter);
        } else if (uri.startsWith("/tournament/") && uri.endsWith("/deck") && request.method() == HttpMethod.POST) {
            submitTournamentDeck(request, uri.substring(12, uri.length() - 5), responseWriter);
        } else if (uri.startsWith("/tournament/") && uri.endsWith("/leave") && request.method() == HttpMethod.POST) {
            dropFromTournament(request, uri.substring(12, uri.length() - 6), responseWriter);
        } else if (uri.startsWith("/") && uri.endsWith("/leave") && request.method() == HttpMethod.POST) {
            leaveTable(request, uri.substring(1, uri.length() - 6), responseWriter);
        } else if (uri.startsWith("/") && uri.endsWith("/leaveGame") && request.method() == HttpMethod.POST) {
            leaveRunningGame(request, uri.substring(1, uri.length() - 10), responseWriter);
        } else if (SEAT_URI.matcher(uri).matches() && request.method() == HttpMethod.POST) {
            changeSeat(request, SEAT_URI.matcher(uri), responseWriter);
        } else if (uri.startsWith("/") && uri.endsWith("/again") && request.method() == HttpMethod.POST) {
            playAgain(request, uri.substring(1, uri.length() - 6), responseWriter);
        } else if (uri.startsWith("/") && uri.endsWith("/rematch") && request.method() == HttpMethod.POST) {
            rematch(request, uri.substring(1, uri.length() - 8), responseWriter);
        } else if (uri.startsWith("/") && uri.endsWith("/invite") && request.method() == HttpMethod.POST) {
            invitePlayers(request, uri.substring(1, uri.length() - 7), responseWriter);
        } else if (uri.startsWith("/") && uri.endsWith("/start") && request.method() == HttpMethod.POST) {
            startTable(request, uri.substring(1, uri.length() - 6), responseWriter);
        } else if (uri.startsWith("/") && request.method() == HttpMethod.POST) {
            joinTable(request, uri.substring(1), responseWriter);
        } else {
            responseWriter.writeError(404);
        }
    }

    private void lockTournamentDecks(HttpRequest request, String tournamentId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String lightDeckName = getFormParameterSafely(postDecoder, "lightDeckName");
            String darkDeckName = getFormParameterSafely(postDecoder, "darkDeckName");
            boolean lightSample = Boolean.parseBoolean(getFormParameterSafely(postDecoder, "lightSampleDeck"));
            boolean darkSample = Boolean.parseBoolean(getFormParameterSafely(postDecoder, "darkSampleDeck"));
            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            try {
                _hallServer.lockTournamentDecks(tournamentId, resourceOwner, lightDeckName, lightSample,
                        darkDeckName, darkSample, lightSample ? getLibrarian() : null, darkSample ? getLibrarian() : null);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    private void submitTournamentDeck(HttpRequest request, String tournamentId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String contents = getFormParameterSafely(postDecoder, "deckContents");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            SwccgDeck swccgDeck = _swccgoServer.createDeckWithValidate("Limited deck", contents);
            if (swccgDeck == null)
                throw new HttpProcessingException(400);

            try {
                _hallServer.submitTournamentDeck(tournamentId, resourceOwner, swccgDeck);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void draftPick(HttpRequest request, String tournamentId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String blueprintId = getFormParameterSafely(postDecoder, "blueprintId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            try {
                _hallServer.getDraft(tournamentId).playerChosenCard(resourceOwner.getName(), blueprintId);
                responseWriter.writeXmlResponse(null);
            } catch (DraftFinishedException exp) {
                responseWriter.writeError(204);
            }
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void updateDraft(HttpRequest request, String tournamentId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            int channelNumber = Integer.parseInt(getFormParameterSafely(postDecoder, "channelNumber"));
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            try {
                DraftCommunicationChannel pollableResource = _hallServer.getDraft(tournamentId).getCommunicationChannel(resourceOwner.getName(), channelNumber);
                DraftUpdateLongPollingResource polledResource = new DraftUpdateLongPollingResource(tournamentId, resourceOwner, channelNumber, responseWriter);
                _longPollingSystem.processLongPollingResource(polledResource, pollableResource);
            } catch (DraftFinishedException e) {
                responseWriter.writeError(204);
            } catch (SubscriptionConflictException e) {
                responseWriter.writeError(409);
            } catch (SubscriptionExpiredException e) {
                responseWriter.writeError(410);
            }
        }
        finally {
            postDecoder.destroy();
        }
    }

    private class DraftUpdateLongPollingResource implements LongPollingResource {
        private Player _player;
        private int _channelNumber;
        private String _tournamentId;
        private ResponseWriter _responseWriter;
        private boolean _processed;

        private DraftUpdateLongPollingResource(String tournamentId, Player player, int channelNumber, ResponseWriter responseWriter) {
            _tournamentId = tournamentId;
            _player = player;
            _channelNumber = channelNumber;
            _responseWriter = responseWriter;
        }

        public boolean isChanged() {
            try {
                Draft draft = _hallServer.getDraft(_tournamentId);
                return draft.getCommunicationChannel(_player.getName(), _channelNumber).hasChangesInCommunicationChannel(draft.getCardChoice(_player.getName()));
            } catch (DraftFinishedException e) {
                return true;
            } catch (SubscriptionConflictException e) {
                return true;
            } catch (SubscriptionExpiredException e) {
                return true;
            }
        }

        @Override
        public synchronized boolean wasProcessed() {
            return _processed;
        }

        public synchronized void processIfNotProcessed() {
            if (!_processed) {
                try {
                    DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
                    DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

                    Document doc = documentBuilder.newDocument();

                    Element draftElem = doc.createElement("draft");

                    Draft draft = _hallServer.getDraft(_tournamentId);
                    SerializeDraftVisitor serializeDraftVisitor = new SerializeDraftVisitor(doc, draftElem);
                    draft.getCommunicationChannel(_player.getName(), _channelNumber)
                            .processCommunicationChannel(draft.getCardChoice(_player.getName()), draft.getChosenCards(_player.getName()), serializeDraftVisitor);

                    doc.appendChild(draftElem);

                    _responseWriter.writeXmlResponse(doc);
                } catch (DraftFinishedException e) {
                    _responseWriter.writeError(204);
                } catch (SubscriptionConflictException e) {
                    _responseWriter.writeError(409);
                } catch (SubscriptionExpiredException e) {
                    _responseWriter.writeError(410);
                } catch (Exception exp) {
                    _responseWriter.writeError(500);
                }
                _processed = true;
            }
        }
    }

    private void getDraft(HttpRequest request, String tournamentId, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        Player resourceOwner = getResourceOwnerSafely(request, participantId);

        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

        Document doc = documentBuilder.newDocument();

        Element draft = doc.createElement("draft");

        try {
            _hallServer.singupForDraft(tournamentId, resourceOwner, new SerializeDraftVisitor(doc, draft));

            doc.appendChild(draft);

            responseWriter.writeXmlResponse(doc);
        } catch (DraftFinishedException exp) {
            responseWriter.writeError(204);
        }
    }

    private void joinTable(HttpRequest request, String tableId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String deckName = getFormParameterSafely(postDecoder, "deckName");
            String sampleDeckVal = getFormParameterSafely(postDecoder, "sampleDeck");
            boolean sampleDeck = sampleDeckVal != null ? Boolean.valueOf(sampleDeckVal) : false;
            // the chosen seat, from 1, at a table for more than two players
            String seatVal = getFormParameterSafely(postDecoder, "seat");
            Integer seat = seatVal != null && seatVal.matches("[1-8]") ? Integer.valueOf(seatVal) : null;

            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            Player librarian = sampleDeck ? getLibrarian() : null;

            try {
                if ("true".equals(getFormParameterSafely(postDecoder, "offeredDeck")))
                    _hallServer.joinTableWithOfferedDeck(tableId, resourceOwner);
                else
                    _hallServer.joinTableAsPlayer(tableId, resourceOwner, deckName, sampleDeck, librarian, seat);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        }
        finally {
            postDecoder.destroy();
        }
    }

    /** {@code /<table>/seat/<number>/bot} puts a bot in a seat, {@code .../removeBot} and {@code .../removePerson} empty it (docs/multiplayer.md). */
    private static final java.util.regex.Pattern SEAT_URI = java.util.regex.Pattern.compile("/([^/]+)/seat/([1-8])/(bot|removeBot|removePerson)");

    private void changeSeat(HttpRequest request, java.util.regex.Matcher uri, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            uri.matches();
            String tableId = uri.group(1);
            int seat = Integer.parseInt(uri.group(2));
            Player resourceOwner = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            try {
                if ("removeBot".equals(uri.group(3))) {
                    _hallServer.removeBotFromSeat(tableId, resourceOwner, seat);
                } else if ("removePerson".equals(uri.group(3))) {
                    _hallServer.removePersonFromSeat(tableId, resourceOwner, seat);
                } else {
                    boolean sampleDeck = Boolean.parseBoolean(getFormParameterSafely(postDecoder, "sampleDeck"));
                    _hallServer.addBotToSeat(tableId, resourceOwner, seat, getFormParameterSafely(postDecoder, "aiSkill"),
                            getFormParameterSafely(postDecoder, "deckName"), sampleDeck, sampleDeck ? getLibrarian() : null);
                }
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    /** The host of an invite-only table invites more players before the game starts. */
    private void invitePlayers(HttpRequest request, String tableId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player resourceOwner = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            try {
                _hallServer.invitePlayers(tableId, resourceOwner, getFormParameterSafely(postDecoder, "invited"));
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    /** The host's Start button at a table for more than two players. The hall then opens the game for everyone in it. */
    private void startTable(HttpRequest request, String tableId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player resourceOwner = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            try {
                _hallServer.startTable(tableId, resourceOwner);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    /** {@code POST /hall/<game>/rematch} (wants=true|false): the same game again once both ask; JSON {gameId, opponentAsks, opponentLeft} or {gone: why}. */
    private void rematch(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, null);
            Map<String, Object> answer = new HashMap<>();
            try {
                HallServer.Rematch rematch = _hallServer.rematch(gameId, player, "true".equals(getFormParameterSafely(postDecoder, "wants")));
                answer.put("gameId", rematch.gameId());
                answer.put("opponentAsks", rematch.opponentAsks());
                answer.put("opponentLeft", rematch.opponentLeft());
            } catch (HallException exp) {
                answer.put("gone", exp.getMessage());
            }
            responseWriter.writeJsonResponse(com.alibaba.fastjson.JSON.toJSONString(answer));
        } finally {
            postDecoder.destroy();
        }
    }

    /** {@code POST /hall/<game>/again}: a table like that of a finished game for more than two players; answers with its id. */
    private void playAgain(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player resourceOwner = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            try {
                String tableId = _hallServer.playAgain(gameId, resourceOwner);
                Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
                Element response = doc.createElement("response");
                response.setAttribute("tableId", tableId);
                doc.appendChild(response);
                responseWriter.writeXmlResponse(doc);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    private void leaveTable(HttpRequest request, String tableId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            _hallServer.leaveAwaitingTable(resourceOwner, tableId);
            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    /** POST /hall/{table}/leaveGame: gives up a game that is being played, or calls it off when only bots play along. */
    private void leaveRunningGame(HttpRequest request, String tableId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player resourceOwner = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            try {
                _hallServer.leaveRunningGame(resourceOwner, tableId);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    /** GET /hall/rules?tableId= or ?eventId= : all the rules of a table or an event, {format, options: {label: value}, pool: [lines]}. */
    private void getRules(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        getResourceOwnerSafely(request, getQueryParameterSafely(query, "participantId"));
        String tableId = getQueryParameterSafely(query, "tableId");
        String eventId = getQueryParameterSafely(query, "eventId");
        if ((tableId == null) == (eventId == null))
            throw new HttpProcessingException(400);
        String rules = _hallServer.getRulesSummary(tableId, eventId);
        if (rules == null)
            throw new HttpProcessingException(404);
        responseWriter.writeJsonResponse(rules);
    }

    /** A {@code gameOptions} form value (a JSON object of option id to value) as a map; empty when absent (#116). */
    static java.util.Map<String, String> parseGameOptions(String json) throws HttpProcessingException {
        java.util.Map<String, String> result = new java.util.LinkedHashMap<String, String>();
        if (json == null || json.trim().isEmpty())
            return result;
        try {
            com.google.gson.JsonObject object = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
            for (java.util.Map.Entry<String, com.google.gson.JsonElement> entry : object.entrySet())
                result.put(entry.getKey(), entry.getValue().isJsonNull() ? "" : entry.getValue().getAsString());
        } catch (RuntimeException exp) {
            throw new HttpProcessingException(400);
        }
        return result;
    }

    /**
     * The option registry for the setup form (#116): one {@code <gameOption>} per option, with its choices. Per-format
     * availability and defaults are attributes on each {@code <format>} ({@link #addFormatOptionAttributes}).
     */
    private void addGameOptionElements(Document doc, Element hall) {
        for (var preset : com.gempukku.swccgo.game.setup.GameRulePresets.all()) {
            Element elem = doc.createElement("rulePreset");
            elem.setAttribute("id", preset.id());
            elem.setAttribute("label", preset.label());
            elem.setAttribute("format", preset.formatCode());
            elem.setAttribute("help", preset.sourceNote() + " " + com.gempukku.swccgo.game.setup.GameRulePresets.LIMITATION);
            for (var value : preset.values().entrySet()) {
                Element choice = doc.createElement("value");
                choice.setAttribute("id", value.getKey());
                choice.setAttribute("value", value.getValue());
                elem.appendChild(choice);
            }
            hall.appendChild(elem);
        }
        for (com.gempukku.swccgo.game.setup.GameOption option : com.gempukku.swccgo.game.setup.GameOptions.all()) {
            if (isHidden(option))
                continue;
            Element optionElem = doc.createElement("gameOption");
            optionElem.setAttribute("id", option.getId());
            optionElem.setAttribute("kind", option.getKind().name());
            optionElem.setAttribute("type", option.getType().name());
            optionElem.setAttribute("label", option.getLabel());
            optionElem.setAttribute("help", option.getHelp());
            StringBuilder scopes = new StringBuilder();
            for (com.gempukku.swccgo.game.setup.GameOption.Scope scope : option.getScopes())
                scopes.append(scopes.length() == 0 ? "" : ",").append(scope.name());
            optionElem.setAttribute("scopes", scopes.toString());
            for (com.gempukku.swccgo.game.setup.GameOption.Choice choice : option.getChoices()) {
                Element choiceElem = doc.createElement("choice");
                choiceElem.setAttribute("value", choice.getValue());
                choiceElem.setAttribute("label", choice.getLabel());
                choiceElem.setAttribute("shortLabel", choice.getShortLabel());
                optionElem.appendChild(choiceElem);
            }
            hall.appendChild(optionElem);
        }
    }

    /** Where games for more than two players are off, the hall page hears nothing about them. */
    private static boolean isHidden(com.gempukku.swccgo.game.setup.GameOption option) {
        return option.getKind() == com.gempukku.swccgo.game.setup.GameOption.Kind.MODE
                && !com.gempukku.swccgo.game.seats.Multiplayer.enabled();
    }

    /** {@code opt-<id>-available / -default / -defaultLabel / -min / -max} for one format (#116). */
    static void addFormatOptionAttributes(Element formatElem, SwccgFormat format) {
        for (com.gempukku.swccgo.game.setup.GameOption option : com.gempukku.swccgo.game.setup.GameOptions.all()) {
            if (isHidden(option))
                continue;
            String prefix = "opt-" + option.getId() + "-";
            boolean available = option.isAvailable(format);
            formatElem.setAttribute(prefix + "available", String.valueOf(available));
            if (!available)
                continue;
            String def = option.getDefault(format);
            formatElem.setAttribute(prefix + "default", def == null ? "" : def);
            formatElem.setAttribute(prefix + "defaultLabel", option.getDefaultLabel(format));
            if (option.getType() == com.gempukku.swccgo.game.setup.GameOption.Type.INTEGER) {
                formatElem.setAttribute(prefix + "min", String.valueOf(option.getMin(format)));
                formatElem.setAttribute(prefix + "max", String.valueOf(option.getMax(format)));
            }
        }
    }

    private void createTable(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String format = getFormParameterSafely(postDecoder, "format");
            String deckName = getFormParameterSafely(postDecoder, "deckName");
            String sampleDeckVal = getFormParameterSafely(postDecoder, "sampleDeck");
            boolean sampleDeck = (sampleDeckVal != null ? Boolean.valueOf(sampleDeckVal) : false);
            boolean isPrivate = Boolean.parseBoolean(getFormParameterSafely(postDecoder, "isPrivate"));
            String isInviteOnlyVal = getFormParameterSafely(postDecoder, "isInviteOnly");
            boolean isInviteOnly = (isInviteOnlyVal != null ? Boolean.valueOf(isInviteOnlyVal) : false);
            String timer = getFormParameterSafely(postDecoder, "timer");
            String startingCredits = getFormParameterSafely(postDecoder, "startingCredits");
            // #116: game options as a JSON object of option id -> value (the setup form); timer and startingCredits
            // above are the older fields and still work
            String gameOptionsJson = getFormParameterSafely(postDecoder, "gameOptions");
            boolean playVsAi = Boolean.parseBoolean(getFormParameterSafely(postDecoder, "playVsAi"));
            String aiSkill = getFormParameterSafely(postDecoder, "aiSkill");
            String aiDeckName = getFormParameterSafely(postDecoder, "aiDeckName");
            String aiDeckSampleVal = getFormParameterSafely(postDecoder, "aiDeckSample");
            boolean aiDeckSample = (aiDeckSampleVal == null || aiDeckSampleVal.isEmpty())
                    ? true
                    : Boolean.valueOf(aiDeckSampleVal);

            String tableDesc = getFormParameterSafely(postDecoder, "tableDesc");

            // who may join and who may watch; a page from before these sends the names as the description, and isPrivate
            String invited = getFormParameterSafely(postDecoder, "invited");
            String watch = getFormParameterSafely(postDecoder, "watch");
            TableAccess access = invited == null && watch == null ? TableAccess.of(isInviteOnly, tableDesc, isPrivate)
                    : new TableAccess(isInviteOnly, invited, TableAccess.watchOf(watch), getFormParameterSafely(postDecoder, "watchers"));
            if (isInviteOnly && invited == null && watch == null)
                tableDesc = "";

            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            try {
                if (playVsAi)
                    _hallServer.refuseIfAtBotCap(resourceOwner);
                else
                    _hallServer.refuseIfAtCap(resourceOwner);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
                return;
            }

            // Librarian is needed for sample decks AND for AI decks (AI decks come from librarian)
            Player librarian = (sampleDeck || playVsAi) ? getLibrarian() : null;

            try {
                java.util.Map<String, String> gameOptions = new java.util.LinkedHashMap<String, String>();
                if (timer != null && !timer.isEmpty() && com.gempukku.swccgo.hall.HallGameTimer.fromCode(timer) != com.gempukku.swccgo.hall.HallGameTimer.DEFAULT)
                    gameOptions.put(com.gempukku.swccgo.game.setup.GameOptions.TIMER, timer);
                if (startingCredits != null && !startingCredits.isEmpty())
                    gameOptions.put(com.gempukku.swccgo.game.setup.GameOptions.STARTING_CREDITS, startingCredits);
                gameOptions.putAll(parseGameOptions(gameOptionsJson));
                var table = _hallServer.createNewTable(format, resourceOwner, deckName, sampleDeck, tableDesc, access, librarian, playVsAi, aiSkill, aiDeckName, aiDeckSample, gameOptions);

                // If this is a league that locks in the first deck used, then we will warn the player if
                // A: they haven't locked in so that they can be aware that this will lock in, or
                // B: their deck has been overwritten by a previously-locked-in deck
                var league = _leagueService.getLeagueByType(format);
                if(league != null && league.getLockedDeckType() != null) {
                    String message = "";
                    //We just created this empty league table so we know there's only 1 participant, this player
                    var player = table.getPlayers().stream().findFirst().get();
                    var deck = player.getDeck();
                    var side = deck.getSide(_library);

                    var lockedDeck = _leagueService.getLockedDeck(league, resourceOwner.getName(), side);

                    if(lockedDeck == null) {
                        message = league.getName() + " is a lock-in league.  Once a player joins this table, you will be locked in to using the '"
                                + StringEscapeUtils.escapeHtml3(deck.getDeckName()) + "' deck for " + side + " Side for the rest of the league."
                                + "<br/><br/>If this is not the deck you wish to use for the rest of the league, leave this table and recreate it with the correct one.";
                    }
                    else {
                        message = "Your deck was automatically replaced with your previously locked-in deck '"
                                + StringEscapeUtils.escapeHtml3(lockedDeck.getDeckName()) + "' for " + side
                                + " Side, because " + league.getName() + " is a lock-in league. "
                                + "<a target='_blank' href='/gemp-swccg-server/league/deck/html?leagueType="
                                + league.getType() + "'>Review your locked-in decks here.</a>";
                    }

                    var documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
                    var doc = documentBuilder.newDocument();

                    Element response = doc.createElement("response");
                    response.setAttribute("message", message);
                    doc.appendChild(response);
                    responseWriter.writeXmlResponse(doc);

                    return;
                }

                // a table for more than two waits for its seats to fill; the hall page opens its seats
                if (table.getSeats() != null) {
                    var doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
                    Element response = doc.createElement("response");
                    response.setAttribute("tableId", table.getTableId());
                    doc.appendChild(response);
                    responseWriter.writeXmlResponse(doc);
                    return;
                }

                if (playVsAi) {
                    String gameId = table.getStartedGameId();
                    if (gameId == null || gameId.isEmpty()) {
                        responseWriter.writeXmlResponse(marshalException(new HallException("Bot game did not start.")));
                        return;
                    }
                    var documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
                    var doc = documentBuilder.newDocument();
                    Element response = doc.createElement("response");
                    response.setAttribute("gameId", gameId);
                    doc.appendChild(response);
                    responseWriter.writeXmlResponse(doc);
                    return;
                }

                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void searchHallPlayers(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        Player resourceOwner = getResourceOwnerSafely(request, participantId);
        String prefix = getQueryParameterSafely(queryDecoder, "prefix");
        if (prefix == null) {
            prefix = "";
        }
        if (prefix.length() > 40) {
            prefix = prefix.substring(0, 40);
        }
        int limit = 10;
        String limitVal = getQueryParameterSafely(queryDecoder, "limit");
        if (limitVal != null && !limitVal.isEmpty()) {
            try {
                limit = Integer.parseInt(limitVal);
            } catch (NumberFormatException ignored) {
                limit = 10;
            }
        }
        if (limit < 1) {
            limit = 1;
        }
        if (limit > 20) {
            limit = 20;
        }
        List<String> names = _hallServer.findPlayerNamesByPrefix(prefix, limit, resourceOwner.getName());
        Map<String, Object> payload = new HashMap<String, Object>();
        payload.put("players", names);
        responseWriter.writeJsonResponse(JSON.toJSONString(payload));
    }

    private void dropFromTournament(HttpRequest request, String tournamentId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            _hallServer.dropFromTournament(tournamentId, resourceOwner);

            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void joinQueue(HttpRequest request, String queueId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String deckName = getFormParameterSafely(postDecoder, "deckName");
            String sampleDeckVal = getFormParameterSafely(postDecoder, "sampleDeck");
            boolean sampleDeck = sampleDeckVal != null ? Boolean.valueOf(sampleDeckVal) : false;
            String lightDeckName = getFormParameterSafely(postDecoder, "lightDeckName");
            String darkDeckName = getFormParameterSafely(postDecoder, "darkDeckName");
            boolean lightSample = Boolean.parseBoolean(getFormParameterSafely(postDecoder, "lightSampleDeck"));
            boolean darkSample = Boolean.parseBoolean(getFormParameterSafely(postDecoder, "darkSampleDeck"));

            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            try {
                if (lightDeckName != null && darkDeckName != null && !lightDeckName.isEmpty() && !darkDeckName.isEmpty()) {
                    Player lightLibrarian = lightSample ? getLibrarian() : null;
                    Player darkLibrarian = darkSample ? getLibrarian() : null;
                    _hallServer.joinPlayerMadeQueue(queueId, resourceOwner, lightDeckName, lightSample,
                            darkDeckName, darkSample, lightLibrarian, darkLibrarian);
                } else {
                    Player librarian = sampleDeck ? getLibrarian() : null;
                    _hallServer.joinQueue(queueId, resourceOwner, deckName, sampleDeck, librarian);
                }
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void startQueue(HttpRequest request, String queueId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            try {
                _hallServer.startPlayerMadeQueue(queueId, resourceOwner);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    private void readyQueue(HttpRequest request, String queueId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            try {
                _hallServer.confirmPlayerMadeReady(queueId, resourceOwner);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    private void cancelQueue(HttpRequest request, String queueId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            try {
                _hallServer.cancelPlayerMadeQueue(queueId, resourceOwner);
                responseWriter.writeXmlResponse(null);
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    private void leaveQueue(HttpRequest request, String queueId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");

            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            _hallServer.leaveQueue(queueId, resourceOwner);

            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    private Document marshalException(HallException e) throws ParserConfigurationException {
        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

        Document doc = documentBuilder.newDocument();

        Element error = doc.createElement("error");
        error.setAttribute("message", e.getMessage());
        doc.appendChild(error);
        return doc;
    }


    /*
     * Build the format HTML used by the getFormat and getFormats functions.
     */
    private StringBuilder buildFormatHtml(SwccgFormat swccgFormat) {

        StringBuilder result = new StringBuilder();

        List<Integer> knownSets = new ArrayList();
        List<Integer> validSets = new ArrayList();
        validSets = swccgFormat.getValidSets();

        for(ExpansionSet set: ExpansionSet.values()) {
            if (set.getSetNumber() < 400) { //excludes Dream Cards, Playtesting, Legacy, etc.
                //result.append("<p />Known Set:"+set.getSetNumber()+set.getHumanReadable());
                knownSets.add(set.getSetNumber());
            } // if
        } // for
        //for(Integer setId : swccgFormat.getValidSets()) {
        //}

        /*
         * The CSS ID can not have special characters like ! in it or else the selector will not work.
         */
        String formatCssId = swccgFormat.getName().replace(" ", "-").replace("(", "").replace(")", "").replace("/", "").replace("'", "").replace("!", "").replace(",", "");

        //result.append("<p /><strong>.knownSets</strong>:"+knownSets.getClass().getName()+"<pre style=\"border:2px red solid;padding:5px; margin:5px;\">");
        //result.append(knownSets);
        //result.append("</pre><p /><strong>validSets1</strong>:"+swccgFormat.getValidSets().getClass().getName());
        //result.append("<p /><strong>validSets2</strong>:"+validSets.getClass().getName()+"<pre style=\"border:2px red solid;padding:5px; margin:5px;\">");
        //result.append(validSets);
        //result.append("</pre>");


        result.append("<div id=\""+formatCssId+"\" class=\"format-name\"onclick=\"showFormat(this);\"><span class=\"format-name-label\" onclick=\"toggleLabelArrow(this);\">" + swccgFormat.getName() + "</span></div>");
        result.append("<div id=\""+formatCssId+"-content\" class=\"format-details\" style=\"display:none;\">");
        result.append("<ul id=\""+formatCssId+"-details\" class=\"format-details\">");

        String deckSizeLabel;
        if (swccgFormat.getMinimumDeckSize() != swccgFormat.getMaximumDeckSize())
            deckSizeLabel = swccgFormat.getMinimumDeckSize() + "-" + swccgFormat.getMaximumDeckSize();
        else
            deckSizeLabel = String.valueOf(swccgFormat.getRequiredDeckSize());
        result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-deck-size\">Deck size:</span> <span id=\""+formatCssId+"-format-deck-size-content\" class=\"format-deck-size\">" + deckSizeLabel +"</span></li>");

        Integer defaultGameTimerMinutes = swccgFormat.getDefaultGameTimerMinutes();
        result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-default-game-timer-minutes\">Default Game Timer Minutes:</span> <span id=\""+formatCssId+"-format-default-game-timer-minutes-content\" class=\"format-default-game-timer-minutes\">" + defaultGameTimerMinutes +"</span></li>");

        result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-valid-sets\" class=\"format-valid-sets-label\" onclick=\"showFormat(this);\">Valid sets:</span> ");

        if (validSets.equals(knownSets)) {
            result.append("<span class=\"all-sets-valid\">All sets valid.</span>");
        } else {
            result.append("<span style=\"color:yellow;\">SETS ARE LIMITED</span>");
        }

        result.append("<span id=\""+formatCssId+"-format-valid-sets-icons\" class=\"format-set-icons\">");

        StringBuilder setIcons   = new StringBuilder();
        StringBuilder setIconsLi = new StringBuilder();

        for (Integer setId : swccgFormat.getValidSets()) {
            ExpansionSet expansionSet = ExpansionSet.getSetFromNumber(setId);
            if (expansionSet != null) {
                String setName = expansionSet.getHumanReadable();
                setIconsLi.append("<li>"+setName+"</li>");
                if      (setId ==  2) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/anewhope.gif\" />"); }
                else if (setId ==  3) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/hoth.gif\" />"); }
                else if (setId ==  4) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/dagobah.gif\" />"); }
                else if (setId ==  5) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/cloudcity.gif\" />"); }
                else if (setId ==  6) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/jabbaspalace.gif\" />"); }
                else if (setId ==  8) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/endor.gif\" />"); }
                else if (setId ==  9) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/deathstarii.gif\" />"); }
                else if (setId == 10) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/reflectionsii.gif\" />"); }
                else if (setId == 11) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/tatooine.gif\" />"); }
                else if (setId == 12) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/coruscant.gif\" />"); }
                else if (setId == 13) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/reflectionsiii.gif\" />"); }
                else if (setId == 14) { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/theedpalace.gif\" />"); }
                else                  { setIcons.append("<img alt=\""+setName+"\" name=\""+setName+"\" src=\"https://swccg.com/rules/premium.gif\" />"); }
            }
        }
        result.append(setIcons.toString());
        if (validSets.equals(knownSets)) {
            result.append("</span> <ul id=\""+formatCssId+"-format-valid-sets-content\" style=\"display:none;\">");
        } else {
            result.append("</span> <ul id=\""+formatCssId+"-format-valid-sets-content\">");
        }
        result.append(setIconsLi.toString());
        result.append("</ul></li>"); /* valid sets */

        if (!swccgFormat.getBannedIcons().isEmpty()) {
            /* icons not allowed are displayed by default. To hide them by default, add display:none to the ul */
            result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-icons-not-allowed\" class=\"format-icons-not-allowed-label\" onclick=\"showFormat(this);\">Icons not allowed:</span> <ul id=\""+formatCssId+"-format-icons-not-allowed-content\">");
            for (String iconName : swccgFormat.getBannedIcons()) {
                Icon icon = Icon.getIconFromName(iconName);
                if (icon != null) {
                    result.append("<li class=\"format-details-set-icon\">" + icon.getHumanReadable() + "</li>");
                }
            }
            result.append("</ul></li>"); /* icons not allowed */
        }

        if (!swccgFormat.getBannedRarities().isEmpty()) {
            result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-rarities-not-allowed\" class=\"format-rarities-not-allowed-label\" onclick=\"showFormat(this);\">Rarities not allowed:</span> <ul id=\""+formatCssId+"-format-rarities-not-allowed-content\">");
            for (String bannedRarity : swccgFormat.getBannedRarities()) {
                Rarity rarity = Rarity.getRarityFromString(bannedRarity);
                if (rarity != null) {
                    result.append("<li>"+rarity.getHumanReadable() + "</li>");
                }
            }
            result.append("</ul></li>"); /* rarities */
        }

        /* Provide a link to the tenets for this format. */
        if (swccgFormat.getTenetsLink() != null) {
            result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-x-listed\" class=\"format-x-listed-label\" >Get the Tenets for this format from:</span> <a target='_new' href='");
            result.append(swccgFormat.getTenetsLink()).append("'>");
            result.append(swccgFormat.getTenetsLink());
            result.append("</a></li>");
        }


        if (!swccgFormat.getBannedCards().isEmpty()) {
            /*
             * List all the banned cards.
             */
            result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-x-listed\" class=\"format-x-listed-label\" onclick=\"showFormat(this);\">Banned cards:</span> <ul id=\""+formatCssId+"-format-x-listed-content\">");
            /*
             * blueprintId is a gemp_id, such as 7_299.
             */
            for (String blueprintId : swccgFormat.getBannedCards()) {
                SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(blueprintId);
                if(blueprint != null) {
                    SwccgCardBlueprint backSideBlueprint = _library.getSwccgoCardBlueprintBack(blueprintId);
                    result.append("<li name=\""+blueprintId+"\">"+GameUtils.getCardLink(blueprintId, blueprint, backSideBlueprint)+"</li>");
                }
            }
            result.append("</ul></li>");
        }
        if (!swccgFormat.getRestrictedCards().isEmpty()) {
            result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-r-listed\" class=\"format-r-listed-label\" onclick=\"showFormat(this);\">Restricted:</span> <ul id=\""+formatCssId+"-format-r-listed-content\" style=\"display:none;\">");
            for (String blueprintId : swccgFormat.getRestrictedCards()) {
                SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(blueprintId);
                SwccgCardBlueprint backSideBlueprint = _library.getSwccgoCardBlueprintBack(blueprintId);
                result.append("<li>"+GameUtils.getCardLink(blueprintId, blueprint, backSideBlueprint)+"</li>");
            }
            result.append("</ul></li>"); /* restricted cards */
        }
        if (!swccgFormat.getValidCards().isEmpty()) {
            result.append("<li class=\"format-detail\"><span id=\""+formatCssId+"-format-additional-valid\" class=\"format-additional-valid-label\"  onclick=\"showFormat(this);\">Additional valid:</span> <ul id=\""+formatCssId+"-format-additional-valid-content\" style=\"display:none;\">");
            for (String blueprintId : swccgFormat.getValidCards()) {
                SwccgCardBlueprint blueprint = _library.getSwccgoCardBlueprint(blueprintId);
                SwccgCardBlueprint backSideBlueprint = _library.getSwccgoCardBlueprintBack(blueprintId);
                result.append("<li>"+GameUtils.getCardLink(blueprintId, blueprint, backSideBlueprint)+"</li>");
            }
            result.append("</ul></li>"); /* additional valid cards */
        }
        if (swccgFormat.hasDownloadBattlegroundRule()) {
            result.append("<li class=\"format-detail\">Once per game, may ▼ a unique battleground not already on table</li>");
        }
        if (swccgFormat.hasJpSealedRule()) {
            result.append("<li class=\"format-detail\">Any character of ability 1 who has a printed deploy number of 3 or greater is considered, for all purposes, to be ability 2</li>");
        }
        result.append("</ul><!-- "+formatCssId+"-content -->");
        result.append("</div><!-- "+formatCssId+"-details -->");

        return result;

    } /* buildFormatHtml */


    /**
     * What the format picker shows: every format's code, name, family, one-line description and wiki page. Playtesting
     * formats are listed only for those who may see them. With details=true: the whole definitions, for Help.
     */
    private String _publicDefinitions;
    private long _publicDefinitionsUntil;

    /** All formats without playtesting. They are the same for everybody and only change with the server's settings, so they are kept for a minute. */
    private synchronized String publicDefinitions(FormatDefinitions definitions) {
        long now = System.currentTimeMillis();
        if (_publicDefinitions == null || now > _publicDefinitionsUntil) {
            _publicDefinitions = definitions.all(false).toString();
            _publicDefinitionsUntil = now + 60_000;
        }
        return _publicDefinitions;
    }

    private void getFormatCatalog(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        // A link to a format (formats.html) opens for anybody
        Player resourceOwner = visitorOrPlayer(request, getQueryParameterSafely(queryDecoder, "participantId"));
        boolean playtester = resourceOwner != null && (resourceOwner.hasType(Player.Type.ADMIN) || resourceOwner.hasType(Player.Type.PLAYTESTER));
        FormatDefinitions definitions = new FormatDefinitions(_library, _formatLibrary);
        if ("true".equals(getQueryParameterSafely(queryDecoder, "details"))) {
            responseWriter.writeJsonResponse(playtester ? definitions.all(true).toString() : publicDefinitions(definitions));
            return;
        }
        com.google.gson.JsonArray result = new com.google.gson.JsonArray();
        for (Map.Entry<String, SwccgFormat> format : _formatLibrary.getAllFormats().entrySet()) {
            if (format.getValue().isPlaytesting() && !playtester)
                continue;
            com.gempukku.swccgo.game.formats.FormatInfo info = _formatLibrary.getFormatInfo(format.getKey());
            com.google.gson.JsonObject item = new com.google.gson.JsonObject();
            item.addProperty("code", format.getKey());
            item.addProperty("name", format.getValue().getName());
            item.addProperty("family", info.family());
            item.addProperty("description", info.description());
            if (info.wiki() != null)
                item.addProperty("wiki", info.wiki());
            com.google.gson.JsonArray notes = new com.google.gson.JsonArray();
            definitions.notes(format.getValue()).forEach(notes::add);
            item.add("notes", notes);
            com.google.gson.JsonArray formerCodes = new com.google.gson.JsonArray();
            _formatLibrary.getRetiredCodes(format.getKey()).forEach(formerCodes::add);
            item.add("formerCodes", formerCodes);
            result.add(item);
        }
        responseWriter.writeJsonResponse(result.toString());
    }

    /** ?format=code: the choices of the Set filter, with the number of cards each finds in that format. */
    private void getSetCatalog(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        Player resourceOwner = getResourceOwnerSafely(request, getQueryParameterSafely(queryDecoder, "participantId"));
        boolean playtester = resourceOwner.hasType(Player.Type.ADMIN) || resourceOwner.hasType(Player.Type.PLAYTESTER);
        String code = getQueryParameterSafely(queryDecoder, "format");
        SwccgFormat format = code == null ? null : _formatLibrary.getAllFormats().get(code);
        if (!"all".equals(code) && (format == null || (format.isPlaytesting() && !playtester)))
            throw new HttpProcessingException(404);
        com.gempukku.swccgo.game.SetCatalog catalog;
        synchronized (_setCatalogs) {
            catalog = _setCatalogs.computeIfAbsent(playtester, may -> new com.gempukku.swccgo.game.SetCatalog(_library, _formatLibrary, _collectionManager.getDefaultCollection(may).getAll().values()));
        }
        responseWriter.writeJsonResponse(catalog.json(code).toString());
    }

    /** ?q=typed: the card names that match. ?name=a whole name: what every format says about that card. */
    private void getFormatsOfCard(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        Player resourceOwner = getResourceOwnerSafely(request, getQueryParameterSafely(queryDecoder, "participantId"));
        boolean playtester = resourceOwner.hasType(Player.Type.ADMIN) || resourceOwner.hasType(Player.Type.PLAYTESTER);
        FormatDefinitions definitions = new FormatDefinitions(_library, _formatLibrary);
        Map<String, List<String>> names;
        synchronized (_cardNames) {
            names = _cardNames.computeIfAbsent(playtester, may -> definitions.names(_collectionManager.getDefaultCollection(may).getAll().values()));
        }
        String name = getQueryParameterSafely(queryDecoder, "name");
        if (name != null) {
            if (!names.containsKey(name))
                throw new HttpProcessingException(404);
            responseWriter.writeJsonResponse(definitions.verdicts(name, names.get(name), playtester).toString());
            return;
        }
        String typed = getQueryParameterSafely(queryDecoder, "q");
        if (typed == null || typed.length() > 100)
            throw new HttpProcessingException(400);
        com.google.gson.JsonArray result = new com.google.gson.JsonArray();
        FormatDefinitions.search(names, typed).forEach(result::add);
        responseWriter.writeJsonResponse(result.toString());
    }

    /*
     * Displays a single format rule.
     * Content-wise, is VERY similar to getFormats.
     * But only displays a SINGLE format instead of ALL the formats.
     */
    private void getFormat(HttpRequest request, String format, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        Player resourceOwner = getResourceOwnerSafely(request, participantId);

        StringBuilder result = new StringBuilder();
        SwccgFormat swccgFormat = _formatLibrary.getFormat(format);

        // Only show playtesting formats if player is a playtester or admin
        if (!swccgFormat.isPlaytesting()
                || resourceOwner.hasType(Player.Type.ADMIN)
                || resourceOwner.hasType(Player.Type.PLAYTESTER)) {

            /*
             * Only one format is displayed, so just set result to that value.
             */
            result = buildFormatHtml(swccgFormat);

        } /* if not playtesting format */

        responseWriter.writeHtmlResponse(result.toString());
    }

    /*
     * Builds the content on the "Format Rules" page.
     */
    private void getFormats(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        Player resourceOwner = getResourceOwnerSafely(request, participantId);

        StringBuilder result = new StringBuilder();
        /*
         * Loop through all the formats.
         * Build a page that lists ALL the formats on it.
         */
        for (SwccgFormat swccgFormat : _formatLibrary.getHallFormats().values()) {
            // Only show playtesting formats if player is a playtester or admin
            if (swccgFormat.isPlaytesting()
                    && !(resourceOwner.hasType(Player.Type.ADMIN)
                    || resourceOwner.hasType(Player.Type.PLAYTESTER))) {
                continue;
            }
            /*
             * There will be multiple formats displayed.
             * Ensure that the formats are additive so that ALL the formats are listed.
             */
            result.append(buildFormatHtml(swccgFormat).toString());
        }

        responseWriter.writeHtmlResponse(result.toString());
    }

    private void getHall(HttpRequest request, ResponseWriter responseWriter) {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());

        String participantId = getQueryParameterSafely(queryDecoder, "participantId");

        try {
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

            Document doc = documentBuilder.newDocument();

            Element hall = doc.createElement("hall");
            hall.setAttribute("currency", String.valueOf(_collectionManager.getPlayerCollection(resourceOwner, "permanent").getCurrency()));

            _hallServer.signupUserForHall(resourceOwner, new SerializeHallInfoVisitor(doc, hall));
            for (Map.Entry<String, SwccgFormat> format : _formatLibrary.getHallFormats().entrySet()) {
                // Only show playtesting formats if player is a playtester or admin
                if (format.getValue().isPlaytesting()
                        && !(resourceOwner.hasType(Player.Type.ADMIN)
                        || resourceOwner.hasType(Player.Type.PLAYTESTER))) {
                    continue;
                }
                Element formatElem = doc.createElement("format");
                formatElem.setAttribute("type", format.getKey());
                formatElem.setAttribute("startingCredits", String.valueOf(format.getValue().supportsStartingCredits()));
                formatElem.setAttribute("defaultStartingCredits", String.valueOf(format.getValue().getDefaultStartingCredits()));
                // #90: the format's own deck size is only the default; the Play form offers the supported range
                formatElem.setAttribute("minDeckSize", String.valueOf(format.getValue().getMinimumDeckSize()));
                formatElem.setAttribute("maxDeckSize", String.valueOf(format.getValue().getMaximumDeckSize()));
                addFormatOptionAttributes(formatElem, format.getValue());
                formatElem.appendChild(doc.createTextNode(format.getValue().getName()));
                hall.appendChild(formatElem);
            }
            for (League league : _leagueService.getActiveLeagues()) {
                final LeagueSeriesData currentLeagueSerie = _leagueService.getCurrentLeagueSeries(league);
                if (currentLeagueSerie != null && _leagueService.isPlayerInLeague(league, resourceOwner)) {
                    Element formatElem = doc.createElement("format");
                    formatElem.setAttribute("type", league.getType());
                    // A league fixes the deck size for all its games (#90)
                    formatElem.setAttribute("league", "true");
                    if (_formatLibrary.getFormat(currentLeagueSerie.getFormat()) != null) {
                        // #116/#119: the league's setup decides the deck size; players can't change it
                        com.gempukku.swccgo.game.setup.GameSetup leagueSetup = com.gempukku.swccgo.league.LeagueSetups.forSerie(
                                _formatLibrary, league, currentLeagueSerie, _soloDraftDefinitions);
                        SwccgFormat leagueFormat = _formatLibrary.effectiveFormat(leagueSetup);
                        formatElem.setAttribute("minDeckSize", String.valueOf(leagueFormat.getMinimumDeckSize()));
                        formatElem.setAttribute("maxDeckSize", String.valueOf(leagueFormat.getMaximumDeckSize()));
                        formatElem.setAttribute("options", leagueSetup.chipsText());
                    }
                    formatElem.appendChild(doc.createTextNode(league.getName()));
                    hall.appendChild(formatElem);
                }
            }

            addGameOptionElements(doc, hall);
            hall.setAttribute("minSupportedDeckSize", String.valueOf(DeckSize.MIN_SUPPORTED));
            hall.setAttribute("maxSupportedDeckSize", String.valueOf(DeckSize.MAX_SUPPORTED));
            hall.setAttribute("aiTablesEnabledBoolean", String.valueOf(_hallServer.aiTablesEnabled()));
            addForPlayer(hall, resourceOwner);
            doc.appendChild(hall);


            responseWriter.writeXmlResponse(doc);
        } catch (HttpProcessingException exp) {
            responseWriter.writeError(exp.getStatus());
        } catch (Exception exp) {
            responseWriter.writeError(500);
        }
    }

    /** The id of the announcement and the number of new notices: the page asks for the words when it needs them. */
    private void addForPlayer(Element hall, Player player) {
        Announcements.Announcement announcement = _announcements == null ? null : _announcements.forPlayer(player.getId());
        if (announcement != null)
            hall.setAttribute("announcement", announcement.id());
        int notices = _notices == null ? 0 : _notices.unseen(player.getId());
        if (notices > 0)
            hall.setAttribute("notices", String.valueOf(notices));
    }

    private void updateHall(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            int channelNumber = Integer.parseInt(getFormParameterSafely(postDecoder, "channelNumber"));

            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            processLoginReward(resourceOwner.getName());

            try {
                HallCommunicationChannel pollableResource = _hallServer.getCommunicationChannel(resourceOwner, channelNumber);
                HallUpdateLongPollingResource polledResource = new HallUpdateLongPollingResource(pollableResource, request, resourceOwner, responseWriter);
                _longPollingSystem.processLongPollingResource(polledResource, pollableResource, com.gempukku.polling.LongPollingSystem.QUIET_ROOM_WAIT_MS);
            } catch (SubscriptionExpiredException exp) {
                responseWriter.writeError(410);
            }
        }
        finally {
            postDecoder.destroy();
        }
    }

    private class HallUpdateLongPollingResource implements LongPollingResource {
        private HttpRequest _request;
        private HallCommunicationChannel _hallCommunicationChannel;
        private Player _resourceOwner;
        private ResponseWriter _responseWriter;
        private boolean _processed;

        private HallUpdateLongPollingResource(HallCommunicationChannel hallCommunicationChannel, HttpRequest request, Player resourceOwner, ResponseWriter responseWriter) {
            _hallCommunicationChannel = hallCommunicationChannel;
            _request = request;
            _resourceOwner = resourceOwner;
            _responseWriter = responseWriter;
        }

        @Override
        public synchronized boolean wasProcessed() {
            return _processed;
        }

        @Override
        public synchronized void processIfNotProcessed() {
            if (!_processed) {
                try {
                    DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
                    DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();

                    Document doc = documentBuilder.newDocument();

                    Element hall = doc.createElement("hall");
                    _hallCommunicationChannel.processCommunicationChannel(_hallServer, _resourceOwner, new SerializeHallInfoVisitor(doc, hall));
                    hall.setAttribute("currency", String.valueOf(_collectionManager.getPlayerCollection(_resourceOwner, "permanent").getCurrency()));

                    hall.setAttribute("aiTablesEnabledBoolean", String.valueOf(_hallServer.aiTablesEnabled()));
                    addForPlayer(hall, _resourceOwner);
                    doc.appendChild(hall);

                    Map<String, String> headers = new HashMap<String, String>();
                    processDeliveryServiceNotification(_request, headers);

                    _responseWriter.writeXmlResponse(doc, headers);
                } catch (Exception exp) {
                    _responseWriter.writeError(500);
                }
                _processed = true;
            }
        }
    }

    private class SerializeDraftVisitor implements DraftChannelVisitor {
        private Document _doc;
        private Element _draft;

        private SerializeDraftVisitor(Document doc, Element draft) {
            _doc = doc;
            _draft = draft;
        }

        public void channelNumber(int channelNumber) {
            _draft.setAttribute("channelNumber", String.valueOf(channelNumber));
        }

        public void timeLeft(long timeLeft) {
            _draft.setAttribute("timeLeft", String.valueOf(timeLeft));
        }

        public void noCardChoice() {
        }

        public void cardChoice(CardCollection cardCollection) {
            for (CardCollection.Item possiblePick : cardCollection.getAll().values()) {
                for (int i = 0; i < possiblePick.getCount(); i++) {
                    Element pick = _doc.createElement("pick");
                    pick.setAttribute("blueprintId", possiblePick.getBlueprintId());
                    _draft.appendChild(pick);
                }
            }
        }

        public void chosenCards(CardCollection cardCollection) {
            for (CardCollection.Item cardInCollection : cardCollection.getAll().values()) {
                Element card = _doc.createElement("card");
                card.setAttribute("blueprintId", cardInCollection.getBlueprintId());
                card.setAttribute("count", String.valueOf(cardInCollection.getCount()));
                _draft.appendChild(card);
            }
        }
    }

    private void unfinishedGames(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Player player = getResourceOwnerSafely(request, getQueryParameterSafely(new QueryStringDecoder(request.uri()), "participantId"));
        responseWriter.writeJsonResponse(JSON.toJSONString(_hallServer.unfinishedGames(player)));
    }

    private void putUpSavedGame(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            String gameId = getFormParameterSafely(postDecoder, "gameId");
            try {
                responseWriter.writeJsonResponse("{\"tableId\":\"" + _hallServer.putUpSavedGame(player, gameId) + "\"}");
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    private void concedeSavedGame(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, getFormParameterSafely(postDecoder, "participantId"));
            String gameId = getFormParameterSafely(postDecoder, "gameId");
            try {
                _hallServer.concedeSavedGame(player, gameId);
                responseWriter.writeJsonResponse("{}");
            } catch (HallException e) {
                responseWriter.writeXmlResponse(marshalException(e));
            }
        } finally {
            postDecoder.destroy();
        }
    }

    private class SerializeHallInfoVisitor implements HallChannelVisitor {
        private Document _doc;
        private Element _hall;

        public SerializeHallInfoVisitor(Document doc, Element hall) {
            _doc = doc;
            _hall = hall;
        }

        @Override
        public void channelNumber(int channelNumber) {
            _hall.setAttribute("channelNumber", String.valueOf(channelNumber));
        }

        @Override
        public void newPlayerGame(String gameId) {
            Element newGame = _doc.createElement("newGame");
            newGame.setAttribute("id", gameId);
            _hall.appendChild(newGame);
        }

        @Override
        public void serverTime(String serverTime) {
            _hall.setAttribute("serverTime", serverTime);
        }

        @Override
        public void serverTimeMs(long serverTimeMs) {
            _hall.setAttribute("serverTimeMs", String.valueOf(serverTimeMs));
        }

        @Override
        public void motdChanged(String motd) {
            _hall.setAttribute("motd", motd);
        }

        @Override
        public void pauseChanged(String notice) {
            _hall.setAttribute("pause", notice == null ? "" : notice);
        }

        @Override
        public void addTournamentQueue(String queueId, Map<String, String> props) {
            Element queue = _doc.createElement("queue");
            queue.setAttribute("action", "add");
            queue.setAttribute("id", queueId);
            for (Map.Entry<String, String> attribute : props.entrySet())
                queue.setAttribute(attribute.getKey(), attribute.getValue());
            _hall.appendChild(queue);
        }

        @Override
        public void updateTournamentQueue(String queueId, Map<String, String> props) {
            Element queue = _doc.createElement("queue");
            queue.setAttribute("action", "update");
            queue.setAttribute("id", queueId);
            for (Map.Entry<String, String> attribute : props.entrySet())
                queue.setAttribute(attribute.getKey(), attribute.getValue());
            _hall.appendChild(queue);
        }

        @Override
        public void removeTournamentQueue(String queueId) {
            Element queue = _doc.createElement("queue");
            queue.setAttribute("action", "remove");
            queue.setAttribute("id", queueId);
            _hall.appendChild(queue);
        }

        @Override
        public void addTournament(String tournamentId, Map<String, String> props) {
            Element tournament = _doc.createElement("tournament");
            tournament.setAttribute("action", "add");
            tournament.setAttribute("id", tournamentId);
            for (Map.Entry<String, String> attribute : props.entrySet())
                tournament.setAttribute(attribute.getKey(), attribute.getValue());
            _hall.appendChild(tournament);
        }

        @Override
        public void updateTournament(String tournamentId, Map<String, String> props) {
            Element tournament = _doc.createElement("tournament");
            tournament.setAttribute("action", "update");
            tournament.setAttribute("id", tournamentId);
            for (Map.Entry<String, String> attribute : props.entrySet())
                tournament.setAttribute(attribute.getKey(), attribute.getValue());
            _hall.appendChild(tournament);
        }

        @Override
        public void removeTournament(String tournamentId) {
            Element tournament = _doc.createElement("tournament");
            tournament.setAttribute("action", "remove");
            tournament.setAttribute("id", tournamentId);
            _hall.appendChild(tournament);
        }

        @Override
        public void addTable(String tableId, Map<String, String> props) {
            Element table = _doc.createElement("table");
            table.setAttribute("action", "add");
            table.setAttribute("id", tableId);
            for (Map.Entry<String, String> attribute : props.entrySet())
                table.setAttribute(attribute.getKey(), attribute.getValue());
            _hall.appendChild(table);
        }

        @Override
        public void updateTable(String tableId, Map<String, String> props) {
            Element table = _doc.createElement("table");
            table.setAttribute("action", "update");
            table.setAttribute("id", tableId);
            for (Map.Entry<String, String> attribute : props.entrySet())
                table.setAttribute(attribute.getKey(), attribute.getValue());
            _hall.appendChild(table);
        }

        @Override
        public void removeTable(String tableId) {
            Element table = _doc.createElement("table");
            table.setAttribute("action", "remove");
            table.setAttribute("id", tableId);
            _hall.appendChild(table);
        }
    }
}
