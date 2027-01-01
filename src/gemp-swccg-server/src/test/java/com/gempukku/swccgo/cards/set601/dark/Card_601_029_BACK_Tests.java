package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_029_BACK_Tests {
    /** The Objective outside the deck, so that the game does not start with it. */
    private static final StartingSetup OBJECTIVE_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operation", "601_29"); // Wookiee Slaving Operation / Indentured To The Empire
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("scum", "6_149"); // Scum And Villainy: retrieve 2 Force whenever you initiate battle
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("weequay", "6_131");
                    put("trandoshan", "6_126"); // a slaver with this Objective
                    put("tie", "1_304");
                    put("walker", "3_156"); // Blizzard Walker
                    put("storm", "1_194");
                    put("barrier", "1_249");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, OBJECTIVE_OUTSIDE_DECK,
                VirtualTableScenario.Open);
    }

    /** You initiate a battle and retrieve the two cards. */
    private VirtualTableScenario RetrieveDuringBattle(String first, String second) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("scum"));
        scn.GetDSCard("operation").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("operation"));
        scn.gameState().flipCard(scn.game(), scn.GetDSCard("operation"), true);
        scn.MoveCardsToLocation(site, scn.GetDSCard("weequay"), scn.GetLSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard(second), scn.GetDSCard(first));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn;
    }

    /** Passes responses until the Objective may be used; false if that does not happen before the weapons segment. */
    private boolean Offered(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("operation"), "retrieved card"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return false;
    }

    @Test
    public void IndenturedToTheEmpireTakesAnyOneOfTheRetrievedSlaversStarshipsOrVehiclesIntoHand() {
        //test1: offered when both cards were retrieved; test2: either card may be chosen; test3: once per turn
        var scn = RetrieveDuringBattle("tie", "trandoshan");
        assertTrue(Offered(scn));
        assertEquals(0, scn.GetDSLostPileCount()); //test1
        scn.DSUseCardAction(scn.GetDSCard("operation"), "retrieved card");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("tie"));
        assertFalse(Offered(scn)); //test3
        assertInHand(scn.GetDSCard("tie")); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("trandoshan"));
    }

    @Test
    public void IndenturedToTheEmpireMayTakeOnlyASlaverStarshipOrVehicle() {
        //test1: a vehicle, not the Interrupt retrieved with it; test2: nothing for a Stormtrooper and an Interrupt
        var scn = RetrieveDuringBattle("walker", "barrier");
        assertTrue(Offered(scn));
        scn.DSUseCardAction(scn.GetDSCard("operation"), "retrieved card");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("walker")); //test1
        assertInZone(Zone.USED_PILE, scn.GetDSCard("barrier"));
        assertFalse(Offered(RetrieveDuringBattle("storm", "barrier"))); //test2
    }

    @Test
    public void IndenturedToTheEmpireTakingARetrievedCardIsOptional() {
        var scn = RetrieveDuringBattle("tie", "trandoshan");
        assertTrue(Offered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tie"), scn.GetDSCard("trandoshan"));
    }
}
