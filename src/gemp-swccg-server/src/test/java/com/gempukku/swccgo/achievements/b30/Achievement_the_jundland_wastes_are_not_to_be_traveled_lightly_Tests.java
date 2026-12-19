package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Jundland Wastes Are Not To Be Traveled Lightly (the-jundland-wastes-are-not-to-be-traveled-lightly), Ships and
 * places, 3 points, Generic.
 * Catalog wording: "You win a battle at Tatooine: Dune Sea, Tatooine: Jundland Wastes, Kashyyyk or Kessel, where one
 * player needs total ability 6 or more to draw battle destiny."
 * <p>
 * Tatooine: Dune Sea (1_130, Light's card; its dark side text: "Total ability of 6 or more required for you to draw
 * battle destiny here.") and Tatooine: Jundland Wastes (1_293, Dark's card; the same rule on its light side text).
 * Luke Skywalker (1_19, power 3) beats a Stormtrooper (1_194, power 1); Darth Vader (1_168, power 6) beats a Rebel
 * Trooper (1_28, power 1). Nobody draws battle destiny.
 */
public class Achievement_the_jundland_wastes_are_not_to_be_traveled_lightly_Tests {
    private static final String ID = "the-jundland-wastes-are-not-to-be-traveled-lightly";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("duneSea", "1_130");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("jundland", "1_293");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    @Test
    public void JundlandWastesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Jundland Wastes Are Not To Be Traveled Lightly", row.name());
        assertEquals("You win a battle at Tatooine: Dune Sea, Tatooine: Jundland Wastes, Kashyyyk or Kessel, where one player needs total ability 6 or more to draw battle destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LukeWinningAtTheDuneSeaEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var duneSea = scn.GetLSCard("duneSea");
        scn.MoveLocationToTable(duneSea);
        scn.MoveCardsToLocation(duneSea, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));

        // 3 against 1: Dark owes 2.
        B30Table.lightBattlesAndWins(scn, duneSea, 2);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Tatooine: Dune Sea", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VaderWinningAtTheJundlandWastesEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var jundland = scn.GetDSCard("jundland");
        scn.MoveLocationToTable(jundland);
        scn.MoveCardsToLocation(jundland, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));

        // 6 against 1: Light owes 5.
        B30Table.darkBattlesAndWins(scn, jundland, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void WinningAtTheMarketplaceDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));

        B30Table.darkBattlesAndWins(scn, marketplace, 5);

        awards.AssertNobodyEarned(ID);
    }
}
