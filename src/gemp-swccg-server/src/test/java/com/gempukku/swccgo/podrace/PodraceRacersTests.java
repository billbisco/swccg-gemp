package com.gempukku.swccgo.podrace;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.achievements.ShipsGroupAwards;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.podrace.PitCard;
import com.gempukku.swccgo.logic.podrace.PodraceRacer;
import com.gempukku.swccgo.logic.podrace.PodraceTable;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The racers' decks, what they say, and which achievements a Podrace gives. */
public class PodraceRacersTests {
    private static final String[] EVENTS = {"grid", "lead", "behind", "lap", "hit", "gotHit", "damaged", "bigDraw", "badDraw", "win", "lose"};

    @Test
    public void everyRaceDeckIsWhole() {
        assertEquals(5, PodraceRacers.get().all().size());
        Set<String> seats = new HashSet<>();
        for (PodraceRacers.Racer racer : PodraceRacers.get().all()) {
            String id = racer.getId();
            assertEquals(id, 60, racer.getCards().size());
            int pitCards = 0;
            for (String card : racer.getCards())
                if (PitCard.forBlueprint(card) != null)
                    pitCards++;
            assertTrue(id + " has " + pitCards + " pit cards", pitCards >= 12);

            SwccgDeck deck = racer.deck("Race deck");
            assertEquals(id, 63, deck.getCards().size());
            assertEquals(id, racer.getPodracer(), deck.getCards().get(0));
            for (String card : deck.getCards()) {
                SwccgCardBlueprint blueprint = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(card);
                assertNotNull(id + ": " + card, blueprint);
                assertEquals(id + ": " + card + " " + blueprint.getTitle(), Side.valueOf(racer.getSide()), blueprint.getSide());
            }
            assertEquals("Tatooine: Podrace Arena", title(deck.getCards().get(1)));
            assertEquals("Boonta Eve Podrace", title(deck.getCards().get(2)));
            assertTrue(id, racer.getSeatId().matches("~[A-Za-z0-9_]+"));
            assertTrue(id, seats.add(racer.getSeatId()));
            assertFalse(id, racer.getBonusText().isEmpty());
            assertFalse(id, racer.getBlurb().isEmpty());
            assertEquals("images/podrace/pod-" + id + ".webp", racer.pictures().get("pod"));
        }
        assertEquals("~Sebulba", PodraceRacers.get().byId(" Sebulba ").getSeatId());
        assertNull(PodraceRacers.get().byId("watto"));
        assertNull(PodraceRacers.get().byId(null));
    }

    private static String title(String card) {
        return VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(card).getTitle();
    }

    @Test
    public void theCourseStartsAndEndsAtTheArena() {
        List<Map<String, Object>> course = PodraceRacers.get().getCourse();
        assertEquals(12, course.size());
        assertTrue(((String) course.get(0).get("title")).contains("Podrace Arena"));
        assertTrue(((String) course.get(11).get("title")).contains("Podrace Arena"));
        for (Map<String, Object> sector : course)
            assertEquals("the title is the card's", title((String) sector.get("card")), sector.get("title"));
    }

    @Test
    public void everyRacerHasSomethingToSay() {
        JSONObject racers = PodraceTableHost.loadLines().getJSONObject("racers");
        for (PodraceRacers.Racer racer : PodraceRacers.get().all())
            for (String event : EVENTS) {
                JSONArray lines = racers.getJSONObject(racer.getId()).getJSONArray(event);
                assertNotNull(racer.getId() + " " + event, lines);
                assertFalse(racer.getId() + " " + event, lines.isEmpty());
                for (Object line : lines)
                    assertFalse(racer.getId() + " " + event, ((JSONObject) line).getString("say").isEmpty());
            }
    }

    @Test
    public void racersDoNotTalkAllTheTime() {
        PodraceTableHost host = new PodraceTableHost(new Random(5), PodraceTableHost.loadLines());
        assertNotNull("always on the grid", host.lineFor("sebulba", "grid", 0));
        int said = 0;
        for (int leg = 1; leg <= 400; leg++) {
            boolean first = host.lineFor("sebulba", "lead", leg) != null;
            if (first) {
                said++;
                assertNull("one line a leg", host.lineFor("sebulba", "hit", leg));
                assertNotNull("but always when it is over", host.lineFor("sebulba", "win", leg));
            }
        }
        assertTrue("about every second time: " + said, said > 150 && said < 250);
        assertNull("nothing written for it", host.lineFor("sebulba", "win-by-a-nose", 500));
        assertNull("no lines at all", new PodraceTableHost(new Random(), JSON.parseObject("{}")).lineFor("ben", "win", 1));
    }

    @Test
    public void onlyThePersonEarnsAndOnlyTheRace() {
        PodraceTable table = new PodraceTable(new PodraceRacer("Racer", "anakin", "Anakin Skywalker", "11_47", false),
                new PodraceRacer("~Sebulba", "sebulba", "Sebulba", "11_97", true), PodraceTable.BOONTA_EVE, null);
        assertTrue(ShipsGroupAwards.atPodraceTable(table, "Racer", ShipsGroupAwards.I_DID_IT));
        assertTrue(ShipsGroupAwards.atPodraceTable(table, "Racer", ShipsGroupAwards.YOURE_BANTHA_FODDER));
        assertFalse(ShipsGroupAwards.atPodraceTable(table, "Racer", ShipsGroupAwards.ITS_SKYWALKER));
        assertFalse(ShipsGroupAwards.atPodraceTable(table, "~Sebulba", ShipsGroupAwards.I_DID_IT));
        assertTrue("a normal game gives everything", ShipsGroupAwards.atPodraceTable(null, "~Sebulba", ShipsGroupAwards.ITS_SKYWALKER));
    }
}
