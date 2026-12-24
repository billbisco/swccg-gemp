package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.SeatPlan;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertTrue;

/** Short words for tests that put cards on a {@link SeatsTable} and answer questions about them. */
abstract class SeatsCardScenario {
    static final Side D = Side.DARK, L = Side.LIGHT;
    static final String LUKE = "1_19", TROOPER = "1_194";

    SeatsTable table;

    void setUp(SeatPlan.Mode mode, Side[] sides, String... playersAndCards) {
        Map<String, String> cards = new HashMap<>();
        for (int i = 0; i < playersAndCards.length; i += 2)
            cards.put(playersAndCards[i], playersAndCards[i + 1]);
        table = SeatsTable.withCards(mode, "wc96", cards, sides);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
    }

    void freeForAll(Side[] sides, String... playersAndCards) {
        setUp(SeatPlan.Mode.FREE_FOR_ALL_3, sides, playersAndCards);
    }

    /** A location; the player may have started with it. */
    PhysicalCard location(String player, String blueprintId) {
        for (PhysicalCard onTable : table.state().getTopLocations()) {
            if (onTable.getBlueprintId(true).equals(blueprintId))
                return onTable;
        }
        return table.location(player, blueprintId);
    }

    boolean asked(String player, String text) {
        return table.feedback.getAwaitingDecision(player) != null && table.feedback.getAwaitingDecision(player).getText().contains(text);
    }

    boolean isOffered(String player, String action) {
        return table.feedback.getAwaitingDecision(player) != null && table.actions(player).contains(action);
    }

    void waitFor(String player, String text) {
        assertTrue(table.pending(), table.playUntil(() -> asked(player, text), 60));
    }

    List<String> choices(String player) {
        return Arrays.asList(table.feedback.getAwaitingDecision(player).getDecisionParameters().get("results"));
    }

    /** Answers a question that has a list of texts to choose from. */
    void says(String player, String result) throws Exception {
        assertTrue(result + " is not one of " + choices(player), choices(player).contains(result));
        table.answers(player, String.valueOf(choices(player).indexOf(result)));
    }

    static String ids(PhysicalCard... cards) {
        List<String> ids = new ArrayList<>();
        for (PhysicalCard card : cards)
            ids.add(String.valueOf(card.getCardId()));
        return String.join(",", ids);
    }

    /** p1 starts a battle; the others stay out. */
    void attack(String defenders) throws Exception {
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        if (asked("p1", "whom?"))
            says("p1", defenders);
        assertTrue(table.pending(), table.playUntil(() -> table.state().isDuringBattle(), 50));
    }

    BattleSides sides() {
        return table.state().getBattleState().getSides();
    }

    /** Whether the player gets this action before the battle is over. */
    boolean isOfferedInBattle(String player, String action) {
        return table.playUntil(() -> isOffered(player, action) || !table.state().isDuringBattle(), 200) && table.state().isDuringBattle();
    }

    void onSideOfTable(String player, String blueprintId) {
        table.state().addCardToZone(table.take(player, blueprintId), Zone.SIDE_OF_TABLE, player);
    }

    /** Leaves the player with exactly this many cards in hand or in the Force Pile. */
    void setCards(String player, Zone pile, int count) {
        List<PhysicalCard> cards = new ArrayList<>(pile == Zone.HAND ? table.state().getHand(player) : table.state().getForcePile(player));
        for (int i = count; i < cards.size(); i++) {
            table.state().removeCardsFromZone(Collections.singleton(cards.get(i)));
            table.state().addCardToZone(cards.get(i), Zone.RESERVE_DECK, player);
        }
        for (int i = cards.size(); i < count; i++) {
            PhysicalCard card = table.state().getReserveDeck(player).get(0);
            table.state().removeCardsFromZone(Collections.singleton(card));
            if (pile == Zone.HAND)
                table.state().addCardToZone(card, Zone.HAND, player);
            else
                table.state().addCardToTopOfZone(card, Zone.FORCE_PILE, player);
        }
    }
}
