package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * Figrin D'an's 'wager' (Light, once each turn during the control phase, use 1 Force): Light draws three destiny,
 * Dark draws two, and the player with the highest total may retrieve a random card from their Lost Pile.
 */
final class Wager {
    private Wager() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("figrin", "1_009");
                }},
                new HashMap<>());
    }

    /** Light makes the wager with its three destiny and Dark's two stacked on the Reserve Decks. */
    static void wager(VirtualTableScenario scn, int light1, int light2, int light3, int dark1, int dark2) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("figrin"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(light1), scn.GetLSDestiny(light2), scn.GetLSDestiny(light3));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(dark1), scn.GetDSDestiny(dark2));
        scn.LSUseCardAction(scn.GetLSCard("figrin"), "wager");
    }

    /** Light's 3 + 4 + 5 = 12 beats Dark's 1 + 2 = 3. Light declines the retrieval. */
    static void lightWins(VirtualTableScenario scn) {
        wager(scn, 3, 4, 5, 1, 2);
        scn.PassAllResponsesUntil("Do you want to retrieve a random card from your Lost Pile?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");
    }

    /** Light's 0 + 1 + 2 = 3 loses to Dark's 6 + 7 = 13. Dark declines the retrieval. */
    static void darkWins(VirtualTableScenario scn) {
        wager(scn, 0, 1, 2, 6, 7);
        scn.PassAllResponsesUntil("Do you want to retrieve a random card from your Lost Pile?");
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action or Pass");
    }

    /** Light's 0 + 1 + 2 = 3 ties Dark's 1 + 2 = 3: no highest total, nobody wins. */
    static void tie(VirtualTableScenario scn) {
        wager(scn, 0, 1, 2, 1, 2);
        scn.PassAllResponsesUntil("Choose Control action or Pass");
    }
}
