package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * Their Party (their-party), Plays group, 1 point.
 * Catalog wording: "An opponent deploys a celebration."
 * <p>
 * <b>Retired</b> (Bill, 18 Dec 2026): dropped as an inverse row with no signature card. The catalog keeps the row
 * flagged {@code "retired": true} so awards stored before then still show; these tests prove the moment no longer earns it.
 * <p>
 * Light deploys Naboo Celebration; Dark used to earn it. Yarna d'al' Gargan, another Effect, is the near miss.
 */
public class Achievement_their_party_Tests {
    private static final String ACHIEVER = "celebration";
    private static final String ID = "their-party";

    @Test
    public void TheirPartyCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Their Party", row.name());
        assertEquals("An opponent deploys a celebration.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
        assertTrue(AchievementCatalog.entries().stream().noneMatch(e -> e.id().equals(ID)));
    }

    @Test
    public void LightDeployingNabooCelebrationNoLongerEarnsItForDark() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightDeploys(scn, scn.GetLSCard("nabooCelebration"), null, 5);

        awards.AssertNobodyEarned(ID);
        // The achiever row it mirrored is unchanged.
        awards.AssertEarned(scn.LS, ACHIEVER);
    }

    @Test
    public void LightDeployingAnotherEffectDoesNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.lightDeploys(scn, scn.GetLSCard("yarna"), null, 6);

        awards.AssertNobodyEarned(ID);
    }
}
