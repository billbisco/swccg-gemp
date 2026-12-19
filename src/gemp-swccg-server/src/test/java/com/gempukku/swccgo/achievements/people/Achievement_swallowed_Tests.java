package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Swallowed (swallowed), People, 3 points, Generic.
 * Catalog wording: "Your creature eats an opponent's character."
 * <p>
 * Any creature: a Rancor attack (8 + destiny against the trooper's power 1) or a Vine Snake. See {@link CreatureHarness}.
 */
public class Achievement_swallowed_Tests {
    private static final String ID = "swallowed";

    @Test
    public void SwallowedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Swallowed", row.name());
        assertEquals("Your creature eats an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkRancorEatsTheTrooperAndEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 8 + 3 = 11 > power 1: the trooper is defeated and eaten.
        CreatureHarness.rancorAttacksTrooper(scn, 3);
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
    public void CreatureEatingItsOwnersCharacterEarnsNothing() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.darkVineSnake(scn, scn.GetDSCard("stormtrooper"), 2);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, "eaten");
    }
}
