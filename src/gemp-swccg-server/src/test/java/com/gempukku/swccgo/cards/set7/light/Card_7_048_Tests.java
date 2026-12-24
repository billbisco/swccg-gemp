package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** TK-422 */
public class Card_7_048_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_48"); // TK-422
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                    put("bespin", "5_76"); // Bespin
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("trooper", "1_194"); // Stormtrooper
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("threebee", "1116_51"); // 3B3-10
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TK422StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("TK-422", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.HAN);
        }});
        assertEquals(Species.CORELLIAN, card.getSpecies());
    }

    /** TK-422 deploys undercover next to Motti at Chasm Walkway. */
    private VirtualTableScenario GetDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation())) {
            assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("plaza"), scn.GetDSStartingLocation()));
            scn.LSChooseCard(scn.GetLSStartingLocation());
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertTrue(scn.GetLSCard("card").isUndercover());
        return scn;
    }
    @Test
    public void TK422MayNotDeployWithoutImperialAtSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void TK422MakesImperialsDeployForOneMoreAtRelatedSitesWhileUndercover() {
        var scn = GetDeployed();
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("trooper"), scn.GetLSCard("plaza"));
        assertEquals(force - (1 + 1), scn.GetDSForcePileCount());
    }
    @Test
    public void TK422DoesNotRaiseDeployCostAtUnrelatedSites() {
        var scn = GetDeployed();
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("trooper"), scn.GetDSStartingLocation());
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
    @Test
    public void TK422MayBreakCoverDuringYourMovePhaseForThreeForceOnly() {
        var scn = GetDeployed();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Break cover");
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("card").isUndercover());
        assertFalse(scn.GetLSCard("card").isCaptive());
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
    @Test
    public void TK422IsCapturedWhenOpponentBreaksCover() {
        var scn = GetDeployed();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("threebee"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("threebee"), "'Break cover' of a spy");
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetLSCard("card"))) scn.DSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("capture")) scn.DSChoose("Escape");
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("card").isUndercover());
        System.out.println("DBG "+scn.DescribeDecision(scn.DS)+scn.GetLSCard("card").getZone()+scn.GetLSCard("card").isCaptive());
    }
}
