package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.cards.AbstractEpicEventDeployable;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.SetWhileInPlayDataEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.asking.AskHint;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.DrawRaceDestinyEffect;
import com.gempukku.swccgo.logic.effects.FinishPodraceEffect;
import com.gempukku.swccgo.logic.effects.InitiatePodraceEffect;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;


/**
 * Set: Tatooine
 * Type: Epic Event
 * Title: Boonta Eve Podrace
 */
public class Card11_079 extends AbstractEpicEventDeployable {
    public Card11_079() {
        super(Side.DARK, PlayCardZoneOption.ATTACHED, Title.Boonta_Eve_Podrace, Uniqueness.UNRESTRICTED, ExpansionSet.TATOOINE, Rarity.R);
        setGameText("Deploy on Podrace Arena. Once per game, either player may initiate a Podrace: During your control phase, each player may draw one race destiny. Each player may place any drawn race destiny on their Podracer (or on Podrace Arena if they have none) or in their Used Pile. During any move phase, winner is any player with a race total > 24 and greater than opponent's highest race total. Winner retrieves 6 Force and loser loses 6 Force. Place all race destiny cards in owner's Used Piles and all Podracers are lost.");
        setForEveryPlayer();
        addIcons(Icon.EPISODE_I, Icon.TATOOINE);
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        return Filters.Podrace_Arena;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();
        GameTextActionId gameTextActionId = GameTextActionId.BOONTA_EVE_PODRACE__INITIATE_PODRACE;

        // Check condition(s)
        if (!GameConditions.isDuringPodrace(game)
                && GameConditions.isOncePerGame(game, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Initiate a Podrace");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new InitiatePodraceEffect(action));
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;

        // Check condition(s)
        if (GameConditions.isDuringPodraceInitiatedByCard(game, self)
                && (game.getGameState().getSeatsInPlay() != null
                ? GameConditions.isOnceDuringPodraceControlPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                : GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.CONTROL))
                && GameConditions.canDrawRaceDestiny(game, playerId)
                && !GameConditions.cardHasWhileInPlayDataSet(self)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Draw race destiny");
            action.setAskHint(AskHint.MOMENT);
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DrawRaceDestinyEffect(action));
            action.appendEffect(
                    new SetWhileInPlayDataEffect(action, self, new WhileInPlayData())
            );
            actions.add(action);
        }

        return actions;
    }

    @Override
    protected List<TopLevelGameTextAction> getOpponentsCardGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<>();
        GameTextActionId gameTextActionId = GameTextActionId.BOONTA_EVE_PODRACE__INITIATE_PODRACE;

        // Check condition(s)
        if (!GameConditions.isDuringPodrace(game)
                && GameConditions.isOncePerGame(game, self, gameTextActionId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Initiate a Podrace");
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new InitiatePodraceEffect(action));
            actions.add(action);
        }

        gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;

        // Check condition(s)
        if (GameConditions.isDuringPodraceInitiatedByCard(game, self)
                && (game.getGameState().getSeatsInPlay() != null
                ? GameConditions.isOnceDuringPodraceControlPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                : game.getGameState().getCurrentPlayerId().equals(self.getOwner())
                        && GameConditions.isOnceDuringOpponentsPhase(game, self, playerId, gameTextSourceCardId, gameTextActionId, Phase.CONTROL))
                && GameConditions.canDrawRaceDestiny(game, playerId)) {

            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Draw race destiny");
            action.setAskHint(AskHint.MOMENT);
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            // Perform result(s)
            action.appendEffect(
                    new DrawRaceDestinyEffect(action));
            actions.add(action);
        }

        return actions;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();

        if(TriggerConditions.isStartOfYourTurn(game, effectResult, self)){
            self.setWhileInPlayData(null);
        }

        // Check condition(s)
        if (GameConditions.isDuringPodraceInitiatedByCard(game, self)
                && !GameConditions.isPodraceFinishing(game)
                && TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.isDuringEitherPlayersPhase(game, Phase.MOVE)) {
            GameState gameState = game.getGameState();
            ModifiersQuerying modifiersQuerying = game.getModifiersQuerying();
            String winner = modifiersQuerying.getPlayerLeadingPodrace(gameState);
            if (winner != null && modifiersQuerying.getHighestRaceTotal(gameState, winner) > 24) {

                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setSingletonTrigger(true);
                action.setText("Finish Podrace");
                action.setActionMsg(null);
                // Perform result(s)
                boolean retrieveForceIntoHand = gameState.getSeatsInPlay() != null ? GameConditions.isPodraceForceTakenIntoHand(game, self, winner)
                        : GameConditions.hasGameTextModification(game, self, ModifyGameTextType.BOONTA_EVE_PODRACE__RETRIEVE_FORCE_INTO_HAND) && (winner.equals(playerId));
                action.appendEffect(
                        new FinishPodraceEffect(action, 6, 6, retrieveForceIntoHand));
                return Collections.singletonList(action);

            }
        }
        return null;
    }
}
