package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Prepare Your Troops (prepare-your-troops), Battle, 3 points, Generic.
 * Catalog wording: "Your Imperial Command or Rebel Leadership helps your general in a battle at a site, and you win
 * that battle."
 * <p>
 * Either battle option counts as help: "add one battle destiny" (Imperial Command here) or "prevent opponent from
 * drawing more than one battle destiny" (Rebel Leadership here). The battles then go to damage without battle destiny,
 * so power alone decides.
 */
public class Achievement_prepare_your_troops_Tests {
    private static final String ID = "prepare-your-troops";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rieekan", "3_10");     // General Carlist Rieekan, power 2
                    put("leadership", "9_54");  // Rebel Leadership
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                    put("luke", "1_19");        // Luke Skywalker, power 3
                }},
                new HashMap<>() {{
                    put("veers", "3_87");       // General Veers, power 3
                    put("command", "9_137");    // Imperial Command
                    put("trooper", "1_194");    // Stormtrooper, power 1
                }});
    }

    @Test
    public void PrepareYourTroopsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Prepare Your Troops", row.name());
        assertEquals("Your Imperial Command or Rebel Leadership helps your general in a battle at a site, and you win that battle.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ImperialCommandAddingDestinyForVeersAndWinningEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("veers"), scn.GetLSCard("rebel"));

        darkBattlesWithImperialCommand(scn, site);
        // Veers 3 against the Rebel Trooper's 1: Light owes 2.
        assertEquals(2, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void RebelLeadershipLimitingDarksDestinyForRieekanAndWinningEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var leadership = scn.GetLSCard("leadership");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("rieekan"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(leadership);

        scn.SkipToLSTurn(com.gempukku.swccgo.common.Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSPlayCard(leadership, "Limit opponent to one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyLimit());
        scn.SkipToDamageSegment(false);
        // Rieekan 2 against the Stormtrooper's 1: Dark owes 1.
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ImperialCommandForVeersInABattleDarkLosesDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("veers"), scn.GetLSCard("rebel"), scn.GetLSCard("luke"));

        darkBattlesWithImperialCommand(scn, site);
        // Veers 3 against Luke and the Rebel Trooper's 4: Dark owes 1.
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    /** Dark battles at {@code site}, plays Imperial Command to add one battle destiny, and skips to damage. */
    private static void darkBattlesWithImperialCommand(VirtualTableScenario scn, PhysicalCardImpl site) {
        var command = scn.GetDSCard("command");
        scn.MoveCardsToDSHand(command);
        scn.DSActivateForceCheat(1);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(command, "Add one battle destiny");
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
    }
}
