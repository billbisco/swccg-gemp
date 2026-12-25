package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.async.HttpProcessingException;
import com.gempukku.swccgo.async.ResponseWriter;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpRequest;
import io.netty.handler.codec.http.QueryStringDecoder;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * What a card is, for a page that draws it: GET /cardFacts?ids=1_128,13_54 (swccg-guild/work#1458).
 *
 * The answer comes from the card alone, never from a game: it needs no sign-in, takes no game lock, and says nothing
 * about who is playing what. The page asks only about cards it can already see. Values that change during a game
 * (current power, added icons) are not here.
 */
public class CardFactsRequestHandler extends SwccgoServerRequestHandler implements UriRequestHandler {
    static final int MAX_IDS = 200;
    private final SwccgCardBlueprintLibrary _library;

    public CardFactsRequestHandler(Map<Type, Object> context) {
        super(context);
        _library = extractObject(context, SwccgCardBlueprintLibrary.class);
    }

    @Override
    public void handleRequest(String uri, HttpRequest request, Map<Type, Object> context, ResponseWriter responseWriter, String remoteIp) throws Exception {
        if (request.method() != HttpMethod.GET || !(uri.isEmpty() || uri.startsWith("?")))
            throw new HttpProcessingException(404);
        List<String> values = new QueryStringDecoder(request.uri()).parameters().get("ids");
        if (values == null || values.isEmpty())
            throw new HttpProcessingException(400);
        String[] ids = values.get(0).split(",");
        if (ids.length > MAX_IDS)
            throw new HttpProcessingException(400);
        responseWriter.writeJsonResponse(factsOf(_library, ids).toString());
    }

    /** The facts of each id that names a card; an id that names none is left out. */
    static JSONObject factsOf(SwccgCardBlueprintLibrary library, String[] ids) {
        JSONObject result = new JSONObject(true);
        for (String id : ids) {
            if (!id.matches("\\d{1,4}_\\d{1,6}([a-z]{1,3}\\d{0,2})?(_BACK)?"))
                continue;
            SwccgCardBlueprint blueprint = library.getSwccgoCardBlueprint(id);
            if (blueprint == null)
                continue;
            CardCategory category = blueprint.getCardCategory();
            JSONObject facts = new JSONObject(true);
            facts.put("title", blueprint.getTitle());
            facts.put("category", category.name());
            facts.put("subtype", blueprint.getCardSubtype() == null ? null : blueprint.getCardSubtype().name());
            facts.put("virtual", blueprint.hasVirtualSuffix());
            facts.put("side", blueprint.getSide() == null ? null : blueprint.getSide().name());
            facts.put("destiny", blueprint.getDestiny());
            if (blueprint.getAlternateDestiny() != null && !blueprint.getAlternateDestiny().equals(blueprint.getDestiny()))
                facts.put("destiny2", blueprint.getAlternateDestiny());
            if (category == CardCategory.CHARACTER || category == CardCategory.STARSHIP || category == CardCategory.VEHICLE)
                facts.put("deploy", blueprint.getDeployCost());
            if (category == CardCategory.LOCATION) {
                facts.put("lightIcons", blueprint.getIconCount(Icon.LIGHT_FORCE));
                facts.put("darkIcons", blueprint.getIconCount(Icon.DARK_FORCE));
            }
            result.put(id, facts);
        }
        return result;
    }
}
