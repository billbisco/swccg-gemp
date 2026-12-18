package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

/**
 * Landing Craft (landing-craft), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your Trade Federation Landing Craft carries 3 or more vehicles at once."
 * <p>
 * Trade Federation Landing Craft (14_119, "may add 2 pilots and 6 vehicles") is landed at Tatooine: Marketplace with
 * an Armored Attack Tank (14_121) and a Multi Troop Transport (14_122) aboard. Dark then deploys a third vehicle from
 * hand: aboard the Landing Craft (earned), or to the site beside it (near miss).
 */
public class Achievement_landing_craft_Tests {
    private static final String ID = "landing-craft";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("craft", "14_119");
                    put("aat", "14_121");
                    put("mtt", "14_122");
                    put("mtt2", "14_122");
                }});
    }

    @Test
    public void LandingCraftCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Landing Craft", row.name());
        assertEquals("Your Trade Federation Landing Craft carries 3 or more vehicles at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void AThirdVehicleDeployedAboardEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var craft = scn.GetDSCard("craft");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, craft);
        scn.BoardAsVehicle(craft, scn.GetDSCard("aat"), scn.GetDSCard("mtt"));

        B10Table.darkDeploys(scn, scn.GetDSCard("mtt2"), craft, 5);
        assertSame(craft, scn.GetDSCard("mtt2").getAttachedTo());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AThirdVehicleDeployedBesideTheLandingCraftDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var craft = scn.GetDSCard("craft");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, craft);
        scn.BoardAsVehicle(craft, scn.GetDSCard("aat"), scn.GetDSCard("mtt"));

        // Two vehicles aboard, the third at the site.
        B10Table.darkDeploys(scn, scn.GetDSCard("mtt2"), site, 5);

        awards.AssertNobodyEarned(ID);
    }
}
