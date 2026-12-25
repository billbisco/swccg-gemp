package com.gempukku.swccgo.cards.set54.dark;

import com.gempukku.swccgo.cards.set4.dark.Card4_178o;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.logic.actions.FireWeaponActionBuilder;

import java.time.LocalDate;

/**
 * Set: Revised Dagobah
 * Title: IG-88's Pulse Cannon
 * Text state: white-border reprint (as reprinted; docs/legacy-versions.md "Text states")
 * <p>
 * The Revised reprint compares destiny to defense value, as the current card (Card4_178), but still targets only
 * non-droid characters, as printed (Card4_178o); the current card adds creatures.
 */
public class Card54_178 extends Card4_178o {
    public Card54_178() {
        super();
        setGameText("Use 1 Force to deploy on IG-88, 4 on your other warrior. Adds 2 to power. May target X non-droid characters using X Force. Draw destiny for each. If destiny = 0, character is power -1 and forfeit -1 until end of turn. If destiny -1 > defense value, target hit.");
        setTextState(new TextState("4_178", "Revised",
                "Revised Dagobah reprint (Decipher, December 1999)",
                LocalDate.of(1999, 12, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected FireWeaponActionBuilder setDefenseValue(FireWeaponActionBuilder actionBuilder) {
        return actionBuilder;
    }
}
