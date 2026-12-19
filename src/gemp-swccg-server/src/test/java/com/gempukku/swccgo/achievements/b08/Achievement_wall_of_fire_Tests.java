package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Wall Of Fire (wall-of-fire), Plays, 3 points, Dark Side.
 * Catalog wording: "Your Wall Of Fire makes an opponent's trooper lost."
 * <p>
 * Wall Of Fire (3_141): "If you have a piloted AT-AT present at a site, target any number of opponent's troopers
 * present at same or adjacent exterior site. Draw destiny. If destiny > number of troopers targeted, they are lost."
 * Blizzard 2 (3_155, permanent pilot) and a Rebel Trooper (1_28) stand at Hoth: North Ridge (4th Marker), exterior.
 */
public class Achievement_wall_of_fire_Tests {
    private static final String ID = "wall-of-fire";

    @Test
    public void WallOfFireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wall Of Fire", row.name());
        assertEquals("Your Wall Of Fire makes an opponent's trooper lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void WallOfFireOnOneTrooperEarnsItForDarkOnly() {
        var scn = scenario();
        var awards = setUp(scn);
        int lostBefore = scn.GetLSLostPileCount();

        // Destiny 2 > 1 trooper targeted: lost.
        darkPlaysWallOfFire(scn, 2);

        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WallOfFireDrawingOneEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        // Destiny 1 is not more than 1 trooper targeted.
        darkPlaysWallOfFire(scn, 1);

        assertEquals(scn.GetDSCard("ridge"), scn.GetLSCard("trooper").getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        var ridge = scn.GetDSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetDSCard("blizzard2"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wall"));
        return AchievementRecorder.attach(scn);
    }

    private static void darkPlaysWallOfFire(VirtualTableScenario scn, int destiny) {
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("wall"));
        scn.DSExpectDecision("Choose AT-AT");
        scn.DSChooseCard(scn.GetDSCard("blizzard2"));
        scn.DSExpectDecision("Choose troopers");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ridge", "3_149");
                    put("blizzard2", "3_155");
                    put("wall", "3_141");
                }});
    }
}
