package com.gempukku.swccgo.achievements.b16;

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
 * Second Shot (second-shot), Plays, 3 points, Generic.
 * Catalog wording: "You cancel and redraw your starship weapon destiny with Concentrate All Fire or Fighter Cover, and that
 * weapon hits."
 * Light: Concentrate All Fire (9_3) on table; an A-wing (9_62, maneuver 5) fires its A-wing Cannon (9_86) at a TIE Fighter
 * (1_304, defense value 3) at Kashyyyk (2_64). Hit if destiny + 5 > 6. Destiny 0 misses, Light cancels and redraws, the
 * redraw is 2: 7 > 6, hit. Dark: Fighter Cover (9_93) on table; a TIE Fighter fires its SFS L-s7.2 TIE Cannon (9_181) at an
 * X-wing (1_146, defense value 4) at Tatooine (1_289). Hit if destiny > 4. Destiny 0, redraw 5: hit.
 * Near miss: Light redraws and the redraw is 0 again: miss.
 * Hook: Concentrate All Fire and Fighter Cover report the card fact weapon-destiny-redrawn; the hit must come in the same
 * weapon firing.
 */
public class Achievement_second_shot_Tests {
    private static final String ID = "second-shot";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("kashyyyk", "2_64", "awing", "9_62", "cannon", "9_86", "caf", "9_3", "xwing", "1_146"),
                Map.of("tatooine", "1_289", "tie", "1_304", "tie2", "1_304", "tieCannon", "9_181", "fighterCover", "9_93"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("awing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("awing"), scn.GetLSCard("cannon"));
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie2"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("tie2"), scn.GetDSCard("tieCannon"));
        return scn;
    }

    /** Light battles at Kashyyyk, fires the A-wing Cannon, draws 0, cancels it with Concentrate All Fire and redraws {@code redraw}. */
    private static void lightFiresAndRedraws(VirtualTableScenario scn, int redraw) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("caf"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
        scn.PrepareLSDestiny(redraw);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
        scn.DSPass();
        scn.LSExpectDecision("for weapon destiny");
        scn.LSUseCardAction(scn.GetLSCard("caf"), "Cancel destiny and cause re-draw");
        scn.PassAllResponsesUntil("Choose weapons segment action");
    }

    @Test
    public void LightRedrawingIntoAHitEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Redraw 2 + maneuver 5 = 7 > twice the TIE's defense value 3: hit.
        lightFiresAndRedraws(scn, 2);

        assertTrue(scn.GetDSCard("tie").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkRedrawingIntoAHitEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fighterCover"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassBattleStartResponses();
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("tieCannon"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSExpectDecision("DESTINY_DRAWN");
        scn.LSPass();
        scn.DSExpectDecision("for weapon destiny");
        scn.DSUseCardAction(scn.GetDSCard("fighterCover"), "Cancel destiny and cause re-draw");
        scn.PassAllResponsesUntil("Choose weapons segment action");

        // Redraw 5 > the X-wing's defense value 4: hit.
        assertTrue(scn.GetLSCard("xwing").isHit());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RedrawingIntoAnotherMissEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Redraw 0 + maneuver 5 = 5, not more than 6: miss.
        lightFiresAndRedraws(scn, 0);

        assertFalse(scn.GetDSCard("tie").isHit());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SecondShotCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Second Shot", row.name());
        assertEquals("You cancel and redraw your starship weapon destiny with Concentrate All Fire or Fighter Cover, and that weapon hits.", row.description());
        assertEquals(3, row.points());
        assertEquals("Starfighters", row.group());
        assertEquals("Generic", row.side());
    }
}
