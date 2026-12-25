package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: RA-7 (Aray-Seven)
 * Text state: o (as printed, July 1996; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[RA-7 (Aray-Seven)]] and its image (ANH-L-ra7-decipher-archive.gif); superseded by Decipher's Glossary Version 2.0 errata (November 1998).
 * As printed, RA-7 re-deploys the weapons only to warriors present; the errata transfers them to any of your characters present.
 * Otherwise this state plays as the bare card (Card2_016).
 */
public class Card2_016o extends Card2_016 {
    public Card2_016o() {
        super();
        setGameText("Your characters with weapons may give them to this droid during your deploy phase, for free. RA-7 can carry (but not use) up to four weapons and redeploy to warriors present for free.");
        setTextState(new TextState("2_16", "Printed", "A New Hope printing (Decipher, July 1996)",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected Filter getReceiverFilter() {
        return Filters.and(Filters.character, Filters.warrior);
    }
}
