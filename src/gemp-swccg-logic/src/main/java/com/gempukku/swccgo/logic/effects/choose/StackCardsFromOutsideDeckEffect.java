package com.gempukku.swccgo.logic.effects.choose;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Filterable;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.decisions.ArbitraryCardsSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * An effect that stacks cards from outside of deck on a card.
 */
public class StackCardsFromOutsideDeckEffect extends AbstractSubActionEffect {
    private String _playerId;
    private int _min;
    private int _max;
    private PhysicalCard _stackOn;
    private boolean _faceDown;
    private Filterable _cardFilter;
    private boolean _sortByDestiny;
    private Collection<PhysicalCard> _cardsStacked = new ArrayList<PhysicalCard>();
    private boolean _stackAsManyAsPossible;
    private StackCardsFromOutsideDeckEffect _that;
    private boolean _startingEffectCapacityApplied;
    private boolean _shieldsSuggested;

    /**
     * Creates an effect that stacks cards from outside of deck on a specified card.
     * @param action the action performing this effect
     * @param playerId the player
     * @param min the minimum cards to stack
     * @param max the maximum cards to stack
     * @param stackOn the card to stack on
     */
    public StackCardsFromOutsideDeckEffect(Action action, String playerId, int min, int max, PhysicalCard stackOn) {
        this(action, playerId, min, max, stackOn, Filters.any);
    }

    /**
     * Creates an effect that stacks cards from outside of deck accepted by the filter on a specified card.
     * @param action the action performing this effect
     * @param playerId the player
     * @param min the minimum cards to stack
     * @param max the maximum cards to stack
     * @param stackOn the card to stack on
     * @param cardFilter the filter for cards to be stacked
     */
    public StackCardsFromOutsideDeckEffect(Action action, String playerId, int min, int max, PhysicalCard stackOn, Filterable cardFilter) {
        this(action, playerId, min, max, stackOn, true, cardFilter);
    }

    /**
     * Creates an effect that stacks cards from outside of deck accepted by the filter on a specified card.
     * @param action the action performing this effect
     * @param playerId the player
     * @param min the minimum cards to stack
     * @param max the maximum cards to stack
     * @param stackOn the card to stack on
     * @param faceDown true if the card will be stacked face down
     * @param cardFilter the filter for cards to be stacked
     */
    public StackCardsFromOutsideDeckEffect(Action action, String playerId, int min, int max, PhysicalCard stackOn, boolean faceDown, Filterable cardFilter) {
        this(action, playerId, min, max, stackOn, faceDown, cardFilter, false);
    }

    /**
     * Creates an effect that stacks cards from outside of deck accepted by the filter on a specified card.
     * @param action the action performing this effect
     * @param playerId the player
     * @param min the minimum cards to stack
     * @param max the maximum cards to stack
     * @param stackOn the card to stack on
     * @param faceDown true if the card will be stacked face down
     * @param cardFilter the filter for cards to be stacked
     * @param sortByDestiny true if cards should be sorted by destiny (only meaningful if the cards are stacked automatically)
     */
    public StackCardsFromOutsideDeckEffect(Action action, String playerId, int min, int max, PhysicalCard stackOn, boolean faceDown, Filterable cardFilter, boolean sortByDestiny) {
        super(action);
        _playerId = playerId;
        _min = min;
        _max = max;
        _stackOn = stackOn;
        _faceDown = faceDown;
        _cardFilter = cardFilter;
        _sortByDestiny = sortByDestiny;
        _stackAsManyAsPossible = true;
        _that = this;
    }

    /**
     * For a Starting Effect that takes "cards" and not only Defensive Shields (swccg-guild/work#1223): cards such as
     * Advanced Preparation (V) deploy others from under it. While only shields are outside the deck they are stacked as
     * always. With other cards there the player is asked, with the shields chosen already, as many a card has to stay
     * outside to be of use (a Lift Tube, a Hidden Base system).
     */
    public StackCardsFromOutsideDeckEffect suggestShields() {
        _shieldsSuggested = true;
        return this;
    }

    public String getChoiceText(int numCardsToChoose) {
        return "Choose card" + GameUtils.s(numCardsToChoose) + " to stack under " + GameUtils.getCardLink(_stackOn);
    }

    @Override
    public boolean isPlayableInFull(SwccgGame game) {
        return true;
    }

