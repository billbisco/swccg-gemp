package com.gempukku.swccgo.senate;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.senate.Motion;
import com.gempukku.swccgo.logic.senate.Perk;
import com.gempukku.swccgo.logic.senate.Politician;
import com.gempukku.swccgo.logic.senate.Tactic;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** The leaders, the decks, the cards they are made of, the lines, and the odds. */
public class SenateLeadersTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    @Test
    public void everyDeckIsMadeOfCardsThatDoSomething() {
        for (SenateLeaders.Entry leader : SenateLeaders.get().all()) {
            assertEquals(leader.getId(), 26, leader.getCards().size());
            assertFalse(leader.getId() + " is on the floor from the start", leader.getCards().contains(leader.getPolitician().getBlueprintId()));
            for (String card : leader.getCards()) {
                assertTrue(leader.getId() + " " + card, Politician.forBlueprint(card) != null || Tactic.forBlueprint(card) != null);
                assertEquals(leader.getId() + " " + card, leader.getSide(), LIBRARY.getSwccgoCardBlueprint(card).getSide());
            }
        }
        assertEquals(5, SenateLeaders.get().opponentsOf(SenateLeaders.get().byId("amidala")).size());
    }

    @Test
    public void politicsAreThePrintedOnes() {
        for (Politician politician : Politician.values()) {
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(politician.getBlueprintId());
            // these two have no politics on their cards
            if (politician != Politician.LEIA && politician != Politician.RUNE_HAAKO)
                assertEquals(politician.name(), card.getPolitics(), politician.getPolitics(), 0.01);
        }
        for (Tactic tactic : Tactic.values())
            assertNotNull(tactic.name(), LIBRARY.getSwccgoCardBlueprint(tactic.getBlueprintId()).getDestiny());
        for (Motion motion : Motion.values()) {
            assertEquals(motion.getTitle(), LIBRARY.getSwccgoCardBlueprint(motion.getBlueprintId()).getTitle());
            assertEquals(motion.getSide(), LIBRARY.getSwccgoCardBlueprint(motion.getBlueprintId()).getSide());
        }
        assertEquals(9, Motion.of(Side.LIGHT).size());
        assertEquals(9, Motion.of(Side.DARK).size());
    }

    @Test
    public void everybodyHasSomethingToSay() {
        JSONObject lines = SenateDialogue.load();
        for (Politician politician : Politician.values())
            for (String event : List.of("case", "thunder", "join"))
                assertFalse(politician + " " + event, lines.getJSONObject("speakers").getJSONObject(politician.name()).getJSONArray(event).isEmpty());
        for (SenateLeaders.Entry leader : SenateLeaders.get().all())
            for (String event : List.of("start", "ahead", "behind", "win", "lose", "uproar"))
                assertFalse(leader.getId() + " " + event, lines.getJSONObject("leaders").getJSONObject(leader.getId()).getJSONArray(event).isEmpty());
        for (Motion motion : Motion.values())
            for (String event : List.of("for", "against"))
                assertFalse(motion + " " + event, lines.getJSONObject("motions").getJSONObject(motion.name()).getJSONArray(event).isEmpty());
        for (String event : List.of("opening", "heated", "boiling", "uproar", "rollCall", "carried", "defeated"))
            assertFalse(event, lines.getJSONObject("chair").getJSONArray(event).isEmpty());
        Set<String> answers = new HashSet<>();
        JSONArray accusations = lines.getJSONArray("accusations");
        for (int i = 0; i < accusations.size(); i++)
            assertTrue("each comeback fits one accusation", answers.add(accusations.getJSONObject(i).getString("answer")));
        assertTrue(answers.size() >= 30);
    }

    @Test
    public void perksAndPaysAreInOrder() {
        for (Politician politician : Politician.values())
            assertEquals(politician.name(), politician.getPerk() == Perk.NONE, politician.getPerk().getText().isEmpty());
        for (SenateLeaders.Entry yours : SenateLeaders.get().all())
            for (SenateLeaders.Entry theirs : SenateLeaders.get().opponentsOf(yours))
                for (int target : new int[]{2, 3}) {
                    double pays = SenateLeaders.get().pays(target, yours, theirs);
                    assertTrue(yours.getId() + " against " + theirs.getId() + " pays " + pays, pays > 0.4 && pays < 2.6);
                }
    }
}
