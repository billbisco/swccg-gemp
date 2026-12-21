package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Success Of Bossk (the-success-of-bossk), Species, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more Trandoshans on table."
 * <p>
 * Changed by Bill 21 Dec 2026: any 3 Trandoshans anywhere on table, Bossk counting as one (was Bossk at the Audience
 * Chamber and 2 other Trandoshans). Section Species (no named card or site needed any more).
 * Bossk (Dagobah) and Trandoshans (Jabba's Palace) at Tatooine: Marketplace; none needs the Audience Chamber.
 */
public class Achievement_the_success_of_bossk_Tests {
    private static final String ID = "the-success-of-bossk";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("leader", "4_092");     // Bossk (Dagobah)
                    put("member1", "6_126");    // Trandoshan (Jabba's Palace)
                    put("member2", "6_126");
                    put("member3", "6_126");
                    put("wrong", "1_194");      // Stormtrooper: not a Trandoshan
                }});
    }

    @Test
    public void TheSuccessOfBosskCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Success Of Bossk", row.name());
        assertEquals("You have 3 or more Trandoshans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ThirdTrandoshanDeployedWithBosskAwayFromTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = B03Table.marketplace(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Trandoshan deploys for 3: Bossk and 2 Trandoshans on table, none at the Audience Chamber.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), marketplace, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeTrandoshansWithoutBosskEarnItForDarkOnly() {
        var scn = table();
        var marketplace = B03Table.marketplace(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("member1"), scn.GetDSCard("member2"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member3"), marketplace, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BosskOneTrandoshanAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = B03Table.marketplace(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: only 2 Trandoshans on table (Bossk and one other).
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), marketplace, 1);

        awards.AssertNobodyEarned(ID);
    }
}
