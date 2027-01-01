package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.cards.set1210.light.Card1210_173;
import com.gempukku.swccgo.common.ExpansionSet;

/**
 * Set: Virtual Set 13: Remote Outpost
 * Type: Location
 * Subtype: System
 * Title: Alderaan (Blown Away)
 */
public class Card1113_001 extends Card1210_173 {
    public Card1113_001() {
        super(ExpansionSet.VIRTUAL_ORIGINAL_SET_13);
        setVirtualSuffix(true);
        setGameText("Light: May not be deployed if an Alderaan site (or sector) on table. Star Cruisers ignore location deployment restrictions in their game text. Dark: When deployed, you choose: flip Set Your Course For Alderaan immediately or at the end of your next turn.");
        setLocationDarkSideGameText("When deployed, you choose: flip Set Your Course For Alderaan immediately or at the end of your next turn.");
    }
}
