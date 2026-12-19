package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Gambler's Folly (gamblers-folly), Plays group, 1 point.
 * Catalog wording: "You lose to perfect sabacc."
 * <p>
 * The player who loses to a perfect sabacc earns it. Light opens with 4 + 7 = 11, so Dark earns it.
 */
public class Achievement_gamblers_folly_Tests {
    private static final String ID = "gamblers-folly";

    @Test
    public void GamblersFollyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gambler's Folly", row.name());
        assertEquals("You lose to perfect sabacc.", row.description());
        assertEquals(1, row.points());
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
    public void APerfectSabaccEarnsItForDarkOnly() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        lightWinsWithPerfectSabacc(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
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
