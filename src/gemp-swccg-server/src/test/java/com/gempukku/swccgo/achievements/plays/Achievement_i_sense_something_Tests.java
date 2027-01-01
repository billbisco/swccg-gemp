package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Sense Something (i-sense-something), Plays group, 3 points.
 * Catalog wording: "Your Sense cancels an opponent's Interrupt."
 * <p>
 * Dark plays Scanning Crew and Light's Sense cancels it with a destiny of 2 against Obi-Wan's ability 5 (see
 * {@link SenseAlter}). A destiny of 6 fails.
 */
public class Achievement_i_sense_something_Tests {
    private static final String ID = "i-sense-something";

    @Test
    public void ISenseSomethingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Sense Something", row.name());
        assertEquals("Your Sense cancels an opponent's Interrupt.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SensingScanningCrewEarnsItForLightOnly() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesScanningCrew(scn, 2);
        SenseAlter.assertCanceled(scn.GetDSCard("crew"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AFailedSenseDoesNotEarnIt() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesScanningCrew(scn, 6);
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        SenseAlter.assertZone(com.gempukku.swccgo.common.Zone.TOP_OF_USED_PILE, scn.GetDSCard("crew"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SenseAndRecoilInFearSensingScanningCrewEarnsItForLightOnly() {
        // Sense & Recoil In Fear is a combo card: its USED half is Sense.
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesScanningCrew(scn, "sensecombo", 2);
        SenseAlter.assertCanceled(scn.GetDSCard("crew"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
