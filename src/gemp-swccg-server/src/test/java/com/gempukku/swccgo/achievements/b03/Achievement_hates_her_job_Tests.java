package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Hates Her Job (hates-her-job), People, 3 points, Light Side.
 * Catalog wording: "You have Shasa Tiel at the Audience Chamber and 2 or more other Ishi Tibs on table."
 * <p>
 * Shasa Tiel (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Ishi Tib (Jabba's Palace); the second Ishi Tib is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Shasa Tiel makes your other Ishi Tibs power and forfeit +2 there.
 */
public class Achievement_hates_her_job_Tests {
    private static final String ID = "hates-her-job";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "6_039");     // Shasa Tiel (Jabba's Palace)
                    put("member1", "6_019");    // Ishi Tib (Jabba's Palace)
                    put("member2", "6_019");
                    put("wrong", "1_028");      // Rebel Trooper: not a Ishi Tib
                }},
                new HashMap<>());
    }

    @Test
    public void HatesHerJobCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Hates Her Job", row.name());
        assertEquals("You have Shasa Tiel at the Audience Chamber and 2 or more other Ishi Tibs on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondIshiTibDeployedWhileShasaTielIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Ishi Tib deploys for 2: Shasa Tiel at the Audience Chamber, 2 other Ishi Tibs on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ShasaTielAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Shasa Tiel is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneIshiTibAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Shasa Tiel has only 1 other Ishi Tib with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
