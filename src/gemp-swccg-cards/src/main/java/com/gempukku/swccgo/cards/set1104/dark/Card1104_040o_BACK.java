package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.ControlsCondition;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.cards.evaluators.OnTableEvaluator;
import com.gempukku.swccgo.cards.set1220.dark.Card1220_072;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.NoOpponentCondition;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromLostPileEffect;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.DestinyWhenDrawnForWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainBonusesMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalBattleDestinyModifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Imperial Control (V)
 * Text state: o (Original Virtual Set 4 slip (4 February 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Takes any card except an AT-AT from Lost Pile; your AT-ATs are destiny +1 when drawn for weapon or battle destiny; Walker Garrison is an ordinary Interrupt.
 */
public class Card1104_040o_BACK extends Card1104_040_BACK {
    public Card1104_040o_BACK() {
        super();
        setGameText("While this side up, Rebel Base Occupation is canceled. Your Force drain bonuses may not be canceled unless opponent controls a Hoth location. Once during each of your deploy phases, you may [download] any marker site. Once per turn when you deploy an AT-AT, you may take one card (except an AT-AT) from Lost Pile into hand. For each Imperial in a battle at the Hoth system, your total battle destiny is + 1. Your AT-ATs are destiny + 1 when drawn for weapon or battle destiny.");
        setTextState(new TextState("1104_40_BACK", "Printed",
                "Original Virtual Set 4 slip (4 February 2003)",
                LocalDate.of(2003, 2, 4), LocalDate.of(2006, 12, 4)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId takeActionId = GameTextActionId.OVS__IMPERIAL_CONTROL__TAKE_FROM_LOST_PILE;
        if (TriggerConditions.justDeployed(game, effectResult, playerId, Filters.AT_AT)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, takeActionId)
                && GameConditions.canTakeCardsIntoHandFromLostPile(game, playerId, self, takeActionId)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, takeActionId);
            action.setText("Take a card into hand from Lost Pile");
            action.setActionMsg("Take any one card (except an AT-AT) from Lost Pile into hand");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new TakeCardIntoHandFromLostPileEffect(action, playerId, Filters.not(Filters.AT_AT), false));
            return Collections.singletonList(action);
        }
        return null;
    }

    // "Revolution is canceled" (for remainder of game) and "Rebel Base Occupation is canceled"
    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        return Card1220_072.cancelAsPlayed(game, effect, self, gameTextSourceCardId, Filters.title(Title.Rebel_Base_Occupation));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return Card1220_072.cancelOnTable(game, effectResult, self, gameTextSourceCardId, Filters.title(Title.Rebel_Base_Occupation), "Rebel Base Occupation");
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.addAll(Card1104_040o.restrictions(self));
        modifiers.add(new TotalBattleDestinyModifier(self, Filters.Hoth_system, new OnTableEvaluator(self, Filters.and(Filters.Imperial, Filters.at(Filters.Hoth_system))), playerId, true));
        modifiers.add(new ForceDrainBonusesMayNotBeCanceledModifier(self,
                new NoOpponentCondition(game, playerId, each -> new ControlsCondition(each, Filters.Hoth_location)), Filters.your(playerId)));
        modifiers.add(new DestinyWhenDrawnForWeaponDestinyModifier(self, Filters.and(Filters.your(self), Filters.AT_AT), 1));
        modifiers.add(new DestinyWhenDrawnForBattleDestinyModifier(self, Filters.and(Filters.your(self), Filters.AT_AT), 1));
        return modifiers;
    }
}
