package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Imperials lost after a battle Dark lost at Dark's Tatooine: Marketplace. Light's Obi-Wan Kenobi (1_21, power 5),
 * and Luke Skywalker (1_19, power 3) battle Dark's Vader and a Stormtrooper (1_194, power 1, forfeit 2, an Imperial). Nobody draws battle destiny, so Light wins on power alone.
 * <ul>
 *   <li>Report To Lord Vader (4_34, Light Utinni Effect): "If you just won a battle, deploy on Vader. Target an Imperial
 *   involved in that battle. Vader and target are power and forfeit -4. When target reaches Vader, lose Utinni Effect
 *   and draw destiny. If destiny &gt; 2, target lost." The Stormtrooper is already with Vader, so the destiny is drawn
 *   at once.</li>
 *   <li>Apology Accepted (4_137, Dark Used Interrupt): "At the end of any battle phase, lose one of your Imperials of
 *   ability &lt; 6 who survived a battle you lost this turn. Activate Force up to either that character's forfeit value
 *   or the amount of your battle damage in that battle."</li>
 *   <li>Vader (101_5, Premiere Introductory Two-Player Game, power 4): "If in a losing battle, draw destiny. If destiny
 *   &gt; 4, 'choke' (lose) one Imperial present (your choice)."</li>
 * </ul>
 */
final class NeedaTable {
    private NeedaTable() {
    }

    static VirtualTableScenario table() {
        return B21Table.open(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("report", "4_34");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("introVader", "101_5");
                    put("stormtrooper", "1_194");
                    put("apology", "4_137");
                }});
    }

    /**
     * Light's Obi-Wan and Luke battle Darth Vader (power 6) and the Stormtrooper at the Marketplace: 8 against 7, Light
     * wins. Stops where Light may respond to the battle result.
     */
    static void lightBeatsDarthVader(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("report"));
        scn.MoveCardsToDSHand(scn.GetDSCard("apology"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(5);
        scn.LSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        assertEquals(8, scn.GetLSTotalPower());
        assertEquals(7, scn.GetDSTotalPower());
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        scn.LSExpectDecision("Battle winner and loser determined");
    }

    /**
     * After {@link #lightBeatsDarthVader}: Light deploys Report To Lord Vader on Vader, targeting the Stormtrooper, and
     * draws {@code destiny}; then Dark pays its 1 battle damage from the Reserve Deck and the battle ends.
     */
    static void reportOnTheStormtrooper(VirtualTableScenario scn, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("report"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        // 8 against 7: Dark owes 1 battle damage.
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    /** After {@link #lightBeatsDarthVader}: Light does not respond; Dark pays its 1 battle damage and the battle ends. */
    static void battleEnds(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    /**
     * Light's Obi-Wan and Luke (power 8) battle the Introductory Vader (power 4) and the Stormtrooper (power 1) at the
     * Marketplace. Vader is in a losing battle and Dark draws {@code destiny} for his 'choke'. Stops after that draw.
     */
    static void lightBeatsIntroVader(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("introVader"), scn.GetDSCard("stormtrooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.PrepareDSDestiny(destiny);
        scn.LSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        assertEquals(8, scn.GetLSTotalPower());
        assertEquals(5, scn.GetDSTotalPower());
    }

    /**
     * After {@link #battleEnds}: both players pass the rest of Light's battle phase; at its end Dark plays Apology
     * Accepted, loses the Stormtrooper and activates 2 Force (its forfeit 2 is more than its 1 battle damage).
     */
    static void apologyAcceptedLosesTheStormtrooper(VirtualTableScenario scn) {
        scn.DSPass();
        scn.LSPass();
        scn.DSExpectDecision("End of Battle phase");
        scn.DSPlayCard(scn.GetDSCard("apology"));
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponsesUntil("Choose amount of Force to activate");
        scn.DSDecided(2);
        scn.PassAllResponses();
    }

    /** After {@link #lightBeatsIntroVader} with destiny &gt; 4: Dark 'chokes' the Stormtrooper. */
    static void vaderChokesTheStormtrooper(VirtualTableScenario scn) {
        scn.PassAllResponsesUntil("Choose card to be lost");
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
    }
}
