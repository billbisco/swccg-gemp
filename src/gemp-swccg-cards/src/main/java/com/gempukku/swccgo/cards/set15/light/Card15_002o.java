package com.gempukku.swccgo.cards.set15.light;

import com.gempukku.swccgo.cards.AbstractRepublic;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Reflections Gold
 * Text state: o (the original 2001 playtest card; docs/legacy-versions.md "Text states")
 * <p>
 * Anakin Skywalker is printed with power 3 (circled by hand, with a 1 written below it); the bare card has the
 * hand-corrected power 1.
 * Source: the scan RG-C1-Anakin-Skywalker.jpg on wiki.swccg.com.
 */
public class Card15_002o extends AbstractRepublic {
    public Card15_002o() {
        super(Side.LIGHT, 2, 3, 3, 4, 6, "Anakin Skywalker", Uniqueness.UNIQUE, ExpansionSet.REFLECTIONS_GOLD, Rarity.UNKNOWN);
        setLore("Vader. \"He can help you.\" \"You refer to the prophecy of the one who will bring balance to the Force.\" \"The boy is dangerous. They all sense it. Why can’t you?\"");
        setGameText("");
        addIcons(Icon.REFLECTIONS_GOLD, Icon.PILOT, Icon.EPISODE_I);
        addKeywords(Keyword.SKYWALKER);
        addPersonas(Persona.ANAKIN);
        setTextState(new TextState("15_2", "Printed",
                "Reflections Gold playtest card (Decipher, December 2001; the set was never released)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2021, 9, 9)));
    }
}
