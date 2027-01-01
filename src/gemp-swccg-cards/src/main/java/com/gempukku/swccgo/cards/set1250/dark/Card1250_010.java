package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1115.dark.Card1115_061;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;

/** Legacy Block 5: Sebulba (V). */
public class Card1250_010 extends Card1115_061 {
    public Card1250_010() {
        setGameText("Adds 2 to power of any combat vehicle he pilots. Brisky Morning Munchen is canceled. Once per turn, if any podrace total > 0, may take your just drawn destiny into hand to cancel and redraw that destiny. Draws one battle destiny if unable to otherwise.");
        addIcons(Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }

    @Override
    public ExpansionSet getExpansionSet() { return ExpansionSet.VIRTUAL_BLOCK_5; }
}
