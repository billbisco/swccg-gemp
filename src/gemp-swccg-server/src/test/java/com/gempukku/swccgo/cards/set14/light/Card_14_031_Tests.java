package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Get To Your Ships! */
public class Card_14_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_31"); // Get To Your Ships!
                    put("bravo5", "14_57"); // Bravo 5
                    put("ellberger", "14_21"); // Officer Ellberger
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("naboo", "12_78"); // Naboo
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GetToYourShipsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Get To Your Ships!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Uses the Effect with one card in hand and the other in Reserve Deck. */
    private void DeployPair(VirtualTableScenario scn, PhysicalCardImpl inHand, PhysicalCardImpl inReserveDeck) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(inHand);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("xwing"), scn.GetLSCard("luke"), inReserveDeck);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reveal");
        scn.LSChooseCard(inHand);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(inReserveDeck);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("naboo"), scn.GetLSCard("bravo5"));
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("bravo5"), scn.GetLSCard("ellberger")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test

    public void GetToYourShipsDeploysStarfighterFromHandWithMatchingPilotFromReserveDeck() {

        var scn = GetScenario();
        DeployPair(scn, scn.GetLSCard("bravo5"), scn.GetLSCard("ellberger"));
    }

    @Test
    public void GetToYourShipsDeploysMatchingPilotFromHandWithStarfighterFromReserveDeck() {
        var scn = GetScenario();
        DeployPair(scn, scn.GetLSCard("ellberger"), scn.GetLSCard("bravo5"));
    }

    @Test
    public void GetToYourShipsMayNotRevealStarfighterWithPermanentPilotOrBeUsedOutsideDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void GetToYourShipsIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("card"), Title.Alter));
    }
}
