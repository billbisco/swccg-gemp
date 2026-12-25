package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.forceUsed;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;

/**
 * First Order Stormtrooper (Virtual Set 4): 204_40o (first printing, 29 June 2016) and 204_40o1 (errata of 16 November 2016,
 * to 9 December 2019).
 */
public class Card_204_040_TextStates_Tests {
    @Test
    public void FirstOrderStormtrooperOlderTexts() {
        assertTextState("204_40o", "Deploys free to same site as a First Order leader. Opponent's characters here are defense value -1 for each First Order stormtrooper here (limit -3).",
                "Printed", "2016-06-29", "2016-11-16");
        assertTextState("204_40o1", "Deploys free to same site as a First Order leader. Opponent's characters here are cumulatively defense value -1 (limit -3).",
                "PC-E1", "2016-11-16", "2019-12-09");
    }

    private static VirtualTableScenario table(String id) {
        return start(Map.of("luke", "1_19"), Map.of("fost1", id, "fost2", id, "fost3", id, "fost4", id, "nines", "208_31", "hux", "204_41"));
    }

    @Test
    public void FirstOrderStormtrooperOlderTextsDeployFreeToSameSiteAsAFirstOrderLeader() {
        //test1: with Hux: free, now 1; test2: elsewhere 2
        for (String id : new String[]{"204_40o", "204_40o1", "204_40"}) {
            for (boolean leader : new boolean[]{true, false}) {
                var scn = table(id);
                scn.MoveCardsToLocation(leader ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("hux"));
                scn.MoveCardsToDSHand(scn.GetDSCard("fost1"));
                scn.SkipToPhase(Phase.CONTROL);
                scn.DSActivateForceCheat(4);
                scn.SkipToPhase(Phase.DEPLOY);
                assertEquals(id, leader ? (id.equals("204_40") ? 1 : 0) : 2,
                        forceUsed(scn, scn.DS, () -> scn.DSDeployCardAndPassResponses(scn.GetDSCard("fost1"), scn.GetDSStartingLocation())));
            }
        }
    }

    @Test
    public void FirstOrderStormtrooperFirstTextCountsEveryFirstOrderStormtrooperHere() {
        //test1: one of them and FN-2199 (Nines): -2 in the first text, -1 since; test2: four of them: limit -3
        for (String id : new String[]{"204_40o", "204_40o1", "204_40"}) {
            var scn = table(id);
            var luke = scn.GetLSCard("luke");
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, luke);
            int defense = scn.GetDefense(luke);
            scn.MoveCardsToLocation(site, scn.GetDSCard("fost1"));
            assertEquals(id, defense - 1, scn.GetDefense(luke));
            scn.MoveCardsToLocation(site, scn.GetDSCard("nines"));
            assertEquals(id, defense - (id.equals("204_40o") ? 2 : 1), scn.GetDefense(luke)); //test1
            scn.MoveCardsToLocation(site, scn.GetDSCard("fost2"), scn.GetDSCard("fost3"), scn.GetDSCard("fost4"));
            assertEquals(id, defense - 3, scn.GetDefense(luke)); //test2
        }
    }
}
