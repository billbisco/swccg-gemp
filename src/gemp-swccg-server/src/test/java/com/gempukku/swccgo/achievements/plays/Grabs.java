package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Light plays The Bith Shuffle (shuffle any player's Reserve Deck, Lost Pile or Used Pile). Dark's There'll Be Hell
 * To Pay (a grabber: use 3 Force to deploy on table and stack one just-played Interrupt here) grabs it. Once a Bith
 * Shuffle is stacked there, Light must first stack each new Bith Shuffle on it as well (+1 Force for each one there).
 */
final class Grabs {
    private Grabs() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("bith1", "1_115");
                    put("bith2", "1_115");
                    put("bith3", "1_115");
                }},
                new HashMap<>() {{
                    put("hell", "2_128");
                }});
    }

    static void setUp(VirtualTableScenario scn) {
        scn.MoveCardsToHand(scn.GetLSCard("bith1"), scn.GetLSCard("bith2"), scn.GetLSCard("bith3"), scn.GetDSCard("hell"));
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);
    }

    /** Light plays The Bith Shuffle on its own Reserve Deck and Dark deploys There'll Be Hell To Pay to grab it. */
    static void darkGrabsTheFirst(VirtualTableScenario scn) {
        var bith = scn.GetLSCard("bith1");
        scn.LSPlayCard(bith);
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.DSPlayCard(scn.GetDSCard("hell"));
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, bith.getZone());
        assertEquals(scn.GetDSCard("hell"), bith.getStackedOn());
    }

    /** Light lets its Bith Shuffle resolve: Dark does not grab it. */
    static void darkLetsItResolve(VirtualTableScenario scn) {
        var bith = scn.GetLSCard("bith1");
        scn.LSPlayCard(bith);
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_USED_PILE, bith.getZone());
    }

    /** Light plays another Bith Shuffle; There'll Be Hell To Pay stacks it before it resolves. */
    static void nextOneIsGrabbed(VirtualTableScenario scn, PhysicalCardImpl bith) {
        scn.DSPass();
        scn.LSPlayCard(bith);
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, bith.getZone());
    }
}
