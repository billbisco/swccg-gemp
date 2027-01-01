package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1116.dark.Card1116_048;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

/** Legacy Block 5: Order 66. */
public class Card1250_020 extends Card1116_048 {
    public Card1250_020() {
        super(ExpansionSet.VIRTUAL_BLOCK_5);
        setGameText("Deploy on Sidious. If with [Virtual Block 5] Expand The Empire during your control phase: relocate this card to an [Episode I] Jedi at a battleground or Senate (otherwise, retrieve 1 Force). If on a Jedi, add one battle destiny here, and if that Jedi just lost, relocate this card to Sidious.");
        addIcons(Icon.SIDIOUS, Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }

    @Override
    protected Filter expandTheEmpire() {
        return Filters.and(Filters.Expand_The_Empire, Icon.LEGACY_BLOCK_5);
    }
}
