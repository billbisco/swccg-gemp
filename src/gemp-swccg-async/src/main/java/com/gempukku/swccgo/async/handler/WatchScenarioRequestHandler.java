package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.db.LoginInvalidException;
import com.gempukku.swccgo.db.RegisterNotAllowedException;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.watch.BattleDamageWatch;
import com.gempukku.swccgo.watch.GameScenario;
import com.gempukku.swccgo.watch.GameScenarios;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.lang.reflect.Type;
import java.util.Map;

/** Test-only list and start for watch scenarios. 404 unless the flag is on and the host is not Play. */
public class WatchScenarioRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final SwccgoServer _swccgoServer;
    private final SwccgoFormatLibrary _formatLibrary;
    private final SwccgCardBlueprintLibrary _library;

    public WatchScenarioRequestHandler(Map<Type, Object> context) {
        super(context);
        _swccgoServer = extractObject(context, SwccgoServer.class);
        _formatLibrary = extractObject(context, SwccgoFormatLibrary.class);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (!RootUriRequestHandler.watchScenariosEnabled() || RootUriRequestHandler.isPlayHost(request))
            throw new HttpProcessingException(404);
        if ((uri.isEmpty() || "/".equals(uri)) && request.method() == HttpMethod.GET) {
            list(responseWriter);
        } else if ((uri.isEmpty() || "/".equals(uri) || "/start".equals(uri)) && request.method() == HttpMethod.POST) {
            start(request, responseWriter);
        } else {
            responseWriter.writeError(404);
        }
    }

    private void list(ResponseWriter responseWriter) throws Exception {
        DocumentBuilder documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = documentBuilder.newDocument();
        Element root = doc.createElement("watchScenarios");
        for (GameScenario scenario : GameScenarios.all()) {
            Element row = doc.createElement("scenario");
            row.setAttribute("id", scenario.id());
            row.setAttribute("name", scenario.name());
            root.appendChild(row);
        }
        doc.appendChild(root);
        responseWriter.writeXmlResponse(doc);
    }

    private void start(HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
        try {
            String participantId = getFormParameterSafely(postDecoder, "participantId");
            if (participantId == null)
                participantId = getQueryParameterSafely(new QueryStringDecoder(request.uri()), "participantId");
            Player resourceOwner = getResourceOwnerSafely(request, participantId);
            String checkpoint = getFormParameterSafely(postDecoder, "checkpoint");
            if (checkpoint == null || checkpoint.isEmpty())
                checkpoint = getQueryParameterSafely(new QueryStringDecoder(request.uri()), "checkpoint");
            if (checkpoint == null || checkpoint.isEmpty())
                checkpoint = "watch";
            String human = resourceOwner.getName();
            if (human != null && human.equalsIgnoreCase(BattleDamageWatch.DRIVER_NAME))
                throw new HttpProcessingException(409);
            ensureDriverAccount();
            String gameId = BattleDamageWatch.start(_swccgoServer, _formatLibrary, _library, human, checkpoint);
            DocumentBuilder documentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = documentBuilder.newDocument();
            Element game = doc.createElement("game");
            game.setAttribute("id", gameId);
            doc.appendChild(game);
            responseWriter.writeXmlResponse(doc);
        }
        finally {
            postDecoder.destroy();
        }
    }

    /**
     * The award writer stores nothing unless both seats are accounts, and it stores nothing
     * when both seats are the same account. This seat has no password anyone knows.
     */
    private void ensureDriverAccount() throws Exception {
        Player existing = _playerDao.getPlayer(BattleDamageWatch.DRIVER_NAME, true);
        if (existing != null && BattleDamageWatch.DRIVER_NAME.equals(existing.getName()))
            return;
        if (existing != null)
            throw new HttpProcessingException(409);
        try {
            Player created = _authService.createPlayerWithoutPassword(BattleDamageWatch.DRIVER_NAME, "127.0.0.1");
            if (created == null)
                throw new HttpProcessingException(409);
        } catch (LoginInvalidException | RegisterNotAllowedException ex) {
            throw new HttpProcessingException(409);
        }
    }
}
