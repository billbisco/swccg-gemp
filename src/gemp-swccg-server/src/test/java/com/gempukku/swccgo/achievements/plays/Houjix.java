package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Houjix (Light, Used Interrupt): "During the damage segment of a battle you lost, if you have no cards left that can
 * be forfeited, cancel all remaining battle damage." Dark battles a lone Rebel Trooper (power 1, forfeit 2) with
 * enough power to leave 9 or 11 damage after Light forfeits the trooper; then Light plays Houjix.
 */
final class Houjix {
    private Houjix() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("houjix", "2_050");
                }},
                new HashMap<>() {{
                    put("kitik", "1_183"); // power 8
                    put("ds613", "1_174"); // power 3
                    put("ds612", "1_173"); // power 2
                    put("labria", "1_184"); // power 1
                }});
    }

    /** 8 + 3 + 2 + 1 = 14 against 1: Light owes 13, forfeits the trooper (2) and Houjix cancels the other 11. */
    static void cancelsEleven(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetDSCard("ds612"), scn.GetDSCard("labria"));
        battleAndCancel(scn, 13, 11);
    }

    /** 8 + 3 + 1 = 12 against 1: Light owes 11, forfeits the trooper (2) and Houjix cancels the other 9. */
    static void cancelsNine(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"), scn.GetDSCard("ds613"), scn.GetDSCard("labria"));
        battleAndCancel(scn, 11, 9);
    }

    private static void battleAndCancel(VirtualTableScenario scn, int damage, int canceled) {
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLSHand(scn.GetLSCard("houjix"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());

        scn.LSChooseCard(trooper);
        scn.PassResponses("FORFEITED_TO_LOST_PILE_FROM_TABLE");
        assertEquals(canceled, scn.GetUnpaidLSBattleDamage());
        scn.LSPlayCard(scn.GetLSCard("houjix"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }
}
