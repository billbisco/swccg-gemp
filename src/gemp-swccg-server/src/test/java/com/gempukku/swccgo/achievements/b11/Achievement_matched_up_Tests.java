package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Matched Up (matched-up), Battle, 3 points, Generic.
 * Catalog wording: "You win a battle at a site with your vehicle piloted by its matching pilot."
 * <p>
 * At Hoth: North Ridge (4th Marker) (3_62). Light: Rogue 1 (3_66) piloted by its matching pilot Commander Luke
 * Skywalker (3_3); the near miss pilots it with Zev Senesca (3_27), Rogue 2's matching pilot, not Rogue 1's.
 * Dark: Blizzard 1 (3_154) piloted by its matching pilot General Veers (3_87). The loser is a Rebel Trooper (1_28)
 * or an Imperial Pilot (1_180, power 0, on foot). No battle destiny is drawn. A Snowspeeder (3_69) with only its permanent pilot
 * does not count: a permanent pilot is not a matching pilot (same rule as batch b12's Standing By).
 */
public class Achievement_matched_up_Tests {
    private static final String ID = "matched-up";

    @Test
    public void MatchedUpCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Matched Up", row.name());
        assertEquals("You win a battle at a site with your vehicle piloted by its matching pilot.", row.description());
        assertEquals(3, row.points());
        assertEquals("Vehicles", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void Rogue1WithCommanderLukeWinningEarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var rogue1 = scn.GetLSCard("rogue1");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, rogue1, scn.GetDSCard("imperial"));
        scn.BoardAsPilot(rogue1, scn.GetLSCard("luke"));
        var awards = AchievementRecorder.attach(scn);
        assertTrue(scn.game().getModifiersQuerying().isMatchingPair(scn.gameState(), scn.GetLSCard("luke"), rogue1));

        // Rogue 1 power 3 + Luke adds 3 = 6, against the Imperial Pilot's 0: Dark owes 6.
        B11Table.lightBattlesAndWins(scn, ridge, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void Blizzard1WithVeersWinningEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var blizzard1 = scn.GetDSCard("blizzard1");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, blizzard1, scn.GetLSCard("trooper"));
        scn.BoardAsPilot(blizzard1, scn.GetDSCard("veers"));
        var awards = AchievementRecorder.attach(scn);

        // Blizzard 1 power 7 + Veers adds 3 = 10, against the Rebel Trooper's 1: Light owes 9.
        B11Table.darkBattlesAndWins(scn, ridge, 9);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void Rogue1WithZevWinningEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var rogue1 = scn.GetLSCard("rogue1");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, rogue1, scn.GetDSCard("imperial"));
        scn.BoardAsPilot(rogue1, scn.GetLSCard("zev"));
        var awards = AchievementRecorder.attach(scn);
        assertFalse(scn.game().getModifiersQuerying().isMatchingPair(scn.gameState(), scn.GetLSCard("zev"), rogue1));

        // Rogue 1 power 3 + Zev adds 2 = 5, against 0: Light still wins, but Zev is not Rogue 1's matching pilot.
        B11Table.lightBattlesAndWins(scn, ridge, 5);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ASnowspeederWithItsPermanentPilotWinningEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("snowspeeder"), scn.GetDSCard("imperial"));
        var awards = AchievementRecorder.attach(scn);

        // Snowspeeder power 3 (its permanent pilot aboard), against 0: Dark owes 3.
        B11Table.lightBattlesAndWins(scn, ridge, 3);

        awards.AssertNobodyEarned(ID);
    }

    private static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    put("rogue1", "3_66");
                    put("luke", "3_3");
                    put("zev", "3_27");
                    put("trooper", "1_28");
                    put("snowspeeder", "3_69");
                }},
                new HashMap<>() {{
                    put("blizzard1", "3_154");
                    put("veers", "3_87");
                    put("imperial", "1_180");
                }});
    }
}
