package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Too Late! (too-late), Ships and places, 5 points, Light Side.
 * Catalog wording: "An opponent's Executor (any version) is lost."
 * Light's Home One (9_74) and a Mon Calamari Star Cruiser (9_79) beat Dark's Executor (4_167) at Kashyyyk (2_64) and
 * Dark forfeits the Executor to the battle damage.
 * Near miss: Dark pays the battle damage from its Reserve Deck and the Executor survives.
 */
public class Achievement_too_late_Tests {
    private static final String ID = "too-late";

    /** Light's Home One (9_74) and a Mon Calamari Star Cruiser (9_79) face Dark's Executor (4_167) at Kashyyyk (2_64). */
    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "homeOne", "9_74", "cruiser", "9_79"),
                Map.of("executor", "4_167"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("homeOne"), scn.GetLSCard("cruiser"), scn.GetDSCard("executor"));
        return scn;
    }

    /** Light battles: Home One 9 + 7 = 16 against the Executor's 12, so Dark owes 4. */
    private static void lightWins(VirtualTableScenario scn) {
        FleetHarness.lightBattlesAndWins(scn, scn.GetLSCard("kashyyyk"), 4);
    }

    @Test
    public void TheExecutorForfeitedToBattleDamageEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightWins(scn);
        // Dark forfeits the Executor (forfeit 15 covers the 4).
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("executor"));

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("executor").getZone());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AnExecutorThatSurvivesTheBattleEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        lightWins(scn);
        // Dark loses 4 cards from its Reserve Deck and keeps the Executor.
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("executor").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TooLateCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Too Late!", row.name());
        assertEquals("An opponent's Executor (any version) is lost.", row.description());
        assertEquals(5, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }
}
