package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Lucky (lucky), Plays group, 3 points.
 * Catalog wording: "You win a hand of sabacc."
 * <p>
 * The winner of a sabacc hand inside a Star Wars CCG game earns it (Jabba's Palace Sabacc, Light with Han).
 * Bill: the Sabacc game-mode tables count too; that mode deals hands with the same engine sabacc (PlaySabaccEffect).
 */
public class Achievement_lucky_Tests {
    private static final String ID = "lucky";

    @Test
    public void LuckyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lucky", row.name());
        assertEquals("You win a hand of sabacc.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightWinningSevenToThreeEarnsItForLightOnly() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        SabaccHarness.lightWinsSevenToThree(scn);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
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
