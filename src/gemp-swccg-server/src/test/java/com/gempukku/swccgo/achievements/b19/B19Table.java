package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The table most batch b19 tests start from: default sites (Light's Cloud City: Chasm Walkway, Dark's Tatooine:
 * Marketplace), 30 filler cards a side, Open format. Plus the steps the tests share.
 */
final class B19Table {
    private B19Table() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(light, dark, 30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Light's hand is {@code count} filler cards (from filler {@code first} on). */
    static void lightHandOf(VirtualTableScenario scn, int first, int count) {
        for (int i = first; i < first + count; i++)
            scn.MoveCardsToLSHand(scn.GetLSFiller(i));
        assertEquals(count, scn.GetLSHandCount());
    }

    /** Dark's hand is {@code count} filler cards (from filler {@code first} on). */
    static void darkHandOf(VirtualTableScenario scn, int first, int count) {
        for (int i = first; i < first + count; i++)
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        assertEquals(count, scn.GetDSHandCount());
    }

    /** Light, in its draw phase, draws the top card of its Force Pile with the normal draw action. */
    static void lightDraws(VirtualTableScenario scn) {
        var top = scn.GetTopOfLSForcePile();
        scn.LSUseCardAction(top, "Draw card into hand");
        scn.PassAllResponses();
        assertEquals(Zone.HAND, top.getZone());
    }

    /** Dark, in its draw phase, draws the top card of its Force Pile with the normal draw action. */
    static void darkDraws(VirtualTableScenario scn) {
        var top = scn.GetTopOfDSForcePile();
        scn.DSUseCardAction(top, "Draw card into hand");
        scn.PassAllResponses();
        assertEquals(Zone.HAND, top.getZone());
    }

    /** Light's next draw phase with {@code force} cards in its Force Pile. */
    static void lightDrawPhase(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DRAW);
    }

    /** Dark's first draw phase with {@code force} cards in its Force Pile. */
    static void darkDrawPhase(VirtualTableScenario scn, int force) {
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DRAW);
    }

    static PhysicalCardImpl ls(VirtualTableScenario scn, String name) {
        return scn.GetLSCard(name);
    }

    static PhysicalCardImpl ds(VirtualTableScenario scn, String name) {
        return scn.GetDSCard(name);
    }
}
