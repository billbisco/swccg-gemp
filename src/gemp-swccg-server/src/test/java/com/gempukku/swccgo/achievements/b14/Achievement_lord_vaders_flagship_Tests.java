package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.List;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Lord Vader's Flagship (lord-vaders-flagship), Ships and places, 5 points, Dark Side.
 * Catalog wording: "You deploy Flagship Operations on Executor."
 * Flagship Operations (9_125) deploys on the Executor (4_167) at Kashyyyk (2_64), with five Executor sites on table.
 * Near miss: it deploys on an Imperial-Class Star Destroyer (1_302) instead (its text allows any Star Destroyer).
 */
public class Achievement_lord_vaders_flagship_Tests {
    private static final String ID = "lord-vaders-flagship";

    /** Kashyyyk (2_64), Kessel (1_288) and five Executor sites are on table; the Executor (4_167) and an Imperial-Class Star Destroyer (1_302) are at Kashyyyk. */
    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64"),
                Map.of("kessel", "1_288", "executor", "4_167", "isd", "1_302", "flagshipOps", "9_125",
                        "dockingBay", "7_282", "comm", "4_159", "control", "4_160", "holotheatre", "4_161", "corridor", "4_162"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        for (String site : List.of("dockingBay", "comm", "control", "holotheatre", "corridor"))
            scn.MoveLocationToTable(scn.GetDSCard(site));
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("executor"), scn.GetDSCard("isd"));
        return scn;
    }

    @Test
    public void FlagshipOperationsOnTheExecutorEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        FleetHarness.darkDeploys(scn, scn.GetDSCard("flagshipOps"), scn.GetDSCard("executor"), 2);

        assertEquals(scn.GetDSCard("executor"), scn.GetDSCard("flagshipOps").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FlagshipOperationsOnAnotherStarDestroyerEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        FleetHarness.darkDeploys(scn, scn.GetDSCard("flagshipOps"), scn.GetDSCard("isd"), 2);

        assertEquals(scn.GetDSCard("isd"), scn.GetDSCard("flagshipOps").getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LordVadersFlagshipCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lord Vader's Flagship", row.name());
        assertEquals("You deploy Flagship Operations on Executor.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
