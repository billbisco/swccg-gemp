package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Collision Course (collision-course), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Collision! makes an opponent lose a starship."
 * Light plays Collision! (1_74) on Dark's two TIE Fighters (1_304) at Kashyyyk (2_64): destiny 1 < 2, so Dark loses one.
 * Near miss: destiny 2, and nothing is lost.
 */
public class Achievement_collision_course_Tests {
    private static final String ID = "collision-course";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "collision", "1_74"),
                Map.of("tie1", "1_304", "tie2", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("collision"));
        return scn;
    }

    /** In Light's deploy phase Light plays Collision! (1 Force) on Dark's two TIEs, drawing a destiny of {@code destiny}. */
    private static void playCollision(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("collision"));
        scn.LSExpectDecision("Choose location");
        scn.LSChooseCard(scn.GetLSCard("kashyyyk"));
        scn.LSExpectDecision("Choose starships");
        scn.LSChooseCards(scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        scn.PassAllResponses();
    }

    @Test
    public void CollisionMakingDarkLoseATieEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 < 2 starships: Dark must lose one of them.
        playCollision(scn, 1);
        scn.DSExpectDecision("Choose");
        scn.DSChooseCard(scn.GetDSCard("tie1"));
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie1").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CollisionFailingEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 is not less than 2 starships: nothing is lost.
        playCollision(scn, 2);

        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("tie1").getZone());
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("tie2").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CollisionCourseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Collision Course", row.name());
        assertEquals("Your Collision! makes an opponent lose a starship.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
