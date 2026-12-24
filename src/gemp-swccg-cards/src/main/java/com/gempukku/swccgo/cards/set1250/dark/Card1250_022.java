package com.gempukku.swccgo.cards.set1250.dark;

import com.gempukku.swccgo.cards.set1116.dark.Card1116_050;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;

/** Legacy Block 5: With Thunderous Applause. */
public class Card1250_022 extends Card1116_050 {
    public Card1250_022() {
        super(ExpansionSet.VIRTUAL_BLOCK_5);
        setGameText("Deploy on Sidious. At start of your turn, if at Senate, may draw 2 cards from Reserve Deck. During your move phase, relocate this Effect to a Rebel or Jedi at a battleground; that character loses any immunity to attrition. If this Effect just lost, relocate it to Sidious.");
        addIcons(Icon.SIDIOUS, Icon.LEGACY_BLOCK_5);
        setAsLegacy(true);
    }
}
