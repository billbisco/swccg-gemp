package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Turned Around (turned-around), Ships and places, 1 point, Generic.
 * Catalog wording: "Your location is rotated by Revolution."
 * The owner of the rotated location earns it, whoever deployed Revolution.
 */
public class Achievement_turned_around_Tests {
    private static final String ID = "turned-around";

    @Test
    public void TurnedAroundCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Turned Around", row.name());
        assertEquals("Your location is rotated by Revolution.", row.description());
        assertEquals(1, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarksTatooineRotatedEarnsItForDarkOnly() {
        var scn = RevolutionHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        RevolutionHarness.lightDeploysRevolutionOn(scn, scn.GetDSCard("tatooine"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightsKesselRotatedEarnsItForLightOnly() {
        var scn = RevolutionHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        RevolutionHarness.lightDeploysRevolutionOn(scn, scn.GetLSCard("kessel"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DeployingALocationNextToARotatedOneEarnsNothingMore() {
        var scn = RevolutionHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        RevolutionHarness.lightDeploysRevolutionOn(scn, scn.GetLSCard("kessel"));

        scn.DSPass();
        scn.LSDeployLocation(scn.GetLSCard("dantooine"));
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }
}
