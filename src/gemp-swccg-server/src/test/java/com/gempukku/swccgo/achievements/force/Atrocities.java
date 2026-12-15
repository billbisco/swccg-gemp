package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Imperial Atrocity and Imperial Propaganda deploy on the location where you just lost more than 2 Force to a drain,
 * and only while you occupy two battlegrounds. The two starting sites each have both Force icons, so a character
 * there occupies a battleground. The drain itself is at a third site.
 */
final class Atrocities {
    private Atrocities() {
    }

    static VirtualTableScenario open() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamber", "12_076");
                    put("atrocity", "7_065");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("core", "13_077");
                    put("propaganda", "7_230");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Light occupies both starting sites. Dark drains Light for 3 at the Jedi Council Chamber. */
    static void darkDrainsLightForThree(VirtualTableScenario scn) {
        var chamber = scn.GetLSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(2));
        scn.MoveCardsToHand(scn.GetLSCard("atrocity"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(chamber);
        scn.PassForceDrainStartResponses();
        assertEquals(3, scn.GetForceDrainTotal());
    }

    /** Dark occupies both starting sites. Light drains Dark for 3 at the Theed Palace Generator Core. */
    static void lightDrainsDarkForThree(VirtualTableScenario scn) {
        var core = scn.GetDSCard("core");
        scn.MoveLocationToTable(core);
        scn.MoveCardsToLocation(core, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(2));
        scn.MoveCardsToHand(scn.GetDSCard("propaganda"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(core);
        scn.PassForceDrainStartResponses();
        assertEquals(3, scn.GetForceDrainTotal());
    }

    static void payOneLight(VirtualTableScenario scn) {
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassForceDrainPendingResponses();
    }

    static void payOneDark(VirtualTableScenario scn) {
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassForceDrainPendingResponses();
    }

    /** Light deploys Imperial Atrocity on the chamber once the third Force has been lost. */
    static void playAtrocity(VirtualTableScenario scn) {
        payOneLight(scn);
        payOneLight(scn);
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassForceDrainPendingResponses();
        scn.LSDeployCard(scn.GetLSCard("atrocity"));
        scn.LSChooseCard(scn.GetLSCard("chamber"));
    }

    /** Dark deploys Imperial Propaganda on the generator once the third Force has been lost. */
    static void playPropaganda(VirtualTableScenario scn) {
        payOneDark(scn);
        payOneDark(scn);
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassForceDrainPendingResponses();
        scn.DSDeployCard(scn.GetDSCard("propaganda"));
        scn.DSChooseCard(scn.GetDSCard("core"));
    }

    /** The Immediate Effect's Force loss asks before each card. Two Force are lost. */
    static void darkLosesTwo(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.PassResponses("ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE");
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassResponses("ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE");
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();
    }

    /** The Immediate Effect's Force loss asks before each card. Two Force are lost. */
    static void lightLosesTwo(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.PassResponses("ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE");
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassResponses("ABOUT_TO_LOSE_FORCE_NOT_FROM_BATTLE_DAMAGE");
        scn.LSChooseCard(scn.GetTopOfLSForcePile());
        scn.PassAllResponses();
    }
}
