package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OccupiesMoreThanOpponentCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.effects.CancelDestinyAndCauseRedrawEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.RetrieveCardEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeDestinyCardIntoHandEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotDrawMoreThanBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Domination (V)
 * Text state: o (Original Virtual Set 4 slip (by 4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * The Imperial may be drawn for any destiny, once per turn. Neither player may draw more than two battle destiny; everything is suspended while opponent occupies more locations.
 */
public class Card1104_039o extends Card1104_039 {
    public Card1104_039o() {
        super();
        setGameText("Deploy on table. If you have any non-Imperial characters (or starships) on table, place in Lost Pile. Neither player may draw more than two battle destiny in a battle. Whenever you initiate (or win) a battle, you may retrieve any one Imperial, and once per turn, whenever you draw an Imperial for destiny, you may take that card into hand to cause a redraw. Suspended while opponent occupies more locations than you do. [Immune to Alter]");
        setTextState(new TextState("1104_39", "Printed",
                "Original Virtual Set 4 slip (by 4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        if (!occupiesFewerLocationsThanOpponent(game, self)) {
            GameTextActionId retrieveActionId = GameTextActionId.LEGACY__IMPERIAL_DOMINATION_V__RETRIEVE_IMPERIAL;
            if (TriggerConditions.battleInitiated(game, effectResult, playerId) || TriggerConditions.wonBattle(game, effectResult, playerId)) {
                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, playerId, gameTextSourceCardId, retrieveActionId);
                action.setText("Retrieve an Imperial");
                action.appendEffect(
                        new RetrieveCardEffect(action, playerId, Filters.Imperial));
                actions.add(action);
            }

            if (TriggerConditions.isDestinyJustDrawnBy(game, effectResult, playerId)
                    && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId)
                    && GameConditions.isDestinyCardMatchTo(game, Filters.Imperial)
                    && GameConditions.canTakeDestinyCardIntoHand(game, playerId)
                    && GameConditions.canCancelDestinyAndCauseRedraw(game, playerId)) {
                final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Take Imperial into hand and redraw");
                action.appendUsage(
                        new OncePerTurnEffect(action));
                action.appendEffect(
                        new TakeDestinyCardIntoHandEffect(action));
                action.appendEffect(
                        new CancelDestinyAndCauseRedrawEffect(action));
                actions.add(action);
            }
        }
        return actions.isEmpty() ? null : actions;
    }

    private boolean occupiesFewerLocationsThanOpponent(SwccgGame game, PhysicalCard self) {
        String playerId = self.getOwner();
        int yours = Filters.countTopLocationsOnTable(game, Filters.occupies(playerId));
        return !GameConditions.isTrueForNoOpponent(game, playerId, opponent -> yours < Filters.countTopLocationsOnTable(game, Filters.occupies(opponent)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        Condition notSuspended = new NotCondition(new OccupiesMoreThanOpponentCondition(opponent, Filters.location));
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotDrawMoreThanBattleDestinyModifier(self, notSuspended, 2, playerId));
        modifiers.add(new MayNotDrawMoreThanBattleDestinyModifier(self, notSuspended, 2, opponent));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isTableChanged(game, effectResult)
                && !occupiesFewerLocationsThanOpponent(game, self)
                && GameConditions.canSpot(game, self, Filters.and(Filters.your(self),
                Filters.or(Filters.and(Filters.character, Filters.not(Filters.Imperial)),
                        Filters.and(Filters.starship, Filters.not(Filters.Imperial_starship)))))) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setSingletonTrigger(true);
            action.setText("Place in Lost Pile");
            action.setActionMsg("Place " + GameUtils.getCardLink(self) + " in Lost Pile");
            action.appendEffect(
                    new LoseCardFromTableEffect(action, self));
            return Collections.singletonList(action);
        }
        return null;
    }
}
