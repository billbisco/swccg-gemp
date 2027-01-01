package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Weapon
 * Subtype: Character
 * Title: Dooku's Lightsaber
 * Text state: o1 (PC-E1; docs/legacy-versions.md "Text states")
 * <p>
 * The first Alternate Image card prints no Episode I icon.
 */
public class Card200_142o1 extends Card200_142 {
    public Card200_142o1() {
        super();
        removeIcon(Icon.EPISODE_I);
        setTextState(new TextState("200_142", "PC-E1",
                "PC Alternate Image card, 7 January 2022",
                LocalDate.of(2022, 1, 7), LocalDate.of(2022, 12, 12)));
    }
}
