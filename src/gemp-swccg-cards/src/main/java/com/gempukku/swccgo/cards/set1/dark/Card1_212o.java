package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Dark Hours
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Dark Hours]] and its image (Premiere-D-darkhours-decipher-archive.gif); superseded by the Players Committee errata (upper bound: Advanced Rulebook 2023 Appendix A, 30 July 2023).
 * As printed, 'sleeps' is only "power, forfeit and ability = 0, game text unusable"; the errata added that the character may not pilot, drive or move.
 * Otherwise this state plays as the bare card (Card1_212).
 */
public class Card1_212o extends Card1_212 {
    public Card1_212o() {
        super();
        setGameText("Select one site under \"nighttime conditions.\" Target every character there (except droids) and draw one destiny each. If destiny > ability, character 'sleeps' (power, forfeit and ability = 0, \"game text\" unusable) until the end of your next turn, then lose Effect.");
        setTextState(new TextState("1_212", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(2023, 7, 30)));
    }

    @Override
    protected boolean stopsMovingPilotingAndDriving() {
        return false;
    }
}
