package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Willrow Hood (willrow-hood), People, 3 points, Generic.
 * Catalog wording: "You Force drain at a Bespin cloud sector while your Tibanna Gas Miner is at a Cloud City site."
 * <p>
 * Tibanna Gas Miner (Cloud City, either side): "When at a site, adds 1 to your Force drains at related cloud sectors."
 * A Cloud Car (permanent pilot) controls Bespin: Cloud City, a cloud sector of Bespin with 2 of the other side's icons.
 * The miner waits at Cloud City: Chasm Walkway (or, for the near miss, Tatooine: Marketplace).
 */
public class Achievement_willrow_hood_Tests {
    private static final String ID = "willrow-hood";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("bespin", "5_76");      // Bespin (Light)
                    put("sector", "5_77");      // Bespin: Cloud City (Light): 2 Light Side icons
                    put("miner", "5_8");        // Tibanna Gas Miner (Light)
                    put("car", "5_88");         // Cloud Car (Light)
                }},
                new HashMap<>() {{
                    put("sector", "5_165");     // Bespin: Cloud City (Dark): 2 Dark Side icons
                    put("miner", "5_102");      // Tibanna Gas Miner (Dark)
                    put("car", "5_178");        // Cloud Car (Dark)
                }});
    }

    @Test
    public void WillrowHoodCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Willrow Hood", row.name());
        assertEquals("You Force drain at a Bespin cloud sector while your Tibanna Gas Miner is at a Cloud City site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDrainAtBespinCloudCityWithItsMinerAtTheChasmWalkwayEarnsItForLightOnly() {
        var scn = table();
        var sector = scn.GetDSCard("sector");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(sector);
        scn.MoveCardsToLocation(sector, scn.GetLSCard("car"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("miner"));

        // 2 Dark Side icons + 1 from the Tibanna Gas Miner = 3.
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(sector);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSLostPileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDrainAtBespinCloudCityWithItsMinerAtTheChasmWalkwayEarnsItForDarkOnly() {
        var scn = table();
        var sector = scn.GetLSCard("sector");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(sector);
        scn.MoveCardsToLocation(sector, scn.GetDSCard("car"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("miner"));

        // 2 Light Side icons + 1 from the Tibanna Gas Miner = 3.
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(sector);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarkDrainWithItsMinerAtTatooineDoesNotEarnIt() {
        var scn = table();
        var sector = scn.GetLSCard("sector");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(sector);
        scn.MoveCardsToLocation(sector, scn.GetDSCard("car"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("miner"));

        // 2 Light Side icons; a miner on Tatooine is not at a site related to Bespin's cloud sectors.
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(sector);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }
}
