package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Bespin (V): the first published text (223_8o) against today's card (223_8). */
public class Card_223_008_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("support=9_1", "luke=1_19", "revolution=1_62"), cards("bespin=" + id, "deal=5_115", "destroyer=1_302", "vader=1_168"),
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSShields, outside("objective=109_12"));
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.GetDSCard("objective").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("objective"));
        return scn;
    }

    @Test
    public void BespinOriginalText() {
        var card = identity("223_8o", "Printed", null, Icon.DARK_FORCE, Icon.LIGHT_FORCE, Icon.SPECIAL_EDITION, Icon.PLANET, Icon.VIRTUAL_SET_23);
        assertEquals("If you occupy and Dark Deal on table, flip This Deal Is Getting Worse All The Time. Immune to Revolution.", card.getLocationDarkSideGameText());
        assertEquals("You lose no more than 2 Force to Cloud City Occupation. Game text of opponent's Admiral's Orders is canceled.", card.getLocationLightSideGameText());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void BespinOriginalFlipsThisDealIsGettingWorseAllTheTimeIfYouOccupyWithDarkDealOnTable() {
        //test1: occupied with Dark Deal; test2: not occupied, or no Dark Deal; test3: today's card does not
        for (int test = 1; test <= 4; test++) {
            var scn = start(test == 4 ? "223_8" : "223_8o");
            if (test != 2) scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetDSCard("destroyer"));
            if (test != 2) scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
            if (test != 3) scn.AttachCardsTo(scn.GetDSCard("bespin"), scn.GetDSCard("deal"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(test == 1, scn.GetDSCard("objective").getBlueprint().getTitle().equals(Title.Pray_I_Dont_Alter_It_Any_Further));
        }
    }

    @Test
    public void BespinOriginalCancelsOpponentsAdmiralsOrderAndIsImmuneToRevolution() {
        for (String id : new String[]{"223_8o", "223_8"}) {
            boolean old = id.endsWith("o");
            var scn = start(id);
            var bespin = scn.GetDSCard("bespin");
            assertEquals(old, querying(scn).isImmuneToCardTitle(scn.gameState(), bespin, "Revolution"));
            // the Light Side text looks at the Dark Side player's Admiral's Order
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("support"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertFalse(scn.GetLSCard("support").isGameTextCanceled());
        }
        for (String id : new String[]{"223_8o", "223_8"}) {
            var scn = table(cards("luke=1_19"), cards("bespin=" + id, "order=9_94"));
            scn.MoveLocationToTable(scn.GetDSCard("bespin"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(id.endsWith("o"), scn.GetDSCard("order").isGameTextCanceled());
        }
    }
}
