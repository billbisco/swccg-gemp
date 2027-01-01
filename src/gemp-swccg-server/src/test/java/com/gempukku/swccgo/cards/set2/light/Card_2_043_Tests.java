package com.gempukku.swccgo.cards.set2.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Advance Preparation */
public class Card_2_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_43"); // Advance Preparation
                    put("attackrun", "2_42"); // Attack Run
                    put("clear", "2_59"); // You're All Clear Kid!
                    put("trench", "2_62"); // Death Star: Trench
                    put("tech", "2_19"); // Rebel Tech
                    put("trooper", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AdvancePreparationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Advance Preparation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AdvancePreparationUsedPlacesNamedCardOutOfPlayToRetrieveOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("attackrun"), scn.GetLSCard("clear"), scn.GetLSCard("trench"), scn.GetLSCard("tech"), scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"), "Retrieve 1 Force");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("attackrun"), scn.GetLSCard("clear"), scn.GetLSCard("trench"), scn.GetLSCard("tech")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("trooper")));
        scn.LSChooseCard(scn.GetLSCard("clear"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("clear"));
        assertEquals(0, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void AdvancePreparationUsedNeedsNamedCardInHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void AdvancePreparationLostUsesThreeForceToRetrieveAttackRun() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("attackrun"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("attackrun"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("attackrun"));
    }

    @Test
    public void AdvancePreparationLostNeedsThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("attackrun"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSPass();
        scn.DrainLSForcePileTo(2);
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSPlayLostInterruptAvailable(scn.GetLSCard("card")));
    }
}
