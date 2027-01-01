package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Ground Buzzer (ground-buzzer), Battle, 3 points, Light Side.
 * Catalog wording: "Your Surface Defense Cannon hits a character."
 * <p>
 * The Millennium Falcon (1_143), piloted by Han Solo (1_11), has landed at Tatooine: Docking Bay 94 (1_129) and carries
 * a Surface Defense Cannon (3_80: "May target a character or creature at same site using 1 Force. Draw destiny. Target
 * hit if destiny +1 > defense value"). Dark's Stormtrooper (1_194, defense value 1: its ability) is at the same site.
 */
public class Achievement_ground_buzzer_Tests {
    private static final String ID = "ground-buzzer";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("bay", "1_129", "falcon", "1_143", "han", "1_11", "cannon", "3_80"),
                Map.of("trooper", "1_194"));
        scn.StartGame();
        var bay = scn.GetLSCard("bay");
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("falcon"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetLSCard("cannon"));
        return scn;
    }

    @Test
    public void GroundBuzzerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ground Buzzer", row.name());
        assertEquals("Your Surface Defense Cannon hits a character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SurfaceDefenseCannonHittingTheStormtrooperEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetDSCard("trooper");

        B33Table.lightBattles(scn, scn.GetLSCard("bay"));
        // 3 + 1 = 4 > the Stormtrooper's defense value 1: hit.
        B33Table.lightFires(scn, scn.GetLSCard("cannon"), trooper, 3);

        assertTrue(trooper.isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SurfaceDefenseCannonMissingDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var trooper = scn.GetDSCard("trooper");

        B33Table.lightBattles(scn, scn.GetLSCard("bay"));
        // 0 + 1 = 1 is not more than defense value 1: a miss.
        B33Table.lightFires(scn, scn.GetLSCard("cannon"), trooper, 0);

        assertFalse(trooper.isHit());
        awards.AssertNobodyEarned(ID);
    }
}
