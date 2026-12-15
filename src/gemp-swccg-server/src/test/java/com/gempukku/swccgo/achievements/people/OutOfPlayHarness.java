package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

/**
 * Duels whose loser is placed out of play.
 * <ul>
 *   <li>The Circle Is Now Complete (1_271, Dark): "If Vader and Obi-Wan are present at same site, use 1 Force to
 *   initiate a duel between them. Compare their power ... Loser (lowest total) of duel is placed out of play."
 *   Darth Vader (1_168) power 6, Obi-Wan Kenobi (1_021) power 5.</li>
 *   <li>You'll Find I'm Full Of Surprises (11_041, Light): "If Luke and Vader present at same site, use 1 Force to
 *   initiate a duel between them. Draw destiny. Opponent draws two destiny. Both players add power. Loser is placed out
 *   of play." Luke Skywalker (1_019) power 3.</li>
 * </ul>
 */
final class OutOfPlayHarness {
    private OutOfPlayHarness() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_021");
                    put("luke", "1_019");
                    put("surprises", "11_041");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("circle", "1_271");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark's deploy phase: The Circle Is Now Complete with Vader (6) and Obi-Wan (5). Obi-Wan loses. */
    static void circleIsNowComplete(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);

        scn.DSPlayCard(scn.GetDSCard("circle"));
        scn.DSExpectDecision("Choose Light Side character");
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.DSExpectDecision("Choose Dark Side character");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponsesUntil("Choose Deploy action");
    }

    /** Light's deploy phase: Full Of Surprises with Luke (3 + {@code lukeDestiny}) and Vader (6 + 0 + 1 = 7). */
    static void fullOfSurprises(VirtualTableScenario scn, int lukeDestiny) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("surprises"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.PrepareLSDestiny(lukeDestiny);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(0);

        scn.LSPlayCard(scn.GetLSCard("surprises"));
        scn.LSExpectDecision("Choose Dark Side character");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.LSExpectDecision("Choose Light Side character");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("Choose Deploy action");
    }
}
