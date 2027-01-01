package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Skiff Crew (skiff-crew), Species, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Weequay on table."
 * <p>
 * Changed by Bill 21 Dec 2026: anywhere on table (was at the same site).
 * Two Weequay Guards wait at Tatooine: Marketplace; Dark deploys a Weequay Hunter (or a Nikto).
 */
public class Achievement_skiff_crew_Tests {
    private static final String ID = "skiff-crew";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("guard1", "6_130");     // Weequay Guard (Jabba's Palace), deploys only on Tatooine
                    put("guard2", "6_130");
                    put("hunter", "6_131");     // Weequay Hunter (Jabba's Palace), deploys only on Tatooine
                    put("nikto", "6_115");     // Nikto (Jabba's Palace), deploys only to a Jabba's Palace site: not a Weequay
                }});
    }

    @Test
    public void SkiffCrewCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Skiff Crew", row.name());
        assertEquals("You have 3 or more Weequay on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdWeequayDeployedToTheSameSiteEarnsItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));
        awards.AssertNobodyEarned(ID);

        // The Weequay Hunter deploys for 4 to the Marketplace: 3 Weequay at one site.
        B04Table.darkDeploys(scn, scn.GetDSCard("hunter"), site, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThirdWeequayAtAnotherSiteStillEarnsItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));

        // The Weequay Hunter deploys to the Audience Chamber: 3 Weequay on table, at two sites.
        B04Table.darkDeploys(scn, scn.GetDSCard("hunter"), B04Table.chamber(scn), 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoWeequayAndANiktoDoNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));

        // A Nikto deploys to the Audience Chamber: only 2 Weequay on table.
        B04Table.darkDeploys(scn, scn.GetDSCard("nikto"), B04Table.chamber(scn), 3);

        awards.AssertNobodyEarned(ID);
    }
}
