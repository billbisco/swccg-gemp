package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Bluffs with more than two players: docs/multiplayer-special-cards.md. */
public class SeatsBluffsTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String PLACE = "Place 'bluff card' here", FLIP = "Flip over a 'bluff card' here";

    private SeatsTable table;
    private PhysicalCard bluffs;

    private void setUp(SeatPlan.Mode mode, Side... sides) {
        table = SeatsTable.withCards(mode, "wc96", Collections.singletonMap("p1", "2_150"), sides);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        // p1 may have started with it
        bluffs = Filters.findFirstFromTopLocationsOnTable(table.game, Filters.Bluffs);
        if (bluffs == null)
            bluffs = table.location("p1", "2_150");
    }

    private void bluff(String player) {
        PhysicalCard card = table.state().getReserveDeck(player).get(0);
        table.state().removeCardsFromZone(Collections.singleton(card));
        table.state().stackCard(card, bluffs, true, false, false);
        card.setBluffCard(true);
    }

    private float drain(String player) {
        return table.game.getModifiersQuerying().getForceDrainAmount(table.state(), bluffs, player);
    }

    /** Whether the player is offered this at the next chance in this turn and phase. */
    private boolean isOffered(String turn, Phase phase, String player, String action) {
        table.playTo(turn, phase);
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision(player) != null
                && table.feedback.getAwaitingDecision(player).getText().contains(" action or Pass"), 20));
        assertEquals(turn, table.state().getCurrentPlayerId());
        return table.actions(player).contains(action);
    }

    @Test
    public void InAFreeForAllOnlyWhoPlayedItBluffs() {
        //test1: p1 played Bluffs: p1 alone places and has the bonus; the other Dark player p3 and p2 flip in p1's deploy phase
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, D, L, D);
        assertEquals(Side.DARK, table.state().getSideOfLocation("p1", bluffs));
        assertEquals(Side.LIGHT, table.state().getSideOfLocation("p2", bluffs));
        assertEquals(Side.LIGHT, table.state().getSideOfLocation("p3", bluffs));
        assertEquals(Side.DARK, table.state().getSideOfLocation("p3", table.site()));
        bluff("p1");
        assertEquals(1, drain("p1"), 0);
        assertEquals(0, drain("p3"), 0);
        assertTrue(isOffered("p1", Phase.DEPLOY, "p1", PLACE));
        assertFalse(table.actions("p1").contains(FLIP));
        assertTrue(isOffered("p1", Phase.DEPLOY, "p2", FLIP));
        assertTrue(isOffered("p1", Phase.DEPLOY, "p3", FLIP));
        assertFalse(isOffered("p2", Phase.DEPLOY, "p2", FLIP));
        assertFalse(isOffered("p3", Phase.DEPLOY, "p3", PLACE));
        assertFalse(isOffered("p3", Phase.DEPLOY, "p2", FLIP));
    }

    @Test
    public void EveryTeammateHasBluffCardsOfTheirOwn() throws Exception {
        //test2: 2 against 2, p1 played Bluffs: p3 (here with a Light deck) places too; each has the bonus for their own cards,
        // and in p3's deploy phase the other team flips a card of p3
        setUp(SeatPlan.Mode.TWO_ON_TWO, D, L, L, D);
        bluff("p1");
        bluff("p1");
        bluff("p3");
        assertEquals(2, drain("p1"), 0);
        assertEquals(1, drain("p3"), 0);
        assertEquals(0, drain("p4"), 0);
        assertTrue(isOffered("p1", Phase.DEPLOY, "p4", FLIP));
        assertFalse(isOffered("p1", Phase.DEPLOY, "p3", FLIP));
        assertTrue(isOffered("p3", Phase.DEPLOY, "p3", PLACE));
        assertTrue(isOffered("p3", Phase.DEPLOY, "p4", FLIP));
        table.picks("p4", FLIP);
        assertTrue(table.pending(), table.playUntil(() -> table.state().getStackedCards(bluffs).stream().noneMatch(card -> card.getOwner().equals("p3")), 60));
        assertEquals(2, table.state().getStackedCards(bluffs).size());
    }

    @Test
    public void GameTextExpandedToBluffsIsForTheSideAPlayerUsesThere() {
        //test3: "If you control, Force drain +1 here" of Jundland Wastes, expanded to the Dark side of Bluffs, helps p1 who
        // played Bluffs, not the other Dark player p3; expanded to the Light side it helps p2 and p3, not p1
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, D, L, D);
        PhysicalCard wastes = Filters.findFirstFromTopLocationsOnTable(table.game, Filters.Jundland_Wastes);
        if (wastes == null)
            wastes = table.newLocation("p3", "1_293");
        for (Side to : Side.values()) {
            for (Side side : Side.values()) {
                bluffs.setLocationGameTextExpandedToSideFromCardId(side, side == to ? wastes.getCardId() : null);
                bluffs.setLocationGameTextExpandedToSideFromSide(side, side == to ? D : null);
            }
            table.state().reapplyAffectingForCard(table.game, bluffs);
            for (String player : table.plan.getPlayers()) {
                PhysicalCard character = table.characterAt(player, bluffs);
                assertEquals(player + ", expanded to " + to, table.state().getSideOfLocation(player, bluffs) == to ? 1 : 0, drain(player), 0);
                table.state().removeCardsFromZone(Collections.singleton(character));
            }
        }
    }

    @Test
    public void BluffsConvertedByAnOpponent() {
        //test4: p3 converts Bluffs with their own: p1's bluff cards go to p1's Used Pile, and now p3 bluffs there
        table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", java.util.Map.of("p1", "2_150", "p3", "2_150"), D, L, D);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard first = Filters.findFirstFromTopLocationsOnTable(table.game, Filters.Bluffs);
        bluffs = first != null ? first : table.location("p1", "2_150");
        String owner = bluffs.getOwner(), other = owner.equals("p1") ? "p3" : "p1";
        bluff(owner);
        bluff(owner);
        int used = table.state().getUsedPile(owner).size();
        bluffs = table.location(other, "2_150");
        assertEquals(0, table.state().getStackedCards(bluffs).size());
        assertEquals(used + 2, table.state().getUsedPile(owner).size());
        for (PhysicalCard card : table.state().getUsedPile(owner))
            assertFalse(card.isBluffCard());
        bluff(other);
        assertEquals(1, drain(other), 0);
        assertEquals(0, drain(owner), 0);
    }

    @Test
    public void ATeammateWhoIsOutTakesTheirBluffCardsAlong() {
        //test5: p3 is out: their bluff card at p1's Bluffs is lost, p1's stays
        setUp(SeatPlan.Mode.TWO_ON_TWO, D, L, L, D);
        bluff("p1");
        bluff("p3");
        table.game.playerLost("p3", com.gempukku.swccgo.common.GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getPlayerOrder().getAllPlayers().contains("p3"), 60));
        assertEquals(1, table.state().getStackedCards(bluffs).size());
        assertEquals("p1", table.state().getStackedCards(bluffs).get(0).getOwner());
    }
}
