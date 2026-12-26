package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: Infantry Mine
 * Text state: d (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Infantry Mine (Dark) (Decipher Errata 1998)]].
 * It plays as printed (3_160o), but not as the current card: destiny +2 is compared with ability, not defense value.
 * Superseded by the Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card3_160d extends Card3_160o {
    public Card3_160d() {
        super();
        setGameText("Deploy at same exterior site as your mining droid. 'Explodes' if a character deploys or moves (without using a vehicle or starfighter) to or across same site. Draw destiny. Character lost if destiny +2 > ability. Infantry Mine is also lost.");
        setTextState(new TextState("3_160", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2007, 7, 6)));
    }
}
