package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Cloud City
 * Title: All Too Easy
 * Text state: o (as printed, November 1997; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[All Too Easy]] (Decipher archive scan); the current text is [[All Too Easy (PC
 * Errata)]] (Players Committee errata, Advanced Rulebook 2023 Appendix A). The bare card deploys when the character
 * is about to be 'hit' (the 'hit' is prevented); this state plays the printed timing: it deploys after the character
 * was just 'hit', which is then restored to normal and captured. Superseded by the Players Committee rules post
 * 1322117 (25 November 2020).
 */
public class Card5_112o extends Card5_112 {
    public Card5_112o() {
        super();
        setGameText("If an opponent's character at the Carbonite Chamber was just 'hit' by a lightsaber, deploy on that character. Character is instead immediately captured and 'frozen.' If captive released, lose Immediate Effect. (Immune to Control.)");
        setTextState(new TextState("5_112", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2020, 11, 25)));
    }

    @Override
    protected boolean deploysWhenAboutToBeHit() {
        return false;
    }
}
