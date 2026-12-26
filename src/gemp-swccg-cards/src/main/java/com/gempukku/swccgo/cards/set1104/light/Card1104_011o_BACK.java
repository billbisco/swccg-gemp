package com.gempukku.swccgo.cards.set1104.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerForceLossEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerPhaseEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.FlipCardEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import com.gempukku.swccgo.logic.effects.ReduceForceLossEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Liberation (V)
 * Text state: o (Original Virtual Set 4 slip (4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Force loss is limited to 1, and every marker site you control with a speeder counts.
 */
public class Card1104_011o_BACK extends Card1104_011_BACK {
    public Card1104_011o_BACK() {
        super();
        setGameText("While this side up, each time you must lose Force (except from your card, battle damage, or a Force drain at a battleground) it is limited to 1. Once during each of your control phases, may use 2 Force to [upload] any card. During your control phase, opponent loses 1 Force for each marker site you control with a speeder. Flip this card if you do not control 2 exterior Hoth sites. Place out of play if 1st Marker \"blown away.\"");
        setTextState(new TextState("1104_11_BACK", "Printed",
                "Original Virtual Set 4 slip (4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2003, 6, 10)));
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        String opponent = game.getOpponent(playerId);

        GameTextActionId loseForceId = GameTextActionId.OTHER_CARD_ACTION_2;
        int numSites = Filters.countTopLocationsOnTable(game, getMarkerSites(self));
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, loseForceId, Phase.CONTROL)
                && numSites > 0) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, loseForceId);
            action.setText("Make opponent lose " + numSites + " Force");
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            action.appendEffect(
                    new LoseForceEffect(action, opponent, numSites));
            actions.add(action);
        }

        GameTextActionId takeCardId = GameTextActionId.LEGACY__LIBERATION__TAKE_ANY_CARD;
        if (GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, takeCardId, Phase.CONTROL)
                && GameConditions.canUseForce(game, playerId, 2)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, takeCardId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, gameTextSourceCardId, takeCardId);
            action.setText("Take any card into hand from Reserve Deck");
            action.appendUsage(
                    new OncePerPhaseEffect(action));
            action.appendCost(
                    new UseForceEffect(action, playerId, 2));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.any, true));
            actions.add(action);
        }

        return actions;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<RequiredGameTextTriggerAction> actions = new LinkedList<RequiredGameTextTriggerAction>();

        GameTextActionId reduceActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        if (TriggerConditions.isAboutToLoseForceMoreThan(game, effectResult, playerId, 1)
                && !TriggerConditions.isAboutToLoseForceFromCard(game, effectResult, playerId, Filters.your(self))
                && !TriggerConditions.isAboutToLoseForceFromBattleDamage(game, effectResult, playerId)
                && !TriggerConditions.isAboutToLoseForceFromForceDrainAt(game, effectResult, playerId, Filters.battleground)
                && GameConditions.canReduceForceLoss(game)
                && GameConditions.isOncePerForceLoss(game, self, playerId, gameTextSourceCardId, reduceActionId)) {
            int numToReduce = 1;
            if (numToReduce > 0) {
                RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, reduceActionId);
                action.setText("Limit Force loss to 1");
                action.setActionMsg("Limit Force loss to 1");
                action.appendUsage(
                        new OncePerForceLossEffect(action));
                action.appendEffect(
                        new ReduceForceLossEffect(action, playerId, 1, 0, true));
                actions.add(action);
            }
        }

        GameTextActionId loseForceId = GameTextActionId.OTHER_CARD_ACTION_2;
        int numSites = Filters.countTopLocationsOnTable(game, getMarkerSites(self));
        if (TriggerConditions.isEndOfYourPhase(game, effectResult, Phase.CONTROL, playerId)
                && GameConditions.isOnceDuringYourPhase(game, self, playerId, gameTextSourceCardId, loseForceId, Phase.CONTROL)
                && numSites > 0) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, loseForceId);
            action.setPerformingPlayer(playerId);
            action.setText("Make opponent lose " + numSites + " Force");
            action.appendEffect(
                    new LoseForceEffect(action, opponent, numSites));
            actions.add(action);
        }

        if (TriggerConditions.isTableChanged(game, effectResult)
                && GameConditions.canBeFlipped(game, self)
                && !GameConditions.controls(game, playerId, 2, SpotOverride.INCLUDE_EXCLUDED_FROM_BATTLE, Filters.exterior_Hoth_site)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setText("Flip");
            action.setActionMsg(null);
            action.appendEffect(
                    new FlipCardEffect(action, self));
            actions.add(action);
        }

        if (TriggerConditions.isBlownAwayLastStep(game, effectResult, Filters.title(Title.Main_Power_Generators, true))) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Place out of play");
            action.setActionMsg("Place " + GameUtils.getCardLink(self) + " out of play");
            action.appendEffect(
                    new PlaceCardOutOfPlayFromTableEffect(action, self));
            actions.add(action);
        }

        return actions;
    }

    /** The marker sites that count for the Force loss (the 2003 erratum overrides this). */
    protected Filter getMarkerSites(PhysicalCard self) {
        return Filters.and(Filters.marker_site, Filters.controlsWith(self.getOwner(), self, Filters.speeder));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return Card1104_011o.restrictions(self);
    }
}
