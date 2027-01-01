package com.gempukku.swccgo.cards.set1200.light;

import com.gempukku.swccgo.cards.set1100.light.Card1100_007;
import com.gempukku.swccgo.common.ExpansionSet;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Wise Advice (V)
 * Virtual Cards Master List, Virtual Shields sheet (2013-05-21), page 7: a (V) slip for the Effect of the same name, so the
 * destiny is the one of that Effect. The version of the PC shield list of 2007-2009 plays as 1100_7 (2200_30).
 */
public class Card1200_030 extends Card1100_007 {
    public Card1200_030() {
        super(ExpansionSet.VIRTUAL_SHIELDS);
        setGameText("Plays on table. Your Immediate Effects may plays for free. Whenever opponent cancels your card with Sense or Alter, place that canceled card in Used Pile.");
    }
}
