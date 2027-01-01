package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Captain Needa
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed he adds to power only of a starship he pilots ("any starship he pilots"), which the Glossary 2.0
 * (Card4_093d) changed to "anything he pilots", and Needa must be forfeited before any of your other characters,
 * even a 'hit' one, which the Players Committee changed (the current card, Card4_093). "If on Avenger" is played
 * as piloting it, as the Glossary worded it.
 */
public class Card4_093o extends Card4_093d {
    public Card4_093o() {
        super();
        setGameText("Adds 2 to power of any starship he pilots. If on Avenger, starship is also immune to attrition < 4. You may re-target applicable Utinni Effects to Needa. If in a battle where you choose to forfeit characters, you must forfeit Needa first.");
        setTextState(new TextState("4_93", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Modifier getPilotBonusModifier(PhysicalCard self) {
        return new AddsPowerToPilotedBySelfModifier(self, 2, Filters.starship);
    }
}
