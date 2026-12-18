package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * She's Got It Where It Counts (shes-got-it-where-it-counts), Ships and places, 3 points, Light Side.
 * Catalog wording: "You deploy Special Modifications on your Millennium Falcon."
 * The Millennium Falcon (1_143), piloted by Han Solo (1_11), and an X-wing (1_146) are at Kashyyyk. Light deploys
 * Special Modifications (1_65) from hand on the Falcon. Near miss: Light deploys it on the X-wing.
 */
public class Achievement_shes_got_it_where_it_counts_Tests {
    private static final String ID = "shes-got-it-where-it-counts";

    private static VirtualTableScenario ready() {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "falcon", "1_143", "han", "1_11", "xwing", "1_146", "mods", "1_65"),
                Map.of());
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("falcon"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("mods"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        return scn;
    }

    /** Light deploys Special Modifications from hand on {@code target}. */
    private static void deployModsOn(VirtualTableScenario scn, String target) {
        var mods = scn.GetLSCard("mods");
        scn.LSDeployCard(mods);
        scn.LSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(target), mods));
    }

    @Test
    public void ShesGotItWhereItCountsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("She's Got It Where It Counts", row.name());
        assertEquals("You deploy Special Modifications on your Millennium Falcon.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SpecialModificationsOnTheFalconEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        deployModsOn(scn, "falcon");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SpecialModificationsOnAnXwingEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        deployModsOn(scn, "xwing");

        awards.AssertNobodyEarned(ID);
    }
}
