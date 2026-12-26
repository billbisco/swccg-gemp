package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Reflections III
 * Title: Colo Claw Fish
 * Text state: o (as printed, 31 October 2001; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Colo Claw Fish]] (Decipher archive scan); the current text is [[Colo Claw Fish
 * (PC Errata)]] (Players Committee errata, Advanced Rulebook 2023 Appendix A). As printed it has no "(limit once per
 * destiny draw)"; this state drops that limit. Superseded by the Players Committee Advanced Rulebook 2.0, Appendix A
 * (27 August 2012; not in version 1.7.1 of 2007).
 */
public class Card13_011o extends Card13_011 {
    public Card13_011o() {
        super();
        setGameText("Deploy on table. Cancels Opee Sea Killer. While no card here, you may place a card from hand face-up here. If you just drew weapon or battle destiny, you may exchange it for card here, which then counts as that destiny draw. (Immune to Alter.)");
        setTextState(new TextState("13_11", "Printed",
                "Reflections III printing (Decipher, 31 October 2001)",
                LocalDate.of(2001, 10, 31), LocalDate.of(2012, 8, 27)));
    }

    /** As printed: no "(limit once per destiny draw)". */
    @Override
    protected boolean limitedToOncePerDestinyDraw() {
        return false;
    }
}
