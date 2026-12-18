package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * Hidden Base / Systems Will Slip Through Your Fingers, flipped and then 'probed', as the Objectives group's Systems
 * Will Slip Through Your Fingers test flips it.
 * <p>
 * Hidden Base is deployed by its own startup text: Rendezvous Point, and Alderaan (outside the deck) placed face
 * down as the 'Hidden Base'. Light deploys Kessel, Tatooine, Yavin 4, Corellia, Endor (battlegrounds) and its own
 * Alderaan from hand and flips it. The back side: "At each system opponent occupies during any deploy phase, opponent
 * may 'probe' there by placing one card from hand face down beneath that system. Place out of play if 'Hidden Base'
 * system is 'probed.'" Dark's Stalker (an Imperial-class Star Destroyer, permanent pilot) occupies the system Dark
 * probes; Dark holds one Stormtrooper to probe with.
 */
final class HiddenBase {
    private static final List<String> SYSTEMS = List.of("kessel", "tatooine", "yavin", "corellia", "endor", "alderaan");

    private HiddenBase() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "1_121"); // Alderaan
                    put("kessel", "1_126"); // Kessel
                    put("tatooine", "1_127"); // Tatooine
                    put("yavin", "1_135"); // Yavin 4
                    put("corellia", "2_61"); // Corellia
                    put("endor", "8_68"); // Endor
                }},
                new HashMap<>() {{
                    put("stalker", "3_152"); // Stalker
                }},
                20,
                20,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("objective", "7_136"); // Hidden Base / Systems Will Slip Through Your Fingers
                            put("rendezvous", "7_123"); // Rendezvous Point
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                        // Rendezvous Point and the 'Hidden Base' are the only choices: no decisions.
                    }
                },
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("hidden", "1_121"); // Alderaan, outside the deck: the 'Hidden Base'
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Light deploys the six systems from hand in its deploy phase (Dark passes after each) and flips Hidden Base. */
    static void flip(VirtualTableScenario scn) {
        for (String name : SYSTEMS)
            scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String name : SYSTEMS) {
            scn.LSDeployLocation(scn.GetLSCard(name));
            scn.PassAllResponses();
            scn.DSPass();
        }
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    /** Stalker at {@code system}; in Dark's next deploy phase Dark probes there with a Stormtrooper from hand. */
    static void probe(VirtualTableScenario scn, String system) {
        var target = scn.GetLSCard(system);
        scn.MoveCardsToLocation(target, scn.GetDSCard("stalker"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetLSCard("objective"), "'Probe' a system");
        // The Stormtrooper is Dark's only card in hand, so it goes beneath the system with no choice to make.
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }
}
