package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Hoth
 * Title: FX-7 (Effex-Seven)
 * Text state: o (as printed, November 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Printed text from wiki.swccg.com [[FX-7 (Effex-Seven)]] (Decipher archive scan); the current text is [[FX-7 (Effex-Seven) (PC Errata)]]
 * (Players Committee errata, Advanced Rulebook 2023 Appendix A). The errata added "when forfeited": as printed,
 * a 'hit' character that is lost without being forfeited may go to the Used Pile too.
 * supersededOn is an upper bound (Advanced Rulebook 2023 Appendix A, PDF dated 30 July 2023).
 */
public class Card3_009o extends Card3_009 {
    public Card3_009o() {
        super();
        setGameText("Once per turn, one of your 'hit' non-droid characters at same or adjacent site may go to your Used Pile rather than your Lost Pile. Cumulatively subtracts 2 from X on your Bacta Tank.");
        setTextState(new TextState("3_9", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected boolean appliesWhenLostWithoutBeingForfeited() {
        return true;
    }
}
