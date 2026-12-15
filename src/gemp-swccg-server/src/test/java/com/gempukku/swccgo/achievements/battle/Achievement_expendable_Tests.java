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
 * Expendable (expendable), Battle group, 3 points.
 * Catalog wording: "An opponent's character is lost to attrition in a battle with you."
 * The opponent of the forfeiting player earns it. A forfeit that pays battle damage only does not.
 */
public class Achievement_expendable_Tests {
    private static final String ID = "expendable";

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
    public void ExpendableCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Expendable", row.name());
        assertEquals("An opponent's character is lost to attrition in a battle with you.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkCharacterLostToAttritionEarnsItForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Luke power 3, ability 4, so he draws 1. The trooper's ability is 1, so Dark draws none.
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
        // 3 + 2 = 5 against 1: Dark owes 4 battle damage, then 2 attrition. The trooper's forfeit is 2.
        assertEquals(2f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.LS).get(0), 0.001);
        assertEquals(4, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(2, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(trooper);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetDSLostPile().contains(trooper));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LightCharacterLostToAttritionEarnsItForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var leesub = scn.GetLSCard("leesub");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Vader adds 1, so a prepared 1 totals 2. Leesub's ability is 3, so Light draws none.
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
        // The card is a 1. Vader adds 1. 6 + 2 = 8 against 1: Light owes 7, then 2 attrition. Leesub's forfeit is 3.
        assertEquals(2f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.DS).get(0), 0.001);
        assertEquals(7, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(2, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(leesub);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetLSLostPile().contains(leesub));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ForfeitingForBattleDamageWithNoAttritionDoesNotEarnIt() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Han power 3, ability 3. The trooper is ability 1. Nobody draws destiny, so attrition is 0.
        // 3 against 1: Dark owes 2 battle damage. The trooper's forfeit is 2.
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
        assertTrue(scn.GetDSLostPile().contains(trooper));

        awards.AssertNobodyEarned(ID);
    }
}
