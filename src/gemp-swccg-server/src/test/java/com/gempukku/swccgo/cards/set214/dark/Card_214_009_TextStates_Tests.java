package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.Icon;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Steadfast: original text (2021). */
public class Card_214_009_TextStates_Tests {
    @Test
    public void SteadfastOriginalText() {
        info("214_9o", "Printed", LocalDate.of(2021, 3, 18),
                "May add 6 pilots, 8 passengers, and 2 starfighters. Permanent pilot provides ability of 2. While alone at a battleground, adds Force icons to equalize them for both sides here. Immune to attrition < 4.");
    }

    @Test
    public void SteadfastAloneEqualizesForceIconsAtAnyBattlegroundSystem() {
        for (String id : new String[]{"214_9o", "214_9"}) {
            var scn = scenario("D:steadfast=" + id, "D:destroyer=1_302", "D:other=1_302", "L:tibrin=1_135");
            var system = scn.GetLSCard("tibrin");
            var steadfast = scn.GetDSCard("steadfast");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            int light = scn.GetIconCount(system, Icon.LIGHT_FORCE);
            int dark = scn.GetIconCount(system, Icon.DARK_FORCE);
            assertTrue(light != dark);
            scn.MoveCardsToLocation(system, steadfast);
            assertEquals(id, id.endsWith("o") ? Math.max(light, dark) : dark, scn.GetIconCount(system, Icon.DARK_FORCE));
            assertEquals(id, Math.max(light, id.endsWith("o") ? dark : 0), scn.GetIconCount(system, Icon.LIGHT_FORCE));
            scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"));
            assertEquals(id, dark, scn.GetIconCount(system, Icon.DARK_FORCE));
        }
    }
}
