package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Attention! This Is Lando Calrissian (attention-this-is-lando-calrissian), People, 3 points, Generic.
 * Catalog wording: "You have Lando and 2 or more of your Cloud City troopers at the same Cloud City site."
 * <p>
 * Lando Calrissian (Cloud City, either side) and one Cloud City Trooper wait at Cloud City: Chasm Walkway; a second
 * Cloud City Trooper ("Deploys only on Cloud City") is deployed.
 */
public class Achievement_attention_this_is_lando_calrissian_Tests {
    private static final String ID = "attention-this-is-lando-calrissian";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("lando", "5_5");        // Lando Calrissian (Light)
                    put("cc1", "5_3");          // Cloud City Trooper (Light)
                    put("cc2", "5_3");
                    put("plaza", "5_84");       // Cloud City: Upper Plaza Corridor (Light)
                }},
                new HashMap<>() {{
                    put("lando", "5_99");       // Lando Calrissian (Dark)
                    put("dcc1", "5_95");        // Cloud City Trooper (Dark)
                    put("dcc2", "5_95");
                }});
    }

    @Test
    public void AttentionThisIsLandoCalrissianCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Attention! This Is Lando Calrissian", row.name());
        assertEquals("You have Lando and 2 or more of your Cloud City troopers at the same Cloud City site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SecondCloudCityTrooperJoiningLightsLandoEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("lando"), scn.GetLSCard("cc1"));

        B28Table.lightDeploys(scn, scn.GetLSCard("cc2"), walkway, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SecondCloudCityTrooperJoiningDarksLandoEarnsItForDarkOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("lando"), scn.GetDSCard("dcc1"));

        B28Table.darkDeploys(scn, scn.GetDSCard("dcc2"), walkway, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SecondCloudCityTrooperAtAnotherCloudCitySiteDoesNotEarnIt() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        var plaza = scn.GetLSCard("plaza");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("lando"), scn.GetLSCard("cc1"));

        B28Table.lightDeploys(scn, scn.GetLSCard("cc2"), plaza, 4);

        awards.AssertNobodyEarned(ID);
    }
}
