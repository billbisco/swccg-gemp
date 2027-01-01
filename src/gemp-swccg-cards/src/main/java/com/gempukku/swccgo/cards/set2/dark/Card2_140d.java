package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Stunning Leader
 * Text state: d (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Stunning Leader (Decipher Errata 1998)]].
 * It plays as printed (2_140o), but not as the current card: it excludes the characters in the battle when it resolves, not ones who join later.
 * Superseded by the Players Committee rules post 1058171 (3 September 2016).
 */
public class Card2_140d extends Card2_140o {
    public Card2_140d() {
        super();
        setGameText("If a battle was just initiated at an interior site, use 1 Force to exclude from that battle all characters of ability > 2 and all leaders (on both sides).");
        setTextState(new TextState("2_140", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2016, 9, 3)));
    }
}
