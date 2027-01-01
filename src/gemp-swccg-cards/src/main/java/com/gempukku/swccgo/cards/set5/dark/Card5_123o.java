package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.OptionalGameTextTriggerAction;

import java.time.LocalDate;

/**
 * Set: Cloud City
 * Title: Special Delivery
 * Text state: o (as printed; docs/legacy-versions.md "Text states")
 * <p>
 * As printed, there is no limit per captive: a captive taken out of a prison and delivered again (without being released)
 * counts again for another Special Delivery. (The limit of one delivery per captivity came with the 2002 Glossary Supplement
 * ruling and the 2013 errata.)
 */
public class Card5_123o extends Card5_123 {
    public Card5_123o() {
        super();
        setGameText("Deploy on a prison. When one of your troopers delivers a captive here, you may search your Lost Pile, take any one card into hand and then lose Effect.");
        setTextState(new TextState("5_123", "Printed",
                "Cloud City printing (Decipher, November 1997)",
                LocalDate.of(1997, 11, 1), LocalDate.of(2013, 4, 16)));
    }

    @Override
    protected boolean mayBeDeliveredAgain(SwccgGame game, PhysicalCard self, PhysicalCard captive, GameTextActionId gameTextActionId) {
        return true;
    }

    @Override
    protected void appendDeliveryUsageLimit(OptionalGameTextTriggerAction action, PhysicalCard captive) {
        // As printed: no limit per captive
    }
}
