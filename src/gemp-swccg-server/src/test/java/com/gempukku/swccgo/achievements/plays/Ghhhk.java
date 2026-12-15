package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Ghhhk (Dark, Lost Interrupt, A New Hope 2_132): "During the damage segment of a battle you lost, if you have no
 * cards left that can be forfeited, cancel all remaining battle damage." The Reflections II combo card
 * Ghhhk &amp; Those Rebels Won't Escape Us (10_039) has the same LOST text.
 * <p>
 * Dark battles with a lone Stormtrooper (power 1, forfeit 2) against Chewbacca (6), Luke (3) and Leia (3) at the
 * Marketplace, plus a Rebel Trooper (1) for the 10 case. Dark loses, forfeits the Stormtrooper and plays Ghhhk on the
 * rest. Nobody draws battle destiny.
 */
final class Ghhhk {
    private Ghhhk() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("chewie", "2_003"); // power 6
                    put("luke", "1_019"); // power 3
                    put("leia", "1_017"); // power 3
                }},
                new HashMap<>() {{
                    put("ghhhk", "2_132");
                    put("combo", "10_039"); // Ghhhk & Those Rebels Won't Escape Us
                }});
    }

    /** 6 + 3 + 3 + 1 = 13 against 1: Dark owes 12, forfeits the Stormtrooper (2) and Ghhhk cancels the other 10. */
    static void cancelsTen(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
        battleAndCancel(scn, scn.GetDSCard("ghhhk"), 12, 10);
    }

    /** As {@link #cancelsTen}, played with the Reflections II combo card. */
    static void comboCancelsTen(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
        battleAndCancel(scn, scn.GetDSCard("combo"), 12, 10);
    }

    /** 6 + 3 + 3 = 12 against 1: Dark owes 11, forfeits the Stormtrooper (2) and Ghhhk cancels the other 9. */
    static void cancelsNine(VirtualTableScenario scn) {
        battleAndCancel(scn, scn.GetDSCard("ghhhk"), 11, 9);
    }

    private static void battleAndCancel(VirtualTableScenario scn, PhysicalCardImpl ghhhk, int damage, int canceled) {
        var site = scn.GetDSStartingLocation();
        var stormtrooper = scn.GetDSFiller(1);
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(site, stormtrooper);
        scn.MoveCardsToDSHand(ghhhk);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());

        scn.DSChooseCard(stormtrooper);
        scn.PassResponses("FORFEITED_TO_LOST_PILE_FROM_TABLE");
        assertEquals(canceled, scn.GetUnpaidDSBattleDamage());
        scn.DSPlayCard(ghhhk, "Cancel all remaining battle damage");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
