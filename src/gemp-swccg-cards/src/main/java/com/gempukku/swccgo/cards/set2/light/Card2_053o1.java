package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.TextState;

import java.time.LocalDate;

/**
 * Set: A New Hope
 * Title: Let The Wookiee Win
 * Text state: o1 (Decipher's errata, Decipher Glossary Version 2.0, November 1998; docs/legacy-versions.md "Text states")
 * <p>
 * Text from swccg.com/wiki [[Let The Wookiee Win (Decipher Errata 1998)]].
 * It plays as printed (2_53o), but not as the current card: it is played at the end of the battle and any Wookiee that survived counts.
 */
public class Card2_053o1 extends Card2_053o {
    public Card2_053o1() {
        super();
        setGameText("During a battle at a holosite, add one battle destiny. OR If a Wookiee survived a battle you just lost, deploy on one opponent's character of ability < 5 present. Character is Disarmed (power -1 and may no longer carry weapons).");
        setTextState(new TextState("2_53", "D-E1",
                "Decipher Glossary Version 2.0, November 1998",
                LocalDate.of(1998, 11, 1), LocalDate.of(2002, 1, 29)));
    }
}
