package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.SatisfyAllBattleDamageEffect;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromTableResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Coruscant
 * Title: We're Leaving
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the Effect is used only when you just forfeited the last of your cards that participated in the battle. The
 * errata needs only that no card that can be forfeited is left (so also when all were lost another way, or when the only
 * one left may not be forfeited).
 */
public class Card12_050o extends Card12_050 {
    public Card12_050o() {
        super();
        setGameText("Use 3 Force to deploy on table. If you just forfeited all your cards that participated in a battle opponent initiated, you may place this Effect out of play to cancel all remaining battle damage. (Immune to Alter.)");
        setTextState(new TextState("12_50", "Printed",
                "Coruscant printing (Decipher, 8 August 2001)",
                LocalDate.of(2001, 8, 8), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (justForfeitedLastParticipant(game, effectResult, playerId, self)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Cancel all remaining battle damage");
            // Pay cost(s)
            action.appendCost(
                    new PlaceCardOutOfPlayFromTableEffect(action, self));
            // Perform result(s)
            action.appendEffect(
                    new SatisfyAllBattleDamageEffect(action, playerId));
            return Collections.singletonList(action);
        }
        return null;
    }

    /**
     * "If you just forfeited all your cards that participated in a battle opponent initiated" (also printed on Mind Tricks
     * Don't Work On Me), with battle damage still to satisfy.
     */
    public static boolean justForfeitedLastParticipant(SwccgGame game, EffectResult effectResult, String playerId, PhysicalCard self) {
        PhysicalCard forfeitedCard = null;
        if (effectResult.getType() == EffectResult.Type.FORFEITED_TO_LOST_PILE_FROM_TABLE) {
            forfeitedCard = ((ForfeitedCardToLostPileFromTableResult) effectResult).getCard();
        }
        else if (effectResult.getType() == EffectResult.Type.FORFEITED_TO_USED_PILE_FROM_TABLE) {
            forfeitedCard = ((ForfeitedCardToUsedPileFromTableResult) effectResult).getCard();
        }
        return forfeitedCard != null && playerId.equals(forfeitedCard.getOwner())
                && GameConditions.isDuringBattleInitiatedBy(game, game.getOpponent(playerId))
                && GameConditions.isBattleDamageRemaining(game, playerId)
                && !GameConditions.canSpot(game, self, Filters.and(Filters.your(self), Filters.participatingInBattle));
    }
}
