package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Bodyguard (bodyguard), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle you are defending in which your Chokk and your alien leader both take part."
 * <p>
 * Chokk (Coruscant), power 4: "Each of your alien leaders present is defense value +2. Power +3 while defending a
 * battle." Ephant Mon (Jabba's Palace) is an alien leader, power 2. A Rebel Trooper (power 1) attacks them at Dark's
 * Tatooine: Marketplace. No battle destiny is drawn.
 */
public class Achievement_bodyguard_Tests {
    private static final String ID = "bodyguard";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                }},
                new HashMap<>() {{
                    put("chokk", "12_99");      // Chokk
                    put("ephant", "6_101");     // Ephant Mon, alien leader
                    put("rodian", "2_104");     // Rodian, not a leader
                }});
    }

    @Test
    public void BodyguardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Bodyguard", row.name());
        assertEquals("You win a battle you are defending in which your Chokk and your alien leader both take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ChokkAndEphantMonDefendingAndWinningEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"), scn.GetDSCard("chokk"), scn.GetDSCard("ephant"));

        // Light attacks: Chokk 4 + 3 (defending) + Ephant Mon 2 = 9 against 1. Light owes 8.
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        assertEquals(8, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ChokkAndARodianDefendingDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"), scn.GetDSCard("chokk"), scn.GetDSCard("rodian"));

        // The Rodian is no leader. Chokk 4 + 3 + Rodian 2 = 9 against 1: Light owes 8.
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        assertEquals(8, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ChokkAndEphantMonAttackingAndWinningDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"), scn.GetDSCard("chokk"), scn.GetDSCard("ephant"));

        // Dark initiates: Chokk gets no defending bonus. 4 + 2 = 6 against 1: Light owes 5.
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        assertEquals(5, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());

        awards.AssertNobodyEarned(ID);
    }
}
