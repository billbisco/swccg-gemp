package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Mynock
 * Text state: d (Decipher errata; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher Glossary Supplement (29 January 2002): a Mynock detaches only when power and hyperspeed are both < 1,
 * and nothing stops it from attaching again during the same turn. The Players Committee added "cannot attach for
 * remainder of turn" (the current card, Card4_004).
 */
public class Card4_004d extends Card4_004 {
    public Card4_004d() {
        super();
        setGameText("Habitat: unrestricted. Moves like a starfighter. May attack starfighters, and must attack one if present by attaching to cumulatively reduce power and hyperspeed by 2 (detaches only when both < 1).");
        setTextState(new TextState("4_4", "D-E1",
                "Decipher Glossary Supplement, 29 January 2002",
                LocalDate.of(2002, 1, 29), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected boolean mayAttachAgainThisTurn() {
        return true;
    }
}
