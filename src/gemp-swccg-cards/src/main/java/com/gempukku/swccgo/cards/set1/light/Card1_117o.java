package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.actions.PlayInterruptAction;
import com.gempukku.swccgo.logic.effects.ForfeitCardFromTableEffect;
import com.gempukku.swccgo.logic.timing.StandardEffect;

import java.time.LocalDate;

/**
 * Set: Premiere
 * Title: This Is All Your Fault
 * Text state: o (as printed, December 1995; docs/legacy-versions.md "Text states")
 * <p>
 * Text from the wiki article [[This Is All Your Fault]] and its image
 * (Premiere-L-thisisallyourfault-decipher-archive.gif); superseded by the Decipher Glossary Version 2.0 (November
 * 1998), entry of its counterpart Self-Destruct Mechanism. As printed, the droid is forfeited ("Sacrifice (forfeit) a
 * droid"), so its forfeit value also satisfies battle damage; the errata only loses it. Otherwise this state plays as
 * the bare card (Card1_117).
 */
public class Card1_117o extends Card1_117 {
    public Card1_117o() {
        super();
        setGameText("Sacrifice (forfeit) a droid to cancel all attrition against you at same site this turn. OR Re-target an opponent's weapon to one of your droids at same site. If droid is lost, use original target's forfeit number.");
        setTextState(new TextState("1_117", "Printed", "Premiere (December 1995)",
                LocalDate.of(1995, 12, 1), LocalDate.of(1998, 11, 1)));
    }

    @Override
    protected StandardEffect getDroidCost(PlayInterruptAction action, PhysicalCard droid) {
        return new ForfeitCardFromTableEffect(action, droid);
    }
}
