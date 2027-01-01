package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Weak-Minded (the-weak-minded), Plays group, 1 point.
 * Catalog wording: "An opponent's Sense or Alter cancels your Interrupt or your Effect."
 * <p>
 * Light's Sense cancels Dark's Scanning Crew, and Light's Alter cancels Dark's Presence Of The Force (see
 * {@link SenseAlter}); Dark earns it. Light altering its own Effect is the near miss.
 */
public class Achievement_the_weak_minded_Tests {
    private static final String ID = "the-weak-minded";

    @Test
    public void TheWeakMindedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Weak-Minded", row.name());
        assertEquals("An opponent's Sense or Alter cancels your Interrupt or your Effect.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightSensingDarksInterruptEarnsItForDarkOnly() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesScanningCrew(scn, 2);
        SenseAlter.assertCanceled(scn.GetDSCard("crew"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightAlteringDarksEffectEarnsItForDarkOnly() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersPresence(scn, 2);
        SenseAlter.assertCanceled(scn.GetDSCard("presence"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightAlteringItsOwnEffectDoesNotEarnIt() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersYarna(scn, 2);
        SenseAlter.assertCanceled(scn.GetLSCard("yarna"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SenseAndRecoilInFearSensingDarksInterruptEarnsItForDarkOnly() {
        // Sense & Recoil In Fear is a combo card: its USED half is Sense.
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesScanningCrew(scn, "sensecombo", 2);
        SenseAlter.assertCanceled(scn.GetDSCard("crew"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AlterAndFriendlyFireAlteringDarksEffectEarnsItForDarkOnly() {
        // Alter & Friendly Fire is a combo card: its USED half is Alter.
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersPresence(scn, "altercombo", 2);
        SenseAlter.assertCanceled(scn.GetDSCard("presence"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
