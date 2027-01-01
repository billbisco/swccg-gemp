package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerGameEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseForceFromReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 9
 * Type: Character
 * Subtype: Rebel
 * Title: Saw Gerrera
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed Saw may cancel an Interrupt that is not immune to Sense once per game while in battle with an
 * Imperial or Rebel, for the top card of Reserve Deck; PC-E1 (15 October 2020) replaced that with canceling
 * Trooper Assault here.
 */
public class Card209_012o extends Card209_012 {
    public Card209_012o() {
        super();
        setGameText("Attrition against opponent is +1 here for each of their characters present. Opponent may not reduce your Force drains here. Once per game, if in battle with an Imperial or Rebel, may lose top card of Reserve Deck to cancel a non-[Immune to Sense] Interrupt.");
        setTextState(new TextState("209_12", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(final String playerId, SwccgGame game, Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.SAW_GERRERA__CANCEL_INTERRUPT;

        // Check condition(s)
        if (TriggerConditions.isPlayingCard(game, effect, Filters.and(Filters.Interrupt, Filters.not(Filters.immune_to_Sense)))
                && GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.isInBattleWith(game, self, Filters.or(Filters.Imperial, Filters.Rebel))
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)
                && GameConditions.hasReserveDeck(game, playerId)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            // Update usage limit(s)
            action.appendUsage(
                    new OncePerGameEffect(action));
            // Pay cost(s)
            action.appendCost(
                    new LoseForceFromReserveDeckEffect(action, playerId, 1, true));
            return Collections.singletonList(action);
        }
        return null;
    }

    // Trooper Assault is not named by this text state

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        return null;
    }
}
