package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Death Star II
 * Title: Twilight Is Upon Me
 * Text state: o (as printed, 19 July 2000; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[Twilight Is Upon Me]] (Decipher archive scan); the current text is [[Twilight Is
 * Upon Me (PC Errata)]]. The current card plays the PC errata (only the [Death Star II] Anakin Skywalker); this state
 * takes any Anakin Skywalker, as printed. Superseded by the Players Committee Advanced Rulebook 3.0, Appendix A
 * (released 18 January 2016; not in version 2.0 of 2012).
 */
public class Card9_046o extends Card9_046 {
    public Card9_046o() {
        super();
        setGameText("Deploy on table. Once per turn, may take one The Force Is Strong With This One or Anakin Skywalker into hand from Reserve Deck; reshuffle. May use 2 Force to cancel You Are Beaten (unless canceling Uncontrollable Fury) or Dark Jedi Presence. (Immune to Alter.)");
        setTextState(new TextState("9_46", "Printed",
                "Death Star II printing (Decipher, 19 July 2000)",
                LocalDate.of(2000, 7, 19), LocalDate.of(2016, 1, 18)));
    }

    /** As printed: any Anakin Skywalker. */
    @Override
    protected Filter anakinSkywalkerFilter() {
        return Filters.Anakin_Skywalker;
    }
}
