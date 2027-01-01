package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Wild Card (wild-card), Plays group, 3 points.
 * Catalog wording: "You win sabacc with a clone card in your hand."
 * <p>
 * In Jabba's Palace Sabacc aliens are clone cards. Light holds the Shistavanen Wolfman and A-wing (destiny 3).
 * The clone copies the A-wing's 3 (3 + 3 = 6) and beats Dark's 1 + 2 = 3. Han is a smuggler, not a gambler, but the
 * engine still offers 4 as the clone's value; taking that is a fixed value, not a cloned card, so it doesn't count.
 */
public class Achievement_wild_card_Tests {
    private static final String ID = "wild-card";

    @Test
    public void WildCardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wild Card", row.name());
        assertEquals("You win sabacc with a clone card in your hand.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void WinningWithTheWolfmanCloningTheAWingEarnsItForLightOnly() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        var wolfman = scn.GetLSCard("wolfman");
        var aWing = scn.GetLSDestiny(3);
        dealWolfman(scn);
        scn.LSChooseNo();
        scn.LSChooseCard(aWing);
        scn.PassAllResponsesUntil("Choose card to be lost");
        // The Wolfman copies the A-wing: 3 + 3 = 6 against 1 + 2 = 3.
        assertEquals(6, scn.GetLSSabaccTotal());
        assertEquals(3, scn.GetDSSabaccTotal());
        SabaccHarness.lightCollects(scn, scn.GetDSDestiny(1), wolfman);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void UsingTheCloneAsAFourDoesNotEarnIt() {
        var scn = SabaccHarness.scenario();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SabaccHarness.setUp(scn);

        dealWolfman(scn);
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose card to be lost");
        // 4 + 3 = 7 against 3: Light still wins, but the Wolfman was valued 4, not cloned.
        assertEquals(7, scn.GetLSSabaccTotal());
        SabaccHarness.lightCollects(scn, scn.GetDSDestiny(1), scn.GetLSCard("wolfman"));

        awards.AssertEarned(scn.LS, "lucky");
        awards.AssertNobodyEarned(ID);
    }

    /** Light holds the Wolfman and the A-wing, Dark 1 and 2; Light is asked whether to use 4 as the clone's value. */
    private static void dealWolfman(VirtualTableScenario scn) {
        var wolfman = scn.GetLSCard("wolfman");
        SabaccHarness.deal(scn, scn.GetLSCard("han"), wolfman, scn.GetLSDestiny(3), scn.GetDSDestiny(1), scn.GetDSDestiny(2));
        scn.PassAllResponsesUntil("Choose card to set sabacc value");
        scn.LSChooseCard(wolfman);
        scn.LSExpectDecision("use 4 as the clone card value");
    }
}
