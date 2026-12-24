package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.AddUntilEndOfCardPlayedModifierEffect;
import com.gempukku.swccgo.logic.effects.RespondablePlayingCardEffect;
import com.gempukku.swccgo.logic.modifiers.ResetDefenseValueModifier;
import com.gempukku.swccgo.logic.modifiers.UseSpecificAbilityVsCardModifier;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.logic.timing.GuiUtils;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 10
 * Type: Vehicle
 * Subtype: Combat
 * Title: V-4X-D Ski Speeder
 * Text state: o (Printed, 7 January 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed the pilot may use this vehicle's defense value when targeted by any Interrupt; PC-E1 (22 March
 * 2019) names Force Lightning and Trample only.
 */
public class Card210_026o extends Card210_026 {
    public Card210_026o() {
        super();
        setGameText("May add 1 pilot. May move as a 'react'. Matching vehicle for any Resistance pilot. Pilot's power = 0, and when targeted by an Interrupt or weapon, may use this vehicle's defense value instead.");
        setTextState(new TextState("210_26", "Printed",
                "PC card image, 7 January 2019 (Virtual Set 10, 8 January 2019)",
                LocalDate.of(2019, 1, 7), LocalDate.of(2019, 3, 22)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalBeforeTriggers(final String playerId, final SwccgGame game, final Effect effect, final PhysicalCard self, int gameTextSourceCardId) {
        Filter pilotOfSelf = Filters.piloting(self);

        // Check condition(s)
        if (!TriggerConditions.isPlayingCardTargeting(game, effect, Filters.Interrupt, pilotOfSelf)) {
            // Weapons as on the current card
            return super.getGameTextOptionalBeforeTriggers(playerId, game, effect, self, gameTextSourceCardId);
        }

        PhysicalCard interrupt = ((RespondablePlayingCardEffect) effect).getCard();
        float defenseValue = game.getModifiersQuerying().getDefenseValue(game.getGameState(), self);

        final OptionalGameTextTriggerAction action = new OptionalGameTextTriggerAction(self, gameTextSourceCardId);
        action.setText("Have character use vehicle's defense value");
        // Perform result(s)
        // Interrupts compare with the defense value or, as Trample does, with the ability of the character
        action.appendEffect(
                new AddUntilEndOfCardPlayedModifierEffect(action, interrupt,
                        new ResetDefenseValueModifier(self, pilotOfSelf, defenseValue),
                        "Use vehicle's defense value (" + GuiUtils.formatAsString(defenseValue) + ") vs " + GameUtils.getCardLink(interrupt)));
        action.appendEffect(
                new AddUntilEndOfCardPlayedModifierEffect(action, interrupt,
                        new UseSpecificAbilityVsCardModifier(self, pilotOfSelf, defenseValue, interrupt), null));
        return Collections.singletonList(action);
    }
}
