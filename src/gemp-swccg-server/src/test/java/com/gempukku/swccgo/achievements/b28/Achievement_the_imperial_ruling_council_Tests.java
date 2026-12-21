package com.gempukku.swccgo.achievements.b28;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Imperial Ruling Council (the-imperial-ruling-council), Characters, 3 points, Dark Side.
 * Catalog wording: "You have the Emperor, Janus Greejatus and Sim Aloo at the same location."
 * <p>
 * <b>Retired</b> (21 Dec 2026): Bill dropped Vader from The Emperor's Council (the-emperors-council, "You have the
 * Emperor, Janus Greejatus and Sim Aloo on table at once."), which makes this row redundant. The catalog keeps it
 * flagged {@code "retired": true} so awards stored before then still show; these tests prove the moment now earns The
 * Emperor's Council and no longer earns this row.
 * <p>
 * Emperor (Reflections Gold) and Janus Greejatus (Death Star II) wait at Tatooine: Marketplace; Sim Aloo (Death Star II),
 * "Deploys -3 to Emperor's site", is deployed to them.
 */
public class Achievement_the_imperial_ruling_council_Tests {
    private static final String ID = "the-imperial-ruling-council";
    private static final String EMPERORS_COUNCIL = "the-emperors-council";

    private static VirtualTableScenario table() {
        return B28Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("emperor", "15_160");   // Emperor (Reflections Gold)
                    put("janus", "9_110");      // Janus Greejatus
                    put("sim", "9_120");        // Sim Aloo
                }});
    }

    @Test
    public void TheImperialRulingCouncilCatalogRowIsRetired() {
        var row = AchievementCatalog.allEntries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Imperial Ruling Council", row.name());
        assertEquals("You have the Emperor, Janus Greejatus and Sim Aloo at the same location.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
        assertTrue(row.retired());
        assertFalse(AchievementCatalog.ids().contains(ID));
    }

    @Test
    public void SimAlooDeployedToTheEmperorAndJanusNowEarnsOnlyTheEmperorsCouncil() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("emperor"), scn.GetDSCard("janus"));

        // Sim Aloo costs 6, 3 at the Emperor's site.
        B28Table.darkDeploys(scn, scn.GetDSCard("sim"), marketplace, 4);

        awards.AssertNobodyEarned(ID);
        awards.AssertEarned(scn.DS, EMPERORS_COUNCIL);
        awards.AssertNotEarned(scn.LS, EMPERORS_COUNCIL);
    }
}
