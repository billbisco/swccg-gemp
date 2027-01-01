package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.StackCardFromVoidEffect;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayingCardEffect;
import com.gempukku.swccgo.logic.effects.SendMessageEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 23
 * Type: Interrupt (Used)
 * Title: Scomp Link Access (V)
 * Text state: o (as first published): stacks on either player's [Grabber] card
 */
public class Card223_047o extends Card223_047 {
    public Card223_047o() {
        setGameText("Once per game, 'BEEP-BOOP' (a [Grabber] card stacks a just played opponent's Interrupt; this does not count towards any [Grabber] card's once per game limit). OR Once per game, 'WHAAOW!' (lose your droid at a Scomp link to cancel a battle just initiated at same or related interior site).");
        setTextState(new TextState("223_47", "Printed",
                "PC card image, 20 July 2024",
                LocalDate.of(2024, 7, 20), LocalDate.of(2024, 7, 22)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(final String playerId, SwccgGame game, Effect effect, final PhysicalCard self) {
        GameTextActionId gameTextActionId = GameTextActionId.SCOMP_LINK_ACCESS__STACK_CARD;

        if (GameConditions.isOncePerGame(game, self, gameTextActionId)
                && TriggerConditions.isPlayingCard(game, effect, Filters.and(Filters.opponents(self), Filters.Interrupt))
                && GameConditions.canTarget(game, self, Filters.grabber)) {
            final PhysicalCard interrupt = ((RespondablePlayingCardEffect)effect).getCard();

            final PlayInterruptAction action = new PlayInterruptAction(game, self, gameTextActionId);
            action.setText("BEEP-BOOP (Stack card on a grabber)");

            action.appendUsage(
                    new OncePerGameEffect(action));

            action.appendTargeting(new TargetCardOnTableEffect(action, playerId, "Choose grabber to stack " + GameUtils.getFullName(interrupt) + " on", Filters.grabber) {
                @Override
                protected void cardTargeted(int targetGroupId, PhysicalCard targetedCard) {
                    action.allowResponses("Stack " + GameUtils.getFullName(interrupt) + " on " + GameUtils.getCardLink(targetedCard), new RespondablePlayCardEffect(action) {
                        @Override
                        protected void performActionResults(Action targetingAction) {
                            PhysicalCard finalGrabber = action.getPrimaryTargetCard(targetGroupId);

                            action.appendEffect(
                                    new SendMessageEffect(action, "BEEP-BOOP"));
                            action.appendEffect(
                                    new StackCardFromVoidEffect(action, interrupt, finalGrabber));
                        }
                    });
                }
            });

            return Collections.singletonList(action);
        }

        return null;
    }
}
