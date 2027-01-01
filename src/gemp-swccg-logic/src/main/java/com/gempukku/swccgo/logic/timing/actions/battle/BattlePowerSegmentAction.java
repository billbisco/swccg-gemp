package com.gempukku.swccgo.logic.timing.actions.battle;

import com.gempukku.swccgo.common.DestinyType;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.SubAction;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.TriggeringResultEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.AbstractSubActionEffect;
import com.gempukku.swccgo.logic.timing.AbstractSuccessfulEffect;
import com.gempukku.swccgo.logic.timing.GuiUtils;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.logic.timing.StandardEffect;
import com.gempukku.swccgo.logic.timing.results.BattleDestinyDrawsCompleteForBothPlayersResult;
import com.gempukku.swccgo.logic.timing.results.DestinyAddedToTotalPowerOrAttritionResult;
import com.gempukku.swccgo.logic.timing.results.BattleDestinyDrawsCompleteForPlayerResult;
import com.gempukku.swccgo.logic.timing.results.BeforeBattleDestinyDrawsResult;
import com.gempukku.swccgo.logic.timing.results.InitialAttritionCalculatedResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * An action that carries out the power segment of a battle.
 */
public class BattlePowerSegmentAction extends SystemQueueAction {

    /**
     * Creates an action that carries out the power segment of a battle.
     */
    public BattlePowerSegmentAction() {
        appendEffect(
                new PassthruEffect(this) {
                    @Override
                    protected void doPlayEffect(SwccgGame game) {
                        BattleState battleState = game.getGameState().getBattleState();

                        // Perform power segment
                        battleState.reachedPowerSegment();

                        // Player that initiated battle draws destiny first
                        String playerId = battleState.getPlayerInitiatedBattle();
                        String opponent = game.getOpponent(playerId);
                        // Everybody of a side, in the order in which they are asked
                        List<String> players = battleState.getAskingOrder(playerId), opponents = battleState.getAskingOrder(opponent);

                        // Draw destinies to power only (gated: battle may end mid-power-segment)
                        for (String each : players)
                            appendEffect(new ContinuePowerSegmentEffect(_action, new DrawDestinyToPowerOnlyEffect(_action, each)));
                        for (String each : opponents)
                            appendEffect(new ContinuePowerSegmentEffect(_action, new DrawDestinyToPowerOnlyEffect(_action, each)));

                        // Draw battle destinies (gated like weapons-segment canContinue checks)
                        appendEffect(new ContinuePowerSegmentEffect(_action, new TriggeringResultEffect(_action, new BeforeBattleDestinyDrawsResult(playerId))));
                        appendBattleDestinyDraws(players);
                        appendEffect(new ContinuePowerSegmentEffect(_action, new TriggeringResultEffect(_action, new BattleDestinyDrawsCompleteForPlayerResult(playerId))));
                        appendBattleDestinyDraws(opponents);
                        appendEffect(new ContinuePowerSegmentEffect(_action, new TriggeringResultEffect(_action, new BattleDestinyDrawsCompleteForPlayerResult(opponent))));
                        appendEffect(new ContinuePowerSegmentEffect(_action, new TriggeringResultEffect(_action, new BattleDestinyDrawsCompleteForBothPlayersResult(playerId))));

                        // Draw destinies to attrition only
                        for (String each : players)
                            appendEffect(new ContinuePowerSegmentEffect(_action, new DrawDestinyToAttritionOnlyEffect(_action, each)));
                        for (String each : opponents)
                            appendEffect(new ContinuePowerSegmentEffect(_action, new DrawDestinyToAttritionOnlyEffect(_action, each)));

                        // Calculate initial attrition
                        appendEffect(new ContinuePowerSegmentEffect(_action, new CalculateInitialAttritionEffect(_action)));
                    }
                }
        );
    }


    /**
     * A player alone on their side is asked once for all draws. Of several, who can draw more "if unable to otherwise" than
     * the side has besides is asked for that; whoever does it draws for all. Else the first who wants to draws the one for
     * the side's ability, and each of them is asked for what their own cards add.
     */
    private void appendBattleDestinyDraws(List<String> players) {
        DrawFor[] questions = players.size() == 1 ? new DrawFor[]{DrawFor.EVERYTHING} : new DrawFor[]{DrawFor.UNABLE_TO_OTHERWISE, DrawFor.ABILITY, DrawFor.OWN_CARDS};
        for (DrawFor question : questions) {
            for (String each : players)
                appendEffect(new ContinuePowerSegmentEffect(this, new CheckToDrawBattleDestinyEffect(this, each, question)));
        }
    }

