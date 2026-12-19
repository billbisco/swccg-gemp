package com.gempukku.swccgo.achievements.b30;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Behind Enemy Lines (behind-enemy-lines), Ships and places, 3 points, Generic.
 * Catalog wording: "You initiate and win a battle at a war room or Endor: Bunker whose game text adds a battle destiny
 * for you."
 * <p>
 * Hoth: Echo Command Center (War Room) (3_57, Light's card; dark side: "If you initiate a battle here, add one battle
 * destiny.") and Death Star: War Room (1_287, Dark's card; light side: the same). Darth Vader (1_168, power 6) beats a
 * Rebel Trooper (1_28); Luke Skywalker (1_19, power 3) beats a Stormtrooper (1_194). Nobody draws battle destiny.
 */
public class Achievement_behind_enemy_lines_Tests {
    private static final String ID = "behind-enemy-lines";

    private static VirtualTableScenario table() {
        var scn = B30Table.open(
                new HashMap<>() {{
                    put("echo", "3_57");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("warRoom", "1_287");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        return scn;
    }

    @Test
    public void BehindEnemyLinesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Behind Enemy Lines", row.name());
        assertEquals("You initiate and win a battle at a war room or Endor: Bunker whose game text adds a battle destiny for you.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkWinningItsBattleAtEchoCommandCenterEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var echo = scn.GetLSCard("echo");
        scn.MoveLocationToTable(echo);
        scn.MoveCardsToLocation(echo, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));

        // The site adds a battle destiny for Dark; 6 against 1: Light owes 5.
        B30Table.darkBattlesAndWins(scn, echo, 5);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Hoth: Echo Command Center (War Room)", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightWinningItsBattleAtTheDeathStarWarRoomEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var warRoom = scn.GetDSCard("warRoom");
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));

        // 3 against 1: Dark owes 2.
        B30Table.lightBattlesAndWins(scn, warRoom, 2);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LightWinningAtEchoCommandCenterGetsNoDestinyAndDoesNotEarnIt() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        var echo = scn.GetLSCard("echo");
        scn.MoveLocationToTable(echo);
        scn.MoveCardsToLocation(echo, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));

        B30Table.lightBattlesAndWins(scn, echo, 2);

        awards.AssertNobodyEarned(ID);
    }
}
