package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Juri Juice (juri-juice), People, 3 points, Light Side.
 * Catalog wording: "You have Kabe at the Audience Chamber and 2 or more other Chadra-Fans on table."
 * <p>
 * Kabe (Premiere) waits at Jabba's Palace: Audience Chamber with one Chadra-Fan (Jabba's Palace); the second Chadra-Fan is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Chadra-Fans are power and forfeit +2 while Kabe is at the Audience Chamber.
 */
public class Achievement_juri_juice_Tests {
    private static final String ID = "juri-juice";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "1_014");     // Kabe (Premiere)
                    put("member1", "6_009");    // Chadra-Fan (Jabba's Palace)
                    put("member2", "6_009");
                    put("wrong", "1_028");      // Rebel Trooper: not a Chadra-Fan
                }},
                new HashMap<>());
    }

    @Test
    public void JuriJuiceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Juri Juice", row.name());
        assertEquals("You have Kabe at the Audience Chamber and 2 or more other Chadra-Fans on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondChadraFanDeployedWhileKabeIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Chadra-Fan deploys for 2: Kabe at the Audience Chamber, 2 other Chadra-Fans on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void KabeAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Kabe is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneChadraFanAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Kabe has only 1 other Chadra-Fan with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
