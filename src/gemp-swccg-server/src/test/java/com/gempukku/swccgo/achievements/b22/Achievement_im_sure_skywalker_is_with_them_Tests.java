package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'm Sure Skywalker Is With Them (im-sure-skywalker-is-with-them), Objectives group, 1 point, Light Side.
 * Catalog wording: "An opponent probes your Hidden Base system."
 * <p>
 * Played by {@link HiddenBase}: the 'Hidden Base' is Alderaan. Probing it places Systems Will Slip Through Your
 * Fingers out of play. It is the inverse row of Where Is The Rebel Base?
 */
public class Achievement_im_sure_skywalker_is_with_them_Tests {
    private static final String ID = "im-sure-skywalker-is-with-them";

    @Test
    public void ImSureSkywalkerIsWithThemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm Sure Skywalker Is With Them", row.name());
        assertEquals("An opponent probes your Hidden Base system.", row.description());
        assertEquals(1, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DarkProbingAlderaanTheHiddenBaseEarnsItForLightOnly() {
        var scn = HiddenBase.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HiddenBase.flip(scn);

        HiddenBase.probe(scn, "alderaan");

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("objective").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** Kessel is not the 'Hidden Base': the probe card stays beneath Kessel and the objective stays. */
    @Test
    public void DarkProbingAnotherSystemDoesNotEarnIt() {
        var scn = HiddenBase.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HiddenBase.flip(scn);

        HiddenBase.probe(scn, "kessel");

        assertEquals(Zone.STACKED_FACE_DOWN, scn.GetDSFiller(1).getZone());
        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective").getZone());
        awards.AssertNobodyEarned(ID);
    }
}
