package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Emperor's Council (the-emperors-council), Characters, 3 points, Dark Side.
 * Catalog wording: "You have the Emperor, Janus Greejatus and Sim Aloo on table at once."
 * <p>
 * Changed by Bill 21 Dec 2026: Vader is no longer needed (and 5 points became 3); The Imperial Ruling Council, the same
 * three at one location, is retired in its favour. Any version of each character counts. The Emperor and Janus
 * Greejatus are on table at Dark's site and Sim Aloo deploys there ("Deploys -3 to Emperor's site"; see MainsTable).
 */
public class Achievement_the_emperors_council_Tests {
    private static final String ID = "the-emperors-council";

    @Test
    public void TheEmperorsCouncilCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Emperor's Council", row.name());
        assertEquals("You have the Emperor, Janus Greejatus and Sim Aloo on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingSimAlooToTheEmperorAndJanusWithoutVaderEarnsItForDarkOnly() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.darkDeploysTheLast(scn, "simAloo", "emperor", "janus");

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DeployingJanusLastEarnsIt() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.darkDeploysTheLast(scn, "janus", "emperor", "simAloo", "vader");

        awards.AssertEarned(scn.DS, ID);
    }

    @Test
    public void VaderInsteadOfJanusDoesNotEarnIt() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.darkDeploysTheLast(scn, "simAloo", "emperor", "vader");

        awards.AssertNobodyEarned(ID);
    }
}
