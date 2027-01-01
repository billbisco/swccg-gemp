package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.achievements.AchievementAwardDAO;
import com.gempukku.swccgo.achievements.AchievementBoard;
import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.EventAchievementPage;
import com.gempukku.swccgo.achievements.EventEarn;
import com.gempukku.swccgo.achievements.PlayerEarn;
import com.gempukku.swccgo.achievements.TournamentAchievementWall;
import com.gempukku.swccgo.achievements.TournamentEarn;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.story.StoryBook;
import com.gempukku.swccgo.lrevent.EventPairing;
import com.gempukku.swccgo.lrevent.EventParticipant;
import com.gempukku.swccgo.lrevent.EventStatus;
import com.gempukku.swccgo.lrevent.LongRunningEvent;
import com.gempukku.swccgo.lrevent.LongRunningEventService;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * GET /achievements[?player=Name]
 * The logged-in player's board, or another player's board when {@code player} names them.
 * Every catalog achievement is returned. An earn carries the replay id of that game when one was stored; on another
 * player's board only a league or tournament game does (AchievementBoard.forOthers).
 * GET /achievements/event?event=KEY lists every achievement earned in that event, and who earned it.
 */
public class AchievementsRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final AchievementAwardDAO _awards;
    private final LongRunningEventService _events;

    public AchievementsRequestHandler(Map<Type, Object> context) {
        super(context);
        _awards = extractObject(context, AchievementAwardDAO.class);
        _events = extractObject(context, LongRunningEventService.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if ("".equals(uri) && request.method() == HttpMethod.GET)
            getBoard(request, responseWriter);
        else if ("/event".equals(uri) && request.method() == HttpMethod.GET)
            getEvent(request, responseWriter);
        else if ("/tournament".equals(uri) && request.method() == HttpMethod.GET)
            getTournament(responseWriter);
        else
            responseWriter.writeError(404);
    }

    private void getBoard(HttpRequest request, ResponseWriter responseWriter) throws HttpProcessingException {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        Player viewer = getResourceOwnerSafely(request, null);
        String requested = getQueryParameterSafely(query, "player");
        Player owner = viewer;
        if (requested != null && !requested.isEmpty() && !requested.equals(viewer.getName())) {
            owner = _playerDao.getPlayer(requested);
            if (owner == null)
                throw new HttpProcessingException(404);
        }

        boolean self = owner.getId() == viewer.getId();
        List<PlayerEarn> earns = _awards.listForPlayer(owner.getId());
        if (!self)
            earns = AchievementBoard.forOthers(earns);
        List<AchievementBoard.Tile> tiles = withoutClosedCampaign(AchievementBoard.tiles(AchievementCatalog.allEntries(), earns, owner.getName()),
                StoryRequestHandler.isOpenTo(viewer, STORY.ready, request));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("player", owner.getName());
        body.put("self", self);
        body.put("groups", groups(tiles));
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue));
    }

    private static final StoryBook STORY = StoryBook.lightPrologue();

    /** A story campaign that is not open to this viewer does not show in the achievements either. */
    static List<AchievementBoard.Tile> withoutClosedCampaign(List<AchievementBoard.Tile> tiles, boolean open) {
        if (open)
            return tiles;
        Set<String> campaign = new HashSet<>();
        STORY.achievements.forEach(achievement -> campaign.add(achievement.id));
        return tiles.stream().filter(tile -> !campaign.contains(tile.id())).toList();
    }

    private void getEvent(HttpRequest request, ResponseWriter responseWriter) throws HttpProcessingException {
        QueryStringDecoder query = new QueryStringDecoder(request.uri());
        getResourceOwnerSafely(request, null);
        String eventKey = getQueryParameterSafely(query, "event");
        if (eventKey == null || eventKey.isBlank())
            throw new HttpProcessingException(400);

        List<EventEarn> earns = _awards.listForEvent(eventKey);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("event", eventKey);
        body.put("rows", rowsJson(EventAchievementPage.rows(AchievementCatalog.allEntries(), earns, namesFor(earns))));
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue));
    }

    /** Icons earned in the running Players Championship and Challenger League, plus the Challenger prize. */
    private void getTournament(ResponseWriter responseWriter) {
        List<String> keys = new ArrayList<>();
        Set<String> challenger = new HashSet<>();
        Map<Integer, Integer> gameToPairing = new LinkedHashMap<>();
        Map<Integer, String> names = new LinkedHashMap<>();
        for (LongRunningEvent event : _events.events()) {
            if (event.status() != EventStatus.RUNNING || event.name() == null || event.name().isBlank())
                continue;
            keys.add(event.name());
            if (event.scoringConfig() != null && event.scoringConfig().contains("CHALLENGER"))
                challenger.add(event.name());
            for (EventParticipant participant : _events.participants(event.id())) {
                if (participant.playerId() == null || names.containsKey(participant.playerId()))
                    continue;
                Player player = _playerDao.getPlayer(participant.playerId());
                names.put(participant.playerId(), player == null ? null : player.getName());
            }
            for (EventPairing pairing : _events.pairings(event.id())) {
                if (pairing.gameId() == null)
                    continue;
                try {
                    gameToPairing.put(Integer.valueOf(pairing.gameId()), pairing.id());
                } catch (NumberFormatException ex) {
                    // A claimed table stores "open" until the finished game id replaces it.
                }
            }
        }
        List<TournamentEarn> earns = _awards.listForEvents(keys);
        for (TournamentEarn earn : earns) {
            if (names.containsKey(earn.playerId()))
                continue;
            Player player = _playerDao.getPlayer(earn.playerId());
            names.put(earn.playerId(), player == null ? null : player.getName());
        }
        TournamentAchievementWall.Page page = TournamentAchievementWall.page(
                AchievementCatalog.allEntries(), earns, names, challenger, gameToPairing);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("rows", wallRows(page.rows()));
        body.put("prize", wallPrize(page.prize()));
        // The same achievement id appears in several prize lists; without this, fastjson writes {"$ref": ...} for repeats.
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.WriteMapNullValue,
                SerializerFeature.DisableCircularReferenceDetect));
    }

    private static List<Map<String, Object>> wallRows(List<TournamentAchievementWall.Row> rows) {
        List<Map<String, Object>> json = new ArrayList<>();
        for (TournamentAchievementWall.Row row : rows) {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("id", row.id());
            one.put("name", row.name());
            one.put("description", row.description());
            one.put("points", row.points());
            List<Map<String, Object>> earners = new ArrayList<>();
            for (TournamentAchievementWall.Earner earner : row.earners()) {
                Map<String, Object> player = new LinkedHashMap<>();
                player.put("player", earner.player());
                player.put("replay", earner.replay());
                player.put("pairing", earner.pairingId());
                earners.add(player);
            }
            one.put("earners", earners);
            json.add(one);
        }
        return json;
    }

    private static List<Map<String, Object>> wallPrize(List<TournamentAchievementWall.Prize> prize) {
        List<Map<String, Object>> json = new ArrayList<>();
        for (TournamentAchievementWall.Prize row : prize) {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("player", row.player());
            one.put("points", row.points());
            one.put("achievements", row.achievementIds());
            json.add(one);
        }
        return json;
    }

    private Map<Integer, String> namesFor(List<EventEarn> earns) {
        Map<Integer, String> names = new LinkedHashMap<>();
        if (earns == null)
            return names;
        for (EventEarn earn : earns) {
            if (earn == null || names.containsKey(earn.playerId()))
                continue;
            Player player = _playerDao.getPlayer(earn.playerId());
            names.put(earn.playerId(), player == null ? null : player.getName());
        }
        return names;
    }

    private static List<Map<String, Object>> rowsJson(List<EventAchievementPage.Row> rows) {
        List<Map<String, Object>> json = new ArrayList<>();
        for (EventAchievementPage.Row row : rows) {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("id", row.id());
            one.put("name", row.name());
            one.put("points", row.points());
            List<Map<String, Object>> earners = new ArrayList<>();
            for (EventAchievementPage.Earner earner : row.earners()) {
                Map<String, Object> player = new LinkedHashMap<>();
                player.put("player", earner.player());
                player.put("metal", earner.metal());
                earners.add(player);
            }
            one.put("earners", earners);
            json.add(one);
        }
        return json;
    }

    /**
     * One section per group name, in {@link AchievementCatalog#SECTIONS} order; any other name (and "Other" for an
     * empty group) follows, in the order it first appears. Batch catalog files mix groups, so sections are bucketed
     * by name, not by runs of tiles. Tiles keep catalog order inside a section.
     */
    static List<Map<String, Object>> groups(List<AchievementBoard.Tile> tiles) {
        Map<String, List<Map<String, Object>>> byName = new LinkedHashMap<>();
        for (String section : AchievementCatalog.SECTIONS)
            byName.put(section, new ArrayList<>());
        for (AchievementBoard.Tile tile : tiles) {
            String name = tile.group() == null || tile.group().isEmpty() ? "Other" : tile.group();
            byName.computeIfAbsent(name, k -> new ArrayList<>()).add(tileJson(tile));
        }
        List<Map<String, Object>> groups = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : byName.entrySet()) {
            if (entry.getValue().isEmpty())
                continue;
            Map<String, Object> group = new LinkedHashMap<>();
            group.put("name", entry.getKey());
            group.put("tiles", entry.getValue());
            groups.add(group);
        }
        return groups;
    }

    private static Map<String, Object> tileJson(AchievementBoard.Tile tile) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", tile.id());
        json.put("name", tile.name());
        json.put("description", tile.description());
        json.put("points", tile.points());
        json.put("side", tile.side());
        json.put("metal", tile.metal());
        json.put("count", tile.count());
        json.put("firstEarnedAt", tile.firstEarnedAt());
        json.put("replay", tile.replay());
        if (tile.retired())
            json.put("retired", true);
        List<Map<String, Object>> earns = new ArrayList<>();
        for (AchievementBoard.ShownEarn earn : tile.earns()) {
            Map<String, Object> one = new LinkedHashMap<>();
            one.put("metal", earn.metal());
            one.put("at", earn.earnedAt());
            one.put("event", earn.eventKey());
            one.put("replay", earn.replay());
            earns.add(one);
        }
        json.put("earns", earns);
        return json;
    }
}
