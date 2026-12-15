package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Tallon Roll (1_270) between a piloted TIE Fighter and an X-wing at one system.
 * The TIE's permanent pilot makes it a legal TIE/ln. Dark totals destiny, power and maneuver.
 * Light totals destiny and power.
 */
final class TallonRollHarness {
    private TallonRollHarness() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("tallon", "1_270");
                    put("tie", "1_304");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Destiny 7 against 0. The X-wing is lost. */
    static void playSuccess(VirtualTableScenario scn) {
        PhysicalCardImpl[] ships = roll(scn, 7, 0, false);
        assertEquals(Zone.TOP_OF_LOST_PILE, ships[1].getZone());
    }

    /**
     * Dark's Reserve Deck is empty, so Dark's destiny draw fails. The card then loses Dark's starfighter
     * and the roll is not successful.
     */
    static void playFailedDraw(VirtualTableScenario scn) {
        PhysicalCardImpl[] ships = roll(scn, 0, 0, true);
        assertEquals(Zone.TOP_OF_LOST_PILE, ships[0].getZone());
    }

    private static PhysicalCardImpl[] roll(VirtualTableScenario scn, int darkDestiny, int lightDestiny, boolean emptyDarkReserve) {
        PhysicalCardImpl tie = scn.GetDSCard("tie");
        PhysicalCardImpl xwing = scn.GetLSCard("xwing");
        PhysicalCardImpl system = scn.GetDSStartingLocation();

        scn.MoveCardsToLocation(system, tie, xwing);
        scn.MoveCardsToDSHand(scn.GetDSCard("tallon"));
        if (!emptyDarkReserve)
            scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareLSDestiny(lightDestiny);
        scn.SkipToDSTurn(Phase.CONTROL);
        if (emptyDarkReserve) {
            for (PhysicalCard card : new ArrayList<PhysicalCard>(scn.GetReserveDeck(scn.DS)))
                scn.MoveCardsToTopOfLostPile(scn.DS, (PhysicalCardImpl) card);
        }

        scn.DSPlayCard(scn.GetDSCard("tallon"));
        scn.DSChooseCard(tie);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        return new PhysicalCardImpl[] { tie, xwing };
    }
}
