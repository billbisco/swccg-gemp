package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1116.dark.Card1116_046;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

/** Legacy Block 5: Lord Sidious. */
public class Card1250_007 extends Card1116_046 {
    public Card1250_007() {
        super(ExpansionSet.VIRTUAL_BLOCK_5);
        setGameText("Whenever a Jedi is forfeited and you have exactly two Dark Jedi on table, retrieve 2 Force. While at your Senate and you have no senators here, Sidious is politics +4 and his game text may not be canceled. Immune to [Virtual Block 1] Leia and attrition.");
        addIcons(Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }

    @Override
    protected Filter leiaImmuneTo() {
        return Filters.and(Filters.Leia, Icon.LEGACY_BLOCK_1);
    }
}
