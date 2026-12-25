package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: Nabrun Leids
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[Nabrun Leids]] and its image (Premiere-L-nabrunleids-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed there is no "(except during battle)", so it may also be played during a battle.
 * Otherwise this state plays as the bare card (Card1_097).
 */
public class Card1_097o extends Card1_097 {
    public Card1_097o() {
        super();
        setGameText("Any or all of your characters at one site may attempt to hire transport to any one other site. Draw destiny to determine Nabrun's asking price. Accept transport by using that much Force. Decline transport and Nabrun leaves (to Lost Pile).");
        setTextState(new TextState("1_97", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected boolean mayBePlayedDuringBattle() {
        return true;
    }
}
