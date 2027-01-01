package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.AbstractActionProxy;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnActionProxyEffect;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.NoBattleDamageModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set 19: Fennec Shand
 * Text state: o (as first published) (docs/legacy-versions.md "Text states")
 */
public class Card219_006o extends Card219_006 {
    public Card219_006o() {
        super();
        setGameText("If you just initiated battle here, battle damage against you here this turn is canceled. Once per turn, may target opponent's non-'hit' character here. If Fennec on table when target lost this turn, opponent loses 1 Force.");
        setTextState(new TextState("219_6", "Printed",
                "PC card image, 10 August 2022",
                LocalDate.of(2022, 8, 10), LocalDate.of(2024, 12, 30)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        String playerId = self.getOwner();
        if (TriggerConditions.battleInitiatedAt(game, effectResult, playerId, Filters.sameLocation(self))) {
            PhysicalCard location = game.getGameState().getBattleLocation();
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Cancel battle damage against you here this turn");
            action.appendEffect(
                    new AddUntilEndOfTurnModifierEffect(action,
                            new NoBattleDamageModifier(self, Filters.sameLocationId(location), playerId),
                            "Cancels battle damage against " + playerId + " at " + GameUtils.getCardLink(location) + " this turn"));
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OTHER_CARD_ACTION_1;
        Filter nonHitCharacterHere = Filters.and(Filters.opponents(self), Filters.character, Filters.here(self), Filters.not(Filters.hit));
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canTarget(game, self, nonHitCharacterHere)) {
            final String opponent = game.getOpponent(playerId);
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Target character");
            action.setOpponentMeant(opponent);
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Target character", nonHitCharacterHere) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, final PhysicalCard targetedCard) {
                            action.addAnimationGroup(targetedCard);
                            action.allowResponses("Target " + GameUtils.getCardLink(targetedCard),
                                    new UnrespondableEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            final PhysicalCard target = action.getPrimaryTargetCard(targetGroupId);
                                            action.appendEffect(
                                                    new AddUntilEndOfTurnActionProxyEffect(action,
                                                            new AbstractActionProxy() {
                                                                private boolean _lost;

                                                                @Override
                                                                public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                                                                    if (!_lost && TriggerConditions.justLost(game, effectResult, target)
                                                                            && GameConditions.canSpot(game, self, Filters.persona(Persona.FENNEC_SHAND))) {
                                                                        final RequiredGameTextTriggerAction loseForceAction = new RequiredGameTextTriggerAction(self, self.getCardId());
                                                                        loseForceAction.setSingletonTrigger(true);
                                                                        loseForceAction.setText("Make opponent lose 1 Force");
                                                                        loseForceAction.appendEffect(
                                                                                new PassthruEffect(loseForceAction) {
                                                                                    @Override
                                                                                    protected void doPlayEffect(SwccgGame game) {
                                                                                        _lost = true;
                                                                                    }
                                                                                });
                                                                        loseForceAction.appendEffect(
                                                                                new LoseForceEffect(loseForceAction, opponent, 1));
                                                                        return Collections.singletonList(loseForceAction);
                                                                    }
                                                                    return null;
                                                                }
                                                            }));
                                        }
                                    });
                        }
                    });
            return Collections.singletonList(action);
        }
        return null;
    }
}
