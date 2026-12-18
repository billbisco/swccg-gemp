package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Dark's Cloud City Utinni and Immediate Effects on Light's Luke Skywalker (1_19, power 3, ability 4).
 * <ul>
 *   <li>The Emperor's Prize (5_124, Dark Utinni Effect): "If Luke was just 'frozen,' deploy on Emperor or Detention
 *   Block Corridor. Target Luke and Vader. ..." Luke is frozen by Carbon-Freezing (5_114) at Cloud City: Carbonite
 *   Chamber (5_166, adds 2 while Dark controls it) with Carbonite Chamber Console (5_107, adds 3) and two Ugnaughts
 *   (5_105, each adds 1 at the chamber): destiny 4 + 7 = 11 &gt; 10. Emperor Palpatine (9_109) and Darth Vader (1_168)
 *   wait at Dark's Tatooine: Marketplace.</li>
 *   <li>I Am Your Father (5_118, Dark Immediate Effect): "If Vader just won a battle or duel against a Luke of ability
 *   &lt; 6, deploy on Luke." Darth Vader (power 6) battles at the Marketplace.</li>
 * </ul>
 * Han Solo (1_11) stands in for Luke in the near misses.
 */
final class LukeTable {
    private LukeTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("chamber", "5_166");
                    put("freezing", "5_114");
                    put("console", "5_107");
                    put("ugnaught1", "5_105");
                    put("ugnaught2", "5_105");
                    put("prize", "5_124");
                    put("emperor", "9_109");
                    put("vader", "1_168");
                    put("father", "5_118");
                }});
    }

    /**
     * Dark's control phase: Carbon-Freezing on Light's {@code captive} (escorted by the Stormtrooper at the Carbonite
     * Chamber) with destiny 4 + 7 = 11. Stops at Dark's response to the freezing, before Light loses 8 Force.
     */
    static void freeze(VirtualTableScenario scn, PhysicalCardImpl captive) {
        var chamber = scn.GetDSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scn.GetDSCard("freezing"), scn.GetDSCard("console"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("stormtrooper"), scn.GetDSCard("ugnaught1"), scn.GetDSCard("ugnaught2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetDSCard("vader"));
        scn.CaptureCardWith(scn.GetDSCard("stormtrooper"), captive);
        scn.MoveCardsToDSHand(scn.GetDSCard("prize"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.PrepareDSDestiny(4);

        scn.DSUseCardAction(scn.GetDSCard("freezing"), "Perform Carbon-Freezing");
        scn.DSChooseCard(captive);
        scn.PassResponses("Perform Carbon-Freezing");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        scn.PassResponses("DRAWING_DESTINY_COMPLETE");
        scn.PassResponses("ATTACH_FROM_TABLE");
        // Light passes first; then Dark may respond to the freezing.
        scn.LSPass();
        scn.DSExpectDecision("Optional responses");
    }

    /** After {@link #freeze} of Luke: Dark deploys The Emperor's Prize on the Emperor, targeting Luke and Vader. */
    static void emperorsPrize(VirtualTableScenario scn) {
        scn.DSPlayCard(scn.GetDSCard("prize"));
        scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        loseEightForce(scn);
    }

    /** The rest of Carbon-Freezing: Light loses 8 Force from the Reserve Deck. */
    static void loseEightForce(VirtualTableScenario scn) {
        int reserve = scn.GetLSReserveDeckCount();
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 8, scn.GetLSReserveDeckCount());
    }

    /**
     * Dark's Darth Vader (power 6) battles Light's {@code opponent} (power 3) at the Marketplace without battle destiny.
     * Stops right after the battle result is determined.
     */
    static void vaderWinsABattleAgainst(VirtualTableScenario scn, PhysicalCardImpl opponent) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, opponent, scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("father"));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        assertEquals(6, scn.GetDSTotalPower());
        assertEquals(3, scn.GetLSTotalPower());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
    }

    /** The rest of that battle: Light pays its 3 battle damage (6 against 3) from the Reserve Deck. */
    static void lightPaysThreeBattleDamage(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(3, scn.GetUnpaidLSBattleDamage());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
    }

    /** After {@link #vaderWinsABattleAgainst} Luke: Dark deploys I Am Your Father on Luke; Light pays its battle damage. */
    static void iAmYourFather(VirtualTableScenario scn) {
        scn.DSExpectDecision("Battle winner and loser determined");
        scn.DSPlayCard(scn.GetDSCard("father"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        lightPaysThreeBattleDamage(scn);
    }
}
