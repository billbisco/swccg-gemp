package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Paid Very Well By Jabba (paid-very-well-by-jabba), People, 3 points, Light Side.
 * Catalog wording: "You have Geezum at the Audience Chamber and 2 or more other Snivvians on table."
 * <p>
 * Geezum (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Snivvian (Jabba's Palace); the second Snivvian is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Geezum makes your other Snivvians forfeit +2 there.
 */
public class Achievement_paid_very_well_by_jabba_Tests {
    private static final String ID = "paid-very-well-by-jabba";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "6_015");     // Geezum (Jabba's Palace)
                    put("member1", "6_041");    // Snivvian (Jabba's Palace)
                    put("member2", "6_041");
                    put("wrong", "1_028");      // Rebel Trooper: not a Snivvian
                }},
                new HashMap<>());
    }

    @Test
    public void PaidVeryWellByJabbaCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Paid Very Well By Jabba", row.name());
        assertEquals("You have Geezum at the Audience Chamber and 2 or more other Snivvians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondSnivvianDeployedWhileGeezumIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Snivvian deploys for 2: Geezum at the Audience Chamber, 2 other Snivvians on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GeezumAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Geezum is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneSnivvianAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Geezum has only 1 other Snivvian with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
