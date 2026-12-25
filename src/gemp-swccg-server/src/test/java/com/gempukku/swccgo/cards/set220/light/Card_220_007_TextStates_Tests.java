package com.gempukku.swccgo.cards.set220.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Millennium Falcon (V): the first published text (220_7o) against today's card (220_7). */
public class Card_220_007_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("falcon=" + id, "han=1_11", "chewie=1_3", "kessel=1_126", "hut=211_44", "pyre=217_34", "quarters=217_48"), cards("storm=1_194"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"));
        return scn;
    }

    @Test
    public void MillenniumFalconOriginalTextAndStats() {
        var card = identity("220_7o", "Printed", "May add 2 pilots and 2 passengers. Once per game, if your [Reflections II] or [Skywalker] site on table, may [download] Han or Chewie aboard. While Han or Chewie piloting, immune to attrition < 5 (< 7 if both).",
                Icon.STARSHIP, Icon.NAV_COMPUTER, Icon.SCOMP_LINK, Icon.VIRTUAL_SET_20);
        assertEquals(3, card.getDeployCost(), E);
        assertEquals(3, card.getPower(), E);
        assertEquals(4, card.getManeuver(), E);
        assertEquals(6, card.getHyperspeed(), E);
        assertEquals(7, card.getForfeit(), E);
    }

    @Test
    public void MillenniumFalconOriginalDownloadsHanOrChewieOnlyWithYourSkywalkerSiteOnTable() {
        for (String site : new String[]{null, "hut", "pyre"}) {
            for (String id : new String[]{"220_7o", "220_7"}) {
                var scn = start(id);
                if (site != null) scn.MoveLocationToTable(scn.GetLSCard(site));
                scn.SkipToLSTurn(Phase.CONTROL);
                scn.EnsureLSForcePile(6);
                scn.SkipToPhase(Phase.DEPLOY);
                boolean may = !id.endsWith("o") || "pyre".equals(site);
                assertEquals(may, scn.LSCardActionAvailable(scn.GetLSCard("falcon"), "Deploy Han or Chewie aboard"));
                if (!may) continue;
                scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("han"), scn.GetLSCard("chewie"));
                scn.LSUseCardAction(scn.GetLSCard("falcon"), "Deploy Han or Chewie aboard");
                pick(scn, LS, scn.GetLSCard("han"));
                settle(scn);
                assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han")));
            }
        }
    }

    @Test
    public void MillenniumFalconOriginalAddsNothingToForceDrainWithHanPiloting() {
        float[] amount = new float[2];
        for (int i = 0; i < 2; i++) {
            var scn = table(cards("falcon=" + (i == 0 ? "220_7o" : "220_7"), "han=224_16", "kessel=1_126"), cards("storm=1_194"));
            scn.MoveLocationToTable(scn.GetLSCard("kessel"));
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
            assertTrue(scn.GetLSCard("han").getBlueprint().hasIcon(Icon.A_NEW_HOPE));
            assertEquals(5, immunity(scn, scn.GetLSCard("falcon")), E);
            amount[i] = drain(scn, scn.GetLSCard("kessel"), LS);
        }
        assertEquals(amount[0] + 1, amount[1], E);
    }
}
