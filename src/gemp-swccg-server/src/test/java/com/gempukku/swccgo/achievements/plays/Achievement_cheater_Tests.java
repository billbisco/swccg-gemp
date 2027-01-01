package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Cheater (cheater), Plays group, 3 points.
 * Catalog wording: "You win sabacc after your Lando adds 1 to or subtracts 1 from your total."
 * <p>
 * Lando Calrissian plays Jabba's Palace Sabacc for Light ("When playing Sabacc, may add 1 to or subtract 1 from your
 * total"). Dark passes the total window first, then Light uses Lando.
 */
public class Achievement_cheater_Tests {
    private static final String ID = "cheater";

    @Test
    public void CheaterCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cheater", row.name());
        assertEquals("You win sabacc after your Lando adds 1 to or subtracts 1 from your total.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LandoAddingOneAndLightWinningEarnsItForLightOnly() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        var lando = scn.GetLSCard("lando");
        var three = scn.GetLSDestiny(3);
        var one = scn.GetDSDestiny(1);
        SabaccHarness.deal(scn, lando, three, scn.GetLSDestiny(4), one, scn.GetDSDestiny(2));
        scn.DSPass();
        scn.LSUseCardAction(lando, "Add 1");
        scn.PassAllResponsesUntil("Choose card to be lost");
        // 3 + 4 + 1 = 8 against 1 + 2 = 3.
        assertEquals(8, scn.GetLSSabaccTotal());
        SabaccHarness.lightCollects(scn, one, three);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LandoAddingOneAndLightLosingDoesNotEarnIt() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        var lando = scn.GetLSCard("lando");
        var one = scn.GetLSDestiny(1);
        SabaccHarness.deal(scn, lando, one, scn.GetLSDestiny(2), scn.GetDSDestiny(5), scn.GetDSDestiny(4));
        scn.DSPass();
        scn.LSUseCardAction(lando, "Add 1");
        scn.PassAllResponsesUntil("Choose card to be lost");
        // 1 + 2 + 1 = 4 against 5 + 4 = 9: Dark wins and picks one of Light's cards.
        assertEquals(4, scn.GetLSSabaccTotal());
        assertEquals(9, scn.GetDSSabaccTotal());
        scn.DSChooseCard(one);
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        scn.DSChooseCard(scn.GetDSDestiny(5));
        scn.PassAllResponsesUntil("Choose Activate action or Pass");

        awards.AssertEarned(scn.DS, "lucky");
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningWithHanAndNoLandoDoesNotEarnIt() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        SabaccHarness.lightWinsSevenToThree(scn);

        awards.AssertEarned(scn.LS, "lucky");
        awards.AssertNobodyEarned(ID);
    }
}
