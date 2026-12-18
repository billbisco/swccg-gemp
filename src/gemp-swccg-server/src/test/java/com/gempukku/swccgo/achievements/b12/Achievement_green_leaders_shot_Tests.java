package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Green Leader's Shot (green-leaders-shot), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your A-wing Cannon hits a starfighter or squadron."
 * An A-wing (9_62) carrying an A-wing Cannon (9_86) battles a TIE Fighter (1_304) at Kashyyyk and fires the cannon at
 * it: the TIE is hit when the destiny plus the A-wing's maneuver is more than twice the TIE's defense value.
 * Near miss: the same shot with a destiny of 0 misses.
 */
public class Achievement_green_leaders_shot_Tests {
    private static final String ID = "green-leaders-shot";

    private static VirtualTableScenario ready() {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "awing", "9_62", "cannon", "9_86"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("awing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("awing"), scn.GetLSCard("cannon"));
        return scn;
    }

    /** Light battles at Kashyyyk and fires the cannon at the TIE, drawing a weapon destiny of {@code destiny}. */
    private static void fireAtTheTie(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    @Test
    public void GreenLeadersShotCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Green Leader's Shot", row.name());
        assertEquals("Your A-wing Cannon hits a starfighter or squadron.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TheCannonHittingTheTieEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 6 + the A-wing's maneuver is more than twice the TIE's defense value: hit.
        fireAtTheTie(scn, 6);

        assertTrue(scn.GetDSCard("tie").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheCannonMissingEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 0 + the A-wing's maneuver is not more than twice the TIE's defense value: missed.
        fireAtTheTie(scn, 0);

        assertFalse(scn.GetDSCard("tie").isHit());
        awards.AssertNobodyEarned(ID);
    }
}
