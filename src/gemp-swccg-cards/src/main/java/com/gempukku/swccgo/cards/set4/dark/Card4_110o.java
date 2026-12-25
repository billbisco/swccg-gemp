package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Mynock
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed a Mynock detaches only when power and hyperspeed are both < 1, and nothing stops it from attaching
 * again during the same turn. The Players Committee added "cannot attach for remainder of turn" (the current card,
 * Card4_110). A creature chooses its target randomly by rule, so "randomly attaches" plays as the current card.
 */
public class Card4_110o extends Card4_110d {
    public Card4_110o() {
        super();
        setLore("Silicon-based spaceborne lifeform. Frequently called a 'power sucker.' Feeds on energy such as stellar radiation and electrical discharges. Absorbs minerals from starship hulls.");
        setGameText("Habitat: unrestricted. May move like a starfighter. If starfighter present, instead of attacking, randomly attaches to cumulatively reduce power and hyperspeed by 2 (detaches only when both < 1).");
        setTextState(new TextState("4_110", "Printed",
                "Dagobah printing (Decipher, April 1997)",
                LocalDate.of(1997, 4, 1), LocalDate.of(2002, 1, 29)));
    }
}
