package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.logic.timing.results.DestinyDrawnResult;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Sniper
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Sniper]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998).
 * As printed 2 is always added ("add 2", not "may add 2"), once ("to destiny draw"), not to each weapon destiny draw.
 * "Maneuver of 4" is a seeker's defense value of 4.
 */
public class Card2_139o extends Card2_139 {
    public Card2_139o() {
        super();
        setGameText("During your control phase, fire one of your weapons (at normal use of the Force). If URoRRuR'R'R firing, add 2 to destiny draw. (A seeker may be targeted by a character weapon as if it has maneuver of 4.) Hit target is immediately lost.");
        setTextState(new TextState("2_139", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean isDestinyBonusRequired() {
        return true;
    }

    @Override
    protected boolean isDestinyBonusAllowed(DestinyDrawnResult result) {
        return result.getNumDestinyDrawnSoFar() <= 1;
    }
}
