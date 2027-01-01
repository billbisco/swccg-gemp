package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.hall.Announcements;
import com.google.gson.JsonObject;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.Map;

/** The announcement pop-up of the Game Hall, for the player who asks. Administrators write it (AdminRequestHandler). */
public class AnnouncementRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final Announcements _announcements;

    public AnnouncementRequestHandler(Map<Type, Object> context) {
        super(context);
        _announcements = extractObject(context, Announcements.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        Player player = getResourceOwnerSafely(request, null);
        if ("".equals(uri) && request.method() == HttpMethod.GET) {
            responseWriter.writeJsonResponse(json(_announcements.forPlayer(player.getId())).toString());
        } else if (("/read".equals(uri) || "/later".equals(uri)) && request.method() == HttpMethod.POST) {
            HttpPostRequestDecoder postDecoder = new HttpPostRequestDecoder(request);
            try {
                String id = getFormParameterSafely(postDecoder, "id");
                if ("/read".equals(uri))
                    _announcements.dismiss(player.getId(), id);
                else
                    _announcements.remindLater(player.getId(), id);
            } finally {
                postDecoder.destroy();
            }
            responseWriter.writeJsonResponse("{}");
        } else {
            throw new HttpProcessingException(404);
        }
    }

    /** Without an announcement: an empty object. The text is what was typed, so the page must show it as text. */
    static JsonObject json(Announcements.Announcement announcement) {
        JsonObject json = new JsonObject();
        if (announcement != null) {
            json.addProperty("id", announcement.id());
            json.addProperty("title", announcement.title());
            json.addProperty("text", announcement.text());
            json.addProperty("start", announcement.start());
            json.addProperty("end", announcement.end());
        }
        return json;
    }
}
