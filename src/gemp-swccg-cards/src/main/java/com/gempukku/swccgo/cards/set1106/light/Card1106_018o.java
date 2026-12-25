package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfForceDrainModifierEffect;
import com.gempukku.swccgo.logic.effects.choose.ChooseStackedCardEffect;
import com.gempukku.swccgo.logic.effects.choose.DeployStackedCardEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Rebel Planners (V)
 * Text state: o (Original Virtual Set 6 slip (31 December 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Any system may become the Hidden Base indicator; it may be canceled; with Systems Will Slip Through Your Fingers, once per turn, game text that prevents canceling a Force drain is disregarded. The slips of 31 December 2003, 12 January 2004 and October 2004 play the same.
 */
public class Card1106_018o extends Card1106_018 {
    public Card1106_018o() {
        super();
        setGameText("Deploy on table. If Hidden Base on table: Once per game, may exchange Hidden Base indicator with a system under your Starting Effect, and once per turn, may deploy a system from under your Starting Effect. If Systems Will Slip Through Your Fingers on table: Once per turn, you may disregard game text which prevents a Force drain from being cancelled. (Immune to Boring Conversation Anyway and Alter.)");
        addImmuneToCardTitle(Title.Boring_Conversation_Anyway);
        setTextState(new TextState("1106_18", "Printed",
                "Original Virtual Set 6 slip (31 December 2003)",
                LocalDate.of(2003, 12, 31), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        final PhysicalCard hiddenBase = Filters.findFirstFromAllOnTable(game, Filters.Hidden_Base);
        final PhysicalCard startingEffect = Filters.findFirstActive(game, self, Filters.and(Filters.your(self), Filters.Starting_Effect));
        if (hiddenBase == null || startingEffect == null) {
            return null;
        }
        final Filter system = systemFilter();
        final Filter parsecSystem = systemFilter();

        GameTextActionId deployId = GameTextActionId.OVS__REBEL_PLANNERS__DEPLOY_SYSTEM_FROM_STARTING_EFFECT;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, deployId)
                && GameConditions.canDeployStackedCard(game, self, startingEffect, system, true, false)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, deployId);
            action.setText("Deploy system from under Starting Effect");
            action.setActionMsg("Deploy a system from under " + GameUtils.getCardLink(startingEffect));
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new DeployStackedCardEffect(action, startingEffect, system, true, false));
            actions.add(action);
        }

        GameTextActionId exchangeId = GameTextActionId.OVS__REBEL_PLANNERS__EXCHANGE_HIDDEN_BASE_INDICATOR;
        if (GameConditions.isOncePerGame(game, self, exchangeId)
                && !game.getGameState().getStackedCards(hiddenBase).isEmpty()
                && hasStacked(game, startingEffect, parsecSystem)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, exchangeId);
            action.setText("Exchange Hidden Base indicator");
            action.setActionMsg("Exchange Hidden Base indicator with a system under " + GameUtils.getCardLink(startingEffect));
            action.appendUsage(
                    new OncePerGameEffect(action));
            action.appendEffect(
                    new ChooseStackedCardEffect(action, playerId, startingEffect, parsecSystem, false) {
                        @Override
                        public String getChoiceText(int numCardsToChoose) {
                            return "Choose a system to become the Hidden Base indicator";
                        }

                        @Override
                        protected boolean getUseShortcut() {
                            return true;
                        }

                        @Override
                        protected void cardSelected(final PhysicalCard newIndicator) {
                            action.addAnimationGroup(newIndicator);
                            action.appendEffect(
                                    new PassthruEffect(action) {
                                        @Override
                                        protected void doPlayEffect(SwccgGame game) {
                                            Collection<PhysicalCard> indicators = game.getGameState().getStackedCards(hiddenBase);
                                            if (indicators.isEmpty()) {
                                                return;
                                            }
                                            PhysicalCard oldIndicator = indicators.iterator().next();
                                            game.getGameState().sendMessage(playerId + " exchanges Hidden Base indicator with " + GameUtils.getCardLink(newIndicator));
                                            game.getGameState().relocateCardAsStacked(newIndicator, hiddenBase, true, true);
                                            game.getGameState().relocateCardAsStacked(oldIndicator, startingEffect, true, true);
                                        }
                                    });
                        }
                    });
            actions.add(action);
        }
        return actions;
    }

    private static Filter systemFilter() {
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return physicalCard.getBlueprint().getCardSubtype() == CardSubtype.SYSTEM;
            }
        };
    }

    private static boolean hasStacked(SwccgGame game, PhysicalCard stackedOn, Filter filter) {
        for (PhysicalCard stacked : game.getGameState().getStackedCards(stackedOn)) {
            if (filter.accepts(game, stacked)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return null;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, final SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        GameTextActionId id1 = GameTextActionId.OTHER_CARD_ACTION_1;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, id1)
                && TriggerConditions.forceDrainInitiatedBy(game, effectResult, game.getOpponent(playerId)) && GameConditions.canSpot(game, self, Filters.Systems_Will_Slip_Through_Your_Fingers)) {
            final OptionalGameTextTriggerAction action1 = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, id1);
            action1.setText("Disregard text that prevents canceling");
            action1.appendUsage(
                    new OncePerTurnEffect(action1));
            action1.appendEffect(
                    new AddUntilEndOfForceDrainModifierEffect(action1, new SpecialFlagModifier(self, ModifierFlag.LEGACY__MAY_CANCEL_FORCE_DRAINS_REGARDLESS_OF_GAME_TEXT, playerId), "Disregards game text that prevents the Force drain from being canceled"));
            actions.add(action1);
        }
        return actions;
    }
}
