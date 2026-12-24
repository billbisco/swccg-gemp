package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Set 23
 * Type: Defensive Shield
 * Title: You've Never Won A Race? (V)
 * Text state: o (as first published): the spy is lost first (cards that respond to it being lost may do so), then placed out of play
 */
public class Card223_029o extends Card223_029 {
    public Card223_029o() {
        setGameText("Plays on table. You lose no Force to Boonta Eve Podrace. Unless opponent occupies three battlegrounds, I Did It! is suspended. Double Agent may not target opponent's Undercover spies. If an Undercover spy was just lost, it is placed out of play.");
        setTextState(new TextState("223_29", "Printed",
                "PC card image, 20 July 2024",
                LocalDate.of(2024, 7, 20), LocalDate.of(2024, 7, 24)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = new LinkedList<>();

        if (TriggerConditions.justLost(game, effectResult, Filters.undercover_spy)) {
            final PhysicalCard undercoverSpy = ((LostFromTableResult) effectResult).getCard();

            if (undercoverSpy != null) {
                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Place " + GameUtils.getCardLink(undercoverSpy) + " out of play");

                // Perform result(s)
                action.appendEffect(
                        new PlaceCardOutOfPlayFromOffTableEffect(action, undercoverSpy));

                actions.add(action);
            }
        }
        return actions;
    }
}
