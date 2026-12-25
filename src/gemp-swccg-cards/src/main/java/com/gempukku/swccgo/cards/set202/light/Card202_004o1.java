package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set 2: Yoda, Keeper Of The Peace
 * Text state: o1 (PC-E1; the same game text, and the lore adds "Jedi Council member"; the AI printings start with this text) (docs/legacy-versions.md "Text states")
 */
public class Card202_004o1 extends Card202_004o {
    public Card202_004o1() {
        super();
        setLore("Yoda calls upon the Force often to try and foresee what destiny has in store. Jedi Council member.");
        setGameText("Deploys -1 to Coruscant. May lose 1 Force to cancel Force Lightning targeting your character present. Neither player may draw more than one battle destiny here (those destiny draws may not be modified or canceled). Immune to attrition.");
        addKeywords(Keyword.JEDI_COUNCIL_MEMBER);
        setTextState(new TextState("202_4", "PC-E1",
                "PC card image, 14 October 2019 (same words on the E1-marked image of 2022)",
                LocalDate.of(2019, 10, 14), LocalDate.of(2024, 12, 30)));
    }
}
