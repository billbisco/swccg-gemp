package com.gempukku.swccgo.achievements.b07;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Agents In The Field (agents-in-the-field), People, 3 points, Generic.
 * Catalog wording: "You have 3 or more operatives, each at a site of the planet named in its title."
 * <p>
 * Two Kashyyyk Operatives wait at Kashyyyk: Forest Depths and Kashyyyk: Kachirho; the third is deployed to Kashyyyk:
 * Sacred Falls. Each is at its own site: the operative rule loses one of two same-title operatives at one location
 * on their matching planet. Light uses its Kashyyyk Operative (7_024), Dark its own (7_183).
 * Near miss: Light's third operative is a Kiffex Operative, at a Kashyyyk site and not on Kiffex.
 */
public class Achievement_agents_in_the_field_Tests {
    private static final String ID = "agents-in-the-field";

    private static VirtualTableScenario table() {
        return B07Table.open(
                new HashMap<>() {{
                    put("depths", "215_13");     // Kashyyyk: Forest Depths
                    put("kachirho", "215_14");     // Kashyyyk: Kachirho
                    put("falls", "216_32");     // Kashyyyk: Sacred Falls (Forest)
                    put("op1", "7_24");     // Kashyyyk Operative
                    put("op2", "7_24");
                    put("op3", "7_24");
                    put("kiffex", "7_26");     // Kiffex Operative
                }},
                new HashMap<>() {{
                    put("op1", "7_183");     // Kashyyyk Operative
                    put("op2", "7_183");
                    put("op3", "7_183");
                }});
    }

    @Test
    public void AgentsInTheFieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Agents In The Field", row.name());
        assertEquals("You have 3 or more operatives, each at a site of the planet named in its title.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ThirdKashyyykOperativeOnKashyyykEarnsItForLightOnly() {
        var scn = table();
        var depths = scn.GetLSCard("depths");
        var kachirho = scn.GetLSCard("kachirho");
        var falls = scn.GetLSCard("falls");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(depths);
        scn.MoveLocationToTable(kachirho);
        scn.MoveLocationToTable(falls);
        scn.MoveCardsToLocation(depths, scn.GetLSCard("op1"));
        scn.MoveCardsToLocation(kachirho, scn.GetLSCard("op2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("op3"), falls, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ThirdDarkKashyyykOperativeOnKashyyykEarnsItForDarkOnly() {
        var scn = table();
        var depths = scn.GetLSCard("depths");
        var kachirho = scn.GetLSCard("kachirho");
        var falls = scn.GetLSCard("falls");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(depths);
        scn.MoveLocationToTable(kachirho);
        scn.MoveLocationToTable(falls);
        scn.MoveCardsToLocation(depths, scn.GetDSCard("op1"));
        scn.MoveCardsToLocation(kachirho, scn.GetDSCard("op2"));

        B07Table.darkDeploys(scn, scn.GetDSCard("op3"), falls, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void KiffexOperativeOnKashyyykDoesNotEarnIt() {
        var scn = table();
        var depths = scn.GetLSCard("depths");
        var kachirho = scn.GetLSCard("kachirho");
        var falls = scn.GetLSCard("falls");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(depths);
        scn.MoveLocationToTable(kachirho);
        scn.MoveLocationToTable(falls);
        scn.MoveCardsToLocation(depths, scn.GetLSCard("op1"));
        scn.MoveCardsToLocation(kachirho, scn.GetLSCard("op2"));

        B07Table.lightDeploys(scn, scn.GetLSCard("kiffex"), falls, 6);

        awards.AssertNobodyEarned(ID);
    }
}
