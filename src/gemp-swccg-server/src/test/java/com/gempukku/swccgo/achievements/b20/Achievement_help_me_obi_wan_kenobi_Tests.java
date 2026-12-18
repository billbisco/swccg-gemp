package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Help Me, Obi-Wan Kenobi (help-me-obi-wan-kenobi), Force, 5 points, Light Side.
 * Catalog wording: "Your droid or Bothan Spy carries Death Star Plans to a Yavin 4 site and you retrieve Force."
 * <p>
 * Played with real cards in DeathStarPlansTable: the target steals the plans at Death Star: Trash Compactor and
 * carries them to Yavin 4: Docking Bay, where Light draws the retrieval destinies (0, 1, 2 and, for Bothan Spy, 3).
 */
public class Achievement_help_me_obi_wan_kenobi_Tests {
    private static final String ID = "help-me-obi-wan-kenobi";

    @Test
    public void HelpMeObiWanKenobiCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Help Me, Obi-Wan Kenobi", row.name());
        assertEquals("Your droid or Bothan Spy carries Death Star Plans to a Yavin 4 site and you retrieve Force.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ADroidCarryingThePlansHomeEarnsItForLightOnly() {
        var scn = DeathStarPlansTable.table();
        var droid = scn.GetLSCard("droid");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        DeathStarPlansTable.setUp(scn, droid);

        DeathStarPlansTable.stealThePlansWith(scn, droid);
        DeathStarPlansTable.prepareRetrieval(scn);
        awards.AssertNobodyEarned(ID);
        DeathStarPlansTable.carryThePlansHome(scn, droid);

        // 3 destiny: 0 + 1 + 2 = 3 retrieved, then the plans are lost: 7 - 3 + 1 = 5.
        assertEquals(5, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void BothanSpyCarryingThePlansHomeEarnsIt() {
        var scn = DeathStarPlansTable.table();
        var spy = scn.GetLSCard("spy");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        DeathStarPlansTable.setUp(scn, spy);

        DeathStarPlansTable.stealThePlansWith(scn, spy);
        DeathStarPlansTable.prepareRetrieval(scn);
        DeathStarPlansTable.carryThePlansHome(scn, spy);

        // Bothan Spy adds a 4th destiny: 0 + 1 + 2 + 3 = 6 retrieved; 7 - 6 + 1 = 2.
        assertEquals(2, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void StealingThePlansWithoutReachingYavin4DoesNotEarnIt() {
        var scn = DeathStarPlansTable.table();
        var droid = scn.GetLSCard("droid");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        DeathStarPlansTable.setUp(scn, droid);

        DeathStarPlansTable.stealThePlansWith(scn, droid);
        DeathStarPlansTable.prepareRetrieval(scn);

        // The droid holds the plans at Death Star: Docking Bay: nothing is retrieved.
        assertEquals(7, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
