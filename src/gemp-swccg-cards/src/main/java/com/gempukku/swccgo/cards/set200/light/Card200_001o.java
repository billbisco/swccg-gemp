package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 0
 * Type: Character
 * Subtype: Alien
 * Title: Aayla Secura
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * As first published: the Coruscant icon, no Episode I icon and no Clone Army icon.
 */
public class Card200_001o extends Card200_001 {
    public Card200_001o() {
        super();
        removeIcon(Icon.EPISODE_I);
        removeIcon(Icon.CLONE_ARMY);
        addIcons(Icon.CORUSCANT);
        setTextState(new TextState("200_1", "Printed",
                "PC card image uploaded by 8 July 2018 (Holotable 022435b); Virtual Set 0 released 24 September 2014",
                LocalDate.of(2014, 9, 24), LocalDate.of(2019, 2, 11)));
    }
}
