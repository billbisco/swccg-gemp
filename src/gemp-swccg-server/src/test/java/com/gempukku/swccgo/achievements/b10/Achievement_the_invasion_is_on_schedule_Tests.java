package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Invasion Is On Schedule (the-invasion-is-on-schedule), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You have an AAT, an MTT and a STAP on table at once."
 * <p>
 * Armored Attack Tank (14_121, an AAT) and Multi Troop Transport (14_122, an MTT) are already at Tatooine: Marketplace;
 * Dark then deploys the third vehicle there from hand: Single Trooper Aerial Platform (14_123, a STAP), or for the
 * near miss a second Armored Attack Tank.
 */
public class Achievement_the_invasion_is_on_schedule_Tests {
    private static final String ID = "the-invasion-is-on-schedule";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("aat", "14_121");
                    put("aat2", "14_121");
                    put("mtt", "14_122");
                    put("stap", "14_123");
                }});
    }

    @Test
    public void TheInvasionIsOnScheduleCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Invasion Is On Schedule", row.name());
        assertEquals("You have an AAT, an MTT and a STAP on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DeployingASTAPNextToAnAATAndAnMTTEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("aat"), scn.GetDSCard("mtt"));

        B10Table.darkDeploys(scn, scn.GetDSCard("stap"), site, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingASecondAATInsteadOfASTAPDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("aat"), scn.GetDSCard("mtt"));

        B10Table.darkDeploys(scn, scn.GetDSCard("aat2"), site, 8);

        awards.AssertNobodyEarned(ID);
    }
}
