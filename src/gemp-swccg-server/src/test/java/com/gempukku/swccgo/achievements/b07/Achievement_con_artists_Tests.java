package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Con Artists (con-artists), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more thieves on table."
 * <p>
 * Two thieves are on table; the third is deployed. Light: three Chadra-Fans at Cloud City: Chasm Walkway. Dark:
 * Tonnika Sisters, Reegesk and 4-LOM at Tatooine: Marketplace.
 * Near miss: Light has 2 Chadra-Fans and deploys a Devaronian (a gambler, not a thief); Dark's Reegesk does not count for Light.
 */
public class Achievement_con_artists_Tests {
    private static final String ID = "con-artists";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("chadra1", "6_9");     // Chadra-Fan
                    put("chadra2", "6_9");
                    put("chadra3", "6_9");
                    put("dev", "6_10");     // Devaronian: a gambler
                }},
                new HashMap<>() {{
                    put("tonnika", "1_195");     // Tonnika Sisters
                    put("reegesk", "2_102");     // Reegesk
                    put("lom", "4_91");     // 4-LOM
                }});
    }

    @Test
    public void ConArtistsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Con Artists", row.name());
        assertEquals("You have 3 or more thieves on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdChadraFanDeployedEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("chadra1"), scn.GetLSCard("chadra2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("chadra3"), site, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkThiefDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("tonnika"), scn.GetDSCard("reegesk"));

        B07Table.darkDeploys(scn, scn.GetDSCard("lom"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoThievesAndAnOpponentsThiefDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("reegesk"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("chadra1"), scn.GetLSCard("chadra2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("dev"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
