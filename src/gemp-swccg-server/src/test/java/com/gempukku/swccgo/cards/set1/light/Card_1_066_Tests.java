package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Traffic Control */
public class Card_1_066_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_66"); // Traffic Control
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                }},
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
    public void TrafficControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Traffic Control", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TrafficControlDeploysForOneForceAndReturnsAnyCardsFromHandToUsedPileDuringControlPhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLSHand(card, luke, han);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, card);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        int hand = scn.GetLSHandCount();
        int used = scn.GetLSUsedPileCount();
        scn.LSUseCardAction(card);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(hand - 2, scn.GetLSHandCount());
        assertEquals(used + 2, scn.GetLSUsedPileCount());
        assertTrue(scn.GetLSUsedPile().contains(luke));
        assertTrue(scn.GetLSUsedPile().contains(han));
    }
}
