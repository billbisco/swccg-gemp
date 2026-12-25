package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;

/**
 * Set: Hoth
 * Title: Oh, Switch Off
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed it cancels "any attempt to steal, destroy or capture one of your droids", by either player, and the
 * droid is then protected from being captured too. Decipher Glossary 2.0 (November 1998) limited it to an attempt
 * by opponent to target the droid to be stolen, 'hit' or lost (the current card, Card3_130). To 'destroy' a droid
 * is played as to 'hit' it or make it lost, as for Droid Shutdown (Card1_078o).
 */
public class Card3_130o extends Card3_130 {
    public Card3_130o() {
        super();
        setGameText("Cancel any attempt to steal, destroy or capture one of your droids. Droid is protected for remainder of this turn. OR Switch OFF any binary droid for remainder of this turn.");
        setTextState(new TextState("3_130", "Printed",
                "Hoth printing (Decipher, November 1996)",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Collection<TargetingReason> getTargetingReasons() {
        return Arrays.asList(TargetingReason.TO_BE_STOLEN, TargetingReason.TO_BE_HIT, TargetingReason.TO_BE_LOST, TargetingReason.TO_BE_CAPTURED);
    }

    @Override
    protected boolean isAttemptByEitherPlayer() {
        return true;
    }
}
