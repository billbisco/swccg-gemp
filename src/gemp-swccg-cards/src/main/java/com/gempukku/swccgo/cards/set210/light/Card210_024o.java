package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 10
 * Type: Interrupt
 * Subtype: Used Or Lost
 * Title: Quite A Mercenary (V)
 * Text state: o (Printed, 7 January 2019; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed it does not cancel Stunning Leader (added by PC-E1, 18 March 2021).
 */
public class Card210_024o extends Card210_024 {
    public Card210_024o() {
        super();
        setGameText("USED: Cancel Elis Helrot. [Immune to Sense.] OR Cancel a smuggler's game text for remainder of turn. OR [upload] [Reflections II] Chewie or Mercenary Armor. LOST: During your move phase, 'break cover' of an Undercover spy.");
        setTextState(new TextState("210_24", "Printed",
                "PC card image, 7 January 2019 (Virtual Set 10, 8 January 2019)",
                LocalDate.of(2019, 1, 7), LocalDate.of(2021, 3, 18)));
    }

    @Override
    protected boolean cancelsStunningLeader() {
        return false;
    }
}
