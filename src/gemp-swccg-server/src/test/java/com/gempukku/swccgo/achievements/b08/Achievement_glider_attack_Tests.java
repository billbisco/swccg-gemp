package com.gempukku.swccgo.achievements.b08;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Glider Attack (glider-attack), Battle, 3 points, Light Side.
 * Catalog wording: "Your Ewok Glider hits a character or creature."
 * <p>
 * Ewok Glider (8_82): "May add 1 driver (must be an Ewok). Once per turn, when in battle, may target a character or
 * creature present. Draw destiny. Target hit if destiny -1 > defense value." Driven by an Ewok Tribesman (8_13),
 * with a second Ewok Tribesman beside it, at Endor: Great Forest (8_74) against a Biker Scout Trooper (8_92,
 * defense value 1).
 */
public class Achievement_glider_attack_Tests {
    private static final String ID = "glider-attack";

    @Test
    public void GliderAttackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Glider Attack", row.name());
        assertEquals("Your Ewok Glider hits a character or creature.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void DroppingRocksOnTheBikerScoutEarnsItForLightOnly() {
        var scn = scenario();
        var awards = setUp(scn);

        // Destiny 3 - 1 = 2 > defense value 1.
        lightDropsRocks(scn, 3);

        assertTrue(scn.GetDSCard("biker").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DestinyTwoEarnsNothing() {
        var scn = scenario();
        var awards = setUp(scn);

        // Destiny 2 - 1 = 1, not more than defense value 1.
        lightDropsRocks(scn, 2);

        assertFalse(scn.GetDSCard("biker").isHit());
        awards.AssertNobodyEarned(ID);
    }

    private static AchievementRecorder setUp(VirtualTableScenario scn) {
        scn.StartGame();
        var forest = scn.GetLSCard("forest");
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, scn.GetLSCard("glider"), scn.GetLSCard("ewok2"), scn.GetDSCard("biker"));
        scn.BoardAsPilot(scn.GetLSCard("glider"), scn.GetLSCard("ewok1"));
        return AchievementRecorder.attach(scn);
    }

    private static void lightDropsRocks(VirtualTableScenario scn, int destiny) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("forest"));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("glider"), "Drop rocks");
        scn.LSChooseCard(scn.GetDSCard("biker"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("forest"), scn.GetDSCard("biker").getAtLocation());
    }

    private static VirtualTableScenario scenario() {
        return GroundWar.table(
                new HashMap<>() {{
                    put("forest", "8_74");
                    put("glider", "8_82");
                    put("ewok1", "8_13");
                    put("ewok2", "8_13");
                }},
                new HashMap<>() {{
                    put("biker", "8_92");
                }});
    }
}
