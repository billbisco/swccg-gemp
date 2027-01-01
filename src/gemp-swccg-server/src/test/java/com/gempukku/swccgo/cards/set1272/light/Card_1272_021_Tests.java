package com.gempukku.swccgo.cards.set1272.light;

import com.gempukku.swccgo.cards.set1200.light.Card_1200_008_Tests;
import com.gempukku.swccgo.common.Icon;

import java.util.List;

/** Don't Do That Again (V) printed on the Tatooine base card: plays exactly as the Reflections III printing. */
public class Card_1272_021_Tests extends Card_1200_008_Tests {
    @Override
    protected String shieldId() { return "1272_21"; }

    @Override
    protected List<Icon> printedIcons() { return List.of(Icon.DEFENSIVE_SHIELD, Icon.EPISODE_I, Icon.TATOOINE, Icon.LEGACY_BLOCK_D); }
}
