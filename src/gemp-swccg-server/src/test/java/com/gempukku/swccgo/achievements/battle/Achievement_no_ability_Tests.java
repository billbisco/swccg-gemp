package com.gempukku.swccgo.achievements.battle;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * No Ability (no-ability), Battle group, 5 points.
 * Catalog wording: "You win a battle in which your total ability is 0."
 * <p>
 * Droids have ability 0 and no presence, so a normal battle cannot start. E Chu Ta starts one where both
 * sides have only droids, and each side adds one battle destiny. A stormtrooper makes the total 1.
 */
public class Achievement_no_ability_Tests {
    private static final String ID = "no-ability";

    /** R1-G4 and CZ-3 are droids, power 1, ability 0. E Chu Ta starts the droid battle. Stormtrooper is ability 1. */
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cz1", "1_006");
                    put("cz2", "1_006");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("r1", "1_192");
                    put("r2", "1_192");
                    put("trooper", "1_194");
                    put("echuta", "5_138");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NoAbilityCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("No Ability", row.name());
        assertEquals("You win a battle in which your total ability is 0.", row.description());
        assertEquals(5, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkSideWinningWithAbilityZeroEarnsItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Two R1-G4s are power 2. One CZ-3 is power 1. Destinies 1 and 0: 3 against 1.
        scn.MoveCardsToLocation(site, scn.GetDSCard("r1"), scn.GetDSCard("r2"), scn.GetLSCard("cz1"));
        scn.MoveCardsToHand(scn.GetDSCard("echuta"));
        scn.DSActivateForceCheat(2);
        droidBattle(scn, site, 1, 0);

        assertEquals(0f, scn.gameState().getBattleState().getAbilityWhenResultDetermined(scn.DS), 0.001);
        // 2 + 1 = 3 against 1 + 0. Light owes 2 battle damage, then 1 attrition. CZ-3's forfeit is 4.
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(1, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("cz1"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TheSameWinWithOneAbilityDoesNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // The stormtrooper is ability 1, so Dark has presence. The Rebel Trooper gives Light presence.
        // 1 + 1 + 1 = 3 against 1 + 1. Dark's ability total is 1.
        scn.MoveCardsToLocation(site, scn.GetDSCard("r1"), scn.GetDSCard("r2"), scn.GetDSCard("trooper"),
                scn.GetLSCard("cz1"), scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(1f, scn.gameState().getBattleState().getAbilityWhenResultDetermined(scn.DS), 0.001);
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void LightSideWinningWithAbilityZeroEarnsItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Two CZ-3s are power 2. One R1-G4 is power 1. Destinies 1 and 0: Light 3 against Dark 1.
        scn.MoveCardsToLocation(site, scn.GetLSCard("cz1"), scn.GetLSCard("cz2"), scn.GetDSCard("r1"));
        scn.MoveCardsToHand(scn.GetDSCard("echuta"));
        scn.DSActivateForceCheat(2);
        droidBattle(scn, site, 0, 1);

        assertEquals(0f, scn.gameState().getBattleState().getAbilityWhenResultDetermined(scn.LS), 0.001);
        // 2 + 1 = 3 against 1 + 0. Dark owes 2 battle damage, then 1 attrition. R1-G4's forfeit is 3.
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(1, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("r1"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    /** E Chu Ta, then each side's one added battle destiny. Dark's destiny is drawn first. */
    private static void droidBattle(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site, int darkDestiny, int lightDestiny) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareLSDestiny(lightDestiny);
        scn.DSPlayCard(scn.GetDSCard("echuta"), "Initiate battle");
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
    }
}
