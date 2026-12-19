package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Rebel Courier (rebel-courier), People, 3 points, Light Side.
 * Catalog wording: "You have Tanus Spijek at the Audience Chamber and 2 or more other Elom on table."
 * <p>
 * Tanus Spijek (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Elom (Jabba's Palace); the second Elom is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Tanus Spijek makes your other Elom power and forfeit +1 there.
 */
public class Achievement_rebel_courier_Tests {
    private static final String ID = "rebel-courier";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "6_043");     // Tanus Spijek (Jabba's Palace)
                    put("member1", "6_012");    // Elom (Jabba's Palace)
                    put("member2", "6_012");
                    put("wrong", "1_028");      // Rebel Trooper: not a Elom
                }},
                new HashMap<>());
    }

    @Test
    public void RebelCourierCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Rebel Courier", row.name());
        assertEquals("You have Tanus Spijek at the Audience Chamber and 2 or more other Elom on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondElomDeployedWhileTanusSpijekIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Elom deploys for 3: Tanus Spijek at the Audience Chamber, 2 other Elom on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TanusSpijekAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Tanus Spijek is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneElomAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Tanus Spijek has only 1 other Elom with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
