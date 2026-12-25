package com.gempukku.swccgo.cards.set301.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Virtual Premium Set
 * Type: Objective
 * Title: Twin Suns Of Tatooine / Well Trained In The Jedi Arts
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 301_4o (Card301_004o); its text never changed.
 */
public class Card301_004o_BACK extends Card301_004_BACK {
    public Card301_004o_BACK() {
        super();
        removeIcon(Icon.TATOOINE);
        removeIcon(Icon.EPISODE_I);
        addIcons(Icon.PREMIUM);
        setTextState(new TextState("301_4_BACK", "Printed",
                "PC card image, 8 July 2018 (Holotable 022435b), the earliest found",
                LocalDate.of(2018, 7, 8), LocalDate.of(2022, 12, 12)));
    }
}
