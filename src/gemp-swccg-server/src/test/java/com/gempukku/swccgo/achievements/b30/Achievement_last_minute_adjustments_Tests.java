package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Last-Minute Adjustments (last-minute-adjustments), Ships and places, 3 points, Generic.
 * Catalog wording: "You exchange your top race destiny with Tatooine: Podracer Bay, then win the Podrace."
 * <p>
 * Tatooine: Podracer Bay (11_045): "If you control, once per turn may exchange your top race destiny with top card of
 * Lost Pile." The races are in {@link PodraceTable}.
 */
public class Achievement_last_minute_adjustments_Tests {
    private static final String ID = "last-minute-adjustments";

    @Test
    public void LastMinuteAdjustmentsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Last-Minute Adjustments", row.name());
        assertEquals("You exchange your top race destiny with Tatooine: Podracer Bay, then win the Podrace.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightExchangingAtTheBayThenWinningEarnsItForLightOnly() {
        var scn = PodraceTable.ready(true);
        var awards = AchievementRecorder.attach(scn);

        // 7 + 7, a 7 exchanged for a 7, then 6 + 5 = 25.
        PodraceTable.lightRacesTo25(scn, true);
        awards.AssertNobodyEarned(ID);
        PodraceTable.lightWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkExchangingAtTheBayThenWinningEarnsItForDarkOnly() {
        var scn = PodraceTable.ready(false);
        var awards = AchievementRecorder.attach(scn);

        // (7 + 3), the 7 exchanged for a 7, then (7 + 3) + (6 + 3) = 29.
        PodraceTable.darkExchangesAndRacesTo29(scn);
        PodraceTable.darkWinsInDarksMovePhase(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningWithoutAnExchangeDoesNotEarnIt() {
        var scn = PodraceTable.ready(true);
        var awards = AchievementRecorder.attach(scn);

        PodraceTable.lightRacesTo25(scn, false);
        PodraceTable.lightWinsInDarksMovePhase(scn);

        awards.AssertNobodyEarned(ID);
    }
}
