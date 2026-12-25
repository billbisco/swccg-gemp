package com.gempukku.swccgo.cards.set15.light;

import com.gempukku.swccgo.cards.AbstractUsedOrLostInterrupt;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * Old Smoothies is printed with destiny 3; the bare card has destiny 4.
 * Source: the scan RG-C1-Old-Smoothies.jpg on wiki.swccg.com.
 */
public class Card15_116o extends AbstractUsedOrLostInterrupt {
    public Card15_116o() {
        super(Side.LIGHT, 3, "Old Smoothies", Uniqueness.UNIQUE, ExpansionSet.REFLECTIONS_GOLD, Rarity.UNKNOWN);
        setLore("Lando did his best to appear delighted that his old buddy had come back to see him.");
        setGameText("");
        addIcons(Icon.REFLECTIONS_GOLD);
        setTextState(new TextState("15_116", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }
}
