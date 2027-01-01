package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Come With Me
 * Text state: d (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Come With Me (Decipher Errata 1998)]].
 * Superseded by the Players Committee Rules Supplement (27 January 2003), which has the current words.
 * It plays as printed (2_118o), but not as the current card: only 1 pilot may be added, however many permanent pilots are removed.
 */
public class Card2_118d extends Card2_118o {
    public Card2_118d() {
        super();
        setGameText("Use 1 Force to target a starfighter's permanent pilot. Draw destiny. If destiny > 2, deploy on starfighter to remove permanent pilot (otherwise, Effect is lost). May add 1 pilot. (Immune to Alter.)");
        setTextState(new TextState("2_118", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2003, 1, 27)));
    }
}
