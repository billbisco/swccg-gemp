package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Malakili Weeps (malakili-weeps), People, 1 point, Dark Side.
 * Catalog wording: "Your Rancor is lost."
 * <p>
 * Light attacks Dark's Rancor (6_139) with the location's "Initiate attack on creature" action. See {@link CreatureHarness}.
 */
public class Achievement_malakili_weeps_Tests {
    private static final String ID = "malakili-weeps";

    @Test
    public void MalakiliWeepsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Malakili Weeps", row.name());
        assertEquals("Your Rancor is lost.", row.description());
        assertEquals(1, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void RancorDefeatedAndLostEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Obi-Wan 5 + Chewbacca 6 + Luke 3 + destiny 5 = 19 against Rancor 8 + destiny 1 = 9: defeated.
        CreatureHarness.lightAttacks(scn, "rancor", 5, new int[]{1}, scn.GetLSCard("obiwan"), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("rancor"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RancorThatSurvivesEarnsNothing() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Luke 3 + destiny 0 = 3 against Rancor 8 + 1 = 9: not defeated.
        CreatureHarness.lightAttacks(scn, "rancor", 0, new int[]{1}, scn.GetLSCard("luke"));
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("rancor").getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void KraytDragonLostIsNotARancor() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Obi-Wan 5 + Chewbacca 6 + Luke 3 + destiny 5 = 19 against Krayt Dragon 6 + destinies 1 + 2 = 9: defeated.
        CreatureHarness.lightAttacks(scn, "dragon", 5, new int[]{2, 1}, scn.GetLSCard("obiwan"), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("dragon"));

        awards.AssertNobodyEarned(ID);
    }
}
