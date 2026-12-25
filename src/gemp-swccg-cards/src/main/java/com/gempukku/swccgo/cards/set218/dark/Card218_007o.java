package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelForceRetrievalEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnActionProxyEffect;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.choose.PlaceCardOutOfPlayFromLostPileEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotCancelBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set 18: A Dark Time For The Rebellion & Tarkin's Orders
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card218_007o extends Card218_007 {
    public Card218_007o() {
        super();
        setGameText("For remainder of turn, opponent's Force retrieval using Resistance characters' game text is canceled. OR For remainder of turn, opponent may not cancel your battle destiny draws. OR Search opponent's Lost Pile; place one device you find there out of play. OR Cancel It Could Be Worse. OR Cancel Projection Of A Skywalker at an opponent's planet site.");
        setTextState(new TextState("218_7", "Printed",
                "PC card image, 21 April 2022",
                LocalDate.of(2022, 4, 21), LocalDate.of(2022, 12, 12)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self) {
        final String opponent = game.getOpponent(playerId);
        List<PlayInterruptAction> actions = new LinkedList<>();

        final PlayInterruptAction retrievalAction = new PlayInterruptAction(game, self);
        retrievalAction.setText("Cancel opponent's Force retrieval");
        retrievalAction.allowResponses("Cancel opponent's Force retrieval using Resistance characters' game text for remainder of turn",
                new RespondablePlayCardEffect(retrievalAction) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        retrievalAction.appendEffect(
                                new AddUntilEndOfTurnActionProxyEffect(retrievalAction,
                                        new AbstractActionProxy() {
                                            @Override
                                            public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                                                if (TriggerConditions.isForceRetrievalJustInitiated(game, effectResult, opponent)) {
                                                    PhysicalCard source = game.getGameState().getTopForceRetrievalState().getForceRetrievalEffect().getAction().getActionSource();
                                                    if (source != null && Filters.Resistance_character.accepts(game, source)) {
                                                        RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, self.getCardId());
                                                        action.setText("Cancel Force retrieval");
                                                        action.appendEffect(
                                                                new CancelForceRetrievalEffect(action));
                                                        return Collections.singletonList(action);
                                                    }
                                                }
                                                return null;
                                            }
                                        }));
                    }
                });
        actions.add(retrievalAction);

        final PlayInterruptAction battleDestinyAction = new PlayInterruptAction(game, self);
        battleDestinyAction.setText("Affect battle destiny draws");
        battleDestinyAction.allowResponses("Prevent opponent from canceling your battle destiny draws for remainder of turn",
                new RespondablePlayCardEffect(battleDestinyAction) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        battleDestinyAction.appendEffect(
                                new AddUntilEndOfTurnModifierEffect(battleDestinyAction,
                                        new MayNotCancelBattleDestinyModifier(self, playerId, opponent),
                                        "Prevents " + opponent + " from canceling " + playerId + "'s battle destiny draws"));
                    }
                });
        actions.add(battleDestinyAction);

        GameTextActionId gameTextActionId = GameTextActionId.A_DARK_TIME_FOR_THE_REBELLION_AND_TARKINS_ORDERS__SEARCH_OPPONENTS_LOST_PILE;
        if (GameConditions.canSearchOpponentsLostPile(game, playerId, self, gameTextActionId)) {
            final PlayInterruptAction deviceAction = new PlayInterruptAction(game, self, gameTextActionId);
            deviceAction.setText("Search opponent's Lost Pile");
            deviceAction.allowResponses("Search opponent's Lost Pile and place one device found there out of play",
                    new RespondablePlayCardEffect(deviceAction) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            deviceAction.appendEffect(
                                    new PlaceCardOutOfPlayFromLostPileEffect(deviceAction, playerId, opponent, Filters.device, false));
                        }
                    });
            actions.add(deviceAction);
        }

        if (GameConditions.canTargetToCancel(game, self, Filters.It_Could_Be_Worse)) {
            PlayInterruptAction action = new PlayInterruptAction(game, self);
            CancelCardActionBuilder.buildCancelCardAction(action, Filters.It_Could_Be_Worse, Title.It_Could_Be_Worse);
            actions.add(action);
        }

        Filter projection = Filters.and(Filters.title(Title.Projection_Of_A_Skywalker), Filters.attachedTo(Filters.and(Filters.opponents(self), Filters.planet_site)));
        if (GameConditions.canTargetToCancel(game, self, projection)) {
            PlayInterruptAction action = new PlayInterruptAction(game, self);
            CancelCardActionBuilder.buildCancelCardAction(action, projection, Title.Projection_Of_A_Skywalker);
            actions.add(action);
        }
        return actions;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(String playerId, SwccgGame game, Effect effect, PhysicalCard self) {
        if (TriggerConditions.isPlayingCard(game, effect, Filters.It_Could_Be_Worse)
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {
            PlayInterruptAction action = new PlayInterruptAction(game, self);
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return Collections.singletonList(action);
        }
        return null;
    }
}
