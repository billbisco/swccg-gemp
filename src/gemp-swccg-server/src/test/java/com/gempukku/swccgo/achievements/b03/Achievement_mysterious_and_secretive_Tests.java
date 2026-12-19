package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Mysterious And Secretive (mysterious-and-secretive), People, 3 points, Light Side.
 * Catalog wording: "You have Saelt-Marae at the Audience Chamber and 2 or more other Yarkora on table."
 * <p>
 * Saelt-Marae (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Yarkora (Jabba's Palace); the second Yarkora is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Saelt-Marae makes your other Yarkora power and forfeit +2 there.
 */
public class Achievement_mysterious_and_secretive_Tests {
    private static final String ID = "mysterious-and-secretive";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "6_037");     // Saelt-Marae (Jabba's Palace)
                    put("member1", "6_046");    // Yarkora (Jabba's Palace)
                    put("member2", "6_046");
                    put("wrong", "1_028");      // Rebel Trooper: not a Yarkora
                }},
                new HashMap<>());
    }

    @Test
    public void MysteriousAndSecretiveCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Mysterious And Secretive", row.name());
        assertEquals("You have Saelt-Marae at the Audience Chamber and 2 or more other Yarkora on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondYarkoraDeployedWhileSaeltMaraeIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Yarkora deploys for 2: Saelt-Marae at the Audience Chamber, 2 other Yarkora on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SaeltMaraeAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Saelt-Marae is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneYarkoraAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Saelt-Marae has only 1 other Yarkora with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
