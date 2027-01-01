package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Tosche Station (tosche-station), Force, 3 points, Light Side.
 * Catalog wording: "You generate 6 or more Force at Tatooine: Tosche Station."
 * <p>
 * Tatooine: Tosche Station (7_133) has 1 Light Force icon, and its Light text: "You generate +X Force here, where
 * X = power of your highest forfeit character here." Chewbacca (2_3) is power 6, forfeit 6; Luke Skywalker (1_19)
 * is power 3, forfeit 7, so with Luke there X is Luke's power.
 */
public class Achievement_tosche_station_Tests {
    private static final String ID = "tosche-station";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("tosche", "7_133");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void ToscheStationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tosche Station", row.name());
        assertEquals("You generate 6 or more Force at Tatooine: Tosche Station.", row.description());
        assertEquals(3, row.points());
        assertEquals("Locations", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ChewbaccaDeployedToToscheStationEarnsItForLightOnly() {
        var scn = table();
        var tosche = scn.GetLSCard("tosche");
        scn.StartGame();
        scn.MoveLocationToTable(tosche);
        var awards = AchievementRecorder.attach(scn);

        B10Table.lightDeploys(scn, scn.GetLSCard("chewie"), tosche, 10);
        // 1 icon + Chewbacca's power 6 = 7.
        assertEquals(7, generatedAt(scn, tosche));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ChewbaccaBesideHigherForfeitLukeDoesNotEarnIt() {
        var scn = table();
        var tosche = scn.GetLSCard("tosche");
        scn.StartGame();
        scn.MoveLocationToTable(tosche);
        scn.MoveCardsToLocation(tosche, scn.GetLSCard("luke"));
        var awards = AchievementRecorder.attach(scn);

        B10Table.lightDeploys(scn, scn.GetLSCard("chewie"), tosche, 10);
        // Luke (forfeit 7) is the highest-forfeit character: 1 icon + his power 3 = 4.
        assertEquals(4, generatedAt(scn, tosche));

        awards.AssertNobodyEarned(ID);
    }

    private static int generatedAt(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site) {
        return Math.round(scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.game().getGameState(), site, scn.LS));
    }
}
