package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToLeaveTableResult;
import com.gempukku.swccgo.logic.timing.results.LostFromTableResult;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Set: Set 23
 * Type: Defensive Shield
 * Title: A Close Race (V)
 * Text state: o (as first published): the spy is lost first (cards that respond to it being lost may do so), then placed out of play
 * Superseded by the Players Committee card data, errata date (25 July 2024).
 */
public class Card223_030o extends Card223_030 {
    public Card223_030o() {
        setGameText("Plays on table. You lose no Force to Boonta Eve Podrace. While you occupy three battlegrounds, Watto's Box is suspended. Nevar Yalnal may not target opponent's Undercover spies. If an Undercover spy was just lost, it is placed out of play.");
        setTextState(new TextState("223_30", "Printed",
                "PC card image, 20 July 2024",
                LocalDate.of(2024, 7, 20), LocalDate.of(2024, 7, 25)));
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, final EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        // A lost card is no longer 'undercover', so remember the spies that were when about to be lost
        List<PhysicalCard> spies = new ArrayList<>();
        if (self.getWhileInPlayData() != null && self.getWhileInPlayData().getPhysicalCards() != null)
            spies.addAll(self.getWhileInPlayData().getPhysicalCards());

        if (TriggerConditions.isAboutToBeLostIncludingAllCardsSituation(game, effectResult, Filters.any)
                || TriggerConditions.isAboutToBeForfeitedToLostPile(game, effectResult, Filters.any)) {
            PhysicalCard card = ((AboutToLeaveTableResult) effectResult).getCardAboutToLeaveTable();
            if (card != null) {
                spies.remove(card);
                if (Filters.undercover_spy.accepts(game, card))
                    spies.add(card);
                self.setWhileInPlayData(new WhileInPlayData(spies));
            }
            return null;
        }

        // If an Undercover spy was just lost, it is placed out of play.
        if (TriggerConditions.justLost(game, effectResult, Filters.in(spies))) {
            PhysicalCard undercoverSpy = ((LostFromTableResult) effectResult).getCard();
            spies.remove(undercoverSpy);
            self.setWhileInPlayData(new WhileInPlayData(spies));

            final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            action.setText("Place " + GameUtils.getCardLink(undercoverSpy) + " out of play");
            // Perform result(s)
            action.appendEffect(
                    new PlaceCardOutOfPlayFromOffTableEffect(action, undercoverSpy));
            return Collections.singletonList(action);
        }
        return null;
    }
}
