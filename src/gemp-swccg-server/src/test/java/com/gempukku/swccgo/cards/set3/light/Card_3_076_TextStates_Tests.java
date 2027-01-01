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
 * Text states of Infantry Mine (3_76o; docs/legacy-versions.md "Text states").
 * As printed the character is lost if destiny +2 > ability, not defense value (which may be armor).
 */
public class Card_3_076_TextStates_Tests extends TextStateTestBase {
    @Test
    public void InfantryMinePrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_76o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_76", "Printed",
                "Deploy at same exterior site as one of your mining droids. 'Explodes' if a character deploys or moves (without using a vehicle or starfighter) to same site. Draw destiny. Character lost if destiny +2 > ability. Infantry Mine is also lost.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** Boba Fett (ability 2, armor 5) deploys to the site with the mine: destiny 1 + 2. */
    private static VirtualTableScenario explode(String id) {
        var scn = ground(Map.of("mine", id), Map.of("boba", "105_4"));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(site, scn.GetLSCard("mine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("boba"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareLSDestiny(1);
        scn.DSDeployCard(scn.GetDSCard("boba"));
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(lost(scn.GetLSCard("mine")));
        return scn;
    }

    @Test
    public void InfantryMinePrintedComparesDestinyWithAbility() {
        assertTrue(lost(explode("3_76o").GetDSCard("boba")));
        assertFalse(lost(explode("3_76").GetDSCard("boba")));
    }
}
