package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * An Entire Legion (an-entire-legion), People, 3 points, Generic.
 * Catalog wording: "You have 6 or more troopers on table."
 * <p>
 * Five troopers wait on table; a sixth is deployed. Light: Rebel Troopers (non-unique) at Cloud City: Chasm Walkway.
 * Dark: Stormtroopers (non-unique) at Tatooine: Marketplace.
 */
public class Achievement_an_entire_legion_Tests {
    private static final String ID = "an-entire-legion";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    for (int i = 1; i <= 6; i++)
                        put("rebel" + i, "1_28");      // Rebel Trooper
                }},
                new HashMap<>() {{
                    for (int i = 1; i <= 6; i++)
                        put("trooper" + i, "1_194");   // Stormtrooper
                    put("eg6", "1_175");               // EG-6: a droid, no trooper
                }});
    }

    @Test
    public void AnEntireLegionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("An Entire Legion", row.name());
        assertEquals("You have 6 or more troopers on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SixthRebelTrooperDeployedEarnsItForLightOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"),
                scn.GetLSCard("rebel4"), scn.GetLSCard("rebel5"));

        B06Table.lightDeploys(scn, scn.GetLSCard("rebel6"), walkway, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SixthStormtrooperDeployedEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"),
                scn.GetDSCard("trooper4"), scn.GetDSCard("trooper5"));

        B06Table.darkDeploys(scn, scn.GetDSCard("trooper6"), marketplace, 2);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FiveStormtroopersAndADroidDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"), scn.GetDSCard("trooper3"),
                scn.GetDSCard("trooper4"), scn.GetDSCard("trooper5"));

        B06Table.darkDeploys(scn, scn.GetDSCard("eg6"), marketplace, 2);

        awards.AssertNobodyEarned(ID);
    }
}
