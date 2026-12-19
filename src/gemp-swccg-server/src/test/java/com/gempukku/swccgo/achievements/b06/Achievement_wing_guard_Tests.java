package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Wing Guard (wing-guard), People, 3 points, Generic.
 * Catalog wording: "You win a battle on Cloud City in which 3 or more of your Cloud City troopers take part."
 * <p>
 * Cloud City Troopers (non-unique, one on each side) battle at Cloud City: Chasm Walkway. Nobody draws battle destiny.
 */
public class Achievement_wing_guard_Tests {
    private static final String ID = "wing-guard";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("cc1", "5_3");          // Cloud City Trooper (Light)
                    put("cc2", "5_3");
                    put("cc3", "5_3");
                    put("rebel", "1_28");       // Rebel Trooper: no Cloud City trooper
                }},
                new HashMap<>() {{
                    put("dcc1", "5_95");        // Cloud City Trooper (Dark)
                    put("dcc2", "5_95");
                    put("dcc3", "5_95");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void WingGuardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wing Guard", row.name());
        assertEquals("You win a battle on Cloud City in which 3 or more of your Cloud City troopers take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThreeLightCloudCityTroopersWinningEarnItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("cc1"), scn.GetLSCard("cc2"), scn.GetLSCard("cc3"), scn.GetDSCard("trooper"));

        // Cloud City Troopers 2 + 2 + 2 = 6 against the Stormtrooper's 1.
        B06Table.lightBattlesAndWins(scn, walkway, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThreeDarkCloudCityTroopersWinningEarnItForDarkOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("dcc1"), scn.GetDSCard("dcc2"), scn.GetDSCard("dcc3"), scn.GetLSCard("rebel"));

        // 2 + 2 + 2 = 6 against the Rebel Trooper's 1.
        B06Table.darkBattlesAndWins(scn, walkway, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoCloudCityTroopersAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("cc1"), scn.GetLSCard("cc2"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));

        // 2 + 2 + 1 = 5 against 1.
        B06Table.lightBattlesAndWins(scn, walkway, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeCloudCityTroopersWinningOnTatooineDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("dcc1"), scn.GetDSCard("dcc2"), scn.GetDSCard("dcc3"), scn.GetLSCard("rebel"));

        // Away from Cloud City each is power -1: 1 + 1 + 1 = 3 against 1.
        B06Table.darkBattlesAndWins(scn, marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }
}
