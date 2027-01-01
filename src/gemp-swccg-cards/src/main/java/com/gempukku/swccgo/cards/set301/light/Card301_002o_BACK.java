package com.gempukku.swccgo.cards.set301.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Virtual Premium Set
 * Type: Objective
 * Title: City In The Clouds / You Truly Belong Here With Us
 * Text state: o (Printed; docs/legacy-versions.md "Text states")
 * <p>
 * The 7 side of 301_2o (Card301_002o); it plays as the current back.
 */
public class Card301_002o_BACK extends Card301_002_BACK {
    public Card301_002o_BACK() {
        super();
        setGameText("While this side up, once per game, may [download] Cloud City Celebration. Once during your control phase, may use 2 Force to [upload] one Interrupt. Once per turn, may move your character as a 'react' to a battle or Force drain at a Cloud City site. Flip this card if opponent controls more Cloud City sites than you.");
        removeIcon(Icon.CLOUD_CITY);
        addIcons(Icon.PREMIUM);
        setTextState(new TextState("301_2_BACK", "Printed",
                "PC card image, 8 July 2018 (Holotable 022435b), the earliest found",
                LocalDate.of(2018, 7, 8), LocalDate.of(2022, 12, 12)));
    }
}
