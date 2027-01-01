package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.stepTo;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * D'Qar as first printed (211_19o): Light Side drains -1 here without a Resistance leader; Dark Side activates 2
 * Force once per turn, not once per game.
 */
public class Card_211_019_TextStates_Tests {
    private static VirtualTableScenario withDqar(String dqar) {
        var scn = start("corvette=1_140 poe=204_8 finn=204_6 paige=216_41", "dqar=" + dqar + " dantooine=1_282 finalizer=204_54");
        scn.MoveLocationToTable(scn.GetDSCard("dqar"));
        return scn;
    }

    private static int lightSideDrain(String dqar, String aboard) {
        var scn = withDqar(dqar);
        scn.MoveCardsToLocation(scn.GetDSCard("dqar"), scn.GetLSCard("corvette"));
        scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard(aboard));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("dqar"));
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void DQarPrintedTextReducesLightSideDrainWithoutAResistanceLeader() {
        //Poe Dameron is a Resistance leader, Finn is not
        assertEquals(1, lightSideDrain("211_19o", "finn"));
        assertEquals(2, lightSideDrain("211_19o", "poe"));
        assertEquals(2, lightSideDrain("211_19", "finn"));
    }

    private static boolean activatesTwo(VirtualTableScenario scn) {
        var dqar = scn.GetDSCard("dqar");
        var finalizer = scn.GetDSCard("finalizer");
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), finalizer);
        stepTo(scn, DS, Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        stepTo(scn, DS, Phase.MOVE);
        scn.DSUseCardAction(finalizer, "hyperspeed");
        if (scn.DSHasCardChoiceAvailable(dqar))
            scn.DSChooseCard(dqar);
        for (int i = 0; i < 12 && !scn.AwaitingLSMovePhaseActions(); i++) {
            if (offered(scn, DS, dqar, "Activate 2 Force")) {
                int force = scn.GetDSForcePileCount();
                scn.DSUseCardAction(dqar, "Activate 2 Force");
                scn.PassAllResponses();
                assertEquals(force + 2, scn.GetDSForcePileCount());
                assertAtLocation(dqar, finalizer);
                return true;
            }
            step(scn);
        }
        assertAtLocation(dqar, finalizer);
        return false;
    }

    @Test
    public void DQarPrintedTextActivatesTwoForceEachTurn() {
        for (String id : new String[]{"211_19o", "211_19"}) {
            var scn = withDqar(id);
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            assertTrue(activatesTwo(scn));
            stepTo(scn, LS, Phase.CONTROL);
            assertEquals(id, id.equals("211_19o"), activatesTwo(scn));
        }
    }

    @Test
    public void DQarPrintedTextTakesNoCharacterFromReserveDeck() {
        for (String id : new String[]{"211_19o", "211_19"}) {
            var scn = withDqar(id);
            scn.MoveCardsToLocation(scn.GetDSCard("dqar"), scn.GetLSCard("corvette"));
            scn.LSActivateForceCheat(4);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, id.equals("211_19"), scn.LSCardActionAvailable(scn.GetDSCard("dqar"), "Paige"));
        }
    }

    @Test
    public void DQarPrintedTextState() {
        var dqar = withDqar("211_19o").GetDSCard("dqar").getBlueprint();
        assertEquals("211_19", dqar.getTextState().currentId());
        assertEquals("Printed", dqar.getTextState().label());
        assertEquals(LocalDate.of(2019, 8, 2), dqar.getTextState().printedOn());
        assertEquals("Once per turn, if you just moved a [First Order] starship to here, may activate 2 Force.", dqar.getLocationDarkSideGameText());
        assertEquals("Unless your Resistance leader here, Force drain -1 here.", dqar.getLocationLightSideGameText());
    }
}
