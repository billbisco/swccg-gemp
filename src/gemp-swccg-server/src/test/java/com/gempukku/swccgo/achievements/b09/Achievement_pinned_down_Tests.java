package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Pinned Down (pinned-down), Battle, 5 points, Generic.
 * Catalog wording: "Your Outflank or Firefight adds a battle destiny, and you win that battle."
 * <p>
 * Three Endor sites in a row: Dense Forest, Forest Clearing, Great Forest. The battle is at Forest Clearing, and the
 * player has a weapon at each neighbour, so Outflank (Dark) or Firefight (Light) adds 3 to total power and one battle
 * destiny. The battles then go to damage without battle destiny draws, so power alone decides.
 */
public class Achievement_pinned_down_Tests {
    private static final String ID = "pinned-down";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                    put("rebel2", "1_28");
                    put("luke", "1_19");        // Luke Skywalker, power 3
                    put("cannon1", "3_77");     // Medium Repeating Blaster Cannon: deploys on a site
                    put("cannon2", "3_77");
                    put("firefight", "8_50");
                }},
                new HashMap<>() {{
                    put("dense", "8_162");      // Endor: Dense Forest
                    put("clearing", "8_164");   // Endor: Forest Clearing
                    put("great", "8_165");      // Endor: Great Forest
                    put("trooper", "1_194");    // Stormtrooper, power 1
                    put("eweb1", "3_159");      // E-web Blaster: deploys on any site
                    put("eweb2", "3_159");
                    put("outflank", "8_150");
                }});
    }

    @Test
    public void PinnedDownCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Pinned Down", row.name());
        assertEquals("Your Outflank or Firefight adds a battle destiny, and you win that battle.", row.description());
        assertEquals(5, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void OutflankAddingDestinyInABattleDarkWinsEarnsItForDarkOnly() {
        var scn = table();
        var clearing = endor(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("dense"), scn.GetDSCard("eweb1"));
        scn.MoveCardsToLocation(scn.GetDSCard("great"), scn.GetDSCard("eweb2"));
        scn.MoveCardsToLocation(clearing, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        var awards = AchievementRecorder.attach(scn);

        darkOutflanks(scn, clearing);
        // 1 + 3 = 4 against the Rebel Trooper's 1: Light owes 3.
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FirefightAddingDestinyInABattleLightWinsEarnsItForLightOnly() {
        var scn = table();
        var clearing = endor(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("dense"), scn.GetLSCard("cannon1"));
        scn.MoveCardsToLocation(scn.GetDSCard("great"), scn.GetLSCard("cannon2"));
        scn.MoveCardsToLocation(clearing, scn.GetLSCard("rebel"), scn.GetDSCard("trooper"));
        var awards = AchievementRecorder.attach(scn);
        var firefight = scn.GetLSCard("firefight");
        scn.MoveCardsToLSHand(firefight);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSStartBattleAndSkipToWeaponsSegment(clearing);
        scn.LSPlayCard(firefight, "Add 3 to total power and add one battle destiny");
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        // 1 + 3 = 4 against the Stormtrooper's 1: Dark owes 3.
        assertEquals(3, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void OutflankAddingDestinyInABattleDarkLosesDoesNotEarnIt() {
        var scn = table();
        var clearing = endor(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("dense"), scn.GetDSCard("eweb1"));
        scn.MoveCardsToLocation(scn.GetDSCard("great"), scn.GetDSCard("eweb2"));
        scn.MoveCardsToLocation(clearing, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"), scn.GetLSCard("luke"));
        var awards = AchievementRecorder.attach(scn);

        darkOutflanks(scn, clearing);
        // 1 + 3 = 4 against Luke and two Rebel Troopers' 5: Dark owes 1, and forfeits the Stormtrooper (forfeit 1) for it.
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    /** Starts the game with the three Endor sites in a row and returns Forest Clearing, the middle one. */
    private static com.gempukku.swccgo.game.PhysicalCardImpl endor(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dense"));
        scn.MoveLocationToTable(scn.GetDSCard("clearing"));
        scn.MoveLocationToTable(scn.GetDSCard("great"));
        return scn.GetDSCard("clearing");
    }

    /** Dark battles at {@code site}, plays Outflank for +3 power and one battle destiny, and skips to damage. */
    private static void darkOutflanks(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site) {
        var outflank = scn.GetDSCard("outflank");
        scn.MoveCardsToDSHand(outflank);
        scn.DSActivateForceCheat(1);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(outflank, "Add 3 to total power and add one battle destiny");
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
    }
}
