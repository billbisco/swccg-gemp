package com.gempukku.swccgo.cards.set1272.dark;

import com.gempukku.swccgo.cards.set601.dark.Card601_035;
import com.gempukku.swccgo.common.Icon;

/**
 * Set: Virtual Block 7.2
 * Type: Defensive Shield
 * Title: Fanfare (V)
 * Printed on the Tatooine base card (Virtual Block 7.2 slip •Fanfare (V), PC card 6292; Tatooine frame and Tatooine icon). The
 * Reflections III printing (Virtual Shields 1200_5) plays through 601_35. Same text and play; own id and image (Bill 2026-11-09,
 * two-base printings). Until B35 this id was an alias of 601_35.
 */
public class Card1272_009 extends Card601_035 {
    public Card1272_009() {
        super();
        removeIcon(Icon.REFLECTIONS_III);
        addIcons(Icon.TATOOINE, Icon.EPISODE_I);
    }
}
