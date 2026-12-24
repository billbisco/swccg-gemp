package com.gempukku.swccgo.logic.timing.actions.battle;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
import com.gempukku.swccgo.game.seats.BattleStart;
import com.gempukku.swccgo.game.seats.SidePayments;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.decisions.CardsSelectionDecision;
import com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.ForfeitCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.LoseOneForceEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.*;
import com.gempukku.swccgo.logic.timing.results.AboutToLoseOrForfeitDuringDamageSegmentResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * An action that carries out the damage segment of a battle.
 */
public class BattleDamageSegmentAction extends SystemQueueAction {
    // Only in a game with more than two players
    private SidePayments _payments;
    private final Set<String> _cannotPay = new HashSet<String>();

    /**
     * Creates an action that carries out the damage segment of a battle.
     * @param game the game
     */
    public BattleDamageSegmentAction(SwccgGame game) {
        appendEffect(
                new PassthruEffect(this) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        GameState gameState = game.getGameState();
                        BattleState battleState = gameState.getBattleState();
                        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

                        // Make sure total attrition is set here, since it cannot change during damage segment
                        battleState.setAttritionTotal(game.getDarkPlayer(), modifiersQuerying.getTotalAttrition(gameState, game.getDarkPlayer()));
                        battleState.setAttritionTotal(game.getLightPlayer(), modifiersQuerying.getTotalAttrition(gameState, game.getLightPlayer()));

                        // Make sure each cards immunity to attrition is set here, since it cannot change during damage segment
                        for (PhysicalCard cardInBattle : battleState.getAllCardsParticipating()) {
                            cardInBattle.setImmunityToAttritionLessThan(modifiersQuerying.getImmunityToAttritionLessThan(gameState, cardInBattle));
                            cardInBattle.setImmunityToAttritionOfExactly(modifiersQuerying.getImmunityToAttritionOfExactly(gameState, cardInBattle));
                        }

                        battleState.setAsked(null, Collections.<String>emptySet(), Collections.<String>emptySet());
                        // Set the damage segment as reached
                        battleState.reachedDamageSegment();
                        game.getModifiersEnvironment().removeReachedDamageSegmentOfBattle();
                    }
                }
        );
        BattleSides sides = game.getGameState().getBattleState().getSides();
        if (sides != null) {
            _payments = new SidePayments(sides.getAttackersInAskingOrder(), sides.getDefendersInAskingOrder(),
                    game.getGameState().getSeatsInPlay().getPaymentOrder());
            appendEffect(new AskNextPayerEffect(this));
            return;
        }
        appendEffect(
                new CheckIfDamageSegmentFinishedEffect(this, game.getGameState().getBattleState().getPlayerInitiatedBattle(), false));
    }

    /**
     * A private effect that checks if the damage segment is complete and schedules the next effect.
     */
    private class CheckIfDamageSegmentFinishedEffect extends AbstractSuccessfulEffect {
        private String _playerId;
        private boolean _otherPlayerFinished;

        /**
         * Creates a private effect that checks if the damage segment is complete and schedules the next effect.
         * @param action the action performing this effect
         * @param playerId the player to lose or forfeit cards
         * @param isOtherPlayerFinished true if the other player is done with damage segment actions, otherwise false
         */
        private CheckIfDamageSegmentFinishedEffect(Action action, String playerId, boolean isOtherPlayerFinished) {
            super(action);
            _playerId = playerId;
            _otherPlayerFinished = isOtherPlayerFinished;
        }

        @Override
        protected void doPlayEffect(SwccgGame game) {
            BattleState battleState = game.getGameState().getBattleState();

            // Someone who went out has nothing left to lose or forfeit
            if (!game.getGameState().isOut(_playerId)) {
                // Check if battle damage remaining
                if (battleState.getBattleDamageRemaining(game, _playerId) > 0) {
                    appendEffect(new ChooseCardToLoseOrForfeitEffect(_action, _playerId, _otherPlayerFinished));
                    return;
                }

                // Check if any cards must be forfeited
                if (Filters.canSpot(game, null, Filters.and(Filters.owner(_playerId),
                        Filters.participatingInBattle, Filters.mustBeForfeited, Filters.mayBeForfeited))) {
                    appendEffect(new ChooseCardToLoseOrForfeitEffect(_action, _playerId, _otherPlayerFinished));
                    return;
                }

                // Check if attrition remaining
                if (battleState.getAttritionRemaining(game, _playerId) > 0) {
                    // Check if any cards can be forfeited
                    if (Filters.canSpot(game, null, Filters.and(Filters.owner(_playerId),
                            Filters.participatingInBattle, Filters.mayBeForfeited))) {
                        appendEffect(new ChooseCardToLoseOrForfeitEffect(_action, _playerId, _otherPlayerFinished));
                        return;
                    }
                }
            }

            // If we get this far, then check if other player has anything to lose or forfeit
            if (!_otherPlayerFinished) {
                appendEffect(
                        new CheckIfDamageSegmentFinishedEffect(_action, game.getOpponent(_playerId), true));
            }
        }
    }

    /** Asks the player whose go it is in a game with more than two players ({@link SidePayments}). */
    private class AskNextPayerEffect extends AbstractSuccessfulEffect {
        private AskNextPayerEffect(Action action) {
            super(action);
        }

        @Override
        protected void doPlayEffect(SwccgGame game) {
            String playerId = _payments.next(player -> owes(game, player));
            if (playerId != null)
                appendEffect(new ChooseCardToLoseOrForfeitEffect(_action, playerId, false));
        }
    }

    /** What the player can do about the attrition and battle damage that are left for their side. */
    private SidePayments.Owes owes(SwccgGame game, String playerId) {
        BattleState battleState = game.getGameState().getBattleState();
        if (game.getGameState().isOut(playerId) || _cannotPay.contains(playerId))
            return SidePayments.Owes.NOTHING;
        if (canForfeit(game, playerId, Filters.mustBeForfeited))
            return SidePayments.Owes.MUST;
        boolean mayForfeit = canForfeit(game, playerId, Filters.any);
        if (battleState.getBattleDamageRemaining(game, playerId) > 0 && (mayForfeit || hasForceToLose(game.getGameState(), playerId)))
            return SidePayments.Owes.MUST;
        if (battleState.getAttritionRemaining(game, playerId) > 0 && mayForfeit)
            return battleState.isAttritionIgnorable(game, playerId) ? SidePayments.Owes.MAY : SidePayments.Owes.MUST;
        return SidePayments.Owes.NOTHING;
    }

    private static boolean canForfeit(SwccgGame game, String playerId, Filter filter) {
        return Filters.canSpot(game, null, Filters.and(Filters.owner(playerId), Filters.participatingInBattle, Filters.mayBeForfeited, filter));
    }

    private static boolean hasForceToLose(GameState gameState, String playerId) {
        return !gameState.getHand(playerId).isEmpty() || !gameState.getSabaccHand(playerId).isEmpty()
                || gameState.getTopOfReserveDeck(playerId) != null || gameState.getTopOfForcePile(playerId) != null
                || gameState.getTopOfUsedPile(playerId) != null || gameState.getTopOfUnresolvedDestinyDraws(playerId) != null;
    }

    /**
     * A private effect that causes the specified player to choose a Force to lose or a card from battle to forfeit and
     * schedules the next effect.
     */
    public class ChooseCardToLoseOrForfeitEffect extends AbstractSubActionEffect {
        private String _text = "Choose Force to lose or a card from battle to forfeit";
        private String _playerId;
        private boolean _alreadyFulfilled;
        private boolean _prevPlayerFinished;
        private ChooseCardToLoseOrForfeitEffect _that;

        /**
         * Creates a private effect that causes the specified player to choose a Force to lose or a card from battle to
         * forfeit and schedules the next effect.
         * @param action the action performing this effect
         * @param playerId the player to lose or forfeit cards
         * @param isPrevPlayerFinished true if the other player is done with damage segment actions, otherwise false
         */
        public ChooseCardToLoseOrForfeitEffect(Action action, String playerId, boolean isPrevPlayerFinished) {
            super(action);
            _playerId = playerId;
            _prevPlayerFinished = isPrevPlayerFinished;
            _that = this;
        }

        /**
         * Goes on after a card was forfeited or Force was lost, by this choice or by another card.
         * @param amount what it was worth: the forfeit value or the Force; 0 if another card did it
         */
        private void paid(SwccgGame game, SubAction subAction, float amount) {
            if (_payments != null) {
                _payments.paid(amount);
                subAction.appendEffect(new AskNextPayerEffect(_action));
                return;
            }
            subAction.appendEffect(
                    new CheckIfDamageSegmentFinishedEffect(_action, _prevPlayerFinished ? _playerId : game.getOpponent(_playerId), _prevPlayerFinished));
        }

        /** Goes on after the player chose nothing or had nothing to choose. */
        private void paidNothing(SwccgGame game, SubAction subAction, boolean hadAChoice) {
            if (_payments != null) {
                if (hadAChoice)
                    _payments.passed();
                else if (owes(game, _playerId) != SidePayments.Owes.NOTHING)
                    _cannotPay.add(_playerId);
                subAction.appendEffect(new AskNextPayerEffect(_action));
            }
            else if (!_prevPlayerFinished) {
                subAction.appendEffect(
                        new CheckIfDamageSegmentFinishedEffect(_action, game.getOpponent(_playerId), true));
            }
        }

        /** The teammates to whom the player may leave it; nobody in a game for two. */
        private List<String> getPassTo(SwccgGame game) {
            return _payments == null ? Collections.<String>emptyList() : _payments.getPassTo(player -> owes(game, player));
        }

        @Override
        public String getText(SwccgGame game) {
            return _text;
        }

        /**
         * Gets the player to lose or forfeit cards
         * @return the player
         */
        public String getPlayerId() {
            return _playerId;
        }

        @Override
        public boolean isPlayableInFull(SwccgGame game) {
            return true;
        }

        /**
         * Sets the current loss of Force or forfeit card from battle action as already fulfilled by another action.
         * Example: Mantellian Savrip or The Professor can be used to forfeit cards (or reduce battle damage).
         */
        public void setFulfilledByOtherAction() {
            _alreadyFulfilled = true;
        }

        /**
         * Determines if the current loss of Force or forfeit card from battle action was already fulfilled by another action.
         * @return true if it is already fulfilled, otherwise false
         */
        public boolean isFulfilledByOtherAction() {
            return _alreadyFulfilled;
        }

        @Override
        protected SubAction getSubAction(SwccgGame game) {
            final GameState gameState = game.getGameState();
            final BattleState battleState = gameState.getBattleState();
            final ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

            final SubAction subAction = new SubAction(_action, _playerId);

            // 1) Automatic and optional responses from "about to lose Force" or "resolving battle damage/attrition".
            subAction.appendEffect(
                    new PassthruEffect(subAction) {
                        @Override
                        protected void doPlayEffect(SwccgGame game) {
                            battleState.setCurrentLoseOrForfeitEffect(_that);
                            game.getActionsEnvironment().emitEffectResult(
                                    new AboutToLoseOrForfeitDuringDamageSegmentResult(subAction, _playerId, _that));
                        }
                    }
            );

            // 2) Check if already fulfilled
            // Other cards, such a Mantellian Savrip or The Professor, can be used to forfeit cards (or reduce battle damage)
            // during damage segment battle. If one of those actions was done, then _alreadyFulfilled will be set to true.
            subAction.appendEffect(
                    new PassthruEffect(subAction) {
                        @Override
                        protected void doPlayEffect(final SwccgGame game) {
                            battleState.setCurrentLoseOrForfeitEffect(null);
                            if (_alreadyFulfilled) {
                                paid(game, subAction, 0);
                                return;
                            }

                            // Get the remaining battle damage and attrition.
                            float battleDamageRemaining = battleState.getBattleDamageRemaining(game, _playerId);
                            float attritionRemaining = battleState.getAttritionRemaining(game, _playerId);

                            Collection<PhysicalCard> cardsInBattle = Filters.filterActive(game,
                                    null, Filters.and(Filters.owner(_playerId), Filters.participatingInBattle));
                            // Get cards from battle that can be forfeited to satisfy battle damage and attrition
                            Collection<PhysicalCard> cardsThatMayBeForfeited = Filters.filter(cardsInBattle, game, Filters.mayBeForfeited);

                            // Get any cards that must be forfeited
                            Collection<PhysicalCard> cardsThatMustBeForfeited = Filters.filter(cardsThatMayBeForfeited, game, Filters.mustBeForfeited);

                            boolean attritionCanBeIgnored = battleState.isAttritionIgnorable(game, _playerId);

                            // If there are any characters that must be forfeited before other characters, then remove other characters.
                            if (Filters.canSpot(cardsThatMayBeForfeited, game, Filters.mustBeForfeitedBeforeOtherCharacters)) {
                                cardsThatMayBeForfeited = Filters.filter(cardsThatMayBeForfeited, game,
                                        Filters.or(Filters.mustBeForfeitedBeforeOtherCharacters, Filters.not(Filters.character)));
                            }
                            if (Filters.canSpot(cardsThatMustBeForfeited, game, Filters.mustBeForfeitedBeforeOtherCharacters)) {
                                cardsThatMustBeForfeited = Filters.filter(cardsThatMustBeForfeited, game,
                                        Filters.or(Filters.mustBeForfeitedBeforeOtherCharacters, Filters.not(Filters.character)));
                            }

                            // This list will contain the cards that can be chosen to be lost or forfeited.
                            final List<PhysicalCard> selectableCards = new ArrayList<PhysicalCard>();
                            boolean isOptionalSelection = false;

                            // Battle damage remaining
                            if (battleDamageRemaining > 0) {
                                //Add cards from Hand that can be lost to satisfy battle damage
                                selectableCards.addAll(gameState.getHand(_playerId));

                                // Add cards from Life Force that can be lost to satisfy battle damage
                                if(!game.getModifiersQuerying().hasFlagActive(game.getGameState(), ModifierFlag.BATTLE_DAMAGE_NOT_PAYABLE_FROM_LIFE_FORCE_UNLESS_HAND_EMPTY)
                                        || game.getGameState().getHand(_playerId).isEmpty()) {
                                    selectableCards.addAll(gameState.getSabaccHand(_playerId));
                                    PhysicalCard topOfReserveDeck = gameState.getTopOfReserveDeck(_playerId);
                                    if (topOfReserveDeck != null)
                                        selectableCards.add(topOfReserveDeck);
                                    PhysicalCard topOfForcePile = gameState.getForcePileCardToChooseForLoss(_playerId);
                                    if (topOfForcePile != null)
                                        selectableCards.add(topOfForcePile);
                                    PhysicalCard topOfUsedPile = gameState.getTopOfUsedPile(_playerId);
                                    if (topOfUsedPile != null)
                                        selectableCards.add(topOfUsedPile);
                                    PhysicalCard topOfUnresolvedDestinyPile = gameState.getTopOfUnresolvedDestinyDraws(_playerId);
                                    if (topOfUnresolvedDestinyPile != null)
                                        selectableCards.add(topOfUnresolvedDestinyPile);
                                }

                                // Add cards that may be forfeited
                                selectableCards.addAll(cardsThatMayBeForfeited);

                                // Set text and send message
                                _text = "Choose Force to lose or a card from battle to forfeit";
                                if (attritionRemaining > 0 && !attritionCanBeIgnored)
                                    gameState.sendMessage(_playerId + " has " + GuiUtils.formatAsString(attritionRemaining)
                                            + " attrition and " + GuiUtils.formatAsString(battleDamageRemaining) + " battle damage remaining to satisfy");
                                else
                                    gameState.sendMessage(_playerId + " has " + GuiUtils.formatAsString(battleDamageRemaining) + " battle damage remaining to satisfy");

                            }
                            // Attrition remaining (and cannot be ignored)
                            else if (!cardsThatMayBeForfeited.isEmpty()
                                    && attritionRemaining > 0 && !attritionCanBeIgnored) {

                                // Add cards that may be forfeited
                                selectableCards.addAll(cardsThatMayBeForfeited);

                                // Set text and send message
                                _text = "Choose a card from battle to forfeit";
                                gameState.sendMessage(_playerId + " has " + GuiUtils.formatAsString(attritionRemaining) + " attrition remaining to satisfy");

                            }
                            // Cards must be forfeited, but attrition remaining (and may be ignored)
                            else if (!cardsThatMustBeForfeited.isEmpty()
                                    && attritionRemaining > 0 && attritionCanBeIgnored) {

                                // Add cards that may be forfeited
                                selectableCards.addAll(cardsThatMayBeForfeited);

                                // Set text and send message
                                _text = "Choose a card from battle to forfeit";
                                game.getGameState().sendMessage(_playerId + " has cards remaining that must be forfeited");
                            }
                            // Cards must be forfeited
                            else if (!cardsThatMustBeForfeited.isEmpty()) {

                                // Add cards that must be forfeited
                                selectableCards.addAll(cardsThatMustBeForfeited);

                                // Set text and send message
                                _text = "Choose a card from battle to forfeit";
                                game.getGameState().sendMessage(_playerId + " has cards remaining that must be forfeited");
                            }
                            // Attrition remaining (and may be ignored)
                            else if (!cardsThatMayBeForfeited.isEmpty()
                                    && attritionRemaining > 0) {

                                isOptionalSelection = true;
                                _text = "Choose a card from battle to forfeit (if desired)";

                                // Add cards that may be forfeited
                                selectableCards.addAll(cardsThatMayBeForfeited);

                                // Set text and send message
                                _text = "Choose a card from battle to forfeit (if desired)";
                                gameState.sendMessage(_playerId + " has " + GuiUtils.formatAsString(attritionRemaining) + " attrition remaining, but all cards are immune");
                            }

                            // If no cards to lose or forfeit, check other player next.
                            if (selectableCards.isEmpty()) {
                                paidNothing(game, subAction, false);
                                return;
                            }

                            // Choose card to lose or forfeit
                            List<String> passTo = getPassTo(game);
                            if (!passTo.isEmpty())
                                _text += ", or pass to " + BattleStart.names(passTo);
                            chooseCardDecision(game, subAction, selectableCards, isOptionalSelection || !passTo.isEmpty());
                        }
                    }
            );

            return subAction;
        }

        /**
         * Have the player choose a card to lose or forfeit.
         * @param game the game
         * @param subAction the subAction
         * @param selectableCards the selectable cards
         * @param isOptionalSelection true if selection is optional, otherwise selection is required
         */
        /** A character forfeited while attrition is still owed was lost to attrition. Does not change the forfeit. */
        private void forfeitFromBattle(SwccgGame game, SubAction subAction, PhysicalCard card) {
            SubAction forfeitCardSubAction = new SubAction(subAction);
            forfeitCardSubAction.appendEffect(new ForfeitCardFromTableEffect(forfeitCardSubAction, card));
            subAction.stackSubAction(forfeitCardSubAction);
            paid(game, subAction, game.getModifiersQuerying().getForfeit(game.getGameState(), card));
        }

        private void chooseCardDecision(final SwccgGame game, final SubAction subAction, final List<PhysicalCard> selectableCards, final boolean isOptionalSelection) {
            game.getUserFeedback().sendAwaitingDecision(_playerId,
                    new CardsSelectionDecision(_text, selectableCards, isOptionalSelection ? 0 : 1, 1) {
                        {
                            BattleSides sides = game.getGameState().getBattleState().getSides();
                            if (sides != null)
                                game.getGameState().getBattleState().setAsked(_playerId, Collections.<String>emptySet(), _payments.getPassed());
                            if (sides != null && !sides.alliesOf(_playerId).isEmpty()) {
                                setParam("choose", "pay");
                                setParam("passTo", String.join(",", getPassTo(game)));
                            }
                        }

                        @Override
                        public void decisionMade(String result) throws DecisionResultInvalidException {
                            List<PhysicalCard> cards = getSelectedCardsByResponse(result);
                            if (cards.isEmpty()) {
                                paidNothing(game, subAction, true);
                                return;
                            }
                            final PhysicalCard card = game.getGameState().getForceLostForChosenCard(cards.get(0));

                            // Check if selected card was from hand or Life Force to satisfy only battle damage
                            if (card.getZone() == Zone.HAND || card.getZone().isLifeForce()) {

                                // If selected card from hand is Houjix or Ghhhk, then confirm choice.
                                if (card.getZone() == Zone.HAND && Filters.or(Filters.Houjix, Filters.Ghhhk).accepts(game, card)) {

                                    game.getUserFeedback().sendAwaitingDecision(_playerId,
                                            new YesNoDecision("You are choosing to lose " + GameUtils.getCardLink(card) + " as a unit of Force, which is not typically how this card is used. Do you still want to lose it?") {
                                                @Override
                                                protected void yes() {
                                                    // Stack a subAction to lose the Force.
                                                    SubAction loseForceSubAction = new SubAction(subAction);
                                                    loseForceSubAction.appendEffect(
                                                            new LoseOneForceEffect(loseForceSubAction, card, 0, true, false, null, false));
                                                    subAction.stackSubAction(loseForceSubAction);
                                                    
                                                    // Check other player next
                                                    paid(game, subAction, 1);
                                                }
                                                @Override
                                                protected void no() {
                                                    chooseCardDecision(game, subAction, selectableCards, isOptionalSelection);
                                                }
                                            });
                                }
                                else {
                                    // Stack a subAction to lose the Force.
                                    SubAction loseForceSubAction = new SubAction(subAction);
                                    loseForceSubAction.appendEffect(
                                            new LoseOneForceEffect(loseForceSubAction, card, 0, true, false, null, false));
                                    subAction.stackSubAction(loseForceSubAction);

                                    // Check other player next
                                    paid(game, subAction, 1);
                                }
                            }
                            else {
                                // If selected card to forfeit has other cards that can be forfeited aboard, then confirm choice.
                                if (!Filters.creature_vehicle.accepts(game, card)
                                        && !game.getModifiersQuerying().allowsCharactersAboardToJumpOff(game.getGameState(), card)
                                        && Filters.canSpot(selectableCards, game, Filters.attachedToWithRecursiveChecking(card))) {

                                    game.getUserFeedback().sendAwaitingDecision(_playerId,
                                            new YesNoDecision("You are choosing to forfeit " + GameUtils.getCardLink(card) + ", which has other cards aboard that could be forfeited first. Do you still want to forfeit it?") {
                                                @Override
                                                protected void yes() {
                                                    forfeitFromBattle(game, subAction, card);
                                                }
                                                @Override
                                                protected void no() {
                                                    chooseCardDecision(game, subAction, selectableCards, isOptionalSelection);
                                                }
                                            });
                                }
                                else {
                                    forfeitFromBattle(game, subAction, card);
                                }
                            }
                        }
                    }
            );
        }

        @Override
        protected boolean wasActionCarriedOut() {
            return true;
        }
    }
}
