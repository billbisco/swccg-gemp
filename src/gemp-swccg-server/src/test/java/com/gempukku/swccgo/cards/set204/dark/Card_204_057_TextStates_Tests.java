package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * F-11D Blaster Rifle (Virtual Set 4): 204_57o (first printing, 29 June 2016) and 204_57o1 (errata of 16 November 2016, to 9
 * December 2019).
 */
public class Card_204_057_TextStates_Tests {
    @Test
    public void F11DBlasterRifleOlderTexts() {
        assertTextState("204_57o", "Deploy on your First Order warrior. May target a character or vehicle at same or adjacent site for free. Draw destiny. Target hit, and may not be used to satisfy attrition, if destiny +1 (+2 if fired by a stormtrooper) > defense value.",
                "Printed", "2016-06-29", "2016-11-16");
        assertTextState("204_57o1", "Deploy on your First Order warrior. May target a character or vehicle for free. Draw destiny. Target hit, and may not be used to satisfy attrition, if destiny +1 (+2 if fired by a stormtrooper) > defense value.",
                "PC-E1", "2016-11-16", "2019-12-09");
    }

    /** Is Luke (defense value 4) hit by a destiny of this value? */
    private static boolean hit(String id, String shooter, int destiny) {
        var scn = start(Map.of("luke", "1_19"), Map.of("rifle", id, "hux", "204_41", "fost", "204_39"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(shooter), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void F11DBlasterRifleOlderTextsAddOneWhoeverFires() {
        //test1: Hux (no stormtrooper) with destiny 4: hit only with +1; test2: destiny 3 is not enough; test3: a stormtrooper adds 2
        for (String id : new String[]{"204_57o", "204_57o1", "204_57"}) {
            boolean older = !id.equals("204_57");
            assertEquals(id, older, hit(id, "hux", 4)); //test1
            assertFalse(id, hit(id, "hux", 3)); //test2
            assertEquals(id, older, hit(id, "fost", 3)); //test3
            assertTrue(id, hit(id, "fost", 4));
            assertFalse(id, hit(id, "fost", 2));
        }
    }

    @Test
    public void F11DBlasterRifleFirstTextMayFireAtAnAdjacentSite() {
        for (String id : new String[]{"204_57o", "204_57o1", "204_57"}) {
            var scn = start(Map.of("luke", "1_19", "dune", "1_130", "rebel", "1_28"), Map.of("rifle", id, "fost", "204_39", "st1", "1_194"));
            var site = scn.GetDSStartingLocation();
            scn.MoveLocationToTable(scn.GetLSCard("dune"));
            assertTrue(scn.IsAdjacentTo(site, scn.GetLSCard("dune")));
            scn.MoveCardsToLocation(site, scn.GetDSCard("fost"));
            scn.AttachCardsTo(scn.GetDSCard("fost"), scn.GetDSCard("rifle"));
            scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetDSCard("st1"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("dune"));
            assertEquals(id, id.equals("204_57o"), scn.DSCardActionAvailable(scn.GetDSCard("rifle"), "Fire"));
        }
    }
}
