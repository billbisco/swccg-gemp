package com.gempukku.swccgo.cards.set1200.light;

import com.gempukku.swccgo.cards.set1100.light.Card1100_002;
import com.gempukku.swccgo.common.ExpansionSet;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Aim High (V)
 * Virtual Cards Master List, Virtual Shields sheet (2013-05-21), page 7: a (V) slip for the Effect of the same name, so the
 * destiny is the one of that Effect. The version of the PC shield list of 2007-2009 plays as 1100_2 (2200_27).
 */
public class Card1200_027 extends Card1100_002 {
    public Card1200_027() {
        super(ExpansionSet.VIRTUAL_SHIELDS);
        setGameText("Plays on table. Whenever opponent retrieves X cards, opponent must first use X Force or that retrieval is canceled. (X is equal to the full amount of Force allowed to be retrieved, regardless of the number of cards in opponent's Lost Pile.)");
    }
}
