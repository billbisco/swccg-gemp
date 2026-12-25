package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Obsidian 10 */
public class Card_9_159_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                    put("field", "4_81"); // Asteroid Field
                    put("clouds", "5_85"); // Clouds
                    put("xwing", "1_146"); // X-wing
                    put("bespin", "5_76"); // Bespin
                }},
                new HashMap<>() {{
                    put("os10", "7_194"); // OS-72-10
                    put("tie", "1_304"); // TIE Fighter
                    put("tarkin", "1_180"); // Imperial Pilot
                    put("car", "7_311"); // Combat Cloud Car
                    put("card", "9_159"); // Obsidian 10
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Obsidian10StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Obsidian 10", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getManeuver(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.OBSIDIAN_SQUADRON);
        }});
    }

    @Test
    public void Obsidian10Os7210DeploysForTwoLessAboard() {
        int[] cost = new int[2];
        for (int i = 0; i < 2; ++i) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetDSCard("card"));
            scn.MoveCardsToDSHand(scn.GetDSCard("os10"));
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("os10"));
            scn.DSChooseCard(i == 0 ? scn.GetDSStartingLocation() : scn.GetDSCard("card"));
            scn.PassAllResponses();
            cost[i] = force - scn.GetDSForcePileCount();
        }
        assertEquals(3, cost[0]);
        assertEquals(3 - 2, cost[1]);
    }

    /** Light Side starts a battle at this location, where Dark Side has a Combat Cloud Car or a TIE Fighter. */
    private VirtualTableScenario Battle(boolean clouds, boolean pilotInHand) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("clouds"));
        var location = scn.GetLSCard(clouds ? "clouds" : "bespin");
        scn.MoveCardsToLocation(location, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        if (pilotInHand)
            scn.MoveCardsToDSHand(scn.GetDSCard("os10"));
        scn.EnsureDSForcePile(9);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(location, "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void Obsidian10MayDeployWithAPilotAsAReactToACloudSector() {
        var scn = Battle(true, true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("os10"));
        scn.DSChooseCard(scn.GetLSCard("clouds"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("clouds"), scn.GetDSCard("card"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("os10")));
        assertEquals(force - 1 - (3 - 2), scn.GetDSForcePileCount());
        var system = Battle(false, true);
        assertFalse(system.DSCardActionAvailable(system.GetDSCard("card")));
        var alone = Battle(true, false);
        assertFalse(alone.DSCardActionAvailable(alone.GetDSCard("card")));
    }

    @Test
    public void Obsidian10MayDeployWithAPilotAsAReactToAnAsteroidSector() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        var field = scn.GetLSCard("field");
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(field, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("os10"));
        scn.EnsureDSForcePile(9);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(field, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("os10"));
        scn.DSChooseCard(field);
        scn.PassAllResponses();
        assertAtLocation(field, scn.GetDSCard("card"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("os10")));
    }
}
