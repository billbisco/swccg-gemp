package com.gempukku.swccgo.cards.set208.dark;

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
import com.gempukku.swccgo.logic.timing.Effect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 8
 * Text state: 208_32o (docs/legacy-versions.md "Text states")
 * <p>
 * Kir Kanos (V) as first published: may cancel the Interrupt in any battle with an Imperial (also in space or not present).
 */
public class Card208_032o extends Card208_032 {
    public Card208_032o() {
        setGameText("When deployed, may [upload] a Royal Guard. If in battle with an Imperial, once per game may cancel a non-[Immune to Sense] Interrupt.");
        setTextState(new TextState("208_32", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 8 released 30 November 2017",
                LocalDate.of(2017, 11, 30), LocalDate.of(2020, 10, 15)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(final String playerId, SwccgGame game, Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.KIR_KANOS__CANCEL_INTERRUPT;

        // Check condition(s)
        if (TriggerConditions.isPlayingCard(game, effect, Filters.and(Filters.Interrupt, Filters.not(Filters.immune_to_Sense)))
                && GameConditions.isOncePerGame(game, self, gameTextActionId)
                && GameConditions.isInBattleWith(game, self, Filters.Imperial)
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {

            final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            action.appendUsage(new OncePerGameEffect(action));
            return Collections.singletonList(action);
        }
        return null;
    }
}
