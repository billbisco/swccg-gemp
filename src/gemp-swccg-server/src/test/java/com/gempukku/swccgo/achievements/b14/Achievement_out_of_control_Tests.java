package com.gempukku.swccgo.achievements.b14;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Out Of Control (out-of-control), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your I've Got A Problem Here makes an opponent's starfighter lost."
 * After a battle at Kashyyyk (2_64) Dark plays I've Got A Problem Here (1_253) on Light's X-wing (1_146, maneuver 4):
 * destiny 5 makes it lost. Near miss: destiny 4.
 */
public class Achievement_out_of_control_Tests {
    private static final String ID = "out-of-control";

    private static VirtualTableScenario ready() {
        var scn = FleetHarness.scenario(
                Map.of("kashyyyk", "2_64", "xwing", "1_146"),
                Map.of("kessel", "1_288", "isd", "1_302", "problem", "1_253"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("isd"));
        scn.MoveCardsToDSHand(scn.GetDSCard("problem"));
        return scn;
    }

    /**
     * Dark battles at Kashyyyk: 8 against the X-wing's 3, Light owes 5 and pays it from its Reserve Deck. When the battle
     * has finished Dark plays I've Got A Problem Here (1 Force) on the X-wing, drawing a destiny of {@code destiny}.
     */
    private static void battleThenProblem(VirtualTableScenario scn, int destiny) {
        FleetHarness.darkBattlesAndWins(scn, scn.GetLSCard("kashyyyk"), 5);
        scn.DSActivateForceCheat(1);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PrepareDSDestiny(destiny);
        scn.DSExpectDecision("just ended");
        scn.DSPlayCard(scn.GetDSCard("problem"));
        scn.DSExpectDecision("Choose starfighter");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
    }

    @Test
    public void TheXwingLostToIveGotAProblemHereEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 5 > the X-wing's maneuver 4: lost.
        battleThenProblem(scn, 5);

        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ADestinyEqualToTheManeuverEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 4 is not more than the X-wing's maneuver 4.
        battleThenProblem(scn, 4);

        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("xwing").getZone());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OutOfControlCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Out Of Control", row.name());
        assertEquals("Your I've Got A Problem Here makes an opponent's starfighter lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Dark Side", row.side());
    }
}
