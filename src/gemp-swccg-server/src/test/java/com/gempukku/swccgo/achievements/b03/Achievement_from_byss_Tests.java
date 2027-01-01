package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * From Byss (from-byss), People, 3 points, Dark Side.
 * Catalog wording: "You have Myo at the Audience Chamber and 2 or more other Abyssins on table."
 * <p>
 * Myo (Premiere) waits at Jabba's Palace: Audience Chamber with one Abyssin (Jabba's Palace); the second Abyssin is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). Abyssins are power +2 and forfeit +1 while Myo is at the Audience Chamber.
 */
public class Achievement_from_byss_Tests {
    private static final String ID = "from-byss";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("leader", "1_189");     // Myo (Premiere)
                    put("member1", "6_091");    // Abyssin (Jabba's Palace)
                    put("member2", "6_091");
                    put("wrong", "1_194");      // Stormtrooper: not a Abyssin
                }});
    }

    @Test
    public void FromByssCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("From Byss", row.name());
        assertEquals("You have Myo at the Audience Chamber and 2 or more other Abyssins on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondAbyssinDeployedWhileMyoIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Abyssin deploys for 2: Myo at the Audience Chamber, 2 other Abyssins on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), B03Table.marketplace(scn), 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MyoAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // Myo is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("member1"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), chamber, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneAbyssinAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: Myo has only 1 other Abyssin with them.
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
