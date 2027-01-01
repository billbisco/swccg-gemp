package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.cards.AbstractUsedInterrupt;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.decisions.YesNoDecision;
import com.gempukku.swccgo.logic.effects.ActivateForceEffect;
import com.gempukku.swccgo.logic.effects.CancelCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.ModifyDestinyEffect;
import com.gempukku.swccgo.logic.effects.PlayoutDecisionEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.ReturnCardToHandFromTableEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.PassthruEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 7
 * Text state: 207_14o (docs/legacy-versions.md "Text states")
 * <p>
 * They're Tracking Us (V) as first published: a Used Interrupt that cancels Program Trap (and may return the droid to its
 * owner's hand) instead of the Lost mode.
 */
public class Card207_014o extends AbstractUsedInterrupt {
    public Card207_014o() {
        super(Side.LIGHT, 4, "They're Tracking Us", Uniqueness.UNIQUE, ExpansionSet.SET_7, Rarity.V);
        setVirtualSuffix(true);
        setLore("'Not this ship, sister.'");
        setGameText("Cancel Program Trap; droid it was deployed on may be taken into owner's hand. [Immune to Sense.] OR Add or subtract 1 from opponent's just drawn destiny. OR Activate 1 Force.");
        addIcons(Icon.SPECIAL_EDITION, Icon.VIRTUAL_SET_7);
        setTextState(new TextState("207_14", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 7 released 13 July 2017",
                LocalDate.of(2017, 7, 13), LocalDate.of(2021, 6, 22)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(String playerId, SwccgGame game, Effect effect, PhysicalCard self) {
        // Check condition(s)
        if (TriggerConditions.isPlayingCard(game, effect, Filters.Program_Trap)
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {

            PlayInterruptAction action = new PlayInterruptAction(game, self);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            action.setImmuneTo(Title.Sense);
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();

        // Check condition(s)
        if (GameConditions.canTargetToCancel(game, self, Filters.Program_Trap)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Cancel Program Trap");
            action.setImmuneTo(Title.Sense);
            // Choose target(s)
            action.appendTargeting(
                    new TargetCardOnTableEffect(action, playerId, "Choose card to cancel", TargetingReason.TO_BE_CANCELED, Filters.Program_Trap) {
                        @Override
                        protected void cardTargeted(final int targetGroupId, PhysicalCard cardTargeted) {
                            action.addAnimationGroup(cardTargeted);
                            // Allow response(s)
                            action.allowResponses("Cancel " + GameUtils.getCardLink(cardTargeted),
                                    new RespondablePlayCardEffect(action) {
                                        @Override
                                        protected void performActionResults(Action targetingAction) {
                                            // Get the final targeted card(s)
                                            final PhysicalCard programTrap = targetingAction.getPrimaryTargetCard(targetGroupId);
                                            final PhysicalCard droid = programTrap.getAttachedTo();
                                            // Perform result(s)
                                            action.appendEffect(
                                                    new CancelCardOnTableEffect(action, programTrap));
                                            action.appendEffect(
                                                    new PassthruEffect(action) {
                                                        @Override
                                                        protected void doPlayEffect(SwccgGame game) {
                                                            offerToReturnDroid(game, action, playerId, programTrap, droid);
                                                        }
                                                    });
                                        }
                                    }
                            );
                        }
                    }
            );
            actions.add(action);
        }

        // Check condition(s)
        if (GameConditions.canActivateForce(game, playerId)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Activate 1 Force");
            // Allow response(s)
            action.allowResponses(
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new ActivateForceEffect(action, playerId, 1));
                        }
                    }
            );
            actions.add(action);
        }
        return actions;
    }

    /** Droid the canceled Program Trap was deployed on may be taken into owner's hand. */
    private static void offerToReturnDroid(SwccgGame game, final PlayInterruptAction action, String playerId, PhysicalCard programTrap, final PhysicalCard droid) {
        if (droid == null || Filters.in_play.accepts(game, programTrap) || !Filters.in_play.accepts(game, droid))
            return;
        action.appendEffect(
                new PlayoutDecisionEffect(action, playerId,
                        new YesNoDecision("Take " + GameUtils.getCardLink(droid) + " into owner's hand?") {
                            @Override
                            protected void yes() {
                                action.appendEffect(
                                        new ReturnCardToHandFromTableEffect(action, droid));
                            }
                        }));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();

        // Check condition(s)
        if (TriggerConditions.isDestinyJustDrawnBy(game, effectResult, game.getOpponent(playerId))) {
            for (final int amount : new int[]{1, -1}) {
                final PlayInterruptAction action = new PlayInterruptAction(game, self);
                action.setText(amount > 0 ? "Add 1 to destiny" : "Subtract 1 from destiny");
                // Allow response(s)
                action.allowResponses(
                        new RespondablePlayCardEffect(action) {
                            @Override
                            protected void performActionResults(Action targetingAction) {
                                // Perform result(s)
                                action.appendEffect(
                                        new ModifyDestinyEffect(action, amount));
                            }
                        }
                );
                actions.add(action);
            }
        }
        return actions;
    }
}
