package com.gempukku.swccgo.achievements.b33;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Covering Fire (covering-fire), Battle, 3 points, Generic.
 * Catalog wording: "Your weapon fires 3 or more times in one battle."
 * <p>
 * At Tatooine: Marketplace Dr. Evazan (1_172, power 2) carries Dr. Evazan's Sawed-off Blaster (7_320: "May target a
 * character or creature at same or adjacent site using 2 Force ... May fire repeatedly") beside two Stormtroopers
 * (1_194, power 1). An Endor Scout Trooper (8_10, power 2) carries a BlasTech E-11B Blaster Rifle (8_85: "May target
 * a character, creature or vehicle using 1 Force ... May fire repeatedly for 2 Force each time") beside two Rebel
 * Troopers (1_28, power 1). Every shot draws destiny 0, which misses (defense value 1), so nobody leaves the table;
 * with 4 power a side and no battle destiny the battle ends with no winner and nothing to pay.
 */
public class Achievement_covering_fire_Tests {
    private static final String ID = "covering-fire";

    private static VirtualTableScenario ready() {
        var scn = B33Table.open(
                Map.of("scout", "8_10", "e11b", "8_85", "rebel1", "1_28", "rebel2", "1_28"),
                Map.of("evazan", "1_172", "sawedOff", "7_320", "st1", "1_194", "st2", "1_194"));
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("evazan"), scn.GetDSCard("st1"), scn.GetDSCard("st2"),
                scn.GetLSCard("scout"), scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"));
        scn.AttachCardsTo(scn.GetDSCard("evazan"), scn.GetDSCard("sawedOff"));
        scn.AttachCardsTo(scn.GetLSCard("scout"), scn.GetLSCard("e11b"));
        return scn;
    }

    /** Dark fires the Sawed-off Blaster {@code shots} times in a row at the Rebel Trooper, missing each time, then stops. */
    private static void darkFiresRepeatedly(VirtualTableScenario scn, int shots) {
        var rebel = scn.GetLSCard("rebel1");
        B33Table.darkFires(scn, scn.GetDSCard("sawedOff"), rebel, 0);
        for (int i = 1; i < shots; i++)
            darkFiresAgain(scn, rebel);
        scn.DSExpectDecision("Do you want to repeatedly fire");
        scn.DSChooseNo();
        scn.LSExpectDecision("Choose weapons segment action to play or Pass");
    }

    /** Light fires the BlasTech E-11B {@code shots} times in a row at a Stormtrooper, missing each time, then stops. */
    private static void lightFiresRepeatedly(VirtualTableScenario scn, int shots) {
        var trooper = scn.GetDSCard("st1");
        B33Table.lightFires(scn, scn.GetLSCard("e11b"), trooper, 0);
        for (int i = 1; i < shots; i++)
            lightFiresAgain(scn, trooper);
        scn.LSExpectDecision("Do you want to repeatedly fire");
        scn.LSChooseNo();
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
    }

    /** The Sawed-off Blaster's "may fire repeatedly": yes, same target, destiny 0 again. */
    private static void darkFiresAgain(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.DSExpectDecision("Do you want to repeatedly fire");
        scn.PrepareDSDestiny(0);
        scn.DSChooseYes();
        scn.DSExpectDecision("Choose target");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    /** The BlasTech E-11B's "may fire repeatedly": yes, same target, destiny 0 again. */
    private static void lightFiresAgain(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.LSExpectDecision("Do you want to repeatedly fire");
        scn.PrepareLSDestiny(0);
        scn.LSChooseYes();
        scn.LSExpectDecision("Choose target");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    /** Both sides pass the rest of the weapons segment; 4 power against 4, no battle destiny: the battle just ends. */
    private static void endBattle(VirtualTableScenario scn) {
        scn.SkipToDamageSegment(false);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void CoveringFireCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Covering Fire", row.name());
        assertEquals("Your weapon fires 3 or more times in one battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SawedOffBlasterFiringThreeTimesEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        darkFiresRepeatedly(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BlasTechRifleFiringThreeTimesEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        B33Table.lightBattles(scn, scn.GetDSStartingLocation());
        lightFiresRepeatedly(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiringTwiceDoesNotEarnIt() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        darkFiresRepeatedly(scn, 2);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourShotsInOneBattleAreReportedOnce() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        // 1 Force to fire, then 2 Force for each repeat: 7 of the 8 activated (initiating the battle used 1).
        B33Table.lightBattles(scn, scn.GetDSStartingLocation());
        lightFiresRepeatedly(scn, 4);

        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void TwoShotsInOneBattleAndOneInTheNextDoNotAddUp() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        darkFiresRepeatedly(scn, 2);
        endBattle(scn);
        awards.AssertNobodyEarned(ID);

        // Dark's next turn: a new battle at the same site, and the count starts again at 1.
        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        darkFiresRepeatedly(scn, 1);
        awards.AssertNobodyEarned(ID);

        // A third battle, in the turn after, with 3 shots in it: earned.
        endBattle(scn);
        B33Table.darkBattles(scn, scn.GetDSStartingLocation());
        darkFiresRepeatedly(scn, 3);
        awards.AssertEarned(scn.DS, ID);
    }
}
