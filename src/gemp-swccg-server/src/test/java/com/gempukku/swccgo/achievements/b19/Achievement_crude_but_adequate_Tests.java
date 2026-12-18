package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Crude, But Adequate (crude-but-adequate), Ships and places group, 3 points, Generic.
 * Catalog wording: "You convert an opponent's location."
 * <p>
 * Dark deploys its Cloud City: Chasm Walkway (5_167) on top of Light's starting Chasm Walkway (5_79); Light deploys
 * its Tatooine: Marketplace (12_85) on top of Dark's starting Marketplace (12_176). Deploying a location that converts
 * nothing (Dark's Tatooine system) does not earn it.
 */
public class Achievement_crude_but_adequate_Tests {
    private static final String ID = "crude-but-adequate";

    private static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("marketplace", "12_85");
                }},
                new HashMap<>() {{
                    put("walkway", "5_167");
                    put("tatooine", "1_289");
                }});
    }

    @Test
    public void CrudeButAdequateCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Crude, But Adequate", row.name());
        assertEquals("You convert an opponent's location.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ConvertingLightsChasmWalkwayEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var walkway = scn.GetDSCard("walkway");
        scn.MoveCardsToDSHand(walkway);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(walkway);
        scn.PassAllResponses();

        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetLSStartingLocation().getZone());
        assertTrue(walkway.getZone().isInPlay());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("Cloud City: Chasm Walkway", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ConvertingDarksMarketplaceEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetLSCard("marketplace");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(marketplace);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);

        scn.LSDeployCard(marketplace);
        scn.PassAllResponses();

        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetDSStartingLocation().getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingANewLocationDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveCardsToDSHand(tatooine);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployLocation(tatooine);
        scn.PassAllResponses();

        assertTrue(tatooine.getZone().isInPlay());
        awards.AssertNobodyEarned(ID);
    }
}
