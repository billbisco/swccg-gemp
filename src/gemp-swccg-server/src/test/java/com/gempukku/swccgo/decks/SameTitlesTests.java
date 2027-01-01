package com.gempukku.swccgo.decks;

import com.gempukku.swccgo.collection.CollectionsManager;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.*;

/** The list of titles that two cards have (docs/find-a-deck.md). */
public class SameTitlesTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = VirtualTableScenario._cardLibrary;

    @Test
    public void EveryCardOfGempWithSuchATitleIsInTheList() {
        //test1: a new card with one of these titles has to be put with the right card: docs/find-a-deck.md says how
        Set<String> shared = new HashSet<>(), missing = new TreeSet<>();
        for (SameTitles.Card card : SameTitles.all())
            shared.add(card.side() + " " + card.title());
        for (String id : new CollectionsManager(null, null, null, LIBRARY).getDefaultCollection(false).getAll().keySet()) {
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
            if (card != null && card.getTitle() != null && shared.contains(card.getSide() + " " + card.getTitle())
                    && SameTitles.name(LIBRARY.getBaseBlueprintId(id), card.getTitle()).equals(card.getTitle()))
                missing.add(LIBRARY.getBaseBlueprintId(id) + " " + card.getTitle());
        }
        assertEquals("not in same-title-cards.json", Set.of(), missing);
    }

    @Test
    public void TheListIsInOrder() {
        Map<String, Integer> cards = new HashMap<>();
        Set<String> seen = new HashSet<>();
        for (SameTitles.Card card : SameTitles.all()) {
            cards.merge(card.side() + " " + card.title(), 1, Integer::sum);
            //test1: every name is told once a side, and every id and page belongs to one card
            assertTrue(card.name(), seen.add(card.side() + " " + card.name()));
            for (String id : card.ids()) {
                assertTrue(id, seen.add(id));
                //test2: an id that GEMP has is that card
                SwccgCardBlueprint known = LIBRARY.getSwccgoCardBlueprint(id);
                if (known != null) {
                    assertEquals(id, card.side(), known.getSide());
                    assertEquals(id, card.name(), SameTitles.name(id, known.getTitle()));
                }
            }
            for (String page : card.pages())
                assertTrue(page, seen.add(page));
            assertEquals(card.title(), SameTitles.title(card.name()));
        }
        //test3: two cards or more for each title
        cards.forEach((title, count) -> assertTrue(title, count > 1));
        //test4: other cards keep their title, and the signs for foil and the like don't matter
        assertEquals("Darth Vader", SameTitles.name("1_168", "Darth Vader"));
        assertEquals("Darth Vader", SameTitles.title("Darth Vader"));
        assertEquals("Alter (Coruscant)", SameTitles.name("12_145*", "Alter"));
        assertEquals(Side.DARK, SameTitles.ofPage("Alter (Dark) (Coruscant)").side());
        assertNull(SameTitles.ofPage("Darth Vader (Premiere)"));
    }
}
