package com.gempukku.swccgo.async.handler;

import com.gempukku.polling.LongPollingResource;
import com.gempukku.polling.LongPollingSystem;
import com.gempukku.swccgo.PrivateInformationException;
import com.gempukku.swccgo.SubscriptionConflictException;
import com.gempukku.swccgo.SubscriptionExpiredException;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.CardDetails;
import com.gempukku.swccgo.game.ParticipantCommunicationVisitor;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.state.EventSerializer;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import com.gempukku.swccgo.game.state.GameEvent;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.cookie.Cookie;
import io.netty.handler.codec.http.cookie.ServerCookieDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class GameRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger(GameRequestHandler.class);
    private final SwccgoServer _swccgoServer;
    private final PassingRequests _passing;
    private final Set<Phase> _autoPassDefault = new HashSet<>();
    private final LongPollingSystem _longPollingSystem;
    private final SwccgCardBlueprintLibrary _library;
    private final SwccgoFormatLibrary _formatLibrary;

    public GameRequestHandler(Map<Type, Object> context, LongPollingSystem longPollingSystem) {
        super(context);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _longPollingSystem = longPollingSystem;
        _library = (SwccgCardBlueprintLibrary) context.get(SwccgCardBlueprintLibrary.class);
        _formatLibrary = (SwccgoFormatLibrary) context.get(SwccgoFormatLibrary.class);
        _passing = new PassingRequests(extractObject(context, com.gempukku.swccgo.game.asking.KeptAsking.class),
                extractObject(context, com.gempukku.swccgo.game.SwccgCardBlueprintLibrary.class));

        _autoPassDefault.add(Phase.ACTIVATE);
        _autoPassDefault.add(Phase.CONTROL);
        _autoPassDefault.add(Phase.DEPLOY);
        _autoPassDefault.add(Phase.BATTLE);
        _autoPassDefault.add(Phase.MOVE);
        _autoPassDefault.add(Phase.DRAW);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (uri.startsWith("/") && uri.endsWith("/cardInfo") && request.method() == HttpMethod.GET) {
            getCardInfo(request, uri.substring(1, uri.length() - 9), responseWriter);
        }
        else if (uri.startsWith("/") && uri.endsWith("/cardDetails") && request.method() == HttpMethod.GET) {
            getCardDetails(request, uri.substring(1, uri.length() - 12), responseWriter);
        }
        else if (uri.startsWith("/") && uri.endsWith("/question") && request.method() == HttpMethod.GET) {
            getQuestionStatus(request, uri.substring(1, uri.length() - 9), responseWriter);
        }
        else if (uri.startsWith("/") && uri.endsWith("/concede") && request.method() == HttpMethod.POST) {
            concede(request, uri.substring(1, uri.length() - 8), responseWriter);
        }
        else if (uri.startsWith("/") && uri.endsWith("/cancel") && request.method() == HttpMethod.POST) {
            cancel(request, uri.substring(1, uri.length() - 7), responseWriter);
        }
        else if (uri.startsWith("/") && uri.endsWith("/extendGameTimer") && request.method() == HttpMethod.POST) {
            extendGameTimer(request, uri.substring(1, uri.length() - 16), responseWriter);
        }
        else if (uri.startsWith("/") && uri.endsWith("/disableActionTimer") && request.method() == HttpMethod.POST) {
            disableActionTimer(request, uri.substring(1, uri.length() - 19), responseWriter);
        }
        else if (uri.startsWith("/") && uri.endsWith("/passing") && (request.method() == HttpMethod.GET || request.method() == HttpMethod.POST)) {
            passing(request, uri.substring(1, uri.length() - 8), responseWriter);
        }
        else if (uri.startsWith("/") && request.method() == HttpMethod.GET) {
            getGameState(request, uri.substring(1), responseWriter);
        }
        else if (uri.startsWith("/") && request.method() == HttpMethod.POST) {
            updateGameState(request, uri.substring(1), responseWriter);
        }
        else {
            responseWriter.writeError(404);
        }
    }

    private void updateGameState(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            int channelNumber = Integer.parseInt(getFormParameterSafely(postDecoder, "channelNumber"));
            Integer decisionId = null;
            String decisionIdStr = getFormParameterSafely(postDecoder, "decisionId");
            if (decisionIdStr != null)
                decisionId = Integer.parseInt(decisionIdStr);
            String decisionValue = getFormParameterSafely(postDecoder, "decisionValue");

            Player resourceOwner = resolveGameParticipant(request, participantId, gameId);

            SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);
            if (gameMediator == null)
                throw new HttpProcessingException(404);

            gameMediator.setPlayerAutoPassSettings(resourceOwner.getName(), getAutoPassPhases(request));

            // #136: the engine work runs on the game engine pool, not on this Netty event-loop thread, so a slow step in
            // one game doesn't hold up the other connections this thread serves. Everything read from the request is
            // read above, before the hand-off.
            final Integer answeredDecisionId = decisionId;
            GameEngineExecutor.execute(() -> answerAndPoll(gameMediator, resourceOwner, channelNumber, answeredDecisionId, decisionValue, responseWriter));
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void answerAndPoll(SwccgGameMediator gameMediator, Player resourceOwner, int channelNumber, Integer decisionId,
                               String decisionValue, ResponseWriter responseWriter) {
        try {
            if (decisionId != null)
                gameMediator.playerAnswered(resourceOwner, channelNumber, decisionId, decisionValue);

            GameCommunicationChannel pollableResource = gameMediator.getCommunicationChannel(resourceOwner, channelNumber);
            GameUpdateLongPollingResource pollingResource = new GameUpdateLongPollingResource(pollableResource, channelNumber, gameMediator, resourceOwner, responseWriter);
            _longPollingSystem.processLongPollingResource(pollingResource, pollableResource);
        } catch (SubscriptionConflictException exp) {
            responseWriter.writeError(409);
        } catch (PrivateInformationException e) {
            responseWriter.writeError(403);
        } catch (SubscriptionExpiredException e) {
            responseWriter.writeError(410);
        } catch (RuntimeException e) {
            LOG.error("Error processing a game answer", e);
            responseWriter.writeError(500);
        }
    }

    private class GameUpdateLongPollingResource implements LongPollingResource {
        private final GameCommunicationChannel _gameCommunicationChannel;
        private final SwccgGameMediator _gameMediator;
        private final Player _resourceOwner;
        private final int _channelNumber;
        private final ResponseWriter _responseWriter;
        private boolean _processed;

        private GameUpdateLongPollingResource(GameCommunicationChannel gameCommunicationChannel, int channelNumber, SwccgGameMediator gameMediator, Player resourceOwner, ResponseWriter responseWriter) {
            _gameCommunicationChannel = gameCommunicationChannel;
            _channelNumber = channelNumber;
            _gameMediator = gameMediator;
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
                    Element update = doc.createElement("update");

                    _gameMediator.processVisitor(_gameCommunicationChannel, _channelNumber, _resourceOwner.getName(), new SerializationVisitor(doc, update));

                    doc.appendChild(update);

                    _responseWriter.writeXmlResponse(doc);
                } catch (Exception e) {
                    _responseWriter.writeError(500);
                }
                _processed = true;
            }
        }

    }

    private void cancel(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);
            if (gameMediator == null)
                throw new HttpProcessingException(404);

            gameMediator.cancel(resourceOwner);

            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    /**
     * Which question the server waits for from this player, and whether the player is still in the game. A page with an open
     * question does not poll, so this tells it when the question ended without its answer. It takes no events and never waits
     * for the engine: while a game is busy the answer says so, and the page asks again later.
     */
    private void getQuestionStatus(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        Player resourceOwner = resolveGameParticipant(request, getQueryParameterSafely(new QueryStringDecoder(request.uri()), "participantId"), gameId);
        SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);
        if (gameMediator == null)
            throw new HttpProcessingException(404);

        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element element = doc.createElement("status");
        doc.appendChild(element);
        SwccgGameMediator.QuestionStatus status = gameMediator.getQuestionStatus(resourceOwner.getName());
        if (status == null) {
            element.setAttribute("busy", "true");
        } else {
            element.setAttribute("question", status.question() == null ? "" : status.question().toString());
            element.setAttribute("in", String.valueOf(status.in()));
            element.setAttribute("again", String.valueOf(status.mayEndWithoutThem()));
        }
        responseWriter.writeXmlResponse(doc);
    }

    /**
     * GET and POST /game/(game id)/passing: the player's own passes in advance (docs/passing.md), read or changed; both
     * answer with all of them as JSON. Only for the player's own seat, also when an administrator asks. It never waits for
     * an answer being worked out.
     */
    private void passing(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        boolean change = request.method() == HttpMethod.POST;
        HttpPostRequestDecoder form = change ? new HttpPostRequestDecoder(request) : null;
        try {
            String participantId = !isTest() ? null : change ? getFormParameterSafely(form, "participantId")
                    : getQueryParameterSafely(new QueryStringDecoder(request.uri()), "participantId");
            Player player = resolveGameParticipant(request, participantId, gameId);
            SwccgGameMediator game = _swccgoServer.getGameById(gameId);
            if (game == null)
                throw new HttpProcessingException(404);
            String seat = player.getName();
            if (game.getPassing(seat) == null)
                throw new HttpProcessingException(403);
            Integer account = player instanceof com.gempukku.swccgo.guest.GuestSeatPlayer guest
                    ? guest.getAccount() == null ? null : Integer.valueOf(_playerDao.getPlayer(guest.getAccount()).getId()) : Integer.valueOf(player.getId());
            if (change)
                _passing.change(game, seat, account, getFormParameterSafely(form, "do"), getFormParameterSafely(form, "card"),
                        getFormParameterSafely(form, "value"), "true".equals(getFormParameterSafely(form, "keep")));
            responseWriter.writeJsonResponse(_passing.state(game, seat, account));
        } finally {
            if (form != null)
                form.destroy();
        }
    }

    private void concede(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");

            Player resourceOwner = resolveGameParticipant(request, participantId, gameId);

            SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);
            if (gameMediator == null)
                throw new HttpProcessingException(404);

            gameMediator.concede(resourceOwner);

            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void extendGameTimer(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            String minutesStr = getFormParameterSafely(postDecoder, "minutesToExtend");
            int minutes = Integer.parseInt(minutesStr);
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);
            if (gameMediator == null)
                throw new HttpProcessingException(404);

            gameMediator.extendGameTimer(resourceOwner, minutes);

            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void disableActionTimer(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);

            SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);
            if (gameMediator == null)
                throw new HttpProcessingException(404);

            gameMediator.disableActionTimer(resourceOwner);

            responseWriter.writeXmlResponse(null);
        }
        finally {
            postDecoder.destroy();
        }
    }

    private void getCardInfo(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        String cardIdStr = getQueryParameterSafely(queryDecoder, "cardId");
        if (cardIdStr.startsWith("extra") || cardIdStr.equals("anim")) {
            responseWriter.writeHtmlResponse("");
        } else {
            int cardId = Integer.parseInt(cardIdStr);

            Player resourceOwner = resolveGameParticipant(request, participantId, gameId);

            SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);
            if (gameMediator == null)
                throw new HttpProcessingException(404);

            responseWriter.writeHtmlResponse(gameMediator.produceCardInfo(resourceOwner, cardId));
        }
    }

    /**
     * The game text of a card id, for the inspector. It is asked by the id that the page was sent, never by the card's
     * number in the game, so it cannot tell which card a face-down card is.
     */
    private void getCardDetails(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        Player resourceOwner = resolveGameParticipant(request, getQueryParameterSafely(queryDecoder, "participantId"), gameId);
        if (_swccgoServer.getGameById(gameId) == null)
            throw new HttpProcessingException(404);
        boolean mayPlaytest = resourceOwner.hasType(Player.Type.ADMIN) || resourceOwner.hasType(Player.Type.PLAYTESTER);
        CardDetails details = CardDetails.of(_library, _formatLibrary.getAllFormats().values(),
                getQueryParameterSafely(queryDecoder, "blueprintId"), mayPlaytest);
        if (details == null || CardDetails.isCampaignCard(details.id())
                && !CardDetails.allows(_swccgoServer.getGameById(gameId).getFormat(), details.id()))
            throw new HttpProcessingException(404);
        responseWriter.writeJsonResponse(DeckRequestHandler.cardDetailsJson(details).toString());
    }

    private void getGameState(HttpRequest request, String gameId, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");

        Player resourceOwner = resolveGameParticipant(request, participantId, gameId);

        SwccgGameMediator gameMediator = _swccgoServer.getGameById(gameId);

        if (gameMediator == null)
            throw new HttpProcessingException(404);

        gameMediator.setPlayerAutoPassSettings(resourceOwner.getName(), getAutoPassPhases(request));

        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        Document doc = documentBuilder.newDocument();
        Element gameState = doc.createElement("gameState");

        try {
            gameMediator.signupUserForGame(resourceOwner, new SerializationVisitor(doc, gameState));
        } catch (PrivateInformationException e) {
            throw new HttpProcessingException(403);
        }

        if (gameMediator.getGameRulesSummary() != null)
            gameState.setAttribute("rules", gameMediator.getGameRulesSummary());
        // swccg-guild/work#89: a sabacc table's dealer and art
        if (gameMediator.getSabaccTableInfo() != null)
            gameState.setAttribute("sabacc", gameMediator.getSabaccTableInfo());
        // a Podrace has its own page
        if (gameMediator.getPodraceInfo() != null)
            gameState.setAttribute("podrace", gameMediator.getPodraceInfo());
        // and so has a lightsaber match
        if (gameMediator.getLightsaberInfo() != null)
            gameState.setAttribute("lightsaber", gameMediator.getLightsaberInfo());
        // and a Senate debate
        if (gameMediator.getSenateInfo() != null)
            gameState.setAttribute("senate", gameMediator.getSenateInfo());
        // and a Senate battle
        if (gameMediator.getSenateBattleInfo() != null)
            gameState.setAttribute("senatebattle", gameMediator.getSenateBattleInfo());
        // and an asteroid dogfight
        if (gameMediator.getAsteroidInfo() != null)
            gameState.setAttribute("asteroids", gameMediator.getAsteroidInfo());
        // and Never Tell Me The Odds
        if (gameMediator.getOddsInfo() != null)
            gameState.setAttribute("odds", gameMediator.getOddsInfo());
        doc.appendChild(gameState);

        responseWriter.writeXmlResponse(doc);
    }

    private Set<Phase> getAutoPassPhases(HttpRequest request) {
        ServerCookieDecoder cookieDecoder = ServerCookieDecoder.STRICT;
        String cookieHeader = request.headers().get(HttpHeaderNames.COOKIE);
        if (cookieHeader != null) {
            Set<Cookie> cookies = cookieDecoder.decode(cookieHeader);
            for (Cookie cookie : cookies) {
                if (cookie.name().equals("autoPassPhases")) {
                    final String[] phases = cookie.value().split("0");
                    Set<Phase> result = new HashSet<Phase>();
                    for (String phase : phases)
                        result.add(Phase.valueOf(phase));
                    return result;
                }
            }
            for (Cookie cookie : cookies) {
                if (cookie.name().equals("autoPass") && cookie.value().equals("false"))
                    return Collections.emptySet();
            }
        }
        return _autoPassDefault;
    }

    private class SerializationVisitor implements ParticipantCommunicationVisitor {
        private final Document _doc;
        private final Element _element;
        private final EventSerializer _eventSerializer = new EventSerializer();

        private SerializationVisitor(Document doc, Element element) {
            _doc = doc;
            _element = element;
        }

        @Override
        public void visitChannelNumber(int channelNumber) {
            _element.setAttribute("cn", String.valueOf(channelNumber));
        }

        @Override
        public void visitGameEvent(GameEvent gameEvent) {
            _element.appendChild(_eventSerializer.serializeEvent(_doc, gameEvent));
        }

        @Override
        public void visitClock(Map<String, Integer> secondsLeft) {
            _element.appendChild(serializeClocks(_doc, secondsLeft));
        }
    }

    private Node serializeClocks(Document doc, Map<String, Integer> secondsLeft) {
        Element clocks = doc.createElement("clocks");
        for (Map.Entry<String, Integer> userClock : secondsLeft.entrySet()) {
            Element clock = doc.createElement("clock");
            clock.setAttribute("participantId", userClock.getKey());
            clock.appendChild(doc.createTextNode(userClock.getValue().toString()));
            clocks.appendChild(clock);
        }

        return clocks;
    }
}
