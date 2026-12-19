package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Imperial Admiralty (imperial-admiralty), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more admirals on table at once."
 * Admiral Motti (1_164) and Admiral Ozzel (3_82) are at Tatooine: Marketplace; Dark deploys Admiral Chiraneau (9_97)
 * there: 3 admirals.
 * Near miss: Dark deploys Captain Piett (3_85) instead, who is not an admiral: 2 admirals.
 */
public class Achievement_imperial_admiralty_Tests {
    private static final String ID = "imperial-admiralty";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of(),
                Map.of("motti", "1_164", "ozzel", "3_82", "chiraneau", "9_97", "captainPiett", "3_85"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"), scn.GetDSCard("ozzel"));
        return scn;
    }

    @Test
    public void DeployingAThirdAdmiralEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploys(scn, scn.GetDSCard("chiraneau"), scn.GetDSStartingLocation(), 3);

        assertTrue(scn.CardsAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("chiraneau")));
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ACaptainAsTheThirdOfficerEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploys(scn, scn.GetDSCard("captainPiett"), scn.GetDSStartingLocation(), 3);

        assertTrue(scn.CardsAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("captainPiett")));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ImperialAdmiraltyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Imperial Admiralty", row.name());
        assertEquals("You have 3 or more admirals on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }
}
