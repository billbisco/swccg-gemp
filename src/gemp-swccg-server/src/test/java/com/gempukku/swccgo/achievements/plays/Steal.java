package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Dark's Weapon Levitation (LOST: if a battle was just initiated, one of your characters of ability > 3 present may
 * 'steal' one character weapon present) lets Darth Vader steal the Blaster Han Solo carries.
 */
final class Steal {
    private Steal() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("han", "1_011");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("levitation", "5_160");
                }});
    }

    /** Vader and Han (with his Blaster) at Dark's site; Dark initiates a battle there. */
    private static void battle(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToHand(scn.GetDSCard("levitation"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
    }

    /** Vader steals the Blaster. */
    static void vaderStealsTheBlaster(VirtualTableScenario scn) {
        battle(scn);
        scn.DSPlayCard(scn.GetDSCard("levitation"), "Steal");
        scn.DSChooseCard(scn.GetLSCard("blaster"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("vader"), scn.GetLSCard("blaster").getAttachedTo());
    }

    /** Dark lets the battle go on without playing Weapon Levitation: the Blaster stays with Han. */
    static void noSteal(VirtualTableScenario scn) {
        battle(scn);
        scn.PassAllResponses();
        scn.DSExpectDecision("weapons segment");
        assertEquals(scn.GetLSCard("han"), scn.GetLSCard("blaster").getAttachedTo());
    }
}
