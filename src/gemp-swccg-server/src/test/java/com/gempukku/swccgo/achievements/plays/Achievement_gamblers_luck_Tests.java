package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Gambler's Luck (gamblers-luck), Plays group, 5 points.
 * Catalog wording: "You win with perfect sabacc."
 * <p>
 * Perfect sabacc is an opening two-card total of exactly 11 with no wild or clone card. The winner earns it.
 */
public class Achievement_gamblers_luck_Tests {
    private static final String ID = "gamblers-luck";

    @Test
    public void GamblersLuckCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gambler's Luck", row.name());
        assertEquals("You win with perfect sabacc.", row.description());
        assertEquals(5, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    /** Light's first two cards are 4 + 7 = 11, a perfect sabacc: it wins at once, double (two of Dark's cards lost). */
    private static void lightWinsWithPerfectSabacc(com.gempukku.swccgo.framework.VirtualTableScenario scn) {
        var dark1 = scn.GetDSDestiny(1);
        var four = scn.GetLSDestiny(4);
        scn.MoveCardsToTopOfLSReserveDeck(four, scn.GetLSDestiny(7));
        scn.MoveCardsToTopOfDSReserveDeck(dark1, scn.GetDSDestiny(2));
        scn.LSPlayCard(scn.GetLSCard("sabacc"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponsesUntil("Choose next card to lose");
        assertEquals(11, scn.GetLSSabaccTotal());
        scn.LSChooseCard(dark1);
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        scn.LSChooseCard(four);
        scn.PassAllResponsesUntil("Choose Activate action or Pass");
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void APerfectSabaccEarnsItForLightOnly() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        lightWinsWithPerfectSabacc(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void WinningWithSevenIsNotPerfect() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        SabaccHarness.lightWinsSevenToThree(scn);

        awards.AssertNobodyEarned(ID);
    }
}
