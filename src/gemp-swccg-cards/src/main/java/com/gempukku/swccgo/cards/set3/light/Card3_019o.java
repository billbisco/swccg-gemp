package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Shawn Valdez
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Shawn Valdez]]; superseded by the Decipher Glossary Version 2.0 errata (November 1998), which kept this; the Players Committee added "(as a regular move)".
 * As printed the move is not the troopers' regular move: troopers that already moved may move, and may still move later.
 */
public class Card3_019o extends Card3_019 {
    public Card3_019o() {
        super();
        setGameText("When you initiate a battle at same site as Shawn, your troopers at adjacent sites who have not already battled this turn may immediately move to same site (at normal use of the Force).");
        setTextState(new TextState("3_19", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getTrooperMoveFilter() {
        return Filters.any;
    }

    @Override
    protected boolean isAdditionalMove() {
        return true;
    }
}
