package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.CancelTargetingEffect;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.RespondableDeploySingleCardEffect;
import com.gempukku.swccgo.logic.effects.RespondableEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayCardEffect;
import com.gempukku.swccgo.logic.effects.RespondableWeaponFiringEffect;
import com.gempukku.swccgo.logic.effects.UseForceEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Set: Cloud City
 * Title: Put That Down
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the first function cancels any targeting of your character during a battle, not only by a weapon (Decipher
 * Glossary 2.0 on the same words of Force Field: "anything that targets one of your characters during battle (not just
 * weapons)").
 */
public class Card5_065o extends Card5_065 {
    public Card5_065o() {
        super();
        setGameText("If one of your characters was just targeted during a battle, use 3 Force to cancel the targeting. OR Cancel Double Back or Res Luk Ra'auf.");
        setTextState(new TextState("5_65", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected List<PlayInterruptAction> getGameTextOptionalBeforeActions(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self) {
        List<PlayInterruptAction> actions = new LinkedList<PlayInterruptAction>(super.getGameTextOptionalBeforeActions(playerId, game, effect, self));
        PlayInterruptAction action = getCancelTargetingAction(playerId, game, effect, self, CardSubtype.USED);
        if (action != null) {
            actions.add(action);
        }
        return actions;
    }

    /**
     * "If one of your characters was just targeted during a battle, use 3 Force to cancel the targeting", for targeting by
     * anything but a weapon (the current card has the weapon part). Also printed on Force Field.
     * @return the action, or null if it cannot be played now
     */
    public static PlayInterruptAction getCancelTargetingAction(final String playerId, SwccgGame game, final Effect effect, final PhysicalCard self, CardSubtype subtype) {
        // Check condition(s): opponent's Interrupt, game text action or tractor beam (deploying a card is not targeting)
        if (!GameConditions.isDuringBattle(game)
                || effect.isCanceled()
                || !(effect instanceof RespondableEffect)
                || effect instanceof RespondableWeaponFiringEffect
                || effect instanceof RespondableDeploySingleCardEffect
                || effect.getAction().getPerformingPlayer() == null
                || playerId.equals(effect.getAction().getPerformingPlayer())
                || !GameConditions.canUseForceToPlayInterrupt(game, playerId, self, 3)) {
            return null;
        }
        final RespondableEffect respondableEffect = (RespondableEffect) effect;
        Action targetingAction = respondableEffect.getTargetingAction();
        if (targetingAction == null || targetingAction.isImmuneTo(self.getTitle()))
            return null;

        PhysicalCard targetedCharacter = null;
        for (Map<PhysicalCard, Set<TargetingReason>> targetGroup : targetingAction.getAllPrimaryTargetCards().values()) {
            for (PhysicalCard target : targetGroup.keySet()) {
                if (Filters.and(Filters.your(self), Filters.character, Filters.onTable).accepts(game, target)) {
                    targetedCharacter = target;
                }
            }
        }
        if (targetedCharacter == null)
            return null;

        final PlayInterruptAction action = new PlayInterruptAction(game, self, subtype);
        action.setText("Cancel targeting of " + GameUtils.getFullName(targetedCharacter));
        // Pay cost(s)
        action.appendCost(
                new UseForceEffect(action, playerId, 3));
        // Allow response(s)
        action.allowResponses("Cancel targeting of " + GameUtils.getCardLink(targetedCharacter),
                new RespondablePlayCardEffect(action) {
                    @Override
                    protected void performActionResults(Action targetingAction) {
                        // Perform result(s)
                        action.appendEffect(
                                new CancelTargetingEffect(action, respondableEffect));
                    }
                }
        );
        return action;
    }
}
