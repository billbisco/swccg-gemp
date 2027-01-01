package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Character
 * Subtype: Alien
 * Title: Aayla Secura
 * Text state: o1 (PC-E2; docs/legacy-versions.md "Text states")
 * <p>
 * The Alternate Image card of February 2021 prints the Episode I icon but no Clone Army icon.
 */
public class Card200_001o1 extends Card200_001 {
    public Card200_001o1() {
        super();
        removeIcon(Icon.CLONE_ARMY);
        setTextState(new TextState("200_1", "PC-E2",
                "PC Alternate Image card, 18 February 2021",
                LocalDate.of(2021, 2, 18), LocalDate.of(2022, 1, 15)));
    }
}
