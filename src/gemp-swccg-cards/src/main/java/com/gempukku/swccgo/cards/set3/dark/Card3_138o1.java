package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Trample
 * Text state: o1 (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Trample (Decipher Errata 1998)]].
 * It targets an unpiloted vehicle "with maneuver" (the 2002 text: "without armor"), so not one with neither, such as some
 * creature vehicles.
 */
public class Card3_138o1 extends Card3_138 {
    public Card3_138o1() {
        super();
        setGameText("If you have a piloted AT-AT or AT-ST present at a site, target opponent's character, 'crashed' vehicle or unpiloted vehicle with maneuver present. Draw destiny. Character lost if destiny > ability. Vehicle lost if destiny < 7.");
        setTextState(new TextState("3_138", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2002, 1, 29)));
    }

    @Override
    protected Filter getUnpilotedVehicleFilter() {
        return Filters.hasManeuverDefined;
    }
}
