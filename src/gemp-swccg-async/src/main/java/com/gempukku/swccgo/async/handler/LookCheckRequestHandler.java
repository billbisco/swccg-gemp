package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.ApplicationConfiguration;
import com.gempukku.swccgo.common.BlueprintModifiers;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgoServer;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.guest.GuestIdentity;
import com.gempukku.swccgo.guest.GuestLimits;
import com.gempukku.swccgo.guest.GuestSettings;
import com.gempukku.swccgo.guest.PlayNowGames;
import com.gempukku.swccgo.watch.LookCheck;
import com.gempukku.swccgo.watch.LookChecks;
import com.gempukku.swccgo.watch.LookGames;
import com.gempukku.swccgo.watch.LookResults;
import com.gempukku.swccgo.watch.LookTable;
import com.gempukku.swccgo.watch.TryCard;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.cookie.CookieHeaderNames;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The look checks: open a prepared board in the real game page and say whether it looks right (lookchecks.html), and
 * "Try this card": a board for any card by its id (try.html).
 * Test server only, behind the same two locks as the watch scenarios: 404 unless the flag is on and the host is not Play.
 * No sign-in is needed: a visitor without a session gets the guest cookie of Play now with their first game, sits as
 * "Light Side" or "Dark Side", and that cookie opens their own look check and nothing else.
 */
