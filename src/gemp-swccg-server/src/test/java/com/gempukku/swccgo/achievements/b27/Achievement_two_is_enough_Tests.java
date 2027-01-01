package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Two Is Enough (two-is-enough), Characters, 1 point, Light Side.
 * Catalog wording: "You deploy your Freon Drevan to a site."
 * <p>
 * Changed by Bill 21 Dec 2026 (it was "You draw 2 battle destiny in a battle at a site in which your Freon Drevan
 * takes part", 3 points). Freon Drevan (12_5, Coruscant) deploys from hand to Dark's Tatooine: Marketplace; the near
 * miss deploys a Rebel Trooper (1_28) there instead.
 */
public class Achievement_two_is_enough_Tests {
    private static final String ID = "two-is-enough";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("freon", "12_5");
                    put("rebel", "1_28");
                }},
                new HashMap<>());
        scn.StartGame();
        return scn;
    }

    @Test
    public void TwoIsEnoughCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Two Is Enough", row.name());
        assertEquals("You deploy your Freon Drevan to a site.", row.description());
        assertEquals(1, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DeployingFreonDrevanToASiteEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        B27Table.lightDeploys(scn, scn.GetLSCard("freon"), scn.GetDSStartingLocation(), 4);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Tatooine: Marketplace", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingAnotherCharacterEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        B27Table.lightDeploys(scn, scn.GetLSCard("rebel"), scn.GetDSStartingLocation(), 4);

        awards.AssertNobodyEarned(ID);
    }
}
