package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Raid Instigator (raid-instigator), People, 3 points, Dark Side.
 * Catalog wording: "You have Taym Dren-garen at the Audience Chamber and 2 or more Tusken Raiders on table."
 * <p>
 * Taym Dren-garen (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Tusken Raider (Premiere); the second Tusken Raider is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Taym makes your Tusken Raiders power = 3 and forfeit +2 there; Taym is no Tusken Raider.
 */
public class Achievement_raid_instigator_Tests {
    private static final String ID = "raid-instigator";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("leader", "6_124");     // Taym Dren-garen (Jabba's Palace)
                    put("member1", "1_196");    // Tusken Raider (Premiere)
                    put("member2", "1_196");
                    put("wrong", "1_194");      // Stormtrooper: not a Tusken Raider
                }});
    }

    @Test
    public void RaidInstigatorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Raid Instigator", row.name());
        assertEquals("You have Taym Dren-garen at the Audience Chamber and 2 or more Tusken Raiders on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondTuskenRaiderDeployedWhileTaymDrenGarenIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Tusken Raider deploys for 2: Taym Dren-garen at the Audience Chamber, 2 Tusken Raiders on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TaymDrenGarenAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Taym Dren-garen is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("member1"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneTuskenRaiderAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: Taym Dren-garen has only 1 Tusken Raider with them.
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
