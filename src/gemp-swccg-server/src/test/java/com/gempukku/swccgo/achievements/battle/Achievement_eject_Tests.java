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
import static org.junit.Assert.assertTrue;

/**
 * Eject (eject), Battle group, 1 point.
 * Catalog wording: "Your character is lost to attrition."
 * The character's owner earns it. The same forfeit paid as battle damage, with no attrition, does not.
 */
public class Achievement_eject_Tests {
    private static final String ID = "eject";

    /** Luke ability 4 draws 1. Vader adds 1 to his draw. Han ability 3 draws none. Stormtrooper forfeit 2. Leesub forfeit 3. */
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("han", "1_011");
                    put("leesub", "1_016");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EjectCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Eject", row.name());
        assertEquals("Your character is lost to attrition.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkCharacterLostToAttritionEarnsItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(2);

        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        // 3 + 2 = 5 against 1: Dark owes 4, then 2 attrition. The trooper's forfeit is 2.
        assertEquals(2f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.LS).get(0), 0.001);
        assertEquals(4, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(2, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(trooper);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetDSLostPile().contains(trooper));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void LightCharacterLostToAttritionEarnsItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var leesub = scn.GetLSCard("leesub");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), leesub);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(1);

        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        // Prepared 1, Vader adds 1. 6 + 2 = 8 against 1: Light owes 7, then 2 attrition.
        assertEquals(2f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.DS).get(0), 0.001);
        assertEquals(7, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(2, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(leesub);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetLSLostPile().contains(leesub));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ForfeitingForBattleDamageWithNoAttritionDoesNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // 3 against 1, no destiny: Dark owes 2 battle damage and 0 attrition.
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);

        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        assertEquals(0, scn.GetUnpaidDSAttrition());
        scn.DSPayBattleDamageFromCardInPlay(trooper);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
