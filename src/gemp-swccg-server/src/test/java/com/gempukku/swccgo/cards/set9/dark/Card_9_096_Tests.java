package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** We're In Attack Position Now */
public class Card_9_096_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("frigate", "9_80"); // Nebulon-B Frigate
                    put("biggs", "1_3"); // Biggs Darklighter
                }},
                new HashMap<>() {{
                    put("order", "9_96"); // We're In Attack Position Now
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("cruiser", "1_302"); // Imperial-Class Star Destroyer
                    put("immune", "9_154"); // Chimaera
                    put("general2", "1_178"); // General Tagge
                    put("pilot", "1_180"); // Imperial Pilot
                    put("admiral", "9_97"); // Admiral Chiraneau
                    put("danz", "2_85"); // Danz Borin
                    put("slave", "5_177"); // Slave I
                    put("tatooine", "1_289"); // Tatooine
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("wastes", "1_293"); // Tatooine: Jundland Wastes
                    put("tagge", "1_178"); // General Tagge
                    put("praji", "1_167"); // Commander Praji
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WereInAttackPositionNowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals("We're In Attack Position Now", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetTatooineScenario(boolean order) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveLocationToTable(scn.GetDSCard("wastes"));
        if (order)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        return scn;
    }

    /** What a Dark Side pilot pays to deploy aboard a starship at Tatooine. */
    private int GetDeployCostAboard(boolean order, String pilot, String starship) {
        var scn = GetTatooineScenario(order);
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(starship));
        scn.MoveCardsToDSHand(scn.GetDSCard(pilot));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(pilot));
        scn.DSChooseCard(scn.GetDSCard(starship));
        if (TK(27, scn.DSDecisionAvailable("capacity slot")))
            scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard(starship), scn.GetDSCard(pilot)));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void WereInAttackPositionNowMakesPilotsDeployForLessAboardCapitalStarships() {
        // Imperial Pilot and Danz Borin print deploy 2, Admiral Chiraneau 3
        assertEquals(2, GetDeployCostAboard(false, "pilot", "destroyer"));
        assertEquals(2 - 1, GetDeployCostAboard(true, "pilot", "destroyer"));
        assertEquals(3, GetDeployCostAboard(false, "admiral", "destroyer"));
        assertEquals(3 - 2, GetDeployCostAboard(true, "admiral", "destroyer"));
        // a starfighter
        assertEquals(2, GetDeployCostAboard(true, "danz", "slave"));
    }

    @Test
    public void WereInAttackPositionNowAlsoReducesOpponentsPilots() {
        var scn = GetTatooineScenario(true);
        var frigate = scn.GetLSCard("frigate");
        var biggs = scn.GetLSCard("biggs");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), frigate);
        scn.MoveCardsToLSHand(biggs);
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(biggs);
        scn.LSChooseCard(frigate);
        if (TK(58, scn.LSDecisionAvailable("capacity slot")))
            scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(frigate, biggs));
        assertEquals(force - (2 - 1), scn.GetLSForcePileCount());
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void WereInAttackPositionNowMakesCapitalStarshipsWithPilotCharacterImmuneToAttrition() {
        var scn = GetTatooineScenario(true);
        var destroyer = scn.GetDSCard("destroyer");
        var frigate = scn.GetLSCard("frigate");
        var slave = scn.GetDSCard("slave");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), destroyer, frigate, slave);
        // a permanent pilot is not a pilot character
        assertEquals(0, GetImmunity(scn, destroyer), scn.epsilon);

        scn.BoardAsPilot(destroyer, scn.GetDSCard("pilot"));
        scn.BoardAsPilot(frigate, scn.GetLSCard("biggs"));
        scn.BoardAsPilot(slave, scn.GetDSCard("danz"));
        assertEquals(4, GetImmunity(scn, destroyer), scn.epsilon);
        assertEquals(4, GetImmunity(scn, frigate), scn.epsilon);
        assertEquals(0, GetImmunity(scn, slave), scn.epsilon);
    }

    @Test
    public void WereInAttackPositionNowAddsTwoToImmunityOfCapitalStarshipThatHasIt() {
        var scn = GetTatooineScenario(false);
        var starship = scn.GetDSCard("immune");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), starship);
        scn.BoardAsPilot(starship, scn.GetDSCard("pilot"));
        float before = GetImmunity(scn, starship);
        assertTrue(before > 0);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        assertEquals(before + 2, GetImmunity(scn, starship), scn.epsilon);
    }

    /** A general at Jawa Camp and a commander at Jundland Wastes; both control their battleground site. */
    private VirtualTableScenario GetGeneralScenario(boolean system, boolean contested) {
        var scn = GetTatooineScenario(true);
        if (system)
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("tagge"));
        scn.MoveCardsToLocation(scn.GetDSCard("wastes"), scn.GetDSCard("praji"));
        if (contested)
            scn.MoveCardsToLocation(scn.GetDSCard("wastes"), scn.GetLSFiller(1));
        // controlled, but without a general or commander
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        // a general, but at a site that is not related to Tatooine
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("general2"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void WereInAttackPositionNowMakesOpponentLoseForceForEachRelatedSiteYourGeneralOrCommanderControls() {
        for (boolean contested : new boolean[]{false, true}) {
            var scn = GetGeneralScenario(true, contested);
            var order = scn.GetDSCard("order");
            int amount = contested ? 1 : 2;
            int lost = scn.GetLSLostPileCount();
            assertTrue(scn.DSCardActionAvailable(order, "lose " + amount + " Force"));
            scn.DSUseCardAction(order, "lose " + amount + " Force");
            scn.PassAllResponses();
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(lost + amount, scn.GetLSLostPileCount());

            // once per control phase, and not again at the end of it
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(order));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(lost + amount, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void WereInAttackPositionNowForceLossHappensAtEndOfControlPhaseIfNotUsed() {
        var scn = GetGeneralScenario(true, false);
        int lost = scn.GetLSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void WereInAttackPositionNowForceLossNeedsOccupiedRelatedSystem() {
        var scn = GetGeneralScenario(false, false);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("order")));
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 9_96 " + n + " " + b); return b; }
}
