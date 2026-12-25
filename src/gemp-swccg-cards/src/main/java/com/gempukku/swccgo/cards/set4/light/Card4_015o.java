package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.modifiers.ImmuneToTitleModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Retractable Arm
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed the droid is "immune to Disarmed" (the card of that title), where the current card (Card4_015) says
 * that it may not be Disarmed by any card.
 */
public class Card4_015o extends Card4_015 {
    public Card4_015o() {
        super();
        setLore("2 kilo lifting capacity and .85 meter reach. Better than 1 micrometer placement accuracy. Feisty Rebel droids can use this tool for sneaky purposes.");
        setGameText("Deploy on any R-unit droid to give that droid thief skill. Once during each of your control phases, you may use 1 Force to target a weapon or device present. Draw destiny. If destiny > 2, target is 'stolen.' Target may then be transferred for free. Droid is immune to Disarmed.");
        setTextState(new TextState("4_15", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Modifier getDisarmedModifier(PhysicalCard self) {
        return new ImmuneToTitleModifier(self, Filters.hasAttached(self), Title.Disarmed);
    }
}
