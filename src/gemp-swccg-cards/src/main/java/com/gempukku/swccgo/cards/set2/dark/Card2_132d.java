package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Ghhhk
 * Text state: d (Decipher's errata, Decipher Glossary Supplement, 29 January 2002; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Ghhhk (Decipher Errata 2002)]].
 * It plays as printed (2_132o) and as Houjix (2_50d): you must have forfeited your cards in that battle.
 * Superseded by the Players Committee Advanced Rulebook 1.7.1, Appendix A (6 July 2007; the errata can be older).
 */
public class Card2_132d extends Card2_132o {
    public Card2_132d() {
        super();
        setGameText("If you just forfeited all your cards that participated in a battle you lost, cancel all remaining battle damage. (Immune to Sense.) OR Cancel Nightfall.");
        setTextState(new TextState("2_132", "D-E1",
                "Decipher Glossary Supplement, 29 January 2002",
                LocalDate.of(2002, 1, 29), LocalDate.of(2007, 7, 6)));
    }
}