    @Override
    protected SubAction getSubAction(final SwccgGame game) {
        final GameState gameState = game.getGameState();

        final SubAction subAction = new SubAction(_action, _playerId);

        final Collection<PhysicalCard> collectionOutsideOfDeck = Filters.filter(game.getGameState().getOutsideOfDeck(_playerId), game, _cardFilter);
        final List<PhysicalCard> outsideOfDeck = new ArrayList<>(collectionOutsideOfDeck);

        // Cards outside of deck that subtract from the number of cards a player may place under their Starting
        // Effect (e.g. Light Side Jabba's Prize) reduce this stack's limits and are never stacked themselves.
        if (isStackingUnderStartingEffect()) {
            int reduction = 0;
            for (PhysicalCard card : game.getGameState().getOutsideOfDeck(_playerId)) {
                reduction += Math.max(0, card.getBlueprint().getStartingEffectCapacityReduction());
            }
            outsideOfDeck.removeIf(card -> card.getBlueprint().getStartingEffectCapacityReduction() > 0);
            if (reduction > 0 && !_startingEffectCapacityApplied) {
                _startingEffectCapacityApplied = true;
                _max = Math.max(0, _max - reduction);
                _min = Math.min(_min, _max);
            }
        }

        if (_sortByDestiny)
        {
            outsideOfDeck.sort(
                    Comparator.comparingDouble(card -> card.getBlueprint().getDestiny()));
        }

        final List<PhysicalCard> shields = new ArrayList<>(Filters.filter(outsideOfDeck, game, Filters.Defensive_Shield));
        final boolean askWithSuggestion = _shieldsSuggested && shields.size() < outsideOfDeck.size();
        if (askWithSuggestion)
            _min = 0;

        if (outsideOfDeck.size() >= _min) {
            final int numCardsToStack = Math.min(_max, outsideOfDeck.size());
            if (_stackAsManyAsPossible && !askWithSuggestion && numCardsToStack >= outsideOfDeck.size()) {
                // Just stack them all
                subAction.appendEffect(
                        new PassthruEffect(subAction) {
                            @Override
                            protected void doPlayEffect(SwccgGame game) {
                                for (PhysicalCard card : outsideOfDeck) {
                                    gameState.removeCardFromZone(card);
                                    gameState.stackCard(card, _stackOn, _faceDown, false, false);
                                    _cardsStacked.add(card);
                                }
                                gameState.sendMessage(_playerId + " stacks " + _cardsStacked.size() + " card" + GameUtils.s(_cardsStacked.size()) + " from outside of deck " + (_faceDown ? " face down" : "") + " under " + GameUtils.getCardLink(_stackOn));
                            }
                        }
                );
            }
            // #1514: a bigger pool than the Starting Effect takes is legal (Bill, 7 Dec 2026); the player chooses
            // up to the Starting Effect's number below, and the rest stay outside the deck.
            else {
                List<PhysicalCard> suggested = askWithSuggestion ? shields.subList(0, Math.min(numCardsToStack, shields.size())) : List.of();
                subAction.appendEffect(
                        new PlayoutDecisionEffect(subAction, _playerId,
                                new ArbitraryCardsSelectionDecision(_that.getChoiceText(_max), outsideOfDeck, suggested, outsideOfDeck, _min, numCardsToStack, false, null) {
                                    @Override
                                    public void decisionMade(String result) throws DecisionResultInvalidException {
                                        List<PhysicalCard> cards = getSelectedCardsByResponse(result);
                                        for (PhysicalCard card : cards) {
                                            gameState.removeCardFromZone(card);
                                            gameState.stackCard(card, _stackOn, _faceDown, false, false);
                                            _cardsStacked.add(card);
                                        }
                                        gameState.sendMessage(_playerId + " stacks " + _cardsStacked.size() + " card" + GameUtils.s(_cardsStacked.size()) + " from outside of deck " + (_faceDown ? " face down" : "") + " under " + GameUtils.getCardLink(_stackOn));
                                    }
                                }
                        )
                );
            }
        }

        return subAction;
    }

    private boolean isStackingUnderStartingEffect() {
        return _stackOn.getBlueprint().getCardCategory() == CardCategory.EFFECT
                && _stackOn.getBlueprint().getCardSubtype() == CardSubtype.STARTING;
    }

    @Override
    protected boolean wasActionCarriedOut() {
        return _cardsStacked.size() >= _min;
    }
}
