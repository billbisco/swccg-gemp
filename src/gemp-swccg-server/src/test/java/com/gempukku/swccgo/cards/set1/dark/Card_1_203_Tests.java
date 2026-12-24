package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Fusion Generator Supply Tanks */
public class Card_1_203_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "1_203"); // Fusion Generator Supply Tanks
                    put("dockingBay", "1_291"); // Tatooine: Docking Bay 94
                    put("onyx2", "9_161"); // Onyx 2
                    put("saber2", "9_163"); // Saber 2
                    put("veers", "3_87"); // General Veers
                    put("dantooine", "1_282"); // Dantooine
                    put("cloudCity", "5_165"); // Bespin: Cloud City
                    put("eastPlatform", "5_169"); // Cloud City: East Platform (Docking Bay)
                    put("devastator", "1_301"); // Devastator
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_289"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FusionGeneratorSupplyTanksStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Fusion Generator Supply Tanks", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Fusion Generator Supply Tanks is in hand in your deploy phase, with a starship at each of these locations. */
    private VirtualTableScenario GetDeployScenario(boolean dockingBayOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        if (dockingBayOnTable) {
            scn.MoveLocationToTable(scn.GetDSCard("dockingBay"));
            scn.MoveCardsToLocation(scn.GetDSCard("dockingBay"), scn.GetDSCard("saber2"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("onyx2"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("onyx2"), scn.GetDSCard("veers"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void FusionGeneratorSupplyTanksDeploysOnlyOnYourStarshipAtASystemWithARelatedDockingBay() {
        var scn = GetDeployScenario(true);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("onyx2")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("devastator")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("saber2")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        scn.DSChooseCard(scn.GetDSCard("onyx2"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("onyx2"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void FusionGeneratorSupplyTanksMayNotDeployWithoutARelatedDockingBay() {
        var scn = GetDeployScenario(false);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void FusionGeneratorSupplyTanksDeploysOnYourStarshipAtASectorWithARelatedDockingBay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cloudCity"));
        scn.MoveLocationToTable(scn.GetDSCard("eastPlatform"));
        scn.MoveCardsToLocation(scn.GetDSCard("cloudCity"), scn.GetDSCard("onyx2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("onyx2"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("onyx2"), scn.GetDSCard("card")));
    }

    @Test
    public void FusionGeneratorSupplyTanksAddsOneToHyperspeedPowerAndManeuverOfItsStarshipOnly() {
        var scn = GetDeployScenario(true);
        var ship = scn.GetDSCard("onyx2");
        int hyperspeed = scn.GetHyperspeed(ship);
        int power = scn.GetPower(ship);
        int maneuver = scn.GetManeuver(ship);
        int otherPower = scn.GetPower(scn.GetDSCard("devastator"));
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(ship);
        scn.PassAllResponses();
        assertEquals(hyperspeed + 1, scn.GetHyperspeed(ship));
        assertEquals(power + 1, scn.GetPower(ship));
        assertEquals(maneuver + 1, scn.GetManeuver(ship));
        assertEquals(otherPower, scn.GetPower(scn.GetDSCard("devastator")));
    }
}
