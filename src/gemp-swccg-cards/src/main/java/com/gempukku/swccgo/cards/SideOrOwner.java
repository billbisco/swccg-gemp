package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.SeatsInPlay;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.function.IntPredicate;
import java.util.stream.IntStream;

/**
 * Brainiac compares "Light Side" with "Dark Side". That names the two players only when there are two, one of each side.
 * Otherwise (docs/multiplayer-special-cards.md) the side of the card is read as "yours" and the other one as "your
 * opponent's". With several opponents it is the hand of the one that is best for the card's player; nobody is asked.
 */
public class SideOrOwner {
    private SideOrOwner() {
    }

    /** The cards in hand of the side of the card, or of its player. */
    public static int getCardsInYourHand(GameState gameState, PhysicalCard card) {
        return gameState.isNamedByPlayer() ? gameState.getHand(card.getOwner()).size() : gameState.getCardsInHandsOfSide(card.getBlueprint().getSide());
    }

    /**
     * The cards in hand of the side the card is not, or of an opponent.
     * @param mostIsBest whether more cards are better for the card's player: then the opponent with the most cards, otherwise
     *                   the one with the fewest
     */
    public static int getCardsInOpponentsHand(GameState gameState, PhysicalCard card, boolean mostIsBest) {
        if (!gameState.isNamedByPlayer())
            return gameState.getCardsInHandsOfSide(card.getBlueprint().getSide() == Side.LIGHT ? Side.DARK : Side.LIGHT);
        // Everybody, not only the one this player is facing
        IntStream hands = gameState.getOpponents(card.getOwner()).stream().mapToInt(opponent -> gameState.getHand(opponent).size());
        return (mostIsBest ? hands.max() : hands.min()).orElse(0);
    }

    /**
     * Whether a comparison with the number of cards in the opponent's hand is true. With several opponents one of them for
     * whom it is true is enough, so that "more", "as many" and "fewer" can be true at once.
     */
    public static boolean isTrueForAnOpponentsHand(GameState gameState, PhysicalCard card, IntPredicate comparison) {
        if (!gameState.isNamedByPlayer())
            return comparison.test(getCardsInOpponentsHand(gameState, card, true));
        return gameState.getOpponents(card.getOwner()).stream().anyMatch(opponent -> comparison.test(gameState.getHand(opponent).size()));
    }

    /**
     * The Force icons in play of the side the card is not, less those of its own side. With more than two players: those
     * of a side that nobody of the player's team has, less those of the team.
     */
    public static int getOpponentsIconsMoreThanYours(SwccgGame game, PhysicalCard card) {
        GameState gameState = game.getGameState();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        int dark = 0, light = 0;
        for (PhysicalCard inPlay : Filters.filterActive(game, card, Filters.in_play)) {
            dark += modifiersQuerying.getForceIconCount(gameState, card, inPlay, Icon.DARK_FORCE);
            light += modifiersQuerying.getForceIconCount(gameState, card, inPlay, Icon.LIGHT_FORCE);
        }
        SeatsInPlay seats = gameState.getSeatsInPlay();
        if (seats == null)
            return card.getBlueprint().getSide() == Side.LIGHT ? dark - light : light - dark;
        return (isOfTeam(seats, card, Side.DARK) ? -dark : dark) + (isOfTeam(seats, card, Side.LIGHT) ? -light : light);
    }

    private static boolean isOfTeam(SeatsInPlay seats, PhysicalCard card, Side side) {
        return seats.getPlan().getPlayers().stream()
                .anyMatch(player -> !seats.areOpponents(card.getOwner(), player) && seats.getSide(player) == side);
    }
}
