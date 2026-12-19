package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Smuggler's Shortcut (smugglers-shortcut), Plays, 1 point, Light Side.
 * Catalog wording: "Your smuggler makes a regular move with landspeed during your control phase through No Questions Asked."
 * Setup in {@link SmugglerHarness}. In Light's control phase, No Questions Asked (10_14) moves Han Solo from Tatooine: Mos
 * Eisley to the adjacent Tatooine: Docking Bay 94.
 * Near miss: Han makes the same move in Light's move phase, without No Questions Asked.
 * Hook: No Questions Asked reports the card fact no-questions-asked-move once the smuggler has moved.
 */
public class Achievement_smugglers_shortcut_Tests {
    private static final String ID = "smugglers-shortcut";

    @Test
    public void HanMovingThroughNoQuestionsAskedEarnsItForLightOnly() {
        var scn = SmugglerHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.LSUseCardAction(scn.GetLSCard("questions"), "Move smuggler");
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.LSChooseCard(scn.GetLSCard("db94"));
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(scn.GetLSCard("db94"), scn.GetLSCard("han")));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheSameMoveInTheMovePhaseEarnsNothing() {
        var scn = SmugglerHarness.ready();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(3);
        scn.LSMoveCard(scn.GetLSCard("han"), scn.GetLSCard("db94"));
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(scn.GetLSCard("db94"), scn.GetLSCard("han")));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SmugglersShortcutCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Smuggler's Shortcut", row.name());
        assertEquals("Your smuggler makes a regular move with landspeed during your control phase through No Questions Asked.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Light Side", row.side());
    }
}
