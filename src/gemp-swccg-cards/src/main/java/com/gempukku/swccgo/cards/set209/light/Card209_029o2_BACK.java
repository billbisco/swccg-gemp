package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Objective
 * Title: They Have No Idea We're Coming / Until We Win, Or The Chances Are Spent
 * Text state: o2 (PC-E2, 15 October 2020; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 209_29o2. Same words as the current back.
 */
public class Card209_029o2_BACK extends Card209_029_BACK {
    public Card209_029o2_BACK() {
        super();
        setGameText("While this side up, your spies are defense value +2 (and power +1 if with Stardust) and are immune to Undercover. While Stardust on your spy, opponent may not cancel your Force drains at battlegrounds. Once per turn, may place a Rebel in your Lost Pile out of play to make a regular move with your Rebel spy during your control phase or cancel an attempt to target your non-Undercover Rebel spy with a weapon. Flip this card if you do not occupy two Scarif locations (unless Rogue One at a Scarif site you occupy).");
        addIcons(Icon.PREMIUM);
        setTextState(new TextState("209_29_BACK", "PC-E2",
                "Players Committee \"Errata Sheet 2020 October\", official text as of 15 October 2020; the card image is of 14 October 2020; same words on the images of March 2022",
                LocalDate.of(2020, 10, 15), LocalDate.of(2022, 12, 12)));
    }
}
