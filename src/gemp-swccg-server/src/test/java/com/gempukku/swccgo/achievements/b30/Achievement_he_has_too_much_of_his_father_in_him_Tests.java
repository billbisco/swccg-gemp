package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * He Has Too Much Of His Father In Him (he-has-too-much-of-his-father-in-him), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your Luke, Owen and Beru are all at Tatooine: Lars' Moisture Farm at once."
 * <p>
 * Tatooine: Lars' Moisture Farm (1_132; light side: "Beru Lars and Luke deploy -1 here."). Luke Skywalker (1_19),
 * Owen Lars (1_22), Beru Lars (1_2), and the Reflections II combo Owen Lars &amp; Beru Lars (10_18, "Deploys free to
 * Lars' Moisture Farm"), which is both of them.
 */
public class Achievement_he_has_too_much_of_his_father_in_him_Tests {
    private static final String ID = "he-has-too-much-of-his-father-in-him";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("farm", "1_132");
                    put("luke", "1_19");
                    put("owen", "1_22");
                    put("beru", "1_2");
                    put("owenAndBeru", "10_18");
                }},
                new HashMap<>());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        return scn;
    }

    @Test
    public void HisFatherCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He Has Too Much Of His Father In Him", row.name());
        assertEquals("Your Luke, Owen and Beru are all at Tatooine: Lars' Moisture Farm at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void BeruJoiningLukeAndOwenAtTheFarmEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var farm = scn.GetLSCard("farm");
        scn.MoveCardsToLocation(farm, scn.GetLSCard("luke"), scn.GetLSCard("owen"));

        B30Table.lightDeploys(scn, scn.GetLSCard("beru"), farm, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheOwenAndBeruComboJoiningLukeEarnsIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var farm = scn.GetLSCard("farm");
        scn.MoveCardsToLocation(farm, scn.GetLSCard("luke"));

        B30Table.lightDeploys(scn, scn.GetLSCard("owenAndBeru"), farm, 2);

        awards.AssertEarned(scn.LS, ID);
    }

    @Test
    public void LukeAndBeruWithOwenAtTheMarketplaceDoNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var farm = scn.GetLSCard("farm");
        scn.MoveCardsToLocation(farm, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("owen"));

        B30Table.lightDeploys(scn, scn.GetLSCard("beru"), farm, 4);

        awards.AssertNobodyEarned(ID);
    }
}
