package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * A Presence I've Not Felt Since (a-presence-ive-not-felt-since), Plays group, 1 point.
 * Catalog wording: "Your Sense cancels an Interrupt you played."
 * <p>
 * <b>Retired</b> (Bill, 27 Dec 2026): combined into I Am Altering The Deal, which is earned when your own Sense cancels
 * your own Interrupt, or your own Alter cancels your own Effect. The catalog keeps it flagged {@code "retired": true} so
 * awards stored before then still show; these tests prove sensing your own Interrupt now earns I Am Altering The Deal
 * and not this row.
 * <p>
 * Light plays The Bith Shuffle and then cancels it with its own Sense (see {@link SenseAlter}). Sensing Dark's
 * Scanning Crew is the near miss.
 */
public class Achievement_a_presence_ive_not_felt_since_Tests {
    private static final String ID = "a-presence-ive-not-felt-since";
    private static final String COMBINED = "i-am-altering-the-deal";

    @Test
    public void APresenceIveNotFeltSinceCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Presence I've Not Felt Since", row.name());
        assertEquals("Your Sense cancels an Interrupt you played.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
    }

    @Test
    public void SensingYourOwnBithShuffleEarnsIAmAlteringTheDealInstead() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesItsOwnBithShuffle(scn, 2);
        SenseAlter.assertCanceled(scn.GetLSCard("bith"));

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, COMBINED);
        awards.AssertNotEarned(scn.DS, COMBINED);
    }

    @Test
    public void SensingAnOpponentsInterruptDoesNotEarnIt() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesScanningCrew(scn, 2);
        SenseAlter.assertCanceled(scn.GetDSCard("crew"));

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(COMBINED);
    }

    @Test
    public void SenseAndRecoilInFearSensingYourOwnBithShuffleEarnsIAmAlteringTheDealInstead() {
        // Sense & Recoil In Fear is a combo card: its USED half is Sense.
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightSensesItsOwnBithShuffle(scn, "sensecombo", 2);
        SenseAlter.assertCanceled(scn.GetLSCard("bith"));

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.LS, COMBINED);
        awards.AssertNotEarned(scn.DS, COMBINED);
    }
}
