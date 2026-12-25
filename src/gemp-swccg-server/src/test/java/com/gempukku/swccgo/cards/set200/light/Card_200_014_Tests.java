package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Han (V) */
public class Card_200_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_14"); // Han
                    put("blaster", "1_153"); // Blaster Rifle
                    put("falcon", "1_143"); // Millennium Falcon
                    put("objective", "110_4"); // You Can Either Profit By This...
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HanVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Han", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.HAN);
        }});
    }

    @Test
    public void HanVAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("falcon"))); // the Falcon has power 3
    }

    @Test
    public void HanVDefenseValueIsTwoMoreWhileArmedWithBlaster() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        int defense = scn.GetDefense(scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("blaster"));
        assertEquals(defense + 2, scn.GetDefense(scn.GetLSCard("card")));
    }

    @Test
    public void HanVImmuneToAttritionLessThanHisPowerWhileOrBeDestroyedOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("objective"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), VirtualTableScenario.epsilon);
        scn.gameState().flipCard(scn.game(), scn.GetLSCard("objective"), true);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), VirtualTableScenario.epsilon);
    }

    @Test
    public void HanVMakesForceRetrievalWithOrBeDestroyedImmuneToSecretPlans() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("objective"));
        scn.gameState().flipCard(scn.game(), scn.GetLSCard("objective"), true);
        assertFalse(scn.game().getModifiersQuerying().isForceRetrievalImmuneToSecretPlans(scn.gameState(), scn.GetLSCard("objective")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isForceRetrievalImmuneToSecretPlans(scn.gameState(), scn.GetLSCard("objective")));
    }
}
