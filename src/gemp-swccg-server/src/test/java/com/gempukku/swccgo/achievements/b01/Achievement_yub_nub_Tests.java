package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Yub Nub (yub-nub), People, 3 points, Light Side.
 * Catalog wording: "You win a battle in which all your characters are Ewoks."
 * <p>
 * Ewok Spearmen battle a Stormtrooper at Endor: Dense Forest. Nobody draws battle destiny (the Spearmen's own draw is
 * declined), so power alone decides.
 */
public class Achievement_yub_nub_Tests {
    private static final String ID = "yub-nub";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("forest", "8_072");     // Endor: Dense Forest (Light)
                    put("spearman1", "8_012");
                    put("spearman2", "8_012");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void YubNubCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Yub Nub", row.name());
        assertEquals("You win a battle in which all your characters are Ewoks.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void TwoEwoksWinningABattleEarnItForLightOnly() {
        var scn = table();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("spearman1"), scn.GetLSCard("spearman2"), scn.GetDSCard("trooper"));
        // Spearman: power 1, +1 for each of Dense Forest's 2 Light Side icons. 3 + 3 = 6 against 1: Dark owes 5.
        assertEquals(3, scn.GetPower(scn.GetLSCard("spearman1")), 0.001);
        B01Table.lightBattlesAndWins(scn, forest, 5);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnEwokAndARebelTrooperWinningDoNotEarnIt() {
        var scn = table();
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("spearman1"), scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        // 3 + 1 = 4 against 1: Light wins, but the Rebel Trooper is no Ewok. Dark owes 3.
        B01Table.lightBattlesAndWins(scn, forest, 3);

        awards.AssertNobodyEarned(ID);
    }
}
