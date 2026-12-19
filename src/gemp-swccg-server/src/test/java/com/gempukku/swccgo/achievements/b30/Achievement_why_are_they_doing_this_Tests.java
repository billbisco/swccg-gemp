package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Why Are They Doing This? (why-are-they-doing-this), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You Force drain at Cloud City: Interrogation Room with 1 or more captives there."
 * <p>
 * Cloud City: Interrogation Room (7_271, one icon a side; dark side: "For each captive present, Force drain +1 (+1 more
 * if captive is a unique Rebel)."). A Stormtrooper (1_194) holds the site; Leia Organa (1_17), a unique Rebel, is its
 * captive.
 */
public class Achievement_why_are_they_doing_this_Tests {
    private static final String ID = "why-are-they-doing-this";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("room", "7_271");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        var room = scn.GetDSCard("room");
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, scn.GetDSCard("trooper"));
        return scn;
    }

    @Test
    public void WhyAreTheyDoingThisCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Why Are They Doing This?", row.name());
        assertEquals("You Force drain at Cloud City: Interrogation Room with 1 or more captives there.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DrainingWithLeiaCaptiveThereEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var leia = scn.GetLSCard("leia");
        scn.CaptureCardWith(scn.GetDSCard("trooper"), leia);
        assertTrue(leia.isCaptive());
        scn.SkipToPhase(Phase.CONTROL);

        // One Light Side icon, +1 for the captive, +1 more as she is a unique Rebel: a drain of 3.
        B30Table.darkDrains(scn, scn.GetDSCard("room"), 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DrainingWithoutACaptiveDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToPhase(Phase.CONTROL);

        B30Table.darkDrains(scn, scn.GetDSCard("room"), 1);

        awards.AssertNobodyEarned(ID);
    }
}
