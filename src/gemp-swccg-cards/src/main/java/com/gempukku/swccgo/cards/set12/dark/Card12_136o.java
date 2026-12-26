package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.cards.effects.SatisfyAllBattleDamageEffect;
import com.gempukku.swccgo.cards.set12.light.Card12_050o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Set: Coruscant
 * Title: Mind Tricks Don't Work On Me
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, the Effect is used only when you just forfeited the last of your cards that participated in the battle; see
 * We're Leaving, Card12_050o.
 */
public class Card12_136o extends Card12_136 {
    public Card12_136o() {
        super();
        setGameText("Use 3 Force to deploy on table. If you just forfeited all your cards that participated in a battle opponent initiated, you may place this Effect out of play to cancel all remaining battle damage. (Immune to Alter.)");
        setTextState(new TextState("12_136", "Printed",
                "Coruscant printing (Decipher, 8 August 2001)",
                LocalDate.of(2001, 8, 8), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected List<OptionalGameTextTriggerAction> getGameTextOptionalAfterTriggers(final String playerId, SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        // Check condition(s)
        if (Card12_050o.justForfeitedLastParticipant(game, effectResult, playerId, self)) {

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
}
