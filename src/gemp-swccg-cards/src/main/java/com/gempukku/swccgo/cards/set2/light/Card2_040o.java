package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Title;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Undercover
 * Text state: o (as printed, 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Undercover]] (Decipher archive scan); superseded by the Players Committee errata, wiki [[Undercover (PC Errata)]].
 * The printed text has no "(Immune to Alter.)" (the errata added it); otherwise this state plays as the bare card (Card2_040).
 * The errata: Decipher Glossary, Version 2.0 (November 1998).
 */
public class Card2_040o extends Card2_040 {
    public Card2_040o() {
        super();
        setGameText("Deploy on your spy at a site and cross spy to opponent's side. Spy is now Undercover. If at a site during your deploy phase, may voluntarily \"break cover\" (lose Effect).");
        removeImmuneToCardTitle(Title.Alter);
        setTextState(new TextState("2_40", "Printed",
                "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }
}
