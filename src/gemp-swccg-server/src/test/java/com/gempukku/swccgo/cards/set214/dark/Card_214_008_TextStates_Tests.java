package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Palpatine, Emperor Returned: original text (2021). */
public class Card_214_008_TextStates_Tests {
    @Test
    public void PalpatineEmperorReturnedOriginalText() {
        info("214_8o", "Printed", LocalDate.of(2021, 3, 18),
                "Never deploys or moves (even if carried) to a location with a [Light Side] icon. Once per turn, may draw bottom card of your Force Pile. Once per game, if about to be lost, may take him into hand. Immune to attrition.");
    }

    @Test
    public void PalpatineEmperorReturnedDeploysAndMovesToAnyLocationWithoutALightSideIcon() {
        for (String id : new String[]{"214_8o", "214_8"}) {
            // Cloud City: Security Tower has no Light Side icon and is no [Episode VII] location
            var scn = scenario("D:palpatine=" + id, "D:tower=5_172", "D:control=7_280", "L:x=1_28");
            var palpatine = scn.GetDSCard("palpatine");
            var site = scn.GetDSCard("tower");
            scn.StartGame();
            scn.MoveLocationToTable(site);
            boolean noLightSideIcon = scn.GetIconCount(site, Icon.LIGHT_FORCE) == 0;
            assertTrue(noLightSideIcon);
            scn.MoveCardsToDSHand(palpatine);
            toPhase(scn, scn.DS, Phase.DEPLOY, 10);
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.DSDeployAvailable(palpatine));
            if (original) {
                scn.DSDeployCard(palpatine);
                assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
                assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
                scn.DSChooseCard(site);
                settle(scn);
                assertEquals(site, palpatine.getAtLocation());
            }
        }
    }
}
