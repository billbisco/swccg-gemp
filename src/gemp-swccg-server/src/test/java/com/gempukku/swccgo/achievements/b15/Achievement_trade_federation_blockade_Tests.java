package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Trade Federation Blockade (trade-federation-blockade), Ships and places, 3 points, Dark Side.
 * Catalog wording: "You win a battle at a system in which all your participating starships have the Trade Federation icon."
 * At Naboo (12_78) Dark's Trade Federation Battleship (12_184, power 6) and Droid Starfighter (12_181, power 3, -1 without a
 * droid control ship) battle Light's X-wing (1_146, power 3) and win; both have the Trade Federation icon.
 * Near miss: a TIE Fighter (1_304, no Trade Federation icon) battles beside them.
 */
public class Achievement_trade_federation_blockade_Tests {
    private static final String ID = "trade-federation-blockade";

    private static VirtualTableScenario ready(boolean tie) {
        var scn = B15Harness.scenario(Map.of("naboo", "12_78", "xwing", "1_146"),
                Map.of("battleship", "12_184", "droid", "12_181", "tie", "1_304"));
        scn.StartGame();
        var naboo = scn.GetLSCard("naboo");
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, scn.GetLSCard("xwing"), scn.GetDSCard("battleship"), scn.GetDSCard("droid"));
        if (tie)
            scn.MoveCardsToLocation(naboo, scn.GetDSCard("tie"));
        return scn;
    }

    @Test
    public void AnAllTradeFederationFleetWinningEarnsItForDarkOnly() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 6 + 2 = 8 against 3: Light owes 5.
        B15Harness.darkWinsBattle(scn, scn.GetLSCard("naboo"), 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ATieFighterAmongThemEarnsNothing() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // 6 + 2 + 1 = 9 against 3: Light owes 6.
        B15Harness.darkWinsBattle(scn, scn.GetLSCard("naboo"), 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TradeFederationBlockadeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Trade Federation Blockade", row.name());
        assertEquals("You win a battle at a system in which all your participating starships have the Trade Federation icon.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
