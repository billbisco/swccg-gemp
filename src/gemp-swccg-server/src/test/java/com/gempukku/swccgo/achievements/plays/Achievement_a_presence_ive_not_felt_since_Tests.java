package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * A Presence I've Not Felt Since (a-presence-ive-not-felt-since), Plays group, 1 point.
 * Catalog wording: "Your Sense cancels an Interrupt you played."
 * <p>
 * Light plays The Bith Shuffle and then cancels it with its own Sense (see {@link SenseAlter}). Sensing Dark's
 * Scanning Crew is the near miss.
 */
public class Achievement_a_presence_ive_not_felt_since_Tests {
    private static final String ID = "a-presence-ive-not-felt-since";

    @Test
    public void APresenceIveNotFeltSinceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Presence I've Not Felt Since", row.name());
        assertEquals("Your Sense cancels an Interrupt you played.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SensingYourOwnBithShuffleEarnsItForLightOnly() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesItsOwnBithShuffle(scn, 2);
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
}
