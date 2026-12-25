package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hydroponics Station: "The first Force you activate during your activate phase may be drawn into hand instead." */
public class Card_1_037_FirstForce_Tests {
    private static final String DRAW = "Draw activated Force";

    private VirtualTableScenario atActivatePhase() {
        var scn = start("station=1_37 farm=1_132", "");
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.AttachCardsTo(scn.GetLSCard("farm"), scn.GetLSCard("station"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        return scn;
    }

    private boolean offeredAfterActivatingOne(VirtualTableScenario scn) {
        scn.LSChooseAction("Activate Force");
        scn.LSDecided(1);
        for (int i = 0; i < 6 && !offered(scn, LS, scn.GetLSCard("station"), DRAW); i++) {
            if (scn.AwaitingLSActivatePhaseActions())
                return false;
            if (scn.DSDecisionAvailable("Choose amount of Force to allow")) scn.DSDecided(1);
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered(scn, LS, scn.GetLSCard("station"), DRAW);
    }

    @Test
    public void HydroponicsStationDrawsFirstForceOfActivatePhaseIntoHand() {
        var scn = atActivatePhase();
        assertTrue(offeredAfterActivatingOne(scn));
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(scn.GetLSCard("station"), DRAW);
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
    }

    @Test
    public void HydroponicsStationDoesNotDrawSecondForceWithoutVaporator() {
        var scn = atActivatePhase();
        assertTrue(offeredAfterActivatingOne(scn));
        scn.LSPass();
        for (int i = 0; i < 6 && !(scn.AwaitingLSActivatePhaseActions() && scn.LSActionAvailable("Activate Force")); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(Phase.ACTIVATE, scn.GetCurrentPhase());
        assertFalse(offeredAfterActivatingOne(scn));
    }

    @Test
    public void HydroponicsStationIgnoresForceActivatedEarlierInTheTurnOutsideTheActivatePhase() {
        var scn = atActivatePhase();
        scn.gameState().setCurrentPhase(Phase.BETWEEN_TURNS);
        scn.game().getModifiersQuerying().forceActivated(LS, false);
        scn.gameState().setCurrentPhase(Phase.ACTIVATE);
        assertTrue(offeredAfterActivatingOne(scn));
    }
}
