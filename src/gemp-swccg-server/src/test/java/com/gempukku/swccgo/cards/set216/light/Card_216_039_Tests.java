package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** I Am Part Of The Living Force */
public class Card_216_039_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_39"); // I Am Part Of The Living Force
                    put("communing", "216_24"); // Communing
                    put("kenobi", "216_36"); // Master Kenobi
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("plan", "8_35"); // Battle Plan
                    put("doNot", "4_21"); // Do, Or Do Not
                    put("yarna", "6_59"); // Yarna d'al' Gargan
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.LSStartingLocation("216_26"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IAmPartOfTheLivingForceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I Am Part Of The Living Force", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IAmPartOfTheLivingForceDeploysCommuningWithJediStackedAndUpToThreeEffectsThatAreAlwaysImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.LSExpectDecision("Choose starting interrupt");
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("communing"));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("kenobi")));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("plan"));
        scn.LSChooseCard(scn.GetLSCard("doNot"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("plan"), scn.GetLSCard("doNot"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
}
