package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of It Can Wait (3_44o; docs/legacy-versions.md "Text states").
 * As printed it returns any deployed card (also Effects and other cards; not a location), and on the opponent's next turn that card
 * must be deployed, if possible, to same location for free: the opponent may do so during the turn, otherwise it is
 * deployed at the end of the deploy phase. The current text: only a character, starship, vehicle, weapon or device, and
 * it may deploy for free, anywhere.
 */
public class Card_3_044_TextStates_Tests extends TextStateTestBase {
    @Test
    public void ItCanWaitPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_44o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_44", "Printed",
                "If opponent just deployed a card, use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, that card must be deployed (if possible) to same location (for free).",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Dark Side deploys a card (a Stormtrooper to the Marketplace, or an Effect); Light Side is about to respond. */
    private static VirtualTableScenario deployed(String id, String cardId, boolean toMarketplace) {
        var scn = ground(Map.of("wait", id), Map.of("card", cardId, "cantina", "1_290"));
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLSHand(scn.GetLSCard("wait"));
        scn.MoveCardsToDSHand(card);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        if (toMarketplace) {
            scn.DSChooseCard(scn.GetDSStartingLocation());
        }
        passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("wait"), "Return"));
        return scn;
    }

    private static void returnToHand(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("wait"), "Return");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void ItCanWaitPrintedCardDeploysForFreeOnlyToSameLocation() {
        for (String id : List.of("3_44o", "3_44")) {
            var scn = deployed(id, "1_194", true);
            returnToHand(scn);
            var trooper = scn.GetDSCard("card");
            scn.SkipToDSTurn(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
<<<<<<< HEAD
            // The card always deploys for free as printed; it may do so with the errata
            scn.DSUseCardAction(trooper, id.equals("3_44o") ? "Deploy" : "Deploy for free");
=======
            if (id.equals("3_44o"))
                scn.DSDeployCard(trooper);
            else
                scn.DSUseCardAction(trooper, "Deploy for free");
>>>>>>> vp/dp6
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()) || scn.GetCardsAtLocation(scn.GetDSStartingLocation()).contains(trooper));
            assertEquals(id.equals("3_44"), scn.DSHasCardChoiceAvailable(scn.GetDSCard("cantina")));
            if (scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())) {
                scn.DSChooseCard(scn.GetDSStartingLocation());
            }
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSStartingLocation(), trooper);
            assertEquals(force, scn.GetDSForcePileCount());
        }
    }

    @Test
    public void ItCanWaitPrintedCardMustBeDeployedAtTheEndOfTheDeployPhase() {
        for (String id : List.of("3_44o", "3_44")) {
            var scn = deployed(id, "1_194", true);
            returnToHand(scn);
            var trooper = scn.GetDSCard("card");
            scn.SkipToDSTurn(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            for (int i = 0; i < 20 && scn.GetCurrentPhase() == Phase.DEPLOY; ++i) {
                if (scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())) {
                    scn.DSChooseCard(scn.GetDSStartingLocation());
                }
                else {
                    pass(scn);
                }
            }
            if (id.equals("3_44o")) {
                assertAtLocation(scn.GetDSStartingLocation(), trooper);
                assertEquals(force, scn.GetDSForcePileCount());
            }
            else {
                assertInHand(trooper);
            }
        }
    }

    @Test
    public void ItCanWaitPrintedReturnsAnyCardAlsoAnEffect() {
        // Astromech Shortage (3 Force)
        var scn = deployed("3_44o", "2_116", false);
        assertTrue(lightMay(scn, scn.GetLSCard("wait"), "Return"));
        returnToHand(scn);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(darkMay(scn, scn.GetDSCard("card"), "for free"));

        var bare = deployed("3_44", "2_116", false);
        assertFalse(lightMay(bare, bare.GetLSCard("wait"), "Return"));
    }
}
