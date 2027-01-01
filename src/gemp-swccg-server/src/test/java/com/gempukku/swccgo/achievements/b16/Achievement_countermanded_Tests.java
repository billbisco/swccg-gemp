package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Countermanded (countermanded), Plays, 3 points, Generic.
 * Catalog wording: "Your Admiral's Order replaces an opponent's Admiral's Order."
 * Only one Admiral's Order can be on table: deploying one places the other in its owner's Used Pile.
 * Dark's Battle Deployment (9_92) replaces Light's Combined Fleet Action (9_2), and the other way round.
 * Near miss: Dark's Battle Deployment replaces Dark's own Fighter Cover (9_93).
 * Both sides occupy the battleground system Tatooine (1_289), as an Admiral's Order requires.
 */
public class Achievement_countermanded_Tests {
    private static final String ID = "countermanded";

    private static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.of("cfa", "9_2", "xwing", "1_146"),
                Map.of("deployment", "9_92", "fighterCover", "9_93", "tatooine", "1_289", "tie", "1_304"));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        return scn;
    }

    @Test
    public void BattleDeploymentReplacingCombinedFleetActionEarnsItForDarkOnly() {
        var scn = ready();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cfa"));
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploysOnTable(scn, scn.GetDSCard("deployment"));

        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("cfa").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CombinedFleetActionReplacingBattleDeploymentEarnsItForLightOnly() {
        var scn = ready();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("deployment"));
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.lightDeploysOnTable(scn, scn.GetLSCard("cfa"));

        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("deployment").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ReplacingYourOwnOrderEarnsNothing() {
        var scn = ready();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fighterCover"));
        var awards = AchievementRecorder.attach(scn);

        OrdersHarness.darkDeploysOnTable(scn, scn.GetDSCard("deployment"));

        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("fighterCover").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void CountermandedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Countermanded", row.name());
        assertEquals("Your Admiral's Order replaces an opponent's Admiral's Order.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }
}
