package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1114.dark.Card1114_033;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;

/** Virtual Block 5 printing of the Virtual Set 14 text. */
public class Card1250_024 extends Card1114_033 {
    public Card1250_024() {
        setGameText("Deploy on table. Scum And Villainy is canceled. Non-unique destroyer droids are deploy -1 and forfeit +1. While all your characters at sites are destroyer droids, opponent's characters are defense value -1 for each destroyer droid present. (Immune to Alter.)");
        addIcons(Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }
    @Override
    public ExpansionSet getExpansionSet() { return ExpansionSet.VIRTUAL_BLOCK_5; }
}
