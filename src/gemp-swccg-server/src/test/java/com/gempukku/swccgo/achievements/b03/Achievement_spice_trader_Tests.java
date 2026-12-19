package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Spice Trader (spice-trader), People, 3 points, Light Side.
 * Catalog wording: "You have Palejo Reshad at the Audience Chamber and 2 or more other Corellians on table."
 * <p>
 * Palejo Reshad (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Corellian (A New Hope); the second Corellian is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Palejo makes your Corellians power and forfeit +1 (+2 if non-unique) there.
 */
public class Achievement_spice_trader_Tests {
    private static final String ID = "spice-trader";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "6_031");     // Palejo Reshad (Jabba's Palace)
                    put("member1", "2_006");    // Corellian (A New Hope)
                    put("member2", "2_006");
                    put("wrong", "1_028");      // Rebel Trooper: not a Corellian
                }},
                new HashMap<>());
    }

    @Test
    public void SpiceTraderCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Spice Trader", row.name());
        assertEquals("You have Palejo Reshad at the Audience Chamber and 2 or more other Corellians on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondCorellianDeployedWhilePalejoReshadIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Corellian deploys for 1: Palejo Reshad at the Audience Chamber, 2 other Corellians on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void PalejoReshadAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Palejo Reshad is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneCorellianAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Palejo Reshad has only 1 other Corellian with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
