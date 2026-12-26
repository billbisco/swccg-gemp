package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Theed Palace
 * Title: Booma
 * Text state: o (as printed, 12 December 2001; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Booma]] (Decipher archive scan); the current text is [[Booma (PC Errata)]]
 * (Players Committee errata, Advanced Rulebook 2023 Appendix A). The PC errata reworded the card without changing how
 * GEMP plays it, so this state reuses the current card's game text code and differs only in its text and text-state
 * information. Superseded by the Players Committee rules post 1290149 (26 February 2020).
 */
public class Card14_063o extends Card14_063 {
    public Card14_063o() {
        super();
        setGameText("Deploy on your Fambaa. Twice during battle may draw destiny. If destiny < total number of opponent's characters and vehicles present, one of them is lost (opponent's choice).");
        setTextState(new TextState("14_63", "Printed",
                "Theed Palace printing (Decipher, 12 December 2001)",
                LocalDate.of(2001, 12, 12), LocalDate.of(2020, 2, 26)));
    }
}
