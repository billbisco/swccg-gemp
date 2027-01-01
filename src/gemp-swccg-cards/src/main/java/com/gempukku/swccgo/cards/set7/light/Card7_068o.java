package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;

import java.time.LocalDate;

/**
 * Set: Special Edition
 * Type: Effect (Normal)
 * Title: Legendary Starfighter
 * Text state: o (as printed, 1999; docs/legacy-versions.md "Text states")
 * <p>
 * The print opens "If you just won a battle in which opponent lost a starship"; the Players Committee reworded it
 * "If opponent just lost a starship in a battle you won". The print shows no uniqueness
 * dot, so this state is not unique.
 * The difference is wording only and plays the same in GEMP, so this state reuses the bare card's code
 * (Card7_068) and differs only in its game text and text-state information.
 * Superseded by the Decipher Glossary Supplement (29 January 2002).
 */
public class Card7_068o extends Card7_068 {
    public Card7_068o() {
        super();
        setUniqueness(Uniqueness.UNRESTRICTED);
        setGameText("If you just won a battle in which opponent lost a starship, deploy on your participating starfighter. Once during each of opponent's move phases, opponent loses 1 Force (2 if starfighter is Falcon or Red 5). Also, that starfighter is power +2. (Immune to Control.)");
        // supersededOn is an upper bound: the wiki does not date the Players Committee rewrite.
        setTextState(new TextState("7_68", "Printed",
                "Special Edition printing (Decipher, November 1998)",
                LocalDate.of(1998, 11, 1), LocalDate.of(2002, 1, 29)));
    }
}
