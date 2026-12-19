package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Street-Corner Market (street-corner-market), People, 3 points, Dark Side.
 * Catalog wording: "Your Gragra makes an opponent use 2 Force or return their just-deployed card to hand."
 * <p>
 * Gragra (11_58, Tatooine): "Once per turn, may use 1 Force to target opponent's card with ability just deployed to
 * same site. Opponent must use 2 Force or return target to hand." Hook: Gragra reports the card fact gragra with the
 * target when the opponent chooses (or is made to return the card). Light deploys Luke Skywalker (1_19) to Gragra's
 * Tatooine: Marketplace. The near miss: Dark lets the deploy go.
 */
public class Achievement_street_corner_market_Tests {
    private static final String ID = "street-corner-market";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("gragra", "11_58");
                }});
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("gragra"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(8);
        scn.DSActivateForceCheat(3);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
        scn.DSExpectDecision("just deployed");
        return scn;
    }

    /** Dark uses Gragra on Luke; Light is asked to choose. */
    private static void gragraTargetsLuke(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("gragra"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose effect");
    }

    @Test
    public void StreetCornerMarketCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Street-Corner Market", row.name());
        assertEquals("Your Gragra makes an opponent use 2 Force or return their just-deployed card to hand.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void LightPayingTwoForceEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        gragraTargetsLuke(scn);
        int force = scn.GetLSForcePileCount();

        scn.LSChooseOption("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(scn.GetDSStartingLocation(), scn.GetLSCard("luke").getAtLocation());

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Luke Skywalker", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightReturningLukeToHandEarnsItForDark() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        gragraTargetsLuke(scn);

        scn.LSChooseOption("Return Luke Skywalker to hand");
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetLSCard("luke").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DarkLettingTheDeployGoEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(scn.GetDSStartingLocation(), scn.GetLSCard("luke").getAtLocation());

        awards.AssertNobodyEarned(ID);
    }
}
