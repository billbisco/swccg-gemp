package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Lead Jizz Wailer (lead-jizz-wailer), People, 3 points, Light Side.
 * Catalog wording: "You have Droopy McCool at the Audience Chamber and 2 or more other Kitonaks on table."
 * <p>
 * Droopy McCool (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Kitonak (Jabba's Palace); the second Kitonak is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Droopy McCool makes your other Kitonaks forfeit +2 there.
 */
public class Achievement_lead_jizz_wailer_Tests {
    private static final String ID = "lead-jizz-wailer";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "6_011");     // Droopy McCool (Jabba's Palace)
                    put("member1", "6_023");    // Kitonak (Jabba's Palace)
                    put("member2", "6_023");
                    put("wrong", "1_028");      // Rebel Trooper: not a Kitonak
                }},
                new HashMap<>());
    }

    @Test
    public void LeadJizzWailerCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lead Jizz Wailer", row.name());
        assertEquals("You have Droopy McCool at the Audience Chamber and 2 or more other Kitonaks on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondKitonakDeployedWhileDroopyMcCoolIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Kitonak deploys for 2: Droopy McCool at the Audience Chamber, 2 other Kitonaks on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DroopyMcCoolAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Droopy McCool is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneKitonakAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Droopy McCool has only 1 other Kitonak with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
