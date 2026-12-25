package com.gempukku.swccgo.cards.set53.dark;

import com.gempukku.swccgo.cards.set3.dark.Card3_138;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Revised Hoth
 * Title: Trample
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint has everything of the current card (Card3_138) but still targets an unpiloted vehicle "with
 * maneuver", as printed (Card3_138o); the current card says "without armor", so it also targets a vehicle that has
 * neither, such as a Lift Tube.
 */
public class Card53_138 extends Card3_138 {
    public Card53_138() {
        super();
        setGameText("If you have a piloted AT-AT or AT-ST present at a site, target opponent's character, 'crashed' vehicle or unpiloted vehicle with maneuver present. Draw destiny. Character lost if destiny &gt; ability. Vehicle lost if destiny < 7.");
        setTextState(new TextState("3_138", "Revised",
                "Revised Hoth reprint (Decipher, October 1998)",
                LocalDate.of(1998, 10, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getUnpilotedVehicleFilter() {
        return Filters.hasManeuverDefined;
    }
}
