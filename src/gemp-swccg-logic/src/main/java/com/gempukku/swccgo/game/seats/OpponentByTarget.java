package com.gempukku.swccgo.game.seats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.AbstractAction;
import com.gempukku.swccgo.logic.actions.AbstractFireWeaponAction;
import com.gempukku.swccgo.logic.actions.PlayEpicEventAction;
import com.gempukku.swccgo.logic.decisions.CardsSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.TargetingEffect;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Finds out which opponent an action is against without asking for it: the player chooses the targets first, among the
 * cards of all opponents, and the owner of the card chosen is the opponent. The game made one action for each opponent
 * ({@link OpponentChoice}); all of them take the same steps until one is left. Only when no target tells the opponent
 * (a hand, a Reserve Deck, a Force loss) the player is asked to choose one.
 */
final class OpponentByTarget {
    private final SwccgGame _game;
    private final SeatsInPlay _seats;
    private final String _playerId;
    private final Map<String, Action> _byOpponent;
    private final boolean _neverAsk;
    private final Consumer<String> _againstOpponent;
    private final Runnable _askForOpponent;

    /**
     * @param byOpponent the action against each opponent; those that cannot go on are taken out
     * @param againstOpponent goes on with the action against this opponent
     * @param askForOpponent asks the player for one of the opponents that are left
     */
    OpponentByTarget(SwccgGame game, String playerId, Map<String, Action> byOpponent, Consumer<String> againstOpponent, Runnable askForOpponent) {
        _game = game;
        _seats = game.getGameState().getSeatsInPlay();
        _playerId = playerId;
        _byOpponent = byOpponent;
        _againstOpponent = againstOpponent;
        _askForOpponent = askForOpponent;
        Action any = byOpponent.values().iterator().next();
        // An Effect that is deployed is not against anyone yet; its game text asks again later
        _neverAsk = any.getType() == Action.Type.PLAY_CARD && any.getActionSource() != null
                && any.getActionSource().getBlueprint().getCardCategory() == CardCategory.EFFECT;
    }

    void nextStep() {
        if (_byOpponent.size() == 1) {
            _againstOpponent.accept(_byOpponent.keySet().iterator().next());
            return;
        }
        Set<PhysicalCard> opponentsCards = new LinkedHashSet<>(), otherCards = new LinkedHashSet<>();
        ChoosesOnTable step = null;
        for (Map.Entry<String, Action> against : _byOpponent.entrySet()) {
            ChoosesOnTable choice = nextChoice(against.getValue());
            if (choice == null) {
                noTargetTells();
                return;
            }
            step = choice;
            for (PhysicalCard card : selectable(against.getKey(), choice)) {
                if (!OpponentChoice.isOpponentsCard(_seats, _playerId, card))
                    otherCards.add(card);
                else if (card.getOwner().equals(against.getKey()))
                    opponentsCards.add(card);
            }
        }
        Set<PhysicalCard> cards = new LinkedHashSet<>(opponentsCards);
        cards.addAll(otherCards);
        // Several cards at once could be of several opponents
        boolean one = step.getMinimum() == 1 && step.getMaximum() == 1;
        if (cards.isEmpty() || !one) {
            noTargetTells();
            return;
        }
        boolean mayCancel = _byOpponent.values().iterator().next().isAllowAbort();
        if (cards.size() == 1 && (!mayCancel || step.choosesTheOnlyCard())) {
            chosen(cards.iterator().next());
            return;
        }
        _game.getUserFeedback().sendAwaitingDecision(_playerId,
                new CardsSelectionDecision(step.getChoiceText() + (mayCancel ? ", or click 'Done' to cancel" : ""), cards, mayCancel ? 0 : 1, 1) {
                    @Override
                    public void decisionMade(String result) throws DecisionResultInvalidException {
                        List<PhysicalCard> selected = getSelectedCardsByResponse(result);
                        if (selected.isEmpty())
                            cancel();
                        else
                            chosen(selected.get(0));
                    }
                });
    }

    private void noTargetTells() {
        if (_neverAsk)
            _againstOpponent.accept(_byOpponent.keySet().iterator().next());
        else
            _askForOpponent.run();
    }

    private void chosen(PhysicalCard card) {
        String owner = card.getOwner();
        if (OpponentChoice.isOpponentsCard(_seats, _playerId, card))
            _byOpponent.keySet().retainAll(Collections.singleton(owner));
        else
            _byOpponent.entrySet().removeIf(against -> !selectable(against.getKey(), nextChoice(against.getValue())).contains(card));
        if (_byOpponent.size() == 1 || hasStateOfItsOwn()) {
            // The action itself takes the step when it gets there: what follows the choice can change the game
            for (Action action : _byOpponent.values())
                nextChoice(action).rememberChoice(Collections.singleton(card));
            // A shot at a card that is no opponent's is not about any of them
            if (_byOpponent.size() == 1 || any() instanceof AbstractFireWeaponAction)
                _againstOpponent.accept(_byOpponent.keySet().iterator().next());
            else
                noTargetTells();
            return;
        }
        for (Map.Entry<String, Action> against : new LinkedHashMap<>(_byOpponent).entrySet())
            choose(against.getKey(), against.getValue(), Collections.singleton(card));
        nextStep();
    }

    /** Firing a weapon and an Epic Event keep a state of their own from their start on, so no step can be taken before it. */
    private boolean hasStateOfItsOwn() {
        return any() instanceof AbstractFireWeaponAction || any() instanceof PlayEpicEventAction;
    }

    private Action any() {
        return _byOpponent.values().iterator().next();
    }

    /** The action starts and ends at once, as when its player cancels while it is played. */
    private void cancel() {
        String opponent = _byOpponent.keySet().iterator().next();
        choose(opponent, _byOpponent.get(opponent), Collections.<PhysicalCard>emptyList());
        _againstOpponent.accept(opponent);
    }

    private void choose(String opponent, Action action, Collection<PhysicalCard> cards) {
        ChoosesOnTable choice = nextChoice(action);
        ((AbstractAction) action).takeNextTargeting();
        _seats.facing(_playerId, opponent, () -> {
            choice.chooseAhead(_game, cards);
            return null;
        });
    }

    private Collection<PhysicalCard> selectable(String opponent, ChoosesOnTable choice) {
        return _seats.facing(_playerId, opponent, () -> choice.getSelectableCards(_game));
    }

    /** The choice of cards on table with which the action goes on, or null if it is something else. */
    private ChoosesOnTable nextChoice(Action action) {
        TargetingEffect next = action instanceof AbstractAction ? ((AbstractAction) action).getNextTargeting() : null;
        return next instanceof ChoosesOnTable && _playerId.equals(((ChoosesOnTable) next).getChooser()) ? (ChoosesOnTable) next : null;
    }
}
