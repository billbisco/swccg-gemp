package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 10
 * Type: Location
 * Subtype: Site
 * Title: Ahch-To: Saddle
 * Text state: o1 (PC-E1; docs/legacy-versions.md "Text states")
 * <p>
 * The first Alternate Image card prints no Episode VII icon.
 */
public class Card210_001o1 extends Card210_001 {
    public Card210_001o1() {
        super();
        removeIcon(Icon.EPISODE_VII);
        setTextState(new TextState("210_1", "PC-E1",
                "PC Alternate Image card, 10 August 2021",
                LocalDate.of(2021, 8, 10), LocalDate.of(2022, 1, 15)));
    }
}
