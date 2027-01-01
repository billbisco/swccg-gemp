package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** The Signal */
public class Card_6_077_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_77"); // The Signal
                    put("free", "6_58"); // Ultimatum
                    put("cost", "12_49"); // Thrown Back
                    put("other", "1_19"); // Luke Skywalker
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheSignalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Signal", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetStart() {
        var scn = GetScenario();
        scn.StartGame();
        scn.LSExpectDecision("starting interrupt");
        return scn;
    }

    @Test
    public void TheSignalStartingDeploysEffectWithNoDeployCostAndGoesToLostPile() {
        var scn = GetStart();
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("free"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void TheSignalUsedTakesEffectIntoHandForThreeForce() {
        var scn = GetStart();
        scn.LSPass();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        // under the cards that become Force: the deck was shuffled again after the starting interrupts
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("free"), scn.GetLSCard("cost"), scn.GetLSCard("other"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("cost"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("cost"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }
}
