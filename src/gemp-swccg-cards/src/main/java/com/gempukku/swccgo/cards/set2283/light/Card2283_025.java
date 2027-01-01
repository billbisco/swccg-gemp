package com.gempukku.swccgo.cards.set2283.light;

import com.gempukku.swccgo.cards.set1283.light.Card1283_025;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: Virtual Block 8.3
 * Type: Location
 * Title: Tatooine: Cantina (V)
 * Preview of 1283_25: the text of the 8.3 preview set, known from the PC forum (2012-12-26).
 * Only [Virtual Block 8] Scoundrels are smugglers here; the released card has no block icon. "Mos Eisely" as published. The
 * preview gives no Force icons; the ones of the released card are used.
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2283_025 extends Card1283_025 {
    public Card2283_025() {
        super();
        setGameText("Light: [Virtual Block 8] Scoundrels are smugglers. May use 1 Force ▼ Mos Eisely. Immune to Revolution. Dark: You lose no Force to Force drains at opponent's Kessel system. May not be converted.");
        setLocationLightSideGameText("[Virtual Block 8] Scoundrels are smugglers. May use 1 Force ▼ Mos Eisely. Immune to Revolution.");
        setLocationDarkSideGameText("You lose no Force to Force drains at opponent's Kessel system. May not be converted.");
        setLegacyVersion(new LegacyVersion("1283_25", "Preview",
                "PC preview of Virtual Block 8.3 (quoted on the PC forum 2012-12-26)", LocalDate.of(2012, 12, 26), LocalDate.of(2013, 3, 28)));
    }

    @Override
    protected Filter newSmugglers() {
        return Filters.and(Icon.LEGACY_BLOCK_8, Filters.scoundrel);
    }
}
