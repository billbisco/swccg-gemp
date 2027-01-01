package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Fall Back!
 * Text state: d (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Fall Back! (Decipher Errata 1998)]].
 * It plays as printed (3_42o), but not as the current card: all your characters there move, also those aboard vehicles.
 * Superseded by the Players Committee rules post 1119161 (18 May 2017).
 */
public class Card3_042d extends Card3_042o {
    public Card3_042d() {
        super();
        setGameText("If opponent just initiated a battle at an exterior site with more than double your total power, use 1 Force to cancel the battle and move all your characters there to an adjacent site (for free) where the opponent has no presence.");
        setTextState(new TextState("3_42", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2017, 5, 18)));
    }
}
