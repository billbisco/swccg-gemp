package com.gempukku.swccgo.async.handler;

import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The public game page shows each league deck by card type with names and counts (rules doc § Promotion). */
public class LeagueDecklistTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    @Test
    @SuppressWarnings("unchecked")
    public void aSavedDeckStringIsListedByTypeWithNamesAndCounts() {
        List<Map<String, Object>> groups = LongRunningEventRequestHandler.deckGroups(LIBRARY, "1_312,1_312,1_312,6_169,6_169,1_201");
        assertFalse(groups.isEmpty());
        int total = 0;
        boolean tripled = false;
        for (Map<String, Object> group : groups) {
            assertFalse(String.valueOf(group.get("type")).isEmpty());
            for (Map<String, Object> card : (List<Map<String, Object>>) group.get("cards")) {
                String title = String.valueOf(card.get("title"));
                assertFalse(title.matches("\\d+_\\d+"), "a card name, not an id: " + title);
                int count = (Integer) card.get("count");
                total += count;
                if (count == 3)
                    tripled = true;
            }
        }
        assertEquals(6, total);
        assertTrue(tripled);
    }

    @Test
    public void anEmptyDeckHasNoGroups() {
        assertTrue(LongRunningEventRequestHandler.deckGroups(LIBRARY, "").isEmpty());
        assertTrue(LongRunningEventRequestHandler.deckGroups(null, null).isEmpty());
    }
}
