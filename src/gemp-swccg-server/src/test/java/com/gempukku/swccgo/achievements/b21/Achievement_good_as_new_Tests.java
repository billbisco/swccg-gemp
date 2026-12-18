package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Good As New (good-as-new), Plays group, 3 points, Generic.
 * Catalog wording: "You bring a card back to your hand from your Bacta Tank, Return To Base or Docking And Repair Facilities."
 * Cards and table: see {@link GoodAsNewTable}. The starship half overlaps Patch Her Up (batch b14); this row adds
 * Bacta Tank.
 */
public class Achievement_good_as_new_Tests {
    private static final String ID = "good-as-new";

    @Test
    public void GoodAsNewCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Good As New", row.name());
        assertEquals("You bring a card back to your hand from your Bacta Tank, Return To Base or Docking And Repair Facilities.", row.description());
        assertEquals(3, row.points());
        assertEquals("Plays", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RebelGuardFromTheBactaTankBackToHandEarnsItForLightOnly() {
        var scn = GoodAsNewTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GoodAsNewTable.rebelGuardGoesIntoTheBactaTank(scn);
        assertEquals(scn.GetLSCard("bacta"), scn.GetLSCard("guard").getStackedOn());
        awards.AssertNobodyEarned(ID);
        GoodAsNewTable.lightTakesThePatientIntoHand(scn);

        assertEquals(Zone.HAND, scn.GetLSCard("guard").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TieFighterFromReturnToBaseBackToHandEarnsItForDarkOnly() {
        var scn = GoodAsNewTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GoodAsNewTable.darkTakesTheTieIntoHand(scn);

        assertEquals(Zone.HAND, scn.GetDSCard("tie").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void XwingFromTheLostPileWithItsAHitEarnsNothing() {
        var scn = GoodAsNewTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GoodAsNewTable.itsAHitTakesTheXwing(scn);

        assertEquals(Zone.HAND, scn.GetLSCard("xwing").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
