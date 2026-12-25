package com.gempukku.swccgo.cards.set1200.dark;

import com.gempukku.swccgo.cards.set1100.dark.Card1100_016;
import com.gempukku.swccgo.common.ExpansionSet;

/**
 * Set: Virtual Shields
 * Type: Defensive Shield
 * Title: Secret Plans (V)
 * Virtual Cards Master List, Virtual Shields sheet (2013-05-21), page 4: a (V) slip for the Effect of the same name, so the
 * destiny is the one of that Effect. The version of the PC shield list of 2007-2009 plays as 1100_16 (2200_24).
 */
public class Card1200_024 extends Card1100_016 {
    public Card1200_024() {
        super(ExpansionSet.VIRTUAL_SHIELDS);
        setGameText("Plays on table. If opponent is about to retrieve X Force, opponent must first use X Force or that retrieval is canceled. (X is equal to the full amount of Force allowed to be retrieved, regardless of the number of cards in opponent's Lost Pile.)");
    }
}
