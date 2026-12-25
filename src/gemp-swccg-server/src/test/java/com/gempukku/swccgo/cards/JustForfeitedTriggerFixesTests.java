package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inLostPile;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.table;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cards that respond to a card that was just forfeited, where the card already lies in the Lost Pile. */
public class JustForfeitedTriggerFixesTests {
    /** Steps through the battle, forfeiting the card when Light Side may; true if the response was offered afterwards. */
    private boolean offeredAfterForfeiting(VirtualTableScenario scn, PhysicalCardImpl toForfeit, PhysicalCardImpl responder, String text) {
        for (int i = 0; i < 80 && !inLostPile(toForfeit); i++) {
            if (scn.LSGetDecision() != null && scn.LSGetDecision().getDecisionParameters().containsKey("cardId")
                    && !scn.LSGetDecision().getDecisionParameters().containsKey("actionId")
                    && scn.LSHasCardChoiceAvailable(toForfeit))
                scn.LSChooseCard(toForfeit);
            else
                step(scn);
        }
        assertTrue(inLostPile(toForfeit));
        for (int i = 0; i < 12; i++) {
            if (offered(scn, DS, responder, text))
                return true;
            if (!scn.IsActiveBattle())
                return false;
            step(scn);
        }
        return false;
    }

    private void derdramPlacesForfeitedSmuggler(String id) {
        var scn = start("smuggler=7_38", "derdram=" + id + " vader=1_168 corridor=4_162");
        var corridor = scn.GetDSCard("corridor");
        var smuggler = scn.GetLSCard("smuggler");
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("derdram"), scn.GetDSCard("vader"), smuggler);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(corridor);
        assertTrue(offeredAfterForfeiting(scn, smuggler, scn.GetDSCard("derdram"), "out of play"));
        scn.DSUseCardAction(scn.GetDSCard("derdram"), "out of play");
        scn.PassAllResponses();
        assertEquals(com.gempukku.swccgo.common.Zone.OUT_OF_PLAY, smuggler.getZone());
    }

    @Test
    public void CorporalDerdramPlacesAForfeitedNonUniqueSmugglerOutOfPlay() {
        derdramPlacesForfeitedSmuggler("1105_31");
        derdramPlacesForfeitedSmuggler("1220_8");
    }

    private boolean besiegedOffered(String id, boolean piloted) {
        var scn = table("falcon=1_143 han=1_11 xwing=1_145 luke=1_19", "besieged=" + id + " devastator=1_301 destroyer=1_302 vader=1_168 pilot=1_180",
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem);
        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        var falcon = scn.GetLSCard("falcon");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("besieged"));
        scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"), scn.GetDSCard("destroyer"), falcon, scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("pilot"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        if (piloted)
            scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(system);
        boolean offered = offeredAfterForfeiting(scn, falcon, scn.GetDSCard("besieged"), "Falcon");
        // Light's battle destiny can cost Dark a capital starship; the other one is still at the system
        assertTrue(scn.CardsAtLocation(system, scn.GetDSCard("devastator")) || scn.CardsAtLocation(system, scn.GetDSCard("destroyer")));
        return offered;
    }

    @Test
    public void BesiegedDoesNotCaptureAStarshipThatWasPilotedWhenForfeited() {
        assertFalse(besiegedOffered("1210_32", true));
        assertFalse(besiegedOffered("1103_28", true));
    }

    @Test
    public void BesiegedMayCaptureAnUnpilotedStarship() {
        assertTrue(besiegedOffered("1210_32", false));
        assertTrue(besiegedOffered("1103_28", false));
    }
}
