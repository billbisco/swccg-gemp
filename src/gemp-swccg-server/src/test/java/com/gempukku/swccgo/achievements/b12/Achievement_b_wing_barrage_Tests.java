package com.gempukku.swccgo.achievements.b12;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * B-wing Barrage (b-wing-barrage), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your B-wing fires 2 or more weapons in one battle."
 * A B-wing Attack Fighter (7_140, "may fire 2 or more weapons during battle") carries Proton Torpedoes (1_158) and an
 * SW-4 Ion Cannon (2_81). It battles a TIE Fighter (1_304) at Kashyyyk and fires at it; a weapon destiny of 1 misses.
 * Near misses: it fires only the Proton Torpedoes; it fires one weapon in each of two battles.
 */
public class Achievement_b_wing_barrage_Tests {
    private static final String ID = "b-wing-barrage";

    private static VirtualTableScenario ready() {
        var scn = SpaceBattleHarness.scenario(
                Map.of("kashyyyk", "2_64", "bwing", "7_140", "torpedoes", "1_158", "ion", "2_81"),
                Map.of("tie", "1_304"));
        scn.StartGame();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("bwing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("bwing"), scn.GetLSCard("torpedoes"), scn.GetLSCard("ion"));
        return scn;
    }

    /** Light's next battle phase: it initiates a battle at Kashyyyk and reaches its weapons segment actions. */
    private static void startBattle(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
    }

    /** After Light's weapon, Dark and Light pass the weapons segment, no battle destiny is drawn, Dark pays the damage. */
    private static void finishBattle(VirtualTableScenario scn) {
        scn.DSExpectDecision("Choose weapons segment action");
        scn.DSPass();
        scn.LSPass();
        scn.SkipToDamageSegment(false);
        // B-wing 4 against the TIE's 1: Dark owes 3.
        assertEquals(3, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Fires {@code weapon} at the TIE with a weapon destiny of 1, which misses. */
    private static void fireAtTheTie(VirtualTableScenario scn, String weapon) {
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard(weapon));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    @Test
    public void BwingBarrageCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("B-wing Barrage", row.name());
        assertEquals("Your B-wing fires 2 or more weapons in one battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FiringTheTorpedoesAndTheIonCannonEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn);

        fireAtTheTie(scn, "torpedoes");
        awards.AssertNotEarned(scn.LS, ID);
        // Weapons segment actions alternate: Dark passes, then the B-wing fires its second weapon.
        scn.DSExpectDecision("Choose weapons segment action");
        scn.DSPass();
        fireAtTheTie(scn, "ion");

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FiringOnlyTheTorpedoesEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        startBattle(scn);

        fireAtTheTie(scn, "torpedoes");
        finishBattle(scn);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void OneWeaponInEachOfTwoBattlesEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);

        startBattle(scn);
        fireAtTheTie(scn, "torpedoes");
        finishBattle(scn);
        startBattle(scn);
        fireAtTheTie(scn, "ion");
        finishBattle(scn);

        awards.AssertNobodyEarned(ID);
    }
}
