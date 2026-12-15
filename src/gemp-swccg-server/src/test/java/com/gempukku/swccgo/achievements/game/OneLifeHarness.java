package com.gempukku.swccgo.achievements.game;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.GameState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/** Puts each seat's Reserve Deck, Force Pile and Used Pile at an exact Life Force, then ends the game. */
final class OneLifeHarness {
    private OneLifeHarness() {
    }

    static VirtualTableScenario start() {
        VirtualTableScenario scn = new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>(),
                2,
                2,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        return scn;
    }

    /** Life Force is Reserve Deck + Force Pile + Used Pile. */
    static int lifeForce(VirtualTableScenario scn, String player) {
        GameState state = scn.game().getGameState();
        return state.getReserveDeckSize(player) + state.getForcePileSize(player) + state.getUsedPile(player).size();
    }

    static void leave(VirtualTableScenario scn, String player, int keep) {
        List<PhysicalCardImpl> cards = new ArrayList<>();
        for (PhysicalCard card : scn.GetReserveDeck(player))
            cards.add((PhysicalCardImpl) card);
        for (PhysicalCard card : scn.GetForcePile(player))
            cards.add((PhysicalCardImpl) card);
        for (PhysicalCard card : scn.GetUsedPile(player))
            cards.add((PhysicalCardImpl) card);
        for (int i = keep; i < cards.size(); i++)
            scn.MoveCardsToTopOfLostPile(player, cards.get(i));
        assertEquals(keep, lifeForce(scn, player));
    }
}
