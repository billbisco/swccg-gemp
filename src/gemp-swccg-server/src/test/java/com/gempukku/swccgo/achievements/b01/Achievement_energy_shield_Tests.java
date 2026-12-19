package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Energy Shield (energy-shield), People, 3 points, Light Side.
 * Catalog wording: "Your Fambaa carries 2 riders at the same site as your Gungan Energy Shield."
 * <p>
 * A Fambaa ('may add 2 riders') stands at Naboo: Battle Plains with Gungan Warriors aboard; Light deploys Gungan
 * Energy Shield (Deploy on an exterior site) there.
 */
public class Achievement_energy_shield_Tests {
    private static final String ID = "energy-shield";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("plains", "12_079");    // Naboo: Battle Plains (Light), exterior
                    put("fambaa", "14_059");
                    put("shield", "14_032");    // Gungan Energy Shield
                    put("warrior1", "12_007");
                    put("warrior2", "12_007");
                }},
                new HashMap<>());
    }

    @Test
    public void EnergyShieldCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Energy Shield", row.name());
        assertEquals("Your Fambaa carries 2 riders at the same site as your Gungan Energy Shield.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ShieldDeployedWhereTheFambaaCarriesTwoRidersEarnsItForLightOnly() {
        var scn = table();
        var plains = scn.GetLSCard("plains");
        var fambaa = scn.GetLSCard("fambaa");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, fambaa);
        scn.BoardAsPassenger(fambaa, scn.GetLSCard("warrior1"), scn.GetLSCard("warrior2"));
        assertTrue(scn.IsAboardAsPassenger(fambaa, scn.GetLSCard("warrior2")));

        B01Table.lightDeploys(scn, scn.GetLSCard("shield"), plains, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ShieldDeployedWhereTheFambaaCarriesOneRiderDoesNotEarnIt() {
        var scn = table();
        var plains = scn.GetLSCard("plains");
        var fambaa = scn.GetLSCard("fambaa");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(plains, fambaa);
        scn.BoardAsPassenger(fambaa, scn.GetLSCard("warrior1"));

        B01Table.lightDeploys(scn, scn.GetLSCard("shield"), plains, 3);

        awards.AssertNobodyEarned(ID);
    }
}
