package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.actions.MoveUsingLandspeedAction;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.effects.AddCardsToMoveUsingLandspeedSimultaneouslyEffect;
import com.gempukku.swccgo.logic.effects.TargetCardsOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.modifiers.MayMoveModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.MovingUsingLandspeedResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Rebel Squad Leader
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Rebel Squad Leader]] and its image (ANH-L-rebelsquadleader-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, Rebel Guards may move only together with the Rebel Squad Leader, each at normal use of the Force; the errata lets Rebel Guards at the same site move on their own.
 * Otherwise this state plays as the bare card (Card2_018).
 */
public class Card2_018o extends Card2_018 {
    public Card2_018o() {
        super();
        setGameText("When moving with a 'squad' of exactly three troopers and/or Rebel Guards, all four move for 1 Force. Your troopers and Rebel Guards at same site are forfeit +1. Rebel Guards may move with Rebel Squad Leader (at normal use of the Force).");
        setTextState(new TextState("2_18", "Printed", "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>(super.getGameTextWhileActiveInPlayModifiers(game, self));
        modifiers.removeIf(modifier -> modifier instanceof MayMoveModifier);
        final int permCardId = self.getPermanentCardId();
        modifiers.add(new MayMoveModifier(self, Filters.and(Filters.Rebel_Guard, Filters.atSameSite(self)), new Condition() {
            @Override
            public boolean isFulfilled(GameState gameState, ModifiersQuerying modifiersQuerying) {
                // While Rebel Squad Leader is moving using landspeed
                for (Action action : gameState.getGame().getActionsEnvironment().getActionsInProgress()) {
                    if (action instanceof MoveUsingLandspeedAction && action.getActionAttachedToCard() != null
                            && action.getActionAttachedToCard().getPermanentCardId() == permCardId) {
                        return true;
                    }
                }
                return false;
            }
        }));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();
        List<OptionalGameTextTriggerAction> squadActions = super.getGameTextOptionalAfterTriggers(playerId, game, effectResult, self, gameTextSourceCardId);
        if (squadActions != null) {
            actions.addAll(squadActions);
        }

        // Check condition(s)
        if (TriggerConditions.movingUsingLandspeed(game, effectResult, self)) {
            final MovingUsingLandspeedResult movingResult = (MovingUsingLandspeedResult) effectResult;
            final PhysicalCard toLocation = movingResult.getMovingTo();
            Collection<PhysicalCard> rebelGuards = Filters.filterActive(game, self, Filters.and(Filters.your(self), Filters.Rebel_Guard, Filters.other(self),
                    Filters.not(Filters.in(movingResult.getAllCardsMoving())), Filters.present(self),
                    Filters.movableAsRegularMoveUsingLandspeed(playerId, movingResult.isReact(), movingResult.isMoveAway(), false, 0, null, Filters.sameCardId(toLocation))));
            if (!rebelGuards.isEmpty()) {
                float highestCost = 0;
                for (PhysicalCard rebelGuard : rebelGuards) {
                    highestCost = Math.max(highestCost, getCostToMove(game, rebelGuard, movingResult));
                }
                int maximum = highestCost > 0 ? (int) (GameConditions.forceAvailableToUse(game, playerId) / highestCost) : rebelGuards.size();
                if (maximum > 0) {
                    final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
                    action.setText("Move with Rebel Guards");
                    // Choose target(s)
                    action.appendTargeting(
                            new TargetCardsOnTableEffect(action, playerId, "Choose Rebel Guards to move with Rebel Squad Leader", 1, maximum, Filters.in(rebelGuards)) {
                                @Override
                                protected void cardsTargeted(int targetGroupId, final Collection<PhysicalCard> targetedGuards) {
                                    action.addAnimationGroup(targetedGuards);
                                    float cost = 0;
                                    for (PhysicalCard targetedGuard : targetedGuards) {
                                        cost += getCostToMove(game, targetedGuard, movingResult);
                                    }
                                    // Pay cost(s)
                                    if (cost > 0) {
                                        action.appendCost(
                                                new UseForceEffect(action, playerId, cost));
                                    }
                                    // Allow response(s)
                                    action.allowResponses("Move " + GameUtils.getAppendedNames(targetedGuards) + " with " + GameUtils.getCardLink(self) + " to " + GameUtils.getCardLink(toLocation),
                                            new UnrespondableEffect(action) {
                                                @Override
                                                protected void performActionResults(Action targetingAction) {
                                                    action.appendEffect(
                                                            new AddCardsToMoveUsingLandspeedSimultaneouslyEffect(action, targetedGuards, movingResult));
                                                }
                                            }
                                    );
                                }
                            }
                    );
                    actions.add(action);
                }
            }
        }
        return actions;
    }

    private static float getCostToMove(SwccgGame game, PhysicalCard card, MovingUsingLandspeedResult movingResult) {
        return game.getModifiersQuerying().getMoveUsingLandspeedCost(game.getGameState(), card, movingResult.getMovingFrom(), movingResult.getMovingTo(), movingResult.isReact(), 0);
    }
}
