package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Gun Runners (gun-runners), People, 3 points, Dark Side.
 * Catalog wording: "You have Ephant Mon at the Audience Chamber and 2 or more other Chevins on table."
 * <p>
 * Ephant Mon (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Chevin (Jabba's Palace); the second Chevin is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Chevins are power +2 and forfeit +1 while Ephant Mon is at the Audience Chamber.
 */
public class Achievement_gun_runners_Tests {
    private static final String ID = "gun-runners";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("leader", "6_101");     // Ephant Mon (Jabba's Palace)
                    put("member1", "6_099");    // Chevin (Jabba's Palace)
                    put("member2", "6_099");
                    put("wrong", "1_194");      // Stormtrooper: not a Chevin
                }});
    }

    @Test
    public void GunRunnersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Gun Runners", row.name());
        assertEquals("You have Ephant Mon at the Audience Chamber and 2 or more other Chevins on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondChevinDeployedWhileEphantMonIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Chevin deploys for 3: Ephant Mon at the Audience Chamber, 2 other Chevins on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), B03Table.marketplace(scn), 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EphantMonAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Ephant Mon is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("member1"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneChevinAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: Ephant Mon has only 1 other Chevin with them.
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
