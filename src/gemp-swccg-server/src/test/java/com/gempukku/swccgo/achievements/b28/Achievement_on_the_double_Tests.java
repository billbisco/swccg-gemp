package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * On The Double (on-the-double), People, 3 points, Generic.
 * Catalog wording: "Your Imperial Squad Leader or Rebel Squad Leader moves with a 'squad' of exactly 3 other troopers."
 * <p>
 * Imperial Squad Leader (A New Hope): "When moving with a 'squad' of exactly three other troopers, all four move for 1
 * Force." Rebel Squad Leader (A New Hope): the same with "troopers and/or Rebel Guards", and "Rebel Guards at same
 * site may move." Each leader moves to the next site with the squad trigger, which adds the 3 to his move.
 */
public class Achievement_on_the_double_Tests {
    private static final String ID = "on-the-double";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("leader", "2_18");      // Rebel Squad Leader
                    put("rebel1", "1_28");      // Rebel Trooper
                    put("rebel2", "1_28");
                    put("guard", "1_26");       // Rebel Guard
                    put("plaza", "5_84");       // Cloud City: Upper Plaza Corridor
                }},
                new HashMap<>() {{
                    put("leader", "2_92");      // Imperial Squad Leader
                    put("trooper1", "1_194");   // Stormtrooper
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("moseisley", "1_295");  // Tatooine: Mos Eisley
                }});
    }

    @Test
    public void OnTheDoubleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("On The Double", row.name());
        assertEquals("Your Imperial Squad Leader or Rebel Squad Leader moves with a 'squad' of exactly 3 other troopers.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ImperialSquadLeaderMovingWithThreeStormtroopersEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var moseisley = scn.GetDSCard("moseisley");
        var leader = scn.GetDSCard("leader");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(marketplace, leader, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"));

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(leader, moseisley);
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.DSExpectDecision("Optional responses");
        scn.DSUseCardAction(leader, "Move with 'squad'");
        scn.DSChooseCards(scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"));
        scn.PassAllResponses();

        // All four arrive for the 1 Force.
        assertEquals(moseisley, leader.getAtLocation());
        assertEquals(moseisley, scn.GetDSCard("trooper3").getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RebelSquadLeaderMovingWithTwoRebelTroopersAndARebelGuardEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        var plaza = scn.GetLSCard("plaza");
        var leader = scn.GetLSCard("leader");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(walkway, leader, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("guard"));

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(1);
        scn.LSMoveCard(leader, plaza);
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.LSExpectDecision("Optional responses");
        scn.LSUseCardAction(leader, "Move with 'squad'");
        scn.LSChooseCards(scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("guard"));
        scn.PassAllResponses();

        assertEquals(plaza, leader.getAtLocation());
        assertEquals(plaza, scn.GetLSCard("guard").getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ImperialSquadLeaderMovingAloneDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var moseisley = scn.GetDSCard("moseisley");
        var leader = scn.GetDSCard("leader");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(marketplace, leader, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"));

        // Dark passes the squad trigger: the leader moves alone.
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(leader, moseisley);
        scn.PassAllResponses();

        assertEquals(moseisley, leader.getAtLocation());
        assertEquals(marketplace, scn.GetDSCard("trooper1").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
