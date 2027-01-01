package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Regarded As Whiners (regarded-as-whiners), People, 3 points, Dark Side.
 * Catalog wording: "You have Pote Snitkin at the Audience Chamber and 2 or more other Skrillings on table."
 * <p>
 * Pote Snitkin (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Skrilling (Jabba's Palace); the second Skrilling is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Pote Snitkin makes your other Skrillings power +2 and forfeit +1 there.
 */
public class Achievement_regarded_as_whiners_Tests {
    private static final String ID = "regarded-as-whiners";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("leader", "6_119");     // Pote Snitkin (Jabba's Palace)
                    put("member1", "6_123");    // Skrilling (Jabba's Palace)
                    put("member2", "6_123");
                    put("wrong", "1_194");      // Stormtrooper: not a Skrilling
                }});
    }

    @Test
    public void RegardedAsWhinersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Regarded As Whiners", row.name());
        assertEquals("You have Pote Snitkin at the Audience Chamber and 2 or more other Skrillings on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondSkrillingDeployedWhilePoteSnitkinIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Skrilling deploys for 2: Pote Snitkin at the Audience Chamber, 2 other Skrillings on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PoteSnitkinAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Pote Snitkin is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("member1"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneSkrillingAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: Pote Snitkin has only 1 other Skrilling with them.
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
