package com.gempukku.swccgo.achievements.b15;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Recovered From Space (recovered-from-space), Ships and places, 3 points, Dark Side.
 * Catalog wording: "Your capital starship captures an opponent's pilot stacked on Lost In Space."
 * At Kashyyyk (2_64) Dark's Imperial-Class Star Destroyer (1_302) beats Light's X-wing (1_146) piloted by Luke Skywalker
 * (1_19); Light forfeits Luke to the battle damage. Luke was just lost from a system, so Dark deploys Lost In Space (4_127)
 * there and stacks him on it. In Dark's move phase the Star Destroyer (a capital starship present) captures him.
 * Near miss: Light's Corellian Corvette (1_140) is there too; Dark leaves Luke on Lost In Space and in Light's move phase
 * the Corvette rescues him.
 */
public class Achievement_recovered_from_space_Tests {
    private static final String ID = "recovered-from-space";

    /** Kashyyyk: Luke pilots the X-wing against the Star Destroyer; Lost In Space in Dark's hand; optional Corvette. */
    private static VirtualTableScenario ready(boolean corvette) {
        var scn = B15Harness.scenario(Map.of("kashyyyk", "2_64", "xwing", "1_146", "luke", "1_19", "corvette", "1_140"),
                Map.of("d1", "1_302", "d2", "1_302", "lostInSpace", "4_127"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("xwing"), scn.GetDSCard("d1"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        if (corvette)
            scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("corvette"), scn.GetDSCard("d2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lostInSpace"));
        return scn;
    }

    /**
     * Dark battles at Kashyyyk and wins on power; Light forfeits Luke first and Dark deploys Lost In Space in response,
     * stacking Luke on it.
     */
    private static void lukeLostInSpace(VirtualTableScenario scn, int damage) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(6);
        scn.DSInitiateBattle(kashyyyk);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.DSExpectDecision("Just forfeited");
        scn.DSChooseAction("Deploy due to lost");
        scn.DSChooseCard(kashyyyk);
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, scn.GetLSCard("luke").getZone());
    }

    @Test
    public void TheStarDestroyerCapturingLukeEarnsItForDarkOnly() {
        var scn = ready(false);
        var awards = AchievementRecorder.attach(scn);

        // 8 against 3 + Luke's piloting: Light owes 2, paid by forfeiting Luke.
        lukeLostInSpace(scn, 2);
        assertFalse(scn.IsActiveBattle());
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard("lostInSpace"), "Capture");
        scn.PassAllResponses();

        // Captured and allowed to 'escape' to Light's Used Pile.
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("luke").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheCorvetteRescuingLukeEarnsNothing() {
        var scn = ready(true);
        var awards = AchievementRecorder.attach(scn);

        // 16 against 11: Light owes 5, all paid by forfeiting Luke.
        lukeLostInSpace(scn, 5);
        assertFalse(scn.IsActiveBattle());
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(scn.GetDSCard("lostInSpace"), "Rescue");
        scn.LSChooseCard(scn.GetLSCard("corvette"));
        scn.LSExpectDecision("Choose capacity slot");
        scn.LSChooseOption("Passenger");
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("corvette"), scn.GetLSCard("luke").getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RecoveredFromSpaceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Recovered From Space", row.name());
        assertEquals("Your capital starship captures an opponent's pilot stacked on Lost In Space.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Dark Side", row.side());
    }
}
