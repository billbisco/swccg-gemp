package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Coruscant
 * Type: Location
 * Subtype: Site
 * Title: Naboo: Battle Plains
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * Printed Coruscant (Decipher, 8 August 2001) text from wiki.swccg.com [[Naboo: Battle Plains]] and its Decipher archive
 * scan (Cor-L-naboobattleplains-decipher-archive.jpg): Dark Side "Your tanks deploy +1 here." The Players Committee errata
 * ([[Naboo: Battle Plains (PC Errata)]], SWCCG 2023 Advanced Rulebook Appendix A; upper bound 30 July 2023) reads "AATs".
 * Bill 2026-11-12 (ai-team-skills RULINGS.md "printed-text readings" 2): every AAT (Armored Assault Tank) is a tank and
 * the errata only clarifies, so the printed text plays as the bare card (wording only).
 */
public class Card12_079o extends Card12_079 {
    public Card12_079o() {
        super();
        setLocationDarkSideGameText("Your tanks deploy +1 here.");
        setTextState(new TextState("12_79", "Printed",
                "Coruscant printing (Decipher, 8 August 2001)",
                LocalDate.of(2001, 8, 8), LocalDate.of(2013, 4, 16)));
    }
}
