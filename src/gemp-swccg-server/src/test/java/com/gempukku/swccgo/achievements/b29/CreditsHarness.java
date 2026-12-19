package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Starting credits (Premiere - Reflections Gold, budget 5), the way the pregame tests play them: after the starting
 * location each player is offered the Reflections Gold cards in their Reserve Deck that print credits and buys opening-hand
 * cards with them (Light first, then Dark). The rest of the hand is drawn at random afterwards.
 */
final class CreditsHarness {
    private CreditsHarness() {
    }

    /** A Premiere - Reflections Gold game with a 5-credit budget. Attach the recorder, then call {@link #start}. */
    static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        var scn = new VirtualTableScenario(
                new HashMap<>(light),
                new HashMap<>(dark),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "premiere_reflections_gold"
        );
        scn.gameState().setStartingCredits(5);
        return scn;
    }

    /** Starts the game; it stops at Light's credit purchase (the opening hands are not reset). */
    static void start(VirtualTableScenario scn) {
        scn.StartGame(false);
        scn.LSExpectDecision("Choose opening-hand cards costing at most 5 credits");
    }

    /** Light buys the named cards (an empty list buys nothing). */
    static void lightBuys(VirtualTableScenario scn, String... keys) {
        scn.LSDecided(choice(scn, scn.LS, keys));
    }

    /** Dark buys the named cards (an empty list buys nothing); the opening hands are then filled. */
    static void darkBuys(VirtualTableScenario scn, String... keys) {
        scn.DSExpectDecision("Choose opening-hand cards costing at most 5 credits");
        scn.DSDecided(choice(scn, scn.DS, keys));
        for (String key : keys)
            assertEquals(Zone.HAND, scn.GetDSCard(key).getZone());
    }

    /** The decision answer naming each card by its place in the offered list (each test buys distinct blueprints). */
    private static String choice(VirtualTableScenario scn, String player, String... keys) {
        var decision = scn.GetAwaitingDecision(player);
        var offered = decision.getDecisionParameters().get("blueprintId");
        List<String> picks = new ArrayList<>();
        for (String key : keys) {
            var card = player.equals(scn.LS) ? scn.GetLSCard(key) : scn.GetDSCard(key);
            int index = List.of(offered).indexOf(card.getBlueprintId(true));
            assertTrue("not offered: " + key, index >= 0);
            picks.add("temp" + index);
        }
        return String.join(",", picks);
    }
}
