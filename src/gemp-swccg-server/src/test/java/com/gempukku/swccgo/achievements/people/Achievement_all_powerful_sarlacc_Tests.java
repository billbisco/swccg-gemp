package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

/**
 * All-Powerful Sarlacc (all-powerful-sarlacc), People, 5 points, Dark Side.
 * Catalog wording: "Your Sarlacc eats an opponent's character."
 * <p>
 * Sarlacc (7_214, Dark) attacks the Rebel Trooper (power 1) at the Great Pit Of Carkoon: ferocity 4 + destiny. What it eats is placed out of play. See {@link CreatureHarness}.
 */
public class Achievement_all_powerful_sarlacc_Tests {
    private static final String ID = "all-powerful-sarlacc";

    @Test
    public void AllPowerfulSarlaccCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("All-Powerful Sarlacc", row.name());
        assertEquals("Your Sarlacc eats an opponent's character.", row.description());
        assertEquals(5, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SarlaccEatsTheTrooperAndEarnsItForDarkOnly() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Ferocity 4 + 3 = 7 > power 1: eaten, placed out of play.
        CreatureHarness.sarlaccAttacksTrooper(scn, 3);
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("trooper").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RancorEatingIsNotTheSarlacc() {
        var scn = CreatureHarness.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        CreatureHarness.rancorAttacksTrooper(scn, 3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertNobodyEarned(ID);
    }
}
