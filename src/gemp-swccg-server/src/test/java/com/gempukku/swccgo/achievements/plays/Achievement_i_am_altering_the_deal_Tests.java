package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I Am Altering The Deal (i-am-altering-the-deal), Plays group, 1 point.
 * Catalog wording: "Your Sense cancels an Interrupt you played, or your Alter cancels your Effect."
 * (Combined with A Presence I've Not Felt Since, Bill, 27 Dec 2026.)
 * <p>
 * Light's Alter cancels Light's own Yarna d'al' Gargan (see {@link SenseAlter}). Altering Dark's Presence Of The
 * Force is the near miss.
 */
public class Achievement_i_am_altering_the_deal_Tests {
    private static final String ID = "i-am-altering-the-deal";

    @Test
    public void IAmAlteringTheDealCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Am Altering The Deal", row.name());
        assertEquals("Your Sense cancels an Interrupt you played, or your Alter cancels your Effect.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AlteringYourOwnYarnaEarnsItForLightOnly() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersYarna(scn, 2);
        SenseAlter.assertCanceled(scn.GetLSCard("yarna"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AlteringAnOpponentsEffectDoesNotEarnIt() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersPresence(scn, 2);
        SenseAlter.assertCanceled(scn.GetDSCard("presence"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AlterAndFriendlyFireAlteringYourOwnYarnaEarnsItForLightOnly() {
        // Alter & Friendly Fire is a combo card: its USED half is Alter.
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersYarna(scn, "altercombo", 2);
        SenseAlter.assertCanceled(scn.GetLSCard("yarna"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SensingYourOwnBithShuffleEarnsItForLightOnly() {
        // The Sense half of the combined achievement (formerly A Presence I've Not Felt Since).
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesItsOwnBithShuffle(scn, 2);
        SenseAlter.assertCanceled(scn.GetLSCard("bith"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SenseAndRecoilInFearSensingYourOwnBithShuffleEarnsItForLightOnly() {
        // Sense & Recoil In Fear is a combo card: its USED half is Sense.
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesItsOwnBithShuffle(scn, "sensecombo", 2);
        SenseAlter.assertCanceled(scn.GetLSCard("bith"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SensingAnOpponentsInterruptDoesNotEarnIt() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesScanningCrew(scn, 2);
        SenseAlter.assertCanceled(scn.GetDSCard("crew"));

        awards.AssertNobodyEarned(ID);
    }
}
