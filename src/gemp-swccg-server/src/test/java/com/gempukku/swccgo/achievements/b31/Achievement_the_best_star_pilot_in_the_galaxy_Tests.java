package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Best Star-Pilot In The Galaxy (the-best-star-pilot-in-the-galaxy), Ships and places, 3 points, Generic.
 * Catalog wording: "Your character adds 4 or more to the power of a starship or vehicle it pilots."
 * <p>
 * Played with real cards in {@link PilotTable}. Light: Luke in Red 5 adds 3; Ellorrs Madak on him adds 1 more: 4. Dark:
 * Vader deploys aboard Vader's Custom TIE, where he adds 4 on his own. Near miss: Luke deploys aboard Red 5 with no
 * Ellorrs Madak (3).
 */
public class Achievement_the_best_star_pilot_in_the_galaxy_Tests {
    private static final String ID = "the-best-star-pilot-in-the-galaxy";

    @Test
    public void TheBestStarPilotInTheGalaxyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Best Star-Pilot In The Galaxy", row.name());
        assertEquals("Your character adds 4 or more to the power of a starship or vehicle it pilots.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void EllorrsMadakOnLukeInRed5EarnsItForLightOnly() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        PilotTable.lukeInRed5(scn);
        int power = scn.GetPower(scn.GetLSCard("red5"));

        // Luke adds 3, Ellorrs Madak 1 more.
        PilotTable.lightDeploysEllorrsOnLuke(scn);

        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("red5")));
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Luke Skywalker +4 to Red 5", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VaderDeployingAboardHisCustomTieEarnsItForDarkOnly() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Vader adds 4 to Vader's Custom TIE.
        PilotTable.darkDeploysVaderAboardCustomTie(scn);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Darth Vader +4 to Vader's Custom TIE", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LukeAloneInRed5EarnsNothing() {
        var scn = PilotTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Luke adds 3 to Red 5.
        PilotTable.lightDeploysLukeAboardRed5(scn);

        awards.AssertNobodyEarned(ID);
    }
}
