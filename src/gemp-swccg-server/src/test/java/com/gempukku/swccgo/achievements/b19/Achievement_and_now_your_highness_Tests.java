package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * And Now, Your Highness (and-now-your-highness), Plays group, 3 points, Dark Side.
 * Catalog wording: "Your Hypo makes an opponent answer a question about their hand or lose 1 Force."
 * <p>
 * Dark's Hypo, on IT-O and present with a captive, asks Light a question (see HypoTable). Light answering earns it;
 * so does Light refusing and losing 1 Force. Without a captive Hypo has no question to ask.
 */
public class Achievement_and_now_your_highness_Tests {
    private static final String ID = "and-now-your-highness";

    @Test
    public void AndNowYourHighnessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("And Now, Your Highness", row.name());
        assertEquals("Your Hypo makes an opponent answer a question about their hand or lose 1 Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LightAnsweringHyposQuestionEarnsItForDarkOnly() {
        var scn = HypoTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HypoTable.darkControlPhase(scn, true);

        HypoTable.askAndAnswer(scn, "Yes");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightRefusingAndLosingOneForceEarnsItForDark() {
        var scn = HypoTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HypoTable.darkControlPhase(scn, true);

        HypoTable.askAndRefuse(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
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
