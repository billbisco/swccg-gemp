package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Canyon Ambush (canyon-ambush), Ships and places, 1 point, Generic.
 * Catalog wording: "You occupy Tatooine: Hutt Canyon with your Jawa (light side) or your Tusken Raider (dark side)."
 * <p>
 * Tatooine: Hutt Canyon (6_86; dark side: "If you occupy with a Tusken Raider, opponent may not draw battle destiny
 * here."; light side: the same with a Jawa). Dark deploys a Tusken Raider (1_196, "Deploys only on Tatooine"). Light
 * deploys a Jawa (12_9; "To deploy, requires 1 Force from each players' Force Pile").
 */
public class Achievement_canyon_ambush_Tests {
    private static final String ID = "canyon-ambush";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("canyon", "6_86");
                    put("jawa", "12_9");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tusken", "1_196");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("canyon"));
        return scn;
    }

    @Test
    public void CanyonAmbushCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Canyon Ambush", row.name());
        assertEquals("You occupy Tatooine: Hutt Canyon with your Jawa (light side) or your Tusken Raider (dark side).", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DeployingATuskenRaiderToHuttCanyonEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        B30Table.darkDeploys(scn, scn.GetDSCard("tusken"), scn.GetLSCard("canyon"), 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingAJawaToHuttCanyonEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var jawa = scn.GetLSCard("jawa");
        var canyon = scn.GetLSCard("canyon");
        scn.MoveCardsToLSHand(jawa);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.EnsureDSForcePile(2);

        // The Jawa takes 1 Force from each player's Force Pile.
        scn.LSDeployCard(jawa);
        scn.LSChooseCard(canyon);
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(canyon, jawa));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ARebelTrooperAtHuttCanyonDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        B30Table.lightDeploys(scn, scn.GetLSCard("rebel"), scn.GetLSCard("canyon"), 2);

        awards.AssertNobodyEarned(ID);
    }
}
