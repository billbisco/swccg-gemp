package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Corporal Marmor */
public class Card_9_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corporalMarmor", "9_10");
                    put("facilities", "7_58"); // Docking And Repair Facilities
                    put("cruiser", "9_76"); // Liberty
                    put("bay", "1_129"); // Docking Bay 94
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("a", "1_28"); // Rebel Trooper
                    put("b", "1_28"); // Rebel Trooper
                    put("yavin", "1_135"); // Yavin 4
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
    public void CorporalMarmorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corporalMarmor").getBlueprint();
        
        assertEquals("Corporal Marmor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side takes the held starship from Docking And Repair Facilities into hand; returns the Force used. */
    private int GetForceUsed(boolean withMarmor, String starship) {
        var scn = GetScenario();
        var corporalMarmor = scn.GetLSCard("corporalMarmor");
        var facilities = scn.GetLSCard("facilities");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(facilities);
        scn.StackCardsOn(facilities, scn.GetLSCard(starship));
        if (withMarmor) {
            scn.MoveCardsToLocation(dstart, corporalMarmor);
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(facilities);
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard(starship));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CorporalMarmorReducesXByThreeOnDockingAndRepairFacilitiesWhenAStarCruiserIsHeldThere() {
        var scn = GetScenario();
        //test1: Star Cruiser
        //test2: not an X-wing
        assertEquals(GetForceUsed(false, "cruiser") - 3, GetForceUsed(true, "cruiser")); //test1
        assertEquals(GetForceUsed(false, "xwing"), GetForceUsed(true, "xwing")); //test2
    }

    @Test
    public void CorporalMarmorRetrievesOneForceWhenYouDeployAStarfighterToHisDockingBayOncePerTurn() {
        var scn = GetScenario();
        var corporalMarmor = scn.GetLSCard("corporalMarmor");
        var bay = scn.GetLSCard("bay");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var a = scn.GetLSCard("a");
        var b = scn.GetLSCard("b");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, corporalMarmor);
        scn.MoveCardsToLSHand(xwing, xwing2);
        scn.MoveCardsToTopOfLSLostPile(a, b);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(bay);
        while (!scn.LSDecisionAvailable("Optional responses") || !scn.LSCardActionAvailable(corporalMarmor)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(corporalMarmor);
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
        scn.DSPass();
        scn.LSDeployCard(xwing2);
        scn.LSChooseCard(bay);
        while (!(scn.AwaitingDSDeployPhaseActions())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(corporalMarmor));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(bay, xwing2);
    }

    @Test
    public void CorporalMarmorDoesNotRetrieveForceWhenAStarfighterDeploysElsewhere() {
        var scn = GetScenario();
        var corporalMarmor = scn.GetLSCard("corporalMarmor");
        var bay = scn.GetLSCard("bay");
        var xwing = scn.GetLSCard("xwing");
        var a = scn.GetLSCard("a");
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(bay, corporalMarmor);
        scn.MoveCardsToLSHand(xwing);
        scn.MoveCardsToTopOfLSLostPile(a);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(yavin);
        while (!(scn.AwaitingDSDeployPhaseActions())) {
            assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardActionAvailable(corporalMarmor));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(yavin, xwing);
    }
}
