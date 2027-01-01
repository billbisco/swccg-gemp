package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1116.dark.Card1116_057;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

/** Virtual Block 5: Mandalorian Armor (V). */
public class Card1250_015 extends Card1116_057 {
    public Card1250_015() {
        setGameText("Deploy on your alien of ability < 4. Character gains bounty hunter skill and immunity to attrition < 4. If character just hit, may place this device in Lost Pile (Used Pile if on Jango) to restore it to normal.");
        addIcons(Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }

    @Override
    public ExpansionSet getExpansionSet() {
        return ExpansionSet.VIRTUAL_BLOCK_5;
    }

    @Override
    protected Filter getUsedPileWearerFilter() {
        return Filters.Jango_Fett;
    }
}
