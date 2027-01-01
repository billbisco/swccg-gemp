package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The Eyes Of The Empire (the-eyes-of-the-empire), Battle, 3 points, Dark Side.
 * Catalog wording: "Your Observation Holocam adds the power of your character at an adjacent site to your total in a
 * battle you win."
 * <p>
 * Observation Holocam (1_204): "Deploy on a site. ... During battle, may add the power of one of your characters at an
 * adjacent site you control to your total." It sits on Hoth: Ice Plains (5th Marker, 3_148); a Snowtrooper (3_91,
 * power 2) holds the adjacent Hoth: North Ridge (4th Marker, 3_149). Dark battles at the Ice Plains with another
 * Snowtrooper against Rebel Troopers (1_28, power 1) or Echo Base Troopers (3_6, power 2).
 */
public class Achievement_the_eyes_of_the_empire_Tests {
    private static final String ID = "the-eyes-of-the-empire";

    @Test
    public void TheEyesOfTheEmpireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Eyes Of The Empire", row.name());
        assertEquals("Your Observation Holocam adds the power of your character at an adjacent site to your total in a battle you win.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Dark Side", row.side());
    }

    private static VirtualTableScenario table() {
        var scn = B32Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("echo1", "3_6");
                    put("echo2", "3_6");
                    put("echo3", "3_6");
                }},
                new HashMap<>() {{
                    put("ridge", "3_149");
                    put("plains", "3_148");
                    put("holocam", "1_204");
                    put("snow", "3_91");
                    put("lookout", "3_91");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.AttachCardsTo(scn.GetDSCard("plains"), scn.GetDSCard("holocam"));
        scn.MoveCardsToLocation(scn.GetDSCard("ridge"), scn.GetDSCard("lookout"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("snow"));
        return scn;
    }

    /** Dark battles at the Ice Plains and, in the weapons segment, uses the Holocam on the Snowtrooper at the North Ridge. */
    private static void darkBattlesWithTheHolocam(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(scn.GetDSCard("plains"));
        scn.DSExpectDecision("weapons segment");
        scn.DSUseCardAction(scn.GetDSCard("holocam"), "Add power");
        scn.DSChooseCard(scn.GetDSCard("lookout"));
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void TheHolocamWinningTheBattleEarnsItForDarkOnly() {
        var scn = table();
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("rebel"));
        var awards = AchievementRecorder.attach(scn);

        darkBattlesWithTheHolocam(scn);

        // Snowtrooper 2 + the lookout's 2 = 4 against the Rebel Trooper's 1: Light owes 3.
        assertTrue(scn.DSWonBattle());
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheHolocamInABattleDarkLosesEarnsNothing() {
        var scn = table();
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("echo1"), scn.GetLSCard("echo2"), scn.GetLSCard("echo3"));
        var awards = AchievementRecorder.attach(scn);

        darkBattlesWithTheHolocam(scn);

        // 2 + 2 = 4 against three Echo Base Troopers' 6: Dark owes 2.
        assertTrue(scn.LSWonBattle());
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void WinningWithoutUsingTheHolocamEarnsNothing() {
        var scn = table();
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("rebel"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(scn.GetDSCard("plains"));
        scn.SkipToDamageSegment(false);
        // Snowtrooper 2 against 1: Light owes 1.
        assertTrue(scn.DSWonBattle());
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
