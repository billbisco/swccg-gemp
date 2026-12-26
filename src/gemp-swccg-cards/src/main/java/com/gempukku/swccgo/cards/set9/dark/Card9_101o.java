package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Death Star II
 * Title: Captain Jonus
 * Text state: o (as printed, 19 July 2000; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Captain Jonus]] (Decipher archive scan); the current text is [[Captain Jonus (PC
 * Errata)]]. As printed, Captain Jonus satisfies attrition and battle damage when forfeited from a TIE/sa; the PC
 * errata adds "he is piloting". A TIE/sa (TIE bomber) carries only its pilot, so GEMP plays both the same and this
 * state reuses the current card's game text code. Superseded by the Players Committee rules post 1384402 (2 August
 * 2022).
 */
public class Card9_101o extends Card9_101 {
    public Card9_101o() {
        super();
        setGameText("Deploys -2 aboard Scimitar 2. Adds 2 to power of anything he pilots. When forfeited from a TIE/sa, also satisfies all remaining attrition and battle damage against you.");
        setTextState(new TextState("9_101", "Printed",
                "Death Star II printing (Decipher, 19 July 2000)",
                LocalDate.of(2000, 7, 19), LocalDate.of(2022, 8, 2)));
    }
}
