package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Dragon Bones (dragon-bones), People, 1 point, Generic.
 * Catalog wording: "Your Krayt Dragon is defeated."
 * <p>
 * Light attacks Dark's Krayt Dragon (7_211, ferocity 6 + two destiny) with the location's "Initiate attack on creature" action. See {@link CreatureHarness}.
 */
public class Achievement_dragon_bones_Tests {
    private static final String ID = "dragon-bones";

    @Test
    public void DragonBonesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Dragon Bones", row.name());
        assertEquals("Your Krayt Dragon is defeated.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void KraytDragonDefeatedEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Obi-Wan 5 + Chewbacca 6 + Luke 3 + destiny 5 = 19 against Krayt Dragon 6 + destinies 1 + 2 = 9: defeated.
        CreatureHarness.lightAttacks(scn, "dragon", 5, new int[]{2, 1}, scn.GetLSCard("obiwan"), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("dragon"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void KraytDragonThatSurvivesEarnsNothing() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Luke 3 + destiny 0 = 3 against Krayt Dragon 6 + 1 + 2 = 9: not defeated.
        CreatureHarness.lightAttacks(scn, "dragon", 0, new int[]{2, 1}, scn.GetLSCard("luke"));
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("dragon").getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RancorDefeatedIsNotTheDragon() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Obi-Wan 5 + Chewbacca 6 + Luke 3 + destiny 5 = 19 against Rancor 8 + destiny 1 = 9: defeated.
        CreatureHarness.lightAttacks(scn, "rancor", 5, new int[]{1}, scn.GetLSCard("obiwan"), scn.GetLSCard("chewie"), scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("rancor"));

        awards.AssertNobodyEarned(ID);
    }
}