    /** What a battle destiny is drawn for. */
    private enum DrawFor {
        EVERYTHING, ABILITY, OWN_CARDS, UNABLE_TO_OTHERWISE
    }

    /**
     * Runs a queued power-segment step only if the battle can still continue
     * (mirrors BattleCheckIfWeaponsSegmentFinishedEffect canContinue gating).
     * Presence can be removed mid-segment (e.g. Program Trap exploding after a destiny draw).
     */
    private class ContinuePowerSegmentEffect extends PassthruEffect {
        private final StandardEffect _effect;

        private ContinuePowerSegmentEffect(Action action, StandardEffect effect) {
            super(action);
            _effect = effect;
        }

        @Override
        protected void doPlayEffect(SwccgGame game) {
            BattleState battleState = game.getGameState().getBattleState();
            if (battleState != null && battleState.canContinue(game)) {
                // Re-queue the gated effect to run next (before remaining queued power-segment steps)
                _action.insertEffect(_effect);
            }
        }
    }

    /**
     * A private effect that causes the specified player to draw destiny to power only.
     */
    /**
     * Emits a result for each card whose modifier caused the player to draw destiny to total power only or attrition only.
     */
    private static void emitDestinyAddedResults(SwccgGame game, ModifierType modifierType, String playerId, float totalDestiny, boolean toPower, boolean toAttrition) {
        GameState gameState = game.getGameState();
        BattleState battleState = gameState.getBattleState();
        if (battleState == null)
            return;
        PhysicalCard battleLocation = battleState.getBattleLocation();
        ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
        List<PhysicalCard> sources = new ArrayList<PhysicalCard>();
        for (Modifier modifier : modifiersQuerying.getModifiersAffectingCard(gameState, modifierType, battleLocation)) {
            int num = toPower ? modifier.getNumDestinyDrawsToPowerOnlyModifier(playerId, gameState, modifiersQuerying)
                    : modifier.getNumDestinyDrawsToAttritionOnlyModifier(playerId, gameState, modifiersQuerying);
            PhysicalCard source = modifier.getSource(gameState);
            if (num > 0 && source != null && !sources.contains(source)) {
                sources.add(source);
            }
        }
        for (PhysicalCard source : sources) {
            game.getActionsEnvironment().emitEffectResult(
                    new DestinyAddedToTotalPowerOrAttritionResult(source, playerId, battleLocation, totalDestiny, toPower, toAttrition));
        }
    }

    private class DrawDestinyToPowerOnlyEffect extends AbstractSubActionEffect {
        private String _playerId;

        /**
         * Creates a private effect that causes the specified player to draw destiny to power only.
         * @param action the action performing this effect
         * @param playerId the player
         */
        private DrawDestinyToPowerOnlyEffect(Action action, String playerId) {
            super(action);
            _playerId = playerId;
        }

        @Override
        public boolean isPlayableInFull(SwccgGame game) {
            return true;
        }

        @Override
        protected SubAction getSubAction(SwccgGame game) {
            final GameState gameState = game.getGameState();
            final BattleState battleState = gameState.getBattleState();
            final SubAction subAction = new SubAction(_action, _playerId);
            if (battleState == null || !battleState.canContinue(game)) {
                return subAction;
            }
            final ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

            // Determine how many destinies to power only player must draw
            final int numDraws = modifiersQuerying.getNumDestinyToTotalPowerAddedBy(gameState, _playerId);
            if (numDraws > 0) {
                if (gameState.getReserveDeckSize(_playerId) > 0) {
                    subAction.appendEffect(
                            new DrawDestinyEffect(_action, _playerId, numDraws, DestinyType.DESTINY_TO_TOTAL_POWER) {
                                @Override
                                protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                    if (totalDestiny != null) {
                                        float bonus = game.getModifiersQuerying().getBonusForDestinyDrawsToTotalPowerOnly(game.getGameState(), _playerId, destinyCardDraws.size());
                                        if (bonus != 0) {
                                            game.getGameState().sendMessage(_playerId + " adds " + GuiUtils.formatAsString(bonus) + " to destiny drawn to power");
                                        }
                                        battleState.increaseTotalDestinyToPowerOnly(_playerId, totalDestiny + bonus, destinyCardDraws.size());
                                        emitDestinyAddedResults(game, ModifierType.NUM_DESTINY_DRAWS_TO_POWER_ONLY, _playerId, totalDestiny + bonus, true, false);
                                    }
                                }
                            });
                }
                else {
                    gameState.sendMessage(_playerId + " can't draw destiny to total power. No more cards in Reserve Deck");
                }
            }

            return subAction;
        }

