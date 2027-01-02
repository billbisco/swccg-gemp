package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.looks.LookCatalog;
import com.gempukku.swccgo.looks.Looks;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * Titles and card backs (#2003), for the signed-in player only:
 * {@code GET /looks} is the shop, {@code POST /looks/buy} takes item and the price that the page showed,
 * {@code POST /looks/wear} takes kind and item (empty: the usual back, no title). Both answer with the shop as it is now;
 * "said" in it is why nothing was bought: "not enough", "has it", "price changed" or "not for sale".
 */
public class LooksRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    private final Looks _looks;

    public LooksRequestHandler(Map<Type, Object> context) {
        super(context);
        _looks = (Looks) context.get(Looks.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (_looks == null)
            throw new HttpProcessingException(404);
        boolean post = request.method() == HttpMethod.POST;
        String said = null;
        Player player;
        if (uri.isEmpty() && request.method() == HttpMethod.GET)
            player = getResourceOwnerSafely(request, null);
        else if (post && (uri.equals("/buy") || uri.equals("/wear"))) {
            player = getResourceOwnerSafely(request, null);
            HttpPostRequestDecoder form = new HttpPostRequestDecoder(request);
            try {
                String item = getFormParameterSafely(form, "item");
                if (uri.equals("/buy"))
                    said = words(_looks.buy(player, item, price(getFormParameterSafely(form, "price"))));
                else if (!_looks.wear(player, LookCatalog.Kind.of(getFormParameterSafely(form, "kind")), item == null || item.isEmpty() ? null : item))
                    throw new HttpProcessingException(400);
            } finally {
                form.destroy();
            }
        } else
            throw new HttpProcessingException(404);
        Map<String, Object> shop = _looks.shop(player);
        if (said != null)
            shop.put("said", said);
        responseWriter.writeJsonResponse(JSON.toJSONString(shop));
    }

    private static int price(String text) throws HttpProcessingException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exp) {
            throw new HttpProcessingException(400);
        }
    }

    private static String words(Looks.Bought bought) {
        return switch (bought) {
            case YES -> null;
            case HAS_IT -> "has it";
            case NOT_ENOUGH -> "not enough";
            case NOT_FOR_SALE -> "not for sale";
            case PRICE_CHANGED -> "price changed";
        };
    }
}
