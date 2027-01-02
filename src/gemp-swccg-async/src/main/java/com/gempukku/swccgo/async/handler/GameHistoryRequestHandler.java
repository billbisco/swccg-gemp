package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.service.PlayerCard;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.db.BigGameDAO;
import com.gempukku.swccgo.db.GameHistoryFilter;
import com.gempukku.swccgo.db.vo.GameHistoryEntry;
import com.gempukku.swccgo.game.GameHistoryService;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.podrace.eight.RaceRecords;
import com.gempukku.swccgo.sabacc.full.FullTableRecords;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GameHistoryRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private GameHistoryService _gameHistoryService;
    private com.gempukku.swccgo.game.GameRecorder _gameRecorder;

    public GameHistoryRequestHandler(Map<Type, Object> context) {
        super(context);

        _gameHistoryService = extractObject(context, GameHistoryService.class);
        _gameRecorder = (com.gempukku.swccgo.game.GameRecorder) context.get(com.gempukku.swccgo.game.GameRecorder.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if ("".equals(uri) && request.method() == HttpMethod.GET) {
            getGameHistory(request, responseWriter);
        } else if ("/filters".equals(uri) && request.method() == HttpMethod.GET) {
            getFilterOptions(request, responseWriter);
        } else if ("/big".equals(uri) && request.method() == HttpMethod.GET) {
            getBigGames(request, responseWriter);
        } else {
            responseWriter.writeError(404);
        }
    }

    /**
     * GET /gameHistory/big?start=&count= : the player's games for more than two players, newest first, as JSON:
     * {playerId, total, games: [{mode, format, event, start, end, place, places, deckName, recordingId, players: [{name,
     * place, team, side, bot, outBecause, me}]}]}, the players by place. They are not in the list above and count for
     * nothing (docs/multiplayer.md). recordingId is only the player's own.
     */
    private void getBigGames(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        int start = parseInt(getQueryParameterSafely(queryDecoder, "start"), 0);
        int count = parseInt(getQueryParameterSafely(queryDecoder, "count"), GameHistoryService.DEFAULT_HISTORY_PAGE_SIZE);
        if (start < 0 || count < 1 || count > GameHistoryService.MAX_HISTORY_PAGE_SIZE)
            throw new HttpProcessingException(400);
        Player owner = getResourceOwnerSafely(request, getQueryParameterSafely(queryDecoder, "participantId"));

        List<Map<String, Object>> games = new ArrayList<>();
        for (BigGameDAO.Game game : _gameHistoryService.getBigGames(owner, start, count)) {
            SeatPlan.Mode mode = SeatPlan.Mode.of(game.mode());
            Map<String, Object> shown = new LinkedHashMap<>();
            shown.put("mode", mode != null ? mode.getLabel() : FullTableRecords.MODE.equals(game.mode()) ? "Sabacc for up to eight" : RaceRecords.MODE.equals(game.mode()) ? "Podracing for up to eight" : game.mode());
            shown.put("format", game.formatName());
            shown.put("event", game.event());
            shown.put("start", game.start().getTime());
            shown.put("end", game.end().getTime());
            shown.put("places", (int) game.seats().stream().map(BigGameDAO.Seat::team).distinct().count());
            List<Map<String, Object>> players = new ArrayList<>();
            List<BigGameDAO.Seat> byPlace = new ArrayList<>(game.seats());
            byPlace.sort(Comparator.comparing(BigGameDAO.Seat::place));
            boolean found = false;
            for (BigGameDAO.Seat seat : byPlace) {
                boolean me = !found && seat.playerId() != null && seat.playerId() == owner.getId();
                if (me) {
                    found = true;
                    shown.put("place", seat.place());
                    shown.put("deckName", seat.deckName());
                    shown.put("recordingId", historyReplay(String.valueOf(owner.getId()), seat.recordingId()));
                }
                Map<String, Object> player = new LinkedHashMap<>();
                player.put("name", seat.player());
                player.put("place", seat.place());
                player.put("team", seat.team());
                player.put("side", seat.side());
                player.put("bot", seat.bot());
                player.put("outBecause", seat.outBecause());
                player.put("me", me);
                players.add(player);
            }
            shown.put("players", players);
            games.add(shown);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("playerId", owner.getName());
        result.put("total", _gameHistoryService.getBigGameCount(owner));
        result.put("games", games);
        responseWriter.writeJsonResponse(JSON.toJSONString(result));
    }

    /**
     * GET /gameHistory?start=&count=[&format=][&opponent=][&opponentExact=true][&event=][&side=Dark|Light]
     * [&result=W|L][&from=yyyy-MM-dd][&to=yyyy-MM-dd]
     * <p>
     * The player's games, newest first.  start defaults to 0 and count to 25 (at most 100).  The filters are optional:
     * format is an exact format name; opponent and event match the start of the name ignoring case (event=casual means
     * casual games); side is the side the player played; from/to are inclusive UTC days on which the game ended.
     * <p>
     * The root carries count (games matching the filters), total (all the player's games), start and pageSize.  Each
     * historyEntry keeps its original attributes and adds result (W/L), opponent, mySide, winnerSide, leagueType (for
     * league games) and deckName (the player's own deck, whether or not a replay was kept).
     */
    private void getGameHistory(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        String participantId = getQueryParameterSafely(queryDecoder, "participantId");
        int start = parseInt(getQueryParameterSafely(queryDecoder, "start"), 0);
        int count = parseInt(getQueryParameterSafely(queryDecoder, "count"), GameHistoryService.DEFAULT_HISTORY_PAGE_SIZE);

        if (start < 0 || count < 1 || count > GameHistoryService.MAX_HISTORY_PAGE_SIZE)
            throw new HttpProcessingException(400);

        GameHistoryFilter filter = new GameHistoryFilter(
                getQueryParameterSafely(queryDecoder, "format"),
                getQueryParameterSafely(queryDecoder, "opponent"),
                "true".equalsIgnoreCase(getQueryParameterSafely(queryDecoder, "opponentExact")),
                getQueryParameterSafely(queryDecoder, "event"),
                getQueryParameterSafely(queryDecoder, "side"),
                getQueryParameterSafely(queryDecoder, "result"),
                parseDay(getQueryParameterSafely(queryDecoder, "from")),
                parseDay(getQueryParameterSafely(queryDecoder, "to")));
        String problem = filter.validate();
        if (problem != null)
            throw new HttpProcessingException(400, problem);

        Player resourceOwner = getResourceOwnerSafely(request, participantId);
        String me = resourceOwner.getName();

        GameHistoryService.HistoryPage page = _gameHistoryService.getGameHistoryPage(resourceOwner, filter, start, count);

        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
        Document doc = documentBuilder.newDocument();
        Element gameHistory = doc.createElement("gameHistory");
        gameHistory.setAttribute("count", String.valueOf(page.matching()));
        gameHistory.setAttribute("total", String.valueOf(page.total()));
        gameHistory.setAttribute("start", String.valueOf(page.start()));
        gameHistory.setAttribute("pageSize", String.valueOf(page.count()));
        gameHistory.setAttribute("playerId", me);

        for (GameHistoryEntry gameHistoryEntry : page.entries()) {
            Element historyEntry = doc.createElement("historyEntry");
            historyEntry.setAttribute("winner", gameHistoryEntry.getWinner());
            historyEntry.setAttribute("winnerDeckArchetype", nullToEmpty(gameHistoryEntry.getwinnerDeckArchetype()));
            historyEntry.setAttribute("loser", gameHistoryEntry.getLoser());
            historyEntry.setAttribute("loserDeckArchetype", nullToEmpty(gameHistoryEntry.getloserDeckArchetype()));

            historyEntry.setAttribute("winReason", gameHistoryEntry.getWinReason());
            historyEntry.setAttribute("loseReason", gameHistoryEntry.getLoseReason());

            if (gameHistoryEntry.getFormatName() != null)
                historyEntry.setAttribute("formatName", gameHistoryEntry.getFormatName());
            String tournament = gameHistoryEntry.getTournament();
            if (tournament != null)
                historyEntry.setAttribute("tournament", tournament);
            String leagueType = gameHistoryEntry.getLeagueType();
            if (leagueType != null && !leagueType.isEmpty())
                historyEntry.setAttribute("leagueType", leagueType);

            boolean won = me.equals(gameHistoryEntry.getWinner());
            historyEntry.setAttribute("result", won ? GameHistoryFilter.WON : GameHistoryFilter.LOST);
            historyEntry.setAttribute("opponent", won ? gameHistoryEntry.getLoser() : gameHistoryEntry.getWinner());
            // #264 AC6: the opponent's player id for the player menu (null for bots and guests)
            Integer opponentId = won ? gameHistoryEntry.getLoserId() : gameHistoryEntry.getWinnerId();
            if (opponentId != null && PlayerCard.PLAYER.equals(PlayerCard.kind(won ? gameHistoryEntry.getLoser() : gameHistoryEntry.getWinner())))
                historyEntry.setAttribute("opponentPlayerId", String.valueOf(opponentId));
            String mySide = gameHistoryEntry.getSideOf(me);
            if (mySide != null)
                historyEntry.setAttribute("mySide", mySide);
            if (gameHistoryEntry.getWinnerSide() != null)
                historyEntry.setAttribute("winnerSide", gameHistoryEntry.getWinnerSide());

            String deckName = won ? gameHistoryEntry.getWinnerDeckName() : gameHistoryEntry.getLoserDeckName();
            if (deckName != null)
                historyEntry.setAttribute("deckName", deckName);
            // the replay link stays as before: only the player's own recording of their own game
            String recordingId = won ? gameHistoryEntry.getWinnerRecording() : gameHistoryEntry.getLoserRecording();
            if (recordingId != null)
                historyEntry.setAttribute("gameRecordingId", historyReplay(String.valueOf(resourceOwner.getId()), recordingId));

            historyEntry.setAttribute("startTime", String.valueOf(gameHistoryEntry.getStartTime().getTime()));
            historyEntry.setAttribute("endTime", String.valueOf(gameHistoryEntry.getEndTime().getTime()));

            gameHistory.appendChild(historyEntry);
        }

        doc.appendChild(gameHistory);

        responseWriter.writeXmlResponse(doc);
    }

    /** GET /gameHistory/filters -> {"formats": [...most played first], "events": [...most recent first, max 100]} */
    private void getFilterOptions(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        QueryStringDecoder queryDecoder = new QueryStringDecoder(request.uri());
        Player resourceOwner = getResourceOwnerSafely(request, getQueryParameterSafely(queryDecoder, "participantId"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("formats", _gameHistoryService.getGameHistoryFormats(resourceOwner));
        result.put("events", _gameHistoryService.getGameHistoryEvents(resourceOwner));
        responseWriter.writeJsonResponse(JSON.toJSONString(result));
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    static int parseInt(String value, int fallback) throws HttpProcessingException {
        if (value == null || value.isBlank())
            return fallback;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exp) {
            throw new HttpProcessingException(400);
        }
    }

    /** A tournament seat recording has its own id. Every other recording is opened through the shared game link. */
    private String historyReplay(String folder, String recordingId) {
        if (_gameRecorder == null)
            return recordingId;
        String link = _gameRecorder.ownReplayLink(folder, recordingId);
        return link != null && link.startsWith(com.gempukku.swccgo.game.GameRecorder.GAME_LINK + "$") ? recordingId : link;
    }

    static LocalDate parseDay(String value) throws HttpProcessingException {
        if (value == null || value.isBlank())
            return null;
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException exp) {
            throw new HttpProcessingException(400, "Dates must be given as yyyy-MM-dd.");
        }
    }
}
