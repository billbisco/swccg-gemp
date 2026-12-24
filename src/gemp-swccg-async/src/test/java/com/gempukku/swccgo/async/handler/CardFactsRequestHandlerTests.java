package com.gempukku.swccgo.async.handler;

import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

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
}
