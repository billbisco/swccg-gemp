package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.credits.CreditRewards;
import com.gempukku.swccgo.game.Player;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * {@code GET /credits}: what the site pays and asks in credits (resources/credits.json), and for how many opponents the
 * signed-in player was paid this week. The pages take their amounts from here (#2001).
 */
public class CreditsRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final CreditRewards _credits;

    public CreditsRequestHandler(Map<Type, Object> context) {
        super(context);
        _credits = extractObject(context, CreditRewards.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (!uri.isEmpty() || request.method() != HttpMethod.GET || _credits == null)
            throw new HttpProcessingException(404);
        Player player;
        try {
            player = getResourceOwnerSafely(request, null);
        } catch (HttpProcessingException nobody) {
            player = null;
        }
        responseWriter.writeJsonResponse(JSON.toJSONString(_credits.describe(player)));
    }
}
