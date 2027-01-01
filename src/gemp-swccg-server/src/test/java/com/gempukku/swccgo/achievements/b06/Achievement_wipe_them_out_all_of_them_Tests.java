package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Wipe Them Out, All Of Them (wipe-them-out-all-of-them), People, 3 points, Dark Side.
 * Catalog wording: "Your Darth Sidious adds a battle destiny in a battle your Neimoidian is in."
 * <p>
 * Darth Sidious: "While on Coruscant, may use 1 Force to add one battle destiny in a battle your Neimoidian is in."
 * Dark battles a Rebel Trooper at Coruscant: Docking Bay with Darth Sidious and a Neimoidian Pilot. Both players
 * then decline their battle destiny, so power alone decides: Sidious 5 + Neimoidian Pilot 0 against 1.
 */
public class Achievement_wipe_them_out_all_of_them_Tests {
    private static final String ID = "wipe-them-out-all-of-them";
    private static final String ADD_DESTINY = "Add one battle destiny";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("bay", "12_166");       // Coruscant: Docking Bay (Dark)
                    put("sidious", "14_78");    // Darth Sidious
                    put("pilot", "12_111");     // Neimoidian Pilot
                    put("trooper", "1_194");    // Stormtrooper: no Neimoidian
                }});
    }

    /** Dark starts a battle at the Coruscant Docking Bay with Sidious and {@code partner}; Dark is then in the weapons segment. */
    private static PhysicalCardImpl darkStartsBattle(VirtualTableScenario scn, PhysicalCardImpl partner) {
        var bay = scn.GetDSCard("bay");
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetDSCard("sidious"), partner, scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(bay);
        scn.DSExpectDecision("Choose weapons segment action to play or Pass");
        return bay;
    }

    /** Both players decline battle destiny; Dark has {@code draws} draws available. Light owes {@code damage}. */
    private static void declineDestinyAndFinish(VirtualTableScenario scn, int draws, int damage) {
        scn.SkipToPowerSegment();
        assertEquals(draws, scn.GetDSBattleDestinyCount());
        scn.SkipBattleDestinyDraws(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void WipeThemOutAllOfThemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Wipe Them Out, All Of Them", row.name());
        assertEquals("Your Darth Sidious adds a battle destiny in a battle your Neimoidian is in.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void SidiousAddingABattleDestinyBesideANeimoidianEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkStartsBattle(scn, scn.GetDSCard("pilot"));

        scn.DSUseCardAction(scn.GetDSCard("sidious"), ADD_DESTINY);
        scn.LSPass(); // responses to the 1 Force Sidious uses
        scn.DSPass();
        // Sidious's ability 7 gives 1 battle destiny, plus the one he added.
        declineDestinyAndFinish(scn, 2, 4);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SidiousNotUsingHisBattleDestinyDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkStartsBattle(scn, scn.GetDSCard("pilot"));

        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), ADD_DESTINY));
        declineDestinyAndFinish(scn, 1, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SidiousWithoutANeimoidianCannotAddTheDestinyAndDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkStartsBattle(scn, scn.GetDSCard("trooper"));

        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sidious"), ADD_DESTINY));
        // Sidious 5 + Stormtrooper 1 = 6 against 1.
        declineDestinyAndFinish(scn, 1, 5);

        awards.AssertNobodyEarned(ID);
    }
}
