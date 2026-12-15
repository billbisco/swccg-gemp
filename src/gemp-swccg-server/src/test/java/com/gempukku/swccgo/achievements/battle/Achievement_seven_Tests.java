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
 * Seven, Battle group, 5 points.
 * Catalog wording: "You draw a battle destiny totaling 7, modifiers included."
 * A printed 7 counts. Vader adds 1 to each of his battle destiny draws, so a 6 totals 7.
 */
public class Achievement_seven_Tests {
    private static final String ID = "seven";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("leia", "1_017");
                    put("droid", "1_018");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("miner", "1_186");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SevenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Seven", row.name());
        assertEquals("You draw a battle destiny totaling 7, modifiers included.", row.description());
        assertEquals(5, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void APrintedSevenEarnsSevenForTheDrawerOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Luke's ability is 4, so he draws the normal 1. Tarkin's ability is 3 and the droid's is 0, so Dark draws none.
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tarkin"), scn.GetDSCard("miner"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(7);

        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(7f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.LS).get(0), 0.001);
        // 3 + 7 = 10 against Tarkin 4 + the droid's 0: Dark owes 6, then 7 attrition. Forfeit 6 then 4.
        assertEquals(6, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(7, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("tarkin"));
        assertEquals(1, scn.GetUnpaidDSAttrition());
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("miner"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        awards.AssertEarned(scn.DS, "their-seven");
    }

    @Test
    public void VaderDrawingASixTotalsSeven() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Leia's ability is 3 and the droid's is 0, so Light is not offered a draw.
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("leia"), scn.GetLSCard("droid"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(6);

        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        // The card is a 6. Vader adds 1. The recorded total is 7.
        assertEquals(7f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.DS).get(0), 0.001);
        // 6 + 7 = 13 against Leia 3 + the droid's 0: Light owes 10, then 7 attrition. Forfeit 6 then 4.
        assertEquals(10, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(7, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("leia"));
        assertEquals(1, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("droid"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderDrawingAFiveTotalsSixAndEarnsNothing() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("leia"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(5);

        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(6f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.DS).get(0), 0.001);
        // 6 + 6 = 12 against 3: Light owes 9, then 6 attrition. Leia's forfeit is 6.
        assertEquals(9, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(6, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned("their-seven");
    }
}
