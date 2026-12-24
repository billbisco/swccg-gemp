package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "12_17");
                    put("bay", "12_74");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("beaten", "5_163");
                    put("saber", "9_178");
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
    public void MasterQuiGonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals("Master Qui-Gon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.QUIGON));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.JEDI_MASTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Force used to deploy Qui-Gon to the site. */
    private int DeployTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var quigon = scn.GetLSCard("quigon");
        scn.MoveCardsToLSHand(quigon);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(quigon, site);
        assertAtLocation(site, quigon);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MasterQuiGonDeploysForTwoLessOnCoruscant() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        assertEquals(8 - 2, DeployTo(scn, bay));
    }

    @Test
    public void MasterQuiGonDeploysAtNormalCostElsewhere() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        assertEquals(8, DeployTo(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void MasterQuiGonReturnsToHandWithAllCardsOnHimForFourForceDuringYourMovePhaseIfOpponentHasDarkJedi() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        //test1: not in another phase
        //test2: 4 Force
        //test3: the cards on him go too
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        scn.AttachCardsTo(quigon, blaster);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        assertFalse(scn.LSCardActionAvailable(quigon, "Return to hand")); //test1
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(quigon, "Return to hand");
        scn.PassAllResponses();
        assertEquals(4, force - scn.GetLSForcePileCount()); //test2
        assertInHand(quigon, blaster); //test3
    }

    @Test
    public void MasterQuiGonCannotReturnToHandWithoutOpponentsDarkJediOrWithThreeForce() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        //test1: no Dark Jedi
        //test2: 3 Force
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(4);
        assertFalse(scn.LSCardActionAvailable(quigon, "Return to hand")); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardActionAvailable(quigon, "Return to hand")); //test2
    }

    @Test
    public void MasterQuiGonIsImmuneToAttrition() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon);
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), quigon), scn.epsilon);
    }

    @Test
    public void MasterQuiGonIsImmuneToYouAreBeaten() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var vader = scn.GetDSCard("vader");
        var beaten = scn.GetDSCard("beaten");
        var saber = scn.GetDSCard("saber");
        //test1: Vader is present with his lightsaber, Qui-Gon is the only target
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon, vader);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(beaten);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        assertFalse(scn.DSCardPlayAvailable(beaten, "Target")); //test1
    }
}
