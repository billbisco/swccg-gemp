package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Eaten By The Snake (eaten-by-the-snake), People, 3 points, Generic.
 * Catalog wording: "Your Vine Snake eats an opponent's character."
 * <p>
 * Vine Snake (Dark 4_113, Light 4_007) on its host. See {@link CreatureHarness}.
 */
public class Achievement_eaten_by_the_snake_Tests {
    private static final String ID = "eaten-by-the-snake";

    @Test
    public void EatenByTheSnakeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Eaten By The Snake", row.name());
        assertEquals("Your Vine Snake eats an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkVineSnakeEatsTheTrooperAndEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 > ability 1: X = 1, the trooper (power 1) is power 0 and eaten.
        CreatureHarness.darkVineSnake(scn, scn.GetLSCard("trooper"), 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightVineSnakeEatsTheStormtrooperAndEarnsItForLightOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.lightVineSnake(scn, scn.GetDSCard("stormtrooper"), 2);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DestinyNotOverAbilityEatsNothing() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 is not > ability 1: X stays 0, the trooper keeps power 1.
        CreatureHarness.darkVineSnake(scn, scn.GetLSCard("trooper"), 1);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void VineSnakeEatingItsOwnersCharacterEarnsNothing() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Dark's snake on Dark's own Stormtrooper.
        CreatureHarness.darkVineSnake(scn, scn.GetDSCard("stormtrooper"), 2);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RancorIsNotAVineSnake() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.rancorAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
