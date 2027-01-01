package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Bad Luck (bad-luck), Plays group, 1 point.
 * Catalog wording: "You lose a hand of sabacc."
 * <p>
 * The loser of a sabacc hand earns it. Light wins 7 to 3, so Dark lost the hand.
 */
public class Achievement_bad_luck_Tests {
    private static final String ID = "bad-luck";

    @Test
    public void BadLuckCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bad Luck", row.name());
        assertEquals("You lose a hand of sabacc.", row.description());
        assertEquals(1, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightWinningSevenToThreeEarnsItForDarkOnly() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        SabaccHarness.lightWinsSevenToThree(scn);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATiedHandEarnsItForNobody() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        // 3 + 4 against 2 + 5: 7 each, two cards each, a tie, so nobody wins or loses.
        SabaccHarness.deal(scn, scn.GetLSCard("han"), scn.GetLSDestiny(3), scn.GetLSDestiny(4), scn.GetDSDestiny(2), scn.GetDSDestiny(5));
        // Each player puts its own two cards back in its Used Pile.
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        assertEquals(7, scn.GetLSSabaccTotal());
        assertEquals(7, scn.GetDSSabaccTotal());
        scn.DSChooseCard(scn.GetDSDestiny(2));
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        scn.LSChooseCard(scn.GetLSDestiny(3));
        scn.PassAllResponsesUntil("Choose Activate action or Pass");

        awards.AssertNobodyEarned(ID);
    }
}
