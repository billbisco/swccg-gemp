package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * We Are Brave, Your Highness (we-are-brave-your-highness), People, 3 points, Light Side.
 * Catalog wording: "You have 3 or more Royal Naboo Security characters on Naboo."
 * <p>
 * Two Royal Naboo Security Officers wait at Naboo: Theed Palace Throne Room; Light deploys Officer Perosei (also Royal
 * Naboo Security) there, or, for the near miss, to Cloud City: Chasm Walkway.
 */
public class Achievement_we_are_brave_your_highness_Tests {
    private static final String ID = "we-are-brave-your-highness";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("throne", "12_083");    // Naboo: Theed Palace Throne Room (Light)
                    put("officer1", "14_030");  // Royal Naboo Security Officer
                    put("officer2", "14_030");
                    put("perosei", "14_022");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void WeAreBraveYourHighnessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We Are Brave, Your Highness", row.name());
        assertEquals("You have 3 or more Royal Naboo Security characters on Naboo.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void AThirdRoyalNabooSecurityCharacterOnNabooEarnsItForLightOnly() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("officer1"), scn.GetLSCard("officer2"));

        // 2 Officers + Perosei = 3 Royal Naboo Security on Naboo.
        B02Table.lightDeploys(scn, scn.GetLSCard("perosei"), throne, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TheThirdOneOffNabooDoesNotEarnIt() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("officer1"), scn.GetLSCard("officer2"));

        // Perosei goes to Cloud City: only 2 Royal Naboo Security on Naboo.
        B02Table.lightDeploys(scn, scn.GetLSCard("perosei"), walkway, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ARebelTrooperAsTheThirdCharacterOnNabooDoesNotEarnIt() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("officer1"), scn.GetLSCard("officer2"));

        // 3 characters on Naboo, but the Rebel Trooper is not Royal Naboo Security.
        B02Table.lightDeploys(scn, scn.GetLSCard("rebel"), throne, 6);

        awards.AssertNobodyEarned(ID);
    }
}
