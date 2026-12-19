package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hold The Line (hold-the-line), People, 3 points, Generic.
 * Catalog wording: "Your trooper moves to a Hoth site as a 'react' while your Echo Base Trooper Officer or Snowtrooper
 * Officer is there, or your Shawn Valdez moves your trooper from an adjacent site into the battle he is in."
 * <p>
 * Hoth: Echo Corridor and Hoth: Echo Docking Bay (Hoth) are adjacent. Echo Base Trooper Officer / Snowtrooper Officer
 * (Hoth): "Your troopers may move to same Hoth site as a 'react.'" Shawn Valdez (Hoth): "Whenever you just initiated a
 * battle at same site as Shawn, your troopers at adjacent sites who have not already battled this turn may immediately
 * move to same site (as a regular move)."
 */
public class Achievement_hold_the_line_Tests {
    private static final String ID = "hold-the-line";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("corridor", "3_58");    // Hoth: Echo Corridor (Light)
                    put("bay", "3_59");         // Hoth: Echo Docking Bay (Light)
                    put("officer", "3_7");      // Echo Base Trooper Officer
                    put("echo", "3_6");         // Echo Base Trooper
                    put("shawn", "3_19");       // Shawn Valdez
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("officer", "3_92");     // Snowtrooper Officer
                    put("snow", "3_91");        // Snowtrooper
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    @Test
    public void HoldTheLineCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hold The Line", row.name());
        assertEquals("Your trooper moves to a Hoth site as a 'react' while your Echo Base Trooper Officer or Snowtrooper Officer is there, or your Shawn Valdez moves your trooper from an adjacent site into the battle he is in.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SnowtrooperReactingToItsOfficersHothSiteEarnsItForDarkOnly() {
        var scn = table();
        var corridor = scn.GetLSCard("corridor");
        var bay = scn.GetLSCard("bay");
        var snow = scn.GetDSCard("snow");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("officer"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(bay, snow);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.DSActivateForceCheat(1);
        scn.LSInitiateBattle(corridor);
        scn.DSUseCardAction(scn.GetDSCard("officer"), "Move trooper as a 'react'");
        scn.DSChooseCard(snow);
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("as a 'react'");
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.PassResponses("MOVED_USING_LANDSPEED");

        assertEquals(corridor, snow.getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ShawnValdezMovingAnEchoBaseTrooperIntoHisBattleEarnsItForLightOnly() {
        var scn = table();
        var corridor = scn.GetLSCard("corridor");
        var bay = scn.GetLSCard("bay");
        var echo = scn.GetLSCard("echo");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(corridor, scn.GetLSCard("shawn"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(bay, echo);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(corridor);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("shawn"), "Move adjacent trooper here");
        scn.LSChooseCard(echo);
        scn.PassAllResponses();

        assertEquals(corridor, echo.getAtLocation());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SnowtrooperMovingToItsOfficersHothSiteInTheMovePhaseDoesNotEarnIt() {
        var scn = table();
        var corridor = scn.GetLSCard("corridor");
        var bay = scn.GetLSCard("bay");
        var snow = scn.GetDSCard("snow");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("officer"));
        scn.MoveCardsToLocation(bay, snow);

        // A regular move, not a 'react'.
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(snow, corridor);
        scn.PassAllResponses();

        assertEquals(corridor, snow.getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
