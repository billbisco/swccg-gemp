package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

/** ''Sentinel''-Class Landing Craft */
public class Card_7_307_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("tatooine", "1_289"); // Tatooine
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                    put("laser", "1_315"); // Gaderffii Stick
                    put("bike", "8_169"); // Speeder Bike
                    put("bike2", "8_169"); // Speeder Bike
                    put("bantha", "1_307"); // Bantha
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("card", "7_307"); // Sentinel-Class Landing Craft
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SentinelClassLandingCraftStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sentinel-Class Landing Craft", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getHyperspeed(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void SentinelClassLandingCraftCarriesTwoSpeederBikes() {
        var scn = GetScenario();
        scn.StartGame();
        var card = scn.GetDSCard("card");
        var bay = scn.GetDSCard("bay");
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, card);
        scn.MoveCardsToDSHand(scn.GetDSCard("bike"), scn.GetDSCard("bike2"), scn.GetDSCard("bantha"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        for (String bike : new String[] {"bike", "bike2"}) {
            scn.DSDeployCard(scn.GetDSCard(bike));
            scn.DSChooseCard(card);
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(card, scn.GetDSCard(bike)));
            scn.LSPass();
        }
        scn.DSDeployCard(scn.GetDSCard("bantha"));
        assertFalse(scn.DSHasCardChoiceAvailable(card));
        assertEquals(4, scn.GetPassengerCapacity(card));
    }

    @Test
    public void SentinelClassLandingCraftAcceptsAStarshipCannon() {
        var scn = GetScenario();
        scn.StartGame();
        var card = scn.GetDSCard("card");
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), card, scn.GetDSCard("destroyer"));
        scn.MoveCardsToDSHand(scn.GetDSCard("cannon"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("cannon"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(card, scn.GetDSCard("cannon")));
    }

    @Test
    public void SentinelClassLandingCraftTakesOffAndLandsForFree() {
        var scn = GetScenario();
        scn.StartGame();
        var card = scn.GetDSCard("card");
        var bay = scn.GetDSCard("bay");
        var system = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, card);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Take off");
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, card);
        assertEquals(force, scn.GetDSForcePileCount());
        scn.SkipToDSTurn(Phase.MOVE);
        force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Land");
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        assertAtLocation(bay, card);
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
