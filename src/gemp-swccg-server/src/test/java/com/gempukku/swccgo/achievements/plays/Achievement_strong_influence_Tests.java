package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Strong Influence (strong-influence), Plays group, 3 points.
 * Catalog wording: "Your Alter cancels an opponent's Effect."
 * <p>
 * Light's Alter cancels Dark's Presence Of The Force with a destiny of 2 against Obi-Wan's ability 5 (see
 * {@link SenseAlter}). A destiny of 6 fails.
 */
public class Achievement_strong_influence_Tests {
    private static final String ID = "strong-influence";

    @Test
    public void StrongInfluenceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Strong Influence", row.name());
        assertEquals("Your Alter cancels an opponent's Effect.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AlteringPresenceOfTheForceEarnsItForLightOnly() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersPresence(scn, 2);
        SenseAlter.assertCanceled(scn.GetDSCard("presence"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AFailedAlterDoesNotEarnIt() {
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersPresence(scn, 6);
        SenseAlter.assertStillThere(scn.GetDSCard("presence"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AlterAndFriendlyFireAlteringPresenceOfTheForceEarnsItForLightOnly() {
        // Alter & Friendly Fire is a combo card: its USED half is Alter.
        var scn = SenseAlter.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        SenseAlter.lightAltersPresence(scn, "altercombo", 2);
        SenseAlter.assertCanceled(scn.GetDSCard("presence"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
