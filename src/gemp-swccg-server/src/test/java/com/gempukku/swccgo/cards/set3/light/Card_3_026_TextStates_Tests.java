package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Wyron Serper (3_26o; docs/legacy-versions.md "Text states").
 * As printed there is no "once during each of your control phases" limit (as 2_126o).
 */
public class Card_3_026_TextStates_Tests extends TextStateTestBase {
    @Test
    public void WyronSerperPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_26o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_26", "Printed",
                "During your control phase, may glance at X cards randomly selected from opponent's hand, where X = number of [Dark Side Force] icons at same site. Also, when you are drawing destiny, any card with 'scan' in the title is destiny +2.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    @Test
    public void WyronSerperPrintedMayGlanceMoreThanOnceInAControlPhase() {
        for (String id : List.of("3_26o", "3_26")) {
            var scn = ground(Map.of("wyron", id), Map.of());
            var wyron = scn.GetLSCard("wyron");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, wyron);
            scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
            scn.SkipToLSTurn(Phase.CONTROL);
            int icons = scn.GetDSIconsOnLocation(site);
            assertTrue(icons > 0);
            scn.LSUseCardAction(wyron, "Peek at " + icons);
            scn.PassAllResponses();
            assertEquals(icons, scn.LSGetBPChoices().size());
            scn.LSDismissRevealedCards();
            scn.PassAllResponses();
            scn.DSPass();
            assertTrue(scn.AwaitingLSControlPhaseActions());
            assertEquals(id.equals("3_26o"), lightMay(scn, wyron, "Peek at " + icons));
        }
    }
}
