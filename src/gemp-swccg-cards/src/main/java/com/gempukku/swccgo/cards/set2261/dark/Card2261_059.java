package com.gempukku.swccgo.cards.set2261.dark;

import com.gempukku.swccgo.cards.set1261.dark.Card1261_059;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 6.1
 * Type: Vehicle
 * Title: Marquand In Blizzard 6
 * Preview of 1261_59: the Players Committee posted its text on 2009-05-30 (Virtual Set 18 preview set).
 * The release sheet adds "Enclosed." to the lore, so this preview is not an enclosed vehicle.
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2261_059 extends Card1261_059 {
    public Card2261_059() {
        super();
        setGameText("May add 1 pilot. Permanent pilot is •Marquand, who provides ability of 2. Cards it hits are power and forfeit -2 and may not apply ability towards drawing battle destiny. Immune to attrition < 4.");
        setLore("Ruthless and well-equipped for both air and ground assault, Vader's feared Death Squadron came to the icy Rebel Base with total domination in mind.");
        removeKeyword(Keyword.ENCLOSED);
        setLegacyVersion(new LegacyVersion("1261_59", "Preview",
                "PC preview of Virtual Set 18 (text posted 2009-05-30)", LocalDate.of(2009, 5, 30), LocalDate.of(2009, 9, 4)));
    }
}
