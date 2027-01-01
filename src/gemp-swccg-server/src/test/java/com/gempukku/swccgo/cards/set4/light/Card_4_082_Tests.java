package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpecialRule;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Big One */
public class Card_4_082_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_82"); // Big One
                    put("field", "4_81"); // Asteroid Field
                    put("field2", "4_81"); // Asteroid Field
                    put("tatooine", "1_127"); // Tatooine
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BigOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Big One", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SECTOR, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DAGOBAH);
            add(Icon.SPACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASTEROID);
        }});
    }

    @Test
    public void BigOneHasAsteroidRulesInEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertTrue(scn.GetLSCard("card").getBlueprint().isSpecialRuleInEffectHere(SpecialRule.ASTEROID_RULES, scn.GetLSCard("card")));
    }

    @Test
    public void BigOneAddsOneToLightSideForceDrainForEachAsteroidFieldAtSameSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.LS);
        scn.MoveLocationToTable(scn.GetLSCard("field"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.LS), scn.epsilon);
        scn.MoveLocationToTable(scn.GetLSCard("field2"));
        assertEquals(drain + 2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.LS), scn.epsilon);
    }

    @Test
    public void BigOneAddsOneToDarkSideForceDrainWhenControlling() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tie"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS), scn.epsilon);
    }
}
