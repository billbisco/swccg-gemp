package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.cards.set601.light.Card601_052;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 6.1
 * Type: Character
 * Title: Luke Skywalker, Strong In The Force
 * Preview of 1261_71: the Players Committee posted its text on 2009-05-30 (Virtual Set 18 preview set).
 * The release sheet says "When leaving table, place all your cards on Luke". Same play.
 * The preview is known as text only; no picture of it survives. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2261_3071 extends Card601_052 {
    public Card2261_3071() {
        super();
        setGameText("[Pilot] 3. While piloting Red 5 or Rogue 1 (or armed with Luke's Lightsaber), may add one destiny to total power or attrition, and I Have You Now is canceled. When Luke leaves table, place all your cards on him in Used Pile. Immune to attrition < 4.");
        setLegacyVersion(new LegacyVersion("1261_71", "Preview",
                "PC preview of Virtual Set 18 (text posted 2009-05-30)", LocalDate.of(2009, 5, 30), LocalDate.of(2009, 9, 4)));
    }
}
