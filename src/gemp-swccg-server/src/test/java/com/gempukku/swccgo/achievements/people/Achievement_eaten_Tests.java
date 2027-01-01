package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Eaten (eaten), People, 1 point, Generic.
 * Catalog wording: "Your character is eaten by a creature."
 * <p>
 * Any creature: a Rancor attack (8 + destiny against the trooper's power 1) or a Vine Snake. See {@link CreatureHarness}.
 */
public class Achievement_eaten_Tests {
    private static final String ID = "eaten";

    @Test
    public void EatenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Eaten", row.name());
        assertEquals("Your character is eaten by a creature.", row.description());
        assertEquals(1, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void TrooperEatenByDarkRancorEarnsItForLightOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 8 + 3 = 11 > power 1.
        CreatureHarness.rancorAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void StormtrooperEatenByLightVineSnakeEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.lightVineSnake(scn, scn.GetDSCard("stormtrooper"), 2);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stormtrooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HostThatSurvivesTheSnakeEarnsNothing() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.darkVineSnake(scn, scn.GetLSCard("trooper"), 1);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
