package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.watch.LookCheck;
import com.gempukku.swccgo.watch.LookChecks;
import com.gempukku.swccgo.watch.LookGames;
import com.gempukku.swccgo.watch.LookResults;
import com.gempukku.swccgo.watch.LookTable;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The look checks: open a prepared board in the real game page and say whether it looks right (lookchecks.html).
 * Test server only, behind the same two locks as the watch scenarios: 404 unless the flag is on and the host is not Play.
 */
public class LookCheckRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final LookGames _games;
    private final LookResults _results;

    public LookCheckRequestHandler(Map<Type, Object> context) {
        // Beside the replays: that folder outlives a deploy
        this(context, new LookResults(Path.of(ApplicationConfiguration.getProperty("application.root"), "replays", "lookchecks", "results.jsonl")));
    }

    LookCheckRequestHandler(Map<Type, Object> context, LookResults results) {
        super(context);
        _games = new LookGames(extractObject(context, SwccgoServer.class), extractObject(context, SwccgoFormatLibrary.class));
        _results = results;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (!RootUriRequestHandler.watchScenariosEnabled() || RootUriRequestHandler.isPlayHost(request))
            throw new HttpProcessingException(404);
        if (request.method() == HttpMethod.GET)
            get(uri, request, responseWriter);
        else if (request.method() == HttpMethod.POST)
            post(uri, request, responseWriter);
        else
            responseWriter.writeError(404);
    }

    private void get(String uri, HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Map<String, List<String>> query = new QueryStringDecoder(request.uri()).parameters();
        Player player = getResourceOwnerSafely(request, first(query, "participantId"));
        boolean admin = player.hasType(Player.Type.ADMIN);
        switch (path(uri)) {
            case "" -> {
                Map<String, Map<String, Object>> latest = _results.latest();
                List<Map<String, Object>> checks = new ArrayList<>();
                for (LookCheck check : LookChecks.all()) {
                    Map<String, Object> row = describe(check);
                    row.put("last", latest.get(check.id()));
                    checks.add(row);
                }
                write(responseWriter, Map.of("checks", checks, "admin", admin));
            }
            case "/game" -> {
                String gameId = first(query, "gameId");
                LookCheck check = _games.check(gameId, player.getName());
                if (check == null)
                    throw new HttpProcessingException(404);
                Map<String, Object> row = describe(check);
                row.put("otherSide", _games.side(gameId, player.getName()) != check.side());
                row.put("step", _games.currentStep(gameId, player.getName()));
                write(responseWriter, row);
            }
            case "/results" -> {
                if (!admin)
                    throw new HttpProcessingException(403);
                write(responseWriter, Map.of("results", _results.all()));
            }
            default -> responseWriter.writeError(404);
        }
    }

    private void post(String uri, HttpRequest request, ResponseWriter responseWriter) throws Exception {
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            Player player = getResourceOwnerSafely(request, getFormParameterSafely(form, "participantId"));
            String name = player.getName();
            String gameId = getFormParameterSafely(form, "gameId");
            switch (path(uri)) {
                case "/open" -> {
                    LookCheck check = LookChecks.byId(getFormParameterSafely(form, "id"));
                    if (check == null)
                        throw new HttpProcessingException(404);
                    String side = getFormParameterSafely(form, "side");
                    write(responseWriter, Map.of("gameId", _games.open(check, name,
                            "light".equals(side) ? Side.LIGHT : "dark".equals(side) ? Side.DARK : check.side())));
                }
                case "/next" -> {
                    if (_games.check(gameId, name) == null)
                        throw new HttpProcessingException(404);
                    Map<String, Object> answer = new LinkedHashMap<>();
                    LookTable.Reply reply = _games.next(gameId, name,
                            Boolean.parseBoolean(getFormParameterSafely(form, "finishing")));
                    if (reply != null) {
                        answer.put("decisionId", reply.decisionId());
                        answer.put("answer", reply.answer());
                    }
                    answer.put("step", _games.currentStep(gameId, name));
                    write(responseWriter, answer);
                }
                case "/answering" -> {
                    _games.answering(gameId, name, getFormParameterSafely(form, "answer"));
                    write(responseWriter, Map.of("noted", true));
                }
                case "/result" -> {
                    LookCheck check = _games.check(gameId, name);
                    String looksRight = getFormParameterSafely(form, "looksRight");
                    if (check == null || looksRight == null)
                        throw new HttpProcessingException(check == null ? 404 : 400);
                    _results.add(check.id(), name, gameId, Boolean.parseBoolean(looksRight), getFormParameterSafely(form, "note"),
                            Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
                    write(responseWriter, Map.of("saved", true));
                }
                default -> responseWriter.writeError(404);
            }
        } finally {
            form.destroy();
        }
    }

    private static Map<String, Object> describe(LookCheck check) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", check.id());
        row.put("title", check.title());
        row.put("cards", check.cardIds());
        row.put("why", check.why());
        row.put("side", check.side().name());
        List<String> steps = new ArrayList<>();
        for (LookCheck.Step step : check.steps())
            steps.add(step.text());
        row.put("steps", steps);
        row.put("shouldSee", check.shouldSee());
        return row;
    }

    private static String path(String uri) {
        String path = uri.contains("?") ? uri.substring(0, uri.indexOf('?')) : uri;
        return "/".equals(path) ? "" : path;
    }

    private static String first(Map<String, List<String>> query, String name) {
        List<String> values = query.get(name);
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    private static void write(ResponseWriter responseWriter, Object answer) {
        responseWriter.writeJsonResponse(JSON.toJSONString(answer));
    }
}
