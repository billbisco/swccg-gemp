package com.gempukku.swccgo.cards.set6.dark;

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

/** Twi'lek Advisor */
public class Card_6_160_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "6_160"); // Twi'lek Advisor
                    put("free", "6_147"); // Resistance
                    put("cost", "12_132"); // Drop!
                    put("other", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TwilekAdvisorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Twi'lek Advisor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        scn.DSExpectDecision("starting interrupt");
        return scn;
    }

    @Test
    public void TwilekAdvisorStartingDeploysEffectWithNoDeployCostAndGoesToLostPile() {
        var scn = GetStart();
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("free"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void TwilekAdvisorUsedTakesEffectIntoHandForThreeForce() {
        var scn = GetStart();
        scn.DSPass();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("free"), scn.GetDSCard("cost"), scn.GetDSCard("other"));
        int force = scn.GetDSForcePileCount();
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("cost"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("cost"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }
}
