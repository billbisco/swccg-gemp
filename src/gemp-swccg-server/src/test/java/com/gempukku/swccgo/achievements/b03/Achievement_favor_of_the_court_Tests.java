package com.gempukku.swccgo.achievements.b03;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Favor Of The Court (favor-of-the-court), Jabba's Palace, 3 points, Generic.
 * Catalog wording: "You have 6 or more of your characters at the Audience Chamber."
 * <p>
 * Changed by Bill 21 Dec 2026: any 6 of your characters at the Audience Chamber (was 3 different group-boosting
 * leaders there, each with 1 of its group on table; some representatives aren't leaders), 3 points (was 5).
 * Light: 5 Rebel Troopers wait at Jabba's Palace: Audience Chamber; a 6th is deployed. Dark: 5 Stormtroopers wait
 * there; a 6th is deployed.
 */
public class Achievement_favor_of_the_court_Tests {
    private static final String ID = "favor-of-the-court";

    private static VirtualTableScenario table() {
        return B03Table.open(
                new HashMap<>() {{
                    put("rebel1", "1_028");     // Rebel Trooper
                    put("rebel2", "1_028");
                    put("rebel3", "1_028");
                    put("rebel4", "1_028");
                    put("rebel5", "1_028");
                    put("rebel6", "1_028");
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");   // Stormtrooper
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("trooper4", "1_194");
                    put("trooper5", "1_194");
                    put("trooper6", "1_194");
                }});
    }

    @Test
    public void FavorOfTheCourtCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Favor Of The Court", row.name());
        assertEquals("You have 6 or more of your characters at the Audience Chamber.", row.description());
        assertEquals(3, row.points());
        assertEquals("Jabba's Palace", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SixthLightCharacterDeployedToTheAudienceChamberEarnsItForLightOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"),
                scn.GetLSCard("rebel4"), scn.GetLSCard("rebel5"));
        awards.AssertNobodyEarned(ID);

        // Rebel Trooper deploys for 1: 6 of Light's characters at the Audience Chamber.
        B03Table.lightDeploys(scn, scn.GetLSCard("rebel6"), chamber, 1);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SixthDarkCharacterDeployedToTheAudienceChamberEarnsItForDarkOnly() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"),
                scn.GetDSCard("trooper4"), scn.GetDSCard("trooper5"));

        // Stormtrooper deploys for 1: 6 of Dark's characters at the Audience Chamber.
        B03Table.darkDeploys(scn, scn.GetDSCard("trooper6"), chamber, 1);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SixthCharacterDeployedToAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"),
                scn.GetLSCard("rebel4"), scn.GetLSCard("rebel5"));

        // The 6th Rebel Trooper goes to Tatooine: Marketplace: still 5 at the Audience Chamber.
        B03Table.lightDeploys(scn, scn.GetLSCard("rebel6"), B03Table.marketplace(scn), 1);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FiveCharactersAndAnOpponentsCharacterAtTheAudienceChamberDoNotEarnIt() {
        var scn = table();
        var chamber = B03Table.chamber(scn);
        B03Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        // 4 Rebel Troopers and a Stormtrooper already there.
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"),
                scn.GetLSCard("rebel4"), scn.GetDSCard("trooper1"));

        // The 5th Rebel Trooper: 6 characters there, but only 5 of them Light's.
        B03Table.lightDeploys(scn, scn.GetLSCard("rebel5"), chamber, 1);

        awards.AssertNobodyEarned(ID);
    }
}
