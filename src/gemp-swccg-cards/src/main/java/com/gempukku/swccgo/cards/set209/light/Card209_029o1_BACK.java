package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Objective
 * Title: They Have No Idea We're Coming / Until We Win, Or The Chances Are Spent
 * Text state: o1 (PC-E1, 9 September 2019; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 209_29o1. PC-E1: as printed (Card209_029o_BACK), but the destiny must target your non-Undercover
 * Rebel.
 */
public class Card209_029o1_BACK extends Card209_029o_BACK {
    public Card209_029o1_BACK() {
        super();
        setGameText("While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to Undercover. While Stardust on your spy, opponent may not cancel your Force drains at battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to cancel a just drawn destiny targeting the ability or defense value of your non-Undercover Rebel or to make a regular move with your spy during your control phase. Flip this card if you do not occupy two Scarif locations (unless Rogue One at a Scarif site you occupy).");
        setTextState(new TextState("209_29_BACK", "PC-E1",
                "Players Committee \"Errata Sheet 2019 Fall\", official text as of 9 September 2019; the card image is of 26 September 2019",
                LocalDate.of(2019, 9, 9), LocalDate.of(2020, 10, 14)));
    }

    @Override
    protected Filter protectedRebels(PhysicalCard self) {
        return Filters.and(super.protectedRebels(self), Filters.not(Filters.undercover_spy));
    }
}
