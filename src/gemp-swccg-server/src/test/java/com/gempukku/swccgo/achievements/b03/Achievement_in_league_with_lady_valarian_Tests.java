package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * In League With Lady Valarian (in-league-with-lady-valarian), People, 3 points, Dark Side.
 * Catalog wording: "You have J'Quille at the Audience Chamber and 2 or more other Whiphids on table."
 * <p>
 * J'Quille (Jabba's Palace) waits at Jabba's Palace: Audience Chamber with one Whiphid (Jabba's Palace); the second Whiphid is deployed to
 * Tatooine: Marketplace ("on table" means anywhere). J'Quille makes your other Whiphids forfeit +2 there.
 */
public class Achievement_in_league_with_lady_valarian_Tests {
    private static final String ID = "in-league-with-lady-valarian";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("leader", "6_110");     // J'Quille (Jabba's Palace)
                    put("member1", "6_134");    // Whiphid (Jabba's Palace)
                    put("member2", "6_134");
                    put("wrong", "1_194");      // Stormtrooper: not a Whiphid
                }});
    }

    @Test
    public void InLeagueWithLadyValarianCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("In League With Lady Valarian", row.name());
        assertEquals("You have J'Quille at the Audience Chamber and 2 or more other Whiphids on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SecondWhiphidDeployedWhileJQuilleIsAtTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));
        awards.AssertNobodyEarned(ID);

        // Whiphid deploys for 4: J'Quille at the Audience Chamber, 2 other Whiphids on table.
        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), B03Table.marketplace(scn), 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void JQuilleAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // J'Quille is at Tatooine: Marketplace, not the Audience Chamber.
        scn.MoveCardsToLocation(B03Table.marketplace(scn), scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("member1"));

        B03Table.darkDeploys(scn, scn.GetDSCard("member2"), chamber, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneWhiphidAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("leader"), scn.GetDSCard("member1"));

        // Stormtrooper deploys for 1: J'Quille has only 1 other Whiphid with them.
        B03Table.darkDeploys(scn, scn.GetDSCard("wrong"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }
}
