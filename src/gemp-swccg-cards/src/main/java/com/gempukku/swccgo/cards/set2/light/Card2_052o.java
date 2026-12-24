package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.InactiveReason;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;
import java.util.Map;

/**
 * Set: A New Hope
 * Title: I'm Here To Rescue You
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[I'm Here To Rescue You]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed your spy need only be "at" the Detention Block Corridor, so an Undercover spy there counts too (the errata:
 * "present").
 */
public class Card2_052o extends Card2_052 {
    public Card2_052o() {
        super();
        setGameText("If you have a spy at the Detention Block Corridor, attempt to rescue a captive there. Draw destiny. If destiny + ability of spy > ability of captive, it is released. Otherwise, spy is captured. OR Cancel Spice Mines Of Kessel (releasing targeted captive).");
        setTextState(new TextState("2_52", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getSpyPlaceFilter() {
        return Filters.at(Filters.Detention_Block_Corridor);
    }

    @Override
    protected Map<InactiveReason, Boolean> getSpySpotOverride() {
        return SpotOverride.INCLUDE_UNDERCOVER;
    }
}
