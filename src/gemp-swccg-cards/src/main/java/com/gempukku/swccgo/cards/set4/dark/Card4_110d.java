package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Dagobah
 * Title: Mynock
 * Text state: d (Decipher errata; docs/legacy-versions.md "Text states")
 * <p>
 * Decipher Glossary Supplement (29 January 2002): a Mynock detaches only when power and hyperspeed are both < 1,
 * and nothing stops it from attaching again during the same turn. The Players Committee added "cannot attach for
 * remainder of turn" (the current card, Card4_110).
 */
public class Card4_110d extends Card4_110 {
    public Card4_110d() {
        super();
        setLore("Silicon-based spaceborne lifeform. Frequently called a 'power sucker.' Feeds on energy such as stellar radiation and electrical discharges. Absorbs minerals from starship hulls.");
        setGameText("Habitat: unrestricted. Moves like a starfighter. May attack starfighters, and must attack one if present by attaching to cumulatively reduce power and hyperspeed by 2 (detaches only when both < 1).");
        setTextState(new TextState("4_110", "D-E1",
                "Decipher Glossary Supplement, 29 January 2002",
                LocalDate.of(2002, 1, 29), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected boolean mayAttachAgainThisTurn() {
        return true;
    }
}
