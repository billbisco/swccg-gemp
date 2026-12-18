package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The Take Your Father's Place duel, played the way the card test (Card_9_151_Tests) plays it.
 * <p>
 * Bring Him Before Me is deployed by its own startup text (Throne Room, Insignificant Rebellion, Your Destiny). Vader
 * (ability 6) and the Emperor are in the Throne Room; Luke Skywalker (ability 4) arrives there, is captured and seized
 * by Vader, and the objective flips to Take Your Father's Place. In Dark's control phase Dark initiates the
 * Luke/Vader duel: "Each player draws two destiny. Add ability. Highest total wins. If Vader wins, opponent loses
 * 3 Force. If Luke wins, shuffle Reserve Deck and draw destiny; if destiny &gt; 12, Luke crosses to Dark Side."
 */
final class FathersPlaceDuel {
    private FathersPlaceDuel() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Luke is captured by Vader in the Throne Room and Bring Him Before Me flips, in Dark's first turn. */
    static void captureLuke(VirtualTableScenario scn) {
        var throne = scn.GetDSCard("throne");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(throne, vader, scn.GetDSCard("emperor"));
        scn.MoveCardsToLocation(throne, luke);
        // The next action lets the game see Luke present with Vader.
        scn.DSActivateMaxForceAndPass();
        scn.PassAllResponses();
        assertTrue(luke.isCaptive());
        assertEquals(vader, luke.getEscort());
        assertTrue(scn.GetDSCard("bhbm").isFlipped());
    }

    /**
     * Dark initiates the duel. Each side draws two destiny: the prepared values, last prepared first. Totals are the
     * two destinies + ability (Vader 6, Luke 4).
     */
    static void duel(VirtualTableScenario scn, int light1, int light2, int dark1, int dark2) {
        scn.PrepareLSDestiny(light1);
        scn.PrepareLSDestiny(light2);
        scn.PrepareDSDestiny(dark1);
        scn.PrepareDSDestiny(dark2);
        scn.DSChooseAction("Initiate a Luke/Vader duel");
        scn.PassAllResponses();
        scn.PassAllResponses();
    }
}
