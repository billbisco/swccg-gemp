package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Stand Guard At The Entrance (stand-guard-at-the-entrance), People, 3 points, Dark Side.
 * Catalog wording: "You have Ortugg at the Audience Chamber and 2 or more other Gamorreans on table."
 * <p>
 * Ortugg (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Gamorrean Guard (Jabba's Palace); the second Gamorrean Guard is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Ortugg makes your other Gamorreans forfeit +2 there.
 */
public class Achievement_stand_guard_at_the_entrance_Tests {
    private static final String ID = "stand-guard-at-the-entrance";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("leader", "6_118");     // Ortugg (Jabba's Palace)
                    put("member1", "6_105");    // Gamorrean Guard (Jabba's Palace)
                    put("member2", "6_105");
                    put("wrong", "1_194");      // Stormtrooper: not a Gamorrean Guard
                }});
    }

    @Test
    public void StandGuardAtTheEntranceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Stand Guard At The Entrance", row.name());
        assertEquals("You have Ortugg at the Audience Chamber and 2 or more other Gamorreans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondGamorreanGuardDeployedWhileOrtuggIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Gamorrean Guard deploys for 4: Ortugg at the Audience Chamber, 2 other Gamorreans on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), B03Table.marketplace(scn), 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void OrtuggAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Ortugg is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("member1"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), chamber, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneGamorreanGuardAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: Ortugg has only 1 other Gamorrean Guard with them.
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
