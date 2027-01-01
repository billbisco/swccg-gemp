package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Bossk
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed he adds to power only of a starship he pilots ("any starship he pilots"); Decipher Glossary 2.0
 * (November 1998) changed it to "anything he pilots" (the current card, Card4_092). "On Hound's Tooth" is played
 * as piloting it, as the Glossary worded it.
 */
public class Card4_092o extends Card4_092 {
    public Card4_092o() {
        super();
        setGameText("Adds 2 to power of any starship he pilots. On Hound's Tooth, draws one battle destiny if not able to otherwise. Adds 1 to attrition against opponent in battles at same site. May reduce Chewie's forfeit to zero while present.");
        setTextState(new TextState("4_92", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Modifier getPilotBonusModifier(PhysicalCard self) {
        return new AddsPowerToPilotedBySelfModifier(self, 2, Filters.starship);
    }
}
