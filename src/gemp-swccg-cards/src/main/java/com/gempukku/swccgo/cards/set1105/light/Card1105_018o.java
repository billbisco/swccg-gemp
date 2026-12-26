package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.CardsInHandEqualToOrFewerThanCondition;
import com.gempukku.swccgo.cards.effects.PeekAtCardEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CancelCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotLookAtOpponentsHandModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotRemoveCardsFromOpponentsHandModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextModifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.StackedCardResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Title: Scrambled Transmission (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Monnok is no exception, and any face-down card on table may be peeked at.
 */
public class Card1105_018o extends Card1105_018 {
    public Card1105_018o() {
        super();
        setGameText("Deploy on table. Opponent may not look at or remove cards from your hand while you hold < 13 cards. Once per turn, you may peek at any face down card just placed on table, [upload] Logistical Delay, or lose 2 Force to cancel a Political Effect. [Immune to Alter]");
        setTextState(new TextState("1105_18", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2003, 6, 19)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        String opponent = game.getOpponent(playerId);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new MayNotRemoveCardsFromOpponentsHandModifier(self, opponent, new CardsInHandEqualToOrFewerThanCondition(playerId, 12), getCardsKeptOffHand()));
        modifiers.add(new MayNotLookAtOpponentsHandModifier(self, opponent, new CardsInHandEqualToOrFewerThanCondition(playerId, 12), getCardsKeptOffHand()));
        modifiers.add(new ModifyGameTextModifier(self, Filters.Youre_A_Slave, ModifyGameTextType.SCRAMBLED_TRANSMISSION_V__MAY_PEEK_AT_CARD_PLACED_BY_YOURE_A_SLAVE));
        return modifiers;
    }

    /** The opponent's cards that may not look at the hand or remove cards from it (the revised slip overrides this). */
    protected Filter getCardsKeptOffHand() {
        return Filters.any;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        List<TopLevelGameTextAction> actions = new LinkedList<TopLevelGameTextAction>();
        GameTextActionId gameTextActionId = GameTextActionId.OVS__SCRAMBLED_TRANSMISSION__ONCE_PER_TURN;

        if (!GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)) {
            return actions;
        }

        if (GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction upload = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            upload.setText("Take Logistical Delay into hand from Reserve Deck");
            upload.appendUsage(
                    new OncePerTurnEffect(upload));
            upload.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(upload, playerId, Filters.Logistical_Delay, true));
            actions.add(upload);
        }

        Filter politicalEffect = Filters.Political_Effect;
        if (GameConditions.canSpot(game, self, politicalEffect)
                && GameConditions.canTargetToCancel(game, self, politicalEffect)) {
            final TopLevelGameTextAction cancel = new TopLevelGameTextAction(self, gameTextSourceCardId, gameTextActionId);
            cancel.setText("Lose 2 Force to cancel a Political Effect");
            cancel.appendUsage(
                    new OncePerTurnEffect(cancel));
            cancel.appendTargeting(
                    new TargetCardOnTableEffect(cancel, playerId, "Choose Political Effect to cancel", politicalEffect) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                            cancel.appendCost(
                                    new LoseForceEffect(cancel, playerId, 2, true));
                            cancel.allowResponses("Cancel " + targetedCard.getTitle(),
                                    new UnrespondableEffect(cancel) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            PhysicalCard finalTarget = cancel.getPrimaryTargetCard(targetGroupId);
                                            cancel.appendEffect(
                                                    new CancelCardOnTableEffect(cancel, finalTarget));
                                        }
                                    });
                        }
                    });
            actions.add(cancel);
        }

        return actions;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__SCRAMBLED_TRANSMISSION__ONCE_PER_TURN;

        if (effectResult instanceof StackedCardResult
                && TriggerConditions.justStackedCardOn(game, effectResult, Filters.face_down, Filters.any)
                && GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)) {
            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Peek at face-down card");
            action.setActionMsg("Peek at the face-down card just placed on table");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new PeekAtCardEffect(action, playerId, ((StackedCardResult) effectResult).getCard()));
            return Collections.singletonList(action);
        }
        return null;
    }
}
