package com.gempukku.swccgo.odds;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.junit.Assume;
import org.junit.Test;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * The page of Never Tell Me The Odds against the real game engine, without the server: for looking at the page and
 * playing it in a browser while working on it. It does nothing unless ODDS_PREVIEW_PORT is set:
 *
 * <pre>ODDS_PREVIEW_PORT=8765 mvn -pl gemp-swccg-server test -Dtest=OddsPreview</pre>
 *
 * Then open http://localhost:8765/odds.html?gameId=1 (a tutorial: gameId=tutorial). The person is the Light Side; there
 * is no chat, sign-in or bet. It stops after ODDS_PREVIEW_MINUTES (10).
 */
public class OddsPreview {
    private static final Path WEB = Paths.get("..", "gemp-swccg-async", "src", "main", "web");
    private final Map<String, OddsGame> _games = new HashMap<>();

    @Test
    public void serve() throws Exception {
        String port = System.getenv("ODDS_PREVIEW_PORT");
        Assume.assumeTrue("set ODDS_PREVIEW_PORT to look at the page", port != null);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", Integer.parseInt(port)), 0);
        server.createContext("/", this::handle);
        server.start();
        Thread.sleep(60_000L * Integer.parseInt(System.getenv().getOrDefault("ODDS_PREVIEW_MINUTES", "10")));
        server.stop(0);
    }

    private synchronized void handle(HttpExchange exchange) {
        try {
            String path = exchange.getRequestURI().getPath();
            if (path.startsWith("/gemp-swccg-server/odds/view/")) {
                OddsGame game = game(path.substring(path.lastIndexOf('/') + 1));
                send(exchange, 200, "application/json", JSON.toJSONString(OddsView.build(game.game, game.table, "{\"youId\":\"light\"}", OddsGame.LIGHT, game.feedback.getAwaitingDecision(OddsGame.LIGHT)),
                        SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue).getBytes(StandardCharsets.UTF_8));
            } else if (path.startsWith("/gemp-swccg-server/game/")) {
                OddsGame game = game(path.substring(path.lastIndexOf('/') + 1));
                Map<String, String> form = form(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                AwaitingDecision asked = game.feedback.getAwaitingDecision(OddsGame.LIGHT);
                if (form.containsKey("decisionId") && asked != null && String.valueOf(asked.getAwaitingDecisionId()).equals(form.get("decisionId")) && game.table.getWinner() == null)
                    game.answer(OddsGame.LIGHT, Integer.parseInt(form.get("decisionValue")));
                else if (!form.containsKey("decisionId") && "POST".equals(exchange.getRequestMethod()))
                    Thread.sleep(400);
                computersTurn(game);
                send(exchange, 200, "application/xml", "<gameState cn=\"1\"/>".getBytes(StandardCharsets.UTF_8));
            } else if (path.startsWith("/gemp-swccg-server/")) {
                send(exchange, 404, "text/plain", new byte[0]);
            } else {
                Path file = WEB.resolve(path.substring(1)).normalize();
                if (!file.startsWith(WEB.normalize()) || !Files.isRegularFile(file)) {
                    send(exchange, 404, "text/plain", new byte[0]);
                    return;
                }
                String name = file.getFileName().toString();
                send(exchange, 200, name.endsWith(".html") ? "text/html; charset=utf-8" : name.endsWith(".js") ? "text/javascript" : name.endsWith(".css") ? "text/css"
                        : name.endsWith(".webp") ? "image/webp" : name.endsWith(".mp3") ? "audio/mpeg" : name.endsWith(".woff") ? "font/woff" : "application/octet-stream", Files.readAllBytes(file));
            }
        } catch (Exception e) {
            e.printStackTrace();
            try {
                send(exchange, 500, "text/plain", String.valueOf(e).getBytes(StandardCharsets.UTF_8));
            } catch (Exception ignored) {
                // the browser has gone
            }
        }
    }

    private OddsGame game(String id) {
        return _games.computeIfAbsent(id, key -> {
            OddsGame game = new OddsGame(key.hashCode(), true, true, key.startsWith("tutorial"));
            computersTurn(game);
            return game;
        });
    }

    /** The computer answers until the person is asked. */
    private static void computersTurn(OddsGame game) {
        while (game.table.getWinner() == null && !game.asked().equals(OddsGame.LIGHT))
            game.answer(OddsGame.DARK, Integer.parseInt(game.players.get(OddsGame.DARK).decide(OddsGame.DARK, game.feedback.getAwaitingDecision(OddsGame.DARK), game.state())));
    }

    private static Map<String, String> form(String body) {
        Map<String, String> form = new HashMap<>();
        for (String pair : body.split("&")) {
            int at = pair.indexOf('=');
            if (at > 0)
                form.put(URLDecoder.decode(pair.substring(0, at), StandardCharsets.UTF_8), URLDecoder.decode(pair.substring(at + 1), StandardCharsets.UTF_8));
        }
        return form;
    }

    private static void send(HttpExchange exchange, int status, String type, byte[] body) throws java.io.IOException {
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        if (body.length > 0)
            exchange.getResponseBody().write(body);
        exchange.close();
    }
}
