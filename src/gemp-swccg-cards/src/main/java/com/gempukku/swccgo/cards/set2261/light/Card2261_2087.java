package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.cards.set1261.light.Card1261_087;
import com.gempukku.swccgo.common.LegacyVersion;
import com.gempukku.swccgo.filters.Filter;

import java.time.LocalDate;

/**
 * Set: Virtual Block 6.1
 * Title: Strong Is Vader
 * PC-E2 version of 1261_87: the PC website card-list text, shown there by 2012-07-21 (the card list was generated from the
 * Holotable card data). The Virtual Cards Master List (2013-04-27, PC-E3, the current card) repeats the
 * PC-E1 wording, after the PC card image (uploaded 2013-02-25, the same wording); every publication is a version (Bill, 2026-11-11). Same play as each other version that prints [Virtual].
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2261_2087 extends Card1261_087 {
    public Card2261_2087() {
        super();
        setGameText("If [Virtual] Mind What You have Learned on table, deploy on table with up to 6 Jedi Tests under here from outside your deck. You may not Force drain at Dagobah locations or deploy asteroid sectors, [Maintenance] cards, or [Permanent Weapon] cards. Whenever you draw training destiny, draw two and chose one. You may retrieve 3 Force whenever you complete a Jedi Test. Completed Jedi Tests are placed on table and are suspended (not lost) whenever character who completed them not on table.");
        setLegacyVersion(new LegacyVersion("1261_87", "PC-E2",
                "PC website card list (by 2012-07-21)",
                LocalDate.of(2012, 7, 21), LocalDate.of(2013, 2, 25)));
    }

    /** This text prints [Virtual], not the Virtual Block 6 mark. */
    @Override
    protected Filter requiredObjectivePrinting() {
        return VIRTUAL_PRINTING;
    }
}
