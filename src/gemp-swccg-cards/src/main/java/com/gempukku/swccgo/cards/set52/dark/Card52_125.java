package com.gempukku.swccgo.cards.set52.dark;

import com.gempukku.swccgo.cards.set2.dark.Card2_125;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;

import java.time.LocalDate;

/**
 * Set: Revised A New Hope
 * Title: Spice Mines Of Kessel
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * Without the last sentence of the printed and the current card (Card2_125): the captive is not released because the
 * targeted trooper is lost. By rule a captive is still released when its own escort leaves the table.
 * Superseded by the Players Committee "Decipher Errata" sheet (PDF made on 31 May 2017).
 */
public class Card52_125 extends Card2_125 {
    public Card52_125() {
        super();
        setGameText("Deploy on Kessel (may not be moved). Target one captive and one trooper to escort captive. When targets reach Utinni Effect, retrieve Force equal to captive's forfeit (captive and Utinni Effect lost).");
        setTextState(new TextState("2_125", "Revised",
                "Revised A New Hope reprint (Decipher, September 1998)",
                LocalDate.of(1998, 9, 1), LocalDate.of(2017, 5, 31)));
    }

    @Override
    protected boolean isCaptiveReleasedIfTrooperLost() {
        return false;
    }
}
