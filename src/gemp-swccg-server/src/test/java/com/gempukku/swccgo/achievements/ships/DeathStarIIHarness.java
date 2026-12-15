package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * The near miss for That Thing's Operational, on {@link AttackRunHarness#deathStarIIReady()}'s table.
 * Destiny 3, plus Luke's ability 4, plus 1 from the Reactor Core for the piloted X-wing there, is 8:
 * not more than 8, so the Death Star II stays and the X-wing is not asked to escape.
 */
final class DeathStarIIHarness {
    private DeathStarIIHarness() {
    }

    static void fireAndMiss(VirtualTableScenario scn) {
        var xwing = scn.GetLSCard("xwing");
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetDSCard("operational"), "Attempt to 'blow away' Death Star II");
        scn.LSExpectDecision("Choose starfighter");
        scn.LSChooseCard(xwing);
        scn.LSExpectDecision("Choose starfighter pilot");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        // The attempt is over: the control phase goes on with Dark's turn to act.
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.GetDSCard("deathStarII").isBlownAway());
        assertEquals(Zone.AT_LOCATION, xwing.getZone());
    }
}
