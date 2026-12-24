package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddCardsToMoveUsingLandspeedSimultaneouslyEffect;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.TargetCardsOnTableEffect;
import com.gempukku.swccgo.logic.effects.UnrespondableEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.MayMoveModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.Force;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.MovingUsingLandspeedResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: A New Hope
 * Title: Imperial Squad Leader
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Imperial Squad Leader]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed his own forfeit is +1 too ("your troopers at same site"), and Imperial Trooper Guards may move only with him
 * (at normal use of the Force), not on their own; Guards may also be part of the 'squad' that moves for 1 Force.
 */
public class Card2_092o extends Card2_092 {
    public Card2_092o() {
        super();
        setGameText("When moving with a 'squad' of exactly three troopers, all four move for 1 Force. Your troopers at same site are forfeit +1. Imperial Trooper Guards may move with Imperial Squad Leader (at normal use of the Force).");
        setTextState(new TextState("2_92", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForfeitModifier(self, Filters.and(Filters.your(self), Filters.trooper, Filters.atSameSite(self)), 1));
        return modifiers;
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (!TriggerConditions.movingUsingLandspeed(game, effectResult, self)) {
            return null;
        }
        final MovingUsingLandspeedResult movingResult = (MovingUsingLandspeedResult) effectResult;
        final PhysicalCard toLocation = movingResult.getMovingTo();
        Filter mayJoin = Filters.and(Filters.your(self), Filters.other(self), Filters.present(self), Filters.not(Filters.in(movingResult.getAllCardsMoving())));
        Filter guard = Filters.and(mayJoin, Filters.Imperial_Trooper_Guard, Filters.hasNotPerformedRegularMove);
        Collection<PhysicalCard> guards = Filters.filterActive(game, self, guard);
        List<OptionalGameTextTriggerAction> actions = new LinkedList<OptionalGameTextTriggerAction>();

        // 'Squad' of exactly three troopers (Guards may move with him, so they count): all four move for 1 Force
        if (!Filters.canSpot(movingResult.getAllCardsMoving(), game, Filters.and(Filters.your(self), Filters.other(self), Filters.trooper))) {
            Collection<PhysicalCard> troopers = Filters.filterActive(game, self, Filters.or(guard, Filters.and(mayJoin, Filters.trooper,
                    Filters.movableAsRegularMoveUsingLandspeed(playerId, movingResult.isReact(), movingResult.isMoveAway(), true, 0, null, Filters.sameCardId(toLocation)))));
            if (movingResult.isReact()) {
                troopers = Filters.filter(troopers, game, Filters.isCardEligibleToJoinMoveAsReact);
            }
            if (troopers.size() >= 3) {
                OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_1);
                action.setText("Move with 'squad'");
                joinMove(action, self, playerId, "Choose three troopers to move as 'squad'", 3, 3, troopers, movingResult, false);
                actions.add(action);
            }
        }

        // Guards move with him at normal use of the Force (1 each)
        if (!movingResult.isReact() && !guards.isEmpty() && GameConditions.canUseForce(game, playerId, 1)) {
            int max = Math.min(guards.size(), GameConditions.forceAvailableToUse(game, playerId));
            OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, GameTextActionId.OTHER_CARD_ACTION_2);
            action.setText("Move Imperial Trooper Guards with him");
            joinMove(action, self, playerId, "Choose Imperial Trooper Guards to move with him", 1, max, guards, movingResult, true);
            actions.add(action);
        }
        return actions;
    }

    private void joinMove(final OptionalGameTextTriggerAction action, final PhysicalCard self, final String playerId, String choiceText, int min, int max, Collection<PhysicalCard> cards, final MovingUsingLandspeedResult movingResult, final boolean payForEach) {
        // Choose target(s)
        action.appendTargeting(
                new TargetCardsOnTableEffect(action, playerId, choiceText, min, max, Filters.in(cards)) {
                    @Override
                    protected void cardsTargeted(int targetGroupId, final Collection<PhysicalCard> targetedCards) {
                        action.addAnimationGroup(targetedCards);
                        if (payForEach) {
                            // Pay cost(s)
                            action.appendCost(
                                    new UseForceEffect(action, playerId, targetedCards.size()));
                        }
                        // Allow response(s)
                        action.allowResponses("Move " + GameUtils.getAppendedNames(targetedCards) + " to " + GameUtils.getCardLink(movingResult.getMovingTo()),
                                new UnrespondableEffect(action) {
                                    @Override
                                    protected void performActionResults(Action targetingAction) {
                                        // Perform result(s)
                                        // Guards may not move on their own; these move with him
                                        action.appendEffect(
                                                new AddUntilEndOfTurnModifierEffect(action, new MayMoveModifier(self,
                                                        Filters.and(Filters.Imperial_Trooper_Guard, Filters.in(targetedCards))), null));
                                        action.appendEffect(
                                                new AddCardsToMoveUsingLandspeedSimultaneouslyEffect(action, targetedCards, movingResult));
                                    }
                                }
                        );
                    }
                }
        );
    }
}
