package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Good As New (good-as-new), Plays group, 3 points, Light Side.
 * Catalog wording: "You bring a character back to your hand from your Bacta Tank."
 * Cards and table: see {@link GoodAsNewTable}. Bill, 18 Dec 2026: starships back from Return To Base or Docking And
 * Repair Facilities belong to Patch Her Up (batch b14) only.
 */
public class Achievement_good_as_new_Tests {
    private static final String ID = "good-as-new";

    @Test
    public void GoodAsNewCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Good As New", row.name());
        assertEquals("You bring a character back to your hand from your Bacta Tank.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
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
    public void TieFighterFromReturnToBaseBackToHandEarnsPatchHerUpButNotGoodAsNew() {
        var scn = GoodAsNewTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        GoodAsNewTable.darkTakesTheTieIntoHand(scn);

        // A starship back from Return To Base is Patch Her Up's moment, not this row's.
        assertEquals(Zone.HAND, scn.GetDSCard("tie").getZone());
        awards.AssertEarned(scn.DS, "patch-her-up");
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void XwingFromDockingAndRepairFacilitiesEarnsPatchHerUpButNotGoodAsNew() {
        var scn = B21Table.open(new HashMap<>(Map.of("darf", "7_58", "xwing", "1_146")), new HashMap<>());
        scn.StartGame();
        var darf = scn.GetLSCard("darf");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLSSideOfTable(darf);
        scn.StackCardsOn(darf, xwing);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        // X = the X-wing's deploy cost, 2.
        scn.LSActivateForceCheat(2);
        scn.LSUseCardAction(darf, "Take starship into hand");
        scn.PassAllResponses();

        assertEquals(Zone.HAND, xwing.getZone());
        awards.AssertEarned(scn.LS, "patch-her-up");
        awards.AssertNobodyEarned(ID);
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
