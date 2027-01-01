package com.gempukku.swccgo.cards.set2272.light;

import com.gempukku.swccgo.cards.set1272.light.Card1272_014;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 7.2
 * Type: Character
 * Subtype: Rebel/Republic
 * Title: Bail Organa, Father Of Rebellion
 * PC-E1 version of 1272_14: the PC website card list, "retrieve 1 Force" with a capital. The list prints no lore, so the
 * release sheet's lore is kept.
 * Anything Goes only (docs/legacy-versions.md).
 */
public class Card2272_1014 extends Card1272_014 {
    public Card2272_1014() {
        super();
        setLore("Senator. Leader.");
        setGameText("Agenda: rebellion. Your [Coruscant] Political Effects and [Coruscant] senators are lost. Whenever you initiate a battle with a Rebel, may retrieve 1 Force. While in a senate majority, during your control phase, may take one card into hand from Force Pile; reshuffle.");
        setLegacyVersion(new LegacyVersion("1272_14", "PC-E1",
                "PC website card list (2012-07-21)", LocalDate.of(2012, 7, 21), LocalDate.of(2013, 2, 25)));
    }
}
