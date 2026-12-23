package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.common.Phase;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Jabba's Majordomo (jabbas-majordomo), Jabba's Palace, 3 points, Dark Side.
 * Catalog wording: "Your alien deploys for free or for 0 Force to the location where your Jabba is."
 * <p>
 * Redefined by Bill 23 Dec 2026 (was Bib Fortuna or an alien leader deployed with Jabba). Free and 0 Force are
 * different in the engine: "for free" skips the deploy cost; 0 Force is a cost reduced to 0. Both count.
 * <ul>
 *   <li>0 Force: Jabba (Special Edition, 7_182: "Your aliens are deploy -1 to same location") and Scum And Villainy
 *   (6_149: "your aliens and starships deploy -1", while all your ability is from aliens) at Jabba's Palace: Audience
 *   Chamber take a Rodian (deploy 2) to 0.</li>
 *   <li>For free: Emergency Deployment (1_244) deploys a revealed Rodian "anywhere (for free)" to Jabba's site.</li>
 * </ul>
 */
public class Achievement_jabbas_majordomo_Tests {
    private static final String ID = "jabbas-majordomo";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("jabba", "7_182");      // Jabba (Special Edition): your aliens deploy -1 to same location
                    put("scum", "6_149");       // Scum And Villainy
                    put("chamber", "6_162");    // Jabba's Palace: Audience Chamber
                    put("rodian", "2_104");     // Rodian, deploy 2
                    put("emergency", "1_244");  // Emergency Deployment
                    put("mosEisley", "1_295");  // Tatooine: Mos Eisley
                }});
    }

    /** Jabba and Scum And Villainy (deployed on it) at the Audience Chamber. */
    private static VirtualTableScenario jabbasCourt() {
        var scn = table();
        scn.StartGame();
        var chamber = scn.GetDSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("jabba"));
        scn.AttachCardsTo(chamber, scn.GetDSCard("scum"));
        return scn;
    }

    @Test
    public void JabbasMajordomoCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Jabba's Majordomo", row.name());
        assertEquals("Your alien deploys for free or for 0 Force to the location where your Jabba is.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void RodianDeployedForZeroForceWithJabbaAndScumAndVillainyEarnsItForDarkOnly() {
        var scn = jabbasCourt();
        var awards = AchievementRecorder.attach(scn);
        var chamber = scn.GetDSCard("chamber");
        var rodian = scn.GetDSCard("rodian");
        int start = scn.GetDSForcePileCount();

        B25Table.darkDeploys(scn, rodian, chamber, 4);

        assertEquals(chamber, rodian.getAtLocation());
        // Dark activates 3 in its activate phase plus the 4 cheated, and uses none: the Rodian cost 0.
        assertEquals(start + 7, scn.GetDSForcePileCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RodianCostingOneForceWithJabbaAloneDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jabba"));
        var rodian = scn.GetDSCard("rodian");
        int start = scn.GetDSForcePileCount();

        // Jabba's -1 alone: the Rodian still costs 1.
        B25Table.darkDeploys(scn, rodian, marketplace, 4);

        // 3 activated plus 4 cheated, 1 used.
        assertEquals(start + 6, scn.GetDSForcePileCount());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RodianDeployedForZeroForceAwayFromJabbaDoesNotEarnIt() {
        var scn = jabbasCourt();
        var awards = AchievementRecorder.attach(scn);
        var mosEisley = scn.GetDSCard("mosEisley");
        scn.MoveLocationToTable(mosEisley);
        var rodian = scn.GetDSCard("rodian");

        // Scum And Villainy's -1 only (Jabba is not there): the Rodian costs 1 at Mos Eisley.
        B25Table.darkDeploys(scn, rodian, mosEisley, 4);

        assertEquals(mosEisley, rodian.getAtLocation());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RodianDeployedForFreeByEmergencyDeploymentToJabbasSiteEarnsIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        var rodian = scn.GetDSCard("rodian");
        var emergency = scn.GetDSCard("emergency");
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jabba"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(emergency);

        // Luke and Han (power 7) battle Jabba (power 2): more than double, so Emergency Deployment may be played.
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.MoveCardsToTopOfOwnReserveDeck(rodian);
        scn.LSInitiateBattle(marketplace);
        assertTrue(scn.DSCardPlayAvailable(emergency));
        scn.DSPlayCard(emergency);
        scn.PassAllResponses();
        scn.DSDecided(1);
        if (scn.DSDecisionAvailable("Top card") || scn.DSDecisionAvailable("Reserve Deck"))
            scn.DSPass();
        if (scn.LSDecisionAvailable("Top card") || scn.LSDecisionAvailable("Reserve Deck"))
            scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("Choose card to deploy"));
        scn.DSDecided(scn.DSGetCardChoices().get(0));
        if (scn.DSDecisionAvailable("Choose where") || scn.DSHasCardChoiceAvailable(marketplace))
            scn.DSChooseCard(marketplace);
        scn.PassAllResponses();

        assertEquals(marketplace, rodian.getAtLocation());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
