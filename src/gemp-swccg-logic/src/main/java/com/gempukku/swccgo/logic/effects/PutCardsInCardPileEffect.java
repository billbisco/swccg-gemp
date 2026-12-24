package com.gempukku.swccgo.logic.effects;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An effect that has the player's choose the order in which cards are placed in the specified card pile.
 */
class PutCardsInCardPileEffect extends AbstractSubActionEffect {
    private Map<String, Collection<PhysicalCard>> _remainingCardsOfPlayer = new LinkedHashMap<String, Collection<PhysicalCard>>();
    private Zone _cardPile;
    private String _playerToChooseOrder;
    private boolean _toBottomOfPile;

    /**
     * Creates an effect that has the players choose the order in which cards are placed in the specified card pile.
     * @param action the action performing this effect
     * @param game the game
     * @param cards the cards
     * @param cardPile the card pile
     */
    public PutCardsInCardPileEffect(Action action, SwccgGame game, Collection<PhysicalCard> cards, Zone cardPile) {
        this(action, game, cards, cardPile, false);
    }

    /**
     * Creates an effect that has the players choose the order in which cards are placed in the specified card pile.
     * @param action the action performing this effect
     * @param game the game
     * @param cards the cards
     * @param cardPile the card pile
     * @param toBottomOfPile true if cards are placed on the bottom of the card pile, otherwise false
     */
    public PutCardsInCardPileEffect(Action action, SwccgGame game, Collection<PhysicalCard> cards, Zone cardPile, boolean toBottomOfPile) {
        this(action, game, cards, cardPile, null, toBottomOfPile);
    }

    /**
     * Creates an effect that has the players choose the order in which cards are placed in the specified card pile.
     * @param action the action performing this effect
     * @param game the game
     * @param cards the cards
     * @param cardPile the card pile
     * @param toBottomOfPile true if cards are placed on the bottom of the card pile, otherwise false
     */
    public PutCardsInCardPileEffect(Action action, SwccgGame game, Collection<PhysicalCard> cards, Zone cardPile, boolean toBottomOfPile, boolean lostCardsShouldNotCountAsJustLost) {
        this(action, game, cards, cardPile, null, toBottomOfPile, lostCardsShouldNotCountAsJustLost);
    }

    /**
     * Creates an effect that has the players choose the order in which cards are placed in the specified card pile.
     * @param action the action performing this effect
     * @param game the game
     * @param cards the cards
     * @param cardPile the card pile
     * @param playerToChooseOrder the player to choose order for all cards placed in Lost Pile, null if owner's choose order
     * @param toBottomOfPile true if cards are placed on the bottom of the card pile, otherwise false
     */
    public PutCardsInCardPileEffect(Action action, SwccgGame game, Collection<PhysicalCard> cards, Zone cardPile, String playerToChooseOrder, boolean toBottomOfPile) {
        super(action);
        for (PhysicalCard card : cards) {
            _remainingCardsOfPlayer.computeIfAbsent(card.getOwner(), owner -> new ArrayList<PhysicalCard>()).add(card);
        }
        _cardPile = cardPile;
        _playerToChooseOrder = playerToChooseOrder;
        _toBottomOfPile = toBottomOfPile;
    }

    /**
     * Creates an effect that has the players choose the order in which cards are placed in the specified card pile.
     * @param action the action performing this effect
     * @param game the game
     * @param cards the cards
     * @param cardPile the card pile
     * @param playerToChooseOrder the player to choose order for all cards placed in Lost Pile, null if owner's choose order
     * @param toBottomOfPile true if cards are placed on the bottom of the card pile, otherwise false
     */
    public PutCardsInCardPileEffect(Action action, SwccgGame game, Collection<PhysicalCard> cards, Zone cardPile, String playerToChooseOrder, boolean toBottomOfPile, boolean lostCardsDoNotCountAsJustLost) {
        super(action);
        for (PhysicalCard card : cards) {
            _remainingCardsOfPlayer.computeIfAbsent(card.getOwner(), owner -> new ArrayList<PhysicalCard>()).add(card);
        }
        _cardPile = cardPile;
        _playerToChooseOrder = playerToChooseOrder;
        _toBottomOfPile = toBottomOfPile;
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(SwccgGame game) {

        SubAction subAction = new SubAction(_action);
        // The player whose turn it is first, then the others in turn order, then owners who no longer have a seat
        List<String> seats = game.getGameState().getSeatedPlayers();
        int current = Math.max(0, seats.indexOf(game.getGameState().getCurrentPlayerId()));
        Set<String> owners = new LinkedHashSet<String>();
        for (int i = 0; i < seats.size(); i++)
            owners.add(seats.get((current + i) % seats.size()));
        owners.addAll(_remainingCardsOfPlayer.keySet());
        for (String owner : owners) {
            Collection<PhysicalCard> cards = _remainingCardsOfPlayer.get(owner);
            if (cards != null)
                subAction.appendEffect(
                        new ChooseAndPutNextCardInCardPile(subAction, _playerToChooseOrder != null ? _playerToChooseOrder : owner, cards));
        }

        return subAction;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return true;
    }

    /**
     * A private effect for choosing the next card to place in the card pile.
     */
    private class ChooseAndPutNextCardInCardPile extends ChooseArbitraryCardsEffect {
        private Collection<PhysicalCard> _remainingCards;
        private SubAction _subAction;
        private String _playerId;

        /**
         * Creates an effect for choosing the next card to place in the card pile.
         * @param subAction the action
         * @param playerId the player
         * @param remainingCards the remaining cards to place in the card pile
         */
        public ChooseAndPutNextCardInCardPile(SubAction subAction, String playerId, Collection<PhysicalCard> remainingCards) {
            super(subAction, playerId, (_toBottomOfPile ? "Choose card to put on bottom of " : "Choose card to put on ") + _cardPile.getHumanReadable(), remainingCards, 1, 1);
            _subAction = subAction;
            _playerId = playerId;
            _remainingCards = remainingCards;
        }

        @Override
        protected void cardsSelected(SwccgGame game, Collection<PhysicalCard> selectedCards) {
            for (PhysicalCard selectedCard : selectedCards) {
                game.getGameState().removeCardsFromZone(Collections.singletonList(selectedCard));
                String cardPileText = selectedCard.getOwner().equals(_playerId) ? _cardPile.getHumanReadable() : (selectedCard.getOwner() + "'s " + _cardPile.getHumanReadable());

                if (_toBottomOfPile) {
                    game.getGameState().addCardToZone(selectedCard, _cardPile, selectedCard.getOwner());
                    game.getGameState().sendMessage(_playerId + " puts " + GameUtils.getCardLink(selectedCard) + " on bottom of " + cardPileText);
                }
                else {
                    game.getGameState().addCardToTopOfZone(selectedCard, _cardPile, selectedCard.getOwner());
                    game.getGameState().sendMessage(_playerId + " puts " + GameUtils.getCardLink(selectedCard) + " on " + cardPileText);
                }

                _remainingCards.remove(selectedCard);
                if (!_remainingCards.isEmpty())
                    _subAction.appendEffect(
                            new ChooseAndPutNextCardInCardPile(_subAction, _playerId, _remainingCards));
            }
        }
    }
}
