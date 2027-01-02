package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.story.StoryBook;
import com.gempukku.swccgo.story.StoryCampaigns;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The story campaigns (docs/story-campaign.md), for signed-in players.
 * <ul>
 *   <li>GET /story: the player's campaigns, and who they can be in a new one</li>
 *   <li>GET /story/map: the overworld</li>
 *   <li>GET /story/{id}: a campaign as it stands</li>
 *   <li>POST /story/new: name, species, profession</li>
 *   <li>POST /story/{id}/{what}: what the player does. Answers the campaign as it stands then, or {error}; "play" answers
 *   {gameId}</li>
 * </ul>
 */
public class StoryRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final StoryCampaigns _campaigns;

    public StoryRequestHandler(Map<Type, Object> context) {
        super(context);
        Object campaigns = context.get(StoryCampaigns.class);
        _campaigns = campaigns instanceof StoryCampaigns ? (StoryCampaigns) campaigns : null;
    }

    /**
     * Until the campaign is {@link StoryBook#ready}, only the Test server has it, and elsewhere only administrators.
     * Everybody else gets the same answer as for a page that does not exist.
     */
    static boolean isOpenTo(Player player, boolean ready, HttpRequest request) {
        return ready || RootUriRequestHandler.lookChecksOpen(request) || player.hasType(Player.Type.ADMIN);
    }

    private Player visitor(HttpRequest request, String participantId) throws HttpProcessingException {
        Player player = getResourceOwnerSafely(request, participantId);
        if (!isOpenTo(player, _campaigns.getBook().ready, request))
            throw new HttpProcessingException(404);
        return player;
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (_campaigns == null)
            throw new HttpProcessingException(404);
        String path = uri.startsWith("/") ? uri.substring(1) : uri;
        try {
            if (request.method() == HttpMethod.GET) {
                Player player = visitor(request, null);
                if (path.isEmpty())
                    answer(responseWriter, _campaigns.list(player.getName()));
                else if (path.equals("map"))
                    responseWriter.writeJsonResponse(StoryBook.tatooineMap());
                else
                    answer(responseWriter, _campaigns.get(player.getName(), path));
            } else if (request.method() == HttpMethod.POST) {
                HttpPostRequestDecoder post = new HttpPostRequestDecoder(request);
                try {
                    answer(responseWriter, act(visitor(request, getFormParameterSafely(post, "participantId")).getName(), path, post));
                } finally {
                    post.destroy();
                }
            } else {
                throw new HttpProcessingException(404);
            }
        } catch (StoryCampaigns.StoryException exp) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", exp.getMessage());
            answer(responseWriter, error);
        }
    }

    private static void answer(ResponseWriter responseWriter, Object body) {
        responseWriter.writeJsonResponse(JSON.toJSONString(body, SerializerFeature.DisableCircularReferenceDetect));
    }

    private Object act(String player, String path, HttpPostRequestDecoder post) throws Exception {
        if (path.equals("new"))
            return _campaigns.create(player, text(post, "name"), text(post, "species"), text(post, "profession"));
        int slash = path.indexOf('/');
        if (slash < 0)
            throw new HttpProcessingException(404);
        String id = path.substring(0, slash);
        switch (path.substring(slash + 1)) {
            case "read":
                return _campaigns.read(player, id, text(post, "scene"), number(post, "beat", 0), yes(post, "done"));
            case "choose":
                return _campaigns.choose(player, id, text(post, "option"));
            case "walk":
                return _campaigns.walk(player, id, text(post, "place"), number(post, "x", null), number(post, "y", null));
            case "act":
                return _campaigns.act(player, id, text(post, "place"), text(post, "spot"), text(post, "action"));
            case "travel":
                return _campaigns.travel(player, id, text(post, "planet"), text(post, "action"));
            case "patrol":
                return _campaigns.patrol(player, id, text(post, "near"), number(post, "x", null), number(post, "y", null), text(post, "enemy"));
            case "patrol-answer":
                return _campaigns.answerPatrol(player, id, yes(post, "fight"));
            case "sneak":
                return _campaigns.sneak(player, id, text(post, "move"));
            case "copy-files":
                return _campaigns.copyFiles(player, id);
            case "deck":
                return _campaigns.saveDeck(player, id, number(post, "slot", 0), cards(text(post, "cards")));
            case "use-deck":
                return _campaigns.useDeck(player, id, number(post, "slot", 0));
            case "shop":
                return _campaigns.shop(player, id, text(post, "place"), text(post, "spot"), text(post, "do"), text(post, "card"));
            case "briefing":
                return _campaigns.leaveBriefing(player, id, yes(post, "start"));
            case "play":
                return _campaigns.play(player, id);
            case "go-back":
                return _campaigns.restoreCheckpoint(player, id);
            case "delete":
                _campaigns.delete(player, id);
                return _campaigns.list(player);
            default:
                throw new HttpProcessingException(404);
        }
    }

    private String text(HttpPostRequestDecoder post, String name) throws Exception {
        String value = getFormParameterSafely(post, name);
        return value == null || value.isEmpty() ? null : value;
    }

    private boolean yes(HttpPostRequestDecoder post, String name) throws Exception {
        return "true".equals(getFormParameterSafely(post, name));
    }

    private Integer number(HttpPostRequestDecoder post, String name, Integer otherwise) throws Exception {
        String value = text(post, name);
        if (value == null)
            return otherwise;
        try {
            return (int) Math.round(Double.parseDouble(value));
        } catch (NumberFormatException exp) {
            throw new HttpProcessingException(400);
        }
    }

    private static Map<String, Integer> cards(String json) throws HttpProcessingException {
        if (json == null)
            return null;
        try {
            return JSON.parseObject(json, new TypeReference<LinkedHashMap<String, Integer>>() {
            });
        } catch (RuntimeException exp) {
            throw new HttpProcessingException(400);
        }
    }
}
