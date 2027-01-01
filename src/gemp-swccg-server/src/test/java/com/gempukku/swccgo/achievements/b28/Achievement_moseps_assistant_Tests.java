package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Mosep's Assistant (moseps-assistant), People, 3 points, Dark Side.
 * Catalog wording: "You Force drain at a Jabba's Palace site while your Gailid is at the Audience Chamber."
 * <p>
 * Gailid (Jabba's Palace): "While at Audience Chamber, adds 1 to your Force drains at Jabba's Palace sites." Jabba's
 * Palace: Audience Chamber (Dark) has 1 Light Side icon.
 */
public class Achievement_moseps_assistant_Tests {
    private static final String ID = "moseps-assistant";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                    put("cavern", "6_82");      // Jabba's Palace: Entrance Cavern (Light)
                }},
                new HashMap<>() {{
                    put("chamber", "6_162");    // Jabba's Palace: Audience Chamber (Dark)
                    put("gailid", "6_104");
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    private static void darkDrains(VirtualTableScenario scn, PhysicalCardImpl site, int amount) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetLSLostPileCount());
    }

    @Test
    public void MosepsAssistantCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mosep's Assistant", row.name());
        assertEquals("You Force drain at a Jabba's Palace site while your Gailid is at the Audience Chamber.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void DrainAtTheAudienceChamberWithGailidThereEarnsItForDarkOnly() {
        var scn = table();
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("gailid"));

        // 1 Light Side icon + 1 from Gailid = 2.
        darkDrains(scn, chamber, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DrainAtTheAudienceChamberWithGailidAtTheEntranceCavernDoesNotEarnIt() {
        var scn = table();
        var chamber = scn.GetDSCard("chamber");
        var cavern = scn.GetLSCard("cavern");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(cavern, scn.GetDSCard("gailid"));

        // 1 Light Side icon; Gailid is away from the Audience Chamber.
        darkDrains(scn, chamber, 1);

        awards.AssertNobodyEarned(ID);
    }
}
