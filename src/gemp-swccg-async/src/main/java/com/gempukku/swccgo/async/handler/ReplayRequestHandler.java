package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.CardDetails;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.util.AsciiString;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static io.netty.handler.codec.http.HttpHeaderNames.CONTENT_TYPE;

public class ReplayRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final GameRecorder _gameRecorder;
    private final SwccgCardBlueprintLibrary _library;
    private final SwccgoFormatLibrary _formatLibrary;

    private static final Logger _log = LogManager.getLogger(ReplayRequestHandler.class);

    public ReplayRequestHandler(Map<Type, Object> context) {
        super(context);

        _gameRecorder = extractObject(context, GameRecorder.class);
        _library = (SwccgCardBlueprintLibrary) context.get(SwccgCardBlueprintLibrary.class);
        _formatLibrary = (SwccgoFormatLibrary) context.get(SwccgoFormatLibrary.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (uri.startsWith("/") && request.method() == HttpMethod.GET) {
            String replayId = decoded(uri.substring(1));
            if (replayId.equals("cardDetails")) {
                getCardDetails(request, responseWriter);
                return;
            }

            boolean rulesOnly = replayId.endsWith("/rules");
            if (rulesOnly)
                replayId = replayId.substring(0, replayId.length() - "/rules".length());
            boolean viewsOnly = replayId.endsWith("/views");
            if (viewsOnly)
                replayId = replayId.substring(0, replayId.length() - "/views".length());
            if (!replayId.contains("$"))
                throw new HttpProcessingException(404);
            // What names a file must stay in the folder of the replays
            if (replayId.chars().anyMatch(c -> c < ' ' || "./\\".indexOf(c) >= 0))
                throw new HttpProcessingException(404);

            final String[] split = replayId.split("\\$");
            if (split.length != 2)
                throw new HttpProcessingException(404);
            // A game link (~game$<game id>) opens the view named in the query; without one, the public view
            final String view = GameRecorder.GAME_LINK.equals(split[0])
                    ? getQueryParameterSafely(new QueryStringDecoder(request.uri()), "view") : null;
            final String viewer = getLoggedUser(request);
            final boolean seeAll = seesEveryView(viewer);

            if (viewsOnly) {
                String views = GameRecorder.GAME_LINK.equals(split[0]) ? _gameRecorder.getGameViews(split[1], viewer, seeAll) : null;
                if (views == null)
                    throw new HttpProcessingException(404);
                responseWriter.writeJsonResponse(views);
                return;
            }

            if (rulesOnly) {
                try {
                    String rules = _gameRecorder.getRecordedRules(split[0], split[1], view, viewer, seeAll);
                    responseWriter.writeJsonResponse(rules.isEmpty() ? "{}" : rules);
                } catch (IOException exp) {
                    throw new HttpProcessingException(404);
                }
                return;
            }

            if ("scenario".equals(split[0]) && "battle-damage-30".equals(split[1])) {
                Map<AsciiString, String> headers = new HashMap<>();
                headers.put(CONTENT_TYPE, "text/xml; charset=UTF-8");
                responseWriter.writeByteResponse(battleDamageScenario().getBytes(StandardCharsets.UTF_8), headers);
                return;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            final InputStream recordedGame = _gameRecorder.getRecordedGame(split[0], split[1], view, viewer, seeAll);
            try (recordedGame) {
                if (recordedGame == null)
                    throw new HttpProcessingException(404);
                byte[] bytes = new byte[1024];
                int count;
                while ((count = recordedGame.read(bytes)) != -1)
                    baos.write(bytes, 0, count);
            } catch (IOException exp) {
                _log.error("Error 404 response for " + request.uri(), exp);
                throw new HttpProcessingException(404);
            }

            Map<AsciiString, String> headers = new HashMap<>();
            headers.put(CONTENT_TYPE, "application/html; charset=UTF-8");

            responseWriter.writeByteResponse(baos.toByteArray(), headers);
        } else {
            responseWriter.writeError(404);
        }
    }

    /**
     * The game text of a card id, for the inspector. Anybody with the link sees a replay, so this needs no sign-in either;
     * a card that is only being playtested has no answer here.
     */
    private void getCardDetails(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        CardDetails details = CardDetails.of(_library, _formatLibrary.getAllFormats().values(),
                getQueryParameterSafely(new QueryStringDecoder(request.uri()), "blueprintId"), false);
        if (details == null)
            throw new HttpProcessingException(404);
        responseWriter.writeJsonResponse(DeckRequestHandler.cardDetailsJson(details).toString());
    }

    /** A site admin, or a league admin, may open every view of a tournament game that is still being played. */
    private boolean seesEveryView(String viewer) {
        if (viewer == null)
            return false;
        com.gempukku.swccgo.game.Player player = _playerDao.getPlayer(viewer);
        return player != null && (player.hasType(com.gempukku.swccgo.game.Player.Type.ADMIN)
                || player.hasType(com.gempukku.swccgo.game.Player.Type.LEAGUE_ADMIN));
    }

    /** Pages write the "$" of a link as it is or as %24, and the server in front of this one does not always decode it. */
    private static String decoded(String id) throws HttpProcessingException {
        try {
            return QueryStringDecoder.decodeComponent(id.replace("+", "%2B"));
        } catch (IllegalArgumentException exp) {
            throw new HttpProcessingException(404);
        }
    }

    /** A replay of the three battle-damage steps. No login and no "Select OK". */
    private static String battleDamageScenario() {
        return "<gameReplay>"
                + "<ge type=\"P\" participantId=\"You\" allParticipantIds=\"You,WatchDriver\"/>"
                + "<ge type=\"ACH\" achievementId=\"got-him\" achievementName=\"Got Him!\" points=\"1\" metal=\"silver\"/>"
                + "<ge type=\"ACH\" achievementId=\"i-have-you-now\" achievementName=\"I Have You Now\" points=\"3\" metal=\"silver\"/>"
                + "<ge type=\"ACH\" achievementId=\"intensify-forward-firepower\" achievementName=\"Intensify Forward Firepower\" points=\"5\" metal=\"silver\"/>"
                + "</gameReplay>";
    }
}
