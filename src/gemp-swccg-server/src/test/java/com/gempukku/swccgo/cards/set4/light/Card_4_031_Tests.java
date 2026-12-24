package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Polarized Negative Power Coupling */
public class Card_4_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("polarizedNegativePowerCoupling", "4_31");
                }},
                new HashMap<>() {{ }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void PolarizedNegativePowerCouplingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("polarizedNegativePowerCoupling").getBlueprint();
        
        assertEquals("Polarized Negative Power Coupling", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void PolarizedNegativePowerCouplingTurnsUsedPilesFaceUpWhileOnTable() {
        var scn = GetScenario();
        var polarizedNegativePowerCoupling = scn.GetLSCard("polarizedNegativePowerCoupling");
        scn.StartGame();
        scn.MoveCardsToLSHand(polarizedNegativePowerCoupling);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.gameState().isUsedPilesTurnedOver());
        scn.LSPlayCard(polarizedNegativePowerCoupling);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, polarizedNegativePowerCoupling);
        assertTrue(scn.gameState().isUsedPilesTurnedOver());
        scn.MoveCardsToLSHand(polarizedNegativePowerCoupling);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.gameState().isUsedPilesTurnedOver());
    }
}
