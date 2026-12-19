package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * We've Got To Give Them More Time (weve-got-to-give-them-more-time), People, 3 points, Light Side.
 * Catalog wording: "You win a battle at a system in which your First Officer Thaneespi pilots a Star Cruiser with
 * another Mon Calamari pilot aboard."
 * <p>
 * First Officer Thaneespi (Death Star II): "When piloting a Star Cruiser with another Mon Calamari pilot aboard, unless
 * opponent has total ability > 6 piloting here, reset opponent's total battle destiny here to 0." Light's Mon Calamari
 * Star Cruiser (power 7) at Kiffex battles Black 3 piloted by DS-61-2 (power 1 + 3 = 4). Neither side draws battle
 * destiny.
 */
public class Achievement_weve_got_to_give_them_more_time_Tests {
    private static final String ID = "weve-got-to-give-them-more-time";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("kiffex", "6_83");      // Kiffex (system)
                    put("cruiser", "9_79");     // Mon Calamari Star Cruiser
                    put("thaneespi", "9_12");   // First Officer Thaneespi (Mon Calamari), adds 3 to a capital starship
                    put("ackbar", "9_6");       // Admiral Ackbar (Mon Calamari), adds 3 to a capital starship
                    put("han", "1_11");         // Han Solo (Corellian), adds 2
                }},
                new HashMap<>() {{
                    put("black3", "1_300");     // Black 3, power 1
                    put("ds612", "1_173");      // DS-61-2, adds 3
                }});
    }

    @Test
    public void WeveGotToGiveThemMoreTimeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We've Got To Give Them More Time", row.name());
        assertEquals("You win a battle at a system in which your First Officer Thaneespi pilots a Star Cruiser with another Mon Calamari pilot aboard.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }

    /** Light battles at Kiffex with Thaneespi and {@code copilot} piloting the Star Cruiser; Dark owes {@code damage}. */
    private static void lightWinsAtKiffex(VirtualTableScenario scn, PhysicalCardImpl copilot, int damage) {
        var kiffex = scn.GetLSCard("kiffex");
        var cruiser = scn.GetLSCard("cruiser");
        scn.MoveLocationToTable(kiffex);
        scn.MoveCardsToLocation(kiffex, cruiser, scn.GetDSCard("black3"));
        scn.BoardAsPilot(cruiser, scn.GetLSCard("thaneespi"), copilot);
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("ds612"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.LSInitiateBattle(kiffex);
        scn.SkipToDamageSegment(false);
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void ThaneespiAndAckbarPilotingTheStarCruiserWinningEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // 7 + 3 (Thaneespi) + 3 (Ackbar) = 13 against 4: Dark owes 9.
        lightWinsAtKiffex(scn, scn.GetLSCard("ackbar"), 9);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ThaneespiWithHanSoloAboardDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Han Solo is a pilot but not a Mon Calamari. 7 + 3 + 2 = 12 against 4: Dark owes 8.
        lightWinsAtKiffex(scn, scn.GetLSCard("han"), 8);

        awards.AssertNobodyEarned(ID);
    }
}
