package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.filters.InterruptPersonaReferences;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfTurnModifierEffect;
import com.gempukku.swccgo.logic.effects.ModifyTotalBattleDestinyEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.modifiers.MayNotCancelWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 11
 * Type: Interrupt
 * Subtype: Used
 * Title: Vader's Anger (V)
 * Text state: o1 (PC-E1, 22 March 2020; docs/legacy-versions.md "Text states")
 * <p>
 * PC-E1: keeps opponent from canceling your lightsaber weapon (or 'choke') destiny draws, and cancels It's A Trap!
 * at any time (the current card: Vader follows, and only if Vader in battle cancels Dodge, It's A Trap!, or
 * Obi-Wan's Journal).
 */
public class Card211_016o1 extends Card211_016 {
    public Card211_016o1() {
        super();
        setGameText("For remainder of turn, opponent may not cancel your lightsaber weapon (or 'choke') destiny draws. OR If Vader in battle alone, your total battle destiny is +1 for each character in battle. OR Cancel It's A Trap!");
        setTextState(new TextState("211_16", "PC-E1",
                "Players Committee \"Current Rulings and Errata\", 22 March 2020 (Tweak Set); the card image is of 12 May 2020",
                LocalDate.of(2020, 3, 22), LocalDate.of(2021, 12, 20)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self) {
        // Vader does not follow with this text state
        return null;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();

        // Check condition(s)
        if (GameConditions.canTargetToCancel(game, self, Filters.Its_A_Trap)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardAction(action, Filters.Its_A_Trap, Title.Its_A_Trap);
            actions.add(action);
        }

        // Check condition(s)
        if (GameConditions.isDuringBattleWithParticipant(game, Filters.and(InterruptPersonaReferences.vader(game, self), Filters.alone))) {
            final int count = Filters.countActive(game, self, Filters.and(Filters.character, Filters.participatingInBattle));
            if (count > 0) {

                final PlayInterruptAction action = new PlayInterruptAction(game, self);
                action.setText("Add " + count + " to total battle destiny");
                // Allow response(s)
                action.allowResponses(
                        new RespondablePlayCardEffect(action) {
                            @Override
                            protected void performActionResults(Action targetingAction) {
                                // Perform result(s)
                                action.appendEffect(
                                        new ModifyTotalBattleDestinyEffect(action, playerId, count));
                            }
                        }
                );
                actions.add(action);
            }
        }

        final PlayInterruptAction action = new PlayInterruptAction(game, self);
        action.setText("Prevent destinies from being canceled");

        action.allowResponses(
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        action.appendEffect(
                                new AddUntilEndOfTurnModifierEffect(action,
                                        new MayNotCancelWeaponDestinyModifier(self, game.getOpponent(playerId), Filters.and(Filters.your(playerId), Filters.lightsaber)), "Opponent may not cancel your lightsaber weapon destiny draws")
                        );
                        action.appendEffect(
                                new AddUntilEndOfTurnModifierEffect(action,
                                        new SpecialFlagModifier(self, ModifierFlag.CHOKE_DESTINIES_MAY_NOT_BE_CANCELLED, self.getOwner()), "Opponent may not cancel your 'choke' destiny draws")
                        );
                    }
                }
        );
        actions.add(action);

        return actions;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(String playerId, SwccgGame game, Effect effect, PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();

        // Check condition(s)
        if (TriggerConditions.isPlayingCard(game, effect, Filters.Its_A_Trap)
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {

            PlayInterruptAction action = new PlayInterruptAction(game, self);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            actions.add(action);
        }
        return actions;
    }
}
