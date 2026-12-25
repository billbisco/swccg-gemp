package com.gempukku.swccgo.cards.set1200.light;

import com.gempukku.swccgo.cards.set1100.light.Card1100_004;
import com.gempukku.swccgo.common.ExpansionSet;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Do, Or Do Not (V)
 * Virtual Cards Master List, Virtual Shields sheet (2013-05-21), page 7: a (V) slip for the Effect of the same name, so the
 * destiny is the one of that Effect. The version of the PC shield list of 2007-2009 plays as 1100_4 (2200_29).
 */
public class Card1200_029 extends Card1100_004 {
    public Card1200_029() {
        super(ExpansionSet.VIRTUAL_SHIELDS);
        setGameText("Plays on table. Sense and Alter are now Lost Interrupts. When any player makes a destiny draw for Sense or Alter, and that destiny draw is successful, that player loses 2 Force.");
    }
}
