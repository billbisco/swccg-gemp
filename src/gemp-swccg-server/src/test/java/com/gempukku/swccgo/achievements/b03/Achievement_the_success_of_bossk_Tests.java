package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Success Of Bossk (the-success-of-bossk), People, 3 points, Dark Side.
 * Catalog wording: "You have Bossk at the Audience Chamber and 2 or more other Trandoshans on table."
 * <p>
 * Bossk (Dagobah) waits at Jabba's Palace: Audience Chamber with one Trandoshan (Jabba's Palace); the second Trandoshan is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Trandoshans are power and forfeit +1 while Bossk is at the Audience Chamber.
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
                    put("wrong", "1_194");      // Stormtrooper: not a Trandoshan
                }});
    }

    @Test
    public void TheSuccessOfBosskCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Success Of Bossk", row.name());
        assertEquals("You have Bossk at the Audience Chamber and 2 or more other Trandoshans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondTrandoshanDeployedWhileBosskIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Trandoshan deploys for 3: Bossk at the Audience Chamber, 2 other Trandoshans on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), B03Table.marketplace(scn), 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BosskAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Bossk is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("member1"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneTrandoshanAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: Bossk has only 1 other Trandoshan with them.
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
