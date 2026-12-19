package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Trample (trample), Plays, 3 points, Dark Side.
 * Catalog wording: "Your Trample makes an opponent's character lost."
 * <p>
 * Trample (3_138): "If you have a piloted AT-AT or AT-ST present at a site, target opponent's character ... present.
 * Draw destiny. Character lost if destiny > ability." Blizzard Scout 1 (3_156) is an AT-ST with a permanent pilot.
 * A Rebel Trooper (1_28) is ability 1.
 */
public class Achievement_trample_Tests {
    private static final String ID = "trample";

    @Test
    public void TrampleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Trample", row.name());
        assertEquals("Your Trample makes an opponent's character lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void TramplingARebelTrooperEarnsItForDarkOnly() {
        var scn = scenario();
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        int lostBefore = scn.GetLSLostPileCount();

        // Destiny 2 > ability 1: the trooper is lost.
        darkTramples(scn, trooper, 2);

        assertEquals(lostBefore + 1, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TrampleDrawingOneEarnsNothing() {
        var scn = scenario();
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 is not more than ability 1: the trooper stays.
        darkTramples(scn, trooper, 1);

        assertEquals(scn.GetDSStartingLocation(), trooper.getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    private static void darkTramples(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("scout"), target);
        assertEquals(1f, target.getBlueprint().getAbility(), scn.epsilon);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("trample", "3_138");
                    put("scout", "3_156");
                }});
    }
}
