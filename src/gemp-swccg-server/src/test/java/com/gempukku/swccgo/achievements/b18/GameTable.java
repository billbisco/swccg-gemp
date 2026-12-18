package com.gempukku.swccgo.achievements.b18;

import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.GameState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;

/**
 * The table for the game-result rows. Light's filler is Rebel Trooper (power 1), Dark's is Stormtrooper (power 1).
 * Starting sites: Cloud City: Chasm Walkway (Light) and Tatooine: Marketplace (Dark). Three more sites can be put in
 * the layout: Tatooine: Dune Sea (1_130), Tatooine: Docking Bay 94 (1_291) and Yavin 4: Docking Bay (1_136).
 * Ommni Box (1_262, Dark Used Interrupt: shuffle a pile) and The Bith Shuffle (1_115, Light Used Interrupt: shuffle a
 * pile) are there for the Interrupt row.
 * <p>
 * A game ends the way GEMP ends it, as the catalog's She'll Hold Together tests do: the loser's Life Force (Reserve
 * Deck + Force Pile + Used Pile) is put at 0 and the game checks for depleted Life Force; or the loser concedes.
 */
final class GameTable {
    private GameTable() {
    }

    static VirtualTableScenario table() {
        return table(30, 30);
    }

    static VirtualTableScenario table(int lightFillers, int darkFillers) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bith", "1_115");
                    put("dune", "1_130");
                    put("yavinBay", "1_136");
                }},
                new HashMap<>() {{
                    put("ommni", "1_262");
                    put("bay94", "1_291");
                }},
                lightFillers, darkFillers,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Life Force is Reserve Deck + Force Pile + Used Pile. */
    static int lifeForce(VirtualTableScenario scn, String player) {
        GameState state = scn.game().getGameState();
        return state.getReserveDeckSize(player) + state.getForcePileSize(player) + state.getUsedPile(player).size();
    }

    /** Puts {@code player}'s Life Force at exactly {@code keep}: the rest of the three piles goes to the Lost Pile. */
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

    /** {@code loser}'s Life Force is depleted and the game ends; the other player wins. */
    static void depleted(VirtualTableScenario scn, String loser) {
        assertNull(scn.game().getWinner());
        leave(scn, loser, 0);
        scn.game().checkLifeForceDepleted();
        assertEquals(scn.game().getOpponent(loser), scn.game().getWinner());
    }

    /** Dark wins: Light's Life Force is depleted. */
    static void darkWins(VirtualTableScenario scn) {
        depleted(scn, scn.LS);
    }

    /** Light wins: Dark's Life Force is depleted. */
    static void lightWins(VirtualTableScenario scn) {
        depleted(scn, scn.DS);
    }

    /** {@code winner} keeps exactly {@code keep} Life Force and then wins by depleting the other player. */
    static void winsWith(VirtualTableScenario scn, String winner, int keep) {
        leave(scn, winner, keep);
        depleted(scn, scn.game().getOpponent(winner));
        assertEquals(keep, lifeForce(scn, winner));
    }

    /** The other player concedes, so {@code winner} wins. */
    static void opponentConcedes(VirtualTableScenario scn, String winner) {
        assertNull(scn.game().getWinner());
        scn.game().playerLost(scn.game().getOpponent(winner), GameEndReason.LOSS__CONCEDED);
        assertEquals(winner, scn.game().getWinner());
    }

    /** The five sites: the two starting sites and the three extra sites. */
    static List<PhysicalCardImpl> sites(VirtualTableScenario scn) {
        return List.of(scn.GetDSStartingLocation(), scn.GetLSStartingLocation(), scn.GetLSCard("dune"),
                scn.GetDSCard("bay94"), scn.GetLSCard("yavinBay"));
    }

    /** The extra sites go into the layout, and Stormtrooper i faces Rebel Trooper i (power 1 against 1) at site i. */
    static void troopersFaceOffAtFiveSites(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveLocationToTable(scn.GetDSCard("bay94"));
        scn.MoveLocationToTable(scn.GetLSCard("yavinBay"));
        List<PhysicalCardImpl> sites = sites(scn);
        for (int i = 0; i < sites.size(); i++)
            scn.MoveCardsToLocation(sites.get(i), scn.GetDSFiller(i + 1), scn.GetLSFiller(i + 1));
    }

    /**
     * In {@code player}'s battle phase this turn, that player initiates a battle at each of the first {@code count}
     * sites. Power 1 against 1, nobody draws battle destiny: each battle is a tie and ends with no damage.
     * Force for the battles is activated in the deploy phase, before the battle phase lists its actions.
     */
    static void tieBattles(VirtualTableScenario scn, String player, int count) {
        boolean dark = player.equals(scn.DS);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.ActivateForceCheat(player, count);
        scn.SkipToPhase(Phase.BATTLE);
        List<PhysicalCardImpl> sites = sites(scn);
        for (int i = 0; i < count; i++) {
            if (dark)
                scn.DSInitiateBattle(sites.get(i));
            else
                scn.LSInitiateBattle(sites.get(i));
            scn.SkipToDamageSegment(false);
            assertFalse(scn.IsActiveBattle());
            // The tie is over; the other player acts next in the battle phase, and passes.
            if (dark)
                scn.LSPass();
            else
                scn.DSPass();
        }
    }

    /**
     * Dark's first turn: Stormtroopers 1 and 2 (power 2) battle Rebel Trooper 1 (power 1) at the Marketplace. No battle
     * destiny; Light loses the battle and owes 1 battle damage, paid by forfeiting Rebel Trooper 1 ({@code forfeit})
     * or from the Reserve Deck.
     */
    static void darkWinsABattle(VirtualTableScenario scn, boolean forfeit) {
        var site = scn.GetDSStartingLocation();
        var rebel = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetDSFiller(2), rebel);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        // 2 against 1: Light owes exactly 1.
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        if (forfeit)
            scn.LSPayBattleDamageFromCardInPlay(rebel);
        else
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(!forfeit, rebel.getZone() == Zone.AT_LOCATION);
    }

    /**
     * Dark's first turn: Stormtrooper 1 (power 1) battles Rebel Troopers 1 and 2 (power 2) at the Marketplace. No battle
     * destiny; Dark loses its own battle and owes 1 battle damage, paid by forfeiting Stormtrooper 1 ({@code forfeit})
     * or from the Reserve Deck.
     */
    static void darkLosesABattle(VirtualTableScenario scn, boolean forfeit) {
        var site = scn.GetDSStartingLocation();
        var stormtrooper = scn.GetDSFiller(1);
        scn.MoveCardsToLocation(site, stormtrooper, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        // 1 against 2: Dark owes exactly 1.
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        if (forfeit)
            scn.DSPayBattleDamageFromCardInPlay(stormtrooper);
        else
            scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(!forfeit, stormtrooper.getZone() == Zone.AT_LOCATION);
    }

    /** Dark plays Ommni Box in its first deploy phase and shuffles a pile; Light then passes. */
    static void darkPlaysOmmniBox(VirtualTableScenario scn) {
        var box = scn.GetDSCard("ommni");
        scn.MoveCardsToDSHand(box);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(2);
        scn.DSPlayCard(box);
        scn.DSExpectDecision("Choose card pile");
        scn.DSDecided(scn.DSGetCardChoices().getFirst());
        scn.PassAllResponses();
        assertNotEquals(Zone.HAND, box.getZone());
        scn.LSPass();
    }

    /** Light plays The Bith Shuffle in its first deploy phase and shuffles a pile; Dark then passes. */
    static void lightPlaysBithShuffle(VirtualTableScenario scn) {
        var bith = scn.GetLSCard("bith");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(bith);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.LSPlayCard(bith);
        scn.LSExpectDecision("Choose card pile");
        scn.LSDecided(scn.LSGetCardChoices().getFirst());
        scn.PassAllResponses();
        assertNotEquals(Zone.HAND, bith.getZone());
        scn.DSPass();
    }
}
