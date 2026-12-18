package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Where Is The Rebel Base? (where-is-the-rebel-base), Objectives group, 5 points, Dark Side.
 * Catalog wording: "You probe an opponent's Hidden Base system."
 * <p>
 * Played by {@link HiddenBase}: the 'Hidden Base' is Alderaan. Probing it places Systems Will Slip Through Your
 * Fingers out of play. Its inverse row is I'm Sure Skywalker Is With Them.
 */
public class Achievement_where_is_the_rebel_base_Tests {
    private static final String ID = "where-is-the-rebel-base";

    @Test
    public void WhereIsTheRebelBaseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Where Is The Rebel Base?", row.name());
        assertEquals("You probe an opponent's Hidden Base system.", row.description());
        assertEquals(5, row.points());
        assertEquals("Objectives", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ProbingAlderaanTheHiddenBaseEarnsItForDarkOnly() {
        var scn = HiddenBase.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        HiddenBase.flip(scn);

        HiddenBase.probe(scn, "alderaan");

        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("objective").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    /** Kessel is not the 'Hidden Base': the probe card stays beneath Kessel and the objective stays. */
    @Test
    public void ProbingAnotherSystemDoesNotEarnIt() {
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
