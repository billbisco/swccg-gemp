package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Establish Secret Base (V) (Virtual Set 7): 207_25o, the first printing (13 July 2017 to 11 September 2018).
 */
public class Card_207_025_TextStates_Tests {
    @Test
    public void EstablishSecretBasePrintedText() {
        assertTextState("207_25o", "Deploy on Bunker if you control that site. Once per turn, may [download] an Endor site. Place Effect in Used Pile if opponent controls this site. [Immune to Alter.]",
                "Printed", "2017-07-13", "2018-09-11");
    }

    @Test
    public void EstablishSecretBasePrintedDoesNotProtectForceGenerationAtEndor() {
        //Strike Planning cancels opponent's Force generation at Endor system
        for (String id : new String[]{"207_25o", "207_25"}) {
            var scn = start(Map.of("strike", "9_41"), Map.of("base", id, "endor", "8_157", "bunker", "8_160", "st1", "1_194"));
            var endor = scn.GetDSCard("endor");
            assertTrue(Filters.Endor_system.accepts(scn.game(), endor));
            scn.MoveLocationToTable(endor);
            scn.MoveLocationToTable(scn.GetDSCard("bunker"));
            scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("st1"));
            float before = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.DS);
            assertTrue(before > 0);
            scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("base"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("strike"));
            assertEquals(id, id.equals("207_25") ? before : 0,
                    scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.DS), 0.001);
        }
    }
}
