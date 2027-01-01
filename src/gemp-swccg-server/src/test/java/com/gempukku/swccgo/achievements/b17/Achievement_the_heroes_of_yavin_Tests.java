package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Heroes Of Yavin (the-heroes-of-yavin), People group, 5 points, Light Side.
 * Catalog wording: "Luke, Leia, Han, Chewbacca, C-3PO and R2-D2 are all on table for you at once."
 * <p>
 * Any version of each character counts (persona). Five are on table and the sixth is deployed (see MainsTable).
 */
public class Achievement_the_heroes_of_yavin_Tests {
    private static final String ID = "the-heroes-of-yavin";

    @Test
    public void TheHeroesOfYavinCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Heroes Of Yavin", row.name());
        assertEquals("Luke, Leia, Han, Chewbacca, C-3PO and R2-D2 are all on table for you at once.", row.description());
        assertEquals(5, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DeployingTheSixthHeroEarnsItForLightOnly() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.lightDeploysTheLast(scn, "artoo", "luke", "leia", "han", "chewie", "threepio");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WedgeInsteadOfHanDoesNotEarnIt() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.lightDeploysTheLast(scn, "artoo", "luke", "leia", "wedge", "chewie", "threepio");

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveHeroesAndWedgeDeployedDoNotEarnIt() {
        var scn = MainsTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        MainsTable.lightDeploysTheLast(scn, "wedge", "luke", "leia", "han", "chewie", "threepio");

        awards.AssertNobodyEarned(ID);
    }
}
