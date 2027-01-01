package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.offeredBefore;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Force Is Strong With This One (V) (Virtual Set 3): 203_18o, the first printing (4 December 2015 to 12 May 2020).
 */
public class Card_203_018_TextStates_Tests {
    @Test
    public void TheForceIsStrongWithThisOnePrintedText() {
        assertTextState("203_18o", "If your padawan or Skywalker of ability < 6 is in battle with a Dark Jedi, either add one battle destiny or cancel I Have You Now.",
                "Printed", "2015-12-04", "2020-05-12");
    }

    private static boolean playable(String id, String light, String dark) {
        var scn = start(Map.of("strong", id, "luke", "1_19", "jedi", "9_24"), Map.of("vader", "1_168", "thrawn", "207_21"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("strong"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(light), scn.GetDSCard(dark));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return offeredBefore(scn, scn.LS, scn.GetLSCard("strong"), "Add one battle destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle());
    }

    @Test
    public void TheForceIsStrongWithThisOnePrintedNeedsASkywalkerOfAbilityLessThanSixAndADarkJedi() {
        //test1: Luke (ability 4) against Vader; test2: Luke, Jedi Knight (ability 6) only since 2020; test3: Thrawn (ability 4) only since 2020
        assertTrue(playable("203_18o", "luke", "vader")); //test1
        assertFalse(playable("203_18o", "jedi", "vader")); //test2
        assertTrue(playable("203_18", "jedi", "vader"));
        assertFalse(playable("203_18o", "luke", "thrawn")); //test3
        assertTrue(playable("203_18", "luke", "thrawn"));
    }
}
