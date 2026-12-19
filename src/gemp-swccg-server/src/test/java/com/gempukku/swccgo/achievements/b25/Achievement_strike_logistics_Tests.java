package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Strike Logistics (strike-logistics), People, 3 points, Light Side.
 * Catalog wording: "Your Major Panno lets you activate 4 additional Force in one turn."
 * <p>
 * Major Panno (Death Star II), a scout: "While at a system or an exterior battleground site, allows you to activate up
 * to 2 additional Force for each related exterior battleground site you occupy with a scout (limit 4 additional
 * Force)." Endor: Dense Forest, Great Forest and Hidden Forest Trail are exterior battleground sites of Endor. Panno
 * stands at the Dense Forest; GEMP counts the other related sites (not Panno's own), so Dresselian Commandos (scouts)
 * occupy the Great Forest and the Hidden Forest Trail.
 */
public class Achievement_strike_logistics_Tests {
    private static final String ID = "strike-logistics";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("panno", "9_27");       // Major Panno
                    put("commando1", "8_9");    // Dresselian Commando, scout
                    put("commando2", "8_9");    // Dresselian Commando, scout
                    put("dense", "8_72");       // Endor: Dense Forest
                    put("great", "8_74");       // Endor: Great Forest
                    put("trail", "8_75");       // Endor: Hidden Forest Trail
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    @Test
    public void StrikeLogisticsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Strike Logistics", row.name());
        assertEquals("Your Major Panno lets you activate 4 additional Force in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light's activate phase: Panno's action activates {@code amount} more Force. */
    private static void pannoActivates(VirtualTableScenario scn, int amount) {
        scn.SkipToLSTurn();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("panno"), "Activate Force");
        scn.LSExpectDecision("Choose amount of Force to activate");
        scn.LSDecided(amount);
        scn.PassAllResponses();
        assertEquals(force + amount, scn.GetLSForcePileCount());
    }

    @Test
    public void TwoOccupiedEndorSitesLetPannoActivateFourAndEarnItForLightOnly() {
        var scn = table();
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var trail = scn.GetLSCard("trail");
        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        scn.MoveLocationToTable(trail);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(dense, scn.GetLSCard("panno"));
        scn.MoveCardsToLocation(great, scn.GetLSCard("commando1"));
        scn.MoveCardsToLocation(trail, scn.GetLSCard("commando2"));

        // 2 related sites occupied with a scout: 2 x 2 = 4 additional Force.
        pannoActivates(scn, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void OneOccupiedSiteLetsPannoActivateOnlyTwoAndDoesNotEarnIt() {
        var scn = table();
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");
        var trail = scn.GetLSCard("trail");
        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        scn.MoveLocationToTable(trail);
        var awards = AchievementRecorder.attach(scn);
        // The second Commando stands with Panno: only the Great Forest counts, 2 additional Force.
        scn.MoveCardsToLocation(dense, scn.GetLSCard("panno"), scn.GetLSCard("commando2"));
        scn.MoveCardsToLocation(great, scn.GetLSCard("commando1"));

        pannoActivates(scn, 2);

        awards.AssertNobodyEarned(ID);
    }
}
