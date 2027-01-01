package com.gempukku.swccgo.cards.set3.dark;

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

/** Crash Landing */
public class Card_3_120_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "3_69"); // Snowspeeder
                    put("speeder2", "3_69"); // Snowspeeder
                    put("pilot", "3_4"); // Dack Ralter
                    put("pilot2", "1_28"); // Rebel Trooper
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                }},
                new HashMap<>() {{
                    put("atat", "3_155"); // Blizzard 2
                    put("atat2", "3_155"); // Blizzard 2
                    put("driver", "3_83"); // AT-AT Driver
                    put("driver2", "3_83"); // AT-AT Driver
                    put("cannon", "3_158"); // AT-AT Cannon
                    put("mountains", "104_4"); // Hoth: Mountains (6th Marker)
                    put("card", "3_120"); // Crash Landing
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CrashLandingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Crash Landing", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Dark Side's control phase: a piloted AT-AT and a Snowspeeder at the Marketplace, Crash Landing in hand. */
    private VirtualTableScenario GetReady(boolean withWeapon) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("atat"), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetDSCard("atat"), scn.GetDSCard("driver"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("pilot"));
        if (withWeapon)
            scn.AttachCardsTo(scn.GetDSCard("atat"), scn.GetDSCard("cannon"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private boolean IsCrashed(boolean withWeapon, int destiny) {
        var scn = GetReady(withWeapon);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("atat"));
        scn.DSChooseCard(scn.GetLSCard("speeder"));
        scn.PassAllResponses();
        return scn.GetLSCard("speeder").isCrashed();
    }

    @Test
    public void CrashLandingCrashesTheVehicleIfTotalDestinyIsMoreThanThree() {
        assertTrue(IsCrashed(false, 4));
        assertFalse(IsCrashed(false, 3));
    }

    @Test
    public void CrashLandingAddsOneIfTheAtAtHasAVehicleWeapon() {
        assertTrue(IsCrashed(true, 3));
        assertFalse(IsCrashed(true, 2));
    }

    /** An AT-AT with no target at the same or an adjacent site can't be chosen. */
    @Test
    public void CrashLandingOffersOnlyAnAtAtNearATarget() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mountains"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("atat"), scn.GetLSCard("speeder"));
        scn.MoveCardsToLocation(scn.GetDSCard("mountains"), scn.GetDSCard("atat2"));
        scn.BoardAsPilot(scn.GetDSCard("atat"), scn.GetDSCard("driver"));
        scn.BoardAsPilot(scn.GetDSCard("atat2"), scn.GetDSCard("driver2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("atat2")));
        scn.DSChooseCard(scn.GetDSCard("atat"));
        scn.DSChooseCard(scn.GetLSCard("speeder"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("speeder").isCrashed());
    }
}
