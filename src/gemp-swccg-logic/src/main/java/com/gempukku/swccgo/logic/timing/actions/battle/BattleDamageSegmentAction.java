package com.gempukku.swccgo.logic.timing.actions.battle;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.BattleSides;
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
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * An action that carries out the damage segment of a battle.
 */
public class BattleDamageSegmentAction extends SystemQueueAction {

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

                        // Set the damage segment as reached
                        battleState.reachedDamageSegment();
                        game.getModifiersEnvironment().removeReachedDamageSegmentOfBattle();
                    }
                }
        );
        appendEffect(
                new CheckIfDamageSegmentFinishedEffect(this, game.getGameState().getBattleState().getPlayerInitiatedBattle(), Collections.<String>emptySet()));
    }

    /**
     * A private effect that checks if the damage segment is complete and schedules the next effect.
     */
    private class CheckIfDamageSegmentFinishedEffect extends AbstractSuccessfulEffect {
        private String _playerId;
        private Set<String> _finished;

        /**
         * Creates a private effect that checks if the damage segment is complete and schedules the next effect.
         * @param action the action performing this effect
         * @param playerId the player to lose or forfeit cards
         * @param finished who is done with damage segment actions
         */
        private CheckIfDamageSegmentFinishedEffect(Action action, String playerId, Set<String> finished) {
            super(action);
            _playerId = playerId;
            _finished = finished;
        }

        @Override
        protected void doPlayEffect(SwccgGame game) {
            BattleState battleState = game.getGameState().getBattleState();

            if (battleState.getSides() != null) {
                StandardEffect question = new SideOwes(game, _playerId, _finished).getQuestion(0);
                CheckIfDamageSegmentFinishedEffect next = question == null ? afterFinished(game, _playerId, _finished) : null;
                if (question != null)
                    appendEffect(question);
                else if (next != null)
                    appendEffect(next);
                return;
            }

            // Someone who went out has nothing left to lose or forfeit
            if (!game.getGameState().isOut(_playerId)) {
                // Check if battle damage remaining
                if (battleState.getBattleDamageRemaining(game, _playerId) > 0) {
                    appendEffect(new ChooseCardToLoseOrForfeitEffect(_action, _playerId, _finished));
                    return;
                }

                // Check if any cards must be forfeited
                if (Filters.canSpot(game, null, Filters.and(Filters.owner(_playerId),
                        Filters.participatingInBattle, Filters.mustBeForfeited, Filters.mayBeForfeited))) {
                    appendEffect(new ChooseCardToLoseOrForfeitEffect(_action, _playerId, _finished));
                    return;
                }

                // Check if attrition remaining
                if (battleState.getAttritionRemaining(game, _playerId) > 0) {
                    // Check if any cards can be forfeited
                    if (Filters.canSpot(game, null, Filters.and(Filters.owner(_playerId),
                            Filters.participatingInBattle, Filters.mayBeForfeited))) {
                        appendEffect(new ChooseCardToLoseOrForfeitEffect(_action, _playerId, _finished));
                        return;
                    }
                }
            }

            // If we get this far, then check if other player has anything to lose or forfeit
            CheckIfDamageSegmentFinishedEffect next = afterFinished(game, _playerId, _finished);
            if (next != null)
                appendEffect(next);
        }
    }

    /** The two sides pay in turn, one card or Force at a time; who is done is left out. */
    private CheckIfDamageSegmentFinishedEffect inTurn(SwccgGame game, String playerId, Set<String> finished) {
        BattleSides sides = game.getGameState().getBattleState().getSides();
        // A side of several players is asked as one: its first player stands for it
        if (sides != null)
            playerId = sides.getSideKey(playerId);
        List<String> players = Arrays.asList(playerId, sides != null ? sides.enemiesOf(playerId).get(0) : game.getOpponent(playerId));
        int place = players.indexOf(playerId);
        for (int i = 1; i <= players.size(); i++) {
            String next = players.get((place + i) % players.size());
            if (!finished.contains(next))
                return new CheckIfDamageSegmentFinishedEffect(this, next, finished);
        }
        return null;
    }

    /** The player has nothing more to pay. Null when that was the last one. */
    private CheckIfDamageSegmentFinishedEffect afterFinished(SwccgGame game, String playerId, Set<String> finished) {
        Set<String> allFinished = new HashSet<String>(finished);
        BattleSides sides = game.getGameState().getBattleState().getSides();
        allFinished.add(sides != null ? sides.getSideKey(playerId) : playerId);
        return inTurn(game, playerId, allFinished);
    }

    /**
     * What a side in a game with more than two players still owes and who of it is asked: one after the other in the side's
     * order. A player may leave it to the next one, but the last who is able to pay has to.
     */
    private class SideOwes {
        private final SwccgGame _game;
        private final BattleState _battleState;
        private final Set<String> _finished;
        private final List<String> _players;
        private final boolean _damage;
        private final boolean _attrition;

        private SideOwes(SwccgGame game, String playerId, Set<String> finished) {
            _game = game;
            _battleState = game.getGameState().getBattleState();
            _finished = finished;
            _players = _battleState.getAskingOrder(playerId);
            _damage = _battleState.getBattleDamageRemaining(game, playerId) > 0;
            _attrition = _battleState.getAttritionRemaining(game, playerId) > 0;
        }

        /** @param from the place in the order of the first who is asked; those before have left it to the others */
        private StandardEffect getQuestion(int from) {
            for (int i = from; i < _players.size(); i++) {
                if (isAble(_players.get(i)))
                    return new ChooseCardToLoseOrForfeitEffect(BattleDamageSegmentAction.this, _players.get(i), _finished, getNextAble(i + 1));
            }
            for (String player : _players) {
                if (canForfeit(player, Filters.mustBeForfeited))
                    return new ChooseCardToLoseOrForfeitEffect(BattleDamageSegmentAction.this, player, _finished);
            }
            // All cards that are left are immune: whoever wants to may still forfeit
            for (int i = from; _attrition && i < _players.size(); i++) {
                if (canForfeit(_players.get(i), Filters.any))
                    return new ChooseCardToLoseOrForfeitEffect(BattleDamageSegmentAction.this, _players.get(i), _finished);
            }
            return null;
        }

        private StandardEffect getQuestionAfter(String playerId) {
            return getQuestion(_players.indexOf(playerId) + 1);
        }

        private String getNextAble(int from) {
            for (int i = from; i < _players.size(); i++) {
                if (isAble(_players.get(i)))
                    return _players.get(i);
            }
            return null;
        }

        private boolean isAble(String player) {
            if (_game.getGameState().isOut(player))
                return false;
            GameState gameState = _game.getGameState();
            if (_damage && (!gameState.getHand(player).isEmpty() || gameState.getPlayerLifeForce(player) > 0 || canForfeit(player, Filters.any)))
                return true;
            return _attrition && canForfeit(player, Filters.any) && !_battleState.isAttritionIgnorable(_game, player);
        }

        private boolean canForfeit(String player, Filter filter) {
            return Filters.canSpot(_game, null, Filters.and(Filters.owner(player), Filters.participatingInBattle, Filters.mayBeForfeited, filter));
        }
    }

    /**
     * A private effect that causes the specified player to choose a Force to lose or a card from battle to forfeit and
     * schedules the next effect.
     */
    public class ChooseCardToLoseOrForfeitEffect extends AbstractSubActionEffect {
        private String _text = "Choose Force to lose or a card from battle to forfeit";
        private String _playerId;
        private boolean _alreadyFulfilled;
        private Set<String> _finished;
        private String _mayLeaveItTo;
        private ChooseCardToLoseOrForfeitEffect _that;

        /**
         * Creates a private effect that causes the specified player to choose a Force to lose or a card from battle to
         * forfeit and schedules the next effect.
         * @param action the action performing this effect
         * @param playerId the player to lose or forfeit cards
         * @param finished who is done with damage segment actions
         */
        public ChooseCardToLoseOrForfeitEffect(Action action, String playerId, Set<String> finished) {
            super(action);
            _playerId = playerId;
            _finished = finished;
            _that = this;
        }

        /** @param mayLeaveItTo somebody else of the side who is able to pay and is asked next, or null */
        private ChooseCardToLoseOrForfeitEffect(Action action, String playerId, Set<String> finished, String mayLeaveItTo) {
            this(action, playerId, finished);
            _mayLeaveItTo = mayLeaveItTo;
        }

        /** The player did not choose anything. */
        private StandardEffect afterNothing(SwccgGame game) {
            if (game.getGameState().getBattleState().getSides() != null) {
                StandardEffect question = new SideOwes(game, _playerId, _finished).getQuestionAfter(_playerId);
                if (question != null)
                    return question;
            }
            return afterFinished(game, _playerId, _finished);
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
                                subAction.appendEffect(
                                        inTurn(game, _playerId, _finished));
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
                                StandardEffect next = afterNothing(game);
                                if (next != null)
                                    subAction.appendEffect(next);
                                return;
                            }

                            // Choose card to lose or forfeit
                            if (_mayLeaveItTo != null)
                                _text += ", or click 'Done' to leave it to " + _mayLeaveItTo;
                            chooseCardDecision(game, subAction, selectableCards, isOptionalSelection || _mayLeaveItTo != null);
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
            subAction.appendEffect(
                    inTurn(game, _playerId, _finished));
        }

        private void chooseCardDecision(final SwccgGame game, final SubAction subAction, final List<PhysicalCard> selectableCards, final boolean isOptionalSelection) {
            game.getUserFeedback().sendAwaitingDecision(_playerId,
                    new CardsSelectionDecision(_text, selectableCards, isOptionalSelection ? 0 : 1, 1) {
                        @Override
                        public void decisionMade(String result) throws DecisionResultInvalidException {
                            List<PhysicalCard> cards = getSelectedCardsByResponse(result);
                            if (cards.isEmpty()) {
                                StandardEffect next = afterNothing(game);
                                if (next != null)
                                    subAction.appendEffect(next);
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
                                                    subAction.appendEffect(
                                                            inTurn(game, _playerId, _finished));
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
                                    subAction.appendEffect(
                                            inTurn(game, _playerId, _finished));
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
