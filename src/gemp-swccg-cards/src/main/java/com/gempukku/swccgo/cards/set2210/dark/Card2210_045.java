package com.gempukku.swccgo.cards.set2210.dark;

import com.gempukku.swccgo.cards.set1210.dark.Card1210_045;
import com.gempukku.swccgo.common.LegacyVersion;

import java.time.LocalDate;

/**
 * Set: Virtual Block 1
 * Type: Effect
 * Title: Maneuver Check
 * Original version of 1210_45 (Virtual Block 1 release sheet, Dec 2009): clauses in the sheet order; same play. Anything Goes only (docs/legacy-versions.md).
 */
public class Card2210_045 extends Card1210_045 {
    public Card2210_045() {
        super();
        setGameText("Deploy on table. Starships may not move the turn they are deployed (or carried) to Death Star. Once per game, if Alderaan 'blown away,' may target a system. Unless opponent has a capital (or [Episode I]) starship there, Objectives treat target as a Subjugated planet. (Immune to Alter.)");
        setLegacyVersion(new LegacyVersion("1210_45", "",
                "Virtual Block 1 release sheet (2009-12-07), card #45; superseded by the PC card list text (by 2012-07-21)", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21)));
    }
}
