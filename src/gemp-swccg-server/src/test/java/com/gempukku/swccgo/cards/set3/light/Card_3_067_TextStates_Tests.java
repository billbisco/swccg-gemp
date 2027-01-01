package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Rogue 2 (3_67o; docs/legacy-versions.md "Text states").
 * As printed it adds 2 to any search party destiny of yours while it is piloted (the errata: only if all pilots aboard are
 * part of that search party).
 */
public class Card_3_067_TextStates_Tests extends TextStateTestBase {
    @Test
    public void Rogue2PrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_67o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_67", "Printed",
                "May add 2 pilots or passengers. Immune to attrition < 3 if Zev piloting. If piloted, may add 2 to search party destiny draws.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(5, blueprint.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(4, blueprint.getManeuver(), VirtualTableScenario.epsilon);
    }

    /** A Rebel Trooper searches for a missing one while Rogue 2 is piloted at another site; returns whether 2 may be added. */
    private static boolean mayAddToSearchParty(String id, boolean piloted) {
        var scn = ground(Map.of("rogue2", id, "pilot", "1_27"), Map.of());
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MakeCardGoMissing(scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rogue2"));
        if (piloted) {
            scn.BoardAsPilot(scn.GetLSCard("rogue2"), scn.GetLSCard("pilot"));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(site, "Form search party");
        scn.LSChooseCard(scn.GetLSFiller(2));
        return passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("rogue2"), "Add 2 to search party destiny"));
    }

    @Test
    public void Rogue2PrintedAddsToAnySearchPartyDestinyWhilePiloted() {
        assertTrue(mayAddToSearchParty("3_67o", true));
        assertFalse(mayAddToSearchParty("3_67o", false));
        assertFalse(mayAddToSearchParty("3_67", true));
    }
}
