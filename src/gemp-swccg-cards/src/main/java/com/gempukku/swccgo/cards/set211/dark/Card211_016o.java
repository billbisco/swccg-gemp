package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.filters.InterruptPersonaReferences;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.CancelDestinyAndCauseRedrawEffect;
import com.gempukku.swccgo.logic.effects.CancelGameTextUntilEndOfBattleEffect;
import com.gempukku.swccgo.logic.effects.CancelGameTextUntilEndOfTurnEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.effects.choose.TakeDestinyCardIntoHandEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 11
 * Type: Interrupt
 * Subtype: Used
 * Title: Vader's Anger (V)
 * Text state: o (Printed, 2 August 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed: cancels the game text of a character hit by Vader's lightsaber (until end of the battle, or of
 * the turn outside battle: no duration is printed), takes Vader just drawn for destiny into hand, and at Vader's
 * site cancels Blast The Door, Kid!, Dodge, or Rebel Barrier. An Interrupt is "at Vader's site" when it is played
 * in a battle there or targets a card there.
 */
public class Card211_016o extends Card211_016 {
    public Card211_016o() {
        super();
        setGameText("If a lightsaber swung by Vader just 'hit' a character, cancel that character's game text. OR If you just drew Vader for destiny, take him into hand to cancel and redraw that destiny. OR At Vader's site, cancel Blast The Door, Kid!; Dodge; or Rebel Barrier.");
        setTextState(new TextState("211_16", "Printed",
                "PC card image, 2 August 2019 (Virtual Set 11 release); same words on the playtest image of 1 August 2019",
                LocalDate.of(2019, 8, 2), LocalDate.of(2020, 3, 22)));
    }

    private static final Filter CANCELED_INTERRUPTS = Filters.or(Filters.title(Title.Blast_The_Door_Kid), Filters.Dodge, Filters.Rebel_Barrier);

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalAfterActions(final String playerId, final SwccgGame game, EffectResult effectResult, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();
        Filter vader = InterruptPersonaReferences.vader(game, self);

        // If a lightsaber swung by Vader just 'hit' a character, cancel that character's game text.
        if (TriggerConditions.justHitBy(game, effectResult, Filters.character, Filters.lightsaber, vader)) {
            final PhysicalCard hitCharacter = ((HitResult) effectResult).getCardHit();
            if (GameConditions.canTarget(game, self, hitCharacter)) {

                final PlayInterruptAction action = new PlayInterruptAction(game, self);
                action.setText("Cancel game text of " + GameUtils.getFullName(hitCharacter));
                // Choose target(s)
                action.appendTargeting(
                        new TargetCardOnTableEffect(action, playerId, "Choose character", hitCharacter) {
                            @Override
                            protected boolean getUseShortcut() {
                                return true;
                            }

                            @Override
                            protected void cardTargeted(final int targetGroupId, PhysicalCard targetedCard) {
                                action.addAnimationGroup(targetedCard);
                                // Allow response(s)
                                action.allowResponses("Cancel " + GameUtils.getCardLink(targetedCard) + "'s game text",
                                        new RespondablePlayCardEffect(action) {
                                            @Override
                                            protected void performActionResults(Action targetingAction) {
                                                PhysicalCard finalTarget = action.getPrimaryTargetCard(targetGroupId);
                                                // Perform result(s)
                                                action.appendEffect(GameConditions.isDuringBattle(game)
                                                        ? new CancelGameTextUntilEndOfBattleEffect(action, finalTarget)
                                                        : new CancelGameTextUntilEndOfTurnEffect(action, finalTarget));
                                            }
                                        });
                            }
                        });
                actions.add(action);
            }
        }

        // If you just drew Vader for destiny, take him into hand to cancel and redraw that destiny.
        if (TriggerConditions.isDestinyJustDrawnBy(game, effectResult, playerId)
                && GameConditions.isDestinyCardMatchTo(game, vader)
                && GameConditions.canCancelDestinyAndCauseRedraw(game, playerId)
                && GameConditions.canTakeDestinyCardIntoHand(game, playerId)) {

            final PlayInterruptAction action = new PlayInterruptAction(game, self);
            action.setText("Take Vader into hand and redraw destiny");
            // Allow response(s)
            action.allowResponses("Take just drawn Vader into hand to cancel and redraw that destiny",
                    new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            // Perform result(s)
                            action.appendEffect(
                                    new TakeDestinyCardIntoHandEffect(action));
                            action.appendEffect(
                                    new CancelDestinyAndCauseRedrawEffect(action));
                        }
                    });
            actions.add(action);
        }
        return actions;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextTopLevelActions(final String playerId, final SwccgGame game, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<>();

        // Check condition(s)
        if (GameConditions.isDuringBattleAt(game, vadersSite(game, self))) {
            for (String title : List.of(Title.Blast_The_Door_Kid, Title.Dodge, Title.Rebel_Barrier)) {
                if (GameConditions.canTargetToCancel(game, self, Filters.title(title))) {
                    final PlayInterruptAction action = new PlayInterruptAction(game, self);
                    // Build action using common utility
                    CancelCardActionBuilder.buildCancelCardAction(action, Filters.title(title), title);
                    actions.add(action);
                }
            }
        }
        return actions;
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(String playerId, SwccgGame game, Effect effect, PhysicalCard self) {
        // At Vader's site, cancel Blast The Door, Kid!; Dodge; or Rebel Barrier.
        if (TriggerConditions.isPlayingCard(game, effect, CANCELED_INTERRUPTS)
                && (GameConditions.isDuringBattleAt(game, vadersSite(game, self))
                || TriggerConditions.isPlayingCardTargeting(game, effect, CANCELED_INTERRUPTS, Filters.at(vadersSite(game, self))))
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {

            PlayInterruptAction action = new PlayInterruptAction(game, self);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return Collections.singletonList(action);
        }
        return null;
    }

    private static Filter vadersSite(SwccgGame game, PhysicalCard self) {
        return Filters.sameSiteAs(self, InterruptPersonaReferences.vader(game, self));
    }
}
