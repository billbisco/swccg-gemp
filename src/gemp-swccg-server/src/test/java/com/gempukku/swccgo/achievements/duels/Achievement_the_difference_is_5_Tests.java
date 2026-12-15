package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Difference Is 5 (the-difference-is-5), Duels and Lightsaber Combat, 5 points.
 * Catalog wording: "You win lightsaber combat by 5 or more, and the losing character is lost."
 */
public class Achievement_the_difference_is_5_Tests {
    private static final String ID = "the-difference-is-5";

    @Test
    public void TheDifferenceIs5CatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Difference Is 5", row.name());
        assertEquals("You win lightsaber combat by 5 or more, and the losing character is lost.", row.description());
        assertEquals(5, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void WinningByFiveAndLosingTheCharacterEarnsItForDarkSideOnly() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, maul, obi);
        // Dark draws 6 then 4 (10). Light draws 3 then 2 (5). Difference 5, so Light loses 2 from Reserve and Obi-Wan is lost.
        LightsaberHarness.stack(scn, 6, 4, 3, 2);

        LightsaberHarness.darkStarts(scn, objective, maul, obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.TOP_OF_LOST_PILE, obi.getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningByFiveAndLosingTheCharacterEarnsItForLightSideOnly() {
        var scn = LightsaberHarness.openTable();
        var vader = scn.GetDSCard("vader");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.lightReady(scn, vader, obi);
        // Light draws 6 then 4 (10). Dark draws 3 then 2 (5). Difference 5, so Dark loses 2 from Reserve and Vader is lost.
        LightsaberHarness.stack(scn, 3, 2, 6, 4);

        LightsaberHarness.lightStarts(scn, objective, obi, vader);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.TOP_OF_LOST_PILE, vader.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WinningByFourDoesNotEarnIt() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, maul, obi);
        // Dark draws 6 then 3 (9). Light draws 3 then 2 (5). Difference 4: Light loses 2 Force and Obi-Wan stays.
        LightsaberHarness.stack(scn, 6, 3, 3, 2);

        LightsaberHarness.darkStarts(scn, objective, maul, obi);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromForcePile();
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, obi.getZone());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningByFiveDoesNotEarnItWhenTheLoserSurvives() {
        var scn = LightsaberHarness.openTable();
        var vader = scn.GetDSCard("vader");
        var yoda = scn.GetLSCard("yoda");
        var tarfful = scn.GetLSCard("tarfful");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, vader, yoda, tarfful);
        // Dark draws 6 then 4 (10). Light draws 3 then 2 (5). Difference 5, but Tarfful returns Yoda to hand.
        LightsaberHarness.stack(scn, 6, 4, 3, 2);

        LightsaberHarness.darkStarts(scn, objective, vader, yoda);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.LSExpectDecision("About to lose");
        scn.LSUseCardAction(tarfful, "Return Yoda to hand");
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.HAND, yoda.getZone());

        awards.AssertNobodyEarned(ID);
    }
}
