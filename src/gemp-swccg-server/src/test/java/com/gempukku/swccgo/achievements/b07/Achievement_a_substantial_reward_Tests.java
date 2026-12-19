package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * A Substantial Reward (a-substantial-reward), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more bounty hunters on table."
 * <p>
 * Bossk and IG-88 wait at Tatooine: Marketplace; Dengar (all three Dagobah bounty hunters) is deployed there.
 * Near miss: the third card is Labria, an information broker and spy but no bounty hunter.
 */
public class Achievement_a_substantial_reward_Tests {
    private static final String ID = "a-substantial-reward";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("bossk", "4_92");     // Bossk
                    put("ig88", "4_101");     // IG-88
                    put("dengar", "4_100");     // Dengar
                    put("labria", "1_184");     // Labria: not a bounty hunter
                }});
    }

    @Test
    public void ASubstantialRewardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("A Substantial Reward", row.name());
        assertEquals("You have 3 or more bounty hunters on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdBountyHunterDeployedEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("bossk"), scn.GetDSCard("ig88"));

        B07Table.darkDeploys(scn, scn.GetDSCard("dengar"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoBountyHuntersAndLabriaDoNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("bossk"), scn.GetDSCard("ig88"));

        B07Table.darkDeploys(scn, scn.GetDSCard("labria"), site, 6);

        awards.AssertNobodyEarned(ID);
    }
}
