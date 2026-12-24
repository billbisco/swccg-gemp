package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.AddsPowerToPilotedBySelfModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;

/**
 * Set: Cloud City
 * Title: Captain Han Solo
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed he adds to power only of a starship he pilots ("any starship he pilots"); Decipher Glossary 2.0
 * (November 1998) changed it to "anything he pilots" (the current card, Card5_001). "On Falcon" is played as
 * piloting it, as the Glossary worded it, and "during battle, may ... cancel one opponent's destiny draw" is once
 * during each battle.
 */
public class Card5_001o extends Card5_001 {
    public Card5_001o() {
        super();
        setGameText("Deploys only on Falcon, Hoth or Cloud City, but may move elsewhere. Adds 3 to power of any starship he pilots. On Falcon, adds one battle destiny and 2 to maneuver. During battle, may use 2 Force to cancel one opponent's destiny draw and cause a re-draw.");
        setTextState(new TextState("5_1", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Modifier getPilotBonusModifier(PhysicalCard self) {
        return new AddsPowerToPilotedBySelfModifier(self, 3, Filters.starship);
    }
}
