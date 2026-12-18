package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Standing By (standing-by), Ships and places, 3 points, Generic.
 * Catalog wording: "You win a battle in which 2 or more of your starfighters are each piloted by their matching pilot."
 * Light: Red 1 (1_144) piloted by Red Leader (1_29) and Gold 1 (1_141) piloted by Dutch (1_8).
 * Dark: Black 2 (1_299) piloted by DS-61-2 (1_173) and Black 3 (1_300) piloted by DS-61-3 (1_174).
 * Near miss: Luke (1_19) flies Gold 1 instead of Dutch, so only one starfighter has its matching pilot.
 */
public class Achievement_standing_by_Tests {
    private static final String ID = "standing-by";

    private VirtualTableScenario ready() {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "red1", "1_144", "redLeader", "1_29", "gold1", "1_141", "dutch", "1_8",
                        "luke", "1_19", "xwing", "1_146"),
                Map.of("black2", "1_299", "ds612", "1_173", "black3", "1_300", "ds613", "1_174", "tie", "1_304"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        return scn;
    }

    /** Red 1 with Red Leader and Gold 1 with {@code goldPilot} (Dutch or Luke) against a TIE Fighter. */
    private static void lightFleet(VirtualTableScenario scn, String goldPilot) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("red1"), scn.GetLSCard("gold1"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("redLeader"));
        scn.BoardAsPilot(scn.GetLSCard("gold1"), scn.GetLSCard(goldPilot));
        assertTrue(scn.IsMatchingPilot(scn.GetLSCard("red1"), scn.GetLSCard("redLeader")));
    }

    @Test
    public void StandingByCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Standing By", row.name());
        assertEquals("You win a battle in which 2 or more of your starfighters are each piloted by their matching pilot.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void RedOneAndGoldOneWithTheirLeadersWinningEarnItForLightOnly() {
        var scn = ready();
        lightFleet(scn, "dutch");
        assertTrue(scn.IsMatchingPilot(scn.GetLSCard("gold1"), scn.GetLSCard("dutch")));
        var awards = AchievementRecorder.attach(scn);

        // Red 1 with Red Leader 5 + Gold 1 with Dutch 4 = 9 against the TIE's 1: Dark owes 8.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 8);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LukeFlyingGoldOneLeavesOnlyOneMatchingPairAndEarnsNothing() {
        var scn = ready();
        lightFleet(scn, "luke");
        assertFalse(scn.IsMatchingPilot(scn.GetLSCard("gold1"), scn.GetLSCard("luke")));
        var awards = AchievementRecorder.attach(scn);

        // Red 1 with Red Leader 5 + Gold 1 with Luke 5 = 10 against the TIE's 1: Dark owes 9.
        SpaceBattleHarness.lightWinsBattle(scn, scn.GetLSCard("kashyyyk"), 9);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BlackTwoAndBlackThreeWithTheirPilotsWinningEarnItForDarkOnly() {
        var scn = ready();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("black2"), scn.GetDSCard("black3"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("ds612"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("ds613"));
        assertTrue(scn.IsMatchingPilot(scn.GetDSCard("black3"), scn.GetDSCard("ds613")));
        var awards = AchievementRecorder.attach(scn);

        // Black 2 with DS-61-2 4 + Black 3 with DS-61-3 4 = 8 against the X-wing's 3: Light owes 5.
        SpaceBattleHarness.darkWinsBattle(scn, kashyyyk, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