public class LookCheckRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    /** What a guest's answers are kept under. */
    static final String GUEST = "guest";
    private static final int GUEST_STARTS_PER_IP_PER_HOUR = 120;
    private static final int GUEST_STARTS_PER_HOUR = 600;

    private static final Logger LOG = LogManager.getLogger(LookCheckRequestHandler.class);

    private final LookGames _games;
    private final SwccgCardBlueprintLibrary _library;
    private final LookResults _results;
    private final GuestLimits _limits;

    /** @param owner the username or the guest id; null for a visitor who has opened nothing yet */
    private record Visitor(String owner, boolean guest, boolean admin) {
    }

    public LookCheckRequestHandler(Map<Type, Object> context) {
        // Beside the replays: that folder outlives a deploy
        this(context, new LookResults(Path.of(ApplicationConfiguration.getProperty("application.root"), "replays", "lookchecks", "results.jsonl")));
    }

    LookCheckRequestHandler(Map<Type, Object> context, LookResults results) {
        super(context);
        _games = new LookGames(extractObject(context, SwccgoServer.class), extractObject(context, SwccgoFormatLibrary.class),
                extractObject(context, PlayNowGames.class));
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
        _results = results;
        GuestSettings settings = extractObject(context, GuestSettings.class);
        // LookGames itself limits how many are open at once
        _limits = new GuestLimits(new GuestSettings(true, 0, Integer.MAX_VALUE, GUEST_STARTS_PER_IP_PER_HOUR, GUEST_STARTS_PER_HOUR,
                settings != null ? settings.ipAllowlist() : Set.of(), 0, 0, 0), System::currentTimeMillis);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (!RootUriRequestHandler.lookChecksOpen(request))
            throw new HttpProcessingException(404);
        if (request.method() == HttpMethod.GET)
            get(uri, request, responseWriter);
        else if (request.method() == HttpMethod.POST)
            post(uri, request, responseWriter, remoteIp);
        else
            responseWriter.writeError(404);
    }

    private Visitor visitor(HttpRequest request, String participantId) throws HttpProcessingException {
        // With -Dtest=true a participantId stands in for a login, as everywhere else
        if (getLoggedUser(request) == null && !(isTest() && participantId != null))
            return new Visitor(getGuestId(request), true, false);
        Player player = getResourceOwnerSafely(request, participantId);
        return new Visitor(player.getName(), false, player.hasType(Player.Type.ADMIN));
    }

    private void get(String uri, HttpRequest request, ResponseWriter responseWriter) throws Exception {
        Map<String, List<String>> query = new QueryStringDecoder(request.uri()).parameters();
        Visitor visitor = visitor(request, first(query, "participantId"));
        switch (path(uri)) {
            case "" -> {
                Map<String, Map<String, Object>> latest = _results.latest();
                List<Map<String, Object>> checks = new ArrayList<>();
                for (LookCheck check : LookChecks.all()) {
                    Map<String, Object> row = describe(check);
                    row.put("last", visitor.guest() ? withoutNames(latest.get(check.id())) : latest.get(check.id()));
                    checks.add(row);
                }
                write(responseWriter, Map.of("checks", checks, "admin", visitor.admin(), "guest", visitor.guest()));
            }
            case "/game" -> {
                String gameId = first(query, "gameId");
                LookCheck check = _games.check(gameId, visitor.owner());
                if (check == null)
                    throw new HttpProcessingException(404);
                Map<String, Object> row = describe(check);
                row.put("otherSide", _games.side(gameId, visitor.owner()) != check.side());
                row.put("step", _games.currentStep(gameId, visitor.owner()));
                write(responseWriter, row);
            }
            case "/card" -> write(responseWriter, describeCard(first(query, "card")));
            case "/results" -> {
                if (!visitor.admin())
                    throw new HttpProcessingException(403);
                write(responseWriter, Map.of("results", _results.all()));
            }
            default -> responseWriter.writeError(404);
        }
    }

    private void post(String uri, HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
        try {
            Visitor visitor = visitor(request, getFormParameterSafely(form, "participantId"));
            String owner = visitor.owner();
            String gameId = getFormParameterSafely(form, "gameId");
            switch (path(uri)) {
                case "/open" -> {
                    String card = getFormParameterSafely(form, "card");
                    LookCheck check = card != null ? TryCard.of(_library, card, start(getFormParameterSafely(form, "start")))
                            : LookChecks.byId(getFormParameterSafely(form, "id"));
                    if (check == null)
                        throw new HttpProcessingException(404);
                    String sideName = getFormParameterSafely(form, "side");
                    Side side = "light".equals(sideName) ? Side.LIGHT : "dark".equals(sideName) ? Side.DARK : check.side();
                    if (card != null)
                        side = check.side();
                    try {
                        if (visitor.guest())
                            openForGuest(check, side, request, responseWriter, remoteIp);
                        else
                            write(responseWriter, Map.of("gameId", _games.open(check, owner, side), "guest", false));
                    } catch (RuntimeException exp) {
                        // Written boards are tested one by one; one made for any card can meet a rule nobody thought of
                        if (card == null)
                            throw exp;
                        LOG.warn("No board for card " + check.cardIds().get(0), exp);
                        throw new HttpProcessingException(422);
                    }
                }
                case "/next" -> {
                    if (_games.check(gameId, owner) == null)
                        throw new HttpProcessingException(404);
                    Map<String, Object> answer = new LinkedHashMap<>();
                    LookTable.Reply reply = _games.next(gameId, owner,
                            step(getFormParameterSafely(form, "step")));
                    if (reply != null) {
                        answer.put("decisionId", reply.decisionId());
                        answer.put("answer", reply.answer());
                    }
                    answer.put("step", _games.currentStep(gameId, owner));
                    write(responseWriter, answer);
                }
                case "/answering" -> {
                    _games.answering(gameId, owner, getFormParameterSafely(form, "answer"));
                    write(responseWriter, Map.of("noted", true));
                }
                case "/result" -> {
                    LookCheck check = _games.check(gameId, owner);
                    String looksRight = getFormParameterSafely(form, "looksRight");
                    if (check == null || looksRight == null)
                        throw new HttpProcessingException(check == null ? 404 : 400);
                    _results.add(check.id(), visitor.guest() ? GUEST : owner, gameId, Boolean.parseBoolean(looksRight), getFormParameterSafely(form, "note"),
                            Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
                    write(responseWriter, Map.of("saved", true));
                }
                default -> responseWriter.writeError(404);
            }
        } finally {
            form.destroy();
        }
    }

    private void openForGuest(LookCheck check, Side side, HttpRequest request, ResponseWriter responseWriter, String remoteIp) throws Exception {
        String token = getCookieValue(request, GuestIdentity.COOKIE);
        if (!GuestIdentity.isToken(token))
            token = GuestIdentity.newToken();
        _limits.cleanup();
        if (!_limits.tryStart(remoteIp, 0).allowed())
            throw new HttpProcessingException(429);
        String gameId = _games.openForGuest(check, GuestIdentity.guestIdFor(token), remoteIp, side);
        if (gameId == null)
            throw new HttpProcessingException(503);
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put(HttpHeaderNames.CONTENT_TYPE.toString(), "application/json; charset=UTF-8");
        headers.put(HttpHeaderNames.CACHE_CONTROL.toString(), "no-store");
        headers.put(HttpHeaderNames.SET_COOKIE.toString(), encodeProtectedCookie(GuestIdentity.COOKIE, token,
                GuestIdentity.COOKIE_DAYS * 24L * 60 * 60, CookieHeaderNames.SameSite.Lax));
        responseWriter.writeByteResponse(JSON.toJSONString(Map.of("gameId", gameId, "guest", true)).getBytes(StandardCharsets.UTF_8), headers);
    }

    /** What was said, but not by whom: that is for signed-in players. */
    private static Map<String, Object> withoutNames(Map<String, Object> result) {
        if (result == null)
            return null;
        Map<String, Object> shown = new LinkedHashMap<>(result);
        shown.remove("user");
        shown.remove("game");
        return shown;
    }

    private static int step(String value) throws HttpProcessingException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new HttpProcessingException(400);
        }
    }

    private static TryCard.Start start(String name) {
        for (TryCard.Start start : TryCard.Start.values())
            if (start.name().equals(name))
                return start;
        return null;
    }

    /** What try.html shows before the game: the card, how a game with it can start, and the look checks written for it. */
    private Map<String, Object> describeCard(String cardId) {
        LookCheck check = TryCard.of(_library, cardId, null);
        if (check == null)
            return Map.of("found", false);
        SwccgCardBlueprint card = _library.getSwccgoCardBlueprint(check.cardIds().get(0));
        Map<String, Object> shown = new LinkedHashMap<>();
        shown.put("found", true);
        shown.put("card", check.cardIds().get(0));
        shown.put("title", check.title());
        shown.put("side", check.side().name());
        shown.put("kind", card.getCardCategory().getHumanReadable());
        shown.put("starts", TryCard.starts(card).stream().map(Enum::name).toList());
        List<Map<String, Object>> prepared = new ArrayList<>();
        for (LookCheck written : LookChecks.all())
            if (written.cardIds().contains(BlueprintModifiers.strip(check.cardIds().get(0))))
                prepared.add(Map.of("id", written.id(), "title", written.title()));
        shown.put("prepared", prepared);
        return shown;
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
        row.put("free", check.steps().stream().allMatch(step -> step.moves().isEmpty()));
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
