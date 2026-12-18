package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * This Is No Cave (this-is-no-cave), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Space Slug eats an opponent's starfighter or relocates it to the Belly."
 * <p>
 * Space Slug (Dark 4_112, Light 4_6) at the Big One: "Ferocity = two destiny ... Attacks starfighters (defeated cards are
 * eaten or relocated to Belly, opponent of victim chooses)." See {@link CreatureTable}.
 */
public class Achievement_this_is_no_cave_Tests {
    private static final String ID = "this-is-no-cave";

    @Test
    public void ThisIsNoCaveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Is No Cave", row.name());
        assertEquals("Your Space Slug eats an opponent's starfighter or relocates it to the Belly.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkSlugSendsTheXwingToTheBellyAndEarnsItForDarkOnly() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreatureTable.darkSlugTable(scn);

        CreatureTable.darkSlugSendsXwingToBelly(scn);
        assertEquals(scn.GetDSCard("belly"), scn.GetLSCard("xwing").getAtLocation());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DarkSlugEatsTheXwingAndEarnsItForDarkOnly() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreatureTable.darkSlugTable(scn);

        CreatureTable.darkSlugEatsXwing(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("xwing"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightSlugEatsTheTieAndEarnsItForLightOnly() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreatureTable.lightSlugTable(scn);

        CreatureTable.lightSlugEatsTie(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tie"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SlugDestiniesThatDoNotBeatTheXwingEarnNothing() {
        var scn = CreatureTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        CreatureTable.darkSlugTable(scn);

        // 0 + 0 = 0 against the X-wing (power 3): it stays at the Big One.
        CreatureTable.darkSlugMissesXwing(scn);
        assertEquals(scn.GetDSCard("bigone"), scn.GetLSCard("xwing").getAtLocation());

        awards.AssertNobodyEarned(ID);
    }
}
