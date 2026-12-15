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
 * Their Seven, Battle group, 1 point.
 * Catalog wording: "An opponent draws a battle destiny totaling 7 against you, modifiers included."
 * The opponent of whoever drew the 7. A 6 totaled to 7 by Vader counts. A 5 totaled to 6 does not.
 */
public class Achievement_their_seven_Tests {
    private static final String ID = "their-seven";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("leia", "1_017");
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
    public void TheirSevenCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Their Seven", row.name());
        assertEquals("An opponent draws a battle destiny totaling 7 against you, modifiers included.", row.description());
        assertEquals(1, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void OpponentsPrintedSevenEarnsTheirSevenForDarkSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tarkin"), scn.GetDSCard("miner"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareLSDestiny(7);

        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("forfeit");
        assertEquals(7f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.LS).get(0), 0.001);
        assertEquals(6, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("tarkin"));
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("miner"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void VaderTotallingSevenEarnsTheirSevenForLightSideOnly() {
        var scn = scenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetDSCard("miner"));
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(6);

        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        scn.DSChooseYes();
        // Luke is offered his own draw because his ability is 4. He declines, so only Vader's 6 (total 7) counts.
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny");
        assertEquals(7f, scn.gameState().getBattleState().getBattleDestinyDrawsValues(scn.DS).get(0), 0.001);
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("forfeit");
        // 6 + 7 = 13 against Luke 3 + the droid is Dark's... the miner is Dark. Light is only Luke.
        // 13 against 3: Light owes 10, then 7 attrition. Luke's forfeit is 7.
        assertEquals(10, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        assertEquals(7, scn.GetUnpaidLSAttrition());
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VaderTotallingSixDoesNotEarnTheirSeven() {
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
        assertEquals(9, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
