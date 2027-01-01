package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Deflected (deflected), Plays group, 1 point.
 * Catalog wording: "An opponent retargets your card."
 * <p>
 * Light retargets Dark's Physical Choke with I Have A Bad Feeling About This (see {@link Retarget}). The owner of
 * the retargeted card, Dark, earns it.
 */
public class Achievement_deflected_Tests {
    private static final String ID = "deflected";

    @Test
    public void DeflectedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Deflected", row.name());
        assertEquals("An opponent retargets your card.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightRetargetingDarksPhysicalChokeEarnsItForDarkOnly() {
        var scn = Retarget.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Retarget.lightRetargets(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LettingPhysicalChokeResolveDoesNotEarnIt() {
        var scn = Retarget.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        Retarget.lightLetsItResolve(scn);

        awards.AssertNobodyEarned(ID);
    }
}
