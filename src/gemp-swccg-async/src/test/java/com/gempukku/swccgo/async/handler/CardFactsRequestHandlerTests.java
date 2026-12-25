package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.game.CardItem;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CardFactsRequestHandlerTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    private static JSONObject facts(String... ids) {
        return CardFactsRequestHandler.factsOf(LIBRARY, ids);
    }

    @Test
    public void cardsWithTheSamePictureAreToldApart() {
        //test1: three Battle Orders share one picture: an Effect, a Defensive Shield, and a virtual Defensive Shield
        JSONObject facts = facts("8_118", "13_54", "1100_10");
        assertEquals("EFFECT", facts.getJSONObject("8_118").getString("category"));
        assertEquals("DEFENSIVE_SHIELD", facts.getJSONObject("13_54").getString("category"));
        assertEquals("DEFENSIVE_SHIELD", facts.getJSONObject("1100_10").getString("category"));
        assertFalse(facts.getJSONObject("13_54").getBooleanValue("virtual"));
        assertTrue(facts.getJSONObject("1100_10").getBooleanValue("virtual"));
    }

    @Test
    public void aLocationHasItsPrintedForceIcons() {
        //test2: Tatooine: Cantina has two icons on each side; other cards have no icon fields
        JSONObject cantina = facts("1_128").getJSONObject("1_128");
        assertEquals(2, cantina.getIntValue("lightIcons"));
        assertEquals(2, cantina.getIntValue("darkIcons"));
        assertNull(facts("8_118").getJSONObject("8_118").get("lightIcons"));
    }

    @Test
    public void unknownAndMalformedIdsAreLeftOut() {
        //test3
        assertTrue(facts("-1_1", "../etc", "", "9999_9999").isEmpty());
        assertEquals(1, facts("9999_9999", "8_118").size());
    }

    @Test
    public void theBackOfADoubleSidedCardHasFacts() {
        //test4
        assertEquals("OBJECTIVE", facts("10_26_BACK").getJSONObject("10_26_BACK").getString("category"));
    }

    @Test
    public void destinyAndDeployCostAreThePrintedOnes() {
        //test5: Darth Vader, Dark Lord Of The Sith: destiny 1, deploy 6. An Effect has no deploy cost here
        JSONObject vader = facts("7_175").getJSONObject("7_175");
        assertEquals("DARK", vader.getString("side"));
        assertEquals(1, vader.getIntValue("destiny"));
        assertEquals(6, vader.getIntValue("deploy"));
        assertNull(vader.get("destiny2"));
        assertNull(facts("8_118").getJSONObject("8_118").get("deploy"));
    }

    @Test
    public void everyCardInTheDeckBuilderHasFacts() {
        //test6: also older texts and other versions, whose ids end in letters and a number
        List<String> without = new ArrayList<>();
        for (CardItem item : new CollectionsManager(null, null, null, LIBRARY).getDefaultCollection(false).getAll().values()) {
            String id = item.getBlueprintId().replaceAll("[*^~]+$", "");
            if (facts(id).isEmpty())
                without.add(id);
        }
        assertEquals(List.of(), without);
    }
}
