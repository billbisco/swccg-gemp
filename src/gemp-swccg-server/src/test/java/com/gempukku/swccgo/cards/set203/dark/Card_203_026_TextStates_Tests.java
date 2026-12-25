package com.gempukku.swccgo.cards.set203.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Darth Maul, Lone Hunter (Virtual Set 3): 203_26o, the first printing (4 December 2015 to 12 May 2020).
 */
public class Card_203_026_TextStates_Tests {
    @Test
    public void DarthMaulLoneHunterPrintedText() {
        var card = assertTextState("203_26o", "Cancels the game text of Amidala, Obi-Wan, and Qui-Gon at same site. While alone, Blaster Deflection is canceled here and Maul's weapon destiny draws may not be modified or canceled by opponent. Immune to attrition < 5.",
                "Printed", "2015-12-04", "2020-05-12");
        assertEquals(1, card.getDestiny(), 0.001);
        assertEquals(7, card.getDeployCost(), 0.001);
        assertEquals(7, card.getPower(), 0.001);
        assertEquals(6, card.getAbility(), 0.001);
        assertEquals(8, card.getForfeit(), 0.001);
        assertEquals("Trade Federation.", card.getLore());
    }

    private static VirtualTableScenario table(String maulId) {
        return start(Map.of("obiwan", "1_21", "quigon", "11_10", "amidala", "14_25", "luke", "108_3", "leia", "1_17", "handle", "207_13"),
                Map.of("maul", maulId, "vader", "1_168", "saber", "1_314", "st1", "1_194"));
    }

    @Test
    public void DarthMaulLoneHunterPrintedCancelsObiWanAndQuiGonGameText() {
        for (String id : new String[]{"203_26o", "203_26"}) {
            var scn = table(id);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"), scn.GetLSCard("obiwan"), scn.GetLSCard("quigon"), scn.GetLSCard("amidala"));
            scn.SkipToPhase(Phase.CONTROL);
            assertTrue(scn.GetLSCard("amidala").isGameTextCanceled());
            assertEquals(id, id.equals("203_26o"), scn.GetLSCard("obiwan").isGameTextCanceled());
            assertEquals(id, id.equals("203_26o"), scn.GetLSCard("quigon").isGameTextCanceled());
        }
    }

    @Test
    public void DarthMaulLoneHunterPrintedDeploysForSeven() {
        for (String id : new String[]{"203_26o", "203_26"}) {
            var scn = table(id);
            scn.MoveCardsToDSHand(scn.GetDSCard("maul"));
            scn.DSActivateForceCheat(8);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id.equals("203_26o") ? 7 : 6, forceUsed(scn, scn.DS, () -> scn.DSDeployCardAndPassResponses(scn.GetDSCard("maul"), scn.GetDSStartingLocation())));
        }
    }

    @Test
    public void DarthMaulLoneHunterPrintedProtectsWeaponDestinyOnlyWhileAlone() {
        for (String id : new String[]{"203_26o", "203_26"}) {
            for (boolean alone : new boolean[]{true, false}) {
                var scn = table(id);
                var site = scn.GetDSStartingLocation();
                scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("leia"));
                scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard("saber"));
                if (!alone)
                    scn.MoveCardsToLocation(site, scn.GetDSCard("st1"));
                scn.MoveCardsToLSHand(scn.GetLSCard("handle"));
                scn.SkipToPhase(Phase.CONTROL);
                scn.DSActivateForceCheat(3);
                scn.SkipToPhase(Phase.BATTLE);
                scn.DSStartBattleAndSkipToWeaponsSegment(site);
                scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
                scn.DSChooseCard(scn.GetLSCard("leia"));
                assertEquals(id + " " + alone, !alone && id.equals("203_26o"),
                        offeredBefore(scn, scn.LS, scn.GetLSCard("handle"), "Cancel weapon destiny", scn::AwaitingLSWeaponsSegmentActions));
            }
        }
    }

    @Test
    public void DarthMaulLoneHunterPrintedIsNotTakenIntoHandWhenDrawnForDestiny() {
        for (String id : new String[]{"203_26o", "203_26"}) {
            var scn = table(id);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("maul"));
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            assertEquals(id, id.equals("203_26"), offeredBefore(scn, scn.DS, scn.GetDSCard("maul"), "Take into hand", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle()));
        }
    }
}
