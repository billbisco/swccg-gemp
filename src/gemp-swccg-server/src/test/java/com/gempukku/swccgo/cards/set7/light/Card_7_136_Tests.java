package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hidden Base / Systems Will Slip Through Your Fingers */
public class Card_7_136_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rendezvous", "7_123"); // Rendezvous Point
                    put("coruscant", "7_116"); // Coruscant
                    put("kessel", "1_126"); // Kessel
                    put("tatooine", "1_127"); // Tatooine
                    put("yavin", "1_135"); // Yavin 4
                    put("hoth", "3_55"); // Hoth
                    put("endor", "8_68"); // Endor
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("card", "7_136"); // Hidden Base / Systems Will Slip Through Your Fingers
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                45, 45,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("card", "7_136");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                }, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("indicator", "1_126");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                }, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HiddenBaseSystemsWillSlipThroughYourFingersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hidden Base", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Rendezvous Point deploys at the start; Kessel is the 'Hidden Base'. */
    private VirtualTableScenario GetStarted() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetLSCard("rendezvous").getZone().isInPlay());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("indicator")));
        return scn;
    }

    /** One system in each of your deploy phases; the flip is offered after five battlegrounds and the 'Hidden Base'. */
    @Test
    public void HiddenBaseSystemsWillSlipThroughYourFingersDeploysOneSystemEachDeployPhaseAndFlipsAfterFiveBattlegroundsAndTheHiddenBase() {
        var scn = GetStarted();
        var card = scn.GetLSCard("card");
        for (String system : new String[]{"tatooine", "yavin", "hoth", "endor", "kessel"}) {
            if (!scn.GetCurrentPlayer().equals(scn.LS))
                scn.SkipToLSTurn(Phase.DEPLOY);
            else {
                scn.SkipToDSTurn();
                scn.SkipToLSTurn(Phase.DEPLOY);
            }
            assertFalse(system, scn.LSCardActionAvailable(card, "Flip"));
            scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard(system));
            scn.LSUseCardAction(card, "Deploy system");
            scn.LSChooseCard(scn.GetLSCard(system));
            scn.PassAllResponses();
            while (scn.GetCurrentDecision().getText().contains("deploy"))
                scn.LSChoose("Left");
            scn.PassAllResponses();
            assertTrue(system, scn.GetLSCard(system).getZone().isInPlay());
            scn.DSPass();
            assertFalse(system, scn.LSCardActionAvailable(card, "Deploy system"));
        }
        // Kessel is a battleground itself and counts as one of the five
        scn.LSUseCardAction(card, "Flip");
        scn.PassAllResponses();
        assertTrue(card.isFlipped());
    }

    @Test
    public void HiddenBaseSystemsWillSlipThroughYourFingersLimitsYourForceDrainsAtSystemsToOneForce() {
        var scn = GetStarted();
        var system = scn.GetLSCard("coruscant");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(3, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), system, scn.LS), VirtualTableScenario.epsilon);
        int life = scn.GetDSLifeForceRemaining();
        scn.LSForceDrainAt(system);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
    }
}
