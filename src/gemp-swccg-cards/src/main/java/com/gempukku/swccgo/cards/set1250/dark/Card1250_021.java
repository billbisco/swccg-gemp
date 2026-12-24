package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1115.dark.Card1115_067;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;

/** Legacy Block 5: Trained In The Jedi Arts. */
public class Card1250_021 extends Card1115_067 {
    public Card1250_021() {
        setVirtualSuffix(false);
        addIcons(Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }

    @Override
    public ExpansionSet getExpansionSet() {
        return ExpansionSet.VIRTUAL_BLOCK_5;
    }
}
