package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Encampment (V), printed text of the slip: deploys on a site you do not occupy. */
public class Card_1105_005_TextStates_Tests {
    @Test
    public void EncampmentPrintedTextDeploysOnAnExteriorPlanetSiteYouDoNotOccupy() {
        for (String id : new String[]{"1105_5o", "1105_5"}) {
            var scn = scenario("L:encampment=" + id, "L:luke=1_19", "L:dune=1_130", "L:bay=3_59", "L:other=1_132", "D:x=1_194");
            var encampment = scn.GetLSCard("encampment");
            var dune = scn.GetLSCard("dune");
            scn.StartGame();
            for (String site : new String[]{"dune", "bay", "other"})
                scn.MoveLocationToTable(scn.GetLSCard(site));
            scn.MoveCardsToLSHand(encampment);
            scn.MoveCardsToLocation(scn.GetLSCard("other"), scn.GetLSCard("luke"));
            toPhase(scn, scn.LS, Phase.DEPLOY, 4);
            scn.LSPlayCard(encampment);
            boolean original = id.endsWith("o");
            stepUntil(scn, () -> selectable(scn, scn.LS, scn.GetLSCard("other")) || encampment.getAttachedTo() != null);
            if (!original) {
                assertFalse(selectable(scn, scn.LS, dune));
                continue;
            }
            assertTrue(selectable(scn, scn.LS, dune));
            assertFalse(selectable(scn, scn.LS, scn.GetLSCard("bay")));
            scn.LSChooseCard(dune);
            again(scn, scn.LS);
            assertTrue(scn.IsAttachedTo(dune, encampment));
        }
    }
}
