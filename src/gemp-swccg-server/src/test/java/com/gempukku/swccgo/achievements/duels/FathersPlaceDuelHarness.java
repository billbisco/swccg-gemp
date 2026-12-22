package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Take Your Father's Place (9_151, back of Bring Him Before Me): "Once during each of your turns, when Vader, Luke
 * (even as a non-frozen captive) and Emperor are all present at your Throne Room, you may initiate a Luke/Vader duel:
 * Each player draws two destiny. Add ability. Highest total wins. If Vader wins, opponent loses 3 Force. If Luke wins,
 * shuffle Reserve Deck and draw destiny; if destiny &gt; 12, Luke crosses to Dark Side, totally depleting opponent's
 * Life Force."
 * <p>
 * Insignificant Rebellion (9_127, deployed by the objective): "Each time you win a battle, opponent loses 1 Force
 * (cannot be reduced) and stacks lost card here face down. When attempting to cross Luke over (except with Epic Duel),
 * add 3 to total destiny for each card in stack."
 * <p>
 * Dark's Premiere Darth Vader (1_168, ability 6) and Light's Premiere Luke Skywalker (1_19, ability 4) duel in the
 * Throne Room with the Emperor (9_109) present. Luke is Vader's captive: Bring Him Before Me captures him and flips.
 */
public final class FathersPlaceDuelHarness {
    private FathersPlaceDuelHarness() {
    }

    public static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("luke", "1_19")),
                new HashMap<>(Map.of("vader", "1_168", "emperor", "9_109", "kitik", "1_183")),
                30,
                30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        return scn;
    }

    /**
     * Dark wins {@code stacks} battles at Light's site, so Insignificant Rebellion stacks that many cards.
     * Then Vader, Luke and the Emperor are put in the Throne Room: Luke is captured by Vader and the objective flips.
     * Stops in Dark's move phase of that turn.
     */
    public static void setUp(VirtualTableScenario scn, int stacks) {
        var rebellion = scn.GetDSCard("rebellion");
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("kitik"));
        for (int i = 0; i < stacks; i++) {
            // Kitik Keed'kak (power 8) against one Light filler: Dark wins, and Light loses 1 Force to the stack.
            var filler = scn.GetLSFiller(i + 1);
            scn.MoveCardsToLocation(site, filler);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(2);
            scn.DSInitiateBattle(site);
            scn.SkipToDamageSegment(false);
            // Insignificant Rebellion first: Light loses 1 Force, and that card is stacked.
            scn.PassAllResponsesUntil("Choose Force to lose");
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            // Kitik 8 against 1 or 2 Rebel Troopers: Light owes 7, then 6.
            assertEquals(7 - i, scn.GetUnpaidLSBattleDamage());
            scn.LSPayRemainingBattleDamageFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(i + 1, scn.gameState().getStackedCards(rebellion).size());
        }
        assertEquals(stacks, scn.gameState().getStackedCards(rebellion).size());

        if (stacks == 0)
            scn.SkipToDSTurn(Phase.BATTLE);
        var throne = scn.GetDSCard("throne");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(throne, vader, luke, scn.GetDSCard("emperor"));
        // Still Dark's turn: on to its move phase. Luke is captured and the objective flips on the way.
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(luke.isCaptive());
        assertEquals(vader, luke.getEscort());
        assertTrue(scn.GetDSCard("bhbm").isFlipped());
    }

    /**
     * Dark's Reserve Deck is left with three cards: the two duel destinies on top and, under them, the card drawn for
     * the cross-over after the shuffle. Light's two duel destinies go on top of Light's Reserve Deck.
     */
    private static void stackDestinies(VirtualTableScenario scn, int darkFirst, int darkSecond, int crossDestiny,
                                      int lightFirst, int lightSecond) {
        PhysicalCardImpl dark1 = scn.GetDSDestiny(darkFirst);
        PhysicalCardImpl dark2 = scn.GetDSDestiny(darkSecond);
        PhysicalCardImpl cross = scn.GetDSDestiny(crossDestiny);
        for (var card : new ArrayList<>(scn.GetDSReserveDeck())) {
            if (card != dark1 && card != dark2 && card != cross)
                scn.MoveCardsToTopOfDSLostPile((PhysicalCardImpl) card);
        }
        // Last card placed is drawn first.
        scn.MoveCardsToTopOfDSReserveDeck(cross, dark2, dark1);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(lightSecond), scn.GetLSDestiny(lightFirst));
        assertEquals(3, scn.GetDSReserveDeck().size());
    }

    /**
     * In that move phase the destinies are stacked ({@link #stackDestinies}), then Dark initiates the Luke/Vader duel.
     * The caller passes the responses: the game ends if Luke crosses.
     */
    public static void duel(VirtualTableScenario scn, int darkFirst, int darkSecond, int crossDestiny,
                            int lightFirst, int lightSecond) {
        stackDestinies(scn, darkFirst, darkSecond, crossDestiny, lightFirst, lightSecond);
        scn.DSUseCardAction(scn.GetDSCard("bhbm"), "Initiate a Luke/Vader duel");
    }

    /**
     * Two stacked cards, then the duel: Vader 6 + 1 + 0 = 7 against Luke 4 + 6 + 7 = 17, so Luke wins. The cross-over
     * destiny is 7, plus 3 for each stacked card: 13 &gt; 12. Luke crosses to the Dark Side and Light's Life Force is
     * depleted, which ends the game in the middle of the action.
     */
    public static void lukeWinsAndCrosses(VirtualTableScenario scn) {
        setUp(scn, 2);
        duel(scn, 1, 0, 7, 6, 7);
        scn.PassAllResponsesUntilGameEnds();
        assertTrue(scn.GetLSCard("luke").isCrossedOver());
        assertEquals(scn.DS, scn.GetGameWinner());
    }

    /**
     * One stacked card: Luke wins the duel (17 against 7) but the cross-over destiny is 7 + 3 = 10, not more than 12.
     * Luke stays Light's captive and the game goes on.
     */
    public static void lukeWinsButDoesNotCross(VirtualTableScenario scn) {
        setUp(scn, 1);
        duel(scn, 1, 0, 7, 6, 7);
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        var luke = scn.GetLSCard("luke");
        assertTrue(!luke.isCrossedOver());
        assertTrue(luke.isCaptive());
        assertTrue(!scn.GameIsFinished());
    }

    /** No stacked card: Vader 6 + 6 + 7 = 19 against Luke 4 + 0 + 1 = 5. Vader wins and Light loses 3 Force. */
    public static void vaderWins(VirtualTableScenario scn) {
        setUp(scn, 0);
        duel(scn, 6, 7, 2, 0, 1);
        scn.PassAllResponsesUntil("Choose Force to lose");
        int lostBefore = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSLostPileCount() - lostBefore);
        assertTrue(!scn.GetLSCard("luke").isCrossedOver());
    }
}
