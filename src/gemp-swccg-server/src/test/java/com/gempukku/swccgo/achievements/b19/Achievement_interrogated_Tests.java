package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Interrogated (interrogated), Plays group, 1 point, Light Side. The inverse row of And Now, Your Highness.
 * Catalog wording: "An opponent's Hypo makes you answer a question about your hand or lose 1 Force."
 * <p>
 * Dark's Hypo, on IT-O and present with a captive, asks Light a question (see HypoTable): Light earns it by answering
 * or by refusing and losing 1 Force. Without a captive Hypo has no question to ask.
 */
public class Achievement_interrogated_Tests {
    private static final String ID = "interrogated";

    @Test
    public void InterrogatedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Interrogated", row.name());
        assertEquals("An opponent's Hypo makes you answer a question about your hand or lose 1 Force.", row.description());
        assertEquals(1, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AnsweringHyposQuestionEarnsItForLightOnly() {
        var scn = HypoTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HypoTable.darkControlPhase(scn, true);

        HypoTable.askAndAnswer(scn, "No");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RefusingAndLosingOneForceEarnsItForLightOnce() {
        var scn = HypoTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HypoTable.darkControlPhase(scn, true);

        HypoTable.askAndRefuse(scn);

        assertEquals(1, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HypoWithoutACaptiveAsksNothingAndDoesNotEarnIt() {
        var scn = HypoTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HypoTable.darkControlPhase(scn, false);

        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("hypo"), "Ask yes-or-no question"));
        scn.DSPass();

        awards.AssertNobodyEarned(ID);
    }
}
