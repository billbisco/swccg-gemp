package com.gempukku.swccgo.rules.captives;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Light Side holds no captives: when an escort becomes a Light Side character, its captives are released. */
public class LightSideEscortTests {
    private VirtualTableScenario scn;

    private void bobaHoldsTwoCaptivesAndCrossesOver(boolean onLightsTurn) {
        scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        var boba = scn.GetDSCard("boba");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), boba);
        scn.CaptureCardWith(boba, scn.GetLSCard("chewie"));
        scn.CaptureCardWith(boba, scn.GetLSCard("leia"));
        if (onLightsTurn)
            scn.SkipToLSTurn(Phase.CONTROL);
        else
            scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2, scn.gameState().getCaptivesOfEscort(boba).size());
        scn.gameState().crossOverCharacterOnTable(boba);
        // The next thing that happens makes the rule look at the table
        for (int i = 0; i < 6 && !scn.GetCurrentDecision().getText().startsWith("Choose character to release"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.GetCurrentDecision().getText(), scn.GetCurrentDecision().getText().startsWith("Choose character to release"));
    }

    private void releaseBoth(boolean lightChooses) {
        var chewie = scn.GetLSCard("chewie");
        var leia = scn.GetLSCard("leia");
        if (lightChooses)
            scn.LSChooseCard(chewie);
        else
            scn.DSChooseCard(chewie);
        for (int i = 0; i < 20 && (chewie.isCaptive() || leia.isCaptive()); i++) {
            if (scn.LSReleaseDecisionAvailable())
                scn.LSChooseRally();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(chewie.isCaptive() || leia.isCaptive());
        assertAtLocation(scn.GetLSStartingLocation(), chewie, leia, scn.GetDSCard("boba"));
    }

    @Test
    public void CaptivesOfAnEscortThatCrossesOverAreReleased() {
        //test1: on Dark's turn the Dark player, who orders the automatic actions, chooses who is released first
        //test2: both captives are free at the site
        bobaHoldsTwoCaptivesAndCrossesOver(false);
        assertTrue(scn.DSDecisionAvailable("Choose character to release")); //test1
        releaseBoth(false); //test2
    }

    @Test
    public void OnLightsTurnTheLightPlayerChoosesTheOrder() {
        //test1: on Light's turn the Light player chooses who is released first
        bobaHoldsTwoCaptivesAndCrossesOver(true);
        assertTrue(scn.LSDecisionAvailable("Choose character to release")); //test1
        releaseBoth(true);
    }
}
