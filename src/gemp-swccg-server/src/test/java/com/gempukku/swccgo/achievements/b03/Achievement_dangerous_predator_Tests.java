package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Dangerous Predator (dangerous-predator), People, 3 points, Light Side.
 * Catalog wording: "You have Dice Ibegon at the Audience Chamber and 2 or more other Florn Lamproids on table."
 * <p>
 * Dice Ibegon (Premiere) waits at Jabba's Palace: Audience Chamber with one Florn Lamproid (Jabba's Palace); the second Florn Lamproid is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Florn Lamproids are power and forfeit +2 while Dice Ibegon is at the Audience Chamber.
 */
public class Achievement_dangerous_predator_Tests {
    private static final String ID = "dangerous-predator";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("leader", "1_007");     // Dice Ibegon (Premiere)
                    put("member1", "6_013");    // Florn Lamproid (Jabba's Palace)
                    put("member2", "6_013");
                    put("wrong", "1_028");      // Rebel Trooper: not a Florn Lamproid
                }},
                new HashMap<>());
    }

    @Test
    public void DangerousPredatorCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Dangerous Predator", row.name());
        assertEquals("You have Dice Ibegon at the Audience Chamber and 2 or more other Florn Lamproids on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SecondFlornLamproidDeployedWhileDiceIbegonIsAtTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Florn Lamproid deploys for 3: Dice Ibegon at the Audience Chamber, 2 other Florn Lamproids on table.
        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), B03Table.marketplace(scn), 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DiceIbegonAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Dice Ibegon is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetLSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("member1"));

        B03Table.lightDeploys(scn, scn.GetLSCard("member2"), chamber, 3);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneFlornLamproidAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("leader"), scn.GetLSCard("member1"));

        // Rebel Trooper deploys for 1: Dice Ibegon has only 1 other Florn Lamproid with them.
        B03Table.lightDeploys(scn, scn.GetLSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
