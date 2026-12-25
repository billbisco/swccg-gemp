package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertLocationTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Jakku: Rey's Encampment (Virtual Set 4): 204_29o, the first printing (29 June 2016 to 26 August 2022).
 */
public class Card_204_029_TextStates_Tests {
    @Test
    public void JakkuReysEncampmentPrintedText() {
        assertLocationTextState("204_29o", "If Rey present, she may not be targeted by weapons.", "Once per game, may deploy Rey here from Reserve Deck; reshuffle. Rey deploys -2 here.",
                "Printed", "2016-06-29", "2022-08-26");
    }

    /** May Dark Side fire at Rey here, with the game text of one side of the site canceled? */
    private static boolean mayBeTargeted(String id, String canceledSideOf) {
        var scn = start(Map.of("encampment", id, "rey", "204_9"), Map.of("st1", "1_194", "blaster", "1_317"));
        var site = scn.GetLSCard("encampment");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rey"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("blaster"));
        if (canceledSideOf != null)
            scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier(scn.GetDSCard("st1"), Filters.sameCardId(site), canceledSideOf));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.DSCardActionAvailable(scn.GetDSCard("blaster"), "Fire");
    }

    @Test
    public void JakkuReysEncampmentPrintedProtectsReyWithDarkSideGameText() {
        //test1: protected; test2: only the Dark Side game text of the printed site protects her
        assertFalse(mayBeTargeted("204_29o", null)); //test1
        assertTrue(mayBeTargeted("204_29o", VirtualTableScenario.DS)); //test2
        assertFalse(mayBeTargeted("204_29o", VirtualTableScenario.LS));
        assertTrue(mayBeTargeted("204_29", VirtualTableScenario.LS));
        assertFalse(mayBeTargeted("204_29", VirtualTableScenario.DS));
    }
}
