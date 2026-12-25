package com.gempukku.swccgo.cards.set54.light;

import com.gempukku.swccgo.cards.set4.light.Card4_069;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: We Can Still Outmaneuver Them
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint leaves out "at a system": opponent may have initiated the battle with at least two capital
 * starships at any location, such as a sector. The current card (Card4_069) needs a system.
 */
public class Card54_069 extends Card4_069 {
    public Card54_069() {
        super();
        setGameText("USED: Take one Collision! or Egregious Pilot Error into hand from Reserve Deck; reshuffle. LOST: If opponent just initiated a battle with at least two capital starships where you have a lone starfighter, add two battle destiny.");
        setTextState(new TextState("4_69", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected Filter getBattleLocationFilter() {
        return Filters.location;
    }
}
