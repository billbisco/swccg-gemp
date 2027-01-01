package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 3
 * Text state: 203_13o (docs/legacy-versions.md "Text states")
 * <p>
 * Planetary Defenses (V) as first published: does not cancel Program Trap.
 * Superseded by the Players Committee rules post 1227655 (26 October 2018).
 */
public class Card203_013o extends Card203_013 {
    public Card203_013o() {
        setGameText("Plays on any site. This location may not be targeted by Proton Bombs. Unless Death Star: Docking Bay 327 on table, Commence Primary Ignition is canceled.");
        setTextState(new TextState("203_13", "Printed",
                "Virtual Set 3 sheet, official text as of 1 August 2016; PC card image uploaded by 8 July 2018 (Holotable 022435b)",
                LocalDate.of(2016, 8, 1), LocalDate.of(2018, 10, 26)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isPlayingCard(game, effect, Filters.Commence_Primary_Ignition)
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)
                && !GameConditions.canSpotLocation(game, Filters.Docking_Bay_327)) {

            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (TriggerConditions.isTableChanged(game, effectResult)
                && !GameConditions.canSpotLocation(game, Filters.Docking_Bay_327)
                && GameConditions.canTargetToCancel(game, self, Filters.Commence_Primary_Ignition)) {

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            // Build action using common utility
            CancelCardActionBuilder.buildCancelCardAction(action, Filters.Commence_Primary_Ignition, Title.Commence_Primary_Ignition);
            return Collections.singletonList(action);
        }
        return null;
    }
}
