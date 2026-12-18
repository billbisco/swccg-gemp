package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Elis Helrot (1_243, Dark) and Nabrun Leids (1_97, Light), Used Interrupts: "At any time (except during battle),
 * target any or all of your characters at one site to 'transport' (relocate) to any one other site. Draw destiny. Use
 * that much Force to 'transport,' or place Interrupt in Lost Pile." Three filler troopers stand at the player's
 * starting site; the destiny is prepared as 2. Dark transports to Mos Eisley (1_295), Light to Obi-Wan's Hut (1_134).
 */
final class TransportTable {
    private TransportTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nabrun", "1_97");
                    put("hut", "1_134");
                }},
                new HashMap<>() {{
                    put("elis", "1_243");
                    put("mosEisley", "1_295");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** In Dark's first deploy phase, Elis Helrot transports Stormtroopers 1 to {@code count} (of 3) to Mos Eisley. */
    static void darkTransports(VirtualTableScenario scn, int count) {
        var from = scn.GetDSStartingLocation();
        var to = scn.GetDSCard("mosEisley");
        scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.MoveCardsToDSHand(scn.GetDSCard("elis"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);
        scn.PrepareDSDestiny(2);
        PhysicalCardImpl[] moving = new PhysicalCardImpl[count];
        for (int i = 0; i < count; i++)
            moving[i] = scn.GetDSFiller(i + 1);

        scn.DSPlayCard(scn.GetDSCard("elis"));
        scn.DSExpectDecision("Choose site to 'transport' from");
        scn.DSChooseCard(from);
        scn.DSExpectDecision("Choose site to 'transport' to");
        scn.DSChooseCard(to);
        scn.DSExpectDecision("Choose characters to 'transport'");
        scn.DSChooseCards(moving);
        scn.PassAllResponsesUntil("Do you want to use 2 Force to 'transport'?");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Choose Deploy action");
        assertEquals(count, scn.GetCardsAtLocation(to).size());
    }

    /** In Light's first deploy phase, Nabrun Leids transports Rebel Troopers 1 to {@code count} (of 3) to Obi-Wan's Hut. */
    static void lightTransports(VirtualTableScenario scn, int count) {
        var from = scn.GetLSStartingLocation();
        var to = scn.GetLSCard("hut");
        scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.PrepareLSDestiny(2);
        PhysicalCardImpl[] moving = new PhysicalCardImpl[count];
        for (int i = 0; i < count; i++)
            moving[i] = scn.GetLSFiller(i + 1);

        scn.LSPlayCard(scn.GetLSCard("nabrun"));
        scn.LSExpectDecision("Choose site to 'transport' from");
        scn.LSChooseCard(from);
        scn.LSExpectDecision("Choose site to 'transport' to");
        scn.LSChooseCard(to);
        scn.LSExpectDecision("Choose characters to 'transport'");
        scn.LSChooseCards(moving);
        scn.PassAllResponsesUntil("Do you want to use 2 Force to 'transport'?");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose Deploy action");
        assertEquals(count, scn.GetCardsAtLocation(to).size());
    }
}
