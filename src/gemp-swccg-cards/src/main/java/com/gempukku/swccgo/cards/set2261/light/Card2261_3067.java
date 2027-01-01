package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.cards.set1261.light.Card1261_067;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 6.1
 * Type: Character
 * Title: Jabba's Prize
 * Preview of 1261_67: the Players Committee posted its text on 2009-05-30 (Virtual Set 18 preview set).
 * The release sheet moves the Falcon sentence and says "may place under your Starting Effect". Same play.
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2261_3067 extends Card1261_067 {
    public Card2261_3067() {
        super();
        setGameText("Jabba's Prize is a Light Side card and does not count towards your deck limit (but subtracts one from the number of cards you may start under your Starting Effect). Reveal to opponent when deploying your Starting Effect. Deploys only at start of game if Jabba's Prize is at Security Tower (replaces opponent's Jabba's Prize imprisoned in Security Tower); otherwise place out of play. May not be placed in Reserve Deck. Jabba's Prize is a persona of Corran Horn only while on table. If Jabba's Prize was just released or leaves table, place it out of play. For remainder of game, you may not deploy [Maintenance] Falcon. While Jabba's Prize is at Audience Chamber, opponent's battle destiny draws there are +1.");
        setLegacyVersion(new LegacyVersion("1261_67", "Preview",
                "PC preview of Virtual Set 18 (text posted 2009-05-30)", LocalDate.of(2009, 5, 30), LocalDate.of(2009, 9, 4)));
    }
}
