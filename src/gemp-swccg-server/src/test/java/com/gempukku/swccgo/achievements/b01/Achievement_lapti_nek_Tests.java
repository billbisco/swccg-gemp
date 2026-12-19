package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Lapti Nek (lapti-nek), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more musicians at the same site."
 * <p>
 * Two musicians wait at a site; the third is deployed there. Light: Kitonaks (Jabba's Palace) at Cloud City: Chasm
 * Walkway. Dark: Tech Mo'r, Lyn Me and Rappertunie at Tatooine: Marketplace.
 */
public class Achievement_lapti_nek_Tests {
    private static final String ID = "lapti-nek";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("kitonak1", "6_023");
                    put("kitonak2", "6_023");
                    put("kitonak3", "6_023");
                    put("rebel", "1_028");      // Rebel Trooper: not a musician
                }},
                new HashMap<>() {{
                    put("techmor", "2_105");
                    put("lynme", "7_188");
                    put("rappertunie", "7_198");
                }});
    }

    @Test
    public void LaptiNekCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lapti Nek", row.name());
        assertEquals("You have 3 or more musicians at the same site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdKitonakDeployedToTheBandEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"));

        // Kitonak deploys for 2.
        B01Table.lightDeploys(scn, scn.GetLSCard("kitonak3"), site, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkMusicianDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("techmor"), scn.GetDSCard("lynme"));

        // Rappertunie deploys for 2.
        B01Table.darkDeploys(scn, scn.GetDSCard("rappertunie"), site, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoMusiciansAnOpponentsMusicianAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Light has 2 musicians there; Tech Mo'r is Dark's, and the Rebel Trooper is no musician.
        scn.MoveCardsToLocation(site, scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"), scn.GetDSCard("techmor"));

        B01Table.lightDeploys(scn, scn.GetLSCard("rebel"), site, 1);

        awards.AssertNobodyEarned(ID);
    }
}
