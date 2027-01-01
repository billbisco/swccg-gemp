package com.gempukku.swccgo.cards.set1200.dark;

import com.gempukku.swccgo.cards.set1100.dark.Card1100_009;
import com.gempukku.swccgo.common.ExpansionSet;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Allegations Of Corruption (V)
 * Virtual Cards Master List, Virtual Shields sheet (2013-05-21), page 3: a (V) slip for the Effect of the same name, so the
 * destiny is the one of that Effect. The version of the PC shield list of 2007-2009 plays as 1100_9 (2200_19).
 */
public class Card1200_019 extends Card1100_009 {
    public Card1200_019() {
        super(ExpansionSet.VIRTUAL_SHIELDS);
        setGameText("Plays on table. Once per game, may use 1 Force to stack one Interrupt just played here. To play any new Interrupt of the same name, player must first stack it here and use +1 Force for each Interrupt in stack, even if Interrupt is normally free.");
    }
}
