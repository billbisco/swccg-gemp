package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Don't Get Technical With Me (dont-get-technical-with-me), Plays, 3 points, Light Side.
 * Catalog wording: "You play Artoo, I Have A Bad Feeling About This so an opponent draws no battle destiny, while your R2-D2 and C-3PO are in the battle together."
 * R2-D2 (2_14), C-3PO (1_5) and Luke Skywalker (1_19) battle Darth Vader (1_168) at Light's site. Light plays Artoo, I
 * Have A Bad Feeling About This (6_60) for its last option: Dark draws no battle destiny.
 * Near miss: C-3PO is not in the battle, so that option is not offered.
 */
public class Achievement_dont_get_technical_with_me_Tests {
    private static final String ID = "dont-get-technical-with-me";

    private static VirtualTableScenario ready(boolean threepio) {
        var scn = B29Harness.scenario(Map.of("artoo", "2_14", "threepio", "1_5", "luke", "1_19", "badFeeling", "6_60"),
                Map.of("vader", "1_168"));
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("artoo"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (threepio)
            scn.MoveCardsToLocation(site, scn.GetLSCard("threepio"));
        scn.MoveCardsToLSHand(scn.GetLSCard("badFeeling"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OpponentDrawingNoBattleDestinyEarnsItForLightOnly() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);
        // Vader (ability 6) would draw 1 battle destiny.
        assertEquals(1, scn.GetDSBattleDestinyCount());

        scn.LSPlayCard(scn.GetLSCard("badFeeling"), "Make opponent draw no battle destiny");
        scn.PassAllResponses();

        // The most Dark may now draw is 0.
        assertEquals(0, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, true, false));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WithoutThreepioInTheBattleNothingIsEarned() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("badFeeling"), "Make opponent draw no battle destiny"));
        assertEquals(1, scn.GetDSBattleDestinyCount());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DontGetTechnicalWithMeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Don't Get Technical With Me", row.name());
        assertEquals("You play Artoo, I Have A Bad Feeling About This so an opponent draws no battle destiny, while your R2-D2 and C-3PO are in the battle together.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }
}
