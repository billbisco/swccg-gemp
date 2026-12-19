package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * Boscka! (boscka), People, 5 points, Dark Side.
 * Catalog wording: "Your Rancor eats an opponent's character."
 * <p>
 * Rancor (6_139, Dark) attacks the Rebel Trooper (power 1): ferocity 8 + destiny. See {@link CreatureHarness}.
 */
public class Achievement_boscka_Tests {
    private static final String ID = "boscka";

    @Test
    public void BosckaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Boscka!", row.name());
        assertEquals("Your Rancor eats an opponent's character.", row.description());
        assertEquals(5, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void RancorEatsTheTrooperAndEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 8 + 3 = 11 > power 1.
        CreatureHarness.rancorAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AnotherCreatureEatingIsNotTheRancor() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.sarlaccAttacksTrooper(scn, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void VineSnakeEatingIsNotTheRancor() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.darkVineSnake(scn, scn.GetLSCard("trooper"), 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
