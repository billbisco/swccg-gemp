package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Prepare For Ground Assault (prepare-for-ground-assault), Ships and places, 3 points, Generic.
 * Catalog wording: "You have a general, a vehicle and a trooper at the same site at once."
 * <p>
 * The general and the vehicle are already at the site; the trooper is deployed from hand, which is when the board
 * is checked.
 */
public class Achievement_prepare_for_ground_assault_Tests {
    private static final String ID = "prepare-for-ground-assault";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("ridge", "3_62");       // Hoth: North Ridge (4th Marker), exterior
                    put("rieekan", "3_10");     // General Carlist Rieekan
                    put("snowspeeder", "3_69");
                    put("echo", "3_6");         // Echo Base Trooper
                }},
                new HashMap<>() {{
                    put("veers", "3_87");       // General Veers
                    put("bike", "8_169");       // Speeder Bike
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    @Test
    public void PrepareForGroundAssaultCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Prepare For Ground Assault", row.name());
        assertEquals("You have a general, a vehicle and a trooper at the same site at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void StormtrooperJoiningVeersAndASpeederBikeEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("veers"), scn.GetDSCard("bike"));

        B09Table.darkDeploys(scn, scn.GetDSCard("trooper"), site, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EchoBaseTrooperJoiningRieekanAndASnowspeederEarnsItForLightOnly() {
        var scn = table();
        var ridge = scn.GetLSCard("ridge");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("rieekan"), scn.GetLSCard("snowspeeder"));

        B09Table.lightDeploys(scn, scn.GetLSCard("echo"), ridge, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheTrooperAtAnotherSiteDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("veers"), scn.GetDSCard("bike"));

        // The Stormtrooper goes to Light's Cloud City site instead: a general and a vehicle at one site, a trooper at another.
        B09Table.darkDeploys(scn, scn.GetDSCard("trooper"), scn.GetLSStartingLocation(), 6);

        awards.AssertNobodyEarned(ID);
    }
}
