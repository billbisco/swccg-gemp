package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Mad About Me (mad-about-me), Species, 3 points, Generic.
 * Catalog wording: "You have 3 or more Bith on table."
 * <p>
 * Changed by Bill 21 Dec 2026: anywhere on table (was 3 at the same site).
 * Light: Figrin D'an and Doikk Na'ts wait at different sites; Nalan Cheel is deployed. Dark: Tech Mo'r and Lirin Car'n
 * wait; Barquin D'an is deployed (Lirin Car'n's 'cover charge' adds 1 Force per other musician present).
 */
public class Achievement_mad_about_me_Tests {
    private static final String ID = "mad-about-me";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("figrin", "1_009");
                    put("doikk", "2_007");
                    put("nalan", "2_013");
                    put("kitonak", "6_023");    // a musician, but no Bith
                }},
                new HashMap<>() {{
                    put("techmor", "2_105");
                    put("lirin", "2_094");
                    put("barquin", "7_166");
                }});
    }

    @Test
    public void MadAboutMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mad About Me", row.name());
        assertEquals("You have 3 or more Bith on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdBithDeployedWithTheOthersAtTwoSitesEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Figrin D'an at Cloud City: Chasm Walkway, Doikk Na'ts at Tatooine: Marketplace.
        scn.MoveCardsToLocation(site, scn.GetLSCard("figrin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("doikk"));
        awards.AssertNobodyEarned(ID);

        B01Table.lightDeploys(scn, scn.GetLSCard("nalan"), site, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkBithDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("techmor"), scn.GetDSCard("lirin"));

        // Barquin D'an deploys for 2, plus Lirin Car'n's cover charge.
        B01Table.darkDeploys(scn, scn.GetDSCard("barquin"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoBithAndAKitonakDoNotEarnIt() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("figrin"), scn.GetLSCard("doikk"));

        // A third musician, but a Kitonak.
        B01Table.lightDeploys(scn, scn.GetLSCard("kitonak"), site, 2);

        awards.AssertNobodyEarned(ID);
    }
}
