package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Bill's rule (24 December 2026): a unique card that is out of play stops only its owner from playing it again; with the
 * table option "True out of play" it stops everybody. p2 and the last player are Light and both have Luke.
 */
public class SeatsOutOfPlayTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String LUKE = "1_19", ANOTHER_LUKE = "9_24";

    private static String last(SeatPlan.Mode mode) {
        return mode.isTeams() ? "p4" : "p3";
    }

    /** p2's Luke is out of play and p2 has another Luke in hand; so has the last player. */
    private static SeatsTable table(SeatPlan.Mode mode, boolean trueOutOfPlay) {
        Map<String, String> cards = new HashMap<>();
        cards.put("p2", LUKE + "," + ANOTHER_LUKE);
        cards.put(last(mode), LUKE + "," + ANOTHER_LUKE);
        SeatsTable table = SeatsTable.withCards(mode, "wc96", cards, mode.isTeams() ? new Side[]{D, L, D, L} : new Side[]{D, L, L});
        table.state().getSeatsInPlay().setTrueOutOfPlay(trueOutOfPlay);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        table.site();
        table.state().addCardToZone(table.take("p2", LUKE), Zone.OUT_OF_PLAY, "p2");
        return table;
    }

    private static boolean mayDeploy(SeatsTable table, String player, String blueprintId) {
        PhysicalCard card = table.inHand(player, blueprintId);
        table.giveForce(player, 9);
        table.playTo(player, Phase.DEPLOY);
        AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
        return Arrays.asList(decision.getDecisionParameters().get("cardId")).contains(String.valueOf(card.getCardId()));
    }

    private static SeatPlan.Mode[] modes() {
        return new SeatPlan.Mode[]{SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.TWO_ON_TWO};
    }

    @Test
    public void ACardOutOfPlayStopsOnlyItsOwner() {
        //test1: p2 may not deploy another Luke, the other Light player may, also as p2's partner
        for (SeatPlan.Mode mode : modes()) {
            SeatsTable table = table(mode, false);
            assertFalse(mode.getId(), mayDeploy(table, "p2", ANOTHER_LUKE));
            assertTrue(mode.getId(), mayDeploy(table, last(mode), LUKE));
        }
    }

    @Test
    public void TrueOutOfPlayStopsEverybody() {
        //test2: with the option neither may, by persona: the last player's Luke is another card than the one out of play
        for (SeatPlan.Mode mode : modes()) {
            SeatsTable table = table(mode, true);
            assertFalse(mode.getId(), mayDeploy(table, "p2", ANOTHER_LUKE));
            assertFalse(mode.getId(), mayDeploy(table, last(mode), ANOTHER_LUKE));
        }
    }

    @Test
    public void ACardOnTableStays() {
        //test3: with and without the option
        for (SeatPlan.Mode mode : modes()) {
            for (boolean trueOutOfPlay : new boolean[]{false, true}) {
                SeatsTable table = table(mode, trueOutOfPlay);
                PhysicalCard site = table.site(), luke = table.at(site, last(mode), LUKE);
                table.playTo("p2", Phase.DEPLOY);
                assertEquals(site, luke.getAtLocation());
                assertTrue(table.state().isCardInPlayActive(luke));
            }
        }
    }

    @Test
    public void ACardTextLooksAtEverybodysCards() {
        //test4: "if Luke is out of play" is true whoever's Luke it is, also without the option
        SeatsTable table = table(SeatPlan.Mode.FREE_FOR_ALL_3, false);
        assertTrue(GameConditions.isOutOfPlay(table.game, Filters.Luke));
        assertTrue(table.game.getModifiersQuerying().getCardsOutOfPlayFor(table.state(), "p3").isEmpty());
        assertEquals(1, table.game.getModifiersQuerying().getCardsOutOfPlayFor(table.state(), "p2").size());
    }
}