        @Override
        protected boolean wasActionCarriedOut() {
            return true;
        }
    }

    /**
     * A private effect that allows the specified player to draw battle destiny.
     */
    private class CheckToDrawBattleDestinyEffect extends AbstractSubActionEffect {
        private String _playerId;
        private DrawFor _drawFor;

        /**
         * Creates a private effect that allows the specified player to draw battle destiny.
         * @param action the action performing this effect
         * @param playerId the player
         * @param drawFor what the player is asked for
         */
        private CheckToDrawBattleDestinyEffect(Action action, String playerId, DrawFor drawFor) {
            super(action);
            _playerId = playerId;
            _drawFor = drawFor;
        }

        @Override
        public boolean isPlayableInFull(SwccgGame game) {
            return true;
        }

        private int getNumDraws(GameState gameState, BattleState battleState, ModifiersQuerying modifiersQuerying) {
            // Whoever lost their last card in the battle draws no more
            if (_drawFor != DrawFor.EVERYTHING && !battleState.getAskingOrder(_playerId).contains(_playerId))
                return 0;
            if (_drawFor != DrawFor.EVERYTHING && battleState.isDrawnInstead(_playerId))
                return 0;
            switch (_drawFor) {
                case ABILITY:
                    return !battleState.isDrawnForAbility(_playerId) && modifiersQuerying.isEnoughAbilityForBattleDestiny(gameState, _playerId) ? 1 : 0;
                case OWN_CARDS:
                    return modifiersQuerying.getNumBattleDestinyAddedBy(gameState, _playerId);
                case UNABLE_TO_OTHERWISE:
                    return modifiersQuerying.getNumBattleDestinyDrawsInstead(gameState, _playerId);
                default:
                    return modifiersQuerying.getNumBattleDestinyDraws(gameState, _playerId, false, false);
            }
        }

        /** The teammates who are asked for the same draw after this player. */
        private List<String> getPassTo(GameState gameState, BattleState battleState, ModifiersQuerying modifiersQuerying) {
            List<String> order = battleState.getAskingOrder(_playerId), passTo = new ArrayList<String>();
            if (_drawFor == DrawFor.ABILITY) {
                for (String player : order.subList(order.indexOf(_playerId) + 1, order.size())) {
                    if (gameState.getReserveDeckSize(player) > 0)
                        passTo.add(player);
                }
            }
            return passTo;
        }

        @Override
        protected SubAction getSubAction(SwccgGame game) {
            final GameState gameState = game.getGameState();
            final BattleState battleState = gameState.getBattleState();
            final SubAction subAction = new SubAction(_action, _playerId);
            if (battleState == null || !battleState.canContinue(game)) {
                return subAction;
            }
            final ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

            // Determine how many battle destinies player can draw
            final int numDraws = getNumDraws(gameState, battleState, modifiersQuerying);
            final int numDrawsWithLimit = modifiersQuerying.getNumBattleDestinyDraws(gameState, _playerId, true, false);
            if (numDraws > 0 && numDrawsWithLimit > 0) {
                if (gameState.getReserveDeckSize(_playerId) > 0) {

                    String text = "Do you want to draw " + numDraws + " battle destiny";
                    if (numDrawsWithLimit < numDraws) {
                        text += " (limited to " + numDrawsWithLimit + " draw" + GameUtils.s(numDrawsWithLimit) + ")";
                    }
                    text += "?";

                    // Ask player if they want to draw battle destiny
                    game.getUserFeedback().sendAwaitingDecision(_playerId,
                            new MultipleChoiceAwaitingDecision(text, new String[]{"Yes", "No"}) {
                                {
                                    if (battleState.getSides() != null) {
                                        List<String> order = battleState.getAskingOrder(_playerId);
                                        battleState.setAsked(_playerId, Collections.<String>emptySet(), _drawFor == DrawFor.ABILITY
                                                ? order.subList(0, Math.max(0, order.indexOf(_playerId))) : Collections.<String>emptySet());
                                    }
                                    if (battleState.getSides() != null && !battleState.getSides().alliesOf(_playerId).isEmpty()) {
                                        setParam("choose", "destiny");
                                        setParam("passTo", String.join(",", getPassTo(gameState, battleState, modifiersQuerying)));
                                    }
                                }

                                @Override
                                protected void validDecisionMade(int index, String result) {
                                    if ("Yes".equals(result)) {
                                        if (_drawFor == DrawFor.ABILITY)
                                            battleState.drawsForAbility(_playerId);
                                        if (_drawFor == DrawFor.UNABLE_TO_OTHERWISE)
                                            battleState.drawsInstead(_playerId);
                                        subAction.appendEffect(
                                                new DrawDestinyEffect(_action, _playerId, numDraws, DestinyType.BATTLE_DESTINY) {
                                                    @Override
                                                    protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                                        if (totalDestiny != null) {
                                                            boolean mayCancelBattleDestinyDraws = !game.getModifiersQuerying().mayNotCancelBattleDestinyDraws(game.getGameState(), _playerId, game.getOpponent(_playerId), false);
                                                            List<Boolean> cancelableByOpponent = new ArrayList<Boolean>();
                                                            for (PhysicalCard destinyCardDrawn : destinyCardDraws) {
                                                                cancelableByOpponent.add(mayCancelBattleDestinyDraws && destinyCardDrawn != null);
                                                            }
                                                            battleState.increaseTotalBattleDestinyFromDraws(_playerId, destinyCardDraws, cancelableByOpponent, destinyDrawValues, totalDestiny);
                                                        }
                                                    }
                                                });
                                    }
                                }
                            });
                }
                else {
                    gameState.sendMessage(_playerId + " can't draw battle destiny. No more cards in Reserve Deck");
                }
            }

            return subAction;
        }

        @Override
        protected boolean wasActionCarriedOut() {
            return true;
        }
    }

    /**
     * A private effect that causes the specified player to draw destiny to attrition only.
     */
    private class DrawDestinyToAttritionOnlyEffect extends AbstractSubActionEffect {
        private String _playerId;

        /**
         * Creates a private effect that causes the specified player to draw destiny to attrition only.
         * @param action the action performing this effect
         * @param playerId the player
         */
        private DrawDestinyToAttritionOnlyEffect(Action action, String playerId) {
            super(action);
            _playerId = playerId;
        }

        @Override
        public boolean isPlayableInFull(SwccgGame game) {
            return true;
        }

        @Override
        protected SubAction getSubAction(SwccgGame game) {
            final GameState gameState = game.getGameState();
            final BattleState battleState = gameState.getBattleState();
            final SubAction subAction = new SubAction(_action, _playerId);
            if (battleState == null || !battleState.canContinue(game)) {
                return subAction;
            }
            final ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();

            // Determine how many destinies to attrition only player must draw
            int numDraws = modifiersQuerying.getNumDestinyToAttritionAddedBy(gameState, _playerId);
            if (numDraws > 0 && battleState.getNumUncanceledBattleDestinyDrawn(_playerId) == 0) { //unless total battle destiny exists, numDraws for attrition destinies is an unmodifiable 0
                numDraws = 0;
                gameState.sendMessage("Number of attrition destiny draws for " + _playerId + " reduced to 0 due to not having a total battle destiny.");
            }
            if (numDraws > 0) {
                if (gameState.getReserveDeckSize(_playerId) > 0) {
                    battleState.setDrewDestinyToAttrition(_playerId, true);
                    subAction.appendEffect(
                            new DrawDestinyEffect(_action, _playerId, numDraws, DestinyType.DESTINY_TO_ATTRITION) {
                                @Override
                                protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                                    if (totalDestiny != null) {
                                        battleState.increaseAttritionFromDestinyToAttritionDrawn(_playerId, totalDestiny, destinyCardDraws.size());
                                        emitDestinyAddedResults(game, ModifierType.NUM_DESTINY_DRAWS_TO_ATTRITION_ONLY, _playerId, totalDestiny, false, true);
                                    }
                                }
                            });
                }
                else {
                    gameState.sendMessage(_playerId + " can't draw destiny to attrition. No more cards in Reserve Deck");
                }
            }

            return subAction;
        }

        @Override
        protected boolean wasActionCarriedOut() {
            return true;
        }
    }

    /**
     * A private effect that causes the initial attrition values to be calculated.
     */
    private class CalculateInitialAttritionEffect extends AbstractSuccessfulEffect {

        /**
         * Creates a private effect that causes the initial attrition values to be calculated.
         * @param action the action
         */
        private CalculateInitialAttritionEffect(Action action) {
            super(action);
        }

        @Override
        protected void doPlayEffect(final SwccgGame game) {
            BattleState battleState = game.getGameState().getBattleState();
            if (battleState == null || !battleState.canContinue(game)) {
                return;
            }
            // Determine the initial value of attrition for each player
            battleState.increaseBaseAttrition(game.getDarkPlayer(), battleState.getTotalBattleDestiny(game, game.getLightPlayer()));
            battleState.increaseBaseAttrition(game.getLightPlayer(), battleState.getTotalBattleDestiny(game, game.getDarkPlayer()));
            battleState.baseAttritionCalculated();

            // Emit effect result that can trigger cards that can respond to the attrition being calculated
            game.getActionsEnvironment().emitEffectResult(
                    new InitialAttritionCalculatedResult(battleState.getPlayerInitiatedBattle()));
        }
    }
}
