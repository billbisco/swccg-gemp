package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Starships that "may deploy with a pilot as a 'react'": never without one, not even into a Star Destroyer's hold. */
public class StarshipsThatReactWithAPilotTests {

    /** Light Side starts a battle where Dark Side has the given starship and a Star Destroyer; the reacting one is in hand. */
    private VirtualTableScenario GetDarkScenario(String reacting, String pilot, String present, boolean pilotInHand) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("reacting", reacting);
                    put("pilot", pilot);
                    put("present", present);
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("presentPilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("present"), scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("present"), scn.GetDSCard("presentPilot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("reacting"));
        if (pilotInHand) {
            scn.MoveCardsToDSHand(scn.GetDSCard("pilot"));
        }
        scn.EnsureDSForcePile(9);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(system, "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    private void AssertReactsOnlyWithPilot(String reacting, String pilot, String present, int cost) {
        var without = GetDarkScenario(reacting, pilot, present, false);
        without.DSExpectDecision("BATTLE_INITIATED");
        assertFalse(without.DSCardActionAvailable(without.GetDSCard("reacting")));

        var scn = GetDarkScenario(reacting, pilot, present, true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("reacting"), "react");
        scn.DSChooseCard(scn.GetDSCard("pilot"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("reacting"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("reacting"), scn.GetDSCard("pilot")));
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void SlaveIReactsOnlyWithPilot() {
        AssertReactsOnlyWithPilot("5_177", "5_91", "1_303", 5 + 5);
    }

    @Test
    public void Onyx2ReactsOnlyWithPilot() {
        AssertReactsOnlyWithPilot("9_161", "1_180", "1_303", 3 + 2);
    }

    @Test
    public void Black4ReactsOnlyWithPilotToBattleWhereYouHaveTIE() {
        AssertReactsOnlyWithPilot("2_151", "1_180", "1_303", 2 + 2);
    }

    @Test
    public void Black4ReactsForFreeOnlyWithPilotWhereYouHaveBlack2() {
        AssertReactsOnlyWithPilot("2_151", "1_180", "1_299", 0);
    }

    @Test
    public void Saber4ReactsOnlyWithPilotToBattleWhereYouHaveTIE() {
        AssertReactsOnlyWithPilot("9_165", "1_180", "1_303", 2 + 2);
    }

    @Test
    public void Saber4ReactsForFreeOnlyWithPilotWhereYouHaveSaberSquadronTIE() {
        AssertReactsOnlyWithPilot("9_165", "1_180", "9_163", 0);
    }
}
