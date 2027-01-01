package com.gempukku.swccgo.cards.set2210.dark;

import com.gempukku.swccgo.cards.set1210.dark.Card1210_044;
import com.gempukku.swccgo.common.LegacyVersion;
import java.time.LocalDate;

/**
 * Set: Virtual Block 1
 * Type: Effect
 * Subtype: Utinni
 * Title: Luke? Luuuuke!
 * Original version of 1210_44 (Virtual Block 1 release sheet, Dec 2009): spelling "canceled". Anything Goes only (docs/legacy-versions.md).
 */
public class Card2210_044 extends Card1210_044 {
    public Card2210_044() {
        super();
        setGameText("Deploy on your non-droid character present at a battleground site; character may not be carried from here or move. Target a Jedi at a site. You lose no more than 1 Force to Force drains at target's location. This Utinni Effect canceled when reached by target.");
        setLegacyVersion(new LegacyVersion("1210_44", "",
                "Virtual Block 1 release sheet (2009-12-07), card #44; superseded by AR 2.0 Appendix A (by 2012-08-27)", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 8, 27)));
    }
}
