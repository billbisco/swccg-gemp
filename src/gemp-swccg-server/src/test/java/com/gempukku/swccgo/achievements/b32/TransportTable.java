package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.Map;

/**
 * 'Transports' and their answers, between the two starting sites (Light: Cloud City: Chasm Walkway, Dark: Tatooine:
 * Marketplace).
 * <ul>
 *     <li>Nabrun Leids (1_97, Light) and Elis Helrot (1_243, Dark): "At any time (except during battle), target any or
 *     all of your characters at one site to 'transport' (relocate) to any one other site. Draw destiny. Use that much
 *     Force to 'transport' ..."</li>
 *     <li>Oo-ta Goo-ta, Solo? (2_137, Dark): "If Nabrun Leids just completed a transport, use 2 Force. Nabrun is lost
 *     and all Rebels transported are captured." Darth Vader (1_168) waits at the Marketplace to seize them.</li>
 *     <li>Quite A Mercenary (2_55, Light): "If Elis Helrot just completed a transport, use 2 Force. Elis and all
 *     character transported are lost."</li>
 * </ul>
 * Light transports Han Solo (1_11, a Rebel) or Talz (1_31, not a Rebel); Dark transports a Stormtrooper (1_194).
 */
final class TransportTable {
    private TransportTable() {
    }

    static VirtualTableScenario table() {
        var scn = B32Table.open(
                Map.of("nabrun", "1_97", "han", "1_11", "talz", "1_31", "quite", "2_55"),
                Map.of("elis", "1_243", "oota", "2_137", "vader", "1_168", "storm", "1_194"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        return scn;
    }

    /**
     * In Light's control phase, Nabrun Leids transports {@code character} from Chasm Walkway to the Marketplace
     * (destiny 0, so it costs nothing). Dark holds Oo-ta Goo-ta, Solo? and 2 Force.
     */
    static void nabrunTransports(VirtualTableScenario scn, PhysicalCardImpl character) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), character);
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
        scn.MoveCardsToDSHand(scn.GetDSCard("oota"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(scn.GetLSCard("nabrun"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSChooseCard(character);
        scn.PassAllResponses();
        scn.LSChooseYes();
        scn.PassResponses("Playing");
        scn.PassResponses("RELOCATING_BETWEEN_LOCATIONS");
        scn.DSExpectDecision("Relocated");
    }

    /**
     * In Dark's control phase, Elis Helrot transports the Stormtrooper from the Marketplace to Chasm Walkway (destiny
     * 0). Light holds Quite A Mercenary and 2 Force.
     */
    static void elisTransportsStormtrooper(VirtualTableScenario scn) {
        var storm = scn.GetDSCard("storm");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), storm);
        scn.MoveCardsToDSHand(scn.GetDSCard("elis"));
        scn.MoveCardsToLSHand(scn.GetLSCard("quite"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(scn.GetDSCard("elis"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.DSChooseCard(storm);
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassResponses("Playing");
        scn.PassResponses("RELOCATING_BETWEEN_LOCATIONS");
        scn.LSExpectDecision("Relocated");
    }
}
