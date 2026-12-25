package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Jabba's Haven (Virtual Set 1): 201_31o, the first printing (27 March 2015 to 30 December 2024).
 */
public class Card_201_031_TextStates_Tests {
    private static VirtualTableScenario table(String havenId) {
        return start(Map.of("lsPalace", "6_81"), // Jabba's Palace: Audience Chamber (Light Side)
                Map.of("haven", havenId, "kessel", "1_288"));
    }

    @Test
    public void JabbasHavenPrintedText() {
        assertTextState("201_31o", "If a Jabba's Palace site on table, deploy on table. The Camp is canceled. May [download] Nal Hutta. Once per battle, may lose 1 Force; your battle destiny modifiers affect your total battle destiny instead. Once per game, may retrieve a non-[Maintenance] alien or [Independent] starship into hand. [Immune to Alter.]",
                "Printed", "2015-03-27", "2024-12-30");
    }

    @Test
    public void JabbasHavenPrintedDeploysWithOpponentsJabbasPalaceSite() {
        //test1: no Jabba's Palace site; test2: opponent's; test3: the current card needs one you deployed
        for (String id : new String[]{"201_31o", "201_31"}) {
            var scn = table(id);
            scn.MoveCardsToDSHand(scn.GetDSCard("haven"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("haven"))); //test1
            scn.MoveLocationToTable(scn.GetLSCard("lsPalace"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(id.equals("201_31o"), scn.DSDeployAvailable(scn.GetDSCard("haven"))); //test2, test3
        }
    }

    @Test
    public void JabbasHavenPrintedLetsYouDeployOtherSystems() {
        for (String id : new String[]{"201_31o", "201_31"}) {
            var scn = table(id);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("haven"));
            scn.MoveCardsToDSHand(scn.GetDSCard("kessel"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id.equals("201_31o"), scn.DSDeployAvailable(scn.GetDSCard("kessel")));
        }
    }
}
