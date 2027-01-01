package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Set 12
 * Type: Character
 * Subtype: Alien
 * Title: Aurra Sing with Blaster Rifle
 * Text state: o (as first published; docs/legacy-versions.md "Text states")
 * <p>
 * The lore reads "Bounty hunter. Assassin." without "Female".
 */
public class Card212_003o extends Card212_003 {
    public Card212_003o() {
        super();
        setLore("Bounty hunter. Assassin.");
        removeKeyword(Keyword.FEMALE);
        setTextState(new TextState("212_3", "Printed",
                "PC card image, Virtual Set 12 (March 2020)",
                LocalDate.of(2020, 3, 22), LocalDate.of(2023, 2, 20)));
    }
}
