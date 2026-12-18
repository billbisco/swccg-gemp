package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * The Cave Is Collapsing (the-cave-is-collapsing), Ships and places, 1 points, Generic.
 * Catalog wording: "Your starfighter is eaten by an opponent's Space Slug or relocated to the Belly."
 * <p>
 * Inverse of This Is No Cave: the starfighter's owner earns it. Space Slug (Dark 4_112, Light 4_6) at the Big One, the
 * victim's opponent picks eaten or Belly. See {@link CreatureTable}.
 */
public class Achievement_the_cave_is_collapsing_Tests {
    private static final String ID = "the-cave-is-collapsing";

    @Test
    public void TheCaveIsCollapsingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Cave Is Collapsing", row.name());
        assertEquals("Your starfighter is eaten by an opponent's Space Slug or relocated to the Belly.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void XwingEatenByDarkSlugEarnsItForLightOnly() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreatureTable.darkSlugTable(scn);

        CreatureTable.darkSlugEatsXwing(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("xwing"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TieSentToTheBellyByLightSlugEarnsItForDarkOnly() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreatureTable.lightSlugTable(scn);

        CreatureTable.lightSlugSendsTieToBelly(scn);
        assertEquals(scn.GetDSCard("belly"), scn.GetDSCard("tie").getAtLocation());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void XwingThatSurvivesTheSlugEarnsNothing() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreatureTable.darkSlugTable(scn);

        CreatureTable.darkSlugMissesXwing(scn);
        assertEquals(scn.GetDSCard("bigone"), scn.GetLSCard("xwing").getAtLocation());

        awards.AssertNobodyEarned(ID);
    }
}
