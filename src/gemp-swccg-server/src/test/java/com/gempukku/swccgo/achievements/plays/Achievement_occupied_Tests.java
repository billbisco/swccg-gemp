package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/**
 * Occupied (occupied), Plays group, 1 point.
 * Catalog wording: "An opponent deploys an occupation."
 * <p>
 * <b>Retired</b> (Bill, 18 Dec 2026): dropped as an inverse row with no signature card. The catalog keeps the row
 * flagged {@code "retired": true} so awards stored before then still show; these tests prove the moment no longer earns it.
 * <p>
 * Dark deploys Tatooine Occupation; Light used to earn it. Presence Of The Force, another Effect, is the near miss.
 */
public class Achievement_occupied_Tests {
    private static final String ACHIEVER = "occupation";
    private static final String ID = "occupied";

    @Test
    public void OccupiedCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Occupied", row.name());
        assertEquals("An opponent deploys an occupation.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
        assertTrue(AchievementCatalog.entries().stream().noneMatch(e -> e.id().equals(ID)));
    }

    @Test
    public void DarkDeployingTatooineOccupationNoLongerEarnsItForLight() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.darkDeploysTatooineOccupation(scn);

        awards.AssertNobodyEarned(ID);
        // The achiever row it mirrored is unchanged.
        awards.AssertEarned(scn.DS, ACHIEVER);
    }

    @Test
    public void DarkDeployingAnotherEffectDoesNotEarnIt() {
        var scn = Deploys.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Deploys.darkDeploys(scn, scn.GetDSCard("presence"), scn.GetDSStartingLocation(), 2);

        awards.AssertNobodyEarned(ID);
    }
}
