package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 9
 * Type: Interrupt
 * Subtype: Used
 * Title: Odin Nesloor & First Aid
 * Text state: o (Printed, 6 July 2018; docs/legacy-versions.md "Text states")
 * <p>
 * As first printed the character saved from the hit may still be used to satisfy attrition (PC-E1, 14 March 2021,
 * forbids it).
 */
public class Card209_021o extends Card209_021 {
    public Card209_021o() {
        super();
        setGameText("If your character is about to be hit, use 1 Force (free if by a [Permanent Weapon] weapon) to prevent its forfeit from being reduced (and character is immune to Dr. Evazan) for remainder of turn. OR Cancel Disarmed. [Immune to Sense.] OR Cancel a 'react.' OR During your move phase, target any or all of your characters at one site to 'transport' (relocate) to an exterior or battleground site. Draw destiny. Use that much Force to 'transport,' or place Interrupt in Lost Pile.");
        setTextState(new TextState("209_21", "Printed",
                "PC card image by 8 July 2018 (Virtual Set 9, 6 July 2018)",
                LocalDate.of(2018, 7, 6), LocalDate.of(2021, 3, 14)));
    }

    @Override
    protected boolean preventsUseToSatisfyAttrition() {
        return false;
    }
}
