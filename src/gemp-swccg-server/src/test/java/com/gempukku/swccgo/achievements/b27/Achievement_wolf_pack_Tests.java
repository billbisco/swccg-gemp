package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Wolf Pack (wolf-pack), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Shistavanen on table."
 * <p>
 * Shistavanen Wolfman (1_30, Premiere, restricted 3) is species Shistavanen; Lak Sivrak (209_8, Virtual) is too.
 * Two Wolfmen wait at Light's Cloud City: Chasm Walkway; the third is deployed from hand. The near miss deploys
 * Luke Skywalker (1_19, human) instead.
 */
public class Achievement_wolf_pack_Tests {
    private static final String ID = "wolf-pack";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("wolf1", "1_30");
                    put("wolf2", "1_30");
                    put("wolf3", "1_30");
                    put("lak", "209_8");
                    put("luke", "1_19");
                }},
                new HashMap<>());
        scn.StartGame();
        return scn;
    }

    private static void lightDeploys(VirtualTableScenario scn, String card) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, scn.GetLSCard(card).getAtLocation());
    }

    @Test
    public void WolfPackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wolf Pack", row.name());
        assertEquals("You have 3 or more Shistavanen on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DeployingTheThirdShistavanenWolfmanEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wolf1"), scn.GetLSCard("wolf2"));

        lightDeploys(scn, "wolf3");

        awards.AssertEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LakSivrakCountsAsTheThirdShistavanen() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wolf1"), scn.GetLSCard("wolf2"));

        lightDeploys(scn, "lak");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoShistavanenAndAHumanEarnNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wolf1"), scn.GetLSCard("wolf2"));

        lightDeploys(scn, "luke");

        awards.AssertNobodyEarned(ID);
    }
}
