package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Revolution (revolution), Ships and places, 3 points, Generic.
 * Catalog wording: "You rotate a location with Revolution."
 * Revolution is a Light Side Effect, so only Light can earn it.
 */
public class Achievement_revolution_Tests {
    private static final String ID = "revolution";

    @Test
    public void RevolutionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Revolution", row.name());
        assertEquals("You rotate a location with Revolution.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RevolutionRotatingDarksTatooineEarnsItForLightOnly() {
        var scn = RevolutionHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        RevolutionHarness.lightDeploysRevolutionOn(scn, scn.GetDSCard("tatooine"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void RevolutionRotatingLightsOwnKesselAlsoEarnsIt() {
        var scn = RevolutionHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        RevolutionHarness.lightDeploysRevolutionOn(scn, scn.GetLSCard("kessel"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ALocationDeployedLaterIsNotRotatedAndEarnsNothingMore() {
        var scn = RevolutionHarness.ready();
        var awards = AchievementRecorder.attach(scn);
        RevolutionHarness.lightDeploysRevolutionOn(scn, scn.GetDSCard("tatooine"));
        var dantooine = scn.GetLSCard("dantooine");

        scn.DSPass();
        scn.LSDeployLocation(dantooine);
        scn.PassAllResponses();

        assertEquals(Zone.LOCATIONS, dantooine.getZone());
        assertFalse(dantooine.isInverted());
        awards.AssertEarned(scn.LS, ID);
    }
}
